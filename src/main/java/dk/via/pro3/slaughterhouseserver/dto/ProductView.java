package dk.via.pro3.slaughterhouseserver.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProductView(int productId, int productTypeId, List<Integer> trayIds,
                          LocalDateTime packedAt, LocalDateTime registeredAt)
{
}
