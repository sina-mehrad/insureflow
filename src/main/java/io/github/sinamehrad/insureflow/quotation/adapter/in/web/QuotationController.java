package io.github.sinamehrad.insureflow.quotation.adapter.in.web;

import io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.request.CreateQuotationRequest;
import io.github.sinamehrad.insureflow.quotation.adapter.in.web.dto.response.QuotationResponse;
import io.github.sinamehrad.insureflow.quotation.adapter.in.web.mapper.QuotationWebMapper;
import io.github.sinamehrad.insureflow.quotation.application.port.in.CreateQuotationUseCase;
import io.github.sinamehrad.insureflow.quotation.application.port.in.GetQuotationUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quotations")
@Tag(
        name = "Insurance Quotations",
        description = "Generate and manage insurance quotations"
)
@SecurityRequirement(name = "bearerAuth")
public class QuotationController {

    private final CreateQuotationUseCase createQuotationUseCase;
    private final GetQuotationUseCase getQuotationUseCase;

    public QuotationController(CreateQuotationUseCase createQuotationUseCase,
                               GetQuotationUseCase getQuotationUseCase) {
        this.createQuotationUseCase = createQuotationUseCase;
        this.getQuotationUseCase = getQuotationUseCase;
    }

    @PostMapping
    @Operation(summary = "Generate an insurance quotation")
    public ResponseEntity<QuotationResponse> createQuotation(@AuthenticationPrincipal Jwt jwt,
                                                             @Valid @RequestBody CreateQuotationRequest request) {

        UUID customerId = UUID.fromString(jwt.getSubject());

        var command = QuotationWebMapper.toCommand(request);

        var quotation = createQuotationUseCase.create(customerId, command);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(quotation.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(QuotationWebMapper.toResponse(quotation));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve an insurance quotation")
    public ResponseEntity<QuotationResponse> getQuotation(@AuthenticationPrincipal Jwt jwt,
                                                          @PathVariable UUID id) {
        UUID customerId = UUID.fromString(jwt.getSubject());

        var quotation = getQuotationUseCase.getById(id, customerId);

        return ResponseEntity.ok(QuotationWebMapper.toResponse(quotation));
    }

    @GetMapping
    @Operation(summary = "Retrieve customer quotation history")
    public ResponseEntity<List<QuotationResponse>> getQuotations(@AuthenticationPrincipal Jwt jwt) {
        UUID customerId = UUID.fromString(jwt.getSubject());

        var quotations = getQuotationUseCase
                .getAllForCustomer(customerId)
                .stream()
                .map(QuotationWebMapper::toResponse)
                .toList();

        return ResponseEntity.ok(quotations);
    }

}
