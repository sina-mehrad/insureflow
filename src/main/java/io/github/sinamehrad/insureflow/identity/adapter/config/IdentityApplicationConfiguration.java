package io.github.sinamehrad.insureflow.identity.adapter.config;

import io.github.sinamehrad.insureflow.identity.application.port.in.AuthenticateUserUseCase;
import io.github.sinamehrad.insureflow.identity.application.port.in.RegisterUserUseCase;
import io.github.sinamehrad.insureflow.identity.application.port.out.AccessTokenGenerator;
import io.github.sinamehrad.insureflow.identity.application.port.out.PasswordHasher;
import io.github.sinamehrad.insureflow.identity.application.port.out.UserRepository;
import io.github.sinamehrad.insureflow.identity.application.service.AuthenticateUserService;
import io.github.sinamehrad.insureflow.identity.application.service.RegisterUserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration(proxyBeanMethods = false)
public class IdentityApplicationConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public RegisterUserUseCase registerUserUseCase(UserRepository userRepository,
                                                   PasswordHasher passwordHasher,
                                                   Clock clock) {
        return new RegisterUserService(userRepository, passwordHasher, clock);
    }

    @Bean
    public AuthenticateUserUseCase authenticateUserUseCase(UserRepository userRepository,
                                                           PasswordHasher passwordHasher,
                                                           AccessTokenGenerator accessTokenGenerator) {
        return new AuthenticateUserService(userRepository, passwordHasher, accessTokenGenerator);
    }

}
