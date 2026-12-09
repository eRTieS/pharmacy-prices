package bg.tu.pharmacy.catalog;

import bg.tu.pharmacy.catalog.CatalogDtos.AlternativeDto;
import bg.tu.pharmacy.catalog.CatalogDtos.IngredientDto;
import bg.tu.pharmacy.catalog.CatalogDtos.MedicineDto;
import bg.tu.pharmacy.catalog.CatalogDtos.OfferDto;
import bg.tu.pharmacy.catalog.CatalogDtos.PharmacyDto;
import bg.tu.pharmacy.stores.CityRepository;
import bg.tu.pharmacy.web.NotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final MedicineRepository medicines;
    private final PharmacyRepository pharmacies;
    private final PriceRepository prices;
    private final IngredientRepository ingredients;
    private final CityRepository cities;

    public CatalogService(MedicineRepository medicines, PharmacyRepository pharmacies, PriceRepository prices,
                          IngredientRepository ingredients, CityRepository cities) {
        this.medicines = medicines;
        this.pharmacies = pharmacies;
        this.prices = prices;
        this.ingredients = ingredients;
        this.cities = cities;
    }

    /**
     * Medicines with their price range. {@code search} matches the English or Bulgarian name, case-insensitively.
     * The filter runs in Java because SQLite's lower()/LIKE only fold ASCII, not Cyrillic.
     */
    public List<MedicineSummary> listMedicines(String search) {
        List<MedicineSummary> all = medicines.findAllSummaries();
        if (search == null || search.isBlank()) {
            return all;
        }
        String needle = search.strip().toLowerCase(Locale.ROOT);
        return all.stream()
                .filter(m -> m.name().toLowerCase(Locale.ROOT).contains(needle)
                        || m.nameBg().toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }

    /** Price summaries of the given medicines, in the usual name order. */
    public List<MedicineSummary> summariesOf(Collection<Long> medicineIds) {
        return medicines.findAllSummaries().stream().filter(m -> medicineIds.contains(m.id())).toList();
    }

    public MedicineDto getMedicine(Long id) {
        return MedicineDto.of(findMedicine(id));
    }

    /**
     * Prices of one medicine across pharmacies, cheapest first.
     * With {@code cityId}, only pharmacies that have a store in that city.
     */
    public List<OfferDto> pricesForMedicine(Long medicineId, Long cityId) {
        findMedicine(medicineId);
        if (cityId == null) {
            return prices.findByMedicineIdOrderByPriceAsc(medicineId).stream().map(OfferDto::of).toList();
        }
        if (!cities.existsById(cityId)) {
            throw new NotFoundException("City " + cityId + " not found");
        }
        return prices.findByMedicineIdInCity(medicineId, cityId).stream().map(OfferDto::of).toList();
    }

    /**
     * Other medicines with at least one active ingredient in common: medicine -> its ingredients -> their medicines.
     * Most shared ingredients first, then cheapest. Strength and pack differ, so this is not medical advice.
     */
    public List<AlternativeDto> alternatives(Long medicineId) {
        Medicine medicine = findMedicine(medicineId);
        Map<Long, List<String>> shared = new LinkedHashMap<>();
        for (Ingredient ingredient : medicine.getIngredients()) {
            for (Medicine other : ingredient.getMedicines()) {
                if (!other.getId().equals(medicineId)) {
                    shared.computeIfAbsent(other.getId(), k -> new ArrayList<>()).add(ingredient.getName());
                }
            }
        }
        Comparator<AlternativeDto> order = Comparator
                .comparing((AlternativeDto a) -> a.sharedIngredients().size()).reversed()
                .thenComparing(a -> a.medicine().lowestPrice(), Comparator.nullsLast(Comparator.<BigDecimal>naturalOrder()));
        return summariesOf(shared.keySet()).stream()
                .map(s -> new AlternativeDto(s, shared.get(s.id())))
                .sorted(order)
                .toList();
    }

    public List<IngredientDto> listIngredients() {
        return ingredients.findAll(Sort.by("name")).stream().map(IngredientDto::of).toList();
    }

    /** Medicines containing one ingredient (the many-to-many seen from the ingredient side). */
    public List<MedicineSummary> medicinesWithIngredient(Long ingredientId) {
        Ingredient ingredient = ingredients.findById(ingredientId)
                .orElseThrow(() -> new NotFoundException("Ingredient " + ingredientId + " not found"));
        Set<Long> ids = ingredient.getMedicines().stream().map(Medicine::getId).collect(Collectors.toSet());
        return summariesOf(ids);
    }

    public List<PharmacyDto> listPharmacies() {
        return pharmacies.findAll(Sort.by("name")).stream().map(PharmacyDto::of).toList();
    }

    public PharmacyDto getPharmacy(Long id) {
        return pharmacies.findById(id).map(PharmacyDto::of)
                .orElseThrow(() -> new NotFoundException("Pharmacy " + id + " not found"));
    }

    /** Every tracked medicine one pharmacy sells, with its price there. */
    public List<OfferDto> pricesInPharmacy(Long pharmacyId) {
        if (!pharmacies.existsById(pharmacyId)) {
            throw new NotFoundException("Pharmacy " + pharmacyId + " not found");
        }
        return prices.findByPharmacyIdOrderByMedicineNameAsc(pharmacyId).stream().map(OfferDto::of).toList();
    }

    private Medicine findMedicine(Long id) {
        return medicines.findById(id).orElseThrow(() -> new NotFoundException("Medicine " + id + " not found"));
    }
}
