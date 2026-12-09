package bg.tu.pharmacy.catalog;

import bg.tu.pharmacy.catalog.CatalogDtos.IngredientDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    private final CatalogService catalog;

    public IngredientController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<IngredientDto> list() {
        return catalog.listIngredients();
    }

    @GetMapping("/{id}/medicines")
    public List<MedicineSummary> medicines(@PathVariable Long id) {
        return catalog.medicinesWithIngredient(id);
    }
}
