package bg.tu.pharmacy.stores;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class City {

    @Id
    private Long id;
    private String name;
    private String nameBg;

    protected City() {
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
}
