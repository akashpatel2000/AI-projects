package fogofwar;

import java.util.*;

public class FogTracker {
    public double[][] w, h, m, p;
    private int d;
    private double pitProb;
    private int remW, remH, remM;
    private int[] lastMove = null;

    public FogTracker(int d, boolean trackAgent, int pitsPerRow) {
        this.d = d;
        this.pitProb = (double) pitsPerRow / d;
        w = new double[d][d]; h = new double[d][d]; m = new double[d][d]; p = new double[d][d];
        int startRow = trackAgent ? 0 : d - 1;
        for (int c = 0; c < d; c++) {
            char t = "WHM".charAt(c % 3);
            if (t == 'W') w[startRow][c] = 1;
            else if (t == 'H') h[startRow][c] = 1;
            else m[startRow][c] = 1;
        }
        for (int r = 1; r < d - 1; r++) {
            Arrays.fill(p[r], pitProb);
        }
        this.remW = d / 3;
        this.remH = d / 3;
        this.remM = d / 3;
    }

    public void setRemaining(int wCount, int hCount, int mCount) {
        this.remW = wCount; this.remH = hCount; this.remM = mCount;
        rescaleGrid(w, wCount); rescaleGrid(h, hCount); rescaleGrid(m, mCount);
    }

    private void rescaleGrid(double[][] grid, int target) {
        double sum = 0;
        for (double[] row : grid) for (double v : row) sum += v;
        if (sum < 1e-9) {
            double val = target / ((double) d * d);
            for (int r = 0; r < d; r++) for (int c2 = 0; c2 < d; c2++) grid[r][c2] = val;
        } else {
            double factor = target / sum;
            for (int r = 0; r < d; r++) for (int c2 = 0; c2 < d; c2++) grid[r][c2] *= factor;
        }
    }

    public void opponentMoved() {
        int c = (int) Math.round(sum(w) + sum(h) + sum(m));
        if (c == 0) return;
        double[][] nextW = new double[d][d];
        double[][] nextH = new double[d][d];
        double[][] nextM = new double[d][d];
        for (int r = 0; r < d; r++) {
            for (int c2 = 0; c2 < d; c2++) {
                int nbs = countNeighbors(r, c2);
                if (nbs == 0) continue;
                double stayProb = 1.0 - 1.0 / c;
                double moveProb = 1.0 / (c * nbs);
                if (w[r][c2] > 0) {
                    nextW[r][c2] += w[r][c2] * stayProb;
                    for (int[] nb : getNeighbors(r, c2)) nextW[nb[0]][nb[1]] += w[r][c2] * moveProb;
                }
                if (h[r][c2] > 0) {
                    nextH[r][c2] += h[r][c2] * stayProb;
                    for (int[] nb : getNeighbors(r, c2)) nextH[nb[0]][nb[1]] += h[r][c2] * moveProb;
                }
                if (m[r][c2] > 0) {
                    nextM[r][c2] += m[r][c2] * stayProb;
                    for (int[] nb : getNeighbors(r, c2)) nextM[nb[0]][nb[1]] += m[r][c2] * moveProb;
                }
            }
        }
        w = nextW; h = nextH; m = nextM;
    }

    public static boolean[] sense(char[][] full, int r, int c) {
        boolean[] obs = new boolean[4];
        char observerCase = Character.isUpperCase(full[r][c]) ? 'U' : 'L';
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = r + dr, nc = c + dc;
                if (nr < 0 || nr >= full.length || nc < 0 || nc >= full[nr].length) continue;
                char ch = full[nr][nc];
                if (ch == 'P') {
                    obs[3] = true;
                } else if (Character.isLetter(ch)) {
                    char pieceCase = Character.isUpperCase(ch) ? 'U' : 'L';
                    if (pieceCase != observerCase) {
                        char type = Character.toUpperCase(ch);
                        if (type == 'W') obs[0] = true;
                        else if (type == 'H') obs[1] = true;
                        else if (type == 'M') obs[2] = true;
                    }
                }
            }
        }
        return obs;
    }

    public void observe(char[][] own, List<boolean[]> obs) {
        boolean[][][] excluded = new boolean[4][d][d];
        for (int r = 0; r < d; r++) {
            for (int c2 = 0; c2 < d; c2++) {
                if (own[r][c2] != '.') {
                    w[r][c2] = 0; h[r][c2] = 0; m[r][c2] = 0; p[r][c2] = 0;
                    for (int t = 0; t < 4; t++) excluded[t][r][c2] = true;
                }
            }
        }

        boolean[][][] raised = new boolean[4][d][d];
        double[][][] grids = new double[][][]{w, h, m, p};

        int idx = 0;
        for (int r = 0; r < d; r++) {
            for (int c2 = 0; c2 < d; c2++) {
                if (own[r][c2] == '.') continue;
                boolean[] o = obs.get(idx++);
                for (int t = 0; t < 4; t++) {
                    if (!o[t]) {
                        for (int[] nb : getNeighbors(r, c2)) excluded[t][nb[0]][nb[1]] = true;
                    }
                }
            }
        }

        for (int t = 0; t < 4; t++) {
            for (int r = 0; r < d; r++) {
                for (int c2 = 0; c2 < d; c2++) {
                    if (excluded[t][r][c2]) grids[t][r][c2] = 0;
                }
            }
        }

        idx = 0;
        for (int r = 0; r < d; r++) {
            for (int c2 = 0; c2 < d; c2++) {
                if (own[r][c2] == '.') continue;
                boolean[] o = obs.get(idx++);
                for (int t = 0; t < 4; t++) {
                    if (o[t]) {
                        double prod = 1.0;
                        for (int[] nb : getNeighbors(r, c2)) {
                            if (!excluded[t][nb[0]][nb[1]]) prod *= (1.0 - grids[t][nb[0]][nb[1]]);
                        }
                        double denom = 1.0 - prod;
                        if (denom > 1e-9) {
                            for (int[] nb : getNeighbors(r, c2)) {
                                if (!excluded[t][nb[0]][nb[1]]) grids[t][nb[0]][nb[1]] /= denom;
                            }
                        } else {
                            int count = 0;
                            for (int[] nb : getNeighbors(r, c2)) if (!excluded[t][nb[0]][nb[1]]) count++;
                            if (count > 0) {
                                double val = 1.0 / count;
                                for (int[] nb : getNeighbors(r, c2)) if (!excluded[t][nb[0]][nb[1]]) grids[t][nb[0]][nb[1]] = val;
                            }
                        }
                        for (int[] nb : getNeighbors(r, c2)) if (!excluded[t][nb[0]][nb[1]]) raised[t][nb[0]][nb[1]] = true;
                    }
                }
            }
        }

        int[] targets = new int[]{remW, remH, remM};
        for (int t = 0; t < 3; t++) {
            double[][] grid = grids[t];
            boolean[][] rised = raised[t];
            boolean[][] excl = excluded[t];
            
            for (int iter = 0; iter < 50; iter++) {
                double sum = 0;
                for (double[] row : grid) for (double v : row) sum += v;
                if (Math.abs(sum - targets[t]) < 1e-9) break;
                
                double raisedSum = 0, otherSum = 0;
                for (int r = 0; r < d; r++) {
                    for (int c2 = 0; c2 < d; c2++) {
                        if (rised[r][c2]) raisedSum += grid[r][c2];
                        else otherSum += grid[r][c2];
                    }
                }
                
                double factor;
                if (targets[t] - raisedSum >= 0 && otherSum > 1e-9) {
                    factor = (targets[t] - raisedSum) / otherSum;
                    for (int r = 0; r < d; r++) {
                        for (int c2 = 0; c2 < d; c2++) {
                            if (!rised[r][c2]) grid[r][c2] *= factor;
                        }
                    }
                } else {
                    if (sum > 1e-9) {
                        // The sensed cells account for every piece, so it cannot be anywhere else
                        boolean certain = raisedSum > 1e-9 && raisedSum >= targets[t];
                        factor = targets[t] / (certain ? raisedSum : sum);
                        for (int r = 0; r < d; r++) for (int c2 = 0; c2 < d; c2++) grid[r][c2] *= certain && !rised[r][c2] ? 0 : factor;
                    } else {
                        int count = 0;
                        for (int r = 0; r < d; r++) for (int c2 = 0; c2 < d; c2++) if (!excl[r][c2]) count++;
                        double val = targets[t] / (double) Math.max(1, count);
                        for (int r = 0; r < d; r++) for (int c2 = 0; c2 < d; c2++) if (!excl[r][c2]) grid[r][c2] = val;
                    }
                }
                
                for (int r = 0; r < d; r++) for (int c2 = 0; c2 < d; c2++) if (grid[r][c2] > 1) grid[r][c2] = 1;
            }
        }

        for (int r = 0; r < d; r++) for (int c2 = 0; c2 < d; c2++) if (p[r][c2] > 1) p[r][c2] = 1;
    }

    public int[] chooseMove(char[][] own) {
        boolean isAgent = false;
        for (char[] row : own) for (char c : row) if (c != '.') { isAgent = Character.isUpperCase(c); break; }
        List<int[]> moves = GameAI.moves(own, isAgent);
        int[] bestM = null;
        double bestReward = -Double.MAX_VALUE;

        for (int[] move : moves) {
            int r1 = move[0], c1 = move[1], r2 = move[2], c2 = move[3];
            
            char myType = own[r1][c1];
            double reward = 0;
            
            if (lastMove != null && r1 == lastMove[2] && c1 == lastMove[3] && r2 == lastMove[0] && c2 == lastMove[1]) {
                reward -= 1000; 
            }
            
            double[][] beatenGrid, dangerGrid;
            char myUpper = Character.toUpperCase(myType);
            if (myUpper == 'H') { beatenGrid = w; dangerGrid = m; }
            else if (myUpper == 'M') { beatenGrid = h; dangerGrid = w; }
            else { beatenGrid = m; dangerGrid = h; }
            
            reward += beatenGrid[r2][c2];
            reward -= dangerGrid[r2][c2];
            reward -= p[r2][c2];
            
            double maxDangerNb = 0;
            for (int[] nb : getNeighbors(r2, c2)) {
                maxDangerNb = Math.max(maxDangerNb, dangerGrid[nb[0]][nb[1]]);
            }
            reward -= 0.5 * maxDangerNb;
            
            double maxHunt = 0;
            for (int r = 0; r < d; r++) {
                for (int c = 0; c < d; c++) {
                    int dist = Math.max(Math.abs(r - r2), Math.abs(c - c2));
                    if (dist == 0) continue;
                    maxHunt = Math.max(maxHunt, beatenGrid[r][c] / dist);
                }
            }
            reward += 0.3 * maxHunt;
            
            if (reward > bestReward) {
                bestReward = reward;
                bestM = move;
            }
        }
        
        if (bestM != null) {
            lastMove = new int[]{bestM[0], bestM[1], bestM[2], bestM[3]};
        }
        return bestM;
    }

    private List<int[]> getNeighbors(int r, int c) {
        List<int[]> res = new ArrayList<>();
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = r + dr, nc = c + dc;
                if (nr >= 0 && nr < d && nc >= 0 && nc < d) res.add(new int[]{nr, nc});
            }
        }
        return res;
    }

    private int countNeighbors(int r, int c) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = r + dr, nc = c + dc;
                if (nr >= 0 && nr < d && nc >= 0 && nc < d) count++;
            }
        }
        return count;
    }

    private double sum(double[][] grid) {
        double s = 0;
        for (double[] row : grid) for (double v : row) s += v;
        return s;
    }
}
