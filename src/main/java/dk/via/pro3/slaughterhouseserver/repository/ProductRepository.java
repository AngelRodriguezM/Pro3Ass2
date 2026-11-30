package dk.via.pro3.slaughterhouseserver.repository;

import dk.via.pro3.slaughterhouseserver.Entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Integer>
{
}
