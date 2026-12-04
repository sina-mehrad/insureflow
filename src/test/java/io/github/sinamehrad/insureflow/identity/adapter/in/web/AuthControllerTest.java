package io.github.sinamehrad.insureflow.identity.adapter.in.web;

import io.github.sinamehrad.insureflow.identity.adapter.in.security.SecurityConfiguration;
import io.github.sinamehrad.insureflow.identity.application.exception.EmailAlreadyRegisteredException;
import io.github.sinamehrad.insureflow.identity.application.exception.InvalidCredentialsException;
import io.github.sinamehrad.insureflow.identity.application.exception.PasswordPolicyViolationException;
import io.github.sinamehrad.insureflow.identity.application.model.AccessToken;
import io.github.sinamehrad.insureflow.identity.application.port.in.*;
import io.github.sinamehrad.insureflow.identity.domain.exception.InvalidEmailAddressException;
import io.github.sinamehrad.insureflow.identity.domain.model.EmailAddress;
import io.github.sinamehrad.insureflow.identity.domain.model.UserId;
import io.github.sinamehrad.insureflow.identity.domain.model.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({
        IdentityExceptionHandler.class,
        SecurityConfiguration.class
})
class AuthControllerTest {

    private static final String EMAIL = "customer@example.com";

    private static final UUID USER_UUID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    private static final Instant CREATED_AT = Instant.parse("2026-12-03T10:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegisterUserUseCase registerUserUseCase;

    @MockitoBean
    private AuthenticateUserUseCase authenticateUserUseCase;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldRegisterUserSuccessfullyWithoutAuthentication() throws Exception {

        RegisterUserResult result = new RegisterUserResult(
                new UserId(USER_UUID),
                new EmailAddress(EMAIL),
                UserRole.CUSTOMER,
                CREATED_AT);

        when(registerUserUseCase.register(any(RegisterUserCommand.class))).thenReturn(result);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "customer@example.com",
                                    "password": "a-secure-password"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId")
                        .value(USER_UUID.toString()))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.createdAt")
                        .value(CREATED_AT.toString()))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(registerUserUseCase).register(any(RegisterUserCommand.class));
    }

    @Test
    void shouldAuthenticateUserSuccessfullyWithoutAuthentication() throws Exception {
        Instant expiresAt = CREATED_AT.plusSeconds(900);

        AccessToken accessToken = new AccessToken("test-access-token", expiresAt);

        AuthenticationResult result = new AuthenticationResult(
                new UserId(USER_UUID),
                new EmailAddress(EMAIL),
                UserRole.CUSTOMER,
                accessToken);

        when(authenticateUserUseCase.authenticate(any(AuthenticateUserCommand.class)))
                .thenReturn(result);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "customer@example.com",
                                    "password": "a-secure-password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId")
                        .value(USER_UUID.toString()))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.accessToken")
                        .value("test-access-token"))
                .andExpect(jsonPath("$.expiresAt")
                        .value(expiresAt.toString()));

        verify(authenticateUserUseCase).authenticate(any(AuthenticateUserCommand.class));
    }

    @Test
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {
        when(registerUserUseCase.register(any(RegisterUserCommand.class)))
                .thenThrow(new EmailAlreadyRegisteredException());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "customer@example.com",
                                    "password": "a-secure-password"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title")
                        .value("Email already registered"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldReturnUnauthorizedForInvalidCredentials() throws Exception {
        when(authenticateUserUseCase.authenticate(any(AuthenticateUserCommand.class)))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "customer@example.com",
                                    "password": "incorrect-password"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title")
                        .value("Authentication failed"))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void shouldReturnBadRequestForInvalidRequest() throws Exception {

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "invalid-email",
                                    "password": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void shouldReturnBadRequestForMalformedJson() throws Exception {

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "customer@example.com",
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Malformed request"));
    }

    @Test
    void shouldReturnBadRequestForInvalidEmailAddress() throws Exception {
        when(registerUserUseCase.register(any(RegisterUserCommand.class)))
                .thenThrow(new InvalidEmailAddressException());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "customer@example.com",
                                    "password": "a-secure-password"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Invalid email address"))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturnBadRequestForPasswordPolicyViolation() throws Exception {
        when(registerUserUseCase.register(any(RegisterUserCommand.class)))
                .thenThrow(new PasswordPolicyViolationException("Password does not meet the required policy"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "customer@example.com",
                                    "password": "a-secure-password"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Password policy violation"))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturnUnauthorizedWhenAccessingProtectedEndpointWithoutToken()
            throws Exception {

        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());
    }

}
