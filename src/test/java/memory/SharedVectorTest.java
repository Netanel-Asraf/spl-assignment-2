package memory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SharedVectorTest {

    @Test
    void testAddition() {
        SharedVector v1 = new SharedVector(new double[]{1, 2, 3}, VectorOrientation.ROW_MAJOR);
        SharedVector v2 = new SharedVector(new double[]{4, 5, 6}, VectorOrientation.ROW_MAJOR);
        
        v1.add(v2); // Performs v1 = v1 + v2
        
        assertEquals(5.0, v1.get(0));
        assertEquals(7.0, v1.get(1));
        assertEquals(9.0, v1.get(2));
    }

    @Test
    @DisplayName("Add should throw exception on size or orientation mismatch")
    void testAddValidation() {
        SharedVector v1 = new SharedVector(new double[]{1, 2}, VectorOrientation.ROW_MAJOR);
        SharedVector v2 = new SharedVector(new double[]{1, 2, 3}, VectorOrientation.ROW_MAJOR);
        SharedVector v3 = new SharedVector(new double[]{1, 2}, VectorOrientation.COLUMN_MAJOR);

        assertThrows(IllegalArgumentException.class, () -> v1.add(v2), "Should fail on size mismatch");
        assertThrows(IllegalArgumentException.class, () -> v1.add(v3), "Should fail on orientation mismatch");
    }

    @Test
    void testIncompatibleSizes() {
        SharedVector v1 = new SharedVector(new double[]{1, 2}, VectorOrientation.ROW_MAJOR);
        SharedVector v2 = new SharedVector(new double[]{1, 2, 3}, VectorOrientation.ROW_MAJOR);
        
        // Verify that your code throws the exception you implemented
        assertThrows(IllegalArgumentException.class, () -> v1.add(v2));
    }

    @Test
    // Constructor should throw exception for empty arrays
    void testConstructorValidation() {
        assertThrows(IllegalArgumentException.class, () -> new SharedVector(new double[0], VectorOrientation.ROW_MAJOR));
    }

    @Test
    @DisplayName("Transpose should toggle orientation between Row and Column major")
    void testTransposeOrientation() {
        SharedVector v = new SharedVector(new double[]{1, 2}, VectorOrientation.ROW_MAJOR);
        v.transpose();
        assertEquals(VectorOrientation.COLUMN_MAJOR, v.getOrientation());
        v.transpose();
        assertEquals(VectorOrientation.ROW_MAJOR, v.getOrientation());
    }

    @Test
    @DisplayName("Dot product should only work for Row-Major * Column-Major of equal size")
    void testDotProductConstraints() {
        SharedVector row = new SharedVector(new double[]{1, 2}, VectorOrientation.ROW_MAJOR);
        SharedVector col = new SharedVector(new double[]{3, 4}, VectorOrientation.COLUMN_MAJOR);
        SharedVector rowMismatch = new SharedVector(new double[]{5, 6}, VectorOrientation.ROW_MAJOR);

        // Success case: 1*3 + 2*4 = 11
        assertEquals(11.0, row.dot(col));

        // Orientation failure: Row * Row should throw
        assertThrows(IllegalArgumentException.class, () -> row.dot(rowMismatch));

        // Size failure
        SharedVector smallCol = new SharedVector(new double[]{1}, VectorOrientation.COLUMN_MAJOR);
        assertThrows(IllegalArgumentException.class, () -> row.dot(smallCol));
    }

    @Test
    @DisplayName("Dot product should calculate correctly (Row * Column)")
    void testDotProduct() {
        SharedVector row = new SharedVector(new double[]{1, 2, 3}, VectorOrientation.ROW_MAJOR);
        SharedVector col = new SharedVector(new double[]{4, 5, 6}, VectorOrientation.COLUMN_MAJOR);
        
        // (1*4) + (2*5) + (3*6) = 4 + 10 + 18 = 32
        assertEquals(32.0, row.dot(col));
    }

    @Test
    @DisplayName("Negate should correctly flip signs of all elements")
    void testNegate() {
        SharedVector v = new SharedVector(new double[]{1.0, -2.5, 0.0}, VectorOrientation.ROW_MAJOR);
        v.negate();
        assertEquals(-1.0, v.get(0));
        assertEquals(2.5, v.get(1));
        assertEquals(0.0, v.get(2));
    }

    @Test
    @DisplayName("vecMatMul should multiply row-vector by matrix")
    void testVecMatMul() {
        // Vector [1, 2] * Matrix [[1, 2], [3, 4]]
        // Res[0] = [1, 2] dot col[0] (1,3) = 1*1 + 2*3 = 7
        // Res[1] = [1, 2] dot col[1] (2,4) = 1*2 + 2*4 = 10
        SharedVector v = new SharedVector(new double[]{1, 2}, VectorOrientation.ROW_MAJOR);
        double[][] matData = {{1, 2}, {3, 4}};
        SharedMatrix m = new SharedMatrix();
        m.loadColumnMajor(matData); // Load as columns for easy dotting

        v.vecMatMul(m);
        assertEquals(7.0, v.get(0));
        assertEquals(10.0, v.get(1));
    }
}