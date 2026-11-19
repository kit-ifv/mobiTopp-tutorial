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
import edu.kit.ifv.domain.shared.location.StandardLocation
import edu.kit.ifv.domain.shared.location.zone.ZoneId
import edu.kit.ifv.domain.synthesis.AssignmentStrategy
import edu.kit.ifv.domain.synthesis.AttractivenessModelParser
import edu.kit.ifv.domain.synthesis.HouseholdAssignmentStep
import edu.kit.ifv.domain.synthesis.PopulationSynthesis
import edu.kit.ifv.domain.synthesis.SeededProvider
import edu.kit.ifv.domain.synthesis.SynthesisHousehold
import edu.kit.ifv.domain.synthesis.SynthesisPerson
import edu.kit.ifv.domain.synthesis.attributes.person.isTertiaryStudent
import edu.kit.ifv.domain.synthesis.attributes.person.isWorker
import longterm.detailedpurposes.assignDetailedActivityTypes
import edu.kit.ifv.domain.synthesis.assignAmountOfCars
import edu.kit.ifv.domain.synthesis.assignEconomicStatus
import edu.kit.ifv.domain.synthesis.assignTransitCardOwnership
import edu.kit.ifv.domain.synthesis.behavior.HouseholdFactory
import edu.kit.ifv.domain.synthesis.behavior.SurveyPerson
import edu.kit.ifv.domain.synthesis.behavior.activitygeneration.ActiToppNGGenerator
import edu.kit.ifv.domain.synthesis.behavior.cars.generation.SamplingCarGeneration
import edu.kit.ifv.domain.synthesis.behavior.cars.ownership.UnfilteredSeniority
import edu.kit.ifv.domain.synthesis.behavior.economicstatus.OECDAssigner
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.MetricBasedClosestLocation
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.bandwidth.BandwidthParameters
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.bandwidth.MetricBandwidthLocator
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.communitybased.CommunityBasedGroupLocator
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.communitybased.CommuterDemandsMatrix
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.communitybased.MetricCommuterDistance
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.primarySchool
import edu.kit.ifv.domain.synthesis.behavior.fixeddestinations.secondarySchool
import edu.kit.ifv.domain.synthesis.behavior.householdlocation.AssignAroundPoint
import edu.kit.ifv.domain.synthesis.results.legacy.writeLegacyOutput
import edu.kit.ifv.domain.synthesis.rules.flatHierarchy
import edu.kit.ifv.domain.synthesis.withConverter
import edu.kit.ifv.populationsynthesis.algorithms.hierarchic.distribution.HierarchicDistribution
import edu.kit.ifv.populationsynthesis.algorithms.hierarchic.distribution.HierarchicDistributionConfig
import edu.kit.ifv.populationsynthesis.evaluation.Verification
import edu.kit.ifv.mobitopp.actitoppNG.enums.AreaType
import edu.kit.ifv.populationsynthesis.hierarchy.MutableHierarchyGraphFactory
import edu.kit.ifv.units.meters
import longterm.RastattHouseholdAttributes
import longterm.RastattPersonAttributes
import longterm.RastattZone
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
    3) a list of avialable zones and a mapping to zone ids.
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

    val zones: List<RastattZone> = RastattZone.fromCsv()
    val zoneMapping = zones.associateBy { it.zoneId }
    val attractivenessModel = AttractivenessModelParser.parse(config.attractivenessModelPath, tutorialChoiceModelPurposes)

    // primary schools: only zones with an attractiveness for primary education, i.e. zones with a primary school
    val primarySchools: List<StandardLocation> = zones
        .filter { attractivenessModel.isAttractive(it.zoneId, TutorialActivity.EDUCATION_PRIMARY) }
        .map { it.centroidLocation }
    // secondary schools: all zones, the bandwidth locator weights them by the secondary education attractiveness
    val secondarySchools: List<StandardLocation> = zones.map { it.centroidLocation }
    // tertiary education (universities etc.): only zones with an attractiveness for tertiary education
    val tertiarySchools: List<StandardLocation> = zones
        .filter { attractivenessModel.isAttractive(it.zoneId, TutorialActivity.EDUCATION_TERTIARY) }
        .map { it.centroidLocation }
    val works: List<StandardLocation> = zones.map { it.centroidLocation }

    // Car travel distances (in meters) between zones
    val carDistance = DistanceMatrix(StandardMatrix.parseAsVisumMatrix(config.carDistanceMatrixPath)) { it.meters }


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

        assignLocations {
            AssignAroundPoint(100.meters)
        }

        assignEconomicStatus {
            OECDAssigner.default()
        }
        householdsByZone.entries.forEach { (zone, households) ->
            households.forEach { it.attributes.regioStar = (zone.attributes.regionType as RegioStaR17).toRegioStaR7() }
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
            generationStrategy = SamplingCarGeneration { randomProvider.provideFor(it) },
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

        // fixed destinations are assigned after the activities, so that persons with work activities but
        // without employment (side jobs) also get a work location
        assignFixedDestinations {

            // all employed persons (full-time/part-time) and every other person with work activities
            // (e.g. students or retirees with a side job), so that each work activity has a fixed destination
            forActivity {
                activityType = TutorialActivity.WORK
                filter = { person ->
                    person.isWorker() || (person as SynthesisPerson<*, *>).plannedActivities.any { it.type == TutorialActivity.WORK }
                }
                assignmentStrategy = CommunityBasedGroupLocator(
                    demands = CommuterDemandsMatrix.parse(
                        mappingFile = config.zoneCommunityMappingPath,
                        commuterFile = config.commuterFilePath
                    ),
                    strategy = MetricCommuterDistance(carDistance),
                    potentialLocations = works
                )
            }
            primarySchool {
                activityType = TutorialActivity.EDUCATION_PRIMARY
                assignmentStrategy = MetricBasedClosestLocation(carDistance, primarySchools)
            }
            secondarySchool {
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
            forActivity {
                activityType = TutorialActivity.EDUCATION_TERTIARY
                filter = { person ->
                    person.isTertiaryStudent() ||
                        (person as SynthesisPerson<*, *>).plannedActivities.any { it.type == TutorialActivity.EDUCATION_TERTIARY }
                }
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

        writeStandardOutputCSV(config.modernizedOutputDirectory)
        writeLegacyOutput()
    }
}