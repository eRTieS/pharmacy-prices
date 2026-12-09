package bg.tu.pharmacy.stores;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalTime;

/** When a store is open on one weekday. */
@Entity
public class WorkingHours {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id")
    private Store store;

    /** 1 = Monday ... 7 = Sunday, like java.time.DayOfWeek. */
    private int dayOfWeek;
    private LocalTime opensAt;
    private LocalTime closesAt;

    protected WorkingHours() {
    }

    public boolean isOpen24Hours() {
        return opensAt.equals(closesAt);
    }

    public boolean isOpenAt(LocalTime time) {
        return covers(opensAt, closesAt, time);
    }

    /** Equal times mean open all day; closing before opening means the store closes after midnight. */
    static boolean covers(LocalTime opens, LocalTime closes, LocalTime time) {
        if (opens.equals(closes)) {
            return true;
        }
        if (opens.isBefore(closes)) {
            return !time.isBefore(opens) && time.isBefore(closes);
        }
        return !time.isBefore(opens) || time.isBefore(closes);
    }

    public Long getId() {
        return id;
    }

    public Store getStore() {
        return store;
    }

    public int getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getOpensAt() {
        return opensAt;
    }

    public LocalTime getClosesAt() {
        return closesAt;
    }
}
