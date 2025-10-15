import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class SudokuGame extends JFrame {
    private static final int SIZE = 9;
    private JTextField[][] cells = new JTextField[SIZE][SIZE];
    private int[][] board = new int[SIZE][SIZE];
    private int[][] solution = new int[SIZE][SIZE];
    private int[][] initial = new int[SIZE][SIZE];

    private JPanel gridPanel;
    private JPanel buttonPanel;
    private JLabel timerLabel;
    private javax.swing.Timer timer;
    private int seconds = 0;
    private int score = 0;

    public SudokuGame(String difficulty) {
        setTitle("Sudoku Game - Java Swing");
        setSize(700, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        gridPanel = new JPanel(new GridLayout(SIZE, SIZE));
        buttonPanel = new JPanel();

        generatePuzzle(difficulty);

        Font font = new Font("SansSerif", Font.BOLD, 20);
        Toolkit toolkit = Toolkit.getDefaultToolkit();

        // Create Sudoku grid
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                JTextField tf = new JTextField();
                tf.setHorizontalAlignment(JTextField.CENTER);
                tf.setFont(font);

                final int r = row;
                final int c = col;

                if (board[row][col] != 0) {
                    tf.setText(String.valueOf(board[row][col]));
                    tf.setEditable(false);
                    tf.setBackground(new Color(200, 200, 200));
                } else {
                    tf.setText("");
                    tf.setBackground(Color.WHITE);
                    tf.addKeyListener(new KeyAdapter() {
                        @Override
                        public void keyReleased(KeyEvent e) {
                            String text = tf.getText().trim();
                            if (text.isEmpty()) {
                                tf.setBackground(Color.WHITE);
                                return;
                            }
                            try {
                                int val = Integer.parseInt(text);
                                if (val < 1 || val > 9) throw new NumberFormatException();

                                if (val != solution[r][c]) {
                                    tf.setBackground(new Color(255, 150, 150));
                                    toolkit.beep(); // wrong input sound
                                } else {
                                    tf.setBackground(new Color(200, 255, 200));
                                    // optional: short correct sound
                                    // toolkit.beep();
                                }
                            } catch (NumberFormatException ex) {
                                tf.setBackground(new Color(255, 200, 200));
                                toolkit.beep();
                            }
                        }

                        @Override
                        public void keyTyped(KeyEvent e) {
                            highlightCells(r, c);
                        }
                    });
                }

                int top = (row % 3 == 0) ? 2 : 1;
                int left = (col % 3 == 0) ? 2 : 1;
                int bottom = (row == SIZE - 1) ? 2 : 1;
                int right = (col == SIZE - 1) ? 2 : 1;
                tf.setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK));

                cells[row][col] = tf;
                gridPanel.add(tf);
            }
        }

        // Timer
        timerLabel = new JLabel("Time: 0s  Score: 0");
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(timerLabel, BorderLayout.NORTH);

        timer = new javax.swing.Timer(1000, e -> {
            seconds++;
            timerLabel.setText("Time: " + seconds + "s  Score: " + score);
        });
        timer.start();

        // Buttons
        JButton solveButton = new JButton("Solve");
        JButton resetButton = new JButton("Reset");
        JButton checkButton = new JButton("Check");
        JButton hintButton = new JButton("Hint");

        solveButton.addActionListener(e -> {
            for (int i = 0; i < SIZE; i++)
                for (int j = 0; j < SIZE; j++)
                    cells[i][j].setText(String.valueOf(solution[i][j]));
        });

        resetButton.addActionListener(e -> resetBoard());

        checkButton.addActionListener(e -> {
            int points = 0;
            boolean complete = true;
            for (int i = 0; i < SIZE; i++) {
                for (int j = 0; j < SIZE; j++) {
                    String text = cells[i][j].getText().trim();
                    if (!text.isEmpty() && Integer.parseInt(text) == solution[i][j]) {
                        points += 1;
                        cells[i][j].setBackground(new Color(200, 255, 200));
                    } else {
                        if (board[i][j] == 0) cells[i][j].setBackground(new Color(255, 150, 150));
                        complete = false;
                    }
                }
            }
            // Time-based score deduction
            int timePenalty = seconds / 5; // 1 point lost per 5 seconds
            score = Math.max(0, points - timePenalty);
            timerLabel.setText("Time: " + seconds + "s  Score: " + score);

            if (complete) {
                JOptionPane.showMessageDialog(this, "Congratulations! Puzzle solved 🎉");
                timer.stop();
            } else {
                JOptionPane.showMessageDialog(this, "Some numbers are wrong. Keep trying!");
            }
        });

        hintButton.addActionListener(e -> {
            boolean found = false;
            for (int i = 0; i < SIZE && !found; i++) {
                for (int j = 0; j < SIZE && !found; j++) {
                    if (cells[i][j].getText().isEmpty()) {
                        cells[i][j].setText(String.valueOf(solution[i][j]));
                        cells[i][j].setBackground(new Color(200, 255, 200));
                        score -= 2;
                        if (score < 0) score = 0;
                        timerLabel.setText("Time: " + seconds + "s  Score: " + score);
                        found = true;
                    }
                }
            }
            if (!found) {
                JOptionPane.showMessageDialog(this, "No empty cells left for hint!");
            }
        });

        buttonPanel.add(solveButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(checkButton);
        buttonPanel.add(hintButton);

        add(gridPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void highlightCells(int row, int col) {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++) {
                if ((r == row || c == col) || (r / 3 == row / 3 && c / 3 == col / 3)) {
                    if (cells[r][c].isEditable())
                        cells[r][c].setBackground(new Color(220, 220, 255));
                } else {
                    if (board[r][c] == 0) cells[r][c].setBackground(Color.WHITE);
                    else cells[r][c].setBackground(new Color(200, 200, 200));
                }
            }
    }

    private void resetBoard() {
        seconds = 0;
        score = 0;
        timerLabel.setText("Time: 0s  Score: 0");
        for (int i = 0; i < SIZE; i++)
            for (int j = 0; j < SIZE; j++) {
                board[i][j] = initial[i][j];
                if (board[i][j] == 0) {
                    cells[i][j].setText("");
                    cells[i][j].setEditable(true);
                    cells[i][j].setBackground(Color.WHITE);
                } else {
                    cells[i][j].setText(String.valueOf(board[i][j]));
                    cells[i][j].setEditable(false);
                    cells[i][j].setBackground(new Color(200, 200, 200));
                }
            }
    }

    private void generatePuzzle(String difficulty) {
        int[][] full = new int[SIZE][SIZE];
        fillBoard(full);

        // Copy solution
        for (int i = 0; i < SIZE; i++)
            System.arraycopy(full[i], 0, solution[i], 0, SIZE);

        int blanks;
        switch (difficulty.toLowerCase()) {
            case "easy": blanks = 30; break;
            case "medium": blanks = 40; break;
            case "hard": blanks = 50; break;
            default: blanks = 40; break;
        }

        Random rand = new Random();
        for (int i = 0; i < SIZE; i++)
            System.arraycopy(full[i], 0, board[i], 0, SIZE);

        int removed = 0;
        while (removed < blanks) {
            int r = rand.nextInt(9);
            int c = rand.nextInt(9);
            if (board[r][c] != 0) {
                board[r][c] = 0;
                removed++;
            }
        }

        for (int i = 0; i < SIZE; i++)
            System.arraycopy(board[i], 0, initial[i], 0, SIZE);
    }

    private boolean fillBoard(int[][] b) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (b[row][col] == 0) {
                    java.util.List<Integer> nums = new java.util.ArrayList<>();
                    for (int n = 1; n <= 9; n++) nums.add(n);
                    java.util.Collections.shuffle(nums);
                    for (int num : nums) {
                        if (isSafe(b, row, col, num)) {
                            b[row][col] = num;
                            if (fillBoard(b)) return true;
                            b[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isSafe(int[][] b, int row, int col, int num) {
        for (int i = 0; i < SIZE; i++)
            if (b[row][i] == num || b[i][col] == num) return false;

        int startRow = row - row % 3;
        int startCol = col - col % 3;

        for (int r = startRow; r < startRow + 3; r++)
            for (int c = startCol; c < startCol + 3; c++)
                if (b[r][c] == num) return false;

        return true;
    }

    public static void main(String[] args) {
        String[] options = {"Easy", "Medium", "Hard"};
        String difficulty = (String) JOptionPane.showInputDialog(null, "Select difficulty:",
                "Sudoku Difficulty", JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        final String difficultyFinal = (difficulty == null) ? "Medium" : difficulty;

        SwingUtilities.invokeLater(() -> {
            SudokuGame game = new SudokuGame(difficultyFinal);
            game.setVisible(true);
        });
    }
}
