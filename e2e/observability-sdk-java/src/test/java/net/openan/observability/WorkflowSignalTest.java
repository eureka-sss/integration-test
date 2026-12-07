package net.openan.observability;

import org.junit.jupiter.api.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FIT-obs-sdk-workflow-001~004: Workflow + step signals.
 * Attribute names aligned with workflow.yaml: workflow.id/type/status,
 * workflow.step.name/id/status (NOT gen_ai.agent.a2at.workflow.step).
 */
@DisplayName("Workflow Signal Tests")
class WorkflowSignalTest {

    private ObservabilitySdk sdk;
    private Observability obs;

    @BeforeEach
    void setUp() {
        SdkConfig config = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4317")
                .protocol("grpc")
                .serviceName("test-workflow")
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
    @DisplayName("FIT-obs-sdk-workflow-001: workflow root span")
    void workflowRootSpan() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan span = obs.trace("workflow", SignalKind.INTERNAL,
                    Map.of("gen_ai.agent.a2at.workflow.id", "wf-001",
                            "gen_ai.agent.a2at.workflow.type", "fault-diagnosis",
                            "gen_ai.agent.a2at.workflow.status", "running"))) {
                span.attributes(Map.of("gen_ai.agent.a2at.workflow.status", "success"));
                span.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-workflow-002: step span as child of workflow")
    void stepSpanChildOfWorkflow() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan wf = obs.trace("workflow", SignalKind.INTERNAL,
                    Map.of("gen_ai.agent.a2at.workflow.id", "wf-002",
                            "gen_ai.agent.a2at.workflow.type", "fault-diagnosis",
                            "gen_ai.agent.a2at.workflow.status", "running"))) {
                try (ObservationSpan step = obs.trace("step.intake", SignalKind.INTERNAL,
                        Map.of("gen_ai.agent.a2at.workflow.step", "intake",
                                "gen_ai.agent.a2at.workflow.step.id", "step-0",
                                "gen_ai.agent.a2at.workflow.step.status", "success"), wf)) {
                    step.ok();
                }
                wf.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-workflow-003: workflow and step metrics")
    void workflowAndStepMetrics() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan wf = obs.trace("workflow", SignalKind.INTERNAL,
                    Map.of("gen_ai.agent.a2at.workflow.id", "wf-003",
                            "gen_ai.agent.a2at.workflow.type", "complaint-handling",
                            "gen_ai.agent.a2at.workflow.status", "running"))) {
                obs.metric("workflow.duration", 5000, Map.of(
                        "gen_ai.agent.a2at.workflow.type", "complaint-handling",
                        "gen_ai.agent.a2at.workflow.status", "success"), wf);
                obs.metric("workflow.count", 1, Map.of(
                        "gen_ai.agent.a2at.workflow.type", "complaint-handling",
                        "gen_ai.agent.a2at.workflow.status", "success"), wf);
                wf.ok();
            }
        });
    }

    @Test
    @DisplayName("FIT-obs-sdk-workflow-004: workflow and step logs")
    void workflowAndStepLogs() {
        assertDoesNotThrow(() -> {
            try (ObservationSpan wf = obs.trace("workflow", SignalKind.INTERNAL,
                    Map.of("gen_ai.agent.a2at.workflow.id", "wf-004",
                            "gen_ai.agent.a2at.workflow.type", "fault-diagnosis",
                            "gen_ai.agent.a2at.workflow.status", "running"))) {
                obs.log("workflow", LogSeverity.INFO, "workflow started", Map.of(
                        "gen_ai.agent.a2at.workflow.id", "wf-004"), wf);
                try (ObservationSpan step = obs.trace("step.diagnosis", SignalKind.INTERNAL,
                        Map.of("gen_ai.agent.a2at.workflow.step", "diagnosis",
                                "gen_ai.agent.a2at.workflow.step.id", "step-1",
                                "gen_ai.agent.a2at.workflow.step.status", "success"), wf)) {
                    obs.log("step", LogSeverity.INFO, "step completed", Map.of(
                            "gen_ai.agent.a2at.workflow.step", "diagnosis"), step);
                    step.ok();
                }
                wf.ok();
            }
        });
    }
}
