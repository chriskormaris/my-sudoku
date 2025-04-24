package com.chriskormaris.mysudoku.api;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Set;

import static com.chriskormaris.mysudoku.api.Constants.GRID_SIZE;

// Taken from this video: https://www.youtube.com/watch?v=mcXc8Mva2bA
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class SudokuSolver {

	public static boolean solveSudokuMatrix(int[][] sudokuMatrix) {
		List<Integer> randomPermutation = Utilities.getRandomPermutation(1, GRID_SIZE + 1);
		for (int i = 0; i < Constants.GRID_SIZE; i++) {
			for (int j = 0; j < Constants.GRID_SIZE; j++) {
				if (sudokuMatrix[i][j] == 0) {
					Set<Integer> numbersToAvoid = SudokuUtils.findNumbersToAvoid(sudokuMatrix, new RowCol(i, j));
					for (int numberToTry : randomPermutation) {
						boolean isValidPlacement = !numbersToAvoid.contains(numberToTry);
						if (isValidPlacement) {
							sudokuMatrix[i][j] = numberToTry;

							if (solveSudokuMatrix(sudokuMatrix)) {
								return true;
							} else {
								sudokuMatrix[i][j] = 0;
							}
						}
					}
					return false;
				}
			}
		}
		return true;
	}

}
