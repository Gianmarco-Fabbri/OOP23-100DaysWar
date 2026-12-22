package it.unibo.the100dayswar.view.map;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import it.unibo.the100dayswar.commons.utilities.api.Position;
import it.unibo.the100dayswar.commons.utilities.impl.PositionImpl;
import it.unibo.the100dayswar.view.style.PixelPainter;
import it.unibo.the100dayswar.view.style.PixelPictures;
import it.unibo.the100dayswar.view.style.PixelStyle;
import it.unibo.the100dayswar.view.style.Side;

/**
 * Class that draws what is on the map, with sizes that depend on the one of the cells.
 */
final class MapPainter {
    private static final int SQUARES_OF_A_CELL = 36;
    private static final int VEIL_OPACITY = 78;
    private static final int BORDER_OPACITY = 215;
    private static final int MARK_OPACITY = 70;
    private static final int LINE_OPACITY = 230;
    private static final double LOW_HEALTH = 0.3;
    private static final double GOOD_HEALTH = 0.6;
    private static final double FLASH_OPACITY = 0.7;
    private static final double FADING = 0.7;
    private static final Color GRID = new Color(20, 50, 10, 60);
    private static final Color SHADOW = new Color(20, 30, 10, 90);
    private static final Color LOST_HEALTH = new Color(0x5A1F1A);
    private static final Color FULL_HEALTH = new Color(0x7CC653);
    private static final Color MARK = new Color(0xFFF6C8);
    private static final int CORNER_THICKNESS = 3;
    private static final int SPRITE_MARGIN = 5;
    private static final int BAR_BOTTOM = 6;
    private static final int BAR_SIDE = 6;
    private static final int LEVEL_MARGIN = 3;
    private static final int SHOT_TRAIL = 3;
    private static final double TRAIL_STEP = 0.09;

    private final Graphics2D graphics;
    private final int cell;
    private final int dot;

    /**
     * Constructor of the painter.
     *
     * @param graphics the graphics, whose origin is the first cell
     * @param cell the side of the cells
     */
    MapPainter(final Graphics2D graphics, final int cell) {
        this.graphics = graphics;
        this.cell = cell;
        this.dot = Math.max(PixelStyle.SQUARE, cell / SQUARES_OF_A_CELL);
    }

    /**
     * Draws a veil on the cells of the players and a line along the border of the territories.
     *
     * @param cells the cells of the map
     */
    void paintTerritories(final List<CellView> cells) {
        final Map<Position, Side> owners = new HashMap<>();
        cells.forEach(view -> owners.put(new PositionImpl(view.x(), view.y()), view.owner()));
        for (final CellView view : cells) {
            if (view.owner() != Side.NONE) {
                final int x = view.x() * cell;
                final int y = view.y() * cell;
                final int line = dot + 1;
                graphics.setColor(withOpacity(view.owner().getMapColor(), VEIL_OPACITY));
                graphics.fillRect(x, y, cell, cell);
                graphics.setColor(withOpacity(view.owner().getMapColor(), BORDER_OPACITY));
                if (owners.get(new PositionImpl(view.x() - 1, view.y())) != view.owner()) {
                    graphics.fillRect(x, y, line, cell);
                }
                if (owners.get(new PositionImpl(view.x() + 1, view.y())) != view.owner()) {
                    graphics.fillRect(x + cell - line, y, line, cell);
                }
                if (owners.get(new PositionImpl(view.x(), view.y() - 1)) != view.owner()) {
                    graphics.fillRect(x, y, cell, line);
                }
                if (owners.get(new PositionImpl(view.x(), view.y() + 1)) != view.owner()) {
                    graphics.fillRect(x, y + cell - line, cell, line);
                }
            }
        }
    }

    /**
     * Draws the lines between the cells.
     *
     * @param columns the number of columns
     * @param rows the number of rows
     */
    void paintGrid(final int columns, final int rows) {
        graphics.setColor(GRID);
        for (int x = 1; x < columns; x++) {
            graphics.fillRect(x * cell, 0, 1, rows * cell);
        }
        for (int y = 1; y < rows; y++) {
            graphics.fillRect(0, y * cell, columns * cell, 1);
        }
    }

    /**
     * Draws the house or the rock of a cell.
     *
     * @param view the cell
     */
    void paintTerrain(final CellView view) {
        view.terrain().getImagePath().ifPresent(path -> {
            final int side = cell - 2 * dot;
            final Graphics2D place = (Graphics2D) graphics.create();
            place.translate(view.x() * cell + dot, view.y() * cell + dot);
            // The rocks are always the same, about half of them are mirrored
            if (view.terrain() == Terrain.OBSTACLE && (view.x() + view.y() * 3) % 4 < 2) {
                place.translate(side, 0);
                place.scale(-1, 1);
            }
            PixelPictures.picture(path, side).paintIcon(null, place, 0, 0);
            place.dispose();
        });
    }

    /**
     * Marks a cell to which the selected soldier can move.
     *
     * @param position the position of the cell
     */
    void paintReachable(final Position position) {
        final int inset = CORNER_THICKNESS * dot;
        final int x = position.getX() * cell + inset;
        final int y = position.getY() * cell + inset;
        final int side = cell - 2 * inset;
        graphics.setColor(withOpacity(MARK, MARK_OPACITY));
        graphics.fillRect(x, y, side, side);
        graphics.setColor(withOpacity(MARK, LINE_OPACITY));
        final int dash = 2 * dot;
        // The dashes are centered, so that they are the same on the four sides
        final int dashes = (side / dash + 1) / 2;
        final int start = (side - (2 * dashes - 1) * dash) / 2;
        for (int i = 0; i < dashes; i++) {
            final int along = start + 2 * i * dash;
            graphics.fillRect(x + along, y, dash, dot);
            graphics.fillRect(x + along, y + side - dot, dash, dot);
            graphics.fillRect(x, y + along, dot, dash);
            graphics.fillRect(x + side - dot, y + along, dot, dash);
        }
    }

    /**
     * Draws the corners of a cell.
     *
     * @param position the position of the cell
     * @param color the color
     */
    void paintCorners(final Position position, final Color color) {
        final int x = position.getX() * cell;
        final int y = position.getY() * cell;
        final int arm = cell / 4;
        paintCorners(x, y, cell, arm + dot, CORNER_THICKNESS * dot, PixelStyle.INK);
        final int inset = dot / 2;
        paintCorners(x + inset, y + inset, cell - 2 * inset, arm, 2 * dot, color);
    }

    private void paintCorners(final int x, final int y, final int side, final int arm, final int thickness, final Color color) {
        graphics.setColor(color);
        for (final int left : new int[] {x, x + side - arm}) {
            graphics.fillRect(left, y, arm, thickness);
            graphics.fillRect(left, y + side - thickness, arm, thickness);
        }
        for (final int top : new int[] {y, y + side - arm}) {
            graphics.fillRect(x, top, thickness, arm);
            graphics.fillRect(x + side - thickness, top, thickness, arm);
        }
    }

    /**
     * Draws a unit with its shadow, its health and its level.
     *
     * @param sprite the unit
     */
    void paintUnit(final MapScene.Sprite sprite) {
        final int x = (int) Math.round(sprite.x() * cell);
        final int y = (int) Math.round(sprite.y() * cell);
        final int width = cell * 3 / (4 + 1);
        final int bottom = y + cell - BAR_BOTTOM * dot;
        graphics.setColor(SHADOW);
        graphics.fillRect(x + (cell - width) / 2, bottom - dot, width, CORNER_THICKNESS * dot);
        graphics.fillRect(x + (cell - width) / 2 + 2 * dot, bottom - 2 * dot, width - 4 * dot, SPRITE_MARGIN * dot);
        final int side = cell - SPRITE_MARGIN * dot;
        PixelPictures.picture(sprite.unit().imagePath(), side).paintIcon(null, graphics, x + (cell - side) / 2, y + 1);
        paintHealth(sprite.unit(), x + BAR_SIDE * dot, bottom, cell - 2 * BAR_SIDE * dot);
        for (int i = 0; i < sprite.unit().level(); i++) {
            graphics.setColor(PixelStyle.INK);
            graphics.fillRect(x + LEVEL_MARGIN * dot + i * 4 * dot, y + LEVEL_MARGIN * dot, 4 * dot, 4 * dot);
            graphics.setColor(PixelStyle.YELLOW);
            graphics.fillRect(x + (LEVEL_MARGIN + 1) * dot + i * 4 * dot, y + (LEVEL_MARGIN + 1) * dot, 2 * dot, 2 * dot);
        }
    }

    private void paintHealth(final UnitView unit, final int x, final int y, final int width) {
        final double health = Math.max(0, Math.min(1, (double) unit.health() / unit.maxHealth()));
        final Color color;
        if (health > GOOD_HEALTH) {
            color = FULL_HEALTH;
        } else {
            color = health > LOW_HEALTH ? PixelStyle.YELLOW : PixelStyle.RED;
        }
        graphics.setColor(PixelStyle.INK);
        graphics.fillRect(x, y, width, 4 * dot);
        graphics.setColor(LOST_HEALTH);
        graphics.fillRect(x + dot, y + dot, width - 2 * dot, 2 * dot);
        graphics.setColor(color);
        final int left = (int) ((width - 2 * dot) * health);
        graphics.fillRect(x + dot, y + dot, health > 0 ? Math.max(dot, left) : 0, 2 * dot);
    }

    /**
     * Draws the flash of a conquered cell.
     *
     * @param conquest the conquest
     * @param now the current time
     */
    void paintConquest(final MapScene.Conquest conquest, final long now) {
        final Graphics2D flash = (Graphics2D) graphics.create();
        flash.setComposite(AlphaComposite.SrcOver.derive((float) ((1 - conquest.progress(now)) * FLASH_OPACITY)));
        flash.setColor(MARK);
        flash.fillRect(conquest.after().x() * cell, conquest.after().y() * cell, cell, cell);
        flash.dispose();
    }

    /**
     * Draws the shot of a tower, with its trail.
     *
     * @param shot the shot
     * @param now the current time
     */
    void paintShot(final MapScene.Shot shot, final long now) {
        final Position from = shot.event().tower();
        final Position to = shot.event().target();
        for (int i = SHOT_TRAIL; i >= 0; i--) {
            final double progress = shot.progress(now) - i * TRAIL_STEP;
            if (progress >= 0) {
                final int x = getMiddle(from.getX(), to.getX(), progress);
                final int y = getMiddle(from.getY(), to.getY(), progress);
                final int radius = (SHOT_TRAIL + 1 - i) * dot;
                graphics.setColor(i == 0 ? PixelStyle.INK : shot.side().getMapColor());
                graphics.fillRect(x - radius, y - radius / 2, 2 * radius, radius);
                graphics.fillRect(x - radius / 2, y - radius, radius, 2 * radius);
                if (i == 0) {
                    graphics.setColor(PixelStyle.YELLOW);
                    graphics.fillRect(x - radius / 2, y - radius / 2, radius, radius);
                }
            }
        }
    }

    private int getMiddle(final int from, final int to, final double progress) {
        return (int) ((from + (to - from) * progress + 0.5) * cell);
    }

    /**
     * Writes the damage that rises from a unit.
     *
     * @param damage the damage
     * @param now the current time
     */
    void paintDamage(final MapScene.Damage damage, final long now) {
        final String text = "-" + damage.amount();
        final double progress = damage.progress(now);
        final int x = damage.x() * cell + (cell - PixelPainter.textWidth(graphics, text, 2)) / 2;
        // The cells of the first row have no space above them
        final int y = Math.max(dot, (int) ((damage.y() + (1 - progress) / 4) * cell));
        final Graphics2D faded = (Graphics2D) graphics.create();
        final double opacity = progress < FADING ? 1 : (1 - progress) / (1 - FADING);
        faded.setComposite(AlphaComposite.SrcOver.derive((float) opacity));
        for (int i = -1; i <= 1; i += 2) {
            PixelPainter.text(faded, text, x + i * PixelStyle.SQUARE, y, 2, PixelStyle.INK);
            PixelPainter.text(faded, text, x, y + i * PixelStyle.SQUARE, 2, PixelStyle.INK);
        }
        PixelPainter.text(faded, text, x, y, 2, damage.side() == Side.HUMAN ? PixelStyle.RED : PixelStyle.YELLOW);
        faded.dispose();
    }

    private static Color withOpacity(final Color color, final int opacity) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), opacity);
    }
}
