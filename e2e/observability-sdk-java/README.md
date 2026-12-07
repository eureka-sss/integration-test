# Observability SDK Java E2E

JUnit 5 integration tests for the OpenAN Observability SDK for Java
(`net.openan:observability-sdk`). The suite verifies that Trace, Metric, and
Log signals produced by the SDK are correctly exported via OTLP and arrive at
the storage backends (Prometheus, Jaeger, OpenSearch). It also covers signal
validation, OTLP configuration, runtime reconfiguration, W3C trace-context
propagation, and the Log4j2 bridge.

## Prerequisites

1. Install the SDK into the local Maven repository:

   ```bash
   cd observability-sdk-java
   mvn install -DskipTests
   ```

2. Start the local storage stack (optional — only for storage-export tests):

   ```bash
   cd observability-sdk-java/deploy/local-storage
   docker compose up -d
   ```

3. Copy the environment template and fill in real values:

   ```bash
   cp e2e/.env.template e2e/.env
   ```

## Run

```bash
mvn -f e2e/observability-sdk-java/pom.xml test
```

Run a single topic:

```bash
mvn -f e2e/observability-sdk-java/pom.xml test \
  -Dtest=SignalExportTest
```

## Environment Variables

The suite reads from `e2e/.env` (see `e2e/.env.template` for the full contract).
The observability-sdk-java specific variables are:

| Variable | Description | Default |
|----------|-------------|---------|
| `OBS_SDK_VERSION` | SDK artifact version | `0.1.0-SNAPSHOT` |
| `OBS_COLLECTOR_GRPC_URL` | OTel Collector OTLP gRPC endpoint | `http://127.0.0.1:4317` |
| `OBS_COLLECTOR_HTTP_URL` | OTel Collector OTLP HTTP endpoint | `http://127.0.0.1:4318` |
| `OBS_PROMETHEUS_URL` | Prometheus query API | `http://127.0.0.1:9090` |
| `OBS_JAEGER_URL` | Jaeger query API | `http://127.0.0.1:16686` |
| `OBS_OPENSEARCH_URL` | OpenSearch API | `https://127.0.0.1:9200` |
| `OBS_OPENSEARCH_USER` | OpenSearch user | `admin` |
| `OBS_OPENSEARCH_PASS` | OpenSearch password | `admin` |
| `OBS_STORAGE_COMPOSE` | Path to local-storage compose.yaml | — |

When the storage stack is not running, the storage-export tests are skipped
automatically (Assumptions.assumeTrue).

## Case Inventory

| Case ID Range | Test Class | Topic |
|---|---|---|
| FIT-obs-sdk-signal-export-001~008 | `SignalExportTest` | Trace/Metric/Log end-to-end export to storage |
| FIT-obs-sdk-a2at-coverage-001~006 | `A2ATSignalCoverageTest` | A2A/A2A-T operation signal coverage |
| FIT-obs-sdk-workflow-001~004 | `WorkflowSignalTest` | Workflow + step signals |
| FIT-obs-sdk-agent-001~003 | `AgentSignalTest` | Agent substep + token usage signals |
| FIT-obs-sdk-otlp-config-001~005 | `OtlpExportConfigTest` | OTLP gRPC/HTTP, headers, mTLS, timeout, flush |
| FIT-obs-sdk-runtime-config-001~002 | `RuntimeConfigTest` | setEnabled toggle, updateExporters hot-swap |
| FIT-obs-sdk-validation-001~003 | `SignalValidationTest` | Invalid signal rejection, credential redaction, scope enforcement |
| FIT-obs-sdk-propagation-001~002 | `TraceContextPropagationTest` | W3C traceparent inject/extract |
| FIT-obs-sdk-log4j2-001~002 | `Log4j2BridgeTest` | Log4j2 bridge forwarding |
