package dk.via.pro3.slaughterhouseserver.dto;

import java.util.List;

public record TrayView(int trayId, Integer partTypeId, int maxWeightCapacity,
                       long currentWeight, List<Integer> partIds)
{
}
