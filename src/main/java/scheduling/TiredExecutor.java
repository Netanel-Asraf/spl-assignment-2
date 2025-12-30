package scheduling;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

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
        catch (InterruptedException e) {
            //Thread.currentThread().interrupt();
            inFlight.decrementAndGet();
            Thread.currentThread().interrupt();
        }
    }

    public void submitAll(Iterable<Runnable> tasks) {
        // TODO: submit tasks one by one and wait until all finish
        for (Runnable task : tasks) {
            submit(task);
        }
        /*
        synchronized(inFlight){
            while(inFlight.get() > 0){
                try {
                    inFlight.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

        }
        */
        while (inFlight.get() > 0){
            Thread.yield();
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
        
        double totalFatigue = 0;
        double fairness = 0;
        for (TiredThread worker : workers) {
            totalFatigue += worker.getFatigue();
        }
        double avgFatigue = totalFatigue / workers.length;

        for (TiredThread worker : workers){
            double diff = (worker.getFatigue() - avgFatigue) / 1_000_000;
            fairness += diff*diff;

            output += "Worker ID: " + worker.getWorkerId() + "\tFatigue: "+ (worker.getFatigue() / 1_000_000) +
            "\tTime used: " + worker.getTimeUsed() + "\tTime idle: " + (worker.getTimeIdle() / 1_000_000) + "\n";
        }

        output += "Fairness: " + fairness;
        return output;
    }
}
