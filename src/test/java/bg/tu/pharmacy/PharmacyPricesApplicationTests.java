package bg.tu.pharmacy;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PharmacyPricesApplicationTests {

    /**
     * Every test run starts from an empty database file, filled by schema.sql and data.sql.
     * The tests use their own JWT secret, so they don't need JWT_SECRET to be set.
     */
    @DynamicPropertySource
    static void testSettings(DynamicPropertyRegistry registry) throws IOException {
        Path db = Files.createTempFile("pharmacy-test-", ".db");
        db.toFile().deleteOnExit();
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + db + "?foreign_keys=on");
        registry.add("app.jwt.secret", () -> "test-only-secret-0123456789abcdefghijklmnop");
    }

    @Autowired
    MockMvc mvc;

    /** Registers a new random user and returns "Bearer <token>". */
    private String newUserBearer() throws Exception {
        return "Bearer " + register("user-" + UUID.randomUUID().toString().substring(0, 8));
    }

    private String register(String username) throws Exception {
        String body = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "%s", "password": "secret-pass-1"}""".formatted(username)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private String getJson(String url, String bearer) throws Exception {
        return mvc.perform(get(url).header("Authorization", bearer))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void apiRequiresToken() throws Exception {
        mvc.perform(get("/api/medicines")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/stores/11265")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me/favorites")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/medicines").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerLoginAndBrowsePrices() throws Exception {
        String username = "user-" + UUID.randomUUID().toString().substring(0, 8);
        register(username);

        String loginBody = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "%s", "password": "secret-pass-1"}""".formatted(username)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String bearer = "Bearer " + JsonPath.read(loginBody, "$.token");

        mvc.perform(get("/api/medicines").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[*].pharmacyCount", everyItem(greaterThan(0))));

        // Bulgarian, mixed-case search
        mvc.perform(get("/api/medicines").param("search", "БЕНАЛГИН").header("Authorization", bearer))
                .andExpect(jsonPath("$[*].name", contains("Benalgin")));

        String prices = mvc.perform(get("/api/medicines/4/prices").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].medicine.name").value("Benalgin"))
                .andExpect(jsonPath("$[0].pharmacy.name").isString())
                .andReturn().getResponse().getContentAsString();
        List<Double> values = JsonPath.read(prices, "$[*].price");
        assertThat(values).isSorted();

        mvc.perform(get("/api/pharmacies").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThan(10)));

        mvc.perform(get("/api/medicines/999").header("Authorization", bearer))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void ingredientsAndAlternatives() throws Exception {
        String bearer = newUserBearer();

        mvc.perform(get("/api/medicines/4").header("Authorization", bearer))
                .andExpect(jsonPath("$.ingredients[*].name", hasItem("metamizole sodium")));

        // Benalgin and Analgin share metamizole
        mvc.perform(get("/api/medicines/4/alternatives").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].medicine.name").value("Analgin"))
                .andExpect(jsonPath("$[0].sharedIngredients", contains("metamizole sodium")));

        mvc.perform(get("/api/ingredients").header("Authorization", bearer))
                .andExpect(jsonPath("$", hasSize(11)));

        mvc.perform(get("/api/ingredients/3/medicines").header("Authorization", bearer))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("Analgin", "Benalgin")));

        mvc.perform(get("/api/ingredients/999/medicines").header("Authorization", bearer))
                .andExpect(status().isNotFound());
    }

    @Test
    void citiesStoresAndOpeningHours() throws Exception {
        String bearer = newUserBearer();

        String cities = getJson("/api/cities", bearer);
        assertThat((String) JsonPath.read(cities, "$[0].name")).isEqualTo("Sofia");
        assertThat((Integer) JsonPath.read(cities, "$[0].storeCount")).isEqualTo(150);
        Integer sofia = JsonPath.read(cities, "$[0].id");

        mvc.perform(get("/api/cities/{id}/stores", sofia).header("Authorization", bearer))
                .andExpect(jsonPath("$", hasSize(150)))
                .andExpect(jsonPath("$[*].city.name", everyItem(is("Sofia"))));

        mvc.perform(get("/api/cities/{id}/stores", sofia).param("openNow", "true").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].openNow", everyItem(is(true))));

        mvc.perform(get("/api/stores/11265").header("Authorization", bearer))
                .andExpect(jsonPath("$.city.name").value("Lyaskovets"))
                .andExpect(jsonPath("$.hours", hasSize(7)))
                .andExpect(jsonPath("$.hours[0].day").value("MONDAY"))
                .andExpect(jsonPath("$.hours[0].opensAt").value("08:00"))
                .andExpect(jsonPath("$.hours[0].closesAt").value("19:00"));

        mvc.perform(get("/api/pharmacies/64/stores").param("cityId", sofia.toString()).header("Authorization", bearer))
                .andExpect(jsonPath("$.length()", greaterThan(0)))
                .andExpect(jsonPath("$[*].pharmacy.id", everyItem(is(64))))
                .andExpect(jsonPath("$[*].city.name", everyItem(is("Sofia"))));

        // prices only from pharmacies with a store in Sofia: a non-empty subset of all prices
        List<Object> all = JsonPath.read(getJson("/api/medicines/4/prices", bearer), "$");
        List<Object> inSofia = JsonPath.read(
                getJson("/api/medicines/4/prices?cityId=" + sofia, bearer), "$");
        assertThat(inSofia).isNotEmpty().hasSizeLessThan(all.size());

        mvc.perform(get("/api/medicines/4/prices").param("cityId", "999999").header("Authorization", bearer))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/cities/999999/stores").header("Authorization", bearer))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/stores/1").header("Authorization", bearer))
                .andExpect(status().isNotFound());
    }

    @Test
    void favouritesBelongToTheLoggedInUser() throws Exception {
        String alice = newUserBearer();
        String bob = newUserBearer();

        mvc.perform(post("/api/me/favorites/4").header("Authorization", alice)).andExpect(status().isNoContent());
        mvc.perform(post("/api/me/favorites/5").header("Authorization", alice)).andExpect(status().isNoContent());
        mvc.perform(post("/api/me/favorites/4").header("Authorization", alice)).andExpect(status().isNoContent());

        mvc.perform(get("/api/me/favorites").header("Authorization", alice))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("Analgin", "Benalgin")));
        mvc.perform(get("/api/me/favorites").header("Authorization", bob))
                .andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(delete("/api/me/favorites/4").header("Authorization", alice)).andExpect(status().isNoContent());
        mvc.perform(get("/api/me/favorites").header("Authorization", alice))
                .andExpect(jsonPath("$[*].name", contains("Analgin")));

        mvc.perform(post("/api/me/favorites/999").header("Authorization", alice)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsWrongPasswordDuplicateUserAndInvalidInput() throws Exception {
        String username = "user-" + UUID.randomUUID().toString().substring(0, 8);
        register(username);

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "%s", "password": "wrong-password"}""".formatted(username)))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "%s", "password": "secret-pass-1"}""".formatted(username)))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "x", "password": "short"}"""))
                .andExpect(status().isBadRequest());
    }
}
