package io.github.sinamehrad.insureflow.identity.adapter.in.web;

import io.github.sinamehrad.insureflow.identity.adapter.in.web.dto.request.LoginRequest;
import io.github.sinamehrad.insureflow.identity.adapter.in.web.dto.request.RegisterRequest;
import io.github.sinamehrad.insureflow.identity.adapter.in.web.dto.response.AuthenticationResponse;
import io.github.sinamehrad.insureflow.identity.adapter.in.web.dto.response.RegisterResponse;
import io.github.sinamehrad.insureflow.identity.application.port.in.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final AuthenticateUserUseCase authenticateUserUseCase;

    public AuthController(RegisterUserUseCase registerUserUseCase,
                          AuthenticateUserUseCase authenticateUserUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.authenticateUserUseCase = authenticateUserUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterUserResult result = registerUserUseCase
                .register(new RegisterUserCommand(request.email(), request.password()));

        RegisterResponse response = new RegisterResponse(
                result.userId().value(),
                result.email().value(),
                result.role(),
                result.createdAt());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest request) {
        var result = authenticateUserUseCase
                .authenticate(new AuthenticateUserCommand(request.email(), request.password()));

        AuthenticationResponse response = new AuthenticationResponse(
                result.userId().value(),
                result.email().value(),
                result.role(),
                result.accessToken().value(),
                result.accessToken().expiresAt());

        return ResponseEntity.ok(response);
    }

}
