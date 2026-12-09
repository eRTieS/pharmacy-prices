package bg.tu.pharmacy.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Pharmacy {

    @Id
    private Long id;
    private String name;
    private String nameBg;
    private String website;

    protected Pharmacy() {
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

    public String getWebsite() {
        return website;
    }
}
