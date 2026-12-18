package fogofwar;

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
    JLabel senseLabel;
    ImageIcon[] icons = new ImageIcon[256];
    boolean fogEnabled = true;
    boolean showProbsEnabled = true;
    FogTracker humanTracker;
    FogTracker agentTracker;
    int currentPlayer; // 0 for human, 1 for agent
    List<int[]> legalMoves = new ArrayList<>();
    int[] selected = null;
    boolean gameOver = false;

    public GUI(int r, int c, Node[][] b) {
        this.rows = r;
        this.cols = c;
        state = new char[r][c];
        int pits = 0;
        for (int i = 0; i < r; i++) {
            for (int j = 0; j < c; j++) {
                Node n = b[i][j];
                if (n.wumpus) state[i][j] = 'W';
                else if (n.hero) state[i][j] = 'H';
                else if (n.mage) state[i][j] = 'M';
                else if (n.isPit) { state[i][j] = 'P'; pits++; }
                else state[i][j] = '.';
                if (i == r - 1) state[i][j] = Character.toLowerCase(state[i][j]);
            }
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Wumpus World - Fog of War");
        setSize(900, 950);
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

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JCheckBox fogBox = new JCheckBox("Fog of war", true);
        JCheckBox probBox = new JCheckBox("Show probabilities", true);
        fogBox.addActionListener(e -> { fogEnabled = fogBox.isSelected(); updateUI(); });
        probBox.addActionListener(e -> { showProbsEnabled = probBox.isSelected(); updateUI(); });
        topPanel.add(fogBox);
        topPanel.add(probBox);
        add(topPanel, BorderLayout.NORTH);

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
        senseLabel = new JLabel("", SwingConstants.CENTER);
        senseLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.add(statusLabel);
        bottomPanel.add(Box.createVerticalStrut(5));
        bottomPanel.add(senseLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        int pitsPerRow = Math.max(1, pits / (r - 2));
        humanTracker = new FogTracker(r, true, pitsPerRow);
        agentTracker = new FogTracker(r, false, pitsPerRow);
        
        currentPlayer = 0; // Human starts
        updateUI();
    }

    private char[][] getView(char[][] s, boolean isAgentTurn) {
        char[][] view = new char[s.length][s[0].length];
        for (int r = 0; r < s.length; r++) {
            for (int c = 0; c < s[r].length; c++) {
                view[r][c] = '.';
                if (isAgentTurn) {
                    char ch = s[r][c];
                    if (ch == 'W' || ch == 'H' || ch == 'M') view[r][c] = ch;
                } else {
                    char ch = s[r][c];
                    if (ch == 'w' || ch == 'h' || ch == 'm') view[r][c] = ch;
                }
            }
        }
        return view;
    }

    private void updateUI() {
        senseLabel.setText(getSenseString());
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                JButton btn = buttons[i][j];
                char p = state[i][j];
                btn.setBackground(null);

                if (!fogEnabled) {
                    btn.setIcon(icons[p]);
                    btn.setText("");
                } else {
                    boolean isVisible = p == 'w' || p == 'h' || p == 'm';

                    if (isVisible) {
                        btn.setIcon(icons[p]);
                        btn.setText("");
                    } else if (showProbsEnabled) {
                        FogTracker tracker = humanTracker;
                        double wP = tracker.w[i][j];
                        double hP = tracker.h[i][j];
                        double mP = tracker.m[i][j];
                        double pP = tracker.p[i][j];
                        String html = "<html><font size='3'>" +
                            (wP > 0.01 ? "W:" + String.format("%.2f", wP) + " " : "") +
                            (hP > 0.01 ? "H:" + String.format("%.2f", hP) + " " : "") +
                            (mP > 0.01 ? "M:" + String.format("%.2f", mP) + " " : "") +
                            (pP > 0.01 ? "P:" + String.format("%.2f", pP) : "") +
                            "</font></html>";
                        btn.setText(html);
                        btn.setIcon(null);
                    } else {
                        btn.setIcon(null);
                        btn.setText("");
                    }
                }

                if (gameOver) continue;

                if (selected != null && selected[0] == i && selected[1] == j) {
                    btn.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
                } else if (containsMove(legalMoves, i, j)) {
                    btn.setBackground(Color.GREEN);
                    btn.setBorder(BorderFactory.createEmptyBorder());
                } else if (!fogEnabled && p != '.' && p != 'P') {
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
        if (gameOver || currentPlayer != 0) return; // Only human can click

        JButton src = (JButton) e.getSource();
        int r = -1, c = -1;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (buttons[i][j] == src) { r = i; c = j; break; }
            }
        }
        if (r == -1) return;

        char p = state[r][c];
        boolean isHumanPiece = (p == 'w' || p == 'h' || p == 'm');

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
            
            // Update trackers after human move
            updateTrackersAfterMove(false);
            
            currentPlayer = 1;
            statusLabel.setText("Agent's turn");
            senseLabel.setText("");
            updateUI();

            // Agent AI turn
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    char[][] agentView = getView(state, true);
                    int[] best = agentTracker.chooseMove(agentView);
                    if (best != null) {
                        state = GameAI.apply(state, best);
                    }
                    
                    updateTrackersAfterMove(true);
                    
                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setText("Human's turn");
                        senseLabel.setText(getSenseString());
                        checkGameStatus();
                        currentPlayer = 0;
                        updateUI();
                    });
                    return null;
                }
            }.execute();
        }
    }

    private List<boolean[]> getObservations(char[][] view, char[][] fullState, boolean isAgentTurn) {
        List<boolean[]> obs = new ArrayList<>();
        for (int r = 0; r < view.length; r++) {
            for (int c = 0; c < view[r].length; c++) {
                if (view[r][c] != '.') {
                    obs.add(FogTracker.sense(fullState, r, c));
                }
            }
        }
        return obs;
    }

    private void updateTrackersAfterMove(boolean agentJustMoved) {
        int remW = 0, remH = 0, remM = 0;
        for (char[] row : state) for (char ch : row) {
            if (ch == 'w') remW++;
            else if (ch == 'h') remH++;
            else if (ch == 'm') remM++;
        }
        
        int aRemW = 0, aRemH = 0, aRemM = 0;
        for (char[] row : state) for (char ch : row) {
            if (ch == 'W') aRemW++;
            else if (ch == 'H') aRemH++;
            else if (ch == 'M') aRemM++;
        }

        humanTracker.setRemaining(aRemW, aRemH, aRemM);
        agentTracker.setRemaining(remW, remH, remM);

        char[][] humanView = getView(state, false);
        char[][] agentView = getView(state, true);
        
        List<boolean[]> hObs = getObservations(humanView, state, false);
        List<boolean[]> aObs = getObservations(agentView, state, true);

        if (agentJustMoved) {
            agentTracker.observe(agentView, aObs);
            humanTracker.opponentMoved();
            humanTracker.observe(humanView, hObs);
        } else {
            humanTracker.observe(humanView, hObs);
            agentTracker.opponentMoved();
            agentTracker.observe(agentView, aObs);
        }
    }

    private String getSenseString() {
        StringBuilder sb = new StringBuilder();
        char[][] humanView = getView(state, false);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (humanView[r][c] != '.') {
                    boolean[] obs = FogTracker.sense(state, r, c);
                    if (!obs[0] && !obs[1] && !obs[2] && !obs[3]) continue;
                    sb.append("(").append(r).append(",").append(c).append(")");
                    if (obs[0]) sb.append(" stench");
                    if (obs[1]) sb.append(" noise");
                    if (obs[2]) sb.append(" heat");
                    if (obs[3]) sb.append(" breeze");
                    sb.append("; ");
                }
            }
        }
        return sb.length() == 0 ? "Your pieces sense nothing" : "Senses: " + sb;
    }

    private void checkGameStatus() {
        int ac = GameAI.count(state, true);
        int hc = GameAI.count(state, false);
        if (ac == 0 && hc > 0) {
            statusLabel.setText("Human wins!");
            gameOver = true;
        } else if (hc == 0 && ac > 0) {
            statusLabel.setText("Agent wins!");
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
