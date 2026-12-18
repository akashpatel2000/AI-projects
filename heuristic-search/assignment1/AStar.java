package assignment1;

import structures.Map;

/** A*: the weighted search with weight 1. */
public class AStar extends WAStar {
    /** The second argument is kept for the older callers and is not used. */
    public AStar(Map m, double ignored) {
        super(m, 1);
    }
}
