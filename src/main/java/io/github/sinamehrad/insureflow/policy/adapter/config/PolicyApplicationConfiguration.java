package io.github.sinamehrad.insureflow.policy.adapter.config;

import io.github.sinamehrad.insureflow.policy.application.port.in.GetPolicyUseCase;
import io.github.sinamehrad.insureflow.policy.application.port.in.PurchasePolicyUseCase;
import io.github.sinamehrad.insureflow.policy.application.port.out.PaymentProcessor;
import io.github.sinamehrad.insureflow.policy.application.port.out.PolicyRepository;
import io.github.sinamehrad.insureflow.policy.application.service.GetPolicyService;
import io.github.sinamehrad.insureflow.policy.application.service.PurchasePolicyService;
import io.github.sinamehrad.insureflow.policy.domain.service.PolicyNumberGenerator;
import io.github.sinamehrad.insureflow.quotation.application.port.in.GetQuotationUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration(proxyBeanMethods = false)
public class PolicyApplicationConfiguration {

    @Bean
    public PolicyNumberGenerator policyNumberGenerator() {
        return new PolicyNumberGenerator();
    }

    @Bean
    public PurchasePolicyUseCase purchasePolicyUseCase(GetQuotationUseCase getQuotationUseCase,
                                                       PolicyRepository policyRepository,
                                                       PaymentProcessor paymentProcessor,
                                                       PolicyNumberGenerator policyNumberGenerator,
                                                       Clock clock) {
        return new PurchasePolicyService(
                getQuotationUseCase,
                policyRepository,
                paymentProcessor,
                policyNumberGenerator,
                clock);
    }

    @Bean
    public GetPolicyUseCase getPolicyUseCase(PolicyRepository policyRepository) {
        return new GetPolicyService(policyRepository);
    }

}
