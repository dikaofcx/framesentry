package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RustPerfConfigPolicyTest {
    @TempDir
    Path tempDir;

    @Test
    void readsEnabledAndDisabledGovernorSettings() {
        assertEquals(Optional.of(true), RustPerfConfigPolicy.governorEnabled("{\"governor\": true}"));
        assertEquals(Optional.of(false), RustPerfConfigPolicy.governorEnabled("{\"governor\": false}"));
    }

    @Test
    void leavesMissingOrMalformedSettingsUnknown() {
        assertTrue(RustPerfConfigPolicy.governorEnabled("").isEmpty());
        assertTrue(RustPerfConfigPolicy.governorEnabled("{\"targetFps\": 500}").isEmpty());
        assertTrue(RustPerfConfigPolicy.governorEnabled("not json").isEmpty());
    }

    @Test
    void missingAndEmptyFilesRemainUnknown() throws IOException {
        Path missing = tempDir.resolve("missing-rustperf.json");
        Path empty = tempDir.resolve("empty-rustperf.json");
        Files.writeString(empty, "  \n");

        assertTrue(RustPerfConfigPolicy.readGovernor(missing).isEmpty());
        assertTrue(RustPerfConfigPolicy.readGovernor(empty).isEmpty());
        Files.writeString(empty, "{\"governor\": false}");
        assertEquals(Optional.of(false), RustPerfConfigPolicy.readGovernor(empty));
    }
}
