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
        
        // Ensure no other thread is reading/writing
        acquireAllVectorWriteLocks(newMatrix);
        this.vectors = newMatrix;
        // Release locks
        releaseAllVectorWriteLocks(newMatrix);
    }

    public void loadColumnMajor(double[][] matrix) {
        // TODO: replace internal data with new column-major matrix

        // Ensure no other thread is reading existing vectors
        acquireAllVectorReadLocks(vectors);

        int rows = matrix.length;
        int cols = matrix[0].length;

        SharedVector[] newMatrix = new SharedVector[cols];

        for(int i = 0; i < cols; i++){
            double[] col = new double[rows];
            for(int j = 0; j < rows; j++){
                col[j] = matrix[j][i];
            }
            newMatrix[i] = new SharedVector(col, VectorOrientation.COLUMN_MAJOR);
        }
        // Release read locks on existing vectors
        releaseAllVectorReadLocks(vectors);
        // Acquire write locks on new vectors
        acquireAllVectorWriteLocks(newMatrix);
        this.vectors = newMatrix;
        // Release write locks on new vectors
        releaseAllVectorWriteLocks(newMatrix);
    }

    public double[][] readRowMajor() {
        // TODO: return matrix contents as a row-major double[][]
        if(vectors == null)
            throw new IllegalArgumentException("Vectors not initialized");

        if(vectors.length == 0)
            return new double[0][0];

        VectorOrientation Vorientation = vectors[0].getOrientation();
        int Vlength = vectors[0].length();
        for(SharedVector vector : vectors){
            if(vector.getOrientation() != Vorientation)
                throw new IllegalArgumentException("Vector orientation is different");
            if(vector.length() != Vlength)
                throw new IllegalArgumentException("Vector length is different");
        }
        double[][] result;
        if(Vorientation == VectorOrientation.ROW_MAJOR){
            result = new double[vectors.length][vectors[0].length()];

            for(int i = 0; i < vectors.length; i++){
                SharedVector row = vectors[i];
                for (int j =0; j < row.length(); j++){
                    result[i][j] = row.get(j);
                }
            }
        } else {
            result = new double[vectors[0].length()][vectors.length];
            for (int i = 0 ; i < vectors.length ; i++) {
                SharedVector column = vectors[i];
                for(int j = 0 ; j < column.length() ; j++){
                    result[j][i] = column.get(j);
                }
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
