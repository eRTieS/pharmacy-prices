package bg.tu.pharmacy.favorites;

import bg.tu.pharmacy.catalog.MedicineSummary;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

/**
 * The logged-in user's favourites. "me" is whoever the JWT belongs to:
 * Spring puts the token's subject (the username) into {@link Principal}.
 */
@RestController
@RequestMapping("/api/me/favorites")
public class FavoriteController {

    private final FavoriteService favorites;

    public FavoriteController(FavoriteService favorites) {
        this.favorites = favorites;
    }

    @GetMapping
    public List<MedicineSummary> list(Principal principal) {
        return favorites.list(principal.getName());
    }

    @PostMapping("/{medicineId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(Principal principal, @PathVariable Long medicineId) {
        favorites.add(principal.getName(), medicineId);
    }

    @DeleteMapping("/{medicineId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Principal principal, @PathVariable Long medicineId) {
        favorites.remove(principal.getName(), medicineId);
    }
}
