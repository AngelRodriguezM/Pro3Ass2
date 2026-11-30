package dk.via.pro3.station.local;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LocalAnimalRepository extends JpaRepository<LocalAnimal, Integer>
{
}
