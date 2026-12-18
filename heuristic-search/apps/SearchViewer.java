package apps;

import assignment1.AStar;
import assignment1.Cell;
import assignment1.UC;
import assignment1.WAStar;
import structures.Map;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class SearchViewer extends JFrame {
    private Map map;
    private JPanel gridPanel;
    private JComboBox<String> algoCombo;
    private JLabel statsLabel;
    private ArrayList<Cell> currentPath;
    private Cell startCell, goalCell;

    public SearchViewer() {
        setTitle("Heuristic Search");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout());
        
        JButton newMapBtn = new JButton("New map");
        newMapBtn.addActionListener(e -> createNewMapAndRun("A*"));
        
        algoCombo = new JComboBox<>(new String[]{"Uniform cost", "A*", "Weighted A* 1.25", "Weighted A* 2"});
        algoCombo.addActionListener(e -> runSelectedAlgorithm());
        
        statsLabel = new JLabel("Cost: 0.00 | Nodes: 0 | Path Length: 0");
        
        topPanel.add(newMapBtn);
        topPanel.add(algoCombo);
        topPanel.add(statsLabel);
        add(topPanel, BorderLayout.NORTH);

        gridPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int cellSize = 6;
                for (int r = 0; r < 120; r++) {
                    for (int c = 0; c < 160; c++) {
                        Cell cell = map.getMap()[r][c];
                        Color color = Color.WHITE;
                        switch (cell.getCellType()) {
                            case 0: color = Color.BLACK; break;
                            case 1: color = Color.WHITE; break;
                            case 2: color = new Color(200, 200, 200); break;
                            case 3: color = new Color(173, 216, 230); break;
                            case 4: color = new Color(100, 149, 237); break;
                        }
                        g2d.setColor(color);
                        g2d.fillRect(c * cellSize, r * cellSize, cellSize, cellSize);
                    }
                }

                if (currentPath != null) {
                    g2d.setColor(Color.RED);
                    for (Cell c : currentPath) {
                        int x = c.getY() * cellSize + (cellSize - 8) / 2;
                        int y = c.getX() * cellSize + (cellSize - 8) / 2;
                        g2d.fillRect(x, y, 8, 8);
                    }
                }

                if (startCell != null) {
                    g2d.setColor(Color.GREEN);
                    int x = startCell.getY() * cellSize + (cellSize - 14) / 2;
                    int y = startCell.getX() * cellSize + (cellSize - 14) / 2;
                    g2d.fillRect(x, y, 14, 14);
                }

                if (goalCell != null) {
                    g2d.setColor(Color.MAGENTA);
                    int x = goalCell.getY() * cellSize + (cellSize - 14) / 2;
                    int y = goalCell.getX() * cellSize + (cellSize - 14) / 2;
                    g2d.fillRect(x, y, 14, 14);
                }
            }
        };
        gridPanel.setPreferredSize(new Dimension(960, 720));
        add(gridPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout());
        JLabel legend = new JLabel("Black: Blocked | White: Normal | Grey: Hard | Light Blue: Highway | Dark Blue: Hard Highway | Red: Path | Green: Start | Magenta: Goal");
        bottomPanel.add(legend);
        add(bottomPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        
        createNewMapAndRun("A*");
    }

    private void createNewMapAndRun(String algoName) {
        map = Benchmark.newMap();
        startCell = map.getStart();
        goalCell = map.getGoal();
        currentPath = null;
        
        if (!algoCombo.getItemAt(algoCombo.getSelectedIndex()).equals(algoName)) {
            algoCombo.setSelectedItem(algoName);
        }
        runSelectedAlgorithm();
    }

    private void runSelectedAlgorithm() {
        String selected = (String) algoCombo.getSelectedItem();
        int nodesExpanded = 0;
        double pathCost = 0.0;
        ArrayList<Cell> path = null;

        switch (selected) {
            case "Uniform cost":
                UC uc = new UC(map, 0);
                uc.exe();
                path = uc.getPath();
                nodesExpanded = uc.getNodesExpanded();
                pathCost = uc.getPathCost();
                break;
            case "A*":
                AStar a = new AStar(map, 0);
                a.exe();
                path = a.getPath();
                nodesExpanded = a.getNodesExpanded();
                pathCost = a.getPathCost();
                break;
            case "Weighted A* 1.25":
                WAStar w1 = new WAStar(map, 1.25);
                w1.exe();
                path = w1.getPath();
                nodesExpanded = w1.getNodesExpanded();
                pathCost = w1.getPathCost();
                break;
            case "Weighted A* 2":
                WAStar w2 = new WAStar(map, 2.0);
                w2.exe();
                path = w2.getPath();
                nodesExpanded = w2.getNodesExpanded();
                pathCost = w2.getPathCost();
                break;
        }

        currentPath = path;
        statsLabel.setText(String.format("Cost: %.2f | Nodes: %d | Path Length: %d", pathCost, nodesExpanded, path == null ? 0 : path.size()));
        gridPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SearchViewer viewer = new SearchViewer();
            viewer.setVisible(true);
        });
    }
}
