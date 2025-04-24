package com.chriskormaris.mysudoku.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SudokuSolverTest {

	@Test
	void testSuccessfulSudokuSolver() {
		int[][] sudokuMatrix = {
				{7, 0, 2, 0, 5, 0, 6, 0, 0},
				{0, 0, 0, 0, 0, 3, 0, 0, 0},
				{1, 0, 0, 0, 0, 9, 5, 0, 0},
				{8, 0, 0, 0, 0, 0, 0, 9, 0},
				{0, 4, 3, 0, 0, 0, 7, 5, 0},
				{0, 9, 0, 0, 0, 0, 0, 0, 8},
				{0, 0, 9, 7, 0, 0, 0, 0, 5},
				{0, 0, 0, 2, 0, 0, 0, 0, 0},
				{0, 0, 7, 0, 4, 0, 2, 0, 3}
		};

		System.out.println(SudokuUtils.getSudokuMatrixAsString(sudokuMatrix));

		assertTrue(SudokuSolver.solveSudokuMatrix(sudokuMatrix), "Solved successfully!");

		System.out.println(SudokuUtils.getSudokuMatrixAsString(sudokuMatrix));
		System.out.println("**********");
	}

	@Test
	void testUnsuccessfulSudokuSolver() {
		int[][] sudokuMatrix = {
				{5, 0, 2, 0, 5, 0, 6, 0, 0},
				{0, 0, 0, 0, 0, 3, 0, 0, 0},
				{1, 0, 0, 0, 0, 9, 5, 0, 0},
				{8, 0, 0, 0, 0, 0, 0, 9, 0},
				{0, 4, 3, 0, 0, 0, 7, 5, 0},
				{0, 9, 0, 0, 0, 0, 0, 0, 8},
				{0, 0, 9, 7, 0, 0, 0, 0, 5},
				{0, 0, 0, 2, 0, 0, 0, 0, 0},
				{0, 0, 7, 0, 4, 0, 2, 0, 3}
		};

		System.out.println(SudokuUtils.getSudokuMatrixAsString(sudokuMatrix));

		assertFalse(SudokuSolver.solveSudokuMatrix(sudokuMatrix), "Unsolvable matrix!");

		System.out.println("**********");
	}

}
