package bg.tu.pharmacy.stores;

import bg.tu.pharmacy.catalog.CatalogDtos.PharmacyRef;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class StoreDtos {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private StoreDtos() {
    }

    public record CityRef(Long id, String name, String nameBg) {
    }

    /** Opening hours for one weekday; open24Hours is true when opensAt = closesAt. */
    public record HoursDto(DayOfWeek day, String opensAt, String closesAt, boolean open24Hours) {
        static HoursDto of(WorkingHours h) {
            return new HoursDto(DayOfWeek.of(h.getDayOfWeek()), h.getOpensAt().format(HH_MM),
                    h.getClosesAt().format(HH_MM), h.isOpen24Hours());
        }
    }

    public record StoreDto(Long id, PharmacyRef pharmacy, CityRef city, String address, String phone,
                           double latitude, double longitude, boolean openNow, List<HoursDto> hours) {
        static StoreDto of(Store s, LocalDateTime now) {
            City c = s.getCity();
            return new StoreDto(s.getId(), PharmacyRef.of(s.getPharmacy()), new CityRef(c.getId(), c.getName(), c.getNameBg()),
                    s.getAddress(), s.getPhone(), s.getLatitude(), s.getLongitude(), s.isOpenAt(now),
                    s.getHours().stream().map(HoursDto::of).toList());
        }
    }
}
