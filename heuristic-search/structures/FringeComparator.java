package structures;

import assignment1.Cell;
import java.util.Comparator;

public class FringeComparator implements Comparator<Cell> {
    @Override
    public int compare(Cell a, Cell b) {
        return Double.compare(a.getF(), b.getF());
    }
}
