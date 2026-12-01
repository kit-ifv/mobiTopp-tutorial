import bikesharing.BikesharingCharacteristics
import bikesharing.bikesharingChoiceModel
import cars.NumberOfCarsCharacteristics
import cars.carChoiceModel
import commuterticket.TicketCharacteristics
import commuterticket.commuterTicketChoiceModel
import edu.kit.ifv.domain.jackson.writeCsv
import edu.kit.ifv.domain.shared.datastructure.matrix.StandardMatrix
import edu.kit.ifv.domain.shared.datastructure.matrix.optimized.DistanceMatrix
import edu.kit.ifv.domain.shared.enums.areatype.RegioStaR17
import edu.kit.ifv.domain.shared.location.zone.ZoneId
import edu.kit.ifv.domain.synthesis.AssignmentStrategy
import edu.kit.ifv.domain.synthesis.AttractivenessModelParser
import edu.kit.ifv.domain.synthesis.HouseholdAssignmentStep
import edu.kit.ifv.domain.synthesis.PopulationSynthesis
import edu.kit.ifv.domain.synthesis.SeededProvider
import edu.kit.ifv.domain.synthesis.SynthesisHousehold
import edu.kit.ifv.domain.synthesis.attributes.person.isTertiaryStudent
import edu.kit.ifv.domain.synthesis.attributes.person.isWorker
import longterm.detailedpurposes.assignDetailedActivityTypes
import edu.kit.ifv.domain.synthesis.assignAmountOfCars
import edu.kit.ifv.domain.synthesis.assignEconomicStatus
import edu.kit.ifv.domain.synthesis.assignTransitCardOwnership
import edu.kit.ifv.domain.synthesis.behavior.HouseholdFactory
import edu.kit.ifv.domain.synthesis.behavior.SurveyPerson
import edu.kit.ifv.domain.synthesis.behavior.cars.generation.SamplingCarGeneration
import edu.kit.ifv.domain.synthesis.behavior.cars.ownership.UnfilteredSeniority
import edu.kit.ifv.domain.synthesis.behavior.economicstatus.OECDAssigner
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.MetricBasedClosestLocation
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.bandwidth.BandwidthParameters
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.bandwidth.MetricBandwidthLocator
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.communitybased.CommunityBasedGroupLocator
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.communitybased.CommuterDemandsMatrix
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.communitybased.MetricCommuterDistance
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.hasPlannedActivity
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.primarySchool
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.secondarySchool
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.tertiarySchool
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.work
import edu.kit.ifv.domain.synthesis.attributes.person.isPrimaryStudent
import edu.kit.ifv.domain.synthesis.attributes.person.isSecondaryStudent
import edu.kit.ifv.application.config.locations.LocationGenerationConfig
import edu.kit.ifv.application.config.locations.createLocationService
import edu.kit.ifv.domain.synthesis.assignHouseholdLocations
import edu.kit.ifv.domain.synthesis.assignOpportunities
import edu.kit.ifv.domain.synthesis.generateOpportunities
import edu.kit.ifv.domain.synthesis.results.fastcsv.OutputWriters
import edu.kit.ifv.domain.synthesis.results.legacy.writeLegacyOutput
import kotlin.io.path.bufferedWriter
import edu.kit.ifv.domain.synthesis.withConverter
import edu.kit.ifv.mobitopp.actitoppNG.enums.AreaType
import edu.kit.ifv.populationsynthesis.algorithms.hierarchic.distribution.HierarchicDistribution
import edu.kit.ifv.populationsynthesis.algorithms.hierarchic.distribution.HierarchicDistributionConfig
import edu.kit.ifv.populationsynthesis.evaluation.Verification
import edu.kit.ifv.populationsynthesis.hierarchy.MutableHierarchyGraphFactory
import edu.kit.ifv.units.kilometers
import longterm.RastattHouseholdAttributes
import longterm.RastattPersonAttributes
import longterm.RastattZone
import longterm.RastattZoneAttributes
import edu.kit.ifv.domain.shared.location.zone.Zone
import longterm.activitygeneration.ChildlessActiToppNGGenerator
import longterm.rastattPopulationParser
import longterm.rules.RastattEconomicStatusFactory
import longterm.rules.RastattRuleProvider
import longterm.rules.RastattSynthesisZoneTargets
import util.TutorialActivity
import util.tutorialChoiceModelPurposes
import kotlin.io.path.createParentDirectories
import kotlin.random.Random


fun main() {
    /*
    We need several objects before we can start with the population synthesis. In particular we require:
    1) A config with all the relevant paths and options
    2) A rule provider for the synthesis with the marginal sum targets for the synthesis step.
    3) a list of available zones and a mapping to zone ids.
    4) an attractiveness model to generate the fixed destinations.
    5) Some locations for work and school to be the designated targets during fixed destination assignment.

    Note that these objects are only needed for this particular layout. If you were to change, say, the fixed
    destination generation for secondary school activities from a Bandwidth locator to another implementation,
    then the attractiveness model can be omitted as it is no longer part of the required parameters.


     */
    val config = RastattLongTermConfig()
    val ruleProvider = RastattRuleProvider(
        synthesisZoneTargets = RastattSynthesisZoneTargets.fromCsv()
    ).createRuleProvider()

    val hierarchy = MutableHierarchyGraphFactory.asForest {
        ruleProvider.getAllRules().keys.forEach { zoneId ->
            addRelationship(zoneId, ZoneId(-1L))
        }
    }

    ruleProvider.addRules(ZoneId(-1L), RastattEconomicStatusFactory.buildRuleSet(expectedAmountOfElements = 46283))
    val ruleProviderWithHierarchy = ruleProvider.withHierarchy(hierarchy)

    // typed as Zone: the location generation steps work on any zone with region type attributes
    val zones: List<Zone<RastattZoneAttributes>> = RastattZone.fromCsv()
    val zoneMapping = zones.associateBy { it.zoneId }
    val attractivenessModel = AttractivenessModelParser.parse(config.attractivenessModelPath, tutorialChoiceModelPurposes)

    // Car travel distances (in kilometers) between zones
    val carDistance = DistanceMatrix(StandardMatrix.parseAsVisumMatrix(config.carDistanceMatrixPath)) { it.kilometers }


    val populationSynthesis = PopulationSynthesis.configure(
        surveyPopulation = rastattPopulationParser(),
        zones = zones
    ) {
        outputDirectory = config.outputDirectory
        surveyPopulation.forEach {
            it.attributes.economicStatus = OECDAssigner.default().determineStatus(it)
        }

    }




    populationSynthesis.execute(
        // Seed the random generators with the id of the synthesized household/person, not with the survey id:
        // all copies of a survey household/person share the survey id and would otherwise draw the same random
        // numbers, i.e. make identical choices (e.g. all copies of a survey person own a commuter ticket).
        // Household seeds get an offset so that they do not coincide with person seeds.
        randomProvider = SeededProvider(
            seed = 42,
            householdRandomSpawner = { seed, household ->
                val id = (household as? SynthesisHousehold<*, *>)?.id?.toLong() ?: household.surveyHouseholdId
                Random(seed + 1_000_000_000L + id)
            },
            personRandomSpawner = { seed, person ->
                val id = (person as? SurveyPerson<*>)?.personId?.toLong() ?: person.attributes.personId
                Random(seed + id)
            }
        )
    ) {
        /*
        Locations: homes and opportunities (workplaces, schools, shops, ...) are generated as specific locations in
        their zone, see the location generation config. The opportunities are generated first; the fixed destinations
        then choose a zone (its centroid location) among the zones with opportunities of the purpose, and
        assignOpportunities finally picks an opportunity in the chosen zone, weighted by its attractivity.
         */
        val locations = LocationGenerationConfig.read(config.locationGenerationConfigPath).createLocationService(
            zones = zones,
            purposeOf = TutorialActivity::valueOf,
            repository = locationRepository,
            zoneRandom = randomProvider::provideFor,
        )
        val opportunities = generateOpportunities(locations)

        // primary schools: zones with a primary school
        val primarySchools = opportunities.centroidsOfZonesWith(TutorialActivity.EDUCATION_PRIMARY).map { it.id }
        // secondary schools: the bandwidth locator weights the zones by the secondary education attractiveness
        val secondarySchools = opportunities.centroidsOfZonesWith(TutorialActivity.EDUCATION_SECONDARY)
        // tertiary education (universities etc.)
        val tertiarySchools = opportunities.centroidsOfZonesWith(TutorialActivity.EDUCATION_TERTIARY)
        val workPlaces = opportunities.centroidsOfZonesWith(TutorialActivity.WORK).map { it.id }

        synthesize(zoneMapping::getValue) {
            val hierarchicDistribution = HierarchicDistribution(
                ruleProvider = ruleProviderWithHierarchy,
                seedHouseholds = surveyHouseholds,
                config = HierarchicDistributionConfig()
            )


            hierarchicDistribution.withConverter {
                HouseholdFactory(RastattHouseholdAttributes::copy, RastattPersonAttributes::copy).createFrom(it)
            }
        }
        if(config.logIpuResults) {
            val verificationOutput = Verification.verify(ruleProviderWithHierarchy, householdsByZone.mapKeys { it.key.zoneId })
            writeCsv(outputDirectory.resolve(config.ipuRelativePath).createParentDirectories(), verificationOutput)
        }

        // one home location per household, around the zone centroid and connected to the road network
        assignHouseholdLocations(TutorialActivity.HOME, locations)

        assignEconomicStatus {
            OECDAssigner.default()
        }
        householdsByZone.entries.forEach { (zone, households) ->
            households.forEach {
                it.attributes.regioStar = (zone.attributes.regionType as RegioStaR17).toRegioStaR7()
                it.attributes.homeRegionType = zone.attributes.regionType
            }
        }
        assignAmountOfCars {
            AssignmentStrategy.viaChoiceModel(
                model = carChoiceModel,
                situation = NumberOfCarsCharacteristics::fromHousehold
            )
        }

        assignTransitCardOwnership {

            HouseholdAssignmentStep {
                context(TicketCharacteristics.fromPerson(it), randomProvider.provideFor(it)) {
                    commuterTicketChoiceModel.select()
                }

            }
        }

        assignSharingMemberships {
            provider("BIKESHARING") {
                AssignmentStrategy.viaChoiceModel(
                    model = bikesharingChoiceModel,
                    situation = BikesharingCharacteristics::fromPerson
                )
            }
        }

        spawnCars(
            generationStrategy = SamplingCarGeneration(
                resolveLocation = locationRepository::require,
                randomGenerator = { randomProvider.provideFor(it) },
            ),
            assignStrategy = UnfilteredSeniority()
        )
        assignActivities {
            ChildlessActiToppNGGenerator(tutorialChoiceModelPurposes) {
                AreaType.UNKNOWN
            }
        }

        // refine the generic actiTopp activity types (work, shopping, leisure, education) into detailed types
        // with the legacy actiTopp logit models 98A-C (e.g. shopping -> daily/other/private business)
        assignDetailedActivityTypes(tutorialChoiceModelPurposes)

        // fixed destinations are assigned after the activities, so that persons with work or education activities
        // but without the matching employment (side jobs, further education) also get a fixed destination.
        // By default the steps select persons by their employment only; the filter below adds everyone with a
        // planned activity of the type, so that each work and education activity has a fixed destination.
        assignFixedDestinations {

            // all employed persons (full-time/part-time) and every other person with work activities
            // (e.g. students or retirees with a side job)
            work(filter = { it.isWorker() || it.hasPlannedActivity(TutorialActivity.WORK) }) {
                activityType = TutorialActivity.WORK
                assignmentStrategy = CommunityBasedGroupLocator(
                    demands = CommuterDemandsMatrix.parse(
                        mappingFile = config.zoneCommunityMappingPath,
                        commuterFile = config.commuterFilePath
                    ),
                    strategy = MetricCommuterDistance(carDistance),
                    potentialLocations = workPlaces
                )
            }
            primarySchool(filter = { it.isPrimaryStudent() || it.hasPlannedActivity(TutorialActivity.EDUCATION_PRIMARY) }) {
                activityType = TutorialActivity.EDUCATION_PRIMARY
                assignmentStrategy = MetricBasedClosestLocation(carDistance, primarySchools)
            }
            secondarySchool(
                filter = { it.isSecondaryStudent() || it.hasPlannedActivity(TutorialActivity.EDUCATION_SECONDARY) },
            ) {
                activityType = TutorialActivity.EDUCATION_SECONDARY
                assignmentStrategy = MetricBandwidthLocator(
                    potentialLocations = secondarySchools,
                    distances = carDistance,
                    attractivenessModel = attractivenessModel,
                    activityType = TutorialActivity.EDUCATION_SECONDARY,
                    random = Random(42),
                ) { it.attributes.distanceEducation }
            }
            // tertiary education: students and every other person with tertiary education activities
            // (e.g. further education of employed persons). Zones are chosen within a bandwidth around the education
            // distance of the survey, weighted by attractiveness (all tertiary zones if none lies within the bandwidth).
            tertiarySchool(
                filter = { it.isTertiaryStudent() || it.hasPlannedActivity(TutorialActivity.EDUCATION_TERTIARY) },
            ) {
                activityType = TutorialActivity.EDUCATION_TERTIARY
                assignmentStrategy = MetricBandwidthLocator(
                    potentialLocations = tertiarySchools,
                    distances = carDistance,
                    attractivenessModel = attractivenessModel,
                    activityType = TutorialActivity.EDUCATION_TERTIARY,
                    // the default utility ln(attr) / (bDistance * dist_km^aDistance) with aDistance = 5 is ~0 for
                    // the distant tertiary zones (tens of km), which makes the choice uniform. With aDistance = 0
                    // the utility is ln(attr), i.e. P ~ attractiveness; distance only enters via the bandwidth.
                    parameters = BandwidthParameters(bDistance = 1.0, aDistance = 0.0),
                    random = Random(43),
                ) { it.attributes.distanceEducation }
            }

        }
        // the fixed destinations chose zones, replace them by an opportunity of the purpose in the zone
        assignOpportunities(opportunities)

        writeStandardOutputCSV(config.modernizedOutputDirectory)
        writeLegacyOutput()
        // the short-term model reads the locations (homes, opportunities, zone centroids) next to the legacy output,
        // the households and fixed destinations reference them by id
        outputDirectory.resolve("location.csv").bufferedWriter().use {
            writeStandardOutputCSV(OutputWriters(locationWriter = it))
        }
    }
}