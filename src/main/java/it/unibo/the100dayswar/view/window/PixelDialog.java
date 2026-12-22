package it.unibo.the100dayswar.view.window;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.style.PixelPanel;
import it.unibo.the100dayswar.view.style.PixelStyle;

/**
 * Class that models a message or a question for the player, shown over the current screen.
 */
public final class PixelDialog extends PixelPanel {
    private static final long serialVersionUID = 1L;
    private static final Dimension BUTTON_SIZE = new Dimension(152, 56);
    private static final int TOP = 64;
    private static final int SIDE = 40;
    private static final int BOTTOM = 28;
    private static final int TEXT_GAP = 24;
    private static final int LINE_GAP = 10;
    private static final int BUTTON_GAP = 16;

    /**
     * Constructor of the dialog.
     *
     * @param title the title
     * @param text the text, with a new line for each row
     * @param buttons the buttons with the possible answers
     */
    private PixelDialog(final String title, final String text, final PixelButton... buttons) {
        super(title);
        final JPanel lines = new JPanel(new GridLayout(0, 1, 0, LINE_GAP));
        lines.setOpaque(false);
        text.lines().forEach(line -> lines.add(createLabel(line)));
        final JPanel answers = new JPanel(new FlowLayout(FlowLayout.CENTER, BUTTON_GAP, 0));
        answers.setOpaque(false);
        for (final PixelButton button : buttons) {
            answers.add(button);
        }
        super.setBorder(BorderFactory.createEmptyBorder(TOP, SIDE, BOTTOM, SIDE));
        super.setLayout(new BorderLayout(0, TEXT_GAP));
        super.add(lines, BorderLayout.CENTER);
        super.add(answers, BorderLayout.SOUTH);
    }

    /**
     * Shows a message.
     *
     * @param screens the manager of the screens
     * @param title the title
     * @param text the text, with a new line for each row
     * @param onClose what to do when the player closes the message
     */
    public static void showMessage(final ScreenManager screens, final String title, final String text,
            final Runnable onClose) {
        final PixelDialog dialog = new PixelDialog(title, text, createButton(screens, "OK", onClose));
        screens.openPanel(dialog, () -> {
            screens.closePanel();
            onClose.run();
        });
    }

    /**
     * Asks a question, that can also be closed without an answer by pressing ESC.
     *
     * @param screens the manager of the screens
     * @param title the title
     * @param text the text, with a new line for each row
     * @param onYes what to do if the answer is yes
     * @param onNo what to do if the answer is no
     */
    public static void askQuestion(final ScreenManager screens, final String title, final String text,
            final Runnable onYes, final Runnable onNo) {
        final PixelDialog dialog = new PixelDialog(title, text,
            createButton(screens, "YES", onYes), createButton(screens, "NO", onNo));
        screens.openPanel(dialog, screens::closePanel);
    }

    private static PixelButton createButton(final ScreenManager screens, final String text, final Runnable action) {
        final PixelButton button = new PixelButton(text, 2, BUTTON_SIZE);
        button.setFocusVisible(true);
        button.addActionListener(event -> {
            screens.closePanel();
            action.run();
        });
        return button;
    }

    private static JLabel createLabel(final String line) {
        final JLabel label = new JLabel(line, SwingConstants.CENTER);
        label.setFont(PixelStyle.font(2));
        label.setForeground(PixelStyle.INK);
        return label;
    }
}
