package net.openan.observability;

import org.junit.jupiter.api.*;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FIT-obs-sdk-propagation-001~002: W3C Trace Context propagation.
 * inject() is called within span.makeCurrent() scope.
 */
@DisplayName("Trace Context Propagation Tests")
class TraceContextPropagationTest {

    private ObservabilitySdk sdk;
    private Observability obs;

    @BeforeEach
    void setUp() {
        SdkConfig config = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4317")
                .protocol("grpc")
                .serviceName("test-propagation")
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
    @DisplayName("FIT-obs-sdk-propagation-001: inject traceparent into carrier")
    void injectTraceparentIntoCarrier() {
        Map<String, String> carrier = new HashMap<>();
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t"))) {
                try (var scope = span.makeCurrent()) {
                    TraceContextPropagation.inject(carrier, (c, k, v) -> c.put(k, v));
                }
                span.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-propagation-002: extract traceparent and create child span")
    void extractTraceparentAndCreateChildSpan() {
        Map<String, String> carrier = new HashMap<>();
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("SendMessage", SignalKind.CLIENT,
                    Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                            "gen_ai.agent.a2at.extension.name", "task-t"))) {
                try (var scope = span.makeCurrent()) {
                    TraceContextPropagation.inject(carrier, (c, k, v) -> c.put(k, v));
                }
                span.ok();
            }
        });
        assertDoesNotThrow(() -> {
            try (var scope = TraceContextPropagation.extractToCurrent(carrier,
                    new TraceContextPropagation.Getter<Map<String, String>>() {
                        @Override
                        public Iterable<String> keys(Map<String, String> c) { return c.keySet(); }
                        @Override
                        public String get(Map<String, String> c, String key) { return c.get(key); }
                    })) {
                try (ObservationSpan child = obs.trace("SendMessage", SignalKind.SERVER,
                        Map.of("gen_ai.agent.a2a.operation.name", "SendMessage",
                                "gen_ai.agent.a2at.extension.name", "task-t"))) {
                    child.ok();
                }
            }
        });
    }
}
