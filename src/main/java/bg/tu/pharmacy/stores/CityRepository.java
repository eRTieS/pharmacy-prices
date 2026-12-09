package bg.tu.pharmacy.stores;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CityRepository extends JpaRepository<City, Long> {

    /** Cities with their number of stores, biggest first. */
    @Query("""
            select new bg.tu.pharmacy.stores.CitySummary(c.id, c.name, c.nameBg, count(s))
            from City c join Store s on s.city = c
            group by c.id, c.name, c.nameBg
            order by count(s) desc, c.name
            """)
    List<CitySummary> findAllSummaries();
}
