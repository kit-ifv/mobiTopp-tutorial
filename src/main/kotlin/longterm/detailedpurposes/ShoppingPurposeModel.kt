package longterm.detailedpurposes

import edu.kit.ifv.domain.shared.enums.ActivityType
import edu.kit.ifv.mobitopp.discretechoice.models.FixedChoiceModel
import edu.kit.ifv.mobitopp.discretechoice.structure.DiscreteStructure
import edu.kit.ifv.mobitopp.discretechoice.utilityassignment.multinomialLogit

/**
 * Coefficients of one alternative of the legacy actiTopp model 98A.
 * Names follow the legacy parameter file (`Grundnutzen` = alternative specific constant).
 */
@Suppress("ConstructorParameterNaming")
data class ShoppingPurposeCoefficients(
    val grundnutzen: Double,
    val male: Double,
    val dauer_akt_1bis14: Double,
    val dauer_akt_15bis29: Double,
    val dauer_akt_30bis59: Double,
    val dauer_akt_60bis119: Double,
    val dauer_akt_120bis179: Double,
    val dauer_akt_180bis239: Double,
    val beruf_vollzeit: Double,
    val beruf_teilzeit: Double,
    val beruf_schueler: Double,
    val tag_fr: Double,
    val tag_sa: Double,
    val tag_so: Double,
    val alter_10bis17: Double,
    val alter_18bis25: Double,
)

/**
 * Parameters of the legacy actiTopp model 98A, one set of coefficients per alternative.
 */
data class ShoppingPurposeParameters(
    val privateBusiness: ShoppingPurposeCoefficients,
    val shoppingDaily: ShoppingPurposeCoefficients,
    val shoppingOther: ShoppingPurposeCoefficients,
)

/** Values copied from legacy mobiTopp `config/parameters/actitopp_purposes/98AParams.csv`. */
@Suppress("MagicNumber")
val defaultShoppingPurposeParameters = ShoppingPurposeParameters(
    // legacy activity type 11 (PRIVATE_BUSINESS) (reference alternative)
    privateBusiness = ShoppingPurposeCoefficients(
        grundnutzen = 0.0,
        male = 0.0,
        dauer_akt_1bis14 = 0.0,
        dauer_akt_15bis29 = 0.0,
        dauer_akt_30bis59 = 0.0,
        dauer_akt_60bis119 = 0.0,
        dauer_akt_120bis179 = 0.0,
        dauer_akt_180bis239 = 0.0,
        beruf_vollzeit = 0.0,
        beruf_teilzeit = 0.0,
        beruf_schueler = 0.0,
        tag_fr = 0.0,
        tag_sa = 0.0,
        tag_so = 0.0,
        alter_10bis17 = 0.0,
        alter_18bis25 = 0.0,
    ),
    // legacy activity type 41 (SHOPPING_DAILY)
    shoppingDaily = ShoppingPurposeCoefficients(
        grundnutzen = -1.2079,
        male = -0.3353,
        dauer_akt_1bis14 = 2.1203,
        dauer_akt_15bis29 = 2.6114,
        dauer_akt_30bis59 = 2.2749,
        dauer_akt_60bis119 = 1.5104,
        dauer_akt_120bis179 = 0.8072,
        dauer_akt_180bis239 = 0.6660,
        beruf_vollzeit = -0.0259,
        beruf_teilzeit = 0.1606,
        beruf_schueler = -0.0465,
        tag_fr = 0.4353,
        tag_sa = 1.3301,
        tag_so = -1.3211,
        alter_10bis17 = -0.6982,
        alter_18bis25 = -0.6447,
    ),
    // legacy activity type 42 (SHOPPING_OTHER)
    shoppingOther = ShoppingPurposeCoefficients(
        grundnutzen = -0.6227,
        male = -0.1664,
        dauer_akt_1bis14 = 0.5534,
        dauer_akt_15bis29 = 0.6976,
        dauer_akt_30bis59 = 0.4916,
        dauer_akt_60bis119 = 0.4282,
        dauer_akt_120bis179 = 0.3771,
        dauer_akt_180bis239 = 0.5062,
        beruf_vollzeit = 0.3125,
        beruf_teilzeit = 0.2682,
        beruf_schueler = 0.3464,
        tag_fr = 0.2791,
        tag_sa = 1.1022,
        tag_so = -0.9818,
        alter_10bis17 = 0.0893,
        alter_18bis25 = 0.0951,
    ),
)

/**
 * Legacy actiTopp model 98A: refines the actiTopp activity type SHOPPING into a detailed
 * mobiTopp activity type. The activity types of the alternatives are passed in, so that the model can be used
 * with the project specific [ActivityType]s. Legacy codes of the alternatives:
 * - [privateBusinessType]: 11 (PRIVATE_BUSINESS)
 * - [shoppingDailyType]: 41 (SHOPPING_DAILY)
 * - [shoppingOtherType]: 42 (SHOPPING_OTHER)
 */
fun shoppingPurposeModel(
    privateBusinessType: ActivityType,
    shoppingDailyType: ActivityType,
    shoppingOtherType: ActivityType,
    parameters: ShoppingPurposeParameters = defaultShoppingPurposeParameters,
): FixedChoiceModel<ActivityType, DetailedPurposeSituation> =
    DiscreteStructure<ActivityType, DetailedPurposeSituation, ShoppingPurposeParameters> {
        option(privateBusinessType, { privateBusiness }) { _, sit -> utility(sit) }
        option(shoppingDailyType, { shoppingDaily }) { _, sit -> utility(sit) }
        option(shoppingOtherType, { shoppingOther }) { _, sit -> utility(sit) }
    }.multinomialLogit("legacy actiTopp 98A: detailed purpose of SHOPPING activities")
        .build(parameters)

private fun ShoppingPurposeCoefficients.utility(sit: DetailedPurposeSituation): Double =
    grundnutzen +
        sit.isMale * male +
        sit.hasDurationInMinutes(1, 14) * dauer_akt_1bis14 +
        sit.hasDurationInMinutes(15, 29) * dauer_akt_15bis29 +
        sit.hasDurationInMinutes(30, 59) * dauer_akt_30bis59 +
        sit.hasDurationInMinutes(60, 119) * dauer_akt_60bis119 +
        sit.hasDurationInMinutes(120, 179) * dauer_akt_120bis179 +
        sit.hasDurationInMinutes(180, 239) * dauer_akt_180bis239 +
        sit.isFulltimeEmployed * beruf_vollzeit +
        sit.isParttimeEmployed * beruf_teilzeit +
        sit.isPupil * beruf_schueler +
        sit.isFriday * tag_fr +
        sit.isSaturday * tag_sa +
        sit.isSunday * tag_so +
        sit.isAged(10, 17) * alter_10bis17 +
        sit.isAged(18, 25) * alter_18bis25
