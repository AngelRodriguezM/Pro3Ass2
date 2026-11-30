package dk.via.pro3.station.registration;

import java.time.LocalDateTime;

/** Input at station 1. arrivalTime is optional (defaults to now). */
public record AnimalRequest(int id, int weight, int supplierId, LocalDateTime arrivalTime)
{
}
