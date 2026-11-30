package dk.via.pro3.station.cutting;

/** Input at station 2: one part cut from an animal, put into a tray. */
public record PartRequest(int partId, int animalId, int partTypeId, int trayId, int weight)
{
}
