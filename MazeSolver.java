import java.util.*;

public class MazeSolver {

    static class Node implements Comparable<Node> {
        int row, col;
        int gCost; // cost from start
        int hCost; // heuristic cost to goal
        Node parent;

        Node(int row, int col, int gCost, int hCost, Node parent) {
            this.row = row;
            this.col = col;
            this.gCost = gCost;
            this.hCost = hCost;
            this.parent = parent;
        }

        int fCost() {
            return gCost + hCost;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.fCost(), other.fCost());
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof Node))
                return false;
            Node other = (Node) obj;
            return this.row == other.row && this.col == other.col;
        }

        @Override
        public int hashCode() {
            return Objects.hash(row, col);
        }
    }

    static final int[][] DIRECTIONS = {
            { 0, 1 }, // Right
            { 1, 0 }, // Down
            { 0, -1 }, // Left
            { -1, 0 } // Up
    };

    public static void main(String[] args) {

        char[][] maze = {
                { 'S', '.', '.', '.', '#' },
                { '.', '#', '#', '.', '#' },
                { '.', '.', '.', '.', '.' },
                { '#', '.', '#', '#', '.' },
                { '.', '.', '.', '#', 'G' }
        };

        System.out.println("Original Maze:");
        printMaze(maze);

        List<Node> path = aStarSearch(maze);

        if (path == null) {
            System.out.println("\nNo path found from Start to Goal.");
        } else {
            for (Node node : path) {
                if (maze[node.row][node.col] == '.') {
                    maze[node.row][node.col] = '*';
                }
            }

            System.out.println("\nSolved Maze (Shortest Path Marked with '*'):");
            printMaze(maze);

            System.out.println("\nPath Length: " + (path.size() - 1));
        }
    }

    public static List<Node> aStarSearch(char[][] maze) {

        int rows = maze.length;
        int cols = maze[0].length;

        Node start = null, goal = null;

        // Find start and goal
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (maze[i][j] == 'S')
                    start = new Node(i, j, 0, 0, null);
                if (maze[i][j] == 'G')
                    goal = new Node(i, j, 0, 0, null);
            }
        }

        if (start == null || goal == null)
            return null;

        PriorityQueue<Node> openSet = new PriorityQueue<>();
        Set<Node> closedSet = new HashSet<>();

        start.hCost = heuristic(start, goal);
        openSet.add(start);

        while (!openSet.isEmpty()) {

            Node current = openSet.poll();

            if (current.row == goal.row && current.col == goal.col) {
                return reconstructPath(current);
            }

            closedSet.add(current);

            for (int[] dir : DIRECTIONS) {

                int newRow = current.row + dir[0];
                int newCol = current.col + dir[1];

                if (isValid(maze, newRow, newCol)) {

                    Node neighbor = new Node(newRow, newCol,
                            current.gCost + 1,
                            heuristic(newRow, newCol, goal.row, goal.col),
                            current);

                    if (closedSet.contains(neighbor))
                        continue;

                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    }
                }
            }
        }

        return null; // No path found
    }

    static boolean isValid(char[][] maze, int row, int col) {
        return row >= 0 && col >= 0 &&
                row < maze.length &&
                col < maze[0].length &&
                maze[row][col] != '#';
    }

    static int heuristic(Node a, Node b) {
        return Math.abs(a.row - b.row) + Math.abs(a.col - b.col);
    }

    static int heuristic(int r1, int c1, int r2, int c2) {
        return Math.abs(r1 - r2) + Math.abs(c1 - c2);
    }

    static List<Node> reconstructPath(Node goal) {
        List<Node> path = new ArrayList<>();
        Node current = goal;

        while (current != null) {
            path.add(current);
            current = current.parent;
        }

        Collections.reverse(path);
        return path;
    }

    static void printMaze(char[][] maze) {
        for (char[] row : maze) {
            for (char cell : row) {
                System.out.print(cell + " ");
            }
            System.out.println();
        }
    }
}