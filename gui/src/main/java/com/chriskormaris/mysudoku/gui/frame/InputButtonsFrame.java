package com.chriskormaris.mysudoku.gui.frame;


import com.chriskormaris.mysudoku.api.RowCol;
import com.chriskormaris.mysudoku.api.SudokuUtils;
import com.chriskormaris.mysudoku.gui.GUI;
import com.chriskormaris.mysudoku.gui.util.GuiConstants;
import com.chriskormaris.mysudoku.gui.util.SoundUtils;
import lombok.Getter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import static com.chriskormaris.mysudoku.api.Constants.NUM_ROWS_AND_COLUMNS;

@Getter
public class InputButtonsFrame extends JFrame {

	private final JButton button1;
	private final JButton button2;
	private final JButton button3;
	private final JButton button4;
	private final JButton button5;
	private final JButton button6;
	private final JButton button7;
	private final JButton button8;
	private final JButton button9;
	private final JButton deleteButton;

	private final GUI gui;

	private final RowCol rowCol;

	private final KeyListener gameKeyListener = new KeyListener() {
		@Override
		public void keyTyped(KeyEvent e) {
		}

		@Override
		public void keyPressed(KeyEvent e) {
			int row = rowCol.getRow();
			int column = rowCol.getColumn();
			if (!gui.isGameOver) {
				String keyText = KeyEvent.getKeyText(e.getKeyCode());

				for (int i = 1; i <= NUM_ROWS_AND_COLUMNS; i++) {
					if (keyText.equals(String.valueOf(i))) {
						changeNumber(row, column, i);

						if (SudokuUtils.checkForWin(gui.sudokuMatrix)) {
							gui.gameOver(GuiConstants.WIN_MESSAGE, "You Win");
						}

						break;
					}
				}
				if (e.getKeyCode() == KeyEvent.VK_DELETE) {
					changeNumber(row, column, 0);
				}
			}
		}

		@Override
		public void keyReleased(KeyEvent e) {
		}
	};

	public InputButtonsFrame(GUI gui, RowCol rowCol) {
		super("Input 1-9");

		this.gui = gui;
		this.rowCol = rowCol;

		int width = 390;
		int height = 475;

		super.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		super.setLayout(null);
		super.setSize(width, height);
		super.setLocationRelativeTo(gui);
		super.setResizable(false);

		Label label1 = new Label("Click a button or press 1-9 on the keyboard.");
		Label label2 = new Label("Press \"delete\" to empty a square.");

		button1 = new JButton("1");
		button2 = new JButton("2");
		button3 = new JButton("3");
		button4 = new JButton("4");
		button5 = new JButton("5");
		button6 = new JButton("6");
		button7 = new JButton("7");
		button8 = new JButton("8");
		button9 = new JButton("9");
		deleteButton = new JButton("Del");

		int x = 25;
		int y = 25;
		int w = 300;
		int h = 25;
		label1.setBounds(x, y, w, h);
		y += 25;
		label2.setBounds(x, y, w, h);

		int x1 = 75;
		int x2 = 150;
		int x3 = 225;
		y += 50;
		w = 75;
		h = 75;
		EventHandler handler = new EventHandler();
		button1.setBounds(x1, y, w, h);
		button1.addActionListener(handler);
		button2.setBounds(x2, y, w, h);
		button2.addActionListener(handler);
		button3.setBounds(x3, y, w, h);
		button3.addActionListener(handler);
		y += 75;
		button4.setBounds(x1, y, w, h);
		button4.addActionListener(handler);
		button5.setBounds(x2, y, w, h);
		button5.addActionListener(handler);
		button6.setBounds(x3, y, w, h);
		button6.addActionListener(handler);
		y += 75;
		button7.setBounds(x1, y, w, h);
		button7.addActionListener(handler);
		button8.setBounds(x2, y, w, h);
		button8.addActionListener(handler);
		button9.setBounds(x3, y, w, h);
		button9.addActionListener(handler);
		y += 75;
		deleteButton.setBounds(x2, y, w, h);
		deleteButton.addActionListener(handler);

		super.add(label1);
		super.add(label2);

		super.add(button1);
		super.add(button2);
		super.add(button3);
		super.add(button4);
		super.add(button5);
		super.add(button6);
		super.add(button7);
		super.add(button8);
		super.add(button9);
		super.add(deleteButton);

		super.addKeyListener(gameKeyListener);
		super.setFocusable(true);
		super.requestFocusInWindow();

		if (gui.isGameOver) {
			dispose();
		}
	}

	private class EventHandler implements ActionListener {

		@Override
		public void actionPerformed(ActionEvent event) {
			if (gui.gameParameters.isEnableSounds()) {
				SoundUtils.playSound("click.wav");
			}

			int row = rowCol.getRow();
			int column = rowCol.getColumn();

			int number = getNumber(event, row, column);

			changeNumber(row, column, number);

			if (SudokuUtils.checkForWin(gui.sudokuMatrix)) {
				gui.gameOver(GuiConstants.WIN_MESSAGE, "You Win");
			}
		}  // action performed.

		private int getNumber(ActionEvent event, int row, int column) {
			int number = gui.sudokuMatrix[row][column];
			if (event.getSource() == button1) {
				number = 1;
			} else if (event.getSource() == button2) {
				number = 2;
			} else if (event.getSource() == button3) {
				number = 3;
			} else if (event.getSource() == button4) {
				number = 4;
			} else if (event.getSource() == button5) {
				number = 5;
			} else if (event.getSource() == button6) {
				number = 6;
			} else if (event.getSource() == button7) {
				number = 7;
			} else if (event.getSource() == button8) {
				number = 8;
			} else if (event.getSource() == button9) {
				number = 9;
			} else if (event.getSource() == deleteButton) {
				number = 0;
			}
			return number;
		}

	}  // inner class.

	private void changeNumber(int row, int column, int number) {
		gui.sudokuMatrix[row][column] = number;
		gui.redrawSquares();

		System.out.println();
		System.out.println(SudokuUtils.getSudokuMatrixAsString(gui.sudokuMatrix));

		dispose();
	}

}  // class end.
