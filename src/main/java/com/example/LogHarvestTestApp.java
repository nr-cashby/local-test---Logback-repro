package com.example;

import com.newrelic.api.agent.Trace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class LogHarvestTestApp {

    private static final Logger logger = LoggerFactory.getLogger(LogHarvestTestApp.class);

    public static void main(String[] args) throws InterruptedException {
        logger.info("Application starting up...");

        ExecutorService executor = Executors.newFixedThreadPool(2);

        // Launch Short-Running Transaction (runs once)
        executor.submit(LogHarvestTestApp::runShortTransaction);

        // Launch Long-Running Transaction (runs for 30 minutes)
        executor.submit(LogHarvestTestApp::runLongTransaction);

        executor.shutdown();
        executor.awaitTermination(35, TimeUnit.MINUTES);
        logger.info("Application shut down.");
    }

    @Trace(dispatcher = true)
    public static void runShortTransaction() {
        logger.info("[SHORT TX] Transaction started.");
        try {
            Thread.sleep(50); // 50 milliseconds execution
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        logger.info("[SHORT TX] Transaction completed.");
    }

    @Trace(dispatcher = true)
    public static void runLongTransaction() {
        logger.info("[LONG TX] Starting 30-minute long transaction...");

        for (int minute = 1; minute <= 30; minute++) {
            try {
                TimeUnit.MINUTES.sleep(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("[LONG TX] Transaction interrupted at minute {}", minute);
                break;
            }
            logger.info("[LONG TX] Transaction in progress - Minute {} of 30", minute);
        }

        logger.info("[LONG TX] 30-minute long transaction finished.");
    }
}