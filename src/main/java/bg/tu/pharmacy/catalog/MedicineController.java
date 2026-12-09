package bg.tu.pharmacy.catalog;

import bg.tu.pharmacy.catalog.CatalogDtos.AlternativeDto;
import bg.tu.pharmacy.catalog.CatalogDtos.MedicineDto;
import bg.tu.pharmacy.catalog.CatalogDtos.OfferDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final CatalogService catalog;

    public MedicineController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<MedicineSummary> list(@RequestParam(required = false) String search) {
        return catalog.listMedicines(search);
    }

    @GetMapping("/{id}")
    public MedicineDto get(@PathVariable Long id) {
        return catalog.getMedicine(id);
    }

    /** GET /api/medicines/4/prices or /api/medicines/4/prices?cityId=1451 */
    @GetMapping("/{id}/prices")
    public List<OfferDto> prices(@PathVariable Long id, @RequestParam(required = false) Long cityId) {
        return catalog.pricesForMedicine(id, cityId);
    }

    @GetMapping("/{id}/alternatives")
    public List<AlternativeDto> alternatives(@PathVariable Long id) {
        return catalog.alternatives(id);
    }
}
