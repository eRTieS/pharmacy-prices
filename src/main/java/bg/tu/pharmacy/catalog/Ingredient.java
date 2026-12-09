package bg.tu.pharmacy.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;

import java.util.LinkedHashSet;
import java.util.Set;

/** An active substance, e.g. paracetamol. */
@Entity
public class Ingredient {

    @Id
    private Long id;
    private String name;
    private String nameBg;

    /** The other side of Medicine.ingredients; mappedBy means Medicine owns the join table. */
    @ManyToMany(mappedBy = "ingredients")
    @OrderBy("name")
    private Set<Medicine> medicines = new LinkedHashSet<>();

    protected Ingredient() {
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

    public Set<Medicine> getMedicines() {
        return medicines;
    }
}
