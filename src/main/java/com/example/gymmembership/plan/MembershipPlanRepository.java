package com.example.gymmembership.plan;

import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;

import java.util.List;
import java.util.Optional;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {

    boolean existsByNameIgnoreCase(String name);

    Optional<MembershipPlan> findByNameIgnoreCase(String name);

    Optional<MembershipPlan> findByIdAndActiveTrue(Long id);

    List<MembershipPlan> findByActiveTrue();

    List<MembershipPlan> findByActiveFalse();

    @QueryHints({
            @QueryHint(name = "org.hibernate.cacheable", value = "true"),
            @QueryHint(name = "org.hibernate.cacheRegion", value = "activePlansQuery")
    })
    List<MembershipPlan> findByActiveTrueOrderByNameAsc();

    @QueryHints({
            @QueryHint(name = "org.hibernate.cacheable", value = "true"),
            @QueryHint(name = "org.hibernate.cacheRegion", value = "activePlansQuery")
    })
    default List<MembershipPlan> findActivePlansCached() {
        return findByActiveTrueOrderByNameAsc();
    }
}
