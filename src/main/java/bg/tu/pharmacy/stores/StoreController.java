package bg.tu.pharmacy.stores;

import bg.tu.pharmacy.stores.StoreDtos.StoreDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class StoreController {

    private final StoreService service;

    public StoreController(StoreService service) {
        this.service = service;
    }

    @GetMapping("/cities")
    public List<CitySummary> cities() {
        return service.listCities();
    }

    /** GET /api/cities/1451/stores?openNow=true */
    @GetMapping("/cities/{id}/stores")
    public List<StoreDto> storesInCity(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean openNow) {
        return service.findStores(id, null, openNow);
    }

    /** GET /api/pharmacies/64/stores?cityId=1451 */
    @GetMapping("/pharmacies/{id}/stores")
    public List<StoreDto> storesOfPharmacy(@PathVariable Long id,
                                           @RequestParam(required = false) Long cityId,
                                           @RequestParam(defaultValue = "false") boolean openNow) {
        return service.findStores(cityId, id, openNow);
    }

    /** GET /api/stores?cityId=&pharmacyId=&openNow= (all filters optional) */
    @GetMapping("/stores")
    public List<StoreDto> stores(@RequestParam(required = false) Long cityId,
                                 @RequestParam(required = false) Long pharmacyId,
                                 @RequestParam(defaultValue = "false") boolean openNow) {
        return service.findStores(cityId, pharmacyId, openNow);
    }

    @GetMapping("/stores/{id}")
    public StoreDto store(@PathVariable Long id) {
        return service.getStore(id);
    }
}
