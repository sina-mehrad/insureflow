package io.github.sinamehrad.insureflow.identity.adapter.in.web.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(@NotBlank
                              @Email
                              @Size(max = 254)
                              String email,

                              @NotBlank
                              String password) {

    @Override
    public String toString() {
        return "RegisterRequest[email=" + email + ", password=REDACTED]";
    }

}
