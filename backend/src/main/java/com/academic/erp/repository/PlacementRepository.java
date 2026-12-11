package com.academic.erp.repository;
import com.academic.erp.entity.Placement;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface PlacementRepository extends JpaRepository<Placement, Long> {
    @EntityGraph(attributePaths = {"organisation", "filters", "filters.domain", "filters.specialisation"})
    @Query("select distinct p from Placement p order by p.id desc")
    List<Placement> findAllForView();
    @EntityGraph(attributePaths = {"organisation", "filters", "filters.domain", "filters.specialisation"})
    @Query("select distinct p from Placement p where p.id = :id")
    Optional<Placement> findForView(@Param("id") Long id);
    boolean existsByOrganisation_IdAndProfileIgnoreCase(Long organisationId, String profile);
    boolean existsByOrganisation_IdAndProfileIgnoreCaseAndIdNot(Long organisationId, String profile, Long id);
}
