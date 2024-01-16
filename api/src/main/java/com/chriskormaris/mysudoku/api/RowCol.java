package com.chriskormaris.mysudoku.api;


import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class RowCol {

	private final int row;
	private final int column;

}
