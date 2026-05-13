package com.fsk.nplusoneproblem.config;

import com.fsk.nplusoneproblem.domain.ProductStock;
import com.fsk.nplusoneproblem.repository.ProductStockRepository;
import com.fsk.nplusoneproblem.service.LockingDemoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class LockingDemoRunner {

    private final ProductStockRepository productStockRepository;
    private final LockingDemoService lockingDemoService;

    @Bean
    CommandLineRunner runLockDemo() {
        return args -> {
            ProductStock optimistic = productStockRepository.save(new ProductStock("Keyboard", 10));
            ProductStock pessimistic = productStockRepository.save(new ProductStock("Mouse", 10));

            runOptimisticDemo(optimistic.getId());
            runPessimisticDemo(pessimistic.getId());
        };
    }

    private void runOptimisticDemo(Long productId) {
        log.info("=== Optimistic Lock Demo Basladi ===");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<Void> tx1 = CompletableFuture.runAsync(
                    () -> lockingDemoService.increaseWithOptimisticLock(productId, 5, 1500), pool);
            CompletableFuture<Void> tx2 = CompletableFuture.runAsync(
                    () -> lockingDemoService.increaseWithOptimisticLock(productId, 7, 500), pool);

            Throwable error1 = waitForError(tx1);
            Throwable error2 = waitForError(tx2);

            if (lockingDemoService.isOptimisticConflict(error1) || lockingDemoService.isOptimisticConflict(error2)) {
                log.info("Optimistic lock conflict gozlemlendi (beklenen davranis).");
            } else {
                log.info("Optimistic lock conflict olusmadi, islemler sirali calismis olabilir.");
            }

            log.info("Optimistic final quantity: {}", lockingDemoService.currentQuantity(productId));
        } finally {
            pool.shutdown();
        }
    }

    private void runPessimisticDemo(Long productId) {
        log.info("=== Pessimistic Lock Demo Basladi ===");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<Void> tx1 = CompletableFuture.runAsync(
                    () -> lockingDemoService.increaseWithPessimisticLock(productId, 3, 3000), pool);
            sleep(200);
            CompletableFuture<Void> tx2 = CompletableFuture.runAsync(
                    () -> lockingDemoService.increaseWithPessimisticLock(productId, 4, 500), pool);

            tx1.join();
            tx2.join();
            log.info("Pessimistic final quantity: {}", lockingDemoService.currentQuantity(productId));
        } finally {
            pool.shutdown();
        }
    }

    private Throwable waitForError(CompletableFuture<Void> future) {
        try {
            future.join();
            return null;
        } catch (Exception ex) {
            return ex;
        }
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
