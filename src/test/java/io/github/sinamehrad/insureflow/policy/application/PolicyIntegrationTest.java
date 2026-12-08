package io.github.sinamehrad.insureflow.policy.application;

import io.github.sinamehrad.insureflow.identity.application.port.out.UserRepository;
import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.PasswordHash;
import io.github.sinamehrad.insureflow.identity.domain.model.User;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;
import io.github.sinamehrad.insureflow.policy.application.exception.PolicyAlreadyIssuedException;
import io.github.sinamehrad.insureflow.policy.application.exception.PolicyNotFoundException;
import io.github.sinamehrad.insureflow.policy.application.port.in.GetPolicyUseCase;
import io.github.sinamehrad.insureflow.policy.application.port.in.PurchasePolicyUseCase;
import io.github.sinamehrad.insureflow.policy.application.port.out.PolicyRepository;
import io.github.sinamehrad.insureflow.policy.domain.model.Policy;
import io.github.sinamehrad.insureflow.policy.domain.model.PolicyStatus;
import io.github.sinamehrad.insureflow.quotation.application.port.in.CreateQuotationCommand;
import io.github.sinamehrad.insureflow.quotation.application.port.in.CreateQuotationUseCase;
import io.github.sinamehrad.insureflow.quotation.domain.model.Quotation;
import io.github.sinamehrad.insureflow.quotation.domain.model.VehicleType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PolicyIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CreateQuotationUseCase createQuotationUseCase;

    @Autowired
    private PurchasePolicyUseCase purchasePolicyUseCase;

    @Autowired
    private GetPolicyUseCase getPolicyUseCase;

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UUID customerId;

    @BeforeEach
    void setUp() {
        UserId userId = UserId.generate();

        customerId = userId.value();

        User user = User.register(
                userId,
                new EmailAddress(
                        "integration-" + customerId + "@example.com"
                ),
                new PasswordHash("test-password-hash"),
                Instant.now()
        );

        userRepository.save(user);
    }

    @AfterEach
    void cleanUp() {
        jdbcTemplate.update(
                "DELETE FROM policies WHERE customer_id = ?",
                customerId
        );

        jdbcTemplate.update(
                "DELETE FROM quotations WHERE customer_id = ?",
                customerId
        );

        jdbcTemplate.update(
                "DELETE FROM users WHERE id = ?",
                customerId
        );
    }

    @Test
    void shouldPurchaseAndRetrievePolicy() {

        Quotation quotation = createQuotation();

        var offer = quotation.offers().getFirst();

        Policy purchasedPolicy = purchasePolicyUseCase.purchase(
                customerId,
                quotation.id(),
                offer.id()
        );

        Policy retrievedPolicy = getPolicyUseCase.getById(
                purchasedPolicy.getId(),
                customerId
        );

        assertAll(
                () -> assertEquals(
                        purchasedPolicy.getId(),
                        retrievedPolicy.getId()
                ),
                () -> assertEquals(
                        offer.finalPremium(),
                        retrievedPolicy.getPremium()
                ),
                () -> assertEquals(
                        PolicyStatus.ISSUED,
                        retrievedPolicy.getStatus()
                ),
                () -> assertEquals(
                        customerId,
                        retrievedPolicy.getCustomerId()
                ),
                () -> assertEquals(
                        1,
                        getPolicyUseCase
                                .getAllForCustomer(customerId)
                                .size()
                )
        );

        assertThrows(
                PolicyNotFoundException.class,
                () -> getPolicyUseCase.getById(
                        purchasedPolicy.getId(),
                        UUID.randomUUID()
                )
        );

        assertThrows(
                PolicyAlreadyIssuedException.class,
                () -> purchasePolicyUseCase.purchase(
                        customerId,
                        quotation.id(),
                        offer.id()
                )
        );
    }

    @Test
    void shouldPreventDuplicateIssuanceAtDatabaseLevel() {
        Quotation quotation = createQuotation();

        var offer = quotation.offers().getFirst();

        Policy original = purchasePolicyUseCase.purchase(
                customerId,
                quotation.id(),
                offer.id()
        );

        Policy duplicate = Policy.issue(
                UUID.randomUUID(),
                "POL-TEST-" + UUID.randomUUID(),
                customerId,
                quotation.id(),
                offer.id(),
                original.getPremium(),
                original.getIssuedAt(),
                original.getCoverageStart(),
                original.getCoverageEnd()
        );

        assertThrows(
                PolicyAlreadyIssuedException.class,
                () -> policyRepository.save(duplicate)
        );

        assertEquals(
                1,
                getPolicyUseCase.getAllForCustomer(customerId).size()
        );
    }

    private Quotation createQuotation() {

        return createQuotationUseCase.create(
                customerId,
                new CreateQuotationCommand(
                        VehicleType.PASSENGER_CAR,
                        2020,
                        20,
                        0
                )
        );
    }

}
