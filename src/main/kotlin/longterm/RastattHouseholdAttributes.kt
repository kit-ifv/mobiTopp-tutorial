package longterm

import edu.kit.ifv.domain.shared.enums.areatype.RegioStaR7
import edu.kit.ifv.domain.shared.enums.areatype.RegionType
import edu.kit.ifv.domain.shared.enums.household.EconomicStatus
import edu.kit.ifv.domain.shared.enums.household.HouseholdType
import edu.kit.ifv.domain.shared.location.LocationId
import edu.kit.ifv.domain.shared.location.StandardLocation
import edu.kit.ifv.domain.synthesis.attributes.household.MaximumHouseholdAttributes
import edu.kit.ifv.units.Currency

data class RastattHouseholdAttributes constructor(
    val householdId: Long,
    override val income: Currency,
    override val type: HouseholdType,
    override var amountOfCars: Int,
    val householdIncomeClass: Int,
    override var economicStatus: EconomicStatus = EconomicStatus.MIDDLE
): MaximumHouseholdAttributes {

    // Fields that get set during the simulation and are not known beforehand. 
    override var location: LocationId = StandardLocation.LOCATION_UNKNOWN.id



    lateinit var regioStar : RegioStaR7

    /** The region type of the home zone, set together with [regioStar]; the location is only an id. */
    lateinit var homeRegionType: RegionType
}
