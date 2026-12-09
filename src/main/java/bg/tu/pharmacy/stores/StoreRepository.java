package bg.tu.pharmacy.stores;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Long> {

    /** Stores filtered by city and/or pharmacy; a null filter is ignored. Loads pharmacy, city and hours in one go. */
    @EntityGraph(attributePaths = {"pharmacy", "city", "hours"})
    @Query("""
            select s from Store s
            where (:cityId is null or s.city.id = :cityId)
              and (:pharmacyId is null or s.pharmacy.id = :pharmacyId)
            order by s.city.name, s.address
            """)
    List<Store> search(Long cityId, Long pharmacyId);

    @EntityGraph(attributePaths = {"pharmacy", "city", "hours"})
    Optional<Store> findWithDetailsById(Long id);
}
