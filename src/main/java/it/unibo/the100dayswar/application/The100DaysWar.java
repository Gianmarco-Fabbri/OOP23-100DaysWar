package it.unibo.the100dayswar.application;

import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.maincontroller.impl.MainControllerImpl;
import it.unibo.the100dayswar.view.window.GameWindow;

/**
 * The main class of The100DaysWar game.
 */
public final class The100DaysWar {

    /** 
     * A private constructor to hide the implicit public one.
     */
    private The100DaysWar() {
    }

    /**
     * The main method to start the game.
     *
     * @param args the arguments of the application
     */
    public static void main(final String[] args) {
        System.setProperty("apple.awt.application.name", GameWindow.TITLE); // The name in the menu bar of macOS
        final MainController controller = new MainControllerImpl();
        controller.startGame();
    }
}
