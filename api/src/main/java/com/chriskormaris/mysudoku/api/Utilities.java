package com.chriskormaris.mysudoku.api;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Utilities {

	public static List<Integer> getRandomPermutation(int start, int end) {
		List<Integer> randomPermutation = new ArrayList<>();
		for (int i = start; i < end; i++) {
			randomPermutation.add(i);
		}
		Collections.shuffle(randomPermutation);
		return randomPermutation;
	}

	public static boolean contains(int[][] array, int num) {
		for (int[] row : array) {
			for (int value : row) {
				if (value == num) {
					return true;
				}
			}
		}
		return false;
	}

	public static double findEuclideanDistance(RowCol rowCol1, RowCol rowCol2) {
		int row1 = rowCol1.getRow();
		int column1 = rowCol1.getColumn();

		int row2 = rowCol2.getRow();
		int column2 = rowCol2.getColumn();

		return Math.sqrt(Math.pow(row1 - row2, 2) + Math.pow(column1 - column2, 2));
	}

	public static int[][] copy2dArray(int[][] array) {
		int[][] copy = new int[array.length][array[0].length];
		for (int i = 0; i < array.length; i++) {
			copy[i] = array[i].clone();
		}
		return copy;
	}

	public static RowCol getRowColByIndex(int index, int numRowsAndColumns) {
		int row = index / numRowsAndColumns;
		int column = index % numRowsAndColumns;
		return new RowCol(row, column);
	}

	public static int getIndexByRowCol(RowCol rowCol, int numRowsAndColumns) {
		int row = rowCol.getRow();
		int column = rowCol.getColumn();
		return row * numRowsAndColumns + column;
	}

}
