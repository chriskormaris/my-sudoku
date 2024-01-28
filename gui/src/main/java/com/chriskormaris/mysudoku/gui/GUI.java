package com.chriskormaris.mysudoku.gui;


import com.chriskormaris.mysudoku.api.RowCol;
import com.chriskormaris.mysudoku.api.SudokuUtils;
import com.chriskormaris.mysudoku.api.Utilities;
import com.chriskormaris.mysudoku.gui.enumeration.GuiStyle;
import com.chriskormaris.mysudoku.gui.frame.InputButtonsFrame;
import com.chriskormaris.mysudoku.gui.frame.SettingsFrame;
import com.chriskormaris.mysudoku.gui.util.GameParameters;
import com.chriskormaris.mysudoku.gui.util.GuiConstants;
import com.chriskormaris.mysudoku.gui.util.ResourceLoader;
import com.chriskormaris.mysudoku.gui.util.SoundUtils;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.UIManager.LookAndFeelInfo;
import javax.swing.border.LineBorder;
import javax.swing.plaf.metal.MetalButtonUI;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Set;

import static com.chriskormaris.mysudoku.api.Constants.NUM_ROWS_AND_COLUMNS;


public class GUI extends JFrame {

	Dimension screenSize;

	int width;
	int height;

	public GameParameters gameParameters;
	GameParameters newGameParameters;


	JPanel guiPanel;
	JPanel sudokuPanel;

	JToolBar northTools;
	JToolBar southTools;

	JLabel remainingSecondsLabel;

	// The position (0, 0) of the gameBoardSquares,
	// corresponds to the position (0, 0) of the Sudoku's gameBoard.
	JButton[][] sudokuButtons;

	int[][] sudokuSolution;
	int[][] sudokuPuzzle;
	public int[][] sudokuMatrix;

	int[][] savedSudokuSolution;
	int[][] savedSudokuPuzzle;
	int[][] savedSudokuMatrix;

	boolean buttonsEnabled;
	Timer timer;
	boolean timeUp = false;
	int elapsedSeconds;

	// This variable is used to fix a bug about popping up the gameOver window twice,
	// when winning the game.
	public boolean isGameOver;

	public GUI() {
		this(GuiConstants.TITLE);
	}

	public GUI(String title) {
		super(title);

		screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		height = (int) screenSize.getHeight() - 40;
		width = height + 40;

		gameParameters = new GameParameters();
		newGameParameters = new GameParameters(gameParameters);

		guiPanel = new JPanel();

		northTools = new JToolBar();
		southTools = new JToolBar();

		sudokuSolution = new int[NUM_ROWS_AND_COLUMNS][NUM_ROWS_AND_COLUMNS];
		sudokuPuzzle = new int[NUM_ROWS_AND_COLUMNS][NUM_ROWS_AND_COLUMNS];
		sudokuMatrix = new int[NUM_ROWS_AND_COLUMNS][NUM_ROWS_AND_COLUMNS];

		// Change JDialog style.
		// JDialog.setDefaultLookAndFeelDecorated(true);

		initializeGUI();

		// Set up the main GUI.
		// gui.setBorder(new EmptyBorder(0, 0, 0, 0));
		guiPanel.setLayout(new BoxLayout(guiPanel, BoxLayout.Y_AXIS));

		if (gameParameters.isEnableTimeLimit()) {
			initializeTimer();
		} else {
			if (timer != null) {
				elapsedSeconds = 0;
				timer.stop();
			}
		}

		super.add(guiPanel);
		super.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		super.setLocationByPlatform(true);

		// Ensures the frame is the minimum size it needs to be,
		// in order display the components within it.
		super.pack();

		super.setSize(new Dimension(width, height));

		// Ensures the minimum size is enforced.
		super.setMinimumSize(super.getSize());

		super.setLocation((int) (screenSize.getWidth() - super.getWidth()) / 2, 5);

		super.setResizable(false);

		BufferedImage icon;
		try {
			icon = ImageIO.read(ResourceLoader.load(GuiConstants.ICON_PATH));
			super.setIconImage(icon);
		} catch (IOException ex) {
			throw new RuntimeException(ex);
		}

		super.setIconImage(icon);

		addMenus();

		super.setVisible(true);
	}

	private void addMenus() {
		JMenuBar menuBar = new JMenuBar();

		JMenu fileMenu = new JMenu("File");
		JMenuItem newGameItem = new JMenuItem("New Game");
		JMenuItem exportToGifItem = new JMenuItem("Export to .gif");
		JMenuItem settingsItem = new JMenuItem("Settings");
		JMenuItem saveCheckpointItem = new JMenuItem("Save Checkpoint");
		JMenuItem loadCheckpointItem = new JMenuItem("Load Checkpoint");
		JMenuItem resetPuzzleItem = new JMenuItem("Reset puzzle");
		JMenuItem showSolutionItem = new JMenuItem("Show solution");
		JMenuItem exitItem = new JMenuItem("Exit");

		JMenu helpMenu = new JMenu("Help");
		JMenuItem howToPlayItem = new JMenuItem("How to Play");
		JMenuItem aboutItem = new JMenuItem("About");

		loadCheckpointItem.setEnabled(false);

		newGameItem.addActionListener(e -> startNewGame());

		exportToGifItem.addActionListener(e -> exportToGif());

		settingsItem.addActionListener(e -> {
			SettingsFrame settings = new SettingsFrame(this, newGameParameters);
			settings.setVisible(true);
		});

		saveCheckpointItem.addActionListener(e -> {
			System.out.println("Game saved!");
			savedSudokuSolution = Utilities.copy2dArray(sudokuSolution);
			savedSudokuPuzzle = Utilities.copy2dArray(sudokuPuzzle);
			savedSudokuMatrix = Utilities.copy2dArray(sudokuMatrix);
			loadCheckpointItem.setEnabled(true);
		});

		loadCheckpointItem.addActionListener(e -> {
			if (savedSudokuMatrix != null) {
				System.out.println("Game loaded!");
				startNewGame();
				sudokuSolution = Utilities.copy2dArray(savedSudokuSolution);
				sudokuPuzzle = Utilities.copy2dArray(savedSudokuPuzzle);
				sudokuMatrix = Utilities.copy2dArray(savedSudokuMatrix);

				System.out.println();
				System.out.println(SudokuUtils.getSudokuMatrixAsString(sudokuMatrix));

				redrawSquares();

				elapsedSeconds = 0;
				if (timer != null) {
					timer.restart();
				}
			}
		});

		resetPuzzleItem.addActionListener(e -> {
			sudokuMatrix = Utilities.copy2dArray(sudokuPuzzle);
			redrawSquares();
		});

		showSolutionItem.addActionListener(e -> {
			sudokuMatrix = Utilities.copy2dArray(sudokuSolution);
			redrawSquares();
		});

		exitItem.addActionListener(e -> System.exit(0));

		howToPlayItem.addActionListener(e -> JOptionPane.showMessageDialog(
				this,
				new JLabel(GuiConstants.RULES),
				"How to Play",
				JOptionPane.INFORMATION_MESSAGE
		));

		aboutItem.addActionListener(e -> {
			JLabel label = new JLabel(
					"<html>A traditional Sudoku game.<br>"
							+ "&copy; Created by: Christos Kormaris, Athens 2024<br>"
							+ "Version " + GuiConstants.VERSION + "</html>"
			);

			try {
				BufferedImage bufferedImage = ImageIO.read(ResourceLoader.load(GuiConstants.ICON_PATH));

				Image dImg = bufferedImage.getScaledInstance(
						GuiConstants.SQUARE_PIXEL_SIZE,
						GuiConstants.SQUARE_PIXEL_SIZE,
						Image.SCALE_SMOOTH
				);
				ImageIcon imageIcon = new ImageIcon(dImg);

				JOptionPane.showMessageDialog(this, label, "About", JOptionPane.PLAIN_MESSAGE, imageIcon);
			} catch (IOException ex) {
				throw new RuntimeException(ex);
			}
		});

		fileMenu.add(newGameItem);
		fileMenu.add(exportToGifItem);
		fileMenu.add(settingsItem);
		fileMenu.add(saveCheckpointItem);
		fileMenu.add(loadCheckpointItem);
		fileMenu.add(resetPuzzleItem);
		fileMenu.add(showSolutionItem);
		fileMenu.add(exitItem);

		helpMenu.add(howToPlayItem);
		helpMenu.add(aboutItem);

		menuBar.add(fileMenu);
		menuBar.add(helpMenu);

		super.setJMenuBar(menuBar);
	}

	private void setRemainingSecondsMessage() {
		if (gameParameters.isEnableTimeLimit()) {
			int remainingSeconds = gameParameters.getGameOverSeconds() - elapsedSeconds;
			remainingSecondsLabel.setText("Elapsed seconds: " + elapsedSeconds + ", Remaining seconds: " + remainingSeconds);
		}
	}

	public void exportToGif() {
		String gifName = JOptionPane.showInputDialog("Please type the exported \".gif\" file name:", "MySudoku.gif");

		if (gifName != null) {
			BufferedImage bufferedImage = new BufferedImage(
					guiPanel.getSize().width,
					guiPanel.getSize().height,
					BufferedImage.TYPE_INT_ARGB
			);
			Graphics graphics = bufferedImage.createGraphics();
			guiPanel.paint(graphics);
			graphics.dispose();
			try {
				ImageIO.write(bufferedImage, "gif", new File(gifName));
				System.out.println("Exported .gif file!");
			} catch (Exception ex) {
				System.err.println("Error exporting .gif file!");
				System.err.flush();
			}
		}
	}

	private void configureGuiStyle() {
		try {
			if (gameParameters.getGuiStyle() == GuiStyle.CROSS_PLATFORM) {
				// Option 1
				UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			} else if (gameParameters.getGuiStyle() == GuiStyle.SYSTEM) {
				// Option 2
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} else if (gameParameters.getGuiStyle() == GuiStyle.NIMBUS) {
				// Option 3
				for (LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
					if ("Nimbus".equals(info.getName())) {
						UIManager.setLookAndFeel(info.getClassName());
						break;
					}
				}
			}
		} catch (Exception ex1) {
			try {
				UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			} catch (Exception ex2) {
				throw new RuntimeException(ex2);
			}
		}
	}

	private void initializeGUI() {
		configureGuiStyle();
		initializeNorthToolbar();
		initializeSudokuPanel();
		initializeSudokuButtons();
		initializeSouthToolbar();
	}

	private void initializeTimer() {
		timer = new Timer(1000, e -> {
			if (!SudokuUtils.checkForWin(sudokuMatrix)) {
				if (gameParameters.getGameOverSeconds() - elapsedSeconds == 0 && gameParameters.isEnableTimeLimit()) {
					timeUp = true;
					gameOver(GuiConstants.OUT_OF_TIME_MESSAGE, "Out of Time");
				}
				setRemainingSecondsMessage();
				elapsedSeconds++;
			}
		});
		timer.start();
	}


	private void initializeNorthToolbar() {
		if (northTools != null) {
			guiPanel.remove(northTools);
		}
		northTools = new JToolBar();
		northTools.setFloatable(false);
		guiPanel.add(northTools, BorderLayout.NORTH);
	}

	private void initializeSouthToolbar() {
		if (southTools != null) {
			guiPanel.remove(southTools);
		}
		southTools = new JToolBar();
		southTools.setFloatable(false);
		guiPanel.add(southTools, BorderLayout.SOUTH);
		remainingSecondsLabel = new JLabel();
		if (gameParameters.isEnableTimeLimit()) {
			remainingSecondsLabel.setText("Elapsed seconds: 0, Remaining seconds: " + gameParameters.getGameOverSeconds());
		} else {
			remainingSecondsLabel.setText("");
		}
		southTools.add(remainingSecondsLabel);
	}

	public void initializeSudokuPanel() {
		if (sudokuPanel != null) {
			guiPanel.remove(sudokuPanel);
		}
		sudokuPanel = new JPanel(new GridLayout(NUM_ROWS_AND_COLUMNS, NUM_ROWS_AND_COLUMNS));
		sudokuPanel.setBorder(new LineBorder(Color.BLACK));
		sudokuPanel.setPreferredSize(new Dimension(width, height - 100));
		guiPanel.add(sudokuPanel, BorderLayout.CENTER);
	}

	public void initializeSudokuButtons() {
		sudokuButtons = new JButton[NUM_ROWS_AND_COLUMNS][NUM_ROWS_AND_COLUMNS];

		// Create the Minesweeper board square buttons.
		Insets buttonMargin = new Insets(0, 0, 0, 0);
		for (int i = 0; i < NUM_ROWS_AND_COLUMNS; i++) {
			for (int j = 0; j < NUM_ROWS_AND_COLUMNS; j++) {
				JButton button = new JButton();
				button.setMargin(buttonMargin);

				int number = sudokuMatrix[i][j];
				if (number == 0) {
					// Our squares will be 64x64 px in size, so we'll
					// "fill this in" using a transparent icon...
					ImageIcon icon = new ImageIcon(new BufferedImage(
							GuiConstants.SQUARE_PIXEL_SIZE,
							GuiConstants.SQUARE_PIXEL_SIZE,
							BufferedImage.TYPE_INT_ARGB
					));
					button.setIcon(icon);
				} else {
					String numberImagePath = getNumberImagePath(number, "black");
					drawImageOnButton(button, numberImagePath);
				}

				int gridCenterIndex = SudokuUtils.findGridCenter(new RowCol(i, j)).getIndex();
				if (gridCenterIndex % 2 == 0) {
					button.setBackground(Color.WHITE);
				} else {
					button.setBackground(GuiConstants.CYAN_COLOR);
				}

				// button.setBorderPainted(false);
				button.setFocusPainted(false);
				button.setFocusable(false);
				// button.setRolloverEnabled(true);
				// button.setOpaque(false);

				button.setBorder(BorderFactory.createRaisedBevelBorder());
				// button.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));
				// button.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.RAISED));
				// button.setBorder(BorderFactory.createEtchedBorder(Color.LIGHT_GRAY, Color.YELLOW));
				// button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
				// button.setBorder(BorderFactory.createLineBorder(Color.GRAY, 4));
				// button.setBorder(BorderFactory.createDashedBorder(null));

				if (gameParameters.getGuiStyle() == GuiStyle.SYSTEM) {
					button.setUI(new MetalButtonUI());
				}

				int row = i;
				int column = j;

				button.addActionListener(e -> {
					if (buttonsEnabled) {
						clickSquare(row, column);
					}
				});

				sudokuButtons[i][j] = button;
			}
		}

		buttonsEnabled = true;

		for (int i = 0; i < NUM_ROWS_AND_COLUMNS; i++) {
			for (int j = 0; j < NUM_ROWS_AND_COLUMNS; j++) {
				sudokuPanel.add(sudokuButtons[i][j]);
			}
		}
	}

	public void startNewGame() {
		System.out.println("Starting new game!");

		gameParameters = new GameParameters(newGameParameters);

		super.setSize(new Dimension(width, height));
		super.setLocation((int) (screenSize.getWidth() - super.getWidth()) / 2, 5);

		/* This is not necessarily needed! */
		sudokuPanel.removeAll();

		initializeGUI();

		//* IMPORTANT: MUST USE THIS! */
		super.revalidate();

		restoreDefaultValues();

		System.out.println();
		System.out.println("Initial Sudoku game board!\n");
		System.out.println(SudokuUtils.getSudokuMatrixAsString(sudokuMatrix));
	}


	// Restores all the default values.
	public void restoreDefaultValues() {
		isGameOver = false;

		sudokuSolution = SudokuUtils.createRandomSudokuSolution();
		// SudokuUtils.writeSudokuMatrixToFile(sudokuSolution);
		sudokuPuzzle = SudokuUtils.createSudokuPuzzle(sudokuSolution, gameParameters.getEmptySquares());
		sudokuMatrix = Utilities.copy2dArray(sudokuPuzzle);

		redrawSquares();

		elapsedSeconds = 0;
		if (timer == null) {
			initializeTimer();
		} else {
			timer.restart();
		}
		setRemainingSecondsMessage();
	}

	public void gameOver(String message, String title) {
		isGameOver = true;
		if (timer != null) {
			timer.stop();
		}

		int dialogResult = JOptionPane.showConfirmDialog(guiPanel, message, title, JOptionPane.YES_NO_OPTION);

		if (dialogResult == JOptionPane.YES_OPTION) {
			startNewGame();
		} else {
			buttonsEnabled = false;
		}
	}

	// It probes and displays the square with the given coordinates, on the Minesweeper board.
	public void clickSquare(int row, int column) {
		RowCol rowCol = new RowCol(row, column);
		if (sudokuPuzzle[row][column] == 0) {
			if (gameParameters.isEnableSounds()) {
				SoundUtils.playSound("click.wav");
			}

			InputButtonsFrame inputButtonsFrame = new InputButtonsFrame(this, rowCol);
			inputButtonsFrame.setVisible(true);
		}
	}

	private String getNumberImagePath(int value, String color) {
		String imagePath = GuiConstants.NUMBERS_PATH + color.toLowerCase() + "/";
		switch (value) {
			case 1:
				imagePath += GuiConstants.ONE_IMG;
				break;
			case 2:
				imagePath += GuiConstants.TWO_IMG;
				break;
			case 3:
				imagePath += GuiConstants.THREE_IMG;
				break;
			case 4:
				imagePath += GuiConstants.FOUR_IMG;
				break;
			case 5:
				imagePath += GuiConstants.FIVE_IMG;
				break;
			case 6:
				imagePath += GuiConstants.SIX_IMG;
				break;
			case 7:
				imagePath += GuiConstants.SEVEN_IMG;
				break;
			case 8:
				imagePath += GuiConstants.EIGHT_IMG;
				break;
			case 9:
				imagePath += GuiConstants.NINE_IMG;
				break;
			default:
				break;
		}

		return imagePath;
	}

	public void redrawSquares() {
		for (int i = 0; i < NUM_ROWS_AND_COLUMNS; i++) {
			for (int j = 0; j < NUM_ROWS_AND_COLUMNS; j++) {
				JButton button = sudokuButtons[i][j];

				int number = sudokuMatrix[i][j];
				if (number == 0) {
					// Our squares will be 64x64 px in size, so we'll
					// "fill this in" using a transparent icon...
					ImageIcon icon = new ImageIcon(new BufferedImage(
							GuiConstants.SQUARE_PIXEL_SIZE,
							GuiConstants.SQUARE_PIXEL_SIZE,
							BufferedImage.TYPE_INT_ARGB
					));
					button.setIcon(icon);
				} else {
					if (sudokuPuzzle[i][j] == 0) {
						RowCol rowCol = new RowCol(i, j);
						Set<Integer> matrixNumbersToAvoid = SudokuUtils.findNumbersToAvoid(sudokuMatrix, rowCol);
						Set<Integer> puzzleNumbersToAvoid = SudokuUtils.findNumbersToAvoid(sudokuPuzzle, rowCol);
						if (matrixNumbersToAvoid.contains(number)) {
							String numberImagePath = getNumberImagePath(number, "red");
							drawImageOnButton(button, numberImagePath);
						} else {
							if (puzzleNumbersToAvoid.size() == NUM_ROWS_AND_COLUMNS - 1) {
								String numberImagePath = getNumberImagePath(number, "green");
								drawImageOnButton(button, numberImagePath);
								if (button.getActionListeners().length == 1) {
									button.removeActionListener(button.getActionListeners()[0]);
								}
							} else {
								String numberImagePath = getNumberImagePath(number, "blue");
								drawImageOnButton(button, numberImagePath);
							}
						}
					} else {
						String numberImagePath = getNumberImagePath(number, "black");
						drawImageOnButton(button, numberImagePath);
					}
				}

				int gridCenterIndex = SudokuUtils.findGridCenter(new RowCol(i, j)).getIndex();
				if (gridCenterIndex % 2 == 0) {
					button.setBackground(Color.WHITE);
				} else {
					button.setBackground(GuiConstants.CYAN_COLOR);
				}
			}
		}
	}

	private void drawImageOnButton(JButton button, String imagePath) {
		try {
			BufferedImage bufferedImage = ImageIO.read(ResourceLoader.load(imagePath));
			ImageIcon imageIcon = getScaledImage(bufferedImage);
			button.setIcon(imageIcon);
		} catch (IOException ex) {
			throw new RuntimeException(ex);
		}
	}

	private ImageIcon getScaledImage(BufferedImage bufferedImage) {
		double width = bufferedImage.getWidth();
		double height = bufferedImage.getHeight();

		Image image = bufferedImage.getScaledInstance(
				(int) (width / (height / GuiConstants.SQUARE_PIXEL_SIZE)),
				GuiConstants.SQUARE_PIXEL_SIZE,
				Image.SCALE_SMOOTH
		);

		return new ImageIcon(image);
	}

	public static void main(String[] args) {
		GUI gui = new GUI();
		gui.startNewGame();
	}

}
