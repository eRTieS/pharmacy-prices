package bg.tu.pharmacy.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    /** Every medicine with its lowest/highest price and the number of pharmacies that sell it. */
    @Query("""
            select new bg.tu.pharmacy.catalog.MedicineSummary(
                m.id, m.name, m.nameBg, m.strength, m.form, m.packSize, m.manufacturer,
                min(p.price), max(p.price), count(p))
            from Medicine m left join Price p on p.medicine = m
            group by m.id, m.name, m.nameBg, m.strength, m.form, m.packSize, m.manufacturer
            order by m.name
            """)
    List<MedicineSummary> findAllSummaries();
}
