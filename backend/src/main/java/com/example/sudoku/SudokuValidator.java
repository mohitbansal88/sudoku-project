package com.example.sudoku;

public class SudokuValidator {

    // Mocked Sudoku grid (0 = empty)
    //private static int[][] grid = new int[9][9];
    private static int[][] grid = {
            {5,3,0,0,7,0,0,0,0},
            {6,0,0,1,9,5,0,0,0},
            {0,9,8,0,0,0,0,6,0},
            {8,0,0,0,6,0,0,0,3},
            {4,0,0,8,0,3,0,0,1},
            {7,0,0,0,2,0,0,0,6},
            {0,6,0,0,0,0,2,8,0},
            {0,0,0,4,1,9,0,0,5},
            {0,0,0,0,8,0,0,7,9}
    };
    public static boolean isValidMove(int row, int col, int value) {
        // Check row

        if(value<1 || value>9) return false; // Value must be between 1 and 9

        for (int c = 0; c < 9; c++) {
            if (grid[row][c] == value) return false;
        }

        // Check column
        for (int r = 0; r < 9; r++) {
            if (grid[r][col] == value) return false;
        }

        // Check 3x3 square
        int startRow = (row / 3) * 3;
        int startCol = (col / 3) * 3;

        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if (grid[r][c] == value) return false;
            }
        }

        // Update the grid if valid
        grid[row][col] = value;
        return true;
    }
}
