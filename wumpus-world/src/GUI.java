import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GUI extends JFrame implements ActionListener {
    int rows, cols;
    char[][] state;
    JButton[][] buttons;
    JLabel statusLabel;
    ImageIcon[] icons = new ImageIcon[256];
    int[] selected = null;
    List<int[]> legalMoves = new ArrayList<>();
    boolean aiThinking = false;
    boolean gameOver = false;

    public GUI(int r, int c, Node[][] b) {
        this.rows = r;
        this.cols = c;
        state = new char[r][c];
        for (int i = 0; i < r; i++) {
            for (int j = 0; j < c; j++) {
                Node n = b[i][j];
                if (n.wumpus) state[i][j] = (i == 0) ? 'W' : 'w';
                else if (n.hero) state[i][j] = (i == 0) ? 'H' : 'h';
                else if (n.mage) state[i][j] = (i == 0) ? 'M' : 'm';
                else if (n.isPit) state[i][j] = 'P';
                else state[i][j] = '.';
            }
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Wumpus World - Minimax with alpha-beta pruning");
        setSize(760, 820);
        setLocationRelativeTo(null);

        try {
            java.awt.image.BufferedImage img = ImageIO.read(getClass().getResource("Wumpus.jpeg"));
            icons['W'] = icons['w'] = new ImageIcon(crop(img).getScaledInstance(90, 90, Image.SCALE_SMOOTH));
            img = ImageIO.read(getClass().getResource("Hero.jpeg"));
            icons['H'] = icons['h'] = new ImageIcon(crop(img).getScaledInstance(90, 90, Image.SCALE_SMOOTH));
            img = ImageIO.read(getClass().getResource("Mage.jpeg"));
            icons['M'] = icons['m'] = new ImageIcon(crop(img).getScaledInstance(90, 90, Image.SCALE_SMOOTH));
            img = ImageIO.read(getClass().getResource("Pit.jpeg"));
            icons['P'] = new ImageIcon(crop(img).getScaledInstance(90, 90, Image.SCALE_SMOOTH));
        } catch (IOException e) {
            e.printStackTrace();
        }

        setLayout(new BorderLayout());

        JPanel gridPanel = new JPanel(new GridLayout(rows, cols));
        buttons = new JButton[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                JButton btn = new JButton();
                btn.addActionListener(this);
                btn.setPreferredSize(new Dimension(90, 90));
                buttons[i][j] = btn;
                gridPanel.add(btn);
            }
        }
        add(gridPanel, BorderLayout.CENTER);

        statusLabel = new JLabel("Human's turn", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(statusLabel, BorderLayout.SOUTH);

        updateUI();
    }

    private void updateUI() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                char p = state[i][j];
                JButton btn = buttons[i][j];
                btn.setIcon(icons[p]);
                btn.setBorderPainted(true);
                btn.setBackground(null);

                if (gameOver) continue;

                if (selected != null && selected[0] == i && selected[1] == j) {
                    btn.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
                } else if (containsMove(legalMoves, i, j)) {
                    btn.setBackground(Color.GREEN);
                    btn.setBorder(BorderFactory.createEmptyBorder());
                } else if (p != '.' && p != 'P') {
                    Color borderColor = Character.isUpperCase(p) ? Color.RED : Color.BLUE;
                    btn.setBorder(BorderFactory.createLineBorder(borderColor, 3));
                } else {
                    btn.setBorder(BorderFactory.createEmptyBorder());
                }
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (aiThinking || gameOver) return;

        JButton src = (JButton) e.getSource();
        int r = -1, c = -1;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (buttons[i][j] == src) { r = i; c = j; break; }
            }
        }
        if (r == -1) return;

        char p = state[r][c];
        boolean isHumanPiece = Character.isLowerCase(p);

        if (isHumanPiece) {
            selected = new int[]{r, c};
            legalMoves.clear();
            List<int[]> moves = GameAI.moves(state, false);
            for (int[] m : moves) {
                if (m[0] == r && m[1] == c) {
                    legalMoves.add(new int[]{m[2], m[3]});
                }
            }
            updateUI();
        } else if (selected != null && containsMove(legalMoves, r, c)) {
            int[] move = new int[]{selected[0], selected[1], r, c};
            state = GameAI.apply(state, move);
            selected = null;
            legalMoves.clear();
            updateUI();

            aiThinking = true;
            statusLabel.setText("Agent is thinking...");
            int depth = (rows == 3) ? 4 : 3;
            GameAI.nodes = 0;
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    int[] best = GameAI.bestMove(state, depth);
                    if (best != null) {
                        state = GameAI.apply(state, best);
                        final String lastMove = "(" + best[0] + "," + best[1] + ") -> (" + best[2] + "," + best[3] + ")";
                        final int nodesSearched = (int) GameAI.nodes;
                        SwingUtilities.invokeLater(() -> {
                            statusLabel.setText("Agent moved: " + lastMove + " | Nodes: " + nodesSearched);
                            updateUI();
                            checkGameStatus();
                            if (!gameOver) aiThinking = false;
                        });
                    } else {
                        SwingUtilities.invokeLater(() -> {
                            statusLabel.setText("Agent has no moves. You win!");
                            gameOver = true;
                            aiThinking = false;
                            updateUI();
                        });
                    }
                    return null;
                }
            }.execute();
        }
    }

    private void checkGameStatus() {
        int ac = GameAI.count(state, true);
        int hc = GameAI.count(state, false);
        if (ac == 0 && hc > 0) {
            statusLabel.setText("Agent wins!");
            gameOver = true;
        } else if (hc == 0 && ac > 0) {
            statusLabel.setText("Human wins!");
            gameOver = true;
        } else if (ac == 0 && hc == 0) {
            statusLabel.setText("Draw!");
            gameOver = true;
        }
    }

    private boolean containsMove(List<int[]> moves, int r, int c) {
        for (int[] m : moves) {
            if (m[0] == r && m[1] == c) return true;
        }
        return false;
    }

    public static void main(int r, int c, Node[][] board) {
        new GUI(r, c, board).setVisible(true);
    }

    /** Cuts the white margin off an icon so the picture fills its button. */
    private static java.awt.image.BufferedImage crop(java.awt.image.BufferedImage im) {
        int x0 = im.getWidth(), y0 = im.getHeight(), x1 = -1, y1 = -1;
        for (int y = 0; y < im.getHeight(); y++) for (int x = 0; x < im.getWidth(); x++) {
            int p = im.getRGB(x, y);
            if (((p >> 16) & 255) > 225 && ((p >> 8) & 255) > 225 && (p & 255) > 225) continue;
            x0 = Math.min(x0, x); x1 = Math.max(x1, x); y0 = Math.min(y0, y); y1 = Math.max(y1, y);
        }
        return x1 < 0 ? im : im.getSubimage(x0, y0, x1 - x0 + 1, y1 - y0 + 1);
    }
}
