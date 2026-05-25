package com.btvn.ss8ex1.controller;

import com.btvn.ss8ex1.model.dto.StockRequest;
import com.btvn.ss8ex1.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final InventoryService inventoryService;

    @PostMapping("/stock-in")
    public ResponseEntity<String> stockIn(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockRequest request) {

        inventoryService.processStockIn(request.getSku(), request.getQuantity(), username, role);
        return ResponseEntity.ok("Nhập kho thành công");
    }

    @PostMapping("/stock-out")
    public ResponseEntity<String> stockOut(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockRequest request) {

        inventoryService.processStockOut(request.getSku(), request.getQuantity(), username, role);
        return ResponseEntity.ok("Xuất kho thành công");
    }

    @GetMapping("/inspect")
    public ResponseEntity<Map<String, Object>> inspectInventory(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role) {

        Map<String, Object> report = inventoryService.inspectInventory();
        return ResponseEntity.ok(report);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable("id") Long id,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role) {

        inventoryService.deleteProduct(id, username, role);
        return ResponseEntity.ok("Xóa sản phẩm thành công");
    }
}
