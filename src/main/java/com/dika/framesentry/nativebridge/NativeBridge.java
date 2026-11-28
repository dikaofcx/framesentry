package com.dika.framesentry.nativebridge;

import com.dika.framesentry.RenderDistancePolicy;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class NativeBridge {
    private static final boolean NATIVE_AVAILABLE = loadBundledLibrary();

    private NativeBridge() {
    }

    public static boolean isNativeAvailable() {
        return NATIVE_AVAILABLE;
    }

    public static int nextDistance(int current, int min, int max, int fps, int lowFps, int recoveryFps) {
        if (NATIVE_AVAILABLE) {
            return nativeNextDistance(current, min, max, fps, lowFps, recoveryFps);
        }
        return RenderDistancePolicy.nextDistance(current, min, max, fps, lowFps, recoveryFps);
    }

    private static boolean loadBundledLibrary() {
        String platform = platformKey();
        String filename = libraryFilename();
        if (platform == null || filename == null) {
            return false;
        }
        String resource = "/native/" + platform + "/" + filename;
        try (InputStream input = NativeBridge.class.getResourceAsStream(resource)) {
            if (input == null) {
                return false;
            }
            Path directory = Files.createTempDirectory("framesentry-native-");
            Path library = directory.resolve(filename);
            Files.copy(input, library);
            library.toFile().deleteOnExit();
            directory.toFile().deleteOnExit();
            System.load(library.toAbsolutePath().toString());
            return true;
        } catch (IOException | UnsatisfiedLinkError | SecurityException exception) {
            return false;
        }
    }

    private static String platformKey() {
        String os = System.getProperty("os.name", "").toLowerCase();
        String arch = System.getProperty("os.arch", "").toLowerCase();
        String normalizedArch = switch (arch) {
            case "amd64", "x86_64" -> "x86_64";
            case "aarch64", "arm64" -> "aarch64";
            default -> null;
        };
        if (normalizedArch == null) {
            return null;
        }
        String platform = os.contains("win") ? "windows"
                : (os.contains("mac") || os.contains("darwin") ? "macos"
                : (os.contains("linux") ? "linux" : null));
        return platform == null ? null : platform + "-" + normalizedArch;
    }

    private static String libraryFilename() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            return "framesentry_native.dll";
        }
        if (os.contains("mac") || os.contains("darwin")) {
            return "libframesentry_native.dylib";
        }
        if (os.contains("linux")) {
            return "libframesentry_native.so";
        }
        return null;
    }

    private static native int nativeNextDistance(int current, int min, int max, int fps, int lowFps, int recoveryFps);
}
