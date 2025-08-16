import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MazeSolverFrontend extends JPanel {
    private static final int CELL_SIZE = 80;
    private static final int DELAY = 300; // milliseconds between steps

    private int[][] maze;
    private List<int[]> solution;
    private int[] start, end;
    private int stepIndex = 0;

    public MazeSolverFrontend(int[][] maze, List<int[]> solution, int[] start, int[] end) {
        this.maze = maze;
        this.solution = solution;
        this.start = start;
        this.end = end;
        setPreferredSize(new Dimension(maze[0].length * CELL_SIZE, maze.length * CELL_SIZE));

        if (solution != null && !solution.isEmpty()) {
            Timer timer = new Timer(DELAY, e -> {
                if (stepIndex < solution.size()) {
                    stepIndex++;
                    repaint();
                } else {
                    ((Timer) e.getSource()).stop(); // stop animation when done
                }
            });
            timer.start();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw maze grid
        for (int row = 0; row < maze.length; row++) {
            for (int col = 0; col < maze[row].length; col++) {
                if (maze[row][col] == 1) {
                    g.setColor(Color.DARK_GRAY); // Walls
                } else {
                    g.setColor(Color.WHITE); // Open path
                }
                g.fillRect(col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                g.setColor(Color.BLACK);
                g.drawRect(col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }

        // Animate path
        if (solution != null) {
            g.setColor(Color.CYAN);
            for (int i = 0; i < stepIndex; i++) {
                int[] cell = solution.get(i);
                int col = cell[1];
                int row = cell[0];
                g.fillRect(col * CELL_SIZE, row * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }

        // Start cell
        g.setColor(Color.GREEN);
        g.fillRect(start[1] * CELL_SIZE, start[0] * CELL_SIZE, CELL_SIZE, CELL_SIZE);

        // End cell
        g.setColor(Color.RED);
        g.fillRect(end[1] * CELL_SIZE, end[0] * CELL_SIZE, CELL_SIZE, CELL_SIZE);
    }

    public static void main(String[] args) {
        int[][] maze = {
                {0, 1, 0, 1, 1},
                {0, 1, 0, 0, 0},
                {0, 0, 0, 1, 0},
                {1, 0, 0, 1, 0},
                {0, 1, 0, 1, 0},
        };

        while (true) {
            try {
                int startRow = Integer.parseInt(JOptionPane.showInputDialog("Enter start row (0-4):"));
                int startCol = Integer.parseInt(JOptionPane.showInputDialog("Enter start column (0-4):"));
                int endRow = Integer.parseInt(JOptionPane.showInputDialog("Enter end row (0-4):"));
                int endCol = Integer.parseInt(JOptionPane.showInputDialog("Enter end column (0-4):"));

                int[] start = {startRow, startCol};
                int[] end = {endRow, endCol};

                // Choose solver (DFS or BFS)
                String[] options = {"DFS (Any Path)", "BFS (Shortest Path)"};
                int choice = JOptionPane.showOptionDialog(null, "Choose solving method:",
                        "Maze Solver", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                        null, options, options[0]);

                List<int[]> solution = (choice == 1)
                        ? MazeSolver.solveMazeBFS(maze, start, end)
                        : MazeSolver.solveMazeDFS(maze, start, end);

                SwingUtilities.invokeLater(() -> {
                    JFrame frame = new JFrame("Maze Solver");
                    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    frame.add(new MazeSolverFrontend(maze, solution, start, end));

                    JButton restartBtn = new JButton("Solve Again");
                    restartBtn.addActionListener(e -> {
                        frame.dispose();
                        main(args); // Restart
                    });
                    frame.add(restartBtn, BorderLayout.SOUTH);

                    frame.pack();
                    frame.setVisible(true);
                });

                break;
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Invalid input! Please enter valid row/col numbers.");
            }
        }
    }
}
