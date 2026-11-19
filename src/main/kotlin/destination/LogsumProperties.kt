package destination


import edu.kit.ifv.domain.shared.location.Impedance
import edu.kit.ifv.domain.simulation.behavior.availability.ModeAvailabilityModel
import edu.kit.ifv.domain.simulation.behavior.destinationchoice.DestinationAlternative
import edu.kit.ifv.domain.simulation.behavior.modechoice.ModeChoiceCharacteristics
import util.bike
import util.bikesharing
import util.car
import util.passenger
import util.pedestrian
import util.publictransport
import util.times
import kotlin.math.exp
import kotlin.math.ln

// Logsums of the destination choice, following the legacy (regiomove) destination choice model:
// - PT logsum: the "environmental" modes pedestrian, bike, pt (and bike sharing)
// - drive logsum: car driver (only with a car available) and car passenger
// The -50 penalty applies if none of the modes of a logsum is available (e.g. a destination that cannot be reached
// with these modes).

context(parameters: DestinationChoiceParameters, modeAvailabilityModel: ModeAvailabilityModel, impedance: Impedance)
val DestinationAlternative.logsumDestPt: Double get() =
    ln(
        exp(utilityPed) +
                exp(utilityBike) +
                exp(utilityPut) +
                isBikesharingAvailable * exp(utilityBikeSharing)
    ) + if (isPedAvailable || isBikeAvailable || isPutAvailable) {
        // as in the legacy model, ped, bike and pt are part of the sum without availability check
        0.0
    } else {
        -50.0
    }

context(parameters: DestinationChoiceParameters, modeAvailabilityModel: ModeAvailabilityModel, impedance: Impedance)
val DestinationAlternative.logsumDestDrive: Double get() =
    ln(
        isCarAvailable * exp(utilityCarDriver) +
                exp(utilityCarPassenger)
        // no car sharing
    ) + if (isCarAvailable || isPassengerAvailable) 0.0 else -50.0

context(parameters: DestinationChoiceParameters, modeAvailabilityModel: ModeAvailabilityModel, impedance: Impedance)
val DestinationAlternative.logsumFixDestPt: Double get() =
    ln(
        exp(utilityFixPed) +
                exp(utilityFixBike) +
                exp(utilityFixPut) +
                isBikesharingAvailable * exp(utilityFixBikeSharing)
    ) + if (isPedAvailable || isBikeAvailable || isPutAvailable || isBikesharingAvailable) {
        0.0
    } else {
        -50.0
    }

context(parameters: DestinationChoiceParameters, modeAvailabilityModel: ModeAvailabilityModel, impedance: Impedance)
val DestinationAlternative.logsumFixDestDrive: Double get() =
    ln(
        isCarAvailable * exp(utilityFixCarDriver) +
                exp(utilityFixCarPassenger)
        // no car sharing
    ) + if (isCarAvailable || isPassengerAvailable) 0.0 else -50.0

// The mode utilities of the logsums use the mode parameters (asc_*, b_tt_*, b_cost) of DestinationChoiceParameters,
// passed as context parameter (the receiver of the destination choice structure).

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityPed: Double get() = with(parameters) {
    2.0 + asc_ped + b_tt_ped * travelTimeMinutes(pedestrian)
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityBike: Double get() = with(parameters) {
    2.0 + asc_bike + b_tt_bike * travelTimeMinutes(bike)
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityPut: Double get() = with(parameters) {
    // PT cost is 0 for persons with a commuter ticket (as in the mode choice model)
    2 + asc_put + b_tt_put * travelTimeMinutes(publictransport) +
        b_cost * (if (hasCommuterTicket) 0.0 else travelCostEuro(publictransport))
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityCarPassenger: Double get() = with(parameters) {
    2.0 + asc_car_p + b_tt_car_p * (3.0 + travelTimeMinutes(passenger))
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityCarDriver: Double get() = with(parameters) {
    2 + asc_car_d + b_tt_car_d * travelTimeMinutes(car) + b_cost * travelCostEuro(car)
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityBikeSharing: Double get() = with(parameters) {
    2 + asc_bs + b_tt_bike * travelTimeMinutes(bikesharing) + b_cost * travelCostEuro(bikesharing)
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityFixPed: Double get() = with(parameters) {
    2.0 + asc_ped + b_tt_ped * travelTimeMinutesToFixed(pedestrian)
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityFixBike: Double get() = with(parameters) {
    2.0 + asc_bike + b_tt_bike * travelTimeMinutesToFixed(bike)
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityFixPut: Double get() = with(parameters) {
    // PT cost is 0 for persons with a commuter ticket (as in the mode choice model)
    2.0 + asc_put + b_tt_put * travelTimeMinutesToFixed(publictransport) +
        b_cost * (if (hasCommuterTicket) 0.0 else travelCostEuroToFixed(publictransport))
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityFixCarPassenger: Double get() = with(parameters) {
    2.0 + asc_car_p + b_tt_car_p * (3.0 + travelTimeMinutesToFixed(passenger))
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityFixCarDriver: Double get() = with(parameters) {
    2.0 + asc_car_d + b_tt_car_d * travelTimeMinutesToFixed(car) + b_cost * travelCostEuroToFixed(car)
}

context(parameters: DestinationChoiceParameters, impedance: Impedance)
private val DestinationAlternative.utilityFixBikeSharing: Double get() = with(parameters) {
    2 + asc_bs + b_tt_bike * travelTimeMinutesToFixed(bikesharing) + b_cost * travelCostEuroToFixed(bikesharing)
}

