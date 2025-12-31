package spl.lae;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import parser.ComputationNode;
import parser.ComputationNodeType;

class LinearAlgebraEngineTest {

    private LinearAlgebraEngine engine;
    private final double[][] matrixA = {{1.0, 2.0}, {3.0, 4.0}};
    private final double[][] matrixB = {{5.0, 6.0}, {7.0, 8.0}};
    private final double[][] identity = {{1.0, 0.0}, {0.0, 1.0}};

    @BeforeEach
    void setUp() {
        // Initialize with a small number of threads for testing
        engine = new LinearAlgebraEngine(4);
    }

    @Test
    @DisplayName("Engine should resolve a simple ADD operation")
    void testSimpleAddition() {
        ComputationNode nodeA = new ComputationNode(matrixA);
        ComputationNode nodeB = new ComputationNode(matrixB);
        ComputationNode root = new ComputationNode("+", List.of(nodeA, nodeB));

        ComputationNode resultNode = engine.run(root);
        double[][] res = resultNode.getMatrix();

        assertEquals(ComputationNodeType.MATRIX, resultNode.getNodeType());
        assertEquals(6.0, res[0][0]); // 1 + 5
        assertEquals(12.0, res[1][1]); // 4 + 8
    }

    

    @Test
    @DisplayName("Engine should resolve a simple MULTIPLY operation")
    void testSimpleMultiplication() {
        ComputationNode nodeA = new ComputationNode(matrixA);
        ComputationNode nodeI = new ComputationNode(identity);
        ComputationNode root = new ComputationNode("*", List.of(nodeA, nodeI));

        ComputationNode resultNode = engine.run(root);
        double[][] res = resultNode.getMatrix();

        // A * I = A
        assertArrayEquals(matrixA[0], res[0]);
        assertArrayEquals(matrixA[1], res[1]);
    }

    @Test
    @DisplayName("Engine should handle nested operations: (A + B) * I")
    void testComplexTree() {
        ComputationNode nodeA = new ComputationNode(matrixA);
        ComputationNode nodeB = new ComputationNode(matrixB);
        ComputationNode nodeI = new ComputationNode(identity);

        ComputationNode addNode = new ComputationNode("+", List.of(nodeA, nodeB));
        ComputationNode root = new ComputationNode("*", List.of(addNode, nodeI));

        ComputationNode resultNode = engine.run(root);
        double[][] res = resultNode.getMatrix();

        // (A+B) * I = [[6, 8], [10, 12]]
        assertEquals(6.0, res[0][0]);
        assertEquals(12.0, res[1][1]);
    }

    @Test
    @DisplayName("Engine should handle associative nesting for n-ary additions")
    void testNaryAddition() {
        // Tree: A + B + A
        ComputationNode nodeA1 = new ComputationNode(matrixA);
        ComputationNode nodeB = new ComputationNode(matrixB);
        ComputationNode nodeA2 = new ComputationNode(matrixA);

        List<ComputationNode> ls = new ArrayList<ComputationNode>();

        ls.add(nodeA1);
        ls.add(nodeB);
        ls.add(nodeA2);
        
        // This creates a node with 3 operands
        ComputationNode root = new ComputationNode("+", ls);

        // The engine calls root.associativeNesting() internally
        ComputationNode resultNode = engine.run(root);
        double[][] res = resultNode.getMatrix();

        // Result: 1 + 5 + 1 = 7
        assertEquals(7.0, res[0][0]);
    }

    

    @Test
    @DisplayName("Engine should produce a Worker Report after execution")
    void testWorkerReportGeneration() {
        ComputationNode nodeA = new ComputationNode(matrixA);
        ComputationNode nodeB = new ComputationNode(matrixB);
        ComputationNode root = new ComputationNode("+", List.of(nodeA, nodeB));

        engine.run(root);
        String report = engine.getWorkerReport();

        assertNotNull(report);
        assertTrue(report.contains("Worker Report"));
        assertTrue(report.contains("Fatigue"));
    }
}