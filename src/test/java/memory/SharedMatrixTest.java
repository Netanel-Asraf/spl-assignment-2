package memory;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SharedMatrixTest {

    @Test
    @DisplayName("loadRowMajor should store data row-by-row")
    void testRowMajorLoading() {
        double[][] data = {{1, 2}, {3, 4}};
        SharedMatrix matrix = new SharedMatrix();
        matrix.loadRowMajor(data);
        
        assertEquals(2, matrix.length());
        // First vector should be [1, 2]
        assertEquals(1.0, matrix.get(0).get(0));
        assertEquals(2.0, matrix.get(0).get(1));
    }

    @Test
    @DisplayName("loadColumnMajor should transform columns into SharedVectors")
    void testColumnMajorLoading() {
        // Input:
        // 1 2
        // 3 4
        double[][] data = {{1, 2}, {3, 4}};
        SharedMatrix matrix = new SharedMatrix();
        matrix.loadColumnMajor(data);
        
        // In column-major, the internal vectors are the columns: [1, 3] and [2, 4]
        assertEquals(2, matrix.length());
        assertEquals(1.0, matrix.get(0).get(0));
        assertEquals(3.0, matrix.get(0).get(1)); // This was the start of the second row
        assertEquals(2.0, matrix.get(1).get(0));
        assertEquals(4.0, matrix.get(1).get(1));
    }

    @Test
    @DisplayName("readRowMajor should reconstruct the original 2D array")
    void testReadRowMajor() {
        double[][] original = {{1, 1}, {2, 2}};
        SharedMatrix matrix = new SharedMatrix(original);
        double[][] result = matrix.readRowMajor();
        
        assertArrayEquals(original[0], result[0]);
        assertArrayEquals(original[1], result[1]);
    }
}