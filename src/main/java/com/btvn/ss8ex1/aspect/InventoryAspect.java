package com.btvn.ss8ex1.aspect;

import com.btvn.ss8ex1.model.entity.InventoryLog;
import com.btvn.ss8ex1.repository.InventoryLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class InventoryAspect {
    private final InventoryLogRepository logRepository;

    @Before("execution(* com.btvn.ss8ex1.service.InventoryService.deleteProduct(..)) && args(id, username, role)")
    public void checkSecurity(Long id, String username, String role) {
        log.info("[Security Check] User '{}' with Role '{}' is attempting to delete product ID: {}", username, role, id);
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new SecurityException("Access Denied: Người dùng '" + username + "' không có quyền ADMIN để thực hiện thao tác này.");
        }
    }

    @AfterReturning("execution(* com.btvn.ss8ex1.service.InventoryService.processStockIn(..)) && args(sku, quantity, username, role)")
    public void logStockInSuccess(String sku, Integer quantity, String username, String role) {
        saveLog(username, "STOCK_IN", String.format("User: %s performed STOCK_IN successfully. Quantity changed: +%d for SKU: %s", username, quantity, sku));
    }

    @AfterReturning("execution(* com.btvn.ss8ex1.service.InventoryService.processStockOut(..)) && args(sku, quantity, username, role)")
    public void logStockOutSuccess(String sku, Integer quantity, String username, String role) {
        saveLog(username, "STOCK_OUT", String.format("User: %s performed STOCK_OUT successfully. Quantity changed: -%d for SKU: %s", username, quantity, sku));
    }

    private void saveLog(String username, String action, String detail) {
        InventoryLog inventoryLog = InventoryLog.builder()
                .timestamp(LocalDateTime.now())
                .username(username)
                .action(action)
                .detail("[" + LocalDateTime.now() + "] - " + detail)
                .build();
        logRepository.save(inventoryLog);
        log.info("[AOP Logger] Saved database log for action: {}", action);
    }

    @Around("execution(* com.btvn.ss8ex1.service.InventoryService.inspectInventory(..))")
    public Object trackPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        Object proceed = joinPoint.proceed();

        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        System.out.println("==========================================================");
        System.out.printf("[PERFORMANCE TRACKING] Method '%s' executed in: %d ms\n", joinPoint.getSignature().getName(), executionTime);
        System.out.println("==========================================================");

        return proceed;
    }


}
