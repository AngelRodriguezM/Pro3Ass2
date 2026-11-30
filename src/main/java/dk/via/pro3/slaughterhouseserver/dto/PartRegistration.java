package dk.via.pro3.slaughterhouseserver.dto;

import java.time.LocalDateTime;

/** Sent by station 2 for every part cut from an animal. */
public record PartRegistration(int partId, int animalId, int partTypeId,
                               int trayId, int weight, LocalDateTime registeredAt)
{
}
