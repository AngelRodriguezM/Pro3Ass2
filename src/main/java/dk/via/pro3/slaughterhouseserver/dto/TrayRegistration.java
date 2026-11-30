package dk.via.pro3.slaughterhouseserver.dto;

/** Sent by station 2 when a new tray is taken into use. */
public record TrayRegistration(int trayId, int partTypeId, int maxWeightCapacity)
{
}
