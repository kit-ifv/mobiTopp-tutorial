package longterm.detailedpurposes

import edu.kit.ifv.domain.shared.enums.ActivityType
import edu.kit.ifv.mobitopp.discretechoice.models.FixedChoiceModel
import edu.kit.ifv.mobitopp.discretechoice.structure.DiscreteStructure
import edu.kit.ifv.mobitopp.discretechoice.utilityassignment.multinomialLogit

/**
 * Coefficients of one alternative of the legacy actiTopp model 98B.
 * Names follow the legacy parameter file (`Grundnutzen` = alternative specific constant).
 */
@Suppress("ConstructorParameterNaming")
data class LeisurePurposeCoefficients(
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
    val dauer_akt_480bis539: Double,
    val beruf_vollzeit: Double,
    val beruf_teilzeit: Double,
    val beruf_schueler: Double,
    val tag_fr: Double,
    val tag_sa: Double,
    val tag_so: Double,
    val alter_10bis17: Double,
    val alter_18bis25: Double,
    val alter_26bis35: Double,
    val ersteaktamtag: Double,
)

/**
 * Parameters of the legacy actiTopp model 98B, one set of coefficients per alternative.
 */
data class LeisurePurposeParameters(
    val privateVisit: LeisurePurposeCoefficients,
    val leisureIndoor: LeisurePurposeCoefficients,
    val leisureOutdoor: LeisurePurposeCoefficients,
    val privateBusiness: LeisurePurposeCoefficients,
)

/** Values copied from legacy mobiTopp `config/parameters/actitopp_purposes/98BParams.csv`. */
@Suppress("MagicNumber")
val defaultLeisurePurposeParameters = LeisurePurposeParameters(
    // legacy activity type 12 (PRIVATE_VISIT) (reference alternative)
    privateVisit = LeisurePurposeCoefficients(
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
        dauer_akt_480bis539 = 0.0,
        beruf_vollzeit = 0.0,
        beruf_teilzeit = 0.0,
        beruf_schueler = 0.0,
        tag_fr = 0.0,
        tag_sa = 0.0,
        tag_so = 0.0,
        alter_10bis17 = 0.0,
        alter_18bis25 = 0.0,
        alter_26bis35 = 0.0,
        ersteaktamtag = 0.0,
    ),
    // legacy activity type 51 (LEISURE_INDOOR)
    leisureIndoor = LeisurePurposeCoefficients(
        grundnutzen = -2.8712,
        male = 0.1353,
        dauer_akt_1bis14 = 2.2113,
        dauer_akt_15bis29 = 2.4150,
        dauer_akt_30bis59 = 2.7573,
        dauer_akt_60bis119 = 2.9532,
        dauer_akt_120bis179 = 2.9911,
        dauer_akt_180bis239 = 2.8189,
        dauer_akt_240bis299 = 2.4304,
        dauer_akt_300bis359 = 1.9877,
        dauer_akt_360bis419 = 1.6269,
        dauer_akt_420bis479 = 1.8350,
        dauer_akt_480bis539 = 1.3619,
        beruf_vollzeit = 0.0547,
        beruf_teilzeit = -0.3099,
        beruf_schueler = -0.0548,
        tag_fr = 0.1080,
        tag_sa = 0.0589,
        tag_so = 0.2861,
        alter_10bis17 = -0.6287,
        alter_18bis25 = -0.4473,
        alter_26bis35 = 0.00600,
        ersteaktamtag = -0.3279,
    ),
    // legacy activity type 52 (LEISURE_OUTDOOR)
    leisureOutdoor = LeisurePurposeCoefficients(
        grundnutzen = -2.5077,
        male = 0.3449,
        dauer_akt_1bis14 = 2.5434,
        dauer_akt_15bis29 = 0.7781,
        dauer_akt_30bis59 = 1.4998,
        dauer_akt_60bis119 = 2.7011,
        dauer_akt_120bis179 = 2.4165,
        dauer_akt_180bis239 = 1.7181,
        dauer_akt_240bis299 = 1.3667,
        dauer_akt_300bis359 = 0.8578,
        dauer_akt_360bis419 = 0.8999,
        dauer_akt_420bis479 = 1.4433,
        dauer_akt_480bis539 = 0.3576,
        beruf_vollzeit = 0.2841,
        beruf_teilzeit = 0.0899,
        beruf_schueler = 0.2549,
        tag_fr = -0.2561,
        tag_sa = -0.7181,
        tag_so = -0.8124,
        alter_10bis17 = 0.2808,
        alter_18bis25 = -0.2096,
        alter_26bis35 = -0.2192,
        ersteaktamtag = 0.5367,
    ),
    // legacy activity type 11 (PRIVATE_BUSINESS)
    privateBusiness = LeisurePurposeCoefficients(
        grundnutzen = -2.5391,
        male = 0.2048,
        dauer_akt_1bis14 = 3.8048,
        dauer_akt_15bis29 = 3.2947,
        dauer_akt_30bis59 = 2.9369,
        dauer_akt_60bis119 = 2.2657,
        dauer_akt_120bis179 = 1.4620,
        dauer_akt_180bis239 = 0.8885,
        dauer_akt_240bis299 = 0.4489,
        dauer_akt_300bis359 = 0.4105,
        dauer_akt_360bis419 = 0.0515,
        dauer_akt_420bis479 = 0.7144,
        dauer_akt_480bis539 = 0.7651,
        beruf_vollzeit = -0.0427,
        beruf_teilzeit = -0.0266,
        beruf_schueler = -0.2643,
        tag_fr = -0.2008,
        tag_sa = -0.9990,
        tag_so = -1.7375,
        alter_10bis17 = -0.6878,
        alter_18bis25 = -0.7035,
        alter_26bis35 = -0.4540,
        ersteaktamtag = 1.0215,
    ),
)

/**
 * Legacy actiTopp model 98B: refines the actiTopp activity type LEISURE into a detailed
 * mobiTopp activity type. The activity types of the alternatives are passed in, so that the model can be used
 * with the project specific [ActivityType]s. Legacy codes of the alternatives:
 * - [privateVisitType]: 12 (PRIVATE_VISIT)
 * - [leisureIndoorType]: 51 (LEISURE_INDOOR)
 * - [leisureOutdoorType]: 52 (LEISURE_OUTDOOR)
 * - [privateBusinessType]: 11 (PRIVATE_BUSINESS)
 */
fun leisurePurposeModel(
    privateVisitType: ActivityType,
    leisureIndoorType: ActivityType,
    leisureOutdoorType: ActivityType,
    privateBusinessType: ActivityType,
    parameters: LeisurePurposeParameters = defaultLeisurePurposeParameters,
): FixedChoiceModel<ActivityType, DetailedPurposeSituation> =
    DiscreteStructure<ActivityType, DetailedPurposeSituation, LeisurePurposeParameters> {
        option(privateVisitType, { privateVisit }) { _, sit -> utility(sit) }
        option(leisureIndoorType, { leisureIndoor }) { _, sit -> utility(sit) }
        option(leisureOutdoorType, { leisureOutdoor }) { _, sit -> utility(sit) }
        option(privateBusinessType, { privateBusiness }) { _, sit -> utility(sit) }
    }.multinomialLogit("legacy actiTopp 98B: detailed purpose of LEISURE activities")
        .build(parameters)

private fun LeisurePurposeCoefficients.utility(sit: DetailedPurposeSituation): Double =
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
        sit.hasDurationInMinutes(480, 539) * dauer_akt_480bis539 +
        sit.isFulltimeEmployed * beruf_vollzeit +
        sit.isParttimeEmployed * beruf_teilzeit +
        sit.isPupil * beruf_schueler +
        sit.isFriday * tag_fr +
        sit.isSaturday * tag_sa +
        sit.isSunday * tag_so +
        sit.isAged(10, 17) * alter_10bis17 +
        sit.isAged(18, 25) * alter_18bis25 +
        sit.isAged(26, 35) * alter_26bis35 +
        sit.isFirstActivityOfDay * ersteaktamtag
