package dk.via.pro3.station.packing;

import java.util.List;

/** Input at station 3: a packed product and the trays its parts were taken from. */
public record ProductRequest(int productId, int productTypeId, List<Integer> trayIds)
{
}
