package bg.tu.pharmacy.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;

import java.util.LinkedHashSet;
import java.util.Set;

/** One specific product: brand, strength and pack size (e.g. Benalgin 500 mg x 20 tablets). */
@Entity
public class Medicine {

    @Id
    private Long id;
    private String name;
    private String nameBg;
    private String strength;
    private String form;
    private int packSize;
    private String manufacturer;

    /** Many-to-many through the join table medicine_ingredient. This side owns the relation. */
    @ManyToMany
    @JoinTable(name = "medicine_ingredient",
            joinColumns = @JoinColumn(name = "medicine_id"),
            inverseJoinColumns = @JoinColumn(name = "ingredient_id"))
    @OrderBy("name")
    private Set<Ingredient> ingredients = new LinkedHashSet<>();

    protected Medicine() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getNameBg() {
        return nameBg;
    }

    public String getStrength() {
        return strength;
    }

    public String getForm() {
        return form;
    }

    public int getPackSize() {
        return packSize;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public Set<Ingredient> getIngredients() {
        return ingredients;
    }
}
