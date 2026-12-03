package io.github.sinamehrad.insureflow.identity.application.port.in;

public record AuthenticateUserCommand(String email, String rawPassword) {

    @Override
    public String toString() {
        return "AuthenticateUserCommand[email=" + email + ", rawPassword=REDACTED]";
    }

}
