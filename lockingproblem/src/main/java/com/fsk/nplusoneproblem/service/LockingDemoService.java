package com.fsk.nplusoneproblem.service;

import com.fsk.nplusoneproblem.domain.ProductStock;
import com.fsk.nplusoneproblem.repository.ProductStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class LockingDemoService {

    private final ProductStockRepository productStockRepository;

    @Transactional
    public void increaseWithOptimisticLock(Long productId, int amount, long sleepMs) {
        ProductStock product = productStockRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        sleep(sleepMs);
        product.increase(amount);
    }

    @Transactional
    public void increaseWithPessimisticLock(Long productId, int amount, long sleepMs) {
        ProductStock product = productStockRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        log.info("Pessimistic lock alindi: productId={}, thread={}", productId, Thread.currentThread().getName());
        sleep(sleepMs);
        product.increase(amount);
    }

    @Transactional(readOnly = true)
    public int currentQuantity(Long productId) {
        return productStockRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId))
                .getQuantity();
    }

    public boolean isOptimisticConflict(Throwable error) {
        Throwable cursor = error;
        while (cursor != null) {
            if (cursor instanceof ObjectOptimisticLockingFailureException) {
                return true;
            }
            cursor = cursor.getCause();
        }
        return false;
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
