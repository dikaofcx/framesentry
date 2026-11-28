package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class RustPerfConfigPolicyTest {
    @Test
    void readsEnabledAndDisabledGovernorSettings() {
        assertEquals(Optional.of(true), RustPerfConfigPolicy.governorEnabled("{\"governor\": true}"));
        assertEquals(Optional.of(false), RustPerfConfigPolicy.governorEnabled("{\"governor\": false}"));
    }

    @Test
    void leavesMissingOrMalformedSettingsUnknown() {
        assertTrue(RustPerfConfigPolicy.governorEnabled("{\"targetFps\": 500}").isEmpty());
        assertTrue(RustPerfConfigPolicy.governorEnabled("not json").isEmpty());
    }
}
