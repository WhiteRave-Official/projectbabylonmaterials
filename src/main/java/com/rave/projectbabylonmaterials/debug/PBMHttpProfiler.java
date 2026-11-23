package com.rave.projectbabylonmaterials.debug;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import jdk.jfr.Category;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.StackTrace;

public final class PBMHttpProfiler {
    private static final int MAX_CLIENTS = 128;
    private static final int MAX_THREADS = 128;
    private static final Pattern CLIENT_ID = Pattern.compile("\\((\\d+)\\)$");
    private static final Pattern THREAD_CLIENT_ID = Pattern.compile("^HttpClient-(\\d+)-");
    private static final Map<Integer, Client> CLIENTS = new LinkedHashMap<>();
    private static Session session;

    private record Client(String owner, int id, long connectTimeoutMillis) { }
    private record Counters(long nanos, long cpu, long allocated) { }

    private PBMHttpProfiler() { }

    public static void registerClient(String owner, HttpClient client) {
        if (client == null || !client.getClass().getName().startsWith("jdk.internal.net.http.")) return;
        var match = CLIENT_ID.matcher(client.toString());
        if (!match.find()) return;
        int id;
        try {
            id = Integer.parseInt(match.group(1));
        } catch (NumberFormatException exception) {
            return;
        }
        synchronized (CLIENTS) {
            CLIENTS.put(id, new Client(owner, id, client.connectTimeout().map(java.time.Duration::toMillis).orElse(-1L)));
            while (CLIENTS.size() > MAX_CLIENTS) CLIENTS.remove(CLIENTS.keySet().iterator().next());
        }
    }

    public static synchronized void start(int seconds) {
        stop();
        Session next = new Session(seconds);
        try {
            next.sample();
            next.executor.scheduleAtFixedRate(next::sampleSafely, 5, 5, TimeUnit.SECONDS);
            session = next;
        } catch (RuntimeException exception) {
            next.executor.shutdownNow();
            ProjectBabylonMaterials.LOGGER.warn("[PB HTTP Profile] Unable to start diagnostics", exception);
        }
    }

    public static synchronized void stop() {
        Session current = session;
        session = null;
        if (current == null) return;
        current.executor.shutdownNow();
        current.sampleSafely();
    }

    private static List<Client> clients() {
        synchronized (CLIENTS) {
            return new ArrayList<>(CLIENTS.values());
        }
    }

    private static final class Session {
        private final java.lang.management.ThreadMXBean threads = ManagementFactory.getThreadMXBean();
        private final com.sun.management.ThreadMXBean allocation = threads instanceof com.sun.management.ThreadMXBean bean ? bean : null;
        private final List<GarbageCollectorMXBean> collectors = ManagementFactory.getGarbageCollectorMXBeans();
        private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "PB HTTP profiler");
            thread.setDaemon(true);
            return thread;
        });
        private final Map<Long, Counters> previous = new HashMap<>();
        private final Set<Integer> reportedClients = new HashSet<>();
        private long previousNanos;
        private long previousCollections;
        private long previousCollectionMillis;
        private final long deadline;

        Session(int seconds) {
            deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(seconds + 10L);
        }

        void sampleSafely() {
            try {
                sample();
            } catch (RuntimeException exception) {
                ProjectBabylonMaterials.LOGGER.warn("[PB HTTP Profile] Diagnostic sample failed: {}", exception.getClass().getSimpleName());
            } finally {
                if (System.nanoTime() >= deadline) executor.shutdown();
            }
        }

        synchronized void sample() {
            long now = System.nanoTime();
            Map<Integer, String> owners = new HashMap<>();
            for (Client client : clients()) {
                owners.put(client.id, client.owner);
                if (reportedClients.add(client.id)) {
                    ClientEvent event = new ClientEvent();
                    event.owner = client.owner;
                    event.clientId = client.id;
                    event.connectTimeoutMillis = client.connectTimeoutMillis;
                    event.commit();
                    ProjectBabylonMaterials.LOGGER.info("[PB HTTP Profile] owner={} client=HttpClient-{} connect_timeout_ms={}",
                            client.owner, client.id, client.connectTimeoutMillis);
                }
            }
            boolean cpuAvailable = threads.isThreadCpuTimeSupported() && threads.isThreadCpuTimeEnabled();
            boolean allocationAvailable = allocation != null && allocation.isThreadAllocatedMemorySupported()
                    && allocation.isThreadAllocatedMemoryEnabled();
            Set<Long> live = new HashSet<>();
            int count = 0;
            long allocated = 0;
            for (ThreadInfo info : threads.getThreadInfo(threads.getAllThreadIds(), 0)) {
                if (info == null || !info.getThreadName().startsWith("HttpClient-")) continue;
                if (count >= MAX_THREADS) continue;
                count++;
                long id = info.getThreadId();
                live.add(id);
                long cpu = cpuAvailable ? threads.getThreadCpuTime(id) : -1;
                long bytes = allocationAvailable ? allocation.getThreadAllocatedBytes(id) : -1;
                Counters old = previous.put(id, new Counters(now, cpu, bytes));
                long cpuDelta = old != null && old.cpu >= 0 && cpu >= old.cpu ? cpu - old.cpu : -1;
                long bytesDelta = old != null && old.allocated >= 0 && bytes >= old.allocated ? bytes - old.allocated : -1;
                long elapsed = old == null ? 0 : now - old.nanos;
                int clientId = -1;
                var match = THREAD_CLIENT_ID.matcher(info.getThreadName());
                if (match.find()) {
                    try {
                        clientId = Integer.parseInt(match.group(1));
                    } catch (NumberFormatException ignored) { }
                }
                ThreadInfo stack = threads.getThreadInfo(id, 24);
                StringBuilder frames = new StringBuilder();
                boolean tls = false;
                if (stack != null) {
                    for (StackTraceElement frame : stack.getStackTrace()) {
                        if (!frames.isEmpty()) frames.append(" <- ");
                        frames.append(frame.getClassName()).append('.').append(frame.getMethodName());
                        if (frame.getClassName().contains("SSLFlowDelegate")) tls = true;
                    }
                }
                ThreadEvent event = new ThreadEvent();
                event.owner = owners.getOrDefault(clientId, "unregistered");
                event.clientId = clientId;
                event.threadId = id;
                event.threadName = info.getThreadName();
                event.state = info.getThreadState().name();
                event.elapsedNanos = elapsed;
                event.cpuNanos = cpuDelta;
                event.allocatedBytes = bytesDelta;
                event.cpuTotalNanos = cpu;
                event.allocatedTotalBytes = bytes;
                event.tls = tls;
                event.frames = frames.toString();
                event.commit();
                if (bytesDelta > 0) allocated += bytesDelta;
                double seconds = elapsed / 1_000_000_000D;
                if (seconds > 0 && (bytesDelta / seconds > 32 * 1024 * 1024 || cpuDelta / seconds > 250_000_000)) {
                    ProjectBabylonMaterials.LOGGER.warn(String.format(Locale.ROOT,
                            "[PB HTTP Profile] owner=%s thread=%s interval_s=%.3f cpu_core=%.3f allocated_MiB_s=%.3f tls=%s state=%s stack=%s",
                            event.owner, event.threadName, seconds, cpuDelta < 0 ? -1D : cpuDelta / (double) elapsed,
                            bytesDelta < 0 ? -1D : bytesDelta / seconds / 1048576D, tls, event.state, event.frames));
                }
            }
            previous.keySet().retainAll(live);
            long collections = 0;
            long collectionMillis = 0;
            for (GarbageCollectorMXBean collector : collectors) {
                collections += Math.max(0, collector.getCollectionCount());
                collectionMillis += Math.max(0, collector.getCollectionTime());
            }
            var heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
            SummaryEvent summary = new SummaryEvent();
            summary.elapsedNanos = previousNanos == 0 ? 0 : now - previousNanos;
            summary.httpThreads = count;
            summary.allocatedBytes = allocated;
            summary.collections = previousNanos == 0 ? -1 : collections - previousCollections;
            summary.collectionMillis = previousNanos == 0 ? -1 : collectionMillis - previousCollectionMillis;
            summary.heapUsedBytes = heap.getUsed();
            summary.cpuCountersAvailable = cpuAvailable;
            summary.allocationCountersAvailable = allocationAvailable;
            summary.commit();
            ProjectBabylonMaterials.LOGGER.info("[PB HTTP Profile] threads={} sampled_limit={} registered_clients={} allocated_MiB={} gc_count={} gc_ms={} heap_MiB={} cpu_counters={} allocation_counters={}",
                    count, MAX_THREADS, owners.size(), allocated / 1048576, summary.collections, summary.collectionMillis,
                    heap.getUsed() / 1048576, cpuAvailable, allocationAvailable);
            previousNanos = now;
            previousCollections = collections;
            previousCollectionMillis = collectionMillis;
        }
    }

    @Name("projectbabylon.HttpClientOwner")
    @Label("HTTP Client Owner")
    @Category({"Project Babylon", "HTTP"})
    @StackTrace(false)
    public static final class ClientEvent extends Event {
        public String owner;
        public int clientId;
        public long connectTimeoutMillis;
    }

    @Name("projectbabylon.HttpThread")
    @Label("HTTP Thread Counters")
    @Category({"Project Babylon", "HTTP"})
    @StackTrace(false)
    public static final class ThreadEvent extends Event {
        public String owner;
        public int clientId;
        public long threadId;
        public String threadName;
        public String state;
        public long elapsedNanos;
        public long cpuNanos;
        public long allocatedBytes;
        public long cpuTotalNanos;
        public long allocatedTotalBytes;
        public boolean tls;
        public String frames;
    }

    @Name("projectbabylon.HttpSummary")
    @Label("HTTP and GC Summary")
    @Category({"Project Babylon", "HTTP"})
    @StackTrace(false)
    public static final class SummaryEvent extends Event {
        public long elapsedNanos;
        public int httpThreads;
        public long allocatedBytes;
        public long collections;
        public long collectionMillis;
        public long heapUsedBytes;
        public boolean cpuCountersAvailable;
        public boolean allocationCountersAvailable;
    }
}
