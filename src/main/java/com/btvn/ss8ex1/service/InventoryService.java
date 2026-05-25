package com.btvn.ss8ex1.service;

import com.btvn.ss8ex1.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final ProductRepository productRepository;

    @Transactional
    public void processStockIn(String sku, Integer quantity, String username, String role) {
        productRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Sản phẩm có mã SKU " + sku + " không tồn tại!"));

        productRepository.stockIn(sku, quantity);
    }

    @Transactional
    public void processStockOut(String sku, Integer quantity, String username, String role) {
        var product = productRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Sản phẩm có mã SKU " + sku + " không tồn tại!"));

        if (product.getQuantity() < quantity) {
            throw new RuntimeException("Xuất kho thất bại! Số lượng tồn kho hiện tại không đủ.");
        }

        productRepository.stockOut(sku, quantity);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> inspectInventory() {
        try {
            Thread.sleep((long) (Math.random() * 200 + 50));
        } catch (InterruptedException e) {
        }

        Long totalQty = productRepository.getTotalQuantity();
        Double totalValue = productRepository.getTotalValue();

        Map<String, Object> report = new HashMap<>();
        report.put("totalQuantity", totalQty != null ? totalQty : 0);
        report.put("totalValue", totalValue != null ? totalValue : 0.0);
        return report;
    }

    @Transactional
    public void deleteProduct(Long id, String username, String role) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy sản phẩm cần xóa với ID: " + id);
        }
        productRepository.deleteById(id);
    }

}
