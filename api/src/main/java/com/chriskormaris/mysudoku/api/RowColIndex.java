package com.chriskormaris.mysudoku.api;


import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class RowColIndex {

	private final RowCol rowCol;
	private final int index;

}
