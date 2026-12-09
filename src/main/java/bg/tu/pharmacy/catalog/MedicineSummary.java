package bg.tu.pharmacy.catalog;

import java.math.BigDecimal;

public record MedicineSummary(
        Long id,
        String name,
        String nameBg,
        String strength,
        String form,
        int packSize,
        String manufacturer,
        BigDecimal lowestPrice,
        BigDecimal highestPrice,
        long pharmacyCount) {
}
