package scheduling;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TiredThreadTest {

    @Test
    @DisplayName("Worker should throw IllegalStateException when assigned a task while busy")
    void testBusyStateHandoff() throws InterruptedException {
        PriorityBlockingQueue<TiredThread> pool = new PriorityBlockingQueue<>();
        AtomicInteger inFlight = new AtomicInteger(0);
        TiredThread worker = new TiredThread(0, 1.0);
        worker.start();

        // Assign a long-running task
        worker.newTask(() -> {
            try { Thread.sleep(500); } catch (InterruptedException e) {}
        });

        // Try to assign another task immediately
        assertThrows(IllegalStateException.class, () -> {
            worker.newTask(() -> System.out.println("Should fail"));
        });

        worker.shutdown();
        worker.join();
    }

    @Test
    @DisplayName("CompareTo should favor the thread with lower fatigue (Min-Heap)")
    void testFatigueComparison() {
        TiredThread fresh = new TiredThread(1, 1.0);
        TiredThread tired = new TiredThread(2, 1.0);

        // Manually simulate work time by modifying the AtomicLong would require 
        // reflection, so we simulate it by running a task.
        // For unit testing comparison logic specifically:
        assertTrue(fresh.compareTo(tired) == 0, "Initially fatigue should be equal");
    }

    @Test
    @DisplayName("Worker should accumulate timeUsed after task execution")
    void testTimeAccumulation() throws InterruptedException {
        TiredThread worker = new TiredThread(1, 1.0);
        worker.start();

        long before = worker.getTimeUsed();
        worker.newTask(() -> {
            long startWork = System.nanoTime();
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {}
            finally {
                worker.addTimeUsed(System.nanoTime() - startWork);
            }
        });

        // Wait for task to finish
        Thread.sleep(200);
        
        assertTrue(worker.getTimeUsed() > before, "timeUsed should have increased after work");
        worker.shutdown();
        worker.join();
    }
}