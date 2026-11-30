package dk.via.pro3.slaughterhouseserver.dto;

import java.time.LocalDateTime;

public record PartView(int partId, int animalId, int partTypeId, int trayId,
                       int weight, LocalDateTime registeredAt)
{
}
