package bg.tu.pharmacy.catalog;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** JSON shapes returned by the catalog endpoints (entities are never serialized directly). */
public final class CatalogDtos {

    private CatalogDtos() {
    }

    public record PharmacyDto(Long id, String name, String nameBg, String website) {
        static PharmacyDto of(Pharmacy p) {
            return new PharmacyDto(p.getId(), p.getName(), p.getNameBg(), p.getWebsite());
        }
    }

    public record IngredientDto(Long id, String name, String nameBg) {
        static IngredientDto of(Ingredient i) {
            return new IngredientDto(i.getId(), i.getName(), i.getNameBg());
        }
    }

    public record MedicineDto(Long id, String name, String nameBg, List<IngredientDto> ingredients, String strength,
                              String form, int packSize, String manufacturer) {
        static MedicineDto of(Medicine m) {
            return new MedicineDto(m.getId(), m.getName(), m.getNameBg(),
                    m.getIngredients().stream().map(IngredientDto::of).toList(),
                    m.getStrength(), m.getForm(), m.getPackSize(), m.getManufacturer());
        }
    }

    /** A medicine that shares at least one active ingredient with the one asked about. */
    public record AlternativeDto(MedicineSummary medicine, List<String> sharedIngredients) {
    }

    public record MedicineRef(Long id, String name, String strength, int packSize) {
    }

    public record PharmacyRef(Long id, String name, String website) {
        public static PharmacyRef of(Pharmacy p) {
            return new PharmacyRef(p.getId(), p.getName(), p.getWebsite());
        }
    }

    /** One medicine offered by one pharmacy. */
    public record OfferDto(MedicineRef medicine, PharmacyRef pharmacy, BigDecimal price, BigDecimal oldPrice,
                           String currency, boolean available, String listingName, String productUrl,
                           LocalDateTime scrapedAt) {
        static OfferDto of(Price p) {
            Medicine m = p.getMedicine();
            return new OfferDto(
                    new MedicineRef(m.getId(), m.getName(), m.getStrength(), m.getPackSize()),
                    PharmacyRef.of(p.getPharmacy()),
                    p.getPrice(), p.getOldPrice(), p.getCurrency(), p.isAvailable(),
                    p.getListingName(), p.getProductUrl(), p.getScrapedAt());
        }
    }
}
