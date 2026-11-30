package dk.via.pro3.station.cutting;

public record TrayStatus(int trayId, int partTypeId, int maxWeightCapacity, long currentWeight)
{
}
