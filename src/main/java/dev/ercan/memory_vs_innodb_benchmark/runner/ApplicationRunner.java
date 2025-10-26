package dev.ercan.memory_vs_innodb_benchmark.runner;

import dev.ercan.memory_vs_innodb_benchmark.service.OtpService;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApplicationRunner implements CommandLineRunner {

  private final OtpService otpService;

  private final int INSERT_COUNT = 1_000_000;
  private final int SELECT_COUNT = 50_000;
  private final int THREAD_COUNT = 50;

  @Override
  public void run(String... args) throws InterruptedException {
    String engineType = args.length > 0 ? args[0] : "MEMORY"; // or "INNODB"
    otpService.setupTable(engineType);

    Set<String> token = new HashSet<>();

    while (token.size() < INSERT_COUNT) {
      token.add(UUID.randomUUID().toString());
    }

    System.out.println("\n🚀 Starting benchmark for " + engineType + " table");
    System.out.println(
        "Threads: " + THREAD_COUNT + ", Inserts: " + INSERT_COUNT + ", Selects: " + SELECT_COUNT);

    ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);

    // INSERT benchmark
    CountDownLatch insertLatch = new CountDownLatch(INSERT_COUNT);
    Instant startInsert = Instant.now();
    for (String val : token) {
      executor.submit(() -> {
        try {
          otpService.createOtp(val);
        } finally {
          insertLatch.countDown();
        }
      });
    }
    insertLatch.await();
    Duration insertDuration = Duration.between(startInsert, Instant.now());
    System.out.printf("✅ Insert completed in %d milliseconds (%.2f ops/millis)%n",
        insertDuration.toMillis(), INSERT_COUNT / (double) insertDuration.toMillis());

    // SELECT benchmark
    CountDownLatch selectLatch = new CountDownLatch(SELECT_COUNT);
    Instant startQuery = Instant.now();
    for (int i = 0; i < SELECT_COUNT; i++) {
      String val = token.iterator().next();
      executor.submit(() -> {
        try {
          otpService.getOtp(val);
        } finally {
          selectLatch.countDown();
        }
      });
    }
    selectLatch.await();
    Duration queryDuration = Duration.between(startQuery, Instant.now());
    System.out.printf("🔍 Query completed in %d milliseconds (%.2f ops/millis)%n",
        queryDuration.toMillis(), SELECT_COUNT / (double) queryDuration.toMillis());

    executor.shutdown();
    otpService.dropTable();
    System.out.println("\n🏁 Benchmark finished for " + engineType + " table\n");
  }

}
