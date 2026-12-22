package it.unibo.the100dayswar.view.window;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.util.ArrayDeque;
import java.util.Deque;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.view.style.PixelStyle;

/**
 * Class that models the content of the window: a screen and, over it, the opened panels.
 */
@SuppressFBWarnings(value = "SE_TRANSIENT_FIELD_NOT_RESTORED", justification = "The views are never serialized")
public class ScreenPane extends JLayeredPane implements ScreenManager {
    private static final long serialVersionUID = 1L;
    private static final String ESCAPE = "escape";

    private final transient Runnable closing;
    private final transient Deque<Veil> veils;

    /**
     * Constructor of the pane.
     *
     * @param closing how to close the window that contains the pane
     */
    public ScreenPane(final Runnable closing) {
        this.closing = closing;
        this.veils = new ArrayDeque<>();
        super.setOpaque(true);
        super.setBackground(PixelStyle.INK);
        super.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), ESCAPE);
        super.getActionMap().put(ESCAPE, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(final ActionEvent event) {
                if (!veils.isEmpty()) {
                    veils.peek().escape();
                }
            }
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showScreen(final JComponent screen) {
        removeAll();
        veils.clear();
        add(screen, DEFAULT_LAYER);
        refresh();
        SwingUtilities.invokeLater(screen::requestFocusInWindow);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void openPanel(final JComponent panel, final Runnable onEscape) {
        final Veil veil = new Veil(panel, onEscape);
        veils.push(veil);
        setLayer(veil, PALETTE_LAYER + veils.size());
        add(veil);
        refresh();
        SwingUtilities.invokeLater(veil::focusPanel);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void closePanel() {
        if (!veils.isEmpty()) {
            remove(veils.pop());
            refresh();
            if (!veils.isEmpty()) {
                SwingUtilities.invokeLater(veils.peek()::focusPanel);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void quit() {
        this.closing.run();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void doLayout() {
        for (final Component child : getComponents()) {
            child.setBounds(0, 0, getWidth(), getHeight());
        }
    }

    private void refresh() {
        revalidate();
        repaint();
    }

    /**
     * Class that models the darkening of what is under a panel, on which the mouse has no effect.
     */
    private static final class Veil extends JComponent {
        private static final long serialVersionUID = 1L;
        private static final int MARGIN = 16;
        private static final Color SHADE = new Color(16, 10, 8, 165);

        private final JComponent panel;
        private final transient Runnable onEscape;

        /**
         * Constructor of the veil.
         *
         * @param panel the panel shown at its center
         * @param onEscape what to do when the player presses ESC
         */
        Veil(final JComponent panel, final Runnable onEscape) {
            this.panel = panel;
            this.onEscape = onEscape;
            super.add(panel);
            super.addMouseListener(new MouseAdapter() { });
            super.addMouseMotionListener(new MouseAdapter() { });
            super.setFocusCycleRoot(true);
        }

        /**
         * Does what the panel expects when ESC is pressed.
         */
        void escape() {
            this.onEscape.run();
        }

        /**
         * Gives the keyboard to the first component of the panel that can use it.
         */
        void focusPanel() {
            final Component first = getFocusTraversalPolicy().getDefaultComponent(this);
            if (first != null) {
                first.requestFocusInWindow();
            }
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public void doLayout() {
            final Dimension size = panel.getPreferredSize();
            final int width = Math.min(size.width, getWidth() - 2 * MARGIN);
            final int height = Math.min(size.height, getHeight() - 2 * MARGIN);
            panel.setBounds((getWidth() - width) / 2, (getHeight() - height) / 2, width, height);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        protected void paintComponent(final Graphics graphics) {
            graphics.setColor(SHADE);
            graphics.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
