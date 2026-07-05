package com.example.gymmembership.production;

import com.example.gymmembership.architecture.service.MembershipCommandService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Service
public class ProductionMembershipFacade {

    private static final Logger log = LoggerFactory.getLogger(ProductionMembershipFacade.class);

    private final MembershipCommandService membershipCommandService;
    private final ProductionPersistenceExceptionTranslator exceptionTranslator;
    private final TransientFailureRetrySupport retrySupport;

    public ProductionMembershipFacade(
            MembershipCommandService membershipCommandService,
            ProductionPersistenceExceptionTranslator exceptionTranslator,
            TransientFailureRetrySupport retrySupport
    ) {
        this.membershipCommandService = membershipCommandService;
        this.exceptionTranslator = exceptionTranslator;
        this.retrySupport = retrySupport;
    }

    public void renewWithProductionHandling(Long membershipId) {
        retrySupport.retry("renewMembership", () -> {
            try {
                membershipCommandService.renewMembership(membershipId);
            } catch (DataAccessException ex) {
                log.warn(
                        "Persistence failure during membership renewal. membershipId={}",
                        membershipId,
                        ex
                );
                throw exceptionTranslator.translate(ex);
            }
        });
    }
}
