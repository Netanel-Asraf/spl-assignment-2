package memory;

import java.util.concurrent.locks.ReadWriteLock;

public class SharedVector {

    private double[] vector;
    private VectorOrientation orientation;
    private ReadWriteLock lock = new java.util.concurrent.locks.ReentrantReadWriteLock();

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
        writeLock();
        if(orientation == VectorOrientation.COLUMN_MAJOR)
            orientation = VectorOrientation.ROW_MAJOR;
        else
            orientation = VectorOrientation.COLUMN_MAJOR;
        writeUnlock();
    }

    public void add(SharedVector other) {
        // TODO: add two vectors
        this.readLock();
        other.readLock();

        if(this.length() == other.length()){
            if(this.orientation == other.orientation){

                double[] result = new double[vector.length];

                for(int i =0; i < length(); i++){
                    result[i] = this.vector[i] + other.vector[i];
                }

                this.readUnlock();
                other.readUnlock();

                writeLock();
                this.vector = result;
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
        writeLock();
        for(int i =0; i < length(); i++){

            // Value correction
            if(this.vector[i] != 0.0)
                this.vector[i] = -this.vector[i];
        }
        writeUnlock();
    }

    public double dot(SharedVector other) {
        // TODO: compute dot product (row · column)
        double result = 0;
        if(this.length() == other.length()){
            if(this.orientation == VectorOrientation.ROW_MAJOR && other.orientation == VectorOrientation.COLUMN_MAJOR){
                readLock();
                other.readLock();
                for(int i =0; i < length(); i++){
                    result += this.vector[i]*other.vector[i];
                }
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

            // There is a problem here because every dot operation tries to lock this for reading
            // Maybe we should duplicate the vector for smoother operation?
            newvector[i] = this.dot(matrix.get(i));
        }
        writeLock();        
        this.vector = newvector;
        writeUnlock();
    }
}
