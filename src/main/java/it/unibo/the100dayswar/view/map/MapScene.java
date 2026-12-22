package it.unibo.the100dayswar.view.map;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import it.unibo.the100dayswar.commons.utilities.api.Position;
import it.unibo.the100dayswar.commons.utilities.impl.PositionImpl;
import it.unibo.the100dayswar.controller.events.TowerShotEvent;
import it.unibo.the100dayswar.view.style.Side;

/**
 * Class that tells what has to be drawn on the map while it passes from a state to the next one.
 * The steps follow the order of the turns: the move of the player, the towers of the bot,
 * the move of the bot and the towers of the player.
 * It does not read the clock: each method receives the current time, in milliseconds.
 */
final class MapScene {
    /** How long a unit takes to reach a cell. */
    static final int MOVE_TIME = 220;

    /** How long a shot takes to reach a soldier. */
    static final int SHOT_TIME = 240;

    /** How long a defeated unit blinks. */
    static final int VANISH_TIME = 360;

    /** How long the damage stays visible. */
    static final int DAMAGE_TIME = 900;

    /** How long a conquered cell flashes. */
    static final int FLASH_TIME = 360;

    private static final int BLINK_TIME = 60;
    private static final double HOP = 0.125;

    private List<CellView> cells;
    private List<Actor> actors;
    private List<Shot> shots;
    private List<Damage> damages;
    private List<Conquest> conquests;
    private long movesEnd;
    private long end;

    /**
     * Constructor of the scene.
     *
     * @param cells the first state of the map
     */
    MapScene(final List<CellView> cells) {
        this.cells = List.copyOf(cells);
        this.damages = List.of();
        settle();
    }

    /**
     * Record that represents a unit to draw.
     *
     * @param unit the view of the unit
     * @param x the x coordinate, in cells
     * @param y the y coordinate, in cells
     */
    record Sprite(UnitView unit, double x, double y) {
    }

    /**
     * Record that represents a shot to draw.
     *
     * @param event the event that describes it
     * @param start when it is shot
     */
    record Shot(TowerShotEvent event, long start) {
        /**
         * Returns the side of the tower.
         *
         * @return the side against the one of the soldier
         */
        Side side() {
            return event.ofHuman() ? Side.BOT : Side.HUMAN;
        }

        /**
         * Returns how much of the path has been covered.
         *
         * @param now the current time
         * @return the part of the path, from 0 to 1
         */
        double progress(final long now) {
            return part(now - start, SHOT_TIME);
        }

        private boolean isFlying(final long now) {
            return now >= start && now < start + SHOT_TIME;
        }
    }

    /**
     * Record that represents the damage dealt to a unit.
     *
     * @param x the x coordinate, in cells
     * @param y the y coordinate, in cells
     * @param amount the damage
     * @param side the side of the unit
     * @param start when the unit has been hit
     */
    record Damage(int x, int y, int amount, Side side, long start) {
        /**
         * Returns for how much of its time the damage has been visible.
         *
         * @param now the current time
         * @return the part of the time, from 0 to 1
         */
        double progress(final long now) {
            return part(now - start, DAMAGE_TIME);
        }
    }

    /**
     * Record that represents a cell that passes to another side.
     *
     * @param before the cell before
     * @param after the cell after
     * @param start when it passes to the other side
     */
    record Conquest(CellView before, CellView after, long start) {
        /**
         * Returns for how much of its time the cell has flashed.
         *
         * @param now the current time
         * @return the part of the time, from 0 to 1
         */
        double progress(final long now) {
            return part(now - start, FLASH_TIME);
        }
    }

    /**
     * Record that represents a unit in a state of the map.
     *
     * @param unit the view of the unit
     * @param x the x coordinate of its cell
     * @param y the y coordinate of its cell
     */
    private record Place(UnitView unit, int x, int y) {
    }

    /**
     * Record that represents what a unit does while the map changes.
     *
     * @param from where it was
     * @param to where it is now, or where it has been defeated
     * @param born true if it was not on the map before
     * @param defeated true if it is not on the map any more
     * @param acting true if it moves, appears or is upgraded
     * @param start when it starts to act
     * @param hit when it is hit
     * @param damage the damage that it receives
     */
    private record Actor(
        Place from,
        Place to,
        boolean born,
        boolean defeated,
        boolean acting,
        long start,
        long hit,
        int damage
    ) {
        private Optional<Sprite> at(final long now) {
            if (born && now < start || defeated && !blinks(now)) {
                return Optional.empty();
            }
            final double progress = acting ? part(now - start, MOVE_TIME) : 1;
            final double hop = acting ? Math.sin(progress * Math.PI) * HOP : 0;
            return Optional.of(new Sprite(
                getUnit(now),
                from.x + (to.x - from.x) * progress,
                from.y + (to.y - from.y) * progress - hop));
        }

        private UnitView getUnit(final long now) {
            if (now < start || defeated && now < hit) {
                return from.unit;
            }
            final int health = to.unit.health();
            return now < hit ? to.unit.withHealth(Math.min(to.unit.maxHealth(), health + damage)) : to.unit;
        }

        private boolean blinks(final long now) {
            return now < hit || now < hit + VANISH_TIME && (now - hit) / BLINK_TIME % 2 == 1;
        }
    }

    /**
     * Record that represents when each step of the turns begins.
     *
     * @param humanMove when the units of the player act
     * @param botShots when the towers of the bot shoot
     * @param botMove when the units of the bot act
     * @param humanShots when the towers of the player shoot
     * @param end when the last step ends
     */
    private record Schedule(long humanMove, long botShots, long botMove, long humanShots, long end) {
        private static Schedule of(final long start, final boolean humanActs, final boolean botShoots,
                final boolean botActs, final boolean humanShoots) {
            final long botShots = start + (humanActs ? MOVE_TIME : 0);
            final long botMove = botShots + (botShoots ? SHOT_TIME : 0);
            final long humanShots = botMove + (botActs ? MOVE_TIME : 0);
            return new Schedule(start, botShots, botMove, humanShots, humanShots + (humanShoots ? SHOT_TIME : 0));
        }
    }

    /**
     * Passes to a new state of the map, leaving out what was still moving.
     *
     * @param state the new state
     * @param events the shots of the towers since the last state
     * @param now the current time
     * @param delay how long to wait before showing the changes
     */
    void update(final List<CellView> state, final List<TowerShotEvent> events, final long now, final long delay) {
        if (state.equals(cells)) {
            return;
        }
        final List<CellView> previous = cells;
        final Map<Object, Place> before = getPlaces(previous);
        final Map<Object, Place> after = getPlaces(state);
        final Map<Object, Place> last = new LinkedHashMap<>();
        before.forEach((unit, place) -> last.put(unit, getDefeatedPlace(place, events)));
        last.putAll(after);
        this.cells = List.copyOf(state);
        settle();
        final Schedule schedule = Schedule.of(now + delay,
            isActing(Side.HUMAN, before, last), events.stream().anyMatch(TowerShotEvent::ofHuman),
            isActing(Side.BOT, before, last), !events.stream().allMatch(TowerShotEvent::ofHuman));
        this.shots = events.stream()
            .map(event -> new Shot(event, event.ofHuman() ? schedule.botShots : schedule.humanShots))
            .toList();
        this.actors = last.entrySet().stream()
            .map(entry -> createActor(before.get(entry.getKey()), entry.getValue(),
                !after.containsKey(entry.getKey()), events, schedule))
            .toList();
        this.damages = Stream.concat(
            damages.stream().filter(damage -> now < damage.start + DAMAGE_TIME),
            actors.stream().filter(actor -> actor.damage > 0).map(actor ->
                new Damage(actor.to.x, actor.to.y, actor.damage, actor.to.unit.side(), actor.hit))).toList();
        this.conquests = createConquests(previous, schedule);
        this.movesEnd = schedule.end;
        this.end = LongStream.of(
            schedule.end,
            actors.stream().filter(Actor::defeated).mapToLong(actor -> actor.hit + VANISH_TIME).max().orElse(0),
            damages.stream().mapToLong(damage -> damage.start + DAMAGE_TIME).max().orElse(0),
            conquests.stream().mapToLong(conquest -> conquest.start + FLASH_TIME).max().orElse(0)).max().orElse(0);
    }

    /**
     * Checks if the units are still acting.
     *
     * @param now the current time
     * @return true if the current state of the map has not been shown yet
     */
    boolean isActing(final long now) {
        return now < this.movesEnd;
    }

    /**
     * Checks if there is still something that changes.
     *
     * @param now the current time
     * @return true if the map has to be drawn again
     */
    boolean isRunning(final long now) {
        return now < this.end;
    }

    /**
     * Returns the current cells.
     *
     * @param now the current time
     * @return the cells, with the owners that they have in this moment
     */
    List<CellView> getCells(final long now) {
        final Map<CellView, CellView> notConquered = new HashMap<>();
        conquests.stream().filter(conquest -> now < conquest.start)
            .forEach(conquest -> notConquered.put(conquest.after, conquest.before));
        return cells.stream().map(cell -> notConquered.getOrDefault(cell, cell)).toList();
    }

    /**
     * Returns the units to draw, from the furthest to the nearest.
     *
     * @param now the current time
     * @return the units with their current position
     */
    List<Sprite> getSprites(final long now) {
        return actors.stream()
            .map(actor -> actor.at(now))
            .flatMap(Optional::stream)
            .sorted(Comparator.comparingDouble(Sprite::y))
            .toList();
    }

    /**
     * Returns the shots that have not reached the soldiers yet.
     *
     * @param now the current time
     * @return the shots
     */
    List<Shot> getShots(final long now) {
        return shots.stream().filter(shot -> shot.isFlying(now)).toList();
    }

    /**
     * Returns the shots that have reached the soldiers in a period of time.
     *
     * @param from the beginning of the period
     * @param to the end of the period, included
     * @return the events of the shots
     */
    List<TowerShotEvent> getHits(final long from, final long to) {
        return shots.stream()
            .filter(shot -> shot.start + SHOT_TIME > from && shot.start + SHOT_TIME <= to)
            .map(Shot::event)
            .toList();
    }

    /**
     * Returns the damages to show.
     *
     * @param now the current time
     * @return the damages
     */
    List<Damage> getDamages(final long now) {
        return damages.stream().filter(damage -> now >= damage.start && now < damage.start + DAMAGE_TIME).toList();
    }

    /**
     * Returns the cells that have just been conquered.
     *
     * @param now the current time
     * @return the conquests
     */
    List<Conquest> getConquests(final long now) {
        return conquests.stream()
            .filter(conquest -> now >= conquest.start && now < conquest.start + FLASH_TIME)
            .toList();
    }

    /**
     * Returns the cells whose bonus has been taken in a period of time.
     *
     * @param from the beginning of the period
     * @param to the end of the period, included
     * @return the cells
     */
    List<CellView> getBonuses(final long from, final long to) {
        return conquests.stream()
            .filter(conquest -> conquest.start > from && conquest.start <= to)
            .filter(conquest -> conquest.after.bonusTaken() && !conquest.before.bonusTaken())
            .map(Conquest::after)
            .toList();
    }

    /**
     * Leaves each unit still in its cell.
     */
    private void settle() {
        this.actors = getPlaces(cells).values().stream()
            .map(place -> new Actor(place, place, false, false, false, 0, 0, 0))
            .toList();
        this.shots = List.of();
        this.conquests = List.of();
        this.movesEnd = 0;
        this.end = 0;
    }

    private static Actor createActor(final Place before, final Place last, final boolean defeated,
            final List<TowerShotEvent> events, final Schedule schedule) {
        final boolean human = last.unit.side() == Side.HUMAN;
        final List<TowerShotEvent> hits = getHits(last.unit, events);
        final Place from = before == null ? last : before;
        final int damage;
        if (!hits.isEmpty()) {
            damage = hits.stream().mapToInt(TowerShotEvent::damage).sum();
        } else if (from.unit.soldier() || from.unit.level() != last.unit.level()) {
            // The soldiers are defeated by the dice, not by a damage
            damage = 0;
        } else {
            damage = Math.max(0, from.unit.health() - last.unit.health());
        }
        final long hit = (human ? schedule.botShots : schedule.humanShots) + SHOT_TIME;
        return new Actor(from, last, before == null, defeated, before == null || hasActed(before, last),
            human ? schedule.humanMove : schedule.botMove,
            hits.isEmpty() ? schedule.humanMove : hit, damage);
    }

    /**
     * Returns the last place of a unit that is not on the map any more: it could have moved before being hit.
     *
     * @param place the place in the previous state
     * @param events the shots of the towers
     * @return the place in which it has been defeated
     */
    private static Place getDefeatedPlace(final Place place, final List<TowerShotEvent> events) {
        final UnitView defeated = place.unit.withHealth(0);
        return getHits(place.unit, events).stream().findFirst()
            .map(shot -> new Place(defeated, shot.target().getX(), shot.target().getY()))
            .orElseGet(() -> new Place(defeated, place.x, place.y));
    }

    private static List<TowerShotEvent> getHits(final UnitView unit, final List<TowerShotEvent> events) {
        return events.stream().filter(shot -> shot.soldier().equals(unit.unit())).toList();
    }

    private List<Conquest> createConquests(final List<CellView> previous, final Schedule schedule) {
        final Map<Position, CellView> old = new HashMap<>();
        previous.forEach(cell -> old.put(new PositionImpl(cell.x(), cell.y()), cell));
        final List<Conquest> result = new ArrayList<>();
        for (final CellView cell : cells) {
            final CellView before = old.getOrDefault(new PositionImpl(cell.x(), cell.y()), cell);
            if (before.owner() != cell.owner() || before.bonusTaken() != cell.bonusTaken()) {
                final long move = cell.owner() == Side.BOT ? schedule.botMove : schedule.humanMove;
                result.add(new Conquest(before, cell, move + MOVE_TIME));
            }
        }
        return result;
    }

    private static boolean isActing(final Side side, final Map<Object, Place> before, final Map<Object, Place> last) {
        return last.entrySet().stream()
            .filter(entry -> entry.getValue().unit.side() == side)
            .anyMatch(entry -> !before.containsKey(entry.getKey())
                || hasActed(before.get(entry.getKey()), entry.getValue()));
    }

    private static boolean hasActed(final Place before, final Place after) {
        return before.x != after.x || before.y != after.y || before.unit.level() != after.unit.level();
    }

    private static Map<Object, Place> getPlaces(final List<CellView> state) {
        final Map<Object, Place> places = new LinkedHashMap<>();
        state.forEach(cell -> cell.unit()
            .ifPresent(unit -> places.put(unit.unit(), new Place(unit, cell.x(), cell.y()))));
        return places;
    }

    private static double part(final long time, final int duration) {
        return Math.max(0, Math.min(1, (double) time / duration));
    }
}
