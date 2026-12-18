import java.util.Arrays;
import java.util.Random;

/** Run: java -cp out GameAITest. Upper case = agent (top), lower case = human (bottom), P = pit, . = empty. */
public class GameAITest {
    static void check(boolean ok, String what) {
        if (!ok) { System.out.println("FAIL: " + what); System.exit(1); }
        System.out.println("ok: " + what);
    }

    static char[][] b(String... rows) {
        char[][] s = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) s[i] = rows[i].toCharArray();
        return s;
    }

    static String show(char[][] s) { return Arrays.deepToString(s); }

    static char fight(char attacker, char defender) {
        char[][] r = GameAI.apply(b("...", "." + attacker + defender, "..."), new int[]{1, 1, 1, 2});
        check(r[1][1] == '.', attacker + " leaves its square when it attacks " + defender);
        return r[1][2];
    }

    public static void main(String[] args) {
        check(fight('H', 'w') == 'H', "hero beats wumpus");
        check(fight('M', 'h') == 'M', "mage beats hero");
        check(fight('W', 'm') == 'W', "wumpus beats mage");
        check(fight('W', 'h') == 'h', "attacking wumpus loses to hero");
        check(fight('h', 'M') == 'M', "attacking hero loses to mage");
        check(fight('H', 'h') == '.', "same type destroys both");

        char[][] s = b("H..", "P..", "..m");
        char[][] copy = b("H..", "P..", "..m");
        char[][] r = GameAI.apply(s, new int[]{0, 0, 1, 0});
        check(r[0][0] == '.' && r[1][0] == 'P', "a piece that enters a pit dies and the pit stays");
        check(show(s).equals(show(copy)), "apply does not change its input");
        check(GameAI.moves(b("HW.", "...", "..m"), true).size() == 6, "cannot move onto own pieces");

        int[] m = GameAI.bestMove(b("...", ".H.", "..w"), 3);
        check(Arrays.equals(m, new int[]{1, 1, 2, 2}), "agent takes the winning capture");
        m = GameAI.bestMove(b("H..", "PP.", "..."), 2);
        check(m == null || !(m[2] == 1 && m[3] < 2), "agent does not walk into a pit");
        check(GameAI.bestMove(b("...", "...", "..m"), 3) == null, "no agent pieces, no move");

        long full = 0, pruned = 0;
        Random rnd = new Random(7);
        for (int t = 0; t < 60; t++) {
            char[][] g = new char[4][4];
            for (char[] row : g) Arrays.fill(row, '.');
            for (char c : "WHMwhmP".toCharArray()) {
                int x, y;
                do { x = rnd.nextInt(4); y = rnd.nextInt(4); } while (g[x][y] != '.');
                g[x][y] = c;
            }
            boolean agent = t % 2 == 0;
            GameAI.nodes = 0; int a = GameAI.minimax(g, 3, agent); full += GameAI.nodes;
            GameAI.nodes = 0; int p = GameAI.alphaBeta(g, 3, -1000000, 1000000, agent); pruned += GameAI.nodes;
            if (a != p) check(false, "alpha-beta value " + p + " differs from minimax " + a + " on " + show(g));
        }
        check(true, "alpha-beta equals plain minimax on 60 random boards");
        check(pruned * 2 < full, "alpha-beta visits under half the nodes: " + pruned + " vs " + full);

        int wins = 0, losses = 0;
        for (int game = 0; game < 12; game++) {
            char[][] g = b("WHMWHM", "..P...", "P.....", "....P.", "...P..", "whmwhm");
            boolean agentTurn = false;
            for (int ply = 0; ply < 160 && GameAI.count(g, true) > 0 && GameAI.count(g, false) > 0; ply++) {
                int[] mv;
                if (agentTurn) mv = GameAI.bestMove(g, 3);
                else { java.util.List<int[]> l = GameAI.moves(g, false); mv = l.isEmpty() ? null : l.get(rnd.nextInt(l.size())); }
                if (mv != null) g = GameAI.apply(g, mv);
                agentTurn = !agentTurn;
            }
            if (GameAI.count(g, false) == 0 && GameAI.count(g, true) > 0) wins++;
            if (GameAI.count(g, true) == 0) losses++;
        }
        check(wins >= 10 && losses == 0, "agent beats a random player: " + wins + " of 12 wins, " + losses + " losses");
        System.out.println("ALL TESTS PASSED");
    }
}
