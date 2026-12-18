package apps;

import assignment1.AStar;
import assignment1.UC;
import assignment1.WAStar;
import structures.Map;

public class Benchmark {
    /** A random map whose goal can be reached from its start. */
    public static Map newMap() {
        Map m;
        do {
            m = new Map();
        } while (new UC(m, 0).exe() == 0);
        return m;
    }

    public static void main(String[] args) {
        int runs = 20;
        String[] algos = {"UC", "A*", "WA* 1.25", "WA* 2"};
        double[][] costs = new double[4][runs];
        int[][] nodes = new int[4][runs];
        long[][] times = new long[4][runs];

        for (int r = 0; r < runs; r++) {
            Map m = newMap();
            
            long t0 = System.nanoTime(); UC u = new UC(m, 0); u.exe(); long t1 = System.nanoTime();
            costs[0][r] = u.getPathCost(); nodes[0][r] = u.getNodesExpanded(); times[0][r] = (t1 - t0) / 1_000_000;

            t0 = System.nanoTime(); AStar a = new AStar(m, 0); a.exe(); t1 = System.nanoTime();
            costs[1][r] = a.getPathCost(); nodes[1][r] = a.getNodesExpanded(); times[1][r] = (t1 - t0) / 1_000_000;

            t0 = System.nanoTime(); WAStar w1 = new WAStar(m, 1.25); w1.exe(); t1 = System.nanoTime();
            costs[2][r] = w1.getPathCost(); nodes[2][r] = w1.getNodesExpanded(); times[2][r] = (t1 - t0) / 1_000_000;

            t0 = System.nanoTime(); WAStar w2 = new WAStar(m, 2.0); w2.exe(); t1 = System.nanoTime();
            costs[3][r] = w2.getPathCost(); nodes[3][r] = w2.getNodesExpanded(); times[3][r] = (t1 - t0) / 1_000_000;
        }

        System.out.println("| Algorithm | Avg path cost | Avg nodes expanded | Avg time (ms) |");
        System.out.println("|-----------|---------------|--------------------|---------------|");
        for (int i = 0; i < 4; i++) {
            double avgCost = 0, avgNodes = 0, avgTime = 0;
            for (int r = 0; r < runs; r++) {
                avgCost += costs[i][r];
                avgNodes += nodes[i][r];
                avgTime += times[i][r];
            }
            System.out.printf("| %-9s | %.3f         | %-18d | %.2f           |\n", algos[i], avgCost / runs, (int)(avgNodes / runs), avgTime / runs);
        }
    }
}
