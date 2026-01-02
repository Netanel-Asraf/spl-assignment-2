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
//            System.out.println(i);
            double fatigueFactor = 0.5 + Math.random();
            workers[i] = new TiredThread(i, fatigueFactor);
            idleMinHeap.add(workers[i]);
            workers[i].start();
        }
    }

    public void submit(Runnable task) {
        try {
//            System.out.println("Reached take task "+task.toString());
            TiredThread worker = idleMinHeap.take();
            inFlight.incrementAndGet();

//            System.out.println("Finished take task "+task.toString());
            Runnable taskLambda = () -> {
                long startWork = System.nanoTime();
                try {
//                    System.out.println("Reached run task "+task.toString());
                    task.run();
//                    System.out.println("Finished run task "+task.toString());
                } finally {
//                    System.out.println("Reached offer task "+task.toString());
                    worker.addTimeUsed(System.nanoTime() - startWork);
                    idleMinHeap.offer(worker);
//                    System.out.println("Reached finally task "+task.toString());
                    if(inFlight.decrementAndGet() == 0)
                        synchronized(inFlight){
                            inFlight.notifyAll(); 
                        }
                }
            };

            worker.newTask(taskLambda);
        } 
        catch (InterruptedException e) {
            //Thread.currentThread().interrupt();
//            System.out.println("Reached catch task "+task.toString());
            inFlight.decrementAndGet();
            Thread.currentThread().interrupt();
        }
    }

    public void submitAll(Iterable<Runnable> tasks) {
        // TODO: submit tasks one by one and wait until all finish
        for (Runnable task : tasks) {
//            System.err.println("Submit task" + task.toString());
            submit(task);
        }

        synchronized(inFlight){
            while(inFlight.get() > 0){
                try {
                    inFlight.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    //return;
                }
            }

        }

        /*
        while (inFlight.get() > 0){
            Thread.yield();
        }
        */
    }

    public void shutdown() throws InterruptedException {
//        System.out.println("Reached shutdown loop 1");
        for (TiredThread worker : workers){
            worker.shutdown();
        }

//        System.out.println("Reached shutdown loop 2");
        
        for (TiredThread worker : workers){
            worker.join();
        }
//        System.out.println("Reached shutdown end");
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
