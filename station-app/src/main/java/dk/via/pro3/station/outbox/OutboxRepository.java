package dk.via.pro3.station.outbox;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxMessage, Long>
{
  List<OutboxMessage> findByStatusOrderByIdAsc(OutboxStatus status);

  List<OutboxMessage> findByStatusNotOrderByIdAsc(OutboxStatus status);

  long countByStatus(OutboxStatus status);
}
