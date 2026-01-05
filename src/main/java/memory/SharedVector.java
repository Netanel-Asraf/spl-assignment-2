package memory;

import java.util.concurrent.locks.ReadWriteLock;

public class SharedVector {

    private double[] vector;
    private VectorOrientation orientation;
    private ReadWriteLock lock = new java.util.concurrent.locks.ReentrantReadWriteLock();

    /* We used locks to ensure thread safe access to the vector data by 
    acquiring read locks for reading operations and write locks for writing operations to prevent race conditions. */

    public SharedVector(double[] vector, VectorOrientation orientation) {
        // TODO: store vector data and its orientation
        if(vector.length == 0){
            throw new IllegalArgumentException("Vector length must be greater than zero");
        }
        this.vector = vector;
        this.orientation = orientation;
    }

    public double get(int index) {
        // TODO: return element at index (read-locked)
        readLock();

        if(index < 0 || index >= vector.length){
            throw new IndexOutOfBoundsException("Index out of bounds");
        }

        double result = vector[index];
        readUnlock();
        return result;
    }

    public int length() {
        // TODO: return vector length
        return vector.length;
    }

    public VectorOrientation getOrientation() {
        // TODO: return vector orientation
        return this.orientation;
    }

    public void writeLock() {
        // TODO: acquire write lock
        lock.writeLock().lock();
    }

    public void writeUnlock() {
        // TODO: release write lock
        lock.writeLock().unlock();
    }

    public void readLock() {
        // TODO: acquire read lock
        lock.readLock().lock();
    }

    public void readUnlock() {
        // TODO: release read lock
        lock.readLock().unlock();
    }

    public void transpose() {
        // TODO: transpose vector
        
        // Ensure no other thread is reading/writing
        writeLock();
        if(orientation == VectorOrientation.COLUMN_MAJOR)
            orientation = VectorOrientation.ROW_MAJOR;
        else
            orientation = VectorOrientation.COLUMN_MAJOR;

        // Release lock
        writeUnlock();
    }

    public void add(SharedVector other) {
        // TODO: add two vectors

        // Ensure no other thread is reading both vectors
        this.readLock();
        other.readLock();

        if(this.length() == other.length()){
            if(this.orientation == other.orientation){

                double[] result = new double[vector.length];

                for(int i =0; i < length(); i++){
                    result[i] = this.vector[i] + other.vector[i];
                }

                //release read locks
                this.readUnlock();
                other.readUnlock();

                //acquire write lock to update this vector
                writeLock();
                this.vector = result;

                //release write lock
                writeUnlock();
            }
            else
                throw new IllegalArgumentException("Orientation mismatch");
        }
        else{
            throw new IllegalArgumentException("Vector size mismatch");
        }
    }

    public void negate() {
        // TODO: negate vector

        // Ensure no other thread is reading/writing
        writeLock();
        for(int i =0; i < length(); i++){
            if(this.vector[i] != 0.0)
                this.vector[i] = -this.vector[i];
        }

        // Release lock
        writeUnlock();
    }

    public double dot(SharedVector other) {
        // TODO: compute dot product (row · column)
        double result = 0;
        if(this.length() == other.length()){
            if(this.orientation == VectorOrientation.ROW_MAJOR && other.orientation == VectorOrientation.COLUMN_MAJOR){

                // Ensure no other thread is reading both vectors
                readLock();
                other.readLock();

                for(int i =0; i < length(); i++){
                    result += this.vector[i]*other.vector[i];
                }

                //release read locks
                readUnlock();
                other.readUnlock();
            }
            else
                throw new IllegalArgumentException("Orientation mismatch");
        }
        else{
            throw new IllegalArgumentException("Vector size mismatch");
        }
        return result;
    }

    public void vecMatMul(SharedMatrix matrix) {
        // TODO: compute row-vector × matrix
        double[] newvector = new double[matrix.length()];
        for(int i=0; i< matrix.length(); i++){
            newvector[i] = this.dot(matrix.get(i));
        }

        // Ensure no other thread is reading/writing
        writeLock();        
        this.vector = newvector;
        
        // Release lock 
        writeUnlock();
    }
}