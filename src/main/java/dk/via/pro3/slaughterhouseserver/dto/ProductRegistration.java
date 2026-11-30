package dk.via.pro3.slaughterhouseserver.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Sent by station 3 for every packed product, with the trays its parts came from. */
public record ProductRegistration(int productId, int productTypeId,
                                  List<Integer> trayIds, LocalDateTime packedAt)
{
}
