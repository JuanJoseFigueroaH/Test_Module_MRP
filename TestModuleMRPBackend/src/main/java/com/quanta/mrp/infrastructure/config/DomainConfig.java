package com.quanta.mrp.infrastructure.config;

import com.quanta.mrp.domain.port.in.AuthUseCase;
import com.quanta.mrp.domain.port.in.BomUseCase;
import com.quanta.mrp.domain.port.in.OperatorUseCase;
import com.quanta.mrp.domain.port.in.ProductUseCase;
import com.quanta.mrp.domain.port.in.ProductionCalculationUseCase;
import com.quanta.mrp.domain.port.out.BomItemRepository;
import com.quanta.mrp.domain.port.out.OperatorApiClient;
import com.quanta.mrp.domain.port.out.PasswordHasher;
import com.quanta.mrp.domain.port.out.ProductRepository;
import com.quanta.mrp.domain.port.out.UserRepository;
import com.quanta.mrp.domain.service.AuthService;
import com.quanta.mrp.domain.service.BomService;
import com.quanta.mrp.domain.service.OperatorService;
import com.quanta.mrp.domain.service.ProductService;
import com.quanta.mrp.domain.service.ProductionCalculationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public ProductUseCase productUseCase(ProductRepository productRepository) {
        return new ProductService(productRepository);
    }

    @Bean
    public BomUseCase bomUseCase(BomItemRepository bomItemRepository, ProductRepository productRepository) {
        return new BomService(bomItemRepository, productRepository);
    }

    @Bean
    public ProductionCalculationUseCase productionCalculationUseCase(
            ProductRepository productRepository, 
            BomItemRepository bomItemRepository) {
        return new ProductionCalculationService(productRepository, bomItemRepository);
    }

    @Bean
    public OperatorUseCase operatorUseCase(OperatorApiClient operatorApiClient) {
        return new OperatorService(operatorApiClient);
    }

    @Bean
    public AuthUseCase authUseCase(UserRepository userRepository, PasswordHasher passwordHasher) {
        return new AuthService(userRepository, passwordHasher);
    }
}
