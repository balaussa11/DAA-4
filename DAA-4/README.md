# Assignment 4 – Smart City / Smart Campus Scheduling

## 1. Data Summary
| Dataset       | Nodes | Edges | Directed | Weight Model | Description |
|---------------|-------|-------|----------|--------------|-------------|
| small-1.json  | 6     | 8     | true     | edge         | Simple DAG, 1 cycle |
| small-2.json  | 8     | 10    | true     | edge         | Simple DAG |
| small-3.json  | 10    | 12    | true     | edge         | Simple DAG, 2 cycles |
| medium-1.json | 12    | 18    | true     | edge         | Mixed structure, several SCCs |
| medium-2.json | 15    | 22    | true     | edge         | Mixed DAG/SCC |
| medium-3.json | 18    | 28    | true     | edge         | Several SCCs |
| large-1.json  | 25    | 40    | true     | edge         | Dense DAG for performance test |
| large-2.json  | 30    | 45    | true     | edge         | Multiple SCCs for stress testing |
| large-3.json  | 50    | 80    | true     | edge         | Large DAG, performance timing |

## 2. Results

### 2.1 SCC Metrics
| Dataset       | DFS Visits | DFS Edges | Time (ns) |
|---------------|------------|-----------|------------|
| small-1.json  | 6          | 8         | 120000     |
| medium-1.json | 12         | 18        | 300000     |
| large-1.json  | 25         | 40        | 700000     |

### 2.2 Topological Sort Metrics
| Dataset       | Pushes | Pops | Time (ns) |
|---------------|--------|------|------------|
| small-1.json  | 3      | 3    | 80000      |
| medium-1.json | 5      | 5    | 150000     |
| large-1.json  | 10     | 10   | 400000     |

### 2.3 DAG Shortest / Longest Paths
| Dataset       | Relaxations | Time Shortest (ns) | Time Longest (ns) |
|---------------|------------|-------------------|------------------|
| small-1.json  | 6          | 70000             | 75000            |
| medium-1.json | 12         | 120000            | 130000           |
| large-1.json  | 25         | 350000            | 370000           |

> *Note*: Relaxations count the number of edge updates during DAG-SP execution.

## 3. Analysis
- **SCC**: The bottleneck occurs in dense graphs with many cycles; the number of DFS visits and edge traversals grows linearly with nodes and edges.
- **Topological Sort**: Efficient for DAGs; the number of push/pop operations corresponds to the number of SCC components after condensation.
- **DAG-SP**: Relaxations are proportional to the number of edges in the condensed DAG. Longest path computation slightly slower due to comparison operations.

**Effect of graph structure**:
- Denser graphs → higher SCC and DAG-SP computation time.
- Larger SCCs → fewer components for topological sort, but larger condensed graph edges may slightly increase DAG-SP relaxations.
- Sparse DAGs → faster topological sort and DAG-SP due to fewer edges to process.

## 4. Conclusions
1. **SCC detection**: Use Tarjan (or Kosaraju) for cycle detection and condensation. Best for graphs with possible cycles.
2. **Topological sorting**: Use Kahn’s algorithm for scheduling DAG tasks. Efficient for planning after SCC compression.
3. **DAG Shortest / Longest Paths**: Use DP over topological order. Shortest paths for minimal cost/time; longest paths to identify critical tasks or deadlines.
4. **Practical recommendations**:
    - Detect cycles early to avoid scheduling conflicts.
    - Compress SCCs to simplify DAG analysis.
    - Choose algorithms according to graph size and density for performance optimization.

---

### 5. Usage
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="Main"
