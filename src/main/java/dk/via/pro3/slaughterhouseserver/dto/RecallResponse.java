package dk.via.pro3.slaughterhouseserver.dto;

import java.util.List;

/** Everything that has to be recalled because of one animal. */
public record RecallResponse(int animalId, List<Integer> productIds)
{
}
