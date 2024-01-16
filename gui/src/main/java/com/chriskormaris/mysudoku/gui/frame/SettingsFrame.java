package com.chriskormaris.mysudoku.gui.frame;


import com.chriskormaris.mysudoku.gui.enumeration.GuiStyle;
import com.chriskormaris.mysudoku.gui.util.GameParameters;
import com.chriskormaris.mysudoku.gui.util.GuiConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;


public class SettingsFrame extends JFrame {

	private final JComboBox<String> guiStyleDropDown;
	private final JCheckBox enableSoundsCheckBox;
	private final JCheckBox enableTimeLimitCheckBox;

	private final JButton apply;
	private final JButton cancel;

	private final SpinnerModel emptySquaresSpinnerModel = new SpinnerNumberModel(40, 1, 70, 1);
	private final JSpinner emptySquaresSpinner = new JSpinner(emptySquaresSpinnerModel);
	private final SpinnerModel gameOverSecondsSpinnerModel = new SpinnerNumberModel(100, 1, 1200, 1);
	private final JSpinner gameOverSecondsSpinner = new JSpinner(gameOverSecondsSpinnerModel);

	private final Component parentComponent;
	private final GameParameters newGameParameters;


	public SettingsFrame(Component parentComponent, GameParameters newGameParameters) {
		super("Settings");

		this.parentComponent = parentComponent;
		this.newGameParameters = newGameParameters;

		int width = 480;
		int height = 350;

		super.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		super.setLayout(null);
		super.setSize(width, height);
		super.setLocationRelativeTo(parentComponent);
		super.setResizable(false);

		/* Get selected values. */
		GuiStyle selectedGuiStyle = newGameParameters.getGuiStyle();
		boolean enableSounds = newGameParameters.isEnableSounds();
		int emptySquares = newGameParameters.getEmptySquares();
		boolean enableTimeLimit = newGameParameters.isEnableTimeLimit();
		int gameOverSeconds = newGameParameters.getGameOverSeconds();
		/*----------*/

		List<JLabel> labels = new ArrayList<>();
		List<JComponent> components = new ArrayList<>();

		/* Initialize labels. */
		JLabel guiStyleLabel = new JLabel("GUI style");
		JLabel enableSoundsLabel = new JLabel("Sounds");
		JLabel emptySquaresLabel = new JLabel("Empty squares");
		JLabel enableTimeLimitLabel = new JLabel("Countdown Timer");
		JLabel gameOverSecondsLabel = new JLabel("Game Over seconds");
		/*----------*/

		/* Add labels. */
		labels.add(guiStyleLabel);
		labels.add(enableSoundsLabel);
		labels.add(emptySquaresLabel);
		labels.add(enableTimeLimitLabel);
		labels.add(gameOverSecondsLabel);
		/*----------*/

		/* Initialize input items. */

		/*----------*/
		guiStyleDropDown = new JComboBox<>();
		guiStyleDropDown.addItem("Cross-platform");
		guiStyleDropDown.addItem("System");
		guiStyleDropDown.addItem("Nimbus");

		if (selectedGuiStyle == GuiStyle.CROSS_PLATFORM) {
			guiStyleDropDown.setSelectedIndex(0);
		} else if (selectedGuiStyle == GuiStyle.SYSTEM) {
			guiStyleDropDown.setSelectedIndex(1);
		} else if (selectedGuiStyle == GuiStyle.NIMBUS) {
			guiStyleDropDown.setSelectedIndex(2);
		}
		/*----------*/

		/*----------*/
		enableSoundsCheckBox = new JCheckBox();
		enableSoundsCheckBox.setSelected(enableSounds);
		/*----------*/

		/*----------*/
		emptySquaresSpinnerModel.setValue(emptySquares);
		/*----------*/

		/*----------*/
		enableTimeLimitCheckBox = new JCheckBox();
		enableTimeLimitCheckBox.setSelected(enableTimeLimit);
		/*----------*/

		/*----------*/
		gameOverSecondsSpinnerModel.setValue(gameOverSeconds);
		/*----------*/

		/* Add input items. */
		components.add(guiStyleDropDown);
		components.add(enableSoundsCheckBox);
		components.add(emptySquaresSpinner);
		components.add(enableTimeLimitCheckBox);
		components.add(gameOverSecondsSpinner);
		/*----------*/

		/* Set bounds for labels. */
		int x = 25;
		int y = 25;
		int distance = 35;
		int w = 205;
		int h = 25;
		for (JLabel label : labels) {
			label.setBounds(x, y, w, h);
			y = y + distance;
			super.add(label);
		}
		/*----------*/

		/* Set bounds for input items. */
		x = 225;
		y = 25;
		w = 180;
		for (JComponent component : components) {
			component.setBounds(x, y, w, h);
			y = y + distance;
			super.add(component);
		}
		/*----------*/

		apply = new JButton("Apply");
		cancel = new JButton("Cancel");

		distance = 10;
		y = 250;
		w = 100;
		h = 30;
		EventHandler handler = new EventHandler();
		apply.setBounds((width / 2) - 110 - (distance / 2), y, w, h);
		apply.addActionListener(handler);
		cancel.setBounds((width / 2) - 10 + (distance / 2), y, w, h);
		cancel.addActionListener(handler);

		super.add(apply);
		super.add(cancel);
	}

	private class EventHandler implements ActionListener {

		@Override
		public void actionPerformed(ActionEvent event) {

			if (event.getSource() == cancel) {
				dispose();
			} else if (event.getSource() == apply) {
				try {

					GuiStyle guiStyle = GuiStyle.valueOf(guiStyleDropDown.getSelectedItem().toString()
							.toUpperCase().replace("-", "_"));
					boolean enableSounds = enableSoundsCheckBox.isSelected();
					int emptySquares = (int) emptySquaresSpinner.getValue();
					boolean enableTimeLimit = enableTimeLimitCheckBox.isSelected();
					int gameOverSeconds = (int) gameOverSecondsSpinner.getValue();

					// Change game parameters based on the settings.
					newGameParameters.setGuiStyle(guiStyle);
					newGameParameters.setEnableSounds(enableSounds);
					// newGameParameters.setSquareColor(squareColor);
					newGameParameters.setEmptySquares(emptySquares);
					newGameParameters.setEnableTimeLimit(enableTimeLimit);
					newGameParameters.setGameOverSeconds(gameOverSeconds);

					JOptionPane.showMessageDialog(
							parentComponent,
							"Game settings have been changed.\nThe changes will be applied in the next new game.",
							"",
							JOptionPane.INFORMATION_MESSAGE
					);
					dispose();
				} catch (Exception ex) {
					System.err.println("ERROR : " + ex.getMessage());
				}

			}  // else if.

		}  // action performed.

	}  // inner class.

}  // class end.
