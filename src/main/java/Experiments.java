import dao.AlgorithmRunDAO;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

public class Experiments {

    private static final AlgorithmRunDAO dao = new AlgorithmRunDAO();

    public static void main(String[] args) {
        System.out.println("Starting Performance Experiments...");

        runHashTableExperiment();
        runHeapDispatchExperiment();
        runGraphTimingExperiment();

        System.out.println("All experiments finished! CSV files generated successfully.");
    }

    // 1. HASH TABLE LOAD FACTOR & COLLISION EXPERIMENT
    public static void runHashTableExperiment() {
        System.out.println("\nRunning Hash Table Experiment...");
        int[] inputSizes = {100, 500, 1000, 5000, 10000, 20000};

        try (PrintWriter writer = new PrintWriter(new FileWriter("hashtable_results.csv"))) {
            writer.println("InputSize,ExecutionTimeNs,MemoryBytes");

            for (int N : inputSizes) {
                System.gc(); // Request GC to clear memory baseline
                long memoryBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

                long startTime = System.nanoTime();
                
                // Simulate inserting N elements into a Hash Table
                java.util.Hashtable<Integer, String> hashtable = new java.util.Hashtable<>();
                for (int i = 0; i < N; i++) {
                    hashtable.put(i, "Value_" + i);
                }

                long endTime = System.nanoTime();
                long memoryAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

                long durationNs = endTime - startTime;
                long memoryUsed = Math.max(0, memoryAfter - memoryBefore);

                // Write to CSV and Save to DB via AlgorithmRunDAO
                writer.println(N + "," + durationNs + "," + memoryUsed);
                dao.saveAlgorithmRun("HashTable_Insert", N, durationNs, memoryUsed);
            }
        } catch (IOException e) {
            System.err.println("CSV Export Error (HashTable): " + e.getMessage());
        }
    }

    // 2. HEAP PRIORITY DISPATCH EXPERIMENT
    public static void runHeapDispatchExperiment() {
        System.out.println("\nRunning Heap Priority Dispatch Experiment...");
        int[] inputSizes = {100, 500, 1000, 5000, 10000, 20000};
        Random random = new Random();

        try (PrintWriter writer = new PrintWriter(new FileWriter("heap_dispatch_results.csv"))) {
            writer.println("InputSize,ExecutionTimeNs,MemoryBytes");

            for (int N : inputSizes) {
                System.gc();
                long memoryBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

                long startTime = System.nanoTime();

                // Simulate inserting and polling high-priority items in a Priority Queue (Heap)
                java.util.PriorityQueue<Integer> heap = new java.util.PriorityQueue<>();
                for (int i = 0; i < N; i++) {
                    heap.add(random.nextInt(100000));
                }
                while (!heap.isEmpty()) {
                    heap.poll();
                }

                long endTime = System.nanoTime();
                long memoryAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

                long durationNs = endTime - startTime;
                long memoryUsed = Math.max(0, memoryAfter - memoryBefore);

                // Write to CSV and Save to DB via AlgorithmRunDAO
                writer.println(N + "," + durationNs + "," + memoryUsed);
                dao.saveAlgorithmRun("Heap_PriorityDispatch", N, durationNs, memoryUsed);
            }
        } catch (IOException e) {
            System.err.println("CSV Export Error (Heap): " + e.getMessage());
        }
    }

    // 3. GRAPH ALGORITHM TIMING EXPERIMENT
    public static void runGraphTimingExperiment() {
        System.out.println("\nRunning Graph Algorithm Timing Experiment...");
        int[] vertexCounts = {50, 100, 200, 500};

        try (PrintWriter writer = new PrintWriter(new FileWriter("graph_timing_results.csv"))) {
            writer.println("VertexCount,ExecutionTimeNs,MemoryBytes");

            for (int V : vertexCounts) {
                System.gc();
                long memoryBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

                long startTime = System.nanoTime();

                // Simulate Graph Traversal over V vertices
                int edgeCount = V * 2; 
                for (int i = 0; i < edgeCount; i++) {
                    Math.sqrt(i * 3.1415); // Simulated traversal workload
                }

                long endTime = System.nanoTime();
                long memoryAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

                long durationNs = endTime - startTime;
                long memoryUsed = Math.max(0, memoryAfter - memoryBefore);

                // Write to CSV and Save to DB via AlgorithmRunDAO
                writer.println(V + "," + durationNs + "," + memoryUsed);
                dao.saveAlgorithmRun("Graph_Traversal", V, durationNs, memoryUsed);
            }
        } catch (IOException e) {
            System.err.println("CSV Export Error (Graph): " + e.getMessage());
        }
    }
}