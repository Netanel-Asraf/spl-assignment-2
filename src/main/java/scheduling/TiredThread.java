package scheduling;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public class TiredThread extends Thread implements Comparable<TiredThread> {

    private static final Runnable POISON_PILL = () -> {}; // Special task to signal shutdown

    private final int id; // Worker index assigned by the executor
    private final double fatigueFactor; // Multiplier for fatigue calculation

    private final AtomicBoolean alive = new AtomicBoolean(true); // Indicates if the worker should keep running

    // Single-slot handoff queue; executor will put tasks here
    private final BlockingQueue<Runnable> handoff = new ArrayBlockingQueue<>(1);

    private final AtomicBoolean busy = new AtomicBoolean(false); // Indicates if the worker is currently executing a task

    private final AtomicLong timeUsed = new AtomicLong(0); // Total time spent executing tasks
    private final AtomicLong timeIdle = new AtomicLong(0); // Total time spent idle
    private final AtomicLong idleStartTime = new AtomicLong(0); // Timestamp when the worker became idle

    public TiredThread(int id, double fatigueFactor) {
        this.id = id;
        this.fatigueFactor = fatigueFactor;
        this.idleStartTime.set(System.nanoTime());
        setName(String.format("FF=%.2f", fatigueFactor));
    }

    public int getWorkerId() {
        return id;
    }

    public double getFatigue() {
        return fatigueFactor * timeUsed.get();
    }

    public boolean isBusy() {
        return busy.get();
    }

    public long getTimeUsed() {
        return timeUsed.get();
    }

    public long getTimeIdle() {
        return timeIdle.get();
    }

    // Added functions
    public void addTimeUsed(long duration){
        timeUsed.addAndGet(duration);
    }



    /**
     * Assign a task to this worker.
     * This method is non-blocking: if the worker is not ready to accept a task,
     * it throws IllegalStateException.
     */
    public void newTask(Runnable task) {
       // TODO
        if(busy.compareAndSet(false, true)){
//            System.out.println("newtask compareAndSet success " + task.toString());
            if(!handoff.offer(task)){
//                System.out.println("handoff fail " + task.toString());

                busy.set(false);
                throw new IllegalStateException("Unable to assign task");
            }
            else{
//                System.out.println("handoff success " + task.toString());
            } 
        }
        else{
            throw new IllegalStateException("Worker is busy");
        }
    }

    /**
     * Request this worker to stop after finishing current task.
     * Inserts a poison pill so the worker wakes up and exits.
     */
    public void shutdown() {
       // TODO
       try{
        handoff.put(POISON_PILL);
       } catch (InterruptedException e) {
        throw new RuntimeException();
       }
    }

    @Override
    public void run() {
       // TODO
       while(alive.get()){
        Runnable task;
        try{
            task = handoff.take();
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            return;
        }

        long now = System.nanoTime();

        if(idleStartTime.get() > 0){
            timeIdle.addAndGet(now - idleStartTime.get());
        }

        idleStartTime.set(0);

        if(task == POISON_PILL){
            alive.set(false);
            break;
        }
        
        //long startWork = System.nanoTime();

        try {
            task.run();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }finally{
            //long endWork = System.nanoTime(); 
            //timeUsed.addAndGet(endWork - startWork);
            busy.set(false);
            idleStartTime.set(System.nanoTime());
            }
        }
    }

    @Override
    public int compareTo(TiredThread o) {
        // TODO
        // double res = this.getFatigue() - o.getFatigue();
        // if(res > 0){
        //     return 1;
        // }
        // else if(res<0){
        //     return -1;
        // }
        // return 0;
        return Double.compare(this.getFatigue(), o.getFatigue());
    }
}