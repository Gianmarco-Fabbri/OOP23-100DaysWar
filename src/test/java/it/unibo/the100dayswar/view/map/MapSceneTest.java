package it.unibo.the100dayswar.view.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.commons.utilities.impl.PositionImpl;
import it.unibo.the100dayswar.controller.events.TowerShotEvent;
import it.unibo.the100dayswar.view.style.Side;

/**
 * Test suite for MapScene, in which the time is decided by the tests.
 */
class MapSceneTest {
    private static final long START = 1000;
    private static final int SIZE = 4;
    private static final int FULL_HEALTH = 200;
    private static final int DAMAGE = 50;
    private static final String SOLDIER = "soldier";
    private static final String TOWER = "tower";
    private static final String ENEMY = "enemy soldier";
    private static final String ENEMY_TOWER = "enemy tower";

    private final UnitView soldier = createSoldier(SOLDIER, Side.HUMAN);
    private final UnitView enemy = createSoldier(ENEMY, Side.BOT);

    /**
     * Test that a soldier crosses the space between its old cell and the new one.
     */
    @Test
    void testMovement() {
        final MapScene scene = new MapScene(createMap(createCell(0, 0, soldier)));
        assertFalse(scene.isRunning(START));
        scene.update(createMap(createCell(1, 0, soldier)), List.of(), START, 0);

        assertEquals(0, getSprite(scene, SOLDIER, START).orElseThrow().x());
        final double middle = getSprite(scene, SOLDIER, START + MapScene.MOVE_TIME / 2).orElseThrow().x();
        assertTrue(middle > 0 && middle < 1, "The soldier should be between the two cells: " + middle);
        assertTrue(scene.isActing(START + MapScene.MOVE_TIME - 1));

        assertEquals(1, getSprite(scene, SOLDIER, START + MapScene.MOVE_TIME).orElseThrow().x());
        assertFalse(scene.isActing(START + MapScene.MOVE_TIME));
        assertFalse(scene.isRunning(START + MapScene.MOVE_TIME));
    }

    /**
     * Test that the two moves and the shots of the towers are shown in the same order in which they happen.
     */
    @Test
    void testOrderOfTheTurns() {
        final CellView tower = createCell(0, 3, createTower(TOWER, Side.HUMAN, FULL_HEALTH));
        final CellView enemyTower = createCell(3, 0, createTower(ENEMY_TOWER, Side.BOT, FULL_HEALTH));
        final TowerShotEvent enemyShot = createShot(SOLDIER, enemyTower, 1, 0, FULL_HEALTH - DAMAGE);
        final TowerShotEvent shot = createShot(ENEMY, tower, 2, 3, FULL_HEALTH - DAMAGE);
        final MapScene scene = new MapScene(createMap(
                createCell(0, 0, soldier), createCell(3, 3, enemy), tower, enemyTower));
        scene.update(createMap(
                createCell(1, 0, soldier.withHealth(FULL_HEALTH - DAMAGE)),
                createCell(2, 3, enemy.withHealth(FULL_HEALTH - DAMAGE)), tower, enemyTower),
                List.of(enemyShot, shot), START, 0);

        final long firstShot = START + MapScene.MOVE_TIME;
        assertTrue(scene.getShots(firstShot - 1).isEmpty());
        assertEquals(List.of(enemyShot), scene.getShots(firstShot).stream().map(MapScene.Shot::event).toList());
        assertEquals(Side.BOT, scene.getShots(firstShot).get(0).side());
        assertEquals(FULL_HEALTH, getSprite(scene, SOLDIER, firstShot).orElseThrow().unit().health());

        final long enemyMove = firstShot + MapScene.SHOT_TIME;
        assertEquals(List.of(enemyShot), scene.getHits(START, enemyMove));
        assertEquals(FULL_HEALTH - DAMAGE, getSprite(scene, SOLDIER, enemyMove).orElseThrow().unit().health());
        assertEquals(List.of(DAMAGE), scene.getDamages(enemyMove).stream().map(MapScene.Damage::amount).toList());
        assertEquals(3, getSprite(scene, ENEMY, enemyMove).orElseThrow().x());

        final long secondShot = enemyMove + MapScene.MOVE_TIME;
        assertEquals(2, getSprite(scene, ENEMY, secondShot).orElseThrow().x());
        assertEquals(FULL_HEALTH, getSprite(scene, ENEMY, secondShot).orElseThrow().unit().health());
        assertEquals(List.of(shot), scene.getShots(secondShot).stream().map(MapScene.Shot::event).toList());

        final long end = secondShot + MapScene.SHOT_TIME;
        assertTrue(scene.isActing(end - 1));
        assertFalse(scene.isActing(end));
        assertEquals(FULL_HEALTH - DAMAGE, getSprite(scene, ENEMY, end).orElseThrow().unit().health());
        assertEquals(List.of(shot), scene.getHits(enemyMove, end));
    }

    /**
     * Test that a soldier defeated by a tower is seen until the shot reaches it, in the cell where it was going.
     */
    @Test
    void testDefeatedAfterMoving() {
        final CellView tower = createCell(0, 3, createTower(TOWER, Side.HUMAN, FULL_HEALTH));
        final MapScene scene = new MapScene(createMap(createCell(3, 3, enemy), tower));
        scene.update(createMap(tower), List.of(createShot(ENEMY, tower, 2, 3, 0)), START, 0);

        assertEquals(3, getSprite(scene, ENEMY, START).orElseThrow().x());
        assertEquals(2, getSprite(scene, ENEMY, START + MapScene.MOVE_TIME).orElseThrow().x());
        final long hit = START + MapScene.MOVE_TIME + MapScene.SHOT_TIME;
        assertTrue(getSprite(scene, ENEMY, hit - 1).isPresent());
        assertTrue(getSprite(scene, ENEMY, hit + MapScene.VANISH_TIME).isEmpty());
        assertTrue(scene.isRunning(hit + MapScene.VANISH_TIME - 1));
    }

    /**
     * Test that the loser of a fight stays on the map until the dice stop.
     */
    @Test
    void testDefeatedAfterTheDice() {
        final long delay = 700;
        final CellView winner = createCell(0, 0, soldier);
        final MapScene scene = new MapScene(createMap(winner, createCell(1, 0, enemy)));
        scene.update(createMap(winner), List.of(), START, delay);
        assertTrue(getSprite(scene, ENEMY, START).isPresent());
        assertTrue(getSprite(scene, ENEMY, START + delay - 1).isPresent());
        assertTrue(getSprite(scene, ENEMY, START + delay + MapScene.VANISH_TIME).isEmpty());
        assertTrue(scene.getDamages(START + delay).isEmpty(), "The dice do not deal any damage.");
    }

    /**
     * Test that the damage dealt by a soldier to a tower stays visible for a while.
     */
    @Test
    void testDamageOfATower() {
        final MapScene scene = new MapScene(createMap(createCell(1, 1, createTower(ENEMY_TOWER, Side.BOT, FULL_HEALTH))));
        final UnitView damaged = createTower(ENEMY_TOWER, Side.BOT, FULL_HEALTH - DAMAGE);
        scene.update(createMap(createCell(1, 1, damaged)), List.of(), START, 0);
        assertEquals(List.of(new MapScene.Damage(1, 1, DAMAGE, Side.BOT, START)), scene.getDamages(START));
        assertEquals(FULL_HEALTH - DAMAGE, getSprite(scene, ENEMY_TOWER, START).orElseThrow().unit().health());
        assertTrue(scene.getDamages(START + MapScene.DAMAGE_TIME).isEmpty());
    }

    /**
     * Test that a unit that has just been bought appears after what is still being shown.
     */
    @Test
    void testNewUnit() {
        final long delay = 100;
        final MapScene scene = new MapScene(createMap());
        scene.update(createMap(createCell(0, 0, soldier)), List.of(), START, delay);
        assertTrue(getSprite(scene, SOLDIER, START + delay - 1).isEmpty());
        assertEquals(0, getSprite(scene, SOLDIER, START + delay).orElseThrow().x());
    }

    /**
     * Test that a cell changes owner and gives its bonus only when the soldier reaches it.
     */
    @Test
    void testConquest() {
        final CellView before = new CellView(1, 0, Terrain.GRASS, Side.NONE, Optional.empty(), false);
        final CellView after = new CellView(1, 0, Terrain.GRASS, Side.HUMAN, Optional.of(soldier), true);
        final MapScene scene = new MapScene(createMap(createCell(0, 0, soldier), before));
        scene.update(createMap(after), List.of(), START, 0);

        final long arrival = START + MapScene.MOVE_TIME;
        assertTrue(scene.getCells(arrival - 1).contains(before));
        assertTrue(scene.getConquests(arrival - 1).isEmpty());
        assertTrue(scene.getBonuses(START, arrival - 1).isEmpty());

        assertTrue(scene.getCells(arrival).contains(after));
        assertEquals(List.of(new MapScene.Conquest(before, after, arrival)), scene.getConquests(arrival));
        assertEquals(List.of(after), scene.getBonuses(arrival - 1, arrival));

        assertTrue(scene.getBonuses(arrival, arrival + MapScene.FLASH_TIME).isEmpty(), "The bonus should be given once.");
        assertTrue(scene.getConquests(arrival + MapScene.FLASH_TIME).isEmpty());
        assertFalse(scene.isRunning(arrival + MapScene.FLASH_TIME));
    }

    /**
     * Test that a movement goes on if the state of the map does not change, for example when the player selects a cell.
     */
    @Test
    void testSameState() {
        final List<CellView> state = createMap(createCell(1, 0, soldier));
        final MapScene scene = new MapScene(createMap(createCell(0, 0, soldier)));
        scene.update(state, List.of(), START, 0);
        final long middle = START + MapScene.MOVE_TIME / 2;
        final Optional<MapScene.Sprite> sprite = getSprite(scene, SOLDIER, middle);
        scene.update(state, List.of(), middle, 0);
        assertEquals(sprite, getSprite(scene, SOLDIER, middle));
        assertFalse(scene.isRunning(START + MapScene.MOVE_TIME));
    }

    /**
     * Test that a new state leaves out what was still moving.
     */
    @Test
    void testNewStateDuringAMovement() {
        final MapScene scene = new MapScene(createMap(createCell(0, 0, soldier)));
        scene.update(createMap(createCell(1, 0, soldier)), List.of(), START, 0);
        scene.update(createMap(createCell(2, 0, soldier)), List.of(), START + 1, 0);
        assertEquals(1, getSprite(scene, SOLDIER, START + 1).orElseThrow().x());
        assertEquals(2, getSprite(scene, SOLDIER, START + 1 + MapScene.MOVE_TIME).orElseThrow().x());
    }

    /**
     * Returns the unit drawn in a moment.
     *
     * @param scene the scene
     * @param name the name of the unit
     * @param now the current time
     * @return the unit with its position, empty if it is not drawn
     */
    private Optional<MapScene.Sprite> getSprite(final MapScene scene, final String name, final long now) {
        return scene.getSprites(now).stream().filter(sprite -> sprite.unit().unit().equals(name)).findFirst();
    }

    /**
     * Creates a state of the map.
     *
     * @param changed the cells that are not empty
     * @return the state
     */
    private List<CellView> createMap(final CellView... changed) {
        final List<CellView> cells = new ArrayList<>();
        for (int i = 0; i < SIZE * SIZE; i++) {
            cells.add(new CellView(i % SIZE, i / SIZE, Terrain.GRASS, Side.NONE, Optional.empty(), false));
        }
        for (final CellView cell : changed) {
            cells.set(cell.y() * SIZE + cell.x(), cell);
        }
        return cells;
    }

    /**
     * Creates a cell without an owner, so that the movements do not conquer it.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @param unit the unit on the cell
     * @return the cell
     */
    private CellView createCell(final int x, final int y, final UnitView unit) {
        return new CellView(x, y, Terrain.GRASS, Side.NONE, Optional.of(unit), false);
    }

    private UnitView createSoldier(final String name, final Side side) {
        return new UnitView(name, true, "", side, 1, FULL_HEALTH, FULL_HEALTH);
    }

    private UnitView createTower(final String name, final Side side, final int health) {
        return new UnitView(name, false, "", side, 1, health, FULL_HEALTH);
    }

    /**
     * Creates the shot of a tower.
     *
     * @param target the soldier that has been hit
     * @param tower the cell of the tower
     * @param x the x coordinate of the soldier
     * @param y the y coordinate of the soldier
     * @param health the health left to the soldier
     * @return the event of the shot
     */
    private TowerShotEvent createShot(final String target, final CellView tower, final int x, final int y, final int health) {
        return new TowerShotEvent(target, SOLDIER.equals(target), new PositionImpl(tower.x(), tower.y()),
                new PositionImpl(x, y), DAMAGE, health);
    }
}
