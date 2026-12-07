package net.openan.observability;

import org.junit.jupiter.api.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FIT-obs-sdk-runtime-config-001~002: Runtime configuration.
 * Verifies setEnabled toggle and updateExporters hot-swap.
 */
@DisplayName("Runtime Config Tests")
class RuntimeConfigTest {

    /** FIT-obs-sdk-runtime-config-001: setEnabled(false) disables signals. */
    @Test
    @DisplayName("FIT-obs-sdk-runtime-config-001: setEnabled(false) disables signals")
    void setEnabledFalseDisablesSignals() {
        SdkConfig config = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4317")
                .protocol("grpc")
                .serviceName("test-disable")
                .enabled(true)
                .build();
        try (ObservabilitySdk sdk = ObservabilitySdk.start(config)) {
            assertTrue(sdk.isEnabled(), "SDK should start enabled");
            sdk.setEnabled(false);
            assertFalse(sdk.isEnabled(), "SDK should be disabled after setEnabled(false)");
            sdk.setEnabled(true);
            assertTrue(sdk.isEnabled(), "SDK should be re-enabled");
            sdk.flush(1, java.util.concurrent.TimeUnit.SECONDS);
        }
    }

    /** FIT-obs-sdk-runtime-config-002: updateExporters hot-swap. */
    @Test
    @DisplayName("FIT-obs-sdk-runtime-config-002: updateExporters hot-swap")
    void updateExportersHotSwap() {
        SdkConfig config1 = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4317")
                .protocol("grpc")
                .serviceName("test-hotswap-1")
                .enabled(true)
                .build();
        SdkConfig config2 = SdkConfig.builder()
                .endpoint("http://127.0.0.1:4318")
                .protocol("http/protobuf")
                .serviceName("test-hotswap-2")
                .enabled(true)
                .build();
        try (ObservabilitySdk sdk = ObservabilitySdk.start(config1)) {
            var result = sdk.updateExporters(config2);
            assertNotNull(result, "updateExporters should return a result code");
            result.join(2, java.util.concurrent.TimeUnit.SECONDS);
            sdk.flush(1, java.util.concurrent.TimeUnit.SECONDS);
        }
    }
}
