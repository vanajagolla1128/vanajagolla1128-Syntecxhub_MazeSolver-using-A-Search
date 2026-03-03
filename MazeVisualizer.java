import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.*;
import javax.swing.*;

public class MazeVisualizer extends JPanel {

    static class Node implements Comparable<Node> {
        int row, col;
        int g = Integer.MAX_VALUE;
        int h;
        Node parent;

        Node(int r, int c) {
            row = r;
            col = c;
        }

        int f() { return g + h; }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.f(), other.f());
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Node)) return false;
            Node n = (Node) o;
            return row == n.row && col == n.col;
        }

        @Override
        public int hashCode() {
            return Objects.hash(row, col);
        }
    }

    static final int ROWS = 10;
    static final int COLS = 10;
    static final int CELL_SIZE = 50;

    char[][] mazeTemplate = {
            {'S','.','.','.','#','.','.','.','.','.'},
            {'.','#','#','.','#','.','#','#','#','.'},
            {'.','.','.','.','.','.','.','.','#','.'},
            {'#','.','#','#','#','#','.','.','#','.'},
            {'.','.','.','.','.','.','.','#','.','.'},
            {'.','#','#','#','#','#','.','#','.','#'},
            {'.','.','.','.','.','.','.','#','.','.'},
            {'.','#','#','#','#','#','.','#','#','.'},
            {'.','.','.','.','.','.','.','.','.','.'},
            {'.','#','#','#','#','#','#','#','.','G'}
    };

    char[][] maze;
    Node[][] grid;
    PriorityQueue<Node> openSet;
    Set<Node> closedSet;
    Node start, goal;
    boolean running = false;
    boolean finished = false;

    public MazeVisualizer() {
        setPreferredSize(new Dimension(COLS * CELL_SIZE, ROWS * CELL_SIZE));
        initialize();
    }

    void initialize() {
        maze = new char[ROWS][COLS];
        for (int i = 0; i < ROWS; i++)
            maze[i] = mazeTemplate[i].clone();

        grid = new Node[ROWS][COLS];
        openSet = new PriorityQueue<>();
        closedSet = new HashSet<>();
        finished = false;
        running = false;

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                grid[i][j] = new Node(i, j);
                if (maze[i][j] == 'S') start = grid[i][j];
                if (maze[i][j] == 'G') goal = grid[i][j];
            }
        }

        start.g = 0;
        start.h = heuristic(start, goal);
        openSet.add(start);

        repaint();
    }

    void startSearch() {
        if (running) return;

        running = true;

        new Thread(() -> {
            aStar();
            running = false;
        }).start();
    }

    void aStar() {
        int[][] directions = {{0,1},{1,0},{0,-1},{-1,0}};

        while (!openSet.isEmpty() && !finished) {

            Node current = openSet.poll();

            if (current.equals(goal)) {
                finished = true;
                repaint();
                return;
            }

            closedSet.add(current);

            for (int[] d : directions) {

                int nr = current.row + d[0];
                int nc = current.col + d[1];

                if (isValid(nr, nc)) {

                    Node neighbor = grid[nr][nc];

                    if (closedSet.contains(neighbor)) continue;

                    int tempG = current.g + 1;

                    if (tempG < neighbor.g) {

                        neighbor.parent = current;
                        neighbor.g = tempG;
                        neighbor.h = heuristic(neighbor, goal);

                        openSet.remove(neighbor);
                        openSet.add(neighbor);
                    }
                }
            }

            repaint();
            sleep(80);
        }
    }

    boolean isValid(int r, int c) {
        return r >= 0 && c >= 0 &&
                r < ROWS && c < COLS &&
                maze[r][c] != '#';
    }

    int heuristic(Node a, Node b) {
        return Math.abs(a.row - b.row) + Math.abs(a.col - b.col);
    }

    void sleep(int ms) {
        try { Thread.sleep(ms); }
        catch (InterruptedException ignored) {}
    }

    boolean isPath(Node node) {
        Node current = goal;
        while (current != null) {
            if (current.equals(node)) return true;
            current = current.parent;
        }
        return false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {

                Node node = grid[i][j];

                if (maze[i][j] == '#') g.setColor(Color.BLACK);
                else if (node.equals(start)) g.setColor(Color.GREEN);
                else if (node.equals(goal)) g.setColor(Color.RED);
                else if (finished && isPath(node)) g.setColor(Color.MAGENTA);
                else if (closedSet.contains(node)) g.setColor(Color.CYAN);
                else if (openSet.contains(node)) g.setColor(Color.YELLOW);
                else g.setColor(Color.WHITE);

                g.fillRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                g.setColor(Color.GRAY);
                g.drawRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
    }

    public static void main(String[] args) {

        JFrame frame = new JFrame("A* Maze Visualizer");
        MazeVisualizer panel = new MazeVisualizer();

        JButton startButton = new JButton("Start");
        JButton resetButton = new JButton("Reset");

        startButton.addActionListener((ActionEvent e) -> panel.startSearch());
        resetButton.addActionListener((ActionEvent e) -> panel.initialize());

        JPanel controlPanel = new JPanel();
        controlPanel.add(startButton);
        controlPanel.add(resetButton);

        frame.setLayout(new BorderLayout());
        frame.add(panel, BorderLayout.CENTER);
        frame.add(controlPanel, BorderLayout.SOUTH);

        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}