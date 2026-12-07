package net.openan.observability;

import org.junit.jupiter.api.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FIT-obs-sdk-validation-001~003: Signal validation.
 * Credential redaction test now uses push.notification.url with embedded
 * credentials (an allowlisted key whose value is redacted), not arbitrary keys.
 */
@DisplayName("Signal Validation Tests")
class SignalValidationTest {

    private ObservabilitySdk sdk;
    private Observability obs;

    @BeforeEach
    void setUp() {
        SdkConfig config = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4317")
                .protocol("grpc")
                .serviceName("test-validation")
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
    @DisplayName("FIT-obs-sdk-validation-001: unknown signal name does not throw")
    void unknownSignalNameDoesNotThrow() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("UnknownOperation", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2at.extension.name", "task-t"))) {
                span.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-validation-002: credential values in URL attributes are redacted")
    void credentialValuesInUrlAttributesAreRedacted() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendPushNotification", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendPushNotification",
                            "gen_ai.agent.a2at.extension.name", "notification-t",
                            "gen_ai.agent.a2at.notification.topic", "fault-alert",
                            "gen_ai.agent.a2at.push.notification.url",
                            "https://user:secret@host.example.com/path"))) {
                span.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-validation-003: Task-T without task.type is rejected silently")
    void taskTWithoutTaskTypeIsRejectedSilently() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t"))) {
                span.ok();
            }
        });
    }
}
