
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class MapGenerator extends JPanel {

    private int width = 20;
    private int height = 20;

    private int[][] map;

    private int selectedBlock = 1;

    private boolean border = true;

    private JPanel gridPanel;

    private JButton wallButton;
    private JButton emptyButton;

    private JSpinner widthInput;
    private JSpinner heightInput;

    public MapGenerator() {

        map = new int[height][width];

        setLayout(new BorderLayout());

        JPanel controls = new JPanel();

        widthInput = new JSpinner(
            new SpinnerNumberModel(20, 5, 300, 1)
        );

        heightInput = new JSpinner(
            new SpinnerNumberModel(20, 5, 300, 1)
        );

        JButton resizeButton = new JButton("Resize");
        JButton generateButton = new JButton("Random Maze");
        JButton saveButton = new JButton("Save Map");
        JButton clearButton = new JButton("Clear");

        wallButton = new JButton("Wall (1)");
        emptyButton = new JButton("Empty (0)");

        JCheckBox borderBox = new JCheckBox(
            "Border", true
        );

        controls.add(new JLabel("Width:"));
        controls.add(widthInput);

        controls.add(new JLabel("Height:"));
        controls.add(heightInput);

        controls.add(resizeButton);
        controls.add(wallButton);
        controls.add(emptyButton);

        controls.add(borderBox);
        controls.add(generateButton);
        controls.add(clearButton);
        controls.add(saveButton);

        add(controls, BorderLayout.NORTH);

        gridPanel = new JPanel();

        JScrollPane scrollPane =
            new JScrollPane(gridPanel);

        add(scrollPane, BorderLayout.CENTER);

        resizeButton.addActionListener(e -> resizeMap());

        wallButton.addActionListener(e -> {
            selectedBlock = 1;
        });

        emptyButton.addActionListener(e -> {
            selectedBlock = 0;
        });

        borderBox.addActionListener(e -> {
            border = borderBox.isSelected();
            applyBorder();
            drawMap();
        });

        generateButton.addActionListener(e -> {
            generateMaze();
            drawMap();
        });

        clearButton.addActionListener(e -> {
            map = new int[height][width];
            applyBorder();
            drawMap();
        });

        saveButton.addActionListener(e -> saveMap());

        drawMap();
    }

    // Resize the map while preserving existing blocks
    private void resizeMap() {

        int newWidth = (int) widthInput.getValue();
        int newHeight = (int) heightInput.getValue();

        int[][] newMap =
            new int[newHeight][newWidth];

        for (int y = 0; y < Math.min(height, newHeight); y++) {
            for (int x = 0; x < Math.min(width, newWidth); x++) {
                newMap[y][x] = map[y][x];
            }
        }

        width = newWidth;
        height = newHeight;

        map = newMap;

        applyBorder();
        drawMap();
    }

    // Generate a randomized depth-first maze
    public void generateMaze() {

        map = new int[height][width];

        // Start with all walls
        for (int y = 0; y < height; y++) {
            Arrays.fill(map[y], 1);
        }

        boolean[][] visited =
            new boolean[height][width];

        Stack<Point> stack = new Stack<>();

        stack.push(new Point(1, 1));

        visited[1][1] = true;
        map[1][1] = 0;

        Random random = new Random();

        int[][] directions = {
            {0, -2},
            {2, 0},
            {0, 2},
            {-2, 0}
        };

        while (!stack.isEmpty()) {

            Point current = stack.peek();

            int x = current.x;
            int y = current.y;

            // Shuffle directions
            for (int i = directions.length - 1; i > 0; i--) {

                int j = random.nextInt(i + 1);

                int[] temp = directions[i];
                directions[i] = directions[j];
                directions[j] = temp;
            }

            boolean found = false;

            for (int[] direction : directions) {

                int dx = direction[0];
                int dy = direction[1];

                int nx = x + dx;
                int ny = y + dy;

                if (
                    nx > 0 && nx < width - 1 &&
                    ny > 0 && ny < height - 1 &&
                    !visited[ny][nx]
                ) {

                    // Open wall between cells
                    map[y + dy / 2][x + dx / 2] = 0;

                    // Open next cell
                    map[ny][nx] = 0;

                    visited[ny][nx] = true;

                    stack.push(new Point(nx, ny));

                    found = true;
                    break;
                }
            }

            if (!found) {
                stack.pop();
            }
        }

        applyBorder();
    }

    // Apply the outer wall
    private void applyBorder() {

        if (!border) return;

        for (int x = 0; x < width; x++) {
            map[0][x] = 1;
            map[height - 1][x] = 1;
        }

        for (int y = 0; y < height; y++) {
            map[y][0] = 1;
            map[y][width - 1] = 1;
        }
    }

    // Draw the clickable grid
    private void drawMap() {

        gridPanel.removeAll();

        gridPanel.setLayout(
            new GridLayout(height, width, 1, 1)
        );

        int cellSize = Math.max(
            3,
            Math.min(25, 700 / Math.max(width, height))
        );

        for (int y = 0; y < height; y++) {

            for (int x = 0; x < width; x++) {

                final int mapX = x;
                final int mapY = y;

                JPanel cell = new JPanel();

                cell.setPreferredSize(
                    new Dimension(cellSize, cellSize)
                );

                updateCellColor(cell, x, y);

                cell.setBorder(
                    BorderFactory.createLineBorder(Color.GRAY)
                );

                cell.addMouseListener(new MouseAdapter() {

                    @Override
                    public void mousePressed(MouseEvent e) {

                        if (
                            border &&
                            (mapX == 0 || mapY == 0 ||
                             mapX == width - 1 ||
                             mapY == height - 1)
                        ) {
                            return;
                        }

                        map[mapY][mapX] = selectedBlock;

                        updateCellColor(cell, mapX, mapY);
                    }
                });

                gridPanel.add(cell);
            }
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private void updateCellColor(
        JPanel cell, int x, int y
    ) {

        cell.setBackground(
            map[y][x] == 1
                ? Color.DARK_GRAY
                : Color.WHITE
        );
    }

    // Save the current map
    private void saveMap() {

        String name = JOptionPane.showInputDialog(
            this,
            "Enter a name for your map:"
        );

        if (name == null || name.trim().isEmpty()) {
            return;
        }

        applyBorder();

        AllMaps.saveMap(name.trim(), map);

        JOptionPane.showMessageDialog(
            this,
            "Map saved to AllMaps.java!"
        );
    }

    public int[][] getCurrentMap() {
        return AllMaps.copyMap(map);
    }
}
