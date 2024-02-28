package com.chriskormaris.mysudoku.gui.util;

import com.chriskormaris.mysudoku.gui.enumeration.GuiStyle;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class GameParameters {

	private GuiStyle guiStyle;

	private boolean enableSounds;

	private int emptySquares;

	private boolean enableTimeLimit;

	private int timeLimitSeconds;

	// Default constructor
	public GameParameters() {
		/* Default values */
		this.guiStyle = GuiStyle.CROSS_PLATFORM;
		// this.guiStyle = GuiStyle.NIMBUS_STYLE;

		this.enableSounds = true;

		this.emptySquares = GuiConstants.DEFAULT_EMPTY_SQUARES;

		this.enableTimeLimit = false;

		this.timeLimitSeconds = GuiConstants.DEFAULT_TIME_LIMIT_SECONDS;
	}

	// Copy constructor
	public GameParameters(GameParameters otherGameParameters) {
		this.guiStyle = otherGameParameters.guiStyle;
		this.enableSounds = otherGameParameters.enableSounds;
		this.emptySquares = otherGameParameters.emptySquares;
		this.enableTimeLimit = otherGameParameters.enableTimeLimit;
		this.timeLimitSeconds = otherGameParameters.timeLimitSeconds;
	}

}
