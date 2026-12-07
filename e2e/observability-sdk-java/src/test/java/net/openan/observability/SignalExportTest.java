package net.openan.observability;

import org.junit.jupiter.api.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FIT-obs-sdk-signal-export-001~008: Trace/Metric/Log end-to-end signal export.
 * All attribute names and metric IDs align with the YAML signal definitions
 * (src/main/resources/observability/a2at.yaml, workflow.yaml, agent.yaml).
 */
@DisplayName("Signal Export Tests")
class SignalExportTest {

    private ObservabilitySdk sdk;
    private Observability obs;

    @BeforeEach
    void setUp() {
        SdkConfig config = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4317")
                .protocol("grpc")
                .serviceName("test-signal-export")
                .enabled(true)
                .build();
        sdk = ObservabilitySdk.start(config);
        obs = sdk.observe();
    }

    @AfterEach
    void tearDown() {
        if (sdk != null) {
            sdk.flush(5, java.util.concurrent.TimeUnit.SECONDS);
            sdk.close();
        }
    }

    @Test
    @DisplayName("FIT-obs-sdk-signal-export-001: SDK starts and is enabled")
    void sdkStartsAndIsEnabled() {
        assertNotNull(sdk, "start() should return non-null");
        assertNotNull(obs, "observe() should return non-null");
        assertTrue(sdk.isEnabled(), "isEnabled() should return true");
        assertTrue(sdk.flush(5, java.util.concurrent.TimeUnit.SECONDS), "flush should complete");
    }

    @Test
    @DisplayName("FIT-obs-sdk-signal-export-002: trace span with valid task-t attributes")
    void traceSpanWithValidTaskTAttributes() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t",
                            "gen_ai.agent.a2at.task.type", "fault-diagnosis"))) {
                span.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-signal-export-003: metric with valid task-t dimensions")
    void metricWithValidTaskTDimensions() {
        assertDoesNotThrow(() -> {
            obs.metric("task.count", 1, Map.of(
                    "gen_ai.agent.a2at.task.type", "fault-diagnosis",
                    "a2at.span.side", "server"));
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-signal-export-004: log record with valid message attributes")
    void logRecordWithValidMessageAttributes() {
        assertDoesNotThrow(() -> {
            obs.log("message", LogSeverity.INFO, "test body", Map.of(
                    "gen_ai.agent.a2at.extension.name", "task-t",
                    "gen_ai.agent.a2at.task.type", "fault-diagnosis"));
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-signal-export-005: span error records exception")
    void spanErrorRecordsException() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.SERVER,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t"))) {
                span.error(new RuntimeException("test failure"));
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-signal-export-006: metric linked to span context")
    void metricLinkedToSpanContext() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.SERVER,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t"))) {
                obs.metric("task.duration", 150, Map.of(
                        "gen_ai.agent.a2at.task.type", "fault-diagnosis",
                        "a2at.span.side", "server"), span);
                span.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-signal-export-007: log attached to span context")
    void logAttachedToSpanContext() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.SERVER,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t"))) {
                obs.log("message", LogSeverity.INFO, "task received", Map.of(
                        "gen_ai.agent.a2at.extension.name", "task-t"), span);
                span.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-signal-export-008: flush forces immediate export")
    void flushForcesImmediateExport() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t"))) {
                span.ok();
            }
        });
        assertTrue(sdk.flush(5, java.util.concurrent.TimeUnit.SECONDS), "flush should complete within timeout");
    }
}
