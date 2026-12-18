import assignment1.*;
import structures.Map;
import java.lang.reflect.Method;
import java.util.*;

/** Run: java -cp out SearchTest. Compares the searches with an independent shortest-path computation. */
public class SearchTest {
    static void check(boolean ok, String what) {
        if (!ok) { System.out.println("FAIL: " + what); System.exit(1); }
    }

    static double pathCost(List<Cell> p, Map m, Method c, WAStar a, String who) throws Exception {
        check(p != null && p.size() > 1, who + " getPath() returns the path");
        Cell f = p.get(0), l = p.get(p.size() - 1);
        check((f == m.getStart() && l == m.getGoal()) || (f == m.getGoal() && l == m.getStart()), who + " path joins start and goal");
        double sum = 0;
        for (int i = 1; i < p.size(); i++) {
            check(Math.max(Math.abs(p.get(i).getX() - p.get(i - 1).getX()), Math.abs(p.get(i).getY() - p.get(i - 1).getY())) == 1, who + " path steps are adjacent");
            sum += (double) c.invoke(a, p.get(i - 1), p.get(i));
        }
        return sum;
    }

    public static void main(String[] x) throws Exception {
        long nu = 0, na = 0, n1 = 0, n2 = 0;
        for (int t = 0; t < 5; t++) {
            Map m = apps.Benchmark.newMap();
            UC u = new UC(m, 0); check(u.exe() == 1, "UC finds a path"); double cu = u.getPathCost(); nu += u.getNodesExpanded();
            AStar a = new AStar(m, 0); check(a.exe() == 1, "A* finds a path"); double ca = a.getPathCost(); na += a.getNodesExpanded();
            Method c = WAStar.class.getDeclaredMethod("c", Cell.class, Cell.class); c.setAccessible(true);
            check(Math.abs(pathCost(a.getPath(), m, c, a, "A*") - ca) < 1e-6, "A* cost equals the cost of its path");
            WAStar w1 = new WAStar(m, 1.25); check(w1.exe() == 1, "WA* 1.25 finds a path"); double c1 = w1.getPathCost(); n1 += w1.getNodesExpanded();
            WAStar w2 = new WAStar(m, 2.0); check(w2.exe() == 1, "WA* 2 finds a path"); double c2 = w2.getPathCost(); n2 += w2.getNodesExpanded();

            double[][] d = new double[120][160]; for (double[] r : d) Arrays.fill(r, 1e18);
            PriorityQueue<double[]> q = new PriorityQueue<>(Comparator.comparingDouble(e -> e[0]));
            int gx = m.getGoal().getX(), gy = m.getGoal().getY(), sx = m.getStart().getX(), sy = m.getStart().getY();
            d[sx][sy] = 0; q.add(new double[]{0, sx, sy});
            while (!q.isEmpty()) {
                double[] e = q.poll(); int i = (int) e[1], j = (int) e[2]; if (e[0] > d[i][j]) continue;
                for (int di = -1; di < 2; di++) for (int dj = -1; dj < 2; dj++) {
                    int k = i + di, l = j + dj; if ((di == 0 && dj == 0) || k < 0 || l < 0 || k > 119 || l > 159) continue;
                    if (m.getCell(k, l).getCellType() == 0) continue;
                    double v = e[0] + (double) c.invoke(a, m.getCell(i, j), m.getCell(k, l));
                    if (v < d[k][l] - 1e-12) { d[k][l] = v; q.add(new double[]{v, k, l}); }
                }
            }
            double best = d[gx][gy];
            System.out.printf("map %d optimal %.3f | UC %.3f | A* %.3f | WA* 1.25 %.3f | WA* 2 %.3f%n", t, best, cu, ca, c1, c2);
            check(Math.abs(cu - best) < 1e-6, "UC is optimal"); check(Math.abs(ca - best) < 1e-6, "A* is optimal (heuristic must be admissible)");
            check(c1 >= best - 1e-6 && c1 <= 1.25 * best + 1e-6, "WA* 1.25 is within its bound");
            check(c2 >= best - 1e-6 && c2 <= 2 * best + 1e-6, "WA* 2 is within its bound");
        }
        System.out.println("nodes expanded: UC " + nu + ", A* " + na + ", WA* 1.25 " + n1 + ", WA* 2 " + n2);
        check(na < nu && n1 < na && n2 < n1, "a stronger heuristic expands fewer nodes");
        System.out.println("ALL TESTS PASSED");
    }
}
