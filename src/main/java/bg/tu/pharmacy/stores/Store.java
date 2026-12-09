package bg.tu.pharmacy.stores;

import bg.tu.pharmacy.catalog.Pharmacy;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A physical shop of a pharmacy chain. */
@Entity
public class Store {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pharmacy_id")
    private Pharmacy pharmacy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_id")
    private City city;

    private String address;
    private String phone;
    private double latitude;
    private double longitude;

    /** One-to-many: up to 7 rows, one per weekday. mappedBy = the field in WorkingHours that holds the FK. */
    @OneToMany(mappedBy = "store")
    @OrderBy("dayOfWeek")
    private List<WorkingHours> hours = new ArrayList<>();

    protected Store() {
    }

    /** Open at the given local date-time? Stores without hours for that day count as closed. */
    public boolean isOpenAt(LocalDateTime when) {
        int day = when.getDayOfWeek().getValue();
        return hours.stream().anyMatch(h -> h.getDayOfWeek() == day && h.isOpenAt(when.toLocalTime()));
    }

    public Long getId() {
        return id;
    }

    public Pharmacy getPharmacy() {
        return pharmacy;
    }

    public City getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public List<WorkingHours> getHours() {
        return hours;
    }
}
