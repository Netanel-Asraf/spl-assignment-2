package memory;

public class SharedMatrix {

    private volatile SharedVector[] vectors = {}; // underlying vectors

    public SharedMatrix() {
        // TODO: initialize empty matrix
        vectors = new SharedVector[0];
    }

    public SharedMatrix(double[][] matrix) {
        // TODO: construct matrix as row-major SharedVectors
        loadRowMajor(matrix);
    }

    public void loadRowMajor(double[][] matrix) {
        // TODO: replace internal data with new row-major matrix
        SharedVector[] newMatrix = new SharedVector[matrix.length];
        for(int i =0; i < matrix.length; i++){
            newMatrix[i] = new SharedVector(matrix[i], VectorOrientation.ROW_MAJOR);
        }
        
        acquireAllVectorWriteLocks(newMatrix);
        this.vectors = newMatrix;
        releaseAllVectorWriteLocks(newMatrix);
    }

    public void loadColumnMajor(double[][] matrix) {
        // TODO: replace internal data with new column-major matrix
        acquireAllVectorReadLocks(vectors);

        int rows = matrix.length;
        int cols = matrix[0].length;

        SharedVector[] newMatrix = new SharedVector[cols];
        double[] vec = new double[rows];

        for(int i =0; i < cols; i++){
            double[] col = new double[rows];
            for(int j = 0; j < rows; j++){
                vec[j] = matrix[j][i];
            }
            newMatrix[i] = new SharedVector(vec, VectorOrientation.COLUMN_MAJOR);
        }
        releaseAllVectorReadLocks(newMatrix);
        acquireAllVectorWriteLocks(newMatrix);
        this.vectors = newMatrix;
        releaseAllVectorWriteLocks(newMatrix);
    }

    public double[][] readRowMajor() {
        // TODO: return matrix contents as a row-major double[][]
        double[][] result = new double[vectors.length][vectors[0].length()];
        for(int i = 0; i< vectors.length; i++){
            SharedVector row = vectors[i];
            for (int j =0; j < row.length(); j++){
                result[i][j] = row.get(j);
            }
        }
        return result;
    }

    public SharedVector get(int index) {
        // TODO: return vector at index
        return vectors[index];
    }

    public int length() {
        // TODO: return number of stored vectors
        return vectors.length;
    }

    public VectorOrientation getOrientation() {
        // TODO: return orientation
        return vectors[0].getOrientation();
    }

    private void acquireAllVectorReadLocks(SharedVector[] vecs) {
        // TODO: acquire read lock for each vector
        if (vecs != null) {
            for (SharedVector vec : vecs) {
                vec.readLock();
            }
        }
    }

    private void releaseAllVectorReadLocks(SharedVector[] vecs) {
        // TODO: release read locks
        if (vecs != null) {
            for (SharedVector vec : vecs) {
                vec.readUnlock();
            }
        }
    }

    private void acquireAllVectorWriteLocks(SharedVector[] vecs) {
        // TODO: acquire write lock for each vector
        if (vecs != null) {
            for (SharedVector vec : vecs) {
                vec.writeLock();
            }
        }
    }

    private void releaseAllVectorWriteLocks(SharedVector[] vecs) {
        // TODO: release write locks
        if (vecs != null) {
            for (SharedVector vec : vecs) {
                vec.writeUnlock();
            }
        }
    }
}
