package com.example.gymmembership.payment;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.testsupport.PersistenceFixtures;
import com.example.gymmembership.testsupport.PostgreSqlDataJpaTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentNativeQueryTest extends PostgreSqlDataJpaTest {

    @Autowired
    TestEntityManager entityManager;

    @Autowired
    PaymentRepository paymentRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    PersistenceFixtures fixtures;

    @BeforeEach
    void setUp() {
        fixtures = new PersistenceFixtures(entityManager);
    }

    @Test
    void shouldReturnNativePaymentTotalByStatus() {
        Membership membership = fixtures.persistActiveMembership();
        fixtures.persistCompletedPayment(membership, new BigDecimal("50.00"));
        fixtures.persistCompletedPayment(membership, new BigDecimal("75.00"));
        fixtures.flushAndClear();

        BigDecimal total = paymentRepository.totalPaymentsByStatus("COMPLETED");

        assertThat(total).isEqualByComparingTo("125.00");
    }

    @Test
    void shouldUsePostgreSqlJsonbOperator() {
        Membership membership = fixtures.persistActiveMembership();
        Payment payment = fixtures.persistCompletedPayment(membership, new BigDecimal("50.00"));
        fixtures.flushAndClear();

        jdbcTemplate.update("""
                update payment
                   set metadata = '{"provider":"stripe","gateway":{"statusCode":"APPROVED"}}'::jsonb
                 where id = ?
                """, payment.getId());

        assertThat(paymentRepository.findByPaymentProvider("stripe"))
                .extracting(Payment::getId)
                .containsExactly(payment.getId());
    }
}
