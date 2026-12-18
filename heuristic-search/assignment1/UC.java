package assignment1;

import structures.Map;

/** Uniform cost search: the weighted search without a heuristic. */
public class UC extends WAStar {
    /** The second argument is kept for the older callers and is not used. */
    public UC(Map m, double ignored) {
        super(m, 0);
    }
}
