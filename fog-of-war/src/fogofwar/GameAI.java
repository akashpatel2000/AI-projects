package fogofwar;

import java.util.ArrayList;
import java.util.List;

public class GameAI {
    public static long nodes = 0;

    private static boolean isPiece(char c, boolean agent) {
        if (agent) return c == 'W' || c == 'H' || c == 'M';
        else return c == 'w' || c == 'h' || c == 'm';
    }

    public static List<int[]> moves(char[][] s, boolean agent) {
        List<int[]> res = new ArrayList<>();
        for (int r = 0; r < s.length; r++) {
            for (int c = 0; c < s[r].length; c++) {
                char p = s[r][c];
                if (!isPiece(p, agent)) continue;
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        if (dr == 0 && dc == 0) continue;
                        int nr = r + dr, nc = c + dc;
                        if (nr < 0 || nr >= s.length || nc < 0 || nc >= s[r].length) continue;
                        char target = s[nr][nc];
                        if (isPiece(target, agent)) continue;
                        res.add(new int[]{r, c, nr, nc});
                    }
                }
            }
        }
        return res;
    }

    public static char[][] apply(char[][] s, int[] m) {
        char[][] ns = new char[s.length][];
        for (int i = 0; i < s.length; i++) ns[i] = s[i].clone();
        int r1 = m[0], c1 = m[1], r2 = m[2], c2 = m[3];
        char att = ns[r1][c1];
        char def = ns[r2][c2];
        ns[r1][c1] = '.';

        if (def == 'P') {
            // pit kills attacker, defender stays
        } else if (Character.toLowerCase(att) == Character.toLowerCase(def)) {
            ns[r2][c2] = '.';
        } else {
            char aType = Character.toUpperCase(att);
            char dType = Character.toUpperCase(def);
            boolean attWins = false;
            if ((aType == 'H' && dType == 'W') || (aType == 'M' && dType == 'H') || (aType == 'W' && dType == 'M')) {
                attWins = true;
            } else if ((dType == 'H' && aType == 'W') || (dType == 'M' && aType == 'H') || (dType == 'W' && aType == 'M')) {
                attWins = false;
            }
            ns[r2][c2] = (def == '.' || attWins) ? att : def;
        }
        return ns;
    }

    public static int count(char[][] s, boolean agent) {
        int c = 0;
        for (char[] row : s) {
            for (char p : row) {
                if (isPiece(p, agent)) c++;
            }
        }
        return c;
    }

    public static int evaluate(char[][] s) {
        int ac = count(s, true);
        int hc = count(s, false);
        if (ac == 0 && hc > 0) return -100000;
        if (hc == 0 && ac > 0) return 100000;
        if (ac == 0 && hc == 0) return 0;

        int mat = (ac - hc) * 100;
        int closeness = 0;
        for (int r = 0; r < s.length; r++) {
            for (int c = 0; c < s[r].length; c++) {
                char p = s[r][c];
                if (!isPiece(p, true) && !isPiece(p, false)) continue;
                
                boolean isAgent = Character.isUpperCase(p);
                char type = Character.toUpperCase(p);

                int minDistToBeaten = Integer.MAX_VALUE;
                char[] beaten = (type == 'H') ? new char[]{'W', 'w'} : 
                                (type == 'M') ? new char[]{'H', 'h'} : 
                                                new char[]{'M', 'm'};
                for (int r2 = 0; r2 < s.length; r2++) {
                    for (int c2 = 0; c2 < s[r2].length; c2++) {
                        char d = s[r2][c2];
                        if (!isPiece(d, !isAgent)) continue;
                        boolean isTarget = false;
                        for (char b : beaten) if (d == b) isTarget = true;
                        if (isTarget) {
                            int dist = Math.max(Math.abs(r - r2), Math.abs(c - c2));
                            minDistToBeaten = Math.min(minDistToBeaten, dist);
                        }
                    }
                }
                
                int minDistToBeatMe = Integer.MAX_VALUE;
                char[] beatMe = (type == 'H') ? new char[]{'M', 'm'} : 
                                 (type == 'M') ? new char[]{'W', 'w'} : 
                                                 new char[]{'H', 'h'};
                for (int r2 = 0; r2 < s.length; r2++) {
                    for (int c2 = 0; c2 < s[r2].length; c2++) {
                        char d = s[r2][c2];
                        if (!isPiece(d, !isAgent)) continue;
                        boolean isTarget = false;
                        for (char b : beatMe) if (d == b) isTarget = true;
                        if (isTarget) {
                            int dist = Math.max(Math.abs(r - r2), Math.abs(c - c2));
                            minDistToBeatMe = Math.min(minDistToBeatMe, dist);
                        }
                    }
                }
                
                int pieceScore = 0;
                if (minDistToBeaten < Integer.MAX_VALUE) pieceScore += Math.max(0, 4 - minDistToBeaten);
                if (minDistToBeatMe < Integer.MAX_VALUE) pieceScore -= Math.max(0, 4 - minDistToBeatMe);
                closeness += isAgent ? pieceScore : -pieceScore;
            }
        }
        return mat + closeness;
    }

    public static int minimax(char[][] s, int depth, boolean agent) {
        nodes++;
        if (depth == 0) return evaluate(s);
        if (count(s, true) == 0 && count(s, false) > 0) return -100000;
        if (count(s, false) == 0 && count(s, true) > 0) return 100000;
        if (count(s, true) == 0 && count(s, false) == 0) return 0;

        List<int[]> ms = moves(s, agent);
        if (ms.isEmpty()) return evaluate(s);

        int bestVal = agent ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (int[] m : ms) {
            int val = minimax(apply(s, m), depth - 1, !agent);
            if (agent) bestVal = Math.max(bestVal, val);
            else bestVal = Math.min(bestVal, val);
        }
        return bestVal;
    }

    public static int alphaBeta(char[][] s, int depth, int alpha, int beta, boolean agent) {
        nodes++;
        if (depth == 0) return evaluate(s);
        if (count(s, true) == 0 && count(s, false) > 0) return -100000;
        if (count(s, false) == 0 && count(s, true) > 0) return 100000;
        if (count(s, true) == 0 && count(s, false) == 0) return 0;

        List<int[]> ms = moves(s, agent);
        if (ms.isEmpty()) return evaluate(s);

        ms.sort((a, b) -> {
            int va = evaluate(apply(s, a));
            int vb = evaluate(apply(s, b));
            return agent ? Integer.compare(vb, va) : Integer.compare(va, vb);
        });

        if (agent) {
            for (int[] m : ms) {
                int val = alphaBeta(apply(s, m), depth - 1, alpha, beta, !agent);
                alpha = Math.max(alpha, val);
                if (beta <= alpha) break;
            }
            return alpha;
        } else {
            for (int[] m : ms) {
                int val = alphaBeta(apply(s, m), depth - 1, alpha, beta, !agent);
                beta = Math.min(beta, val);
                if (beta <= alpha) break;
            }
            return beta;
        }
    }

    public static int[] bestMove(char[][] s, int depth) {
        List<int[]> ms = moves(s, true);
        if (ms.isEmpty()) return null;

        int bestVal = Integer.MIN_VALUE;
        int[] bestM = ms.get(0);
        
        for (int[] m : ms) {
            char[][] ns = apply(s, m);
            if (count(ns, false) == 0 && count(ns, true) > 0) return m; // immediate win
            
            int val = alphaBeta(ns, depth - 1, -1000000, 1000000, false);
            if (val > bestVal) {
                bestVal = val;
                bestM = m;
            } else if (val == bestVal) {
                int hcCurrent = count(ns, false);
                int hcBest = count(apply(s, bestM), false);
                if (hcCurrent < hcBest) {
                    bestM = m;
                }
            }
        }
        return bestM;
    }
}
