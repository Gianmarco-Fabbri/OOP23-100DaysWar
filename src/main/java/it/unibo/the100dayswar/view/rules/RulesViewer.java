package it.unibo.the100dayswar.view.rules;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.SimpleAttributeSet;

import it.unibo.the100dayswar.view.backgroundpanel.FramedPanel;
import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.style.PixelPanel;
import it.unibo.the100dayswar.view.style.PixelScrollBar;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Class that models the panel with the rules of the game.
 */
public final class RulesViewer extends FramedPanel {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(RulesViewer.class.getName());
    private static final String RULES_PATH = "/rules/rules.txt";
    private static final String BACKGROUND_PATH = "/rules/rulesBackGround.jpg";
    private static final Dimension SIZE = new Dimension(860, 760);
    private static final Dimension BUTTON = new Dimension(200, 48);
    private static final int MARGIN = 30;
    private static final int GAP = 12;
    private static final int BAR_WIDTH = 20;
    private static final int SCROLL_STEP = 24;

    private final JTextPane text;

    /**
     * Constructor of the panel.
     *
     * @param onClose what to do when the player closes the rules
     */
    private RulesViewer(final Runnable onClose) {
        super(BACKGROUND_PATH);
        this.text = new JTextPane(new PixelDocument());
        text.setEditable(false);
        text.setFocusable(false);
        text.setOpaque(false);
        final JScrollPane scroll = new JScrollPane(text,
            JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUI(new PixelScrollBar());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(BAR_WIDTH, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(SCROLL_STEP);
        scroll.getVerticalScrollBar().setOpaque(false);
        // The bar receives the keyboard, so that the arrows scroll the rules: ENTER must close them anyway
        scroll.getVerticalScrollBar().registerKeyboardAction(
            event -> onClose.run(), KeyStroke.getKeyStroke("ENTER"), WHEN_FOCUSED);
        final PixelButton close = new PixelButton("CLOSE", 2, BUTTON);
        close.setFocusVisible(true);
        close.addActionListener(event -> onClose.run());
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        row.setOpaque(false);
        row.add(close);
        final PixelPanel sheet = new PixelPanel("RULES");
        sheet.setLayout(new BorderLayout(0, GAP));
        sheet.add(scroll, BorderLayout.CENTER);
        sheet.add(row, BorderLayout.SOUTH);
        super.setPreferredSize(SIZE);
        super.setBorder(BorderFactory.createEmptyBorder(MARGIN, MARGIN, MARGIN, MARGIN));
        super.add(sheet, BorderLayout.CENTER);
        loadRulesText();
    }

    /**
     * Shows the rules over the current screen.
     *
     * @param screens the manager of the screens
     * @param onClose what to do after the player has closed them
     */
    public static void show(final ScreenManager screens, final Runnable onClose) {
        final Runnable close = () -> {
            screens.closePanel();
            onClose.run();
        };
        screens.openPanel(new RulesViewer(close), close);
    }

    /**
     * Loads the rules text from the resource file.
     */
    private void loadRulesText() {
        try (InputStream stream = RulesViewer.class.getResourceAsStream(RULES_PATH);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            for (final String line : reader.lines().filter(line -> !line.isBlank()).toList()) {
                writeLine(line);
            }
            text.setCaretPosition(0);
        } catch (IOException | BadLocationException e) {
            text.setText("Error loading the file.");
            LOGGER.log(Level.SEVERE, "Failed to load rules text", e);
        }
    }

    private void writeLine(final String line) throws BadLocationException {
        final RulesStyle style = RulesStyle.of(line);
        final DefaultStyledDocument document = (DefaultStyledDocument) text.getDocument();
        final SimpleAttributeSet attributes = style.getAttributes();
        final int start = document.getLength();
        document.insertString(start, line.strip().replace('\t', ' ') + "\n", attributes);
        document.setParagraphAttributes(start, 1, attributes, true);
    }

    /**
     * Class that models a document written with the font of the game, that does not need to be installed.
     */
    private static final class PixelDocument extends DefaultStyledDocument {
        private static final long serialVersionUID = 1L;

        /**
         * {@inheritDoc}
         */
        @Override
        public Font getFont(final AttributeSet attributes) {
            return RulesStyle.getFont(attributes);
        }
    }
}
