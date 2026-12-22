package it.unibo.the100dayswar.view.startmenu;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.view.backgroundpanel.FramedPanel;
import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.style.PixelPanel;
import it.unibo.the100dayswar.view.style.PixelStyle;
import it.unibo.the100dayswar.view.style.Side;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Class that models the panel in which the player writes the username.
 */
@SuppressFBWarnings(value = "SE_TRANSIENT_FIELD_NOT_RESTORED", justification = "The views are never serialized")
public final class NameWindow extends FramedPanel {
    private static final long serialVersionUID = 1L;
    private static final int MAX_LENGTH = 8;
    private static final String BACKGROUND_IMAGE = "/startmenu/calvry.jpg";
    private static final Dimension BUTTON = new Dimension(152, 52);
    private static final int COLUMNS = 12;
    private static final int PADDING = 8;
    private static final int GAP = 14;

    private final JTextField textField;
    private final JLabel hint;
    private final transient ScreenManager screens;
    private final transient Consumer<String> onName;

    /**
     * Constructor of the panel.
     *
     * @param screens the manager of the screens
     * @param onName what to do with the username
     */
    private NameWindow(final ScreenManager screens, final Consumer<String> onName) {
        super(BACKGROUND_IMAGE);
        this.screens = screens;
        this.onName = onName;
        this.textField = new JTextField(COLUMNS);
        this.hint = new JLabel("UP TO " + MAX_LENGTH + " LETTERS", SwingConstants.CENTER);
        hint.setFont(PixelStyle.font(1));
        hint.setForeground(PixelStyle.INK);
        textField.setFont(PixelStyle.font(2));
        textField.setForeground(PixelStyle.INK);
        textField.setCaretColor(PixelStyle.INK);
        textField.setBackground(PixelStyle.PAPER);
        textField.setHorizontalAlignment(SwingConstants.CENTER);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PixelStyle.INK, PixelStyle.SQUARE),
            BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        textField.addActionListener(event -> confirmName());
        final PixelPanel sheet = new PixelPanel("YOUR NAME");
        sheet.setLayout(new BorderLayout(0, GAP));
        sheet.add(createRow(textField), BorderLayout.NORTH);
        sheet.add(hint, BorderLayout.CENTER);
        sheet.add(createRow(
            createButton("OK", this::confirmName),
            createButton("CANCEL", screens::closePanel)), BorderLayout.SOUTH);
        super.add(sheet, BorderLayout.SOUTH);
    }

    /**
     * Asks the username to the player.
     *
     * @param screens the manager of the screens
     * @param onName what to do with the username, if the player does not cancel
     */
    public static void askUsername(final ScreenManager screens, final Consumer<String> onName) {
        screens.openPanel(new NameWindow(screens, onName), screens::closePanel);
    }

    /**
     * Closes the panel if the username is valid, otherwise explains why it is not.
     */
    private void confirmName() {
        final String name = textField.getText().trim();
        if (name.isEmpty()) {
            showError("PLEASE WRITE A NAME");
        } else if (name.length() > MAX_LENGTH) {
            showError("TOO LONG: UP TO " + MAX_LENGTH + " LETTERS");
        } else {
            screens.closePanel();
            onName.accept(name);
        }
    }

    private void showError(final String message) {
        hint.setText(message);
        hint.setForeground(Side.BOT.getColor());
        textField.requestFocusInWindow();
    }

    private static PixelButton createButton(final String text, final Runnable action) {
        final PixelButton button = new PixelButton(text, 2, BUTTON);
        button.setFocusVisible(true);
        button.addActionListener(event -> action.run());
        return button;
    }

    private static JPanel createRow(final Component... components) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, GAP, 0));
        row.setOpaque(false);
        for (final Component component : components) {
            row.add(component);
        }
        return row;
    }
}
