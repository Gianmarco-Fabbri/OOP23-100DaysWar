package it.unibo.the100dayswar.view.joystick;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.function.Consumer;

import javax.swing.SwingUtilities;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.unibo.the100dayswar.controller.events.GameUpdateEvent;
import it.unibo.the100dayswar.controller.maincontroller.api.MainController;
import it.unibo.the100dayswar.controller.shopcontroller.api.ShopController;
import it.unibo.the100dayswar.controller.shopcontroller.api.ShopStatus;
import it.unibo.the100dayswar.model.soldier.api.Soldier;
import it.unibo.the100dayswar.model.tower.api.TowerType;
import it.unibo.the100dayswar.view.style.PixelButton;
import it.unibo.the100dayswar.view.style.PixelPanel;
import it.unibo.the100dayswar.view.style.PixelPictures;

/**
 * Class that models the view of the shop. Each button shows what it sells and its price,
 * and it cannot be used until the player can buy it.
 */
@SuppressFBWarnings(value = "RV_RETURN_VALUE_IGNORED",
    justification = "The view listens to the events of the game until it ends")
public class ShopView extends PixelPanel {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 8;
    private static final int UNIT = 44;
    private static final Dimension BUTTON = new Dimension(176, 52);

    private final PixelButton soldier;
    private final PixelButton basicTower;
    private final PixelButton advancedTower;
    private final PixelButton upgrade;
    private final transient MainController mainController;

    /**
     * Constructor of the view.
     *
     * @param mainController the main controller of the game
     */
    public ShopView(final MainController mainController) {
        super("SHOP");
        this.mainController = mainController;
        this.soldier = new PixelButton("SOLDIER", 1, BUTTON,
            PixelPictures.picture("/units/soldier/soldier1.png", UNIT));
        this.basicTower = new PixelButton("BASIC TOWER", 1, BUTTON,
            PixelPictures.picture("/units/towers/human_basic1.png", UNIT));
        this.advancedTower = new PixelButton("ADV. TOWER", 1, BUTTON,
            PixelPictures.picture("/units/towers/human_advanced1.png", UNIT));
        this.upgrade = new PixelButton("UPGRADE", 1, BUTTON, PixelPictures.icon("star", 2));
        super.setLayout(new GridLayout(2, 2, GAP, GAP));
        addButton(soldier, ShopController::buySoldier);
        addButton(basicTower, ShopController::buyBasicTower);
        addButton(advancedTower, ShopController::buyAdvancedTower);
        addButton(upgrade, ShopController::upgradeUnit);
        updateButtons();
        mainController.getEventBus().on(GameUpdateEvent.class)
            .subscribe(event -> SwingUtilities.invokeLater(this::updateButtons));
    }

    private void addButton(final PixelButton button, final Consumer<ShopController> purchase) {
        button.addActionListener(event -> {
            purchase.accept(mainController.getShopController());
            mainController.getEventBus().publish(new GameUpdateEvent());
        });
        super.add(button);
    }

    /**
     * Shows the current prices and leaves usable only the buttons of what can be bought.
     */
    private void updateButtons() {
        final ShopController shop = mainController.getShopController();
        soldier.setPrice(String.valueOf(Soldier.DEFAULT_COST));
        soldier.setUsable(shop.getSoldierStatus().getMessage());
        basicTower.setPrice(String.valueOf(TowerType.BASIC.getPrice()));
        basicTower.setUsable(shop.getTowerStatus(TowerType.BASIC).getMessage());
        advancedTower.setPrice(String.valueOf(TowerType.ADVANCED.getPrice()));
        advancedTower.setUsable(shop.getTowerStatus(TowerType.ADVANCED).getMessage());
        upgrade.setPrice(shop.getUpgradePrice().map(String::valueOf)
            .orElse(shop.getUpgradeStatus() == ShopStatus.MAX_LEVEL ? "MAX" : "-"));
        upgrade.setUsable(shop.getUpgradeStatus().getMessage());
    }
}
