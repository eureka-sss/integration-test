package net.openan.observability;

import org.junit.jupiter.api.*;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FIT-obs-sdk-log4j2-001~002: Log4j2 bridge + general logRecord API.
 * Now includes functional logRecord() test (covers previous gap).
 */
@DisplayName("Log4j2 Bridge Tests")
class Log4j2BridgeTest {

    private ObservabilitySdk sdk;
    private Observability obs;

    @BeforeEach
    void setUp() {
        SdkConfig config = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4317")
                .protocol("grpc")
                .serviceName("test-log4j2")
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
    @DisplayName("FIT-obs-sdk-log4j2-001: Log4j2 appender class is loadable")
    void log4j2AppenderClassIsLoadable() {
        assertDoesNotThrow(() -> {
            var appenderClass = Class.forName(
                    "net.openan.observability.log4j2.OpenanObservabilityLog4j2Appender");
            assertNotNull(appenderClass, "Log4j2 bridge appender class should be loadable");
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-log4j2-002: general logRecord API creates log without schema")
    void generalLogRecordApiCreatesLog() {
        assertDoesNotThrow(() -> {
            obs.logRecord(LogSeverity.WARN, "application event", Map.of("key", "value"));
            obs.logRecord("error-event", LogSeverity.ERROR, "error event",
                    Map.of("key", "value"),
                    Instant.now(), new RuntimeException("test"), null);
        });
    }
}
