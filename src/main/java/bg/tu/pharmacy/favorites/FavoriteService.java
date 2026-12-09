package bg.tu.pharmacy.favorites;

import bg.tu.pharmacy.auth.AppUser;
import bg.tu.pharmacy.auth.AppUserRepository;
import bg.tu.pharmacy.catalog.CatalogService;
import bg.tu.pharmacy.catalog.Medicine;
import bg.tu.pharmacy.catalog.MedicineRepository;
import bg.tu.pharmacy.catalog.MedicineSummary;
import bg.tu.pharmacy.web.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** A user's favourite medicines: rows in the favorite join table, managed through AppUser.favorites. */
@Service
@Transactional
public class FavoriteService {

    private final AppUserRepository users;
    private final MedicineRepository medicines;
    private final CatalogService catalog;

    public FavoriteService(AppUserRepository users, MedicineRepository medicines, CatalogService catalog) {
        this.users = users;
        this.medicines = medicines;
        this.catalog = catalog;
    }

    @Transactional(readOnly = true)
    public List<MedicineSummary> list(String username) {
        Set<Long> ids = user(username).getFavorites().stream().map(Medicine::getId).collect(Collectors.toSet());
        return catalog.summariesOf(ids);
    }

    /** Adding a medicine that is already a favourite changes nothing. */
    public void add(String username, Long medicineId) {
        Medicine medicine = medicines.findById(medicineId)
                .orElseThrow(() -> new NotFoundException("Medicine " + medicineId + " not found"));
        user(username).getFavorites().add(medicine);   // Hibernate inserts the favorite row on commit
    }

    public void remove(String username, Long medicineId) {
        if (!medicines.existsById(medicineId)) {
            throw new NotFoundException("Medicine " + medicineId + " not found");
        }
        user(username).getFavorites().removeIf(m -> m.getId().equals(medicineId));   // deletes the row
    }

    private AppUser user(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User " + username + " not found"));
    }
}
