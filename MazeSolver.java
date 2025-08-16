import java.util.*;

public class MazeSolver {
    private static int[][] maze;
    private static int rows, cols;
    private static int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // DFS (Any valid path)
    public static List<int[]> solveMazeDFS(int[][] inputMaze, int[] start, int[] end) {
        maze = inputMaze;
        rows = maze.length;
        cols = maze[0].length;

        List<int[]> path = new ArrayList<>();
        boolean[][] visited = new boolean[rows][cols];

        if (dfs(start[0], start[1], end[0], end[1], visited, path)) {
            return path;
        }
        return new ArrayList<>(); // empty path
    }

    private static boolean dfs(int row, int col, int endRow, int endCol, boolean[][] visited, List<int[]> path) {
        if (row < 0 || row >= rows || col < 0 || col >= cols || maze[row][col] == 1 || visited[row][col]) {
            return false;
        }

        visited[row][col] = true;
        path.add(new int[]{row, col});

        if (row == endRow && col == endCol) {
            return true;
        }

        for (int[] direction : directions) {
            int newRow = row + direction[0];
            int newCol = col + direction[1];

            if (dfs(newRow, newCol, endRow, endCol, visited, path)) {
                return true;
            }
        }

        path.remove(path.size() - 1);
        return false;
    }

    // BFS (Shortest Path)
    public static List<int[]> solveMazeBFS(int[][] inputMaze, int[] start, int[] end) {
        maze = inputMaze;
        rows = maze.length;
        cols = maze[0].length;

        boolean[][] visited = new boolean[rows][cols];
        int[][] parent = new int[rows * cols][2]; // track path

        Queue<int[]> queue = new LinkedList<>();
        queue.add(start);
        visited[start[0]][start[1]] = true;

        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            int row = cell[0], col = cell[1];

            if (row == end[0] && col == end[1]) {
                return reconstructPath(parent, start, end);
            }

            for (int[] dir : directions) {
                int newRow = row + dir[0];
                int newCol = col + dir[1];

                if (isValid(newRow, newCol, visited)) {
                    queue.add(new int[]{newRow, newCol});
                    visited[newRow][newCol] = true;
                    parent[newRow * cols + newCol] = new int[]{row, col};
                }
            }
        }
        return new ArrayList<>();
    }

    private static boolean isValid(int row, int col, boolean[][] visited) {
        return row >= 0 && row < rows && col >= 0 && col < cols && maze[row][col] == 0 && !visited[row][col];
    }

    private static List<int[]> reconstructPath(int[][] parent, int[] start, int[] end) {
        List<int[]> path = new ArrayList<>();
        int[] curr = end;

        while (!(curr[0] == start[0] && curr[1] == start[1])) {
            path.add(curr);
            curr = parent[curr[0] * cols + curr[1]];
        }
        path.add(start);
        Collections.reverse(path);
        return path;
    }
}
