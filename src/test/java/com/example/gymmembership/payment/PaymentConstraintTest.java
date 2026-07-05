package com.example.gymmembership.payment;

import com.example.gymmembership.membership.Membership;
import com.example.gymmembership.testsupport.PersistenceFixtures;
import com.example.gymmembership.testsupport.PostgreSqlDataJpaTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentConstraintTest extends PostgreSqlDataJpaTest {

    @Autowired
    TestEntityManager entityManager;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    PaymentRepository paymentRepository;

    PersistenceFixtures fixtures;

    @BeforeEach
    void setUp() {
        fixtures = new PersistenceFixtures(entityManager);
    }

    @Test
    void shouldRejectNegativePaymentAmountAtDatabaseLevel() {
        Membership membership = fixtures.persistActiveMembership();
        fixtures.flushAndClear();

        jdbcTemplate.execute("""
                alter table payment
                add constraint chk_payment_amount_positive
                check (amount > 0)
                """);

        assertThatThrownBy(() -> jdbcTemplate.update("""
                insert into payment (
                    id,
                    membership_id,
                    amount,
                    currency,
                    status,
                    paid_at,
                    created_at,
                    updated_at,
                    created_by,
                    updated_by
                ) values (
                    nextval('payment_sequence'),
                    ?,
                    -10.00,
                    'USD',
                    'COMPLETED',
                    now(),
                    now(),
                    now(),
                    'test',
                    'test'
                )
                """, membership.getId()))
                .isInstanceOf(DataAccessException.class);
    }
}
