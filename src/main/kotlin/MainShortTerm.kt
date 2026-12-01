@file:Suppress("UnusedPrivateProperty", "MagicNumber")

import destination.tutorialDestinationChoiceModelWith
import edu.kit.ifv.application.config.subconfigs.BaseCSVFiles
import edu.kit.ifv.application.config.subconfigs.CoreCSVConfig
import edu.kit.ifv.application.steps.ActivityTypesConfig
import edu.kit.ifv.application.steps.AttractivenessFileConfig
import edu.kit.ifv.application.steps.CarCodesConfig
import edu.kit.ifv.application.steps.DrtSourceFilesConfig
import edu.kit.ifv.application.steps.HasAttractivenessModel
import edu.kit.ifv.application.steps.HasCarRepo
import edu.kit.ifv.application.steps.HasChoiceModelModes
import edu.kit.ifv.application.steps.HasDrtProviderAgentRepo
import edu.kit.ifv.application.steps.HasDrtProviderRepo
import edu.kit.ifv.application.steps.HasHouseholdRepo
import edu.kit.ifv.application.steps.HasModeChoiceModel
import edu.kit.ifv.application.steps.HasModes
import edu.kit.ifv.application.steps.HasMutableAttractivenessModel
import edu.kit.ifv.application.steps.HasMutableDestinationChoiceModel
import edu.kit.ifv.application.steps.HasMutableImpedance
import edu.kit.ifv.application.steps.HasMutableModeAvailabilityModel
import edu.kit.ifv.application.steps.HasPersonAgentRepo
import edu.kit.ifv.application.steps.HasPersonRepo
import edu.kit.ifv.application.steps.HasReplanningStrategy
import edu.kit.ifv.application.steps.HasSharingProviderAgentRepo
import edu.kit.ifv.application.steps.HasSharingProviderRepo
import edu.kit.ifv.application.steps.HasSpawnDestinationCharacteristics
import edu.kit.ifv.application.steps.HasSpawnModeCharacteristics
import edu.kit.ifv.application.steps.HasZoneRepo
import edu.kit.ifv.application.steps.HouseholdCodesConfig
import edu.kit.ifv.application.steps.MatrixConfig
import edu.kit.ifv.application.steps.PurposesConfig
import edu.kit.ifv.application.steps.RegionCodesConfig
import edu.kit.ifv.application.steps.ResultsConfig
import edu.kit.ifv.application.steps.SharingModesConfig
import edu.kit.ifv.application.steps.SharingSourceFilesConfig
import edu.kit.ifv.application.steps.SimulationConfig
import edu.kit.ifv.application.steps.SourceFilesConfig
import edu.kit.ifv.application.steps.UnitConfig
import edu.kit.ifv.application.steps.model.assignHouseholdLocation
import edu.kit.ifv.application.steps.model.assignMainCarUsers
import edu.kit.ifv.application.steps.model.buildSimulationAgents
import edu.kit.ifv.application.steps.model.gaussianDurationRandomizer
import edu.kit.ifv.application.steps.model.simpleDrtAlgorithm
import edu.kit.ifv.application.steps.model.simulate
import edu.kit.ifv.application.steps.parser.csv.bikeSharingProviderCsv
import edu.kit.ifv.application.steps.parser.csv.bikeSharingProviderStationParser
import edu.kit.ifv.application.steps.parser.csv.carCsv
import edu.kit.ifv.application.steps.parser.csv.cars
import edu.kit.ifv.application.steps.parser.csv.filterFractionOfPopulation
import edu.kit.ifv.application.steps.parser.csv.fixedDestinationCsv
import edu.kit.ifv.application.steps.parser.csv.fixedDestinationCsvParser
import edu.kit.ifv.application.steps.parser.csv.fixedDestinations
import edu.kit.ifv.application.steps.parser.csv.householdCsv
import edu.kit.ifv.application.steps.parser.csv.households
import edu.kit.ifv.application.steps.parser.csv.loadActivities
import edu.kit.ifv.application.steps.parser.csv.loadAttractivenessModelFromCsv
import edu.kit.ifv.application.steps.parser.csv.loadCars
import edu.kit.ifv.application.steps.parser.csv.loadHouseholds
import edu.kit.ifv.application.steps.parser.csv.loadPersons
import edu.kit.ifv.application.steps.parser.csv.loadSharingProviders
import edu.kit.ifv.application.steps.parser.csv.loadZones
import edu.kit.ifv.application.steps.parser.csv.personCsv
import edu.kit.ifv.application.steps.parser.csv.personCsvParser
import edu.kit.ifv.application.steps.parser.csv.persons
import edu.kit.ifv.application.steps.parser.csv.plannedActivities
import edu.kit.ifv.application.steps.parser.csv.plannedActivityCsv
import edu.kit.ifv.application.steps.parser.csv.sharingProviders
import edu.kit.ifv.application.steps.parser.csv.zoneCsv
import edu.kit.ifv.application.steps.parser.csv.zones
import edu.kit.ifv.application.steps.parser.csv.zonesByFootInRadius
import edu.kit.ifv.application.steps.parser.csv.addZoneCentroids
import edu.kit.ifv.application.steps.parser.csv.loadLocations
import edu.kit.ifv.application.steps.parser.csv.locationCsv
import edu.kit.ifv.application.steps.parser.csv.locations
import edu.kit.ifv.application.steps.model.addOpportunityChoice
import edu.kit.ifv.application.steps.HasLocationRepo
import edu.kit.ifv.domain.shared.location.LocationId
import edu.kit.ifv.application.steps.parser.loadImpedance
import edu.kit.ifv.application.steps.results.addPlot
import edu.kit.ifv.application.steps.results.createHtmlReport
import edu.kit.ifv.application.steps.results.distance
import edu.kit.ifv.application.steps.results.households
import edu.kit.ifv.application.steps.results.personLegs
import edu.kit.ifv.application.steps.results.persons
import edu.kit.ifv.application.steps.results.writeTrips
import edu.kit.ifv.core.modelsteps.Cloneable
import edu.kit.ifv.core.modelsteps.Config
import edu.kit.ifv.core.modelsteps.ExecutionMode
import edu.kit.ifv.core.modelsteps.Simulation
import edu.kit.ifv.core.modelsteps.initReport
import edu.kit.ifv.core.modelsteps.resources.MapRepository
import edu.kit.ifv.core.modelsteps.resources.MutableRepository
import edu.kit.ifv.core.modelsteps.steps.modelStep
import edu.kit.ifv.core.results.plots.KIT_GREEN
import edu.kit.ifv.core.results.plots.asHistogram
import edu.kit.ifv.core.results.plots.asLinePlot
import edu.kit.ifv.core.results.plots.data.Ordering
import edu.kit.ifv.core.results.plots.forData
import edu.kit.ifv.core.results.plots.modeStringColor
import edu.kit.ifv.core.results.plots.normalizeByGroup
import edu.kit.ifv.domain.shared.behavior.AttractivenessModel
import edu.kit.ifv.domain.shared.behavior.ChoiceModelModes
import edu.kit.ifv.domain.shared.car.CarId
import edu.kit.ifv.domain.shared.car.CarSegment
import edu.kit.ifv.domain.shared.data.household.HouseholdId
import edu.kit.ifv.domain.shared.data.person.PersonId
import edu.kit.ifv.domain.shared.datastructure.matrix.KeyBasedMatrixCreation
import edu.kit.ifv.domain.shared.datastructure.matrix.ZoneMatrixCreation
import edu.kit.ifv.domain.shared.datastructure.schedule.LinkTrip
import edu.kit.ifv.domain.shared.datastructure.schedule.replanning.HomeActivityEndTimeAnchorStrategy
import edu.kit.ifv.domain.shared.datastructure.schedule.replanning.ReplanningStrategy
import edu.kit.ifv.domain.shared.enums.ActivityType
import edu.kit.ifv.domain.shared.enums.MODEUNKOWN
import edu.kit.ifv.domain.shared.enums.Mode
import edu.kit.ifv.domain.shared.enums.areatype.RegioStaR17
import edu.kit.ifv.domain.shared.enums.areatype.RegionType
import edu.kit.ifv.domain.shared.enums.household.EconomicStatus
import edu.kit.ifv.domain.shared.location.Impedance
import edu.kit.ifv.domain.shared.location.PointAndRoadPositionParser
import edu.kit.ifv.domain.shared.location.StandardLocation
import edu.kit.ifv.domain.shared.location.jts.PointCreator
import edu.kit.ifv.domain.shared.location.zone.MaximalZone
import edu.kit.ifv.domain.shared.location.zone.ZoneId
import edu.kit.ifv.domain.simulation.agent.DrtProviderAgent
import edu.kit.ifv.domain.simulation.agent.PersonAgent
import edu.kit.ifv.domain.simulation.agent.SharingProviderAgent
import edu.kit.ifv.domain.simulation.behavior.availability.ModeAvailabilityModel
import edu.kit.ifv.domain.simulation.behavior.destinationchoice.DestinationChoiceCharacteristics
import edu.kit.ifv.domain.simulation.behavior.destinationchoice.DestinationChoiceCharacteristicsImpl
import edu.kit.ifv.domain.simulation.behavior.destinationchoice.kilometers
import edu.kit.ifv.domain.simulation.behavior.destinationchoice.minutes
import edu.kit.ifv.domain.simulation.behavior.modechoice.ModeChoiceCharacteristics
import edu.kit.ifv.domain.simulation.behavior.modechoice.ModeChoiceCharacteristicsImpl
import edu.kit.ifv.domain.simulation.data.car.MutablePrivateCar
import edu.kit.ifv.domain.simulation.data.car.PrivateCar
import edu.kit.ifv.domain.simulation.data.drt.DrtProvider
import edu.kit.ifv.domain.simulation.data.drt.DrtProviderId
import edu.kit.ifv.domain.simulation.data.drt.MutableDrtProviderData
import edu.kit.ifv.domain.simulation.data.household.Household
import edu.kit.ifv.domain.simulation.data.household.MutableHousehold
import edu.kit.ifv.domain.simulation.data.person.MutablePerson
import edu.kit.ifv.domain.simulation.data.person.Person
import edu.kit.ifv.domain.simulation.data.sharing.MutableSharingProvider
import edu.kit.ifv.domain.simulation.data.sharing.SharingProvider
import edu.kit.ifv.domain.simulation.data.sharing.SharingProviderId
import edu.kit.ifv.domain.simulation.events.GenerateDestinationCharacteristics
import edu.kit.ifv.domain.simulation.events.GenerateModeCharacteristics
import edu.kit.ifv.domain.simulation.events.drtProviderStateMachine
import edu.kit.ifv.domain.simulation.events.personStateMachine
import edu.kit.ifv.domain.simulation.parser.SharingProviderByStationCsvColumns
import edu.kit.ifv.mobitopp.discretechoice.models.FixedChoiceModel
import edu.kit.ifv.units.CurrencyUnit
import edu.kit.ifv.units.DistanceUnit
import edu.kit.ifv.units.UnitIntervalValue
import edu.kit.ifv.units.kilometers
import edu.kit.ifv.units.meters
import edu.kit.ifv.units.share
import edu.kit.ifv.utils.CodePlan
import edu.kit.ifv.utils.ErrorHandling
import edu.kit.ifv.utils.collections.asBins
import edu.kit.ifv.utils.collections.mapToBins
import edu.kit.ifv.utils.report.ReportBuilder
import edu.kit.ifv.utils.units.AbsoluteTime
import edu.kit.ifv.utils.units.Time
import mode.tutorialModeAvailabilityRules
import mode.tutorialModeChoiceModel
import util.TutorialActivity
import util.TutorialMode
import util.loadDestinationChoiceModel
import util.logAsCsv
import util.logCsv
import util.tutorialChoiceModelModes
import util.tutorialChoiceModelPurposes
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.DurationUnit


class RastattConfig :
    Config,
    SimulationConfig,
    MatrixConfig,
    UnitConfig,
    RegionCodesConfig,
    HouseholdCodesConfig,
    CarCodesConfig,
    ActivityTypesConfig,
    SourceFilesConfig,
    SharingSourceFilesConfig,
    SharingModesConfig,
    DrtSourceFilesConfig,
//    DrtModesConfig,
    AttractivenessFileConfig,
    PurposesConfig,
    ResultsConfig {
    override val seed: Long = 42L
    override val fractionOfPopulation: UnitIntervalValue = 1.0.share()
    override val simulationStart: AbsoluteTime = AbsoluteTime.START //Start of simulation is set to 0 (Monday 00:00)
    override val simulationEnd: AbsoluteTime = simulationStart + 7.days
    override val timeStep: Duration = 1.minutes

    override val errorHandling: ErrorHandling = ErrorHandling.THROW

    private val matrixBasePath = Path("data/matrix")
    override val costMatrixConfig: Path = matrixBasePath.resolve("cost-matrix-configuration.yaml")
    override val durationMatrixConfig: Path = matrixBasePath.resolve("time-matrix-configuration.yaml")
    override val distanceMatrix: Path = matrixBasePath.resolve("other/CAR_DIS.mtx.bz2")
    override val matrixCreation: ZoneMatrixCreation = KeyBasedMatrixCreation

    override val resultDir: Path = Path("results/short-term")

    override val cachePath: Path = resultDir.resolve("cache")
    override val sourceFiles: BaseCSVFiles = CoreCSVConfig(
        dataRepo = Path("results/long-term/demand-data"),
        zoneRepo = Path("data/zone-repository/"),
        attractivitiesCSV = Path("data/zone-repository/attractivities.csv"),
        fixedDestinationCSV = Path("fixeddestination.csv"),
    )

    override val bikeSharingStations: Path = Path("data/zone-repository/sharing/bikesharing-properties.csv")

    // currently not used in the Rastatt model
    override val carSharingStations: Path = Path("")
    override val carSharingFloatingArea: Path = Path("")
    override val ridePoolingServiceAreas: Path = Path("")

    override val attractivenessFile: Path = sourceFiles.attractivitiesCSV

    override val distanceUnit: DistanceUnit = DistanceUnit.KILOMETERS
    override val durationUnit: DurationUnit = DurationUnit.MINUTES
    override val currencyUnit: CurrencyUnit = CurrencyUnit.EUROS

    override val carSegmentCodes: CodePlan<CarSegment> = CarSegment
    override val regionTypeCodes: CodePlan<RegionType> = RegioStaR17
    override val activityTypes: CodePlan<ActivityType> = TutorialActivity
    override val economicStatusCodes: CodePlan<EconomicStatus> = EconomicStatus


    override val work: ActivityType = TutorialActivity.WORK
    override val privateVisit: ActivityType = TutorialActivity.PRIVATE_VISIT

    override val bikeSharingMode: Mode = TutorialMode.BIKESHARING

    //not used in this tutorial
    override val carSharingStationMode: Mode = MODEUNKOWN
    override val carSharingFloatingMode: Mode = MODEUNKOWN
//
//    override val ridePoolingMode: Mode = TutorialMode.RIDE_POOLING
}

class RastattContext:
    HasZoneRepo<MaximalZone, MaximalZone>,
    HasLocationRepo<StandardLocation, StandardLocation>,
    HasHouseholdRepo<MutableHousehold, Household>,
    HasCarRepo<MutablePrivateCar, PrivateCar>,
    HasPersonRepo<MutablePerson, Person>,
    HasSharingProviderRepo<MutableSharingProvider, SharingProvider>,
    HasDrtProviderRepo<MutableDrtProviderData, DrtProvider>,
    Cloneable<RastattContext>,
    HasMutableAttractivenessModel,
    HasPersonAgentRepo<PersonAgent, PersonAgent>,
    HasSharingProviderAgentRepo<SharingProviderAgent, SharingProviderAgent>,
    HasDrtProviderAgentRepo<DrtProviderAgent, DrtProviderAgent>,
    HasMutableImpedance,
    HasModes, // TODO discuss whether modes are context or config
    HasMutableDestinationChoiceModel,
    HasAttractivenessModel,
    HasMutableModeAvailabilityModel,
    HasSpawnModeCharacteristics,
    HasModeChoiceModel,
    HasChoiceModelModes,
    HasSpawnDestinationCharacteristics,
    HasReplanningStrategy {
    override val scenarioName: String = "rastatt tutorial"
    override val modes: CodePlan<Mode> = TutorialMode
    override lateinit var impedance: Impedance
    // the impedance is passed as supplier, since it is loaded by a model step after the context is created
    override var modeAvailability: ModeAvailabilityModel = tutorialModeAvailabilityRules { impedance }
    override lateinit var destinationChoiceModel: FixedChoiceModel<LocationId, DestinationChoiceCharacteristics>
//    =
//        WrappedDestinationChoice(
//            { impedance },
//            { attractiveness },
//            choicesSpawner = { zoneRepository.elements.map { it.centroidLocation }.toSet() },
//            identifiableMap = { it.zoneId },
//            name = "FastDestinationChoiceModel",
//            modeAvailability = modeAvailability
//        )

    override val spawnModeCharacteristics: GenerateModeCharacteristics<ModeChoiceCharacteristics> =  {
            person, time, origin, destination, currentChoices,  custom ->
        ModeChoiceCharacteristicsImpl(person, time, origin, destination, currentChoices, custom)
    }
    override val modeChoiceModel: FixedChoiceModel<Mode, ModeChoiceCharacteristics> by lazy{
        context(impedance) {
            tutorialModeChoiceModel { getZone(it) }
        }
    }
    override val choiceModelModes: ChoiceModelModes = tutorialChoiceModelModes
    override val spawnDestinationCharacteristics: GenerateDestinationCharacteristics<DestinationChoiceCharacteristics> = {
            person: PersonAgent, time: Time, legs: LinkTrip ->
        DestinationChoiceCharacteristicsImpl(person, time, legs.origin)
    }
    override val replanningStrategy: ReplanningStrategy = HomeActivityEndTimeAnchorStrategy(tutorialChoiceModelPurposes)
    override lateinit var attractiveness: AttractivenessModel
    override val execMode: ExecutionMode = ExecutionMode()
    override val report: ReportBuilder = initReport()
    override val mutableZoneRepository: MutableRepository<MaximalZone, LocationId> = MapRepository("zone")
    override val mutableLocationRepository: MutableRepository<StandardLocation, LocationId> = MapRepository("location")
    override val mutableHouseholdRepository: MutableRepository<MutableHousehold, HouseholdId> = MapRepository("household")
    override val mutableCarRepository: MutableRepository<MutablePrivateCar, CarId> = MapRepository("car")
    override val mutablePersonRepository: MutableRepository<MutablePerson, PersonId> = MapRepository("person")
    override val mutableSharingProviderRepository: MutableRepository<MutableSharingProvider, SharingProviderId> = MapRepository("sharingProvider")
    override val mutableDrtProviderRepository: MutableRepository<MutableDrtProviderData, DrtProviderId> = MapRepository("drtProvider")
    override val mutablePersonAgentRepository: MutableRepository<PersonAgent, PersonId> = MapRepository("PersonAgents")
    override val mutableSharingProviderAgentRepository: MutableRepository<SharingProviderAgent, SharingProviderId> = MapRepository("SharingProviderAgents")
    override val mutableDrtProviderAgentRepository: MutableRepository<DrtProviderAgent, DrtProviderId> = MapRepository("DrtProviderAgents")

    override fun clone(): RastattContext = RastattContext()

    override var currentStep: String = ""
}

fun main(args: Array<String>) {

    /*
     * Welcome to the mobiTopp tutorial!
     * This main function demonstrates how to set up and run a simulation using 'ModelSteps'.
     *
     * Concept 1: Two-Phase Operation
     * Every simulation runs in two phases:
     * 1. Validation Phase: Checks for errors (e.g., missing files) without running heavy logic.
     * 2. Execution Phase: If validation passes, the context is reset and the actual simulation runs.
     * This ensures that obvious mistakes are caught early before a long-running simulation starts.
     *
     * Concept 2: Config vs. Context
     * - Config (RastattConfig): Holds all static configuration parameters such as file paths, seeds, and code plans.
     * - Context (RastattContext): Holds intermediate model step results (e.g., loaded persons, zones).
     *   (The context is passed as a constructor (::RastattContext) so the simulation can create a fresh context
     *   for each phase: validation and execution).
     */
    Simulation(RastattConfig()) {
        RastattContext()

    }.steps {
        // Load travel time, cost, and distance matrices for all transport modes.
//        loadArrayBackedImpedance()
        loadImpedance()

        // Define the spatial zones and their properties for the study area.
        zones(sealed = true) {
            loadZones(zoneCsv())
        }

        // Load the locations of the long-term model: homes, opportunities (workplaces, schools, shops, ...) with their
        // purpose and attractivity, and add the zone centroids, which are the zone-level destinations.
        locations(sealed = true) {
            loadLocations(locationCsv())
            addZoneCentroids()
        }

        // Define how attractive each zone is for different activities (e.g., work, shopping).
        loadAttractivenessModelFromCsv()

        /*
         * Concept 3: Customization of Model Steps
         * Model steps have default settings based on the config object but can be customized.
         * For example, below we customize the CSV parser for bike sharing by explicitly
         * mapping the CSV columns to our input csv columns which differ from the expected default columns.
         */
        // Define available mobility service providers, such as bike sharing stations.
        sharingProviders(sealed=true) {
            loadSharingProviders(
                bikeSharingProviderCsv(
                    parser = bikeSharingProviderStationParser {
                        columns = SharingProviderByStationCsvColumns(
                            provider = "system",
                            numVehicles = "num_vehicles",
                            zone = "zoneId",
                            uid = "zoneId",
                            name = "zoneId"
                        )
                        zonesByFoot = zonesByFootInRadius(500.meters)
                    }
                )
            )
        }

        // Load the household population and assign their home locations.
        households {
            // Read household data from CSV.
            loadHouseholds(
                householdCsv()
            )

            // Optionally scale the population to a smaller fraction for faster runs.
            filterFractionOfPopulation()

            // Assign precise geographic coordinates to households within their zones.
            assignHouseholdLocation()
        }

        // Load the individuals within the households and their scheduled activitie
        persons {
            // Read person data from CSV.
            // Workaround: parseMemberships looks up the lowercased membership name, but the default lookup uses the
            // provider name as written in the station csv (BIKESHARING). Use lowercase keys until fixed in the framework.
            loadPersons(personCsv(parser = personCsvParser {
                sharingProvidersByName = {
                    sharingProviderRepository.elements.toList().associateBy { it.name.lowercase() }
                }
            }))

            // Define the daily activity plans for each person.
            plannedActivities {
                // Read scheduled activities from CSV.
                loadActivities(plannedActivityCsv())

                // Link specific activities (like 'Home') to fixed locations. The long-term output references the
                // locations (e.g. the opportunity of the workplace) by their id, see the locations step above.
                fixedDestinations(
                    homeActivity = TutorialActivity.HOME,
                    fixedDestinationCsv(),
                )
            }

            // e.g. Determine eligibility for Demand Responsive Transport (DRT) services.
//                addDrtMembershipsIf { person, provider ->
//                    person.age > 16
//                }
        }

        // Initialize the private car fleet and determine primary users.
        cars {
            // Read car data from CSV.
            loadCars(carCsv())
            // Assign the main driver for each household car.
            assignMainCarUsers()
        }

        // Initialize decision-making models for destination choice.
        loadDestinationChoiceModel(::tutorialDestinationChoiceModelWith)
        // The destination choice selects a zone; then an opportunity of the trip purpose in that zone is selected,
        // weighted by its attractivity.
        addOpportunityChoice()

        // Convert static data into active agents ready for the agent-based simulation.
        buildSimulationAgents( // TODO maybe create individual model steps to set up the state machines
            personStateMachine,
            drtStateMachine = drtProviderStateMachine,
            drtAlgorithm = { _ ->
                simpleDrtAlgorithm(
                    impedance,
                    zoneRepository.elements.filter { it.isDestination }.toList(),
                )
            },
            durationRandomizer = gaussianDurationRandomizer(),
        )

        // Run the agent-based simulation.
        simulate()

        // Export the simulated trips to a CSV file.
        writeTrips()

        /*
         * Concept 4: Reporting and Results
         * Model steps can also be used to generate results such as plots.
         * The 'addPlot' function adds a visualization to the simulation report.
         */
        addPlot {
            forData {
                personLegs()
            }.groupBy {
                it.leg.transportType
            }.count {
                it.leg.startTime.roundToMultipleOf(5.minutes)
            }.sortX {
                Ordering.Ascending()
            }.asLinePlot {
                name = "timeline by mode"
                xAxisLabel = "time"
                yAxisLabel = "trip count"
                coloring = { modeStringColor(it.description) }
            }
        }

        addPlot {
            forData {
                personLegs()
            }.count {
                it.leg.startTime.roundToMultipleOf(5.minutes)
            }.sortX {
                Ordering.Ascending()
            }.asLinePlot {
                name = "timeline"
                xAxisLabel = "time"
                yAxisLabel = "trip count"
                coloring = { KIT_GREEN }
            }
        }

        addPlot {
            forData {
                personLegs()
            }.count {
                it.leg.transportType
            }.normalizeByGroup().asHistogram {
                name = "modal split"
                xAxisLabel = "mode"
            }
        }

        addPlot {
            forData {
                households()
            }.count {
                it.cars.size
            }.asHistogram {
                name = "number of cars per household distribution"
            }
        }

        addPlot {
            forData {
                households()
            }.count {
                it.economicStatus
            }.sortX {
                Ordering.Ascending()
            }.asHistogram {
                name = "economic status distribution"
            }
        }


        val distBins = listOf(
            0.0 to 0.5,
            0.5 to 1.0,
            1.0 to 2.0,
            2.0 to 5.0,
            5.0 to 10.0,
            10.0 to 20.0,
            20.0 to 50.0,
            50.0 to 100.0
        ).map { it.first.kilometers.kilometers to it.second.kilometers.kilometers }.asBins(appendOpenBin = true)

        addPlot {
            forData {
                personLegs()
            }.count {
                it.distance(impedance).kilometers.mapToBins(distBins)
            }.sortX {
                Ordering.Ascending()
            }.normalizeByGroup().asHistogram {
                name = "distance distribution"
                xAxisLabel = "distance [km]"
            }
        }

        // write the simulated activities into the result folder of the simulation (results/short-term)
        val activitiesCsv = contextOf<RastattConfig>().resultDir.resolve("simulated_activities.csv")
        modelStep("write activities") {
            persons().asSequence().flatMap { it.schedule.pastActivities() }.logAsCsv(
                activitiesCsv.toString(),
                "location_x", "location_y", "zone", "purpose", "start_sim_sec", "duration_min"
            ) {
                val position = getLocation(it.location).position
                log(position.x, position.y, it.location.zoneId.value    , it.type, it.startTime.secondsSinceStart, it.duration.minutes)
            }
        }


        // Export simulation log report as HTML file.
        createHtmlReport()
    }

}

