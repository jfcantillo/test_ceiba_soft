package com.accenture.franchise.application.usecase;

import com.accenture.franchise.domain.exception.NotFoundException;
import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.domain.repository.FranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    private FranchiseUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new FranchiseUseCase(franchiseRepository);
    }

    @Test
    void shouldCreateFranchise() {
        when(franchiseRepository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.createFranchise("Accenture Store"))
                .assertNext(franchise -> {
                    assertEquals("Accenture Store", franchise.name());
                    assertEquals(0, franchise.branches().size());
                })
                .verifyComplete();
    }

    @Test
    void shouldAddBranchToFranchise() {
        Franchise franchise = new Franchise("f1", "Main Franchise", List.of());
        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(franchise));
        when(franchiseRepository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.addBranch("f1", "Bogota"))
                .assertNext(updated -> {
                    assertEquals(1, updated.branches().size());
                    assertEquals("Bogota", updated.branches().get(0).name());
                })
                .verifyComplete();
    }

    @Test
    void shouldUpdateProductStock() {
        Product product = new Product("p1", "Laptop", 5);
        Branch branch = new Branch("b1", "Centro", List.of(product));
        Franchise franchise = new Franchise("f1", "Main", List.of(branch));

        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(franchise));
        when(franchiseRepository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.updateProductStock("f1", "b1", "p1", 20))
                .assertNext(updated -> assertEquals(20, updated.branches().get(0).products().get(0).stock()))
                .verifyComplete();
    }

    @Test
    void shouldDeleteProductFromBranch() {
        Product product = new Product("p1", "Laptop", 5);
        Branch branch = new Branch("b1", "Centro", List.of(product));
        Franchise franchise = new Franchise("f1", "Main", List.of(branch));

        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(franchise));
        when(franchiseRepository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.deleteProduct("f1", "b1", "p1"))
                .assertNext(updated -> assertEquals(0, updated.branches().get(0).products().size()))
                .verifyComplete();
    }

    @Test
    void shouldReturnTopStockProductByBranch() {
        Product p1 = new Product("p1", "Mouse", 10);
        Product p2 = new Product("p2", "Keyboard", 15);
        Branch b1 = new Branch("b1", "Centro", List.of(p1, p2));
        Franchise franchise = new Franchise("f1", "Main", List.of(b1));

        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(franchise));

        StepVerifier.create(useCase.getTopStockProductsByBranch("f1"))
                .assertNext(item -> {
                    assertEquals("b1", item.branchId());
                    assertEquals("p2", item.productId());
                    assertEquals(15, item.stock());
                })
                .verifyComplete();
    }

    @Test
    void shouldFailWhenFranchiseDoesNotExist() {
        when(franchiseRepository.findById("missing")).thenReturn(Mono.empty());

        StepVerifier.create(useCase.addBranch("missing", "Bogota"))
                .expectError(NotFoundException.class)
                .verify();
    }

    @Test
    void shouldSaveUpdatedProductName() {
        Product product = new Product("p1", "Laptop", 5);
        Branch branch = new Branch("b1", "Centro", List.of(product));
        Franchise franchise = new Franchise("f1", "Main", List.of(branch));

        when(franchiseRepository.findById("f1")).thenReturn(Mono.just(franchise));
        when(franchiseRepository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.updateProductName("f1", "b1", "p1", "Laptop Pro"))
                .assertNext(updated -> assertEquals("Laptop Pro", updated.branches().get(0).products().get(0).name()))
                .verifyComplete();

        ArgumentCaptor<Franchise> captor = ArgumentCaptor.forClass(Franchise.class);
        verify(franchiseRepository).save(captor.capture());
        assertEquals("Laptop Pro", captor.getValue().branches().get(0).products().get(0).name());
    }
}
