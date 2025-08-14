// Demo Service với các tình huống khác nhau để profiling
import java.util.*;
import java.util.concurrent.*;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.GarbageCollectorMXBean;

public class JavaServiceDemo {
    private static final MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
    private static List<String> dataCache = new ArrayList<>();
    private static Map<String, Object> sessionCache = new ConcurrentHashMap<>();
    
    public static void main(String[] args) {
        System.out.println("=== Java Service Profiling Demo (Max Heap: 64MB) ===");
        printMemoryInfo("Khởi tạo");
        
        // Demo các scenario khác nhau
        try {
            scenario1_NormalOperation();
            scenario2_MemoryLeak();
            scenario3_LargeObjectAllocation();
            scenario4_FrequentGC();
        } catch (OutOfMemoryError e) {
            System.err.println("OutOfMemoryError: " + e.getMessage());
            printMemoryInfo("Sau OOM");
        }
    }
    
    //Scenario 1: Hoạt động bình thường
    static void scenario1_NormalOperation() {
        System.out.println("\n--- Scenario 1: Normal Operation ---");
        
        for (int i = 0; i < 1000; i++) {
            processRequest("user_" + i);
            if (i % 100 == 0) {
                printMemoryInfo("Request " + i);
            }
        }
        
        // Cleanup
        sessionCache.clear();
        System.gc();
        printMemoryInfo("Sau cleanup");
    }
    
    //Scenario 2: Memory leak simulation with warning
    static void scenario2_MemoryLeak() {
        System.out.println("\n--- Scenario 2: Memory Leak Simulation (with Warning) ---");
        Runtime runtime = Runtime.getRuntime();
        
        try {
            for (int i = 0; i < Integer.MAX_VALUE; i++) {
                // Leak: không cleanup session
                String sessionId = "session_" + i;
                Map<String, Object> sessionData = new HashMap<>();
                sessionData.put("userId", "user_" + i);
                sessionData.put("timestamp", System.currentTimeMillis());
                sessionData.put("data", new byte[1024]); // 1KB per session
                
                sessionCache.put(sessionId, sessionData);
                
                if (i % 1000 == 0) {
                    printMemoryInfo("Leak iteration " + i);
                    
                    long used = runtime.totalMemory() - runtime.freeMemory();
                    long max = runtime.maxMemory();
                    double usagePercent = (used * 100.0) / max;
                    
                    if (usagePercent >= 80 && usagePercent < 100) {
                        System.out.println("WARNING: Heap usage vượt 80%, nguy cơ OutOfMemoryError!");
                    }
                }
            }
        } catch (OutOfMemoryError e) {
            System.err.println("ERROR: OutOfMemoryError! Heap đã đầy và không thể cấp phát thêm.");
            throw e; // ném lại để main bắt
        }
    }
    
    // Scenario 3: Large object allocation
    static void scenario3_LargeObjectAllocation() {
        System.out.println("\n--- Scenario 3: Large Object Allocation ---");
        
        try {
            //Tạo các object lớn
            List<byte[]> largeObjects = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                byte[] largeArray = new byte[5 * 1024 * 1024]; // 5MB
                largeObjects.add(largeArray);
                printMemoryInfo("Large object " + (i + 1));
            }
        } catch (OutOfMemoryError e) {
            System.err.println("Cannot allocate large objects: " + e.getMessage());
        }
    }
    
    // Scenario 4: Frequent GC
    static void scenario4_FrequentGC() {
        System.out.println("\n--- Scenario 4: Frequent GC Triggering ---");
        
        for (int i = 0; i < 1000; i++) {
            // Tạo nhiều object ngắn hạn
            List<String> tempList = new ArrayList<>();
            for (int j = 0; j < 1000; j++) {
                tempList.add("TempString_" + i + "_" + j);
            }
            
            if (i % 100 == 0) {
                printMemoryInfo("GC test " + i);
                printGCInfo();
            }
        }
    }
    
    static void processRequest(String userId) {
        // Simulate request processing
        String sessionId = "session_" + userId;
        Map<String, Object> sessionData = new HashMap<>();
        sessionData.put("userId", userId);
        sessionData.put("timestamp", System.currentTimeMillis());
        
        sessionCache.put(sessionId, sessionData);
        
        // Simulate some work
        String result = performBusinessLogic(userId);
        
        // Cleanup session after use (good practice)
        sessionCache.remove(sessionId);
    }
    
    static String performBusinessLogic(String userId) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            result.append("Processing ").append(userId).append(" step ").append(i).append(";");
        }
        return result.toString();
    }
    
    static void printMemoryInfo(String stage) {
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory();
        
        System.out.printf("[%s] Used: %.2fMB | Free: %.2fMB | Total: %.2fMB | Max: %.2fMB | Usage: %.1f%%\n",
            stage,
            usedMemory / 1024.0 / 1024.0,
            freeMemory / 1024.0 / 1024.0,
            totalMemory / 1024.0 / 1024.0,
            maxMemory / 1024.0 / 1024.0,
            (usedMemory * 100.0) / maxMemory
        );
    }
    
    static void printGCInfo() {
        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            System.out.printf("GC [%s]: Collections=%d, Time=%dms\n",
                gcBean.getName(),
                gcBean.getCollectionCount(),
                gcBean.getCollectionTime()
            );
        }
    }
}
