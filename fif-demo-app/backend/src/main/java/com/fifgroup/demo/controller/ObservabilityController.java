package com.fifgroup.demo.controller;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/demo")
public class ObservabilityController {

    private static final Logger log = LoggerFactory.getLogger(ObservabilityController.class);
    private final Random random = new Random();
    private final Counter creditRequestCounter;
    private final Counter errorCounter;
    private final Timer creditProcessingTimer;
    private final MeterRegistry meterRegistry;

    public ObservabilityController(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.creditRequestCounter = Counter.builder("fif_credit_requests_total")
                .description("Total kredit applications").register(meterRegistry);
        this.errorCounter = Counter.builder("fif_errors_total")
                .description("Total errors").register(meterRegistry);
        this.creditProcessingTimer = Timer.builder("fif_credit_processing_duration")
                .description("Time to process credit").register(meterRegistry);
    }

    @PostMapping("/kredit/process")
    public ResponseEntity<?> processCredit(@RequestBody Map<String, Object> req) throws InterruptedException {
        Timer.Sample sample = Timer.start(meterRegistry);
        creditRequestCounter.increment();
        String correlationId = req.containsKey("correlationId") ? (String) req.get("correlationId") : "unknown";
        log.info("CREDIT_PROCESS_START | correlationId={} | motorId={}", correlationId, req.get("motorId"));
        int processingTime = 50 + random.nextInt(450);
        Thread.sleep(processingTime);

        if (random.nextInt(100) < 5) {
            errorCounter.increment();
            log.error("CREDIT_PROCESS_ERROR | correlationId={} | error=Simulasi error: Database timeout", correlationId);
            sample.stop(creditProcessingTimer);
            Map<String, Object> errResp = new LinkedHashMap<String, Object>();
            errResp.put("error", "Internal Server Error");
            errResp.put("correlationId", correlationId);
            return ResponseEntity.status(500).body(errResp);
        }

        log.info("CREDIT_PROCESS_SUCCESS | correlationId={} | processingTime={}ms", correlationId, processingTime);
        sample.stop(creditProcessingTimer);
        Map<String, Object> resp = new LinkedHashMap<String, Object>();
        resp.put("status", "APPROVED");
        resp.put("applicationId", "APP-" + System.currentTimeMillis());
        resp.put("processingTime", processingTime + "ms");
        resp.put("correlationId", correlationId);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/ping")
    public ResponseEntity<?> ping() {
        Map<String, Object> resp = new LinkedHashMap<String, Object>();
        resp.put("status", "pong");
        resp.put("timestamp", System.currentTimeMillis());
        resp.put("service", "fif-demo-app");
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/slow-query")
    public ResponseEntity<?> slowQuery() throws InterruptedException {
        String correlationId = "slow-" + System.currentTimeMillis();
        log.info("SLOW_QUERY_START | correlationId={}", correlationId);
        int delay = 500 + random.nextInt(2500);
        Thread.sleep(delay);
        log.info("SLOW_QUERY_END | correlationId={} | duration={}ms", correlationId, delay);
        Map<String, Object> resp = new LinkedHashMap<String, Object>();
        resp.put("result", "data");
        resp.put("duration", delay + "ms");
        resp.put("correlationId", correlationId);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/trace-demo")
    public ResponseEntity<?> traceDemo() throws InterruptedException {
        String traceId = "trace-" + System.currentTimeMillis();
        log.info("TRACE | traceId={} | step=API_GATEWAY | duration=5ms", traceId);
        Thread.sleep(5);
        log.info("TRACE | traceId={} | step=CREDIT_SERVICE | start", traceId);
        Thread.sleep(50 + random.nextInt(100));
        int dbTime = 100 + random.nextInt(400);
        log.info("TRACE | traceId={} | step=DATABASE | query=SELECT_CREDIT", traceId);
        Thread.sleep(dbTime);
        log.info("TRACE | traceId={} | step=DATABASE | duration={}ms", traceId, dbTime);
        log.info("TRACE | traceId={} | step=NOTIFICATION | duration=10ms", traceId);
        Thread.sleep(10);

        Map<String, Object> resp = new LinkedHashMap<String, Object>();
        resp.put("traceId", traceId);
        resp.put("steps", new String[]{
                "API_GATEWAY (5ms)",
                "CREDIT_SERVICE (~75ms)",
                "DATABASE (" + dbTime + "ms)",
                "NOTIFICATION (10ms)"
        });
        resp.put("bottleneck", dbTime > 200 ? "DATABASE — query lambat!" : "Normal");
        resp.put("totalTime", (5 + 75 + dbTime + 10) + "ms");
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/trigger-metrics")
    public ResponseEntity<?> triggerMetrics(@RequestParam(defaultValue = "10") int count) throws InterruptedException {
        for (int i = 0; i < count; i++) {
            creditRequestCounter.increment();
            if (i % 5 == 0) {
                errorCounter.increment();
                log.error("SIMULATED_ERROR | iteration={}", i);
            }
            Thread.sleep(10);
        }
        Map<String, Object> resp = new LinkedHashMap<String, Object>();
        resp.put("status", "done");
        resp.put("triggered", count);
        resp.put("message", "Buka Grafana untuk lihat metrics!");
        return ResponseEntity.ok(resp);
    }
}
