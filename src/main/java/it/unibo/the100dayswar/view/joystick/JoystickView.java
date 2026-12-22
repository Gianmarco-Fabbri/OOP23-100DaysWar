package it.unibo.the100dayswar.view.joystick;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.view.style.PixelPanel;
import it.unibo.the100dayswar.view.window.ScreenManager;

/**
 * Class that models the view of the commands: the shop, the orders to the soldiers and the menu.
 */
public class JoystickView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int WIDTH = 400;
    private static final int GAP = 12;
    private static final int LARGEST_GAP = 20;

    /**
     * Constructor of the view.
     *
     * @param screens the manager of the screens
     * @param mainController the main controller of the game
     */
    public JoystickView(final ScreenManager screens, final MainController mainController) {
        super.setOpaque(false);
        super.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        final PixelPanel orders = new PixelPanel("ORDERS");
        orders.setLayout(new BorderLayout(GAP, 0));
        orders.add(new MovementView(mainController), BorderLayout.WEST);
        orders.add(new ControlView(mainController), BorderLayout.CENTER);
        super.add(withHeights(new ShopView(mainController), Heights.SHOP));
        super.add(createGap());
        super.add(withHeights(orders, Heights.ORDERS));
        super.add(createGap());
        super.add(withHeights(new MenuView(screens, mainController), Heights.MENU));
    }

    /**
     * Enum that models the heights of the parts of the view.
     */
    private enum Heights {
        SHOP(152, 172, 232),
        ORDERS(192, 236, 320),
        MENU(44, 48, 56);

        private final int smallest;
        private final int normal;
        private final int largest;

        Heights(final int smallest, final int normal, final int largest) {
            this.smallest = smallest;
            this.normal = normal;
            this.largest = largest;
        }
    }

    /**
     * Creates the space between two parts of the view.
     *
     * @return a space that grows a little with the window
     */
    public static Component createGap() {
        return new Box.Filler(new Dimension(0, GAP), new Dimension(0, GAP), new Dimension(0, LARGEST_GAP));
    }

    private static JComponent withHeights(final JComponent component, final Heights heights) {
        component.setMinimumSize(new Dimension(WIDTH, heights.smallest));
        component.setPreferredSize(new Dimension(WIDTH, heights.normal));
        component.setMaximumSize(new Dimension(WIDTH, heights.largest));
        return component;
    }
}
