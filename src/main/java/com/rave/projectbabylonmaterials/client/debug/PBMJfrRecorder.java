package com.rave.projectbabylonmaterials.client.debug;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.debug.PBMHttpProfiler;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import jdk.jfr.Configuration;
import jdk.jfr.FlightRecorder;
import jdk.jfr.Recording;
import jdk.jfr.RecordingState;

final class PBMJfrRecorder {
    private static Recording recording;
    private static Path destination;
    private static Consumer<Path> onSaved;
    private static volatile boolean saving;

    private PBMJfrRecorder() { }

    static Path start(Path gameDirectory, int seconds, Consumer<Path> completion) {
        if (recording != null || saving) {
            ProjectBabylonMaterials.LOGGER.warn("[PB JFR] Another render recording is active or still saving");
            return null;
        }
        Recording next = null;
        try {
            if (!FlightRecorder.isAvailable()) {
                ProjectBabylonMaterials.LOGGER.warn("[PB JFR] Flight Recorder is unavailable in this Java runtime");
                return null;
            }
            Path directory = gameDirectory.toAbsolutePath().normalize().resolve("logs");
            Files.createDirectories(directory);
            next = new Recording(Configuration.getConfiguration("profile"));
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"));
            Path path = directory.resolve("pb-render-" + timestamp + "-" + next.getId() + ".jfr");
            next.setName("Project Babylon render profile");
            next.setToDisk(true);
            next.setMaxSize(128L * 1024 * 1024);
            next.setMaxAge(Duration.ofSeconds(90));
            next.setDestination(path);
            next.setDumpOnExit(true);
            next.setDuration(Duration.ofSeconds(seconds + 10L));
            next.enable("jdk.ExecutionSample").withPeriod(Duration.ofMillis(5));
            next.enable("jdk.NativeMethodSample").withPeriod(Duration.ofMillis(5));
            next.enable("jdk.ThreadPark").withThreshold(Duration.ofMillis(1)).withStackTrace();
            next.enable("jdk.ThreadSleep").withThreshold(Duration.ofMillis(1)).withStackTrace();
            next.enable("jdk.JavaMonitorEnter").withThreshold(Duration.ofMillis(1)).withStackTrace();
            next.enable("jdk.JavaMonitorWait").withThreshold(Duration.ofMillis(1)).withStackTrace();
            next.enable("jdk.FileRead").withThreshold(Duration.ofMillis(1)).withStackTrace();
            next.enable("jdk.FileWrite").withThreshold(Duration.ofMillis(1)).withStackTrace();
            next.enable("jdk.ThreadCPULoad").withPeriod(Duration.ofSeconds(1));
            next.enable("jdk.ThreadAllocationStatistics").withPeriod(Duration.ofSeconds(1));
            next.enable("jdk.ObjectAllocationSample").withStackTrace();
            next.enable("jdk.GarbageCollection");
            next.enable("jdk.GCHeapSummary");
            next.enable("projectbabylon.HttpClientOwner");
            next.enable("projectbabylon.HttpThread");
            next.enable("projectbabylon.HttpSummary");
            next.start();
            PBMHttpProfiler.start(seconds);
            recording = next;
            destination = path;
            onSaved = completion;
            ProjectBabylonMaterials.LOGGER.info("[PB JFR] Started: {}. Java/native sample period=5ms; max size=128MiB; other recordings are untouched",
                    path);
            ProjectBabylonMaterials.LOGGER.info("[PB HTTP Profile] Enabled for this JFR: owner registration, HTTP thread CPU/allocation deltas and TLS stacks every 5s; no request URLs, headers or bodies are recorded by these diagnostics");
            return path;
        } catch (Exception exception) {
            if (next != null) next.close();
            ProjectBabylonMaterials.LOGGER.warn("[PB JFR] Unable to start recording", exception);
            return null;
        }
    }

    static void finish() {
        Recording current = recording;
        if (current == null) return;
        Path path = destination;
        Consumer<Path> completion = onSaved;
        recording = null;
        destination = null;
        onSaved = null;
        saving = true;
        Thread writer = new Thread(() -> {
            try (current) {
                PBMHttpProfiler.stop();
                if (current.getState() == RecordingState.RUNNING) current.stop();
                if (!Files.isRegularFile(path) || Files.size(path) == 0) throw new IOException("Recording file is empty: " + path);
                ProjectBabylonMaterials.LOGGER.info("[PB JFR] Saved: {} ({} bytes)", path, Files.size(path));
                if (completion != null) completion.accept(path);
            } catch (Exception exception) {
                ProjectBabylonMaterials.LOGGER.warn("[PB JFR] Unable to finish recording: " + path, exception);
            } finally {
                saving = false;
            }
        }, "PB JFR writer");
        writer.setDaemon(false);
        writer.start();
    }
}
