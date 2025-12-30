package spl.lae;
import java.io.IOException;

import parser.ComputationNode;
import parser.InputParser;
import parser.OutputWriter;

public class Main {
    public static void main(String[] args) throws IOException {
      // Handle arguments
      if(args.length <3){
        System.err.println("Not recieved sufficient arguments");
        return;
      }

      String inPath = args[0];
      String outPath = args[1];
      int numThreads = Integer.parseInt(args[2]);
    
      try {
          InputParser parser = new InputParser();
          ComputationNode root = parser.parse(inPath);

          LinearAlgebraEngine engine = new LinearAlgebraEngine(numThreads);
          ComputationNode result = engine.run(root);

          double[][] resultMatrix = result.getMatrix();
          OutputWriter.write(resultMatrix, outPath);

          System.out.println(engine.getWorkerReport());
          // Shutdown?
      }
      catch (Exception e) {
          OutputWriter.write(e.getMessage(), outPath);
      }
    }
}