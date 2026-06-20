# Linear Algebra Engine

## Overview
The Linear Algebra Engine is a high-performance, concurrent Java-based system designed to execute complex matrix computations by leveraging parallel processing. It provides a robust architecture for parsing nested linear algebra operations and scheduling them dynamically across a custom thread pool. Built with a strong focus on thread safety, resource management, and execution fairness, the engine maximizes thread utilization while minimizing resource contention.

## Core Architecture
The system utilizes a structured orchestration layer, enforcing strict synchronization and efficient shared memory access.

* **Thread Management & Scheduling:** Implements a custom thread pool (`TiredExecutor` and `TiredThread`) utilizing Java monitor primitives. It schedules tasks dynamically based on a worker fatigue factor, ensuring a highly fair and balanced distribution of computational load.
* **Concurrency & Shared Memory:** Utilizes fine-grained locking mechanisms via `ReentrantReadWriteLock` on granular `SharedVector` objects. This allows safe, highly concurrent read and write operations across shared matrices (`SharedMatrix`) without bottlenecking system performance.
* **Orchestration Layer:** Parses nested JSON matrix operations into a `ComputationNode` tree, iteratively resolving dependencies and dispatching standard `Runnable` tasks to the executor pool.

## Build and Execution

### Prerequisites
* Java 21 or compatible version
* Maven build automation tool

### Compilation
Navigate to the project root and execute the standard Maven lifecycle commands to build the project:

```bash
# Compile the application source code
mvn compile

# Execute the comprehensive unit test suite
mvn test

# Package the compiled classes into an executable JAR archive
mvn package
```
## Execution and Command-Line Arguments
The engine requires three command-line arguments to initialize the thread pool and locate the computation files.

* **`<number of threads>`**: The total number of worker threads to initialize in the custom pool.
* **`<input file>`**: The path to the JSON file containing the nested matrix operations.
* **`<output file>`**: The path where the computed matrix result or error logs will be written.

**Standard Execution:**
To launch the packaged system with a specified thread count and file paths, run:

```bash
java -jar target/lga-1.0.jar <number of threads> <input file> <output file>
```
