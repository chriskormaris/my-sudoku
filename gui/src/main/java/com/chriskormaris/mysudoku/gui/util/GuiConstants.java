package com.chriskormaris.mysudoku.gui.util;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.awt.*;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class GuiConstants {

	public static final String TITLE = "My Sudoku Game";

	public static final String VERSION = "1.0.3";

	public static final int SQUARE_PIXEL_SIZE = 64;

	public static final Color CYAN_COLOR = new Color(178, 255, 255);

	public static final int DEFAULT_EMPTY_SQUARES = 40;

	public static final int DEFAULT_TIME_LIMIT_SECONDS = 600;

	public static final String WIN_MESSAGE = "Congratulations! You win! Start a new game?";
	public static final String OUT_OF_TIME_MESSAGE = "You lose! You are out of time! Start a new game?";

	public static final String NUMBERS_PATH = "numbers/";

	public static final String ICON_PATH = "icon.png";

	public static final String ONE_IMG = "number_1.png";
	public static final String TWO_IMG = "number_2.png";
	public static final String THREE_IMG = "number_3.png";
	public static final String FOUR_IMG = "number_4.png";
	public static final String FIVE_IMG = "number_5.png";
	public static final String SIX_IMG = "number_6.png";
	public static final String SEVEN_IMG = "number_7.png";
	public static final String EIGHT_IMG = "number_8.png";
	public static final String NINE_IMG = "number_9.png";

	public static final String RULES = "<html>The rules for sudoku are simple.<br>" +
			"A 9x9 square must be filled in with numbers from 1-9<br>" +
			"with no repeated numbers in each line, horizontally or vertically.<br>" +
			"To challenge you more, there are 3x3 squares marked out in the grid,<br>" +
			"and each of these squares can't have any repeat numbers either.<br><br>" +
			"Click on an empty square and input a number from 1-9.<br>" +
			"Press \"delete\" to empty a square.<br>" +
			"Black are the given puzzle numbers.<br>" +
			"<font color=\"red\">Red</font> are the potentially wrong numbers.<br>" +
			"<font color=\"green\">Green</font> are the definitely correct numbers.<br>" +
			"<font color=\"blue\">Blue</font> are the potentially correct numbers.<br></html>";

}
