package com.btvn.ss8ex1.config;

import com.btvn.ss8ex1.model.entity.Product;
import com.btvn.ss8ex1.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initDatabase(ProductRepository repository) {
        return args -> {
            if (repository.findBySku("IPHONE15").isEmpty()) {
                Product sampleProduct = new Product();
                sampleProduct.setSku("IPHONE15");
                sampleProduct.setName("Điện thoại iPhone 15 Pro Max");
                sampleProduct.setQuantity(10);
                sampleProduct.setPrice(30000000.0);

                repository.save(sampleProduct);
                System.out.println(">>>>> Đã khởi tạo sản phẩm mẫu IPHONE15 thành công! <<<<<");
            }
        };
    }
}
