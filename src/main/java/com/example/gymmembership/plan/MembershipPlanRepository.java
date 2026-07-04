package com.example.gymmembership.plan;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {

    boolean existsByNameIgnoreCase(String name);

    Optional<MembershipPlan> findByNameIgnoreCase(String name);

    List<MembershipPlan> findByActiveTrue();

    List<MembershipPlan> findByActiveFalse();
}
