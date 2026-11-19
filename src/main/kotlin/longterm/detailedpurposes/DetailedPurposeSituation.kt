package longterm.detailedpurposes

import edu.kit.ifv.domain.shared.enums.person.Employment
import edu.kit.ifv.domain.shared.enums.person.Sex
import java.time.DayOfWeek
import kotlin.time.Duration

/**
 * Choice situation of the detailed purpose models (legacy actiTopp models 98A, 98B and 98C),
 * which refine the coarse actiTopp activity types WORK, SHOPPING and LEISURE of a single activity
 * into detailed mobiTopp activity types.
 *
 * @property sex sex of the person performing the activity
 * @property age age of the person in years
 * @property employment employment of the person
 * @property dayOfWeek day of the week the activity takes place
 * @property duration duration of the activity
 * @property isFirstActivityOfDay whether the activity is the first (out of home) activity of the day
 * @property isFirstActivityInTour whether the activity is the first activity of its tour
 */
data class DetailedPurposeSituation(
    val sex: Sex,
    val age: Int,
    val employment: Employment,
    val dayOfWeek: DayOfWeek,
    val duration: Duration,
    val isFirstActivityOfDay: Boolean,
    val isFirstActivityInTour: Boolean,
) {
    val isMale: Boolean get() = sex == Sex.MALE

    // employment groups follow the actiToppNG semantics (see actiToppNG Employment)
    val isFulltimeEmployed: Boolean get() = employment == Employment.FULLTIME
    val isParttimeEmployed: Boolean get() = employment == Employment.PARTTIME || employment == Employment.MARGINAL
    val isPupil: Boolean get() = employment in pupilTypes
    val isApprentice: Boolean get() = employment == Employment.EDUCATION

    val isFriday: Boolean get() = dayOfWeek == DayOfWeek.FRIDAY
    val isSaturday: Boolean get() = dayOfWeek == DayOfWeek.SATURDAY
    val isSunday: Boolean get() = dayOfWeek == DayOfWeek.SUNDAY

    /** Age between [from] and [to] years (both inclusive). */
    fun isAged(from: Int, to: Int): Boolean = age in from..to

    /** Duration between [from] and [to] minutes (both inclusive), e.g. legacy `dauer_akt_1bis14`. */
    fun hasDurationInMinutes(from: Long, to: Long): Boolean = duration.inWholeMinutes in from..to

    private companion object {
        val pupilTypes = setOf(Employment.STUDENT, Employment.STUDENT_PRIMARY, Employment.STUDENT_SECONDARY)
    }
}

internal operator fun Boolean.times(value: Double): Double = if (this) value else 0.0
