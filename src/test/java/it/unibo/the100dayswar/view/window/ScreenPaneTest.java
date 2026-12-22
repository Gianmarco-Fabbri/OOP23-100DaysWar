package it.unibo.the100dayswar.view.window;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test suite for ScreenPane.
 */
class ScreenPaneTest {
    private static final String FIRST = "first";
    private static final String SECOND = "second";
    private static final String QUIT = "quit";

    private List<String> calls;
    private ScreenPane pane;

    /**
     * Set up a pane with a screen and without panels.
     */
    @BeforeEach
    void setUp() {
        calls = new ArrayList<>();
        pane = new ScreenPane(() -> calls.add(QUIT));
        pane.showScreen(new JPanel());
    }

    /**
     * Test that ESC reaches only the last opened panel.
     */
    @Test
    void testEscape() {
        pressEscape();
        assertEquals(List.of(), calls, "Without panels there is nothing to close.");
        openPanel(FIRST);
        openPanel(SECOND);
        pressEscape();
        assertEquals(List.of(SECOND), calls);
        pane.closePanel();
        pressEscape();
        assertEquals(List.of(SECOND, FIRST), calls);
    }

    /**
     * Test that the panels are closed one at a time and never close the screen.
     */
    @Test
    void testClosePanel() {
        openPanel(FIRST);
        openPanel(SECOND);
        assertEquals(3, pane.getComponentCount());
        pane.closePanel();
        assertEquals(2, pane.getComponentCount());
        pane.closePanel();
        pane.closePanel();
        assertEquals(1, pane.getComponentCount());
    }

    /**
     * Test that a new screen takes the place of the old one and of its panels.
     */
    @Test
    void testShowScreen() {
        openPanel(FIRST);
        final JComponent screen = new JPanel();
        pane.showScreen(screen);
        assertEquals(List.of(screen), List.of(pane.getComponents()));
        pressEscape();
        assertEquals(List.of(), calls, "The panels of the old screen should be forgotten.");
    }

    /**
     * Test that the pane asks to close the window.
     */
    @Test
    void testQuit() {
        pane.quit();
        assertEquals(List.of(QUIT), calls);
    }

    private void openPanel(final String name) {
        pane.openPanel(new JPanel(), () -> calls.add(name));
    }

    private void pressEscape() {
        final Object action = pane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .get(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0));
        pane.getActionMap().get(action).actionPerformed(null);
    }
}
