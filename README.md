# Alpha-EMST

Project for Data Structures and Algorithms - A.Y. 2025/26

## Description

Implementation of an algorithm to compute the **α-Euclidean Minimum Spanning Tree (α-EMST)** of a set of points in the plane.

Given a set of points, the program computes a minimum spanning tree with the constraint that each edge has weight (Euclidean distance) ≤ α.

## Algorithm

I implemented **Prim's algorithm** with an **adaptable priority queue** as suggested in the project specification.

The priority queue (MinPQ) allows:
- Insert elements in O(log n)
- Extract minimum in O(log n)
- Update keys in O(log n)

This achieves **O(n log n)** complexity for queue operations.

## Compilation and Execution
```bash
# Compile
javac EMST.java

# Run
java EMST <input_file> <alpha>
```

### Example
```bash
java EMST input.txt 5.0
```

## Input Format

The input file contains points, one per line, in the format:
```
(x1,y1)
(x2,y2)
...
```

## Output Format

- If an α-EMST exists: prints the total weight
- If n ≤ 10: also prints the list of edges in format `(x1,y1)(x2,y2)`
- If it doesn't exist: prints `FAIL`

## Performance

On a test case with 100000 points and α=40, the program takes approximately 1 minute.

## Structure

- `MinPQ`: Adaptable priority queue implemented as a min-heap
- `Point`: Represents a point in the plane
- `Arco`: Represents an edge between two points
- `calcolaAlpha()`: Implements Prim's algorithm
