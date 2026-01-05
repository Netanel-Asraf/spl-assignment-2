package spl.lae;

import java.util.ArrayList;
import java.util.List;

import memory.SharedMatrix;
import parser.ComputationNode;
import parser.ComputationNodeType;
import scheduling.TiredExecutor;

public class LinearAlgebraEngine {

    private SharedMatrix leftMatrix = new SharedMatrix();
    private SharedMatrix rightMatrix = new SharedMatrix();
    private TiredExecutor executor;

    public LinearAlgebraEngine(int numThreads) {
        executor = new TiredExecutor(numThreads);
    }

    public ComputationNode run(ComputationNode computationRoot) {
        // TODO: resolve computation tree step by step until final matrix is produced
        
        ComputationNode current;
        double[][] result;

        computationRoot.associativeNesting();

        while (computationRoot.getNodeType() != ComputationNodeType.MATRIX) {
            current = computationRoot.findResolvable();
            if(current != null){
                loadAndCompute(current);
                result = leftMatrix.readRowMajor();
                current.resolve(result);
            } else {
            throw new IllegalStateException("Cannot resolve computation tree.");
            }
        }
        try{
            executor.shutdown();
        }
        catch(InterruptedException e){
            // Restore interrupted status to signal the caller that this thread was interrupted, 
            // ensuring the signal is not lost and higher-level handlers can respond.
            Thread.currentThread().interrupt();
            throw new RuntimeException("Unable to shut down executor", e);
        }
        return computationRoot;
    }

    public void loadAndCompute(ComputationNode node) {
        // TODO: load operand matrices
        // TODO: create compute tasks & submit tasks to executor

        List<Runnable> tasks;
        List<ComputationNode> children = node.getChildren();
        leftMatrix.loadRowMajor(children.get(0).getMatrix());

        if(node.getNodeType() == ComputationNodeType.ADD){
            if( node.getChildren().size() <= 1)
                throw new IllegalArgumentException("Recieved invalid computation node");

            rightMatrix.loadRowMajor(children.get(1).getMatrix());
            tasks = createAddTasks();
        }
        else if(node.getNodeType() == ComputationNodeType.MULTIPLY){
            if( node.getChildren().size() <= 1)
                throw new IllegalArgumentException("Recieved invalid computation node");

            rightMatrix.loadColumnMajor(children.get(1).getMatrix());
            tasks = createMultiplyTasks();
        }
        else if(node.getNodeType() == ComputationNodeType.NEGATE){
            if( node.getChildren().size() > 1)
                throw new IllegalArgumentException("Recieved invalid computation node");

            tasks = createNegateTasks();
        }
        else if(node.getNodeType() == ComputationNodeType.TRANSPOSE){
            if( node.getChildren().size() > 1)
                throw new IllegalArgumentException("Recieved invalid computation node");

            tasks = createTransposeTasks();
        }
        else
            throw new IllegalArgumentException("Recieved invalid node type");

        if(tasks != null && !tasks.isEmpty())
            executor.submitAll(tasks);
    }

    public List<Runnable> createAddTasks() {
        // TODO: return tasks that perform row-wise addition
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < leftMatrix.length(); i++) {
            final int row = i;
            tasks.add(() -> leftMatrix.get(row).add(rightMatrix.get(row)));    
        }
        return tasks;
    }

    public List<Runnable> createMultiplyTasks() {
        // TODO: return tasks that perform row × matrix multiplication
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < leftMatrix.length(); i++) {
            final int row = i;
            
            tasks.add(() -> leftMatrix.get(row).vecMatMul(rightMatrix));    
        }
        return tasks;
    }

    public List<Runnable> createNegateTasks() {
        // TODO: return tasks that negate rows
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < leftMatrix.length(); i++) {
            final int row = i;
            tasks.add(() -> leftMatrix.get(row).negate());    
        }
        return tasks;
    }

    public List<Runnable> createTransposeTasks() {
        // TODO: return tasks that transpose rows
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < leftMatrix.length(); i++) {
            final int row = i;
            tasks.add(() -> leftMatrix.get(row).transpose());    
        }
        return tasks;
    }

    public String getWorkerReport() {
        // TODO: return summary of worker activity
        return executor.getWorkerReport();
    }
}
