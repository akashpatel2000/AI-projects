# AI projects

Three Java projects about search, adversarial games and reasoning under uncertainty. Only Java 21 is needed. Run the commands inside each project's folder.

## Heuristic Search

Folder: `heuristic-search`

Uniform cost, A*, and weighted A* on a random 120x160 grid with blocked cells, hard cells, and highways.

The algorithm uses a priority queue to explore a 120x160 grid containing blocked cells, hard cells, and highways. It implements Uniform Cost, A*, and Weighted A* search. Uniform Cost and A* always find the cheapest path. The A* implementation uses a heuristic of 0.25 times the straight-line distance to the goal. Weighted A* applies a weight factor to the heuristic to balance search speed and path optimality.

```
javac -d out apps/*.java assignment1/*.java structures/*.java test/*.java
java -cp out apps.SearchViewer
java -cp out apps.Benchmark
```

Tests: `java -cp out SearchTest`


Average of 20 random maps:

| Algorithm | Path cost | Nodes expanded |
|---|---|---|
| Uniform cost | 107.26 | 13216 |
| A* | 107.26 | 9940 |
| Weighted A* 1.25 | 107.30 | 8949 |
| Weighted A* 2 | 108.14 | 6013 |

![Heuristic Search](docs/heuristic-search.png)

## Wumpus World

Folder: `wumpus-world`

A two-player board game where a hero beats a wumpus, a mage beats a hero, and a wumpus beats a mage. Pits destroy pieces.

The AI uses the minimax algorithm to determine the best move by simulating future game states. Alpha-beta pruning is implemented to reduce the number of branches explored in the search tree. Move ordering is applied to improve the efficiency of the pruning process. The evaluation function considers piece counts and proximity to targets to score different board states.

```
javac -d out src/*.java test/*.java
java -cp "out;src" MiniMax
```

Tests: `java -cp out GameAITest`

Enter a board size that is a multiple of 3, such as 6. On Mac/Linux write `out:src` instead of `out;src`.

![Wumpus World](docs/wumpus-world.png)

## Fog of War

Folder: `fog-of-war`

The same game as Wumpus World but with hidden enemy pieces.

The system maintains a probability grid for every cell to track the likely positions of hidden enemy pieces. These probabilities are updated using Bayes' rule based on sensory inputs like stench, noise, heat, and breeze. The AI uses these probabilities to calculate rewards for potential moves. It chooses the move that maximizes the expected reward based on the current belief state.

```
javac -d out src/fogofwar/*.java test/fogofwar/*.java
java -cp "out;src" fogofwar.MiniMax
```

Tests: `java -cp out fogofwar.FogTrackerTest`

Enter a board size that is a multiple of 3, such as 6. On Mac/Linux write `out:src` instead of `out;src`.

![Fog of War](docs/fog-of-war.png)
