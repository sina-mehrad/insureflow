package io.github.sinamehrad.insureflow.identity.application.port.in;

public record RegisterUserCommand(String email,
                                  String rawPassword) {

    @Override
    public String toString() {
        return "RegisterUserCommand[email=" + email + ", rawPassword=REDACTED]";
    }

}
