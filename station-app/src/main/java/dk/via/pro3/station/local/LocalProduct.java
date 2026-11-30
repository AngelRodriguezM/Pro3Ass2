package dk.via.pro3.station.local;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A product packed at station 3, with references to the trays its parts came from. */
@Entity
@Table(name = "local_product")
public class LocalProduct
{
  @Id
  private int productId;
  private int productTypeId;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "local_product_tray", joinColumns = @JoinColumn(name = "product_id"))
  @Column(name = "tray_id")
  private List<Integer> trayIds = new ArrayList<>();

  private LocalDateTime packedAt;

  protected LocalProduct()
  {
  }

  public LocalProduct(int productId, int productTypeId, List<Integer> trayIds, LocalDateTime packedAt)
  {
    this.productId = productId;
    this.productTypeId = productTypeId;
    this.trayIds = new ArrayList<>(trayIds);
    this.packedAt = packedAt;
  }

  public int getProductId() { return productId; }
  public int getProductTypeId() { return productTypeId; }
  public List<Integer> getTrayIds() { return trayIds; }
  public LocalDateTime getPackedAt() { return packedAt; }
}
