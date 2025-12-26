package scheduling;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import java.util.Random; // I added that

public class TiredExecutor {

    private final TiredThread[] workers;
    private final PriorityBlockingQueue<TiredThread> idleMinHeap = new PriorityBlockingQueue<>();
    private final AtomicInteger inFlight = new AtomicInteger(0);

    public TiredExecutor(int numThreads) {
        // TODO
        workers = new TiredThread[numThreads]; 
        for(int i = 0; i < numThreads; i++){
            double randomValue = 0.5 + (Math.random() * 1.0);
            workers[i] = new TiredThread(i, randomValue);
            idleMinHeap.add(workers[i]);
        }
    }

    public void submit(Runnable task) {
        inFlight.incrementAndGet();
        try {
            TiredThread worker = idleMinHeap.take();

            Runnable taskLambda = () -> {
                try {
                    task.run();
                } finally {
                    inFlight.decrementAndGet();
                    idleMinHeap.offer(worker);
                }
            };
            worker.newTask(taskLambda);
        } 
        catch (Exception e) {
            //Thread.currentThread().interrupt();
            inFlight.decrementAndGet();
        }
    }

    public void submitAll(Iterable<Runnable> tasks) {
        // TODO: submit tasks one by one and wait until all finish
        for (Runnable task : tasks) {
            submit(task);
        }
    }

    public void shutdown() throws InterruptedException {
        for (TiredThread worker : workers){
            worker.shutdown();
        }
        for (TiredThread worker : workers){
            worker.join();
        }
    }

    public synchronized String getWorkerReport() {
        // TODO: return readable statistics for each worker
        String output = "Worker Report:\n";
        for (TiredThread worker : workers){
            output += "Worker ID: " + worker.getWorkerId() + "\tFatigue: "+ worker.getFatigue() +
            "\tTime used: " + worker.getTimeUsed() + "\tTime idle: " + worker.getTimeIdle() + "\n";
        }
        return output;
    }
}
