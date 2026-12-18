package fogofwar;

import java.util.*;

/** Run: java -cp out fogofwar.FogTrackerTest */
public class FogTrackerTest {
    static void check(boolean ok, String what) {
        if (!ok) { System.out.println("FAIL: " + what); System.exit(1); }
    }
    static void near(double a, double b, String what) { check(Math.abs(a - b) < 1e-6, what + ": expected " + b + " but was " + a); }
    static double sum(double[][] p) { double s = 0; for (double[] r : p) for (double v : r) s += v; return s; }

    static char[][] own(char[][] s, boolean agent) {
        char[][] v = new char[s.length][s.length];
        for (int i = 0; i < s.length; i++) for (int j = 0; j < s.length; j++)
            v[i][j] = Character.isLetter(s[i][j]) && s[i][j] != 'P' && Character.isUpperCase(s[i][j]) == agent ? s[i][j] : '.';
        return v;
    }
    static int n(char[][] s, char c) { int k = 0; for (char[] r : s) for (char x : r) if (x == c) k++; return k; }

    /** One boolean[4] {stench, noise, heat, breeze} per own piece, in row-major order. */
    static List<boolean[]> observe(char[][] s, boolean agent) {
        List<boolean[]> o = new ArrayList<>();
        char[][] v = own(s, agent);
        for (int i = 0; i < s.length; i++) for (int j = 0; j < s.length; j++) if (v[i][j] != '.') o.add(FogTracker.sense(s, i, j));
        return o;
    }

    public static void main(String[] args) {
        // Tracks the human (bottom row) on a 3x3 board: W H M in the bottom row, no pits.
        FogTracker t = new FogTracker(3, false, 0);
        near(t.w[2][0], 1, "start W"); near(t.h[2][1], 1, "start H"); near(t.m[2][2], 1, "start M"); near(sum(t.p), 0, "no pits");
        t.opponentMoved();
        near(t.w[2][0], 2 / 3.0, "W stays with 1 - 1/c"); near(t.w[1][0], 1 / 9.0, "W moves to each of 3 neighbours with 1/(c*3)");
        near(t.h[1][1], 1 / 15.0, "H has 5 neighbours"); near(sum(t.w), 1, "W mass"); near(sum(t.h), 1, "H mass");
        near(new FogTracker(6, false, 1).p[2][3], 1 / 6.0, "pit prior"); near(new FogTracker(6, false, 1).p[0][3], 0, "no pits in the outer rows");

        char[][] s = {"...".toCharArray(), "H..".toCharArray(), ".w.".toCharArray()};
        check(Arrays.equals(FogTracker.sense(s, 1, 0), new boolean[]{true, false, false, false}), "sense finds the diagonal wumpus");

        // No stench: W is certainly not next to the own piece, and the mass moves elsewhere.
        FogTracker a = new FogTracker(3, false, 0); a.opponentMoved();
        char[][] v = {"H..".toCharArray(), "...".toCharArray(), "...".toCharArray()};
        a.observe(v, Collections.singletonList(new boolean[4]));
        near(a.w[1][0], 0, "no stench, no wumpus nearby"); near(a.w[1][1], 0, "no stench, no wumpus nearby"); near(sum(a.w), 1, "W mass after observing");
        // Stench: W is in one of the neighbours; prior was 1/9 for each of (1,0) and (1,1).
        FogTracker b = new FogTracker(3, false, 0); b.opponentMoved();
        b.observe(v, Collections.singletonList(new boolean[]{true, false, false, false}));
        check(b.w[1][0] > 0.4 && b.w[1][1] > 0.4, "stench raises the neighbours, got " + b.w[1][0] + " and " + b.w[1][1]);
        near(b.w[0][0], 0, "nothing on an own piece"); near(sum(b.w), 1, "W mass after a stench");

        Random r = new Random(11);
        double onTrue = 0, cells = 0; int wins = 0, losses = 0;
        for (int g = 0; g < 20; g++) {
            char[][] x = {"WHMWHM".toCharArray(), "..P...".toCharArray(), "P.....".toCharArray(), "....P.".toCharArray(), "...P..".toCharArray(), "whmwhm".toCharArray()};
            FogTracker f = new FogTracker(6, false, 1);
            for (int ply = 0; ply < 300 && GameAI.count(x, true) > 0 && GameAI.count(x, false) > 0; ply++) {
                List<int[]> l = GameAI.moves(x, false);
                if (!l.isEmpty()) x = GameAI.apply(x, l.get(r.nextInt(l.size())));
                if (GameAI.count(x, true) == 0) break;
                f.setRemaining(n(x, 'w'), n(x, 'h'), n(x, 'm'));
                f.opponentMoved();
                f.observe(own(x, true), observe(x, true));
                for (double[][] q : new double[][][]{f.w, f.h, f.m, f.p}) for (double[] row : q) for (double z : row)
                    check(z >= 0 && z <= 1 + 1e-9, "every probability is between 0 and 1, got " + z);
                check(Math.abs(sum(f.w) - n(x, 'w')) < 0.05, "W mass equals the wumpuses left: " + sum(f.w) + " vs " + n(x, 'w'));
                for (int i = 0; i < 6; i++) for (int j = 0; j < 6; j++) if (x[i][j] == 'w') { onTrue += f.w[i][j]; cells++; }
                int[] m = f.chooseMove(own(x, true));
                if (m == null) continue;
                boolean legal = false;
                for (int[] k : GameAI.moves(x, true)) legal |= Arrays.equals(k, m);
                check(legal, "chooseMove is legal: " + Arrays.toString(m));
                x = GameAI.apply(x, m);
                f.setRemaining(n(x, 'w'), n(x, 'h'), n(x, 'm'));
                f.observe(own(x, true), observe(x, true));
            }
            if (GameAI.count(x, false) == 0 && GameAI.count(x, true) > 0) wins++;
            if (GameAI.count(x, true) == 0) losses++;
        }
        System.out.printf("average probability on true wumpus cells %.3f; fog agent vs random player: %d wins, %d losses of 20%n", onTrue / cells, wins, losses);
        check(onTrue / cells > 0.12, "the tracker is clearly better than guessing (about 0.05)");
        check(wins >= 12 && wins > 3 * losses, "the fog agent beats a random player");
        System.out.println("ALL TESTS PASSED");
    }
}
