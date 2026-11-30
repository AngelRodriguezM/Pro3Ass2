package dk.via.pro3.slaughterhouseserver.repository;

import dk.via.pro3.slaughterhouseserver.Entities.Part;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PartRepository extends JpaRepository<Part, Integer>
{
  @Query("SELECT COALESCE(SUM(p.weight), 0) FROM Part p WHERE p.tray.trayId = :trayId")
  long sumWeightByTrayId(@Param("trayId") int trayId);

  @Query("SELECT p.partId FROM Part p WHERE p.tray.trayId = :trayId ORDER BY p.partId")
  List<Integer> findPartIdsByTrayId(@Param("trayId") int trayId);
}
