# Alpha-EMST

Java implementation of the **α-Euclidean Minimum Spanning Tree (α-EMST)**, written for the Data Structures and Algorithms course at the University of Padua (A.Y. 2025/26).

## Description

Given a set of points in the plane, the program computes a minimum spanning tree in which every edge has weight (Euclidean distance) ≤ α. If no such tree exists, it prints `FAIL`.

## Algorithm

The program uses **Prim's algorithm** with an **adaptable priority queue** (`MinPQ`), a min-heap written from scratch that supports:

- insertion in O(log n)
- minimum extraction in O(log n)
- key update in O(log n)

## Complexity

Any two points can be connected, so the graph is complete and the algorithm computes **O(n²)** distances. Each key update costs O(log n), giving a worst case of **O(n² log n)** time. Edges are computed on the fly and never stored all together, so memory usage is **O(n)**.

## Compilation and Execution

```bash
# Compile
javac EMST.java

# Run
java EMST <input_file> <alpha>
```

### Example

```bash
java EMST inputs/input_n10.txt 5.0
```

```
16.640986324787455
(0,1)(3,2)
(3,2)(5,2)
(5,2)(6,4)
(6,4)(5,5)
(5,5)(6,6)
(5,5)(3,5)
(3,5)(2,5)
(3,5)(3,7)
(3,7)(2,8)
```

With α = 3 the same input prints `FAIL`.

## Input Format

One point per line, with integer coordinates:

```
(x1,y1)
(x2,y2)
...
```

Sample files with 10, 1,000 and 100,000 points are in `inputs/`.

## Output Format

- If an α-EMST exists: the total weight
- If n ≤ 10: also the list of edges, in the format `(x1,y1)(x2,y2)`
- If it doesn't exist: `FAIL`

## Performance

With 100,000 points and α = 40, the program takes 1 to 2 minutes depending on the machine.

## Structure

- `MinPQ`: adaptable priority queue implemented as a min-heap
- `Point`: a point in the plane
- `Arco`: an edge between two points
- `calcolaEMST()`: Prim's algorithm with the α constraint
