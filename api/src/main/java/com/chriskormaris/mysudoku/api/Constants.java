package com.chriskormaris.mysudoku.api;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Constants {

	public static final int NUM_ROWS_AND_COLUMNS = 9;

	private static final RowCol BLOCK_CENTER_1 = new RowCol(1, 1);
	private static final RowCol BLOCK_CENTER_2 = new RowCol(4, 1);
	private static final RowCol BLOCK_CENTER_3 = new RowCol(7, 1);
	private static final RowCol BLOCK_CENTER_4 = new RowCol(1, 4);
	private static final RowCol BLOCK_CENTER_5 = new RowCol(4, 4);
	private static final RowCol BLOCK_CENTER_6 = new RowCol(7, 4);
	private static final RowCol BLOCK_CENTER_7 = new RowCol(1, 7);
	private static final RowCol BLOCK_CENTER_8 = new RowCol(4, 7);
	private static final RowCol BLOCK_CENTER_9 = new RowCol(7, 7);

	public static final RowCol[] BLOCK_CENTERS = new RowCol[]{
			BLOCK_CENTER_1, BLOCK_CENTER_2, BLOCK_CENTER_3,
			BLOCK_CENTER_4, BLOCK_CENTER_5, BLOCK_CENTER_6,
			BLOCK_CENTER_7, BLOCK_CENTER_8, BLOCK_CENTER_9
	};

}
