package bg.tu.pharmacy.catalog;

import bg.tu.pharmacy.catalog.CatalogDtos.OfferDto;
import bg.tu.pharmacy.catalog.CatalogDtos.PharmacyDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pharmacies")
public class PharmacyController {

    private final CatalogService catalog;

    public PharmacyController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<PharmacyDto> list() {
        return catalog.listPharmacies();
    }

    @GetMapping("/{id}")
    public PharmacyDto get(@PathVariable Long id) {
        return catalog.getPharmacy(id);
    }

    @GetMapping("/{id}/prices")
    public List<OfferDto> prices(@PathVariable Long id) {
        return catalog.pricesInPharmacy(id);
    }
}
