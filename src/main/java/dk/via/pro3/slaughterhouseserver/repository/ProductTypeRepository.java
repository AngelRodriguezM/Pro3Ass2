package dk.via.pro3.slaughterhouseserver.repository;

import dk.via.pro3.slaughterhouseserver.Entities.ProductType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductTypeRepository extends JpaRepository<ProductType, Integer>
{
}
