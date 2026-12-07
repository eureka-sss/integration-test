package net.openan.observability;

import org.junit.jupiter.api.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FIT-obs-sdk-agent-001~003: Agent substep + token usage signals.
 * Token usage metrics now include ALL required dimensions:
 * gen_ai.operation.name, gen_ai.provider.name, gen_ai.token.modality.
 */
@DisplayName("Agent Signal Tests")
class AgentSignalTest {

    private ObservabilitySdk sdk;
    private Observability obs;

    @BeforeEach
    void setUp() {
        SdkConfig config = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4317")
                .protocol("grpc")
                .serviceName("test-agent")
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
    @DisplayName("FIT-obs-sdk-agent-001: substep span with agent name")
    void substepSpan() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("substep.analyze", SignalKind.INTERNAL,
                    Map.of("gen_ai.agent.name", "fault-diagnosis-agent",
                            "gen_ai.agent.a2at.substep.name", "analyze",
                            "gen_ai.agent.a2at.substep.status", "success"))) {
                span.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-agent-002: token usage metrics with required dimensions")
    void tokenUsageMetrics() {
        Map<String, ?> tokenDims = Map.of(
                "gen_ai.operation.name", "inference",
                "gen_ai.provider.name", "deepseek",
                "gen_ai.token.modality", "text");
        assertDoesNotThrow(() -> {
            obs.metric("gen_ai.client.inference.usage.input_tokens", 1500, tokenDims);
            obs.metric("gen_ai.client.inference.usage.output_tokens", 800, tokenDims);
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-agent-003: agent lifecycle log and substep log")
    void agentLifecycleAndSubstepLog() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan substep = obs.trace("substep.analyze", SignalKind.INTERNAL,
                    Map.of("gen_ai.agent.name", "fault-diagnosis-agent",
                            "gen_ai.agent.a2at.substep.name", "analyze",
                            "gen_ai.agent.a2at.substep.status", "running"))) {
                obs.log("agent.lcm", LogSeverity.INFO, "agent started", Map.of(
                        "gen_ai.agent.name", "fault-diagnosis-agent",
                        "gen_ai.agent.a2at.agent.state", "active"), substep);
                substep.attributes(Map.of("gen_ai.agent.a2at.substep.status", "success"));
                obs.log("substep", LogSeverity.INFO, "completed", Map.of(
                        "gen_ai.agent.name", "fault-diagnosis-agent",
                        "gen_ai.agent.a2at.substep.name", "analyze",
                        "gen_ai.agent.a2at.substep.status", "success"), substep);
                substep.ok();
            }
        });
    }
}
