package net.openan.observability;

import org.junit.jupiter.api.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Supplementary FIT cases covering previously missing metrics, traces, and API methods.
 * Covers: 11 missing metric IDs, 7 missing trace names, 3 missing API methods.
 */
@DisplayName("Supplementary Coverage Tests")
class SupplementaryCoverageTest {

    private ObservabilitySdk sdk;
    private Observability obs;

    @BeforeEach
    void setUp() {
        SdkConfig config = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4317")
                .protocol("grpc")
                .serviceName("test-supplementary")
                .enabled(true)
                .build();
        sdk = ObservabilitySdk.start(config);
        obs = sdk.observe();
    }

    @AfterEach
    void tearDown() {
        if (sdk != null) {
            sdk.flush(2, java.util.concurrent.TimeUnit.SECONDS);
            sdk.close();
        }
    }

    // === Missing A2A metrics ===

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-001: gen_ai.client.operation.duration")
    void a2aClientOperationDuration() {
        assertDoesNotThrow(() -> obs.metric("gen_ai.client.operation.duration", 0.15, Map.of(
                "gen_ai.agent.a2a.operation.name", "SendMessage")));
    }

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-002: gen_ai.agent.a2a.streaming.duration")
    void a2aStreamingDuration() {
        assertDoesNotThrow(() -> obs.metric("gen_ai.agent.a2a.streaming.duration", 2.5, Map.of(
                "gen_ai.agent.a2a.operation.name", "SendStreamingMessage")));
    }

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-003: negotiation.rounds")
    void negotiationRounds() {
        assertDoesNotThrow(() -> obs.metric("negotiation.rounds", 3, Map.of(
                "gen_ai.agent.a2at.negotiation.result", "accept")));
    }

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-004: notification.count")
    void notificationCount() {
        assertDoesNotThrow(() -> obs.metric("notification.count", 1, Map.of(
                "gen_ai.agent.a2at.notification.topic", "fault-alert")));
    }

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-005: authorization.preauthorize.count")
    void authorizationPreauthorizeCount() {
        assertDoesNotThrow(() -> obs.metric("authorization.preauthorize.count", 1, Map.of(
                "gen_ai.agent.a2at.authorization.policy.operation.type", "query")));
    }

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-006: authorization.preauthorize.duration")
    void authorizationPreauthorizeDuration() {
        assertDoesNotThrow(() -> obs.metric("authorization.preauthorize.duration", 50, Map.of(
                "gen_ai.agent.a2at.authorization.policy.operation.type", "query")));
    }

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-007: authorization.execute.count")
    void authorizationExecuteCount() {
        assertDoesNotThrow(() -> obs.metric("authorization.execute.count", 1, Map.of(
                "gen_ai.agent.a2at.authorization.policy.operation.type", "execute")));
    }

    // === Missing agent metrics ===

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-008: substep.duration")
    void substepDuration() {
        assertDoesNotThrow(() -> obs.metric("substep.duration", 200, Map.of(
                "gen_ai.agent.a2at.substep.status", "success",
                "gen_ai.agent.name", "fault-diagnosis-agent")));
    }

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-009: substep.count")
    void substepCount() {
        assertDoesNotThrow(() -> obs.metric("substep.count", 1, Map.of(
                "gen_ai.agent.a2at.substep.status", "success",
                "gen_ai.agent.name", "fault-diagnosis-agent")));
    }

    // === Missing workflow metrics ===

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-010: step.duration")
    void stepDuration() {
        assertDoesNotThrow(() -> obs.metric("step.duration", 1000, Map.of(
                "gen_ai.agent.a2at.workflow.step.status", "success",
                "gen_ai.agent.name", "coordinator-agent")));
    }

    @Test
    @DisplayName("FIT-obs-sdk-metric-coverage-011: step.count")
    void stepCount() {
        assertDoesNotThrow(() -> obs.metric("step.count", 1, Map.of(
                "gen_ai.agent.a2at.workflow.step.status", "success",
                "gen_ai.agent.name", "coordinator-agent")));
    }

    // === Missing A2A traces ===

    @Test
    @DisplayName("FIT-obs-sdk-trace-coverage-001: SubscribeToTask-event and -end")
    void subscribeToTaskEventAndEnd() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan parent = obs.trace("SubscribeToTask", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SubscribeToTask",
                            "gen_ai.agent.a2at.extension.name", "task-t",
                            "gen_ai.agent.a2at.task.type", "fault-diagnosis"))) {
                try (ObservationSpan event = obs.trace("SubscribeToTask-event", SignalKind.CLIENT,
                        Map.of("gen_ai.agent.a2a.operation.name", "SubscribeToTask",
                                "gen_ai.agent.a2at.extension.name", "task-t"), parent)) {
                    event.ok();
                }
                try (ObservationSpan end = obs.trace("SubscribeToTask-end", SignalKind.CLIENT,
                        Map.of("gen_ai.agent.a2a.operation.name", "SubscribeToTask",
                                "gen_ai.agent.a2at.extension.name", "task-t"), parent)) {
                    end.ok();
                }
                parent.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-trace-coverage-002: push notification config CRUD")
    void pushNotificationConfigCRUD() {
        assertDoesNotThrow(() -> {
            for (String op : new String[]{
                    "CreateTaskPushNotificationConfig",
                    "GetTaskPushNotificationConfig",
                    "ListTaskPushNotificationConfigs",
                    "DeleteTaskPushNotificationConfig"}) {
                try (ObservationSpan span = obs.trace(op, SignalKind.CLIENT,
                        Map.of("gen_ai.agent.a2a.operation.name", op,
                                "gen_ai.agent.a2at.extension.name", "task-t",
                                "gen_ai.agent.a2at.task.type", "management"))) {
                    span.ok();
                }
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-trace-coverage-003: GetExtendedAgentCard (client-only)")
    void getExtendedAgentCard() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("GetExtendedAgentCard", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "GetExtendedAgentCard"))) {
                span.ok();
            }
        });
    }

    // === Missing API methods ===

    @Test
    @DisplayName("FIT-obs-sdk-api-coverage-001: log with Context parameter")
    void logWithContext() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.SERVER,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t",
                            "gen_ai.agent.a2at.task.type", "fault-diagnosis"))) {
                try (var scope = span.makeCurrent()) {
                    obs.log("message", LogSeverity.INFO, "log via context", Map.of(
                            "gen_ai.agent.a2at.extension.name", "task-t",
                            "gen_ai.agent.a2at.task.type", "fault-diagnosis"),
                            io.opentelemetry.context.Context.current());
                }
                span.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-api-coverage-002: ObservationSpan.error() no-arg")
    void spanErrorNoArg() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.SERVER,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t",
                            "gen_ai.agent.a2at.task.type", "fault-diagnosis"))) {
                span.error();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-api-coverage-003: ObservationSpan.end()")
    void spanEnd() {
        assertDoesNotThrow(() -> {
            ObservationSpan span = obs.trace("SendMessage", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t",
                            "gen_ai.agent.a2at.task.type", "fault-diagnosis"));
            span.ok();
            span.end();
        });
    }

    // === Fix: Log4j2BridgeTest reflection check ===

    @Test
    @DisplayName("FIT-obs-sdk-log4j2-003: Log4j2 create method via reflection")
    void log4j2CreateMethodReflection() {
        assertDoesNotThrow(() -> {
            var appenderClass = Class.forName(
                    "net.openan.observability.log4j2.OpenanObservabilityLog4j2Appender");
            var createMethod = appenderClass.getDeclaredMethod("create",
                    String.class, Observability.class, String.class, String.class);
            assertNotNull(createMethod, "create method should exist via reflection");
        });
    }
}
