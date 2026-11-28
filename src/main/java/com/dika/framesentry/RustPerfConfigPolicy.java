package com.dika.framesentry;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the only RustPerf setting that can compete for vanilla render-distance ownership. */
final class RustPerfConfigPolicy {
    private static final Pattern GOVERNOR = Pattern.compile(
            "\\\"governor\\\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);

    private RustPerfConfigPolicy() {
    }

    static Optional<Boolean> governorEnabled(String json) {
        Matcher matcher = GOVERNOR.matcher(json);
        return matcher.find() ? Optional.of(Boolean.parseBoolean(matcher.group(1))) : Optional.empty();
    }
}
