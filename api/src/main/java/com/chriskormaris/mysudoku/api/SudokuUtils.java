package com.chriskormaris.mysudoku.api;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.chriskormaris.mysudoku.api.Constants.NUM_ROWS_AND_COLUMNS;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class SudokuUtils {


	public static int[][] createRandomSudokuSolution() {
		int[][] sudokuSolution = new int[NUM_ROWS_AND_COLUMNS][NUM_ROWS_AND_COLUMNS];

		List<Integer> randomPermutation = Utilities.getRandomPermutation(1, NUM_ROWS_AND_COLUMNS + 1);
		for (int j = 0; j < NUM_ROWS_AND_COLUMNS; j++) {
			sudokuSolution[0][j] = randomPermutation.get(j);
		}

		for (int i = 1; i < NUM_ROWS_AND_COLUMNS; i++) {
			int j = 0;
			int innerLoopCount = 0;  // used to avoid endless loop
			while (j < NUM_ROWS_AND_COLUMNS) {
				RowCol rowCol = new RowCol(i, j);
				Set<Integer> numbersToAvoid = findNumbersToAvoid(sudokuSolution, rowCol);

				sudokuSolution[i][j] = generateMissingNumber(numbersToAvoid);

				if (sudokuSolution[i][j] == 0 && innerLoopCount < 1_000) {
					j = 0;
				} else {
					j++;
				}

				innerLoopCount++;
			}
		}

		if (Utilities.contains(sudokuSolution, 0)) {
			sudokuSolution = createRandomSudokuSolution();
		}

		return sudokuSolution;
	}

	public static Set<Integer> findNumbersToAvoid(int[][] sudokuMatrix, RowCol rowCol) {
		int row = rowCol.getRow();
		int column = rowCol.getColumn();

		Set<Integer> sameRowDigits = new HashSet<>();
		for (int j = 0; j < column; j++) {
			sameRowDigits.add(sudokuMatrix[row][j]);
		}
		for (int j = column + 1; j < NUM_ROWS_AND_COLUMNS; j++) {
			sameRowDigits.add(sudokuMatrix[row][j]);
		}

		Set<Integer> sameColumnDigits = new HashSet<>();
		for (int i = 0; i < row; i++) {
			sameColumnDigits.add(sudokuMatrix[i][column]);
		}
		for (int i = row + 1; i < NUM_ROWS_AND_COLUMNS; i++) {
			sameColumnDigits.add(sudokuMatrix[i][column]);
		}

		Set<Integer> sameBlockDigits = findBlockDigits(sudokuMatrix, rowCol);

		Set<Integer> numbersToAvoid = new HashSet<>();
		numbersToAvoid.addAll(sameRowDigits);
		numbersToAvoid.addAll(sameColumnDigits);
		numbersToAvoid.addAll(sameBlockDigits);

		numbersToAvoid.remove(0);

		return numbersToAvoid;
	}

	private static Set<Integer> findBlockDigits(int[][] sudokuMatrix, RowCol rowCol) {
		int row = rowCol.getRow();
		int column = rowCol.getColumn();
		RowCol center = findGridCenter(rowCol).getRowCol();
		Set<Integer> gridNumbers = new HashSet<>();

		for (int i = center.getRow() - 1; i < center.getRow() + 2; i++) {
			for (int j = center.getColumn() - 1; j < center.getColumn() + 2; j++) {
				if (i != row && j != column) {
					gridNumbers.add(sudokuMatrix[i][j]);
				}
			}
		}

		return gridNumbers;
	}

	public static RowColIndex findGridCenter(RowCol rowCol) {
		double minDistance = 1_000_000;
		int minDistanceIndex = 0;
		for (int i = 0; i < Constants.BLOCK_CENTERS.length; i++) {
			double distance = Utilities.findEuclideanDistance(rowCol, Constants.BLOCK_CENTERS[i]);
			if (distance < minDistance) {
				minDistance = distance;
				minDistanceIndex = i;

				// The distance from the closest center will never be larger than sqrt(2)
				if (minDistance <= Math.sqrt(2) + 1e-6) {
					break;
				}
			}
		}

		return new RowColIndex(Constants.BLOCK_CENTERS[minDistanceIndex], minDistanceIndex);
	}

	private static int generateMissingNumber(Set<Integer> numbersToAvoid) {
		List<Integer> randomPermutation = Utilities.getRandomPermutation(1, 10);
		for (int i : randomPermutation) {
			if (!numbersToAvoid.contains(i)) {
				return i;
			}
		}
		return 0;
	}

	public static String getSudokuMatrixAsString(int[][] sudokuMatrix) {
		StringBuilder output = new StringBuilder();
		output.append("    0 1 2   3 4 5   6 7 8  ").append("\n");
		output.append("  | - - - | - - - | - - - |").append("\n");
		for (int i = 0; i < NUM_ROWS_AND_COLUMNS; i++) {
			output.append(i).append(" ");
			for (int j = 0; j < NUM_ROWS_AND_COLUMNS; j++) {
				if (j % 3 == 0) {
					output.append("| ");
				}
				output.append(sudokuMatrix[i][j] != 0 ? sudokuMatrix[i][j] : "*").append(" ");
			}
			output.append("|").append("\n");
			if ((i + 1) % 3 == 0) {
				output.append("  | - - - | - - - | - - - |").append("\n");
			}
		}
		return output.toString();
	}

	public static String getColoredSudokuMatrixAsString(int[][] sudokuMatrix, int[][] sudokuPuzzle) {
		StringBuilder output = new StringBuilder();
		output.append("    0 1 2   3 4 5   6 7 8  ").append("\n");
		output.append("  | - - - | - - - | - - - |").append("\n");
		for (int i = 0; i < NUM_ROWS_AND_COLUMNS; i++) {
			output.append(i).append(" ");
			for (int j = 0; j < NUM_ROWS_AND_COLUMNS; j++) {
				int element = sudokuMatrix[i][j];
				if (j % 3 == 0) {
					output.append("| ");
				}
				if (sudokuPuzzle[i][j] == 0) {
					if (element == 0) {
						output.append(BColors.BOLD).append(BColors.WARNING).append("*").append(BColors.ENDC).append(" ");
					} else {
						RowCol rowCol = new RowCol(i, j);
						Set<Integer> matrixNumbersToAvoid = findNumbersToAvoid(sudokuMatrix, rowCol);
						Set<Integer> puzzleNumbersToAvoid = findNumbersToAvoid(sudokuPuzzle, rowCol);
						if (matrixNumbersToAvoid.contains(element)) {
							output.append(BColors.BOLD).append(BColors.FAIL).append(element).append(BColors.ENDC).append(" ");
						} else {
							if (puzzleNumbersToAvoid.size() == NUM_ROWS_AND_COLUMNS - 1) {
								output.append(BColors.BOLD).append(BColors.OKGREEN).append(element).append(BColors.ENDC).append(" ");
							} else {
								output.append(BColors.BOLD).append(BColors.OKBLUE).append(element).append(BColors.ENDC).append(" ");
							}
						}
					}
				} else {
					output.append(BColors.BOLD).append(element).append(BColors.ENDC).append(" ");
				}
			}
			output.append("|").append("\n");
			if ((i + 1) % 3 == 0) {
				output.append("  | - - - | - - - | - - - |").append("\n");
			}
		}
		return output.toString();
	}

	public static int[][] createSudokuPuzzle(int[][] sudokuSolution, int n) {
		int[][] sudokuPuzzle = Utilities.copy2dArray(sudokuSolution);
		List<Integer> randomPermutation = Utilities.getRandomPermutation(
				0,
				NUM_ROWS_AND_COLUMNS * NUM_ROWS_AND_COLUMNS
		);
		for (int i = 0; i < n; i++) {
			int index = randomPermutation.get(i);
			RowCol rowCol = Utilities.getRowColByIndex(index, NUM_ROWS_AND_COLUMNS);
			int row = rowCol.getRow();
			int column = rowCol.getColumn();
			sudokuPuzzle[row][column] = 0;
		}
		return sudokuPuzzle;
	}

	public static boolean checkForWin(int[][] sudokuMatrix) {
		boolean win = false;
		if (!Utilities.contains(sudokuMatrix, 0)) {
			win = true;
			for (int i = 0; i < NUM_ROWS_AND_COLUMNS; i++) {
				for (int j = 0; j < NUM_ROWS_AND_COLUMNS; j++) {
					Set<Integer> numbersToAvoid = findNumbersToAvoid(sudokuMatrix, new RowCol(i, j));
					if (numbersToAvoid.size() == NUM_ROWS_AND_COLUMNS) {
						return false;
					}
				}
			}
		}
		return win;
	}

	public static void writeSudokuMatrixToFile(int[][] sudokuMatrix) {
		try {
			StringBuilder builder = new StringBuilder();
			for (int i = 0; i < sudokuMatrix.length; i++) {
				for (int j = 0; j < sudokuMatrix[i].length; j++) {
					builder.append(sudokuMatrix[i][j]);
					if (j < sudokuMatrix.length - 1) {
						builder.append(" ");
					}
				}
				builder.append("\n");
			}

			File outputDir = new File("output");
			if (!outputDir.exists()) {
				outputDir.mkdirs();
			}
			BufferedWriter bw = new BufferedWriter(new FileWriter("output/sudoku_solution.txt"));
			bw.write(builder.toString());
			bw.close();
		} catch (IOException ex) {
			throw new RuntimeException(ex);
		}
	}

}
