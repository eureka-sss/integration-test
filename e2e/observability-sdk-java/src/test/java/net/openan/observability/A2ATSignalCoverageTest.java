package net.openan.observability;

import org.junit.jupiter.api.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FIT-obs-sdk-a2at-coverage-001~006: A2A/A2A-T operation signal coverage.
 * Metric IDs aligned with a2at.yaml: task.count, task.duration,
 * negotiation.count, negotiation.rounds.
 */
@DisplayName("A2A-T Signal Coverage Tests")
class A2ATSignalCoverageTest {

    private ObservabilitySdk sdk;
    private Observability obs;

    @BeforeEach
    void setUp() {
        SdkConfig config = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4317")
                .protocol("grpc")
                .serviceName("test-a2at-coverage")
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

    @Test
    @DisplayName("FIT-obs-sdk-a2at-coverage-001: SendMessage CLIENT span")
    void sendMessageClientSpan() {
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
    @DisplayName("FIT-obs-sdk-a2at-coverage-002: SendMessage SERVER span")
    void sendMessageServerSpan() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.SERVER,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t",
                            "gen_ai.agent.a2at.task.type", "fault-diagnosis"))) {
                span.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-a2at-coverage-003: SendStreamingMessage with event and end children")
    void streamingMessageSpans() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan parent = obs.trace("SendStreamingMessage", SignalKind.SERVER,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendStreamingMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t",
                            "gen_ai.agent.a2at.task.type", "fault-diagnosis"))) {
                try (ObservationSpan event = obs.trace("SendStreamingMessage-event", SignalKind.CLIENT,
                        Map.of("gen_ai.agent.a2a.streaming-event", "progress",
                                "gen_ai.agent.a2at.extension.name", "task-t"), parent)) {
                    event.ok();
                }
                try (ObservationSpan end = obs.trace("SendStreamingMessage-end", SignalKind.CLIENT,
                        Map.of("gen_ai.agent.a2at.extension.name", "task-t"), parent)) {
                    end.ok();
                }
                parent.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-a2at-coverage-004: task management operations")
    void taskManagementOperations() {
        for (String op : new String[]{"GetTask", "ListTasks", "CancelTask", "SubscribeToTask"}) {
            assertDoesNotThrow(() -> {
                try (ObservationSpan span = obs.trace(op, SignalKind.CLIENT,
                        Map.of("gen_ai.agent.a2a.operation.name", op,
                                "gen_ai.agent.a2at.extension.name", "task-t"))) {
                    span.ok();
                }
            });
        }
    }

    @Test
    @DisplayName("FIT-obs-sdk-a2at-coverage-005: Negotiation-T extension")
    void negotiationExtension() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "negotiation-t",
                            "gen_ai.agent.a2at.negotiation.id", "neg-001",
                            "gen_ai.agent.a2at.negotiation.round", 1,
                            "gen_ai.agent.a2at.negotiation.performative", "PROPOSE"))) {
                span.ok();
            }
            obs.metric("negotiation.count", 1, Map.of(
                    "gen_ai.agent.a2at.extension.name", "negotiation-t"));
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-a2at-coverage-006: Notification-T and Authorization-T")
    void notificationAndAuthorizationExtensions() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan notif = obs.trace("SendPushNotification", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendPushNotification",
                            "gen_ai.agent.a2at.extension.name", "notification-t",
                            "gen_ai.agent.a2at.notification.topic", "fault-alert"))) {
                notif.ok();
            }
            try (ObservationSpan auth = obs.trace("SendMessage", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "authorization-t",
                            "gen_ai.agent.a2at.authorization.policy.operation.type", "query"))) {
                auth.ok();
            }
        });
    }
}
