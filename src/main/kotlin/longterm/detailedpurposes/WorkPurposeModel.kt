package longterm.detailedpurposes

import edu.kit.ifv.domain.shared.enums.ActivityType
import edu.kit.ifv.mobitopp.discretechoice.models.FixedChoiceModel
import edu.kit.ifv.mobitopp.discretechoice.structure.DiscreteStructure
import edu.kit.ifv.mobitopp.discretechoice.utilityassignment.multinomialLogit

/**
 * Coefficients of one alternative of the legacy actiTopp model 98C.
 * Names follow the legacy parameter file (`Grundnutzen` = alternative specific constant).
 */
@Suppress("ConstructorParameterNaming")
data class WorkPurposeCoefficients(
    val grundnutzen: Double,
    val male: Double,
    val dauer_akt_1bis14: Double,
    val dauer_akt_15bis29: Double,
    val dauer_akt_30bis59: Double,
    val dauer_akt_60bis119: Double,
    val dauer_akt_120bis179: Double,
    val dauer_akt_180bis239: Double,
    val dauer_akt_240bis299: Double,
    val dauer_akt_300bis359: Double,
    val dauer_akt_360bis419: Double,
    val dauer_akt_420bis479: Double,
    val beruf_vollzeit: Double,
    val beruf_teilzeit: Double,
    val beruf_azubi: Double,
    val tag_sa: Double,
    val tag_so: Double,
    val ersteaktamtag: Double,
    val ersteaktintour: Double,
)

/**
 * Parameters of the legacy actiTopp model 98C, one set of coefficients per alternative.
 */
data class WorkPurposeParameters(
    val work: WorkPurposeCoefficients,
    val business: WorkPurposeCoefficients,
)

/** Values copied from legacy mobiTopp `config/parameters/actitopp_purposes/98CParams.csv`. */
@Suppress("MagicNumber")
val defaultWorkPurposeParameters = WorkPurposeParameters(
    // legacy activity type 1 (WORK) (reference alternative)
    work = WorkPurposeCoefficients(
        grundnutzen = 0.0,
        male = 0.0,
        dauer_akt_1bis14 = 0.0,
        dauer_akt_15bis29 = 0.0,
        dauer_akt_30bis59 = 0.0,
        dauer_akt_60bis119 = 0.0,
        dauer_akt_120bis179 = 0.0,
        dauer_akt_180bis239 = 0.0,
        dauer_akt_240bis299 = 0.0,
        dauer_akt_300bis359 = 0.0,
        dauer_akt_360bis419 = 0.0,
        dauer_akt_420bis479 = 0.0,
        beruf_vollzeit = 0.0,
        beruf_teilzeit = 0.0,
        beruf_azubi = 0.0,
        tag_sa = 0.0,
        tag_so = 0.0,
        ersteaktamtag = 0.0,
        ersteaktintour = 0.0,
    ),
    // legacy activity type 2 (BUSINESS)
    business = WorkPurposeCoefficients(
        grundnutzen = -1.6268,
        male = 0.5218,
        dauer_akt_1bis14 = 3.0502,
        dauer_akt_15bis29 = 2.7458,
        dauer_akt_30bis59 = 2.7805,
        dauer_akt_60bis119 = 2.5016,
        dauer_akt_120bis179 = 1.8140,
        dauer_akt_180bis239 = 1.0726,
        dauer_akt_240bis299 = 0.5211,
        dauer_akt_300bis359 = 0.4702,
        dauer_akt_360bis419 = 0.6627,
        dauer_akt_420bis479 = 0.6782,
        beruf_vollzeit = -0.5732,
        beruf_teilzeit = -1.0187,
        beruf_azubi = -1.4236,
        tag_sa = 0.6164,
        tag_so = 0.7042,
        ersteaktamtag = -0.4378,
        ersteaktintour = -0.8596,
    ),
)

/**
 * Legacy actiTopp model 98C: refines the actiTopp activity type WORK into a detailed
 * mobiTopp activity type. The activity types of the alternatives are passed in, so that the model can be used
 * with the project specific [ActivityType]s. Legacy codes of the alternatives:
 * - [workType]: 1 (WORK)
 * - [businessType]: 2 (BUSINESS)
 */
fun workPurposeModel(
    workType: ActivityType,
    businessType: ActivityType,
    parameters: WorkPurposeParameters = defaultWorkPurposeParameters,
): FixedChoiceModel<ActivityType, DetailedPurposeSituation> =
    DiscreteStructure<ActivityType, DetailedPurposeSituation, WorkPurposeParameters> {
        option(workType, { work }) { _, sit -> utility(sit) }
        option(businessType, { business }) { _, sit -> utility(sit) }
    }.multinomialLogit("legacy actiTopp 98C: detailed purpose of WORK activities")
        .build(parameters)

private fun WorkPurposeCoefficients.utility(sit: DetailedPurposeSituation): Double =
    grundnutzen +
        sit.isMale * male +
        sit.hasDurationInMinutes(1, 14) * dauer_akt_1bis14 +
        sit.hasDurationInMinutes(15, 29) * dauer_akt_15bis29 +
        sit.hasDurationInMinutes(30, 59) * dauer_akt_30bis59 +
        sit.hasDurationInMinutes(60, 119) * dauer_akt_60bis119 +
        sit.hasDurationInMinutes(120, 179) * dauer_akt_120bis179 +
        sit.hasDurationInMinutes(180, 239) * dauer_akt_180bis239 +
        sit.hasDurationInMinutes(240, 299) * dauer_akt_240bis299 +
        sit.hasDurationInMinutes(300, 359) * dauer_akt_300bis359 +
        sit.hasDurationInMinutes(360, 419) * dauer_akt_360bis419 +
        sit.hasDurationInMinutes(420, 479) * dauer_akt_420bis479 +
        sit.isFulltimeEmployed * beruf_vollzeit +
        sit.isParttimeEmployed * beruf_teilzeit +
        sit.isApprentice * beruf_azubi +
        sit.isSaturday * tag_sa +
        sit.isSunday * tag_so +
        sit.isFirstActivityOfDay * ersteaktamtag +
        sit.isFirstActivityInTour * ersteaktintour
