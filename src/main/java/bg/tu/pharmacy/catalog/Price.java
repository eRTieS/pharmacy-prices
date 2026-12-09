package bg.tu.pharmacy.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** The price of one medicine in one pharmacy; links the two tables. */
@Entity
public class Price {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pharmacy_id")
    private Pharmacy pharmacy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicine_id")
    private Medicine medicine;

    private BigDecimal price;
    private BigDecimal oldPrice;
    private String currency;
    private boolean available;
    /** The product title as the pharmacy's website shows it. */
    private String listingName;
    private String productUrl;
    private LocalDateTime scrapedAt;

    protected Price() {
    }

    public Long getId() {
        return id;
    }

    public Pharmacy getPharmacy() {
        return pharmacy;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getOldPrice() {
        return oldPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getListingName() {
        return listingName;
    }

    public String getProductUrl() {
        return productUrl;
    }

    public LocalDateTime getScrapedAt() {
        return scrapedAt;
    }
}
