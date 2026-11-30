package dk.via.pro3.station.local;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LocalPartRepository extends JpaRepository<LocalPart, Integer>
{
  @Query("SELECT COALESCE(SUM(p.weight), 0) FROM LocalPart p WHERE p.trayId = :trayId")
  long sumWeightByTrayId(@Param("trayId") int trayId);
}
