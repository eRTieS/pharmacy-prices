package bg.tu.pharmacy.catalog;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PriceRepository extends JpaRepository<Price, Long> {

    @EntityGraph(attributePaths = {"pharmacy", "medicine"})
    List<Price> findByMedicineIdOrderByPriceAsc(Long medicineId);

    /** Prices of a medicine, only from pharmacies that have at least one store in the city. */
    @EntityGraph(attributePaths = {"pharmacy", "medicine"})
    @Query("""
            select p from Price p
            where p.medicine.id = :medicineId
              and exists (select s.id from Store s where s.pharmacy = p.pharmacy and s.city.id = :cityId)
            order by p.price
            """)
    List<Price> findByMedicineIdInCity(Long medicineId, Long cityId);

    @EntityGraph(attributePaths = {"pharmacy", "medicine"})
    List<Price> findByPharmacyIdOrderByMedicineNameAsc(Long pharmacyId);
}
