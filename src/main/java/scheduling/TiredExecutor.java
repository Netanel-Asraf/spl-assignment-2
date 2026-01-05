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
            double fatigueFactor = 0.5 + Math.random();
            workers[i] = new TiredThread(i, fatigueFactor);
            idleMinHeap.add(workers[i]);
            workers[i].start();
        }
    }

    public void submit(Runnable task) {
        try {
            TiredThread worker = idleMinHeap.take();
            inFlight.incrementAndGet();

            Runnable taskLambda = () -> {
                long startWork = System.nanoTime();
                try {
                    task.run();
                } finally {
                    worker.addTimeUsed(System.nanoTime() - startWork);
                    worker.setNotBusy();
                    idleMinHeap.offer(worker);
                    if(inFlight.decrementAndGet() == 0)
                        synchronized(inFlight){
                            inFlight.notifyAll(); 
                        }
                }
            };
            try{
                worker.newTask(taskLambda);
            }catch(IllegalStateException e){
                inFlight.decrementAndGet();
                idleMinHeap.offer(worker);
                // Restore interrupted status to signal the caller that this thread was interrupted, 
                // ensuring the signal is not lost and higher-level handlers can respond.
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        } 
        catch (InterruptedException e) {
            inFlight.decrementAndGet();
            // Restore interrupted status to signal the caller that this thread was interrupted, 
            // ensuring the signal is not lost and higher-level handlers can respond.
            Thread.currentThread().interrupt();
        }
    }

    public void submitAll(Iterable<Runnable> tasks) {
        // TODO: submit tasks one by one and wait until all finish
        for (Runnable task : tasks) {
            submit(task);
        }

        synchronized(inFlight){
            while(inFlight.get() > 0){
                try {
                    inFlight.wait();
                } catch (InterruptedException e) {
                    // Restore interrupted status to signal the caller that this thread was interrupted, 
                    // ensuring the signal is not lost and higher-level handlers can respond.
                    Thread.currentThread().interrupt();
                }
            }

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
            double diff = worker.getFatigue() - avgFatigue;
            fairness += diff*diff;

            output += "Worker ID: " + worker.getWorkerId() + "\tFatigue: "+ worker.getFatigue() +
            "\tTime used: " + worker.getTimeUsed() + "\tTime idle: " + worker.getTimeIdle() + "\n";
        }
        output += "Fairness: " + fairness;

        return output;
    }
}
