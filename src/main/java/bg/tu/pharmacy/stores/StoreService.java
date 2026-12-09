package bg.tu.pharmacy.stores;

import bg.tu.pharmacy.catalog.PharmacyRepository;
import bg.tu.pharmacy.stores.StoreDtos.StoreDto;
import bg.tu.pharmacy.web.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StoreService {

    private final StoreRepository stores;
    private final CityRepository cities;
    private final PharmacyRepository pharmacies;
    private final Clock clock;

    public StoreService(StoreRepository stores, CityRepository cities, PharmacyRepository pharmacies, Clock clock) {
        this.stores = stores;
        this.cities = cities;
        this.pharmacies = pharmacies;
        this.clock = clock;
    }

    public List<CitySummary> listCities() {
        return cities.findAllSummaries();
    }

    /** Stores filtered by city and/or pharmacy (null = any); openNow keeps only stores open at this moment. */
    public List<StoreDto> findStores(Long cityId, Long pharmacyId, boolean openNow) {
        if (cityId != null && !cities.existsById(cityId)) {
            throw new NotFoundException("City " + cityId + " not found");
        }
        if (pharmacyId != null && !pharmacies.existsById(pharmacyId)) {
            throw new NotFoundException("Pharmacy " + pharmacyId + " not found");
        }
        LocalDateTime now = LocalDateTime.now(clock);
        return stores.search(cityId, pharmacyId).stream()
                .filter(s -> !openNow || s.isOpenAt(now))
                .map(s -> StoreDto.of(s, now))
                .toList();
    }

    public StoreDto getStore(Long id) {
        return stores.findWithDetailsById(id)
                .map(s -> StoreDto.of(s, LocalDateTime.now(clock)))
                .orElseThrow(() -> new NotFoundException("Store " + id + " not found"));
    }
}
