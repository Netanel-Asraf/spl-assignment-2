package memory;

import java.util.concurrent.locks.ReadWriteLock;

public class SharedVector {

    private double[] vector;
    private VectorOrientation orientation;
    private ReadWriteLock lock = new java.util.concurrent.locks.ReentrantReadWriteLock();

    public SharedVector(double[] vector, VectorOrientation orientation) {
        // TODO: store vector data and its orientation
        this.vector = vector;
        this.orientation = orientation;
    }

    public double get(int index) {
        // TODO: return element at index (read-locked)
        return vector[index];
    }

    public int length() {
        // TODO: return vector length
        return vector.length;
    }

    public VectorOrientation getOrientation() {
        // TODO: return vector orientation
        // VectorOrientation orientation = null;
        // readLock();
        // try {    
        //     orientation = this.orientation;
        // }finally {
        //     readUnlock();
        // }
        // return orientation;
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
        if(orientation == VectorOrientation.COLUMN_MAJOR)
            orientation = VectorOrientation.ROW_MAJOR;
        else
            orientation = VectorOrientation.COLUMN_MAJOR;
    }

    public void add(SharedVector other) {
        // TODO: add two vectors
        if(this.length() == other.length()){
            if(this.orientation == other.orientation){
                for(int i =0; i < length(); i++){
                    this.vector[i] += other.vector[i];
                }
            }
            else
                throw new IllegalArgumentException("orientation mismatch");
        }
        else{
            throw new IllegalArgumentException("Vector size mismatch");
        }
    }

    public void negate() {
        // TODO: negate vector
        for(int i =0; i < length(); i++){
            this.vector[i] = -this.vector[i];
        }
    }

    public double dot(SharedVector other) {
        // TODO: compute dot product (row · column)
        double result = 0;
        if(this.length() == other.length()){
            if(this.orientation == VectorOrientation.ROW_MAJOR && other.orientation == VectorOrientation.COLUMN_MAJOR){
                for(int i =0; i < length(); i++){
                    result += this.vector[i]*other.vector[i];
                }
            }
            else
                throw new IllegalArgumentException("orientation mismatch");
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
        this.vector = newvector;
    }
}
