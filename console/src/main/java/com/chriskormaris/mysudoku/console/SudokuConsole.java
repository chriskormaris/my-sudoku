package com.chriskormaris.mysudoku.console;

import com.chriskormaris.mysudoku.api.SudokuUtils;
import com.chriskormaris.mysudoku.api.Utilities;

import java.util.Scanner;

import static com.chriskormaris.mysudoku.api.Constants.NUM_ROWS_AND_COLUMNS;

public class SudokuConsole {

	public static void main(String[] args) {
		int[][] sudokuSolution = SudokuUtils.createRandomSudokuSolution();
		SudokuUtils.writeSudokuMatrixToFile(sudokuSolution);

		int[][] sudokuPuzzle = SudokuUtils.createSudokuPuzzle(sudokuSolution, 40);
		int[][] sudokuMatrix = Utilities.copy2dArray(sudokuPuzzle);

		System.out.println("Sudoku Puzzle: ");
		System.out.println(SudokuUtils.getColoredSudokuMatrixAsString(sudokuMatrix, sudokuPuzzle));

		boolean win = false;

		Scanner in = new Scanner(System.in);
		while (!win) {
			String rowText = "Give row (0-8): ";
			System.out.print(rowText);
			int row = in.nextInt();
			while (row < 0 || row > NUM_ROWS_AND_COLUMNS - 1) {
				System.out.print(rowText);
				row = in.nextInt();
			}

			String columnText = "Give column (0-8): ";
			System.out.print(columnText);
			int column = in.nextInt();
			while (column < 0 || column > NUM_ROWS_AND_COLUMNS - 1) {
				System.out.print(columnText);
				column = in.nextInt();
			}

			String numText = "Give number (1-9): ";
			System.out.print(numText);
			int num = in.nextInt();
			while (num < 1 || num > NUM_ROWS_AND_COLUMNS) {
				System.out.print(numText);
				num = in.nextInt();
			}

			if (sudokuPuzzle[row][column] == 0) {
				sudokuMatrix[row][column] = num;
			} else {
				System.out.println("The specified square can't change its number!");
			}

			System.out.println();

			System.out.println("Sudoku Matrix: ");
			System.out.println(SudokuUtils.getColoredSudokuMatrixAsString(sudokuMatrix, sudokuPuzzle));

			win = SudokuUtils.checkForWin(sudokuMatrix);
		}

		System.out.println("Congratulations! You win!");
	}

}
