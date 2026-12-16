package cn.edu.gtiit.game2048;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Sample tests for {@link Cell}. Extend this class with your own tests (Phase 2).
 */
@DisplayName("Cell")
class CellTest {

    @Test
    @DisplayName("a cell with value 0 is empty and equals Cell.EMPTY")
    void cellWithValueZeroIsEmpty() {
        Cell cell = new Cell(0);
        assertTrue(cell.isEmpty());
        assertEquals(0, cell.getValue());
        assertEquals(Cell.EMPTY, cell);
    }

    @Test
    @DisplayName("a cell with value 2 is not empty")
    void cellWithValueTwoIsNotEmpty() {
        Cell cell = new Cell(2);
        assertFalse(cell.isEmpty());
        assertEquals(2, cell.getValue());
    }

    // TODO (Phase 2): add your own tests, at least one per public method of Cell.


    //-------- constructor --------
    @Test
    @DisplayName("constructor rejects a negative value")
    void constructorRejectsNegativeValue(){
        assertThrows(IllegalArgumentException.class, () -> new Cell(-1));
    }

    @Test
    @DisplayName("constructor rejects a positive value that is not a power of two")
    void constructorRejectsNonPowerOfTwo(){
        assertThrows(IllegalArgumentException.class, () -> new Cell(3));
        assertThrows(IllegalArgumentException.class, () -> new Cell(6));
    }


    //-------- canMergeValues --------

    @Test
    @DisplayName("cells with different values cannot merge")
    void cannotMergeCellsWithDifferentValue() {
        assertFalse(new Cell(2).canMergeWith(new Cell(4)));
        assertThrows(IllegalArgumentException.class, () -> new Cell(2).mergeWith(new Cell(4)));
    }

    @Test
    @DisplayName("an empty cell cannot merge")
    void cannotMergeEmptyCells() {
        assertFalse(new Cell(0).canMergeWith(new Cell(4)));
        assertFalse(new Cell(4).canMergeWith(new Cell(0)));
        assertFalse(new Cell(0).canMergeWith(new Cell(0)));
    }


    //-------- mergeValues --------
    @Test
    @DisplayName("Merging with null throw NullPointerException")
    void mergeWithNull(){
        assertThrows(NullPointerException.class, () -> new Cell(2).mergeWith(null));
        assertThrows(NullPointerException.class, () -> new Cell(2).canMergeWith(null));
    }

    @Test
    @DisplayName("merging two 2^30 cells throws because the result does not fit in an int")
    void mergingValuesOverflow(){
        assertThrows(IllegalArgumentException.class, () -> new Cell(1<<30).mergeWith(new Cell(1<<30)));
        assertTrue(new Cell(1<<30).canMergeWith(new Cell(1<<30)));
    }


    //-------- equals + hashCode --------

    @Test
    @DisplayName("Two cells are equal if and only if they have the same value")
    void equality(){
        Cell c = new Cell(4);
        assertTrue(c.equals(c));
        assertTrue(c.equals(new Cell(4)));
        assertTrue(c.hashCode() == new Cell(4).hashCode());
        assertFalse(c.equals(new Cell(8)));
        assertFalse(c.equals(null));
        assertNotEquals(new Cell(4), "4");
    }


    //-------- toString --------

    @Test
    @DisplayName("toString is dot for an empty cell, otherwise the value")
    void toStringIsDotOrValue() {
        assertEquals(".", new Cell(0).toString());
        assertEquals("2", new Cell(2).toString());
        assertEquals("128", new Cell(128).toString());
    }
}
