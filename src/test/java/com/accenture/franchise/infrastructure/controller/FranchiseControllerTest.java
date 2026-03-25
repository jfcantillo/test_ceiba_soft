package com.accenture.franchise.infrastructure.controller;

import com.accenture.franchise.application.dto.CreateFranchiseRequest;
import com.accenture.franchise.application.mapper.FranchiseMapper;
import com.accenture.franchise.application.usecase.FranchiseUseCase;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.infrastructure.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = FranchiseController.class)
@Import({FranchiseMapper.class, GlobalExceptionHandler.class})
class FranchiseControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private FranchiseUseCase franchiseUseCase;

    @Test
    void shouldCreateFranchise() {
        Franchise franchise = new Franchise("f1", "Accenture", List.of());
        when(franchiseUseCase.createFranchise(anyString())).thenReturn(Mono.just(franchise));

        webTestClient.post()
                .uri("/api/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateFranchiseRequest("Accenture"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("f1")
                .jsonPath("$.name").isEqualTo("Accenture");
    }

    @Test
    void shouldValidateRequestBody() {
        webTestClient.post()
                .uri("/api/franchises")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(java.util.Map.of())
                .exchange()
                .expectStatus().isBadRequest();

        Mockito.verifyNoInteractions(franchiseUseCase);
    }
}
