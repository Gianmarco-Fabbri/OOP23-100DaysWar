package it.unibo.the100dayswar.model.pathfinder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unibo.the100dayswar.commons.utilities.impl.PositionImpl;
import it.unibo.the100dayswar.model.cell.api.Cell;
import it.unibo.the100dayswar.model.cell.impl.CellImpl;
import it.unibo.the100dayswar.model.pathfinder.impl.BfsPathFinder;
import it.unibo.the100dayswar.model.player.impl.HumanPlayerImpl;
import it.unibo.the100dayswar.model.soldier.impl.SoldierImpl;

/**
 * Test suite for BfsPathFinder, that uses a map of 2 rows.
 */
class BfsPathFinderTest {
    private static final int COLUMNS = 3;

    private List<Cell> firstRow;
    private List<Cell> secondRow;

    /**
     * Set up a map in which all the cells are free.
     */
    @BeforeEach
    void setUp() {
        firstRow = createRow(0);
        secondRow = createRow(1);
    }

    /**
     * Test that the path is the shortest one.
     */
    @Test
    void testShortestPath() {
        assertEquals(firstRow, findPath(), "The path should cross only the first row.");
    }

    /**
     * Test that the path reaches its destination even if there is a unit on it.
     */
    @Test
    void testPathToOccupiedDestination() {
        occupy(firstRow.get(COLUMNS - 1));
        assertEquals(firstRow, findPath(), "The path should reach the occupied cell.");
    }

    /**
     * Test that the path avoids all the other occupied cells.
     */
    @Test
    void testPathAvoidsOccupiedCells() {
        occupy(firstRow.get(1));
        assertEquals(List.of(firstRow.get(0), secondRow.get(0), secondRow.get(1), secondRow.get(2), firstRow.get(2)),
                findPath(), "The path should cross the second row.");
    }

    /**
     * Test that the path is empty if the occupied cells separate the start from the destination.
     */
    @Test
    void testMissingPath() {
        occupy(firstRow.get(1));
        occupy(secondRow.get(1));
        assertTrue(findPath().isEmpty(), "There should not be any path.");
    }

    /**
     * Finds the path between the first and the last cell of the first row.
     *
     * @return the path
     */
    private List<Cell> findPath() {
        final Set<Cell> cells = Stream.of(firstRow, secondRow)
                .flatMap(List::stream)
                .collect(Collectors.toSet());
        return new BfsPathFinder(cells).findPath(firstRow.get(0), firstRow.get(COLUMNS - 1));
    }

    /**
     * Places a soldier on a cell.
     *
     * @param cell the cell to occupy
     */
    private void occupy(final Cell cell) {
        cell.setOccupation(Optional.of(new SoldierImpl(new HumanPlayerImpl("TestPlayer", cell))));
    }

    /**
     * Creates a row of free cells.
     *
     * @param y the y coordinate of the row
     * @return the cells of the row
     */
    private List<Cell> createRow(final int y) {
        return IntStream.range(0, COLUMNS)
                .mapToObj(x -> new CellImpl(new PositionImpl(x, y), true, false))
                .collect(Collectors.toList());
    }
}
