package com.example.gymmembership.performance.cache;

import com.example.gymmembership.plan.MembershipPlan;
import com.example.gymmembership.plan.MembershipPlanRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActivePlanCacheService {

    private final MembershipPlanRepository membershipPlanRepository;

    public ActivePlanCacheService(MembershipPlanRepository membershipPlanRepository) {
        this.membershipPlanRepository = membershipPlanRepository;
    }

    @Cacheable(cacheNames = "activePlanDtos", key = "'all'")
    @Transactional(readOnly = true)
    public List<MembershipPlanDto> activePlansForDropdown() {
        return membershipPlanRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(MembershipPlanDto::from)
                .toList();
    }

    @CacheEvict(cacheNames = "activePlanDtos", key = "'all'")
    @Transactional
    public void deactivatePlan(Long planId) {
        MembershipPlan plan = membershipPlanRepository.findById(planId)
                .orElseThrow();
        plan.deactivate();
    }
}
