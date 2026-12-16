package cn.edu.gtiit.game2048;

import cn.edu.gtiit.game2048.Board.Position;
import cn.edu.gtiit.game2048.Board.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Sample tests for {@link Board}. Extend this class with your own tests (Phase 2).
 *
 * <p>Tip: {@link Board#of(int[][])} builds a board with exactly the cells you want and no
 * random tiles, so the expected result of a move is fully determined.
 */
@DisplayName("Board")
class BoardTest {

    /** Returns the values of all cells of a board, row by row. */
    private static int[][] valuesOf(Board board) {
        int n = board.getSize();
        int[][] values = new int[n][n];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                values[r][c] = board.getCell(r, c).getValue();
            }
        }
        return values;
    }

    @Test
    @DisplayName("Board.of creates a board with exactly the given cells and score 0")
    void ofCreatesTheGivenBoard() {
        int[][] values = {
                {2, 0, 0, 0},
                {0, 4, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 8},
        };
        Board board = Board.of(values);
        assertEquals(4, board.getSize());
        assertEquals(0, board.getScore());
        assertArrayEquals(values, valuesOf(board));
    }


    @Test
    @DisplayName("Board.of rejects null, empty, non-square and invalid values")
    void ofWithInvalidInputs() {

        assertThrows(NullPointerException.class, ()->Board.of(null));
        assertThrows(NullPointerException.class, ()->Board.of(new int[][]{{2}}, null));

        assertThrows(IllegalArgumentException.class, ()->Board.of(new int[][]{{2}, {0}}));
        assertThrows(IllegalArgumentException.class, ()->Board.of(new int[0][0]));
        assertThrows(IllegalArgumentException.class, ()->Board.of(new int[][]{{3, 0}, {0, 0}}));
    }


    // --------- constructors ---------
    @Test
    @DisplayName("default constructor creates a 4x4 board with two tiles and score 0")
    void defaultConstructorTest(){
        Board b = new Board();
        assertEquals(0, b.getScore());
        assertEquals(Board.DEFAULT_SIZE, b.getSize());
        int numTiles = 0;
        for (int i = 0; i < b.getSize(); i++){
            for (int j = 0; j < b.getSize(); j++){
                if (!b.getCell(i, j).isEmpty()){
                    numTiles ++;
                }
            }
        }
        assertEquals(2, numTiles);
    }

    @Test
    @DisplayName("Constructors reject size <= 0 and a null random generator")
    void constructorInvaildArguments(){
        assertThrows(IllegalArgumentException.class, ()-> new Board(-1));
        assertThrows(IllegalArgumentException.class, ()-> new Board(0));
        assertThrows(IllegalArgumentException.class, ()-> new Board(0, new Random()));
        assertThrows(NullPointerException.class, ()-> new Board(5, null));
    }

    @Test
    @DisplayName("new Board(5) creates a 5x5 board with two tiles and score 0")
    void constructorWithAValidSizeTest(){
        Board b = new Board(5);
        assertEquals(0, b.getScore());
        assertEquals(5, b.getSize());
        int numTiles = 0;
        for (int i = 0; i < b.getSize(); i++){
            for (int j = 0; j < b.getSize(); j++){
                if (!b.getCell(i, j).isEmpty()){
                    numTiles ++;
                }
            }
        }
        assertEquals(2, numTiles);
    }


    @Test
    @DisplayName("copy constructor creates a board equal to the original but independent of it")
    void copyIsEqualButIndependent() {
        Board original = Board.of(new int[][]{{2, 0}, {0, 4}});
        Board copy = new Board(original);
        assertEquals(original, copy);
        copy.setCell(0, 1, new Cell(8));
        assertEquals(0, original.getCell(0, 1).getValue());
        original.setCell(1, 0, new Cell(16));
        assertEquals(0, copy.getCell(1, 0).getValue());
    }

    @Test
    @DisplayName("A 1x1 board gets only one tile")
    void oneByOneBoardHasOneTile() {
        Board b = new Board(1);
        assertFalse(b.getCell(0, 0).isEmpty());
    }

    // --------- setCell + getCell ---------
    @Test
    @DisplayName("setCell replaces a cell, keeps the score, and rejects invalid positions and null")
    void setCellReplacesCellWithoutChangingScore(){
        Board b = Board.of(new int[][]{{2, 0}, {0, 4}});
        int scoreBefore = b.getScore();
        b.setCell(0, 1, new Cell(8));
        assertEquals(8, b.getCell(0, 1).getValue());
        assertEquals(scoreBefore, b.getScore()); //setCell shouldn't change the score

        b.setCell(1, 0, new Cell(16));
        assertEquals(16, b.getCell(1, 0).getValue());
        assertThrows(IndexOutOfBoundsException.class, ()->b.getCell(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, ()->b.getCell(0, -1));
        assertThrows(IndexOutOfBoundsException.class, ()->b.getCell(0, b.getSize()));
        assertThrows(IndexOutOfBoundsException.class, ()->b.getCell(b.getSize(), 0));
        assertThrows(IndexOutOfBoundsException.class, ()->b.getCell(0, b.getSize()+1));
        assertThrows(IndexOutOfBoundsException.class, ()->b.getCell(b.getSize()+1, 0));
        //ensuring that the cell didn't change its value after an exception
        assertThrows(IllegalArgumentException.class, ()->b.setCell(0,0, null));
        assertEquals(2, b.getCell(0, 0).getValue());

        assertEquals(scoreBefore, b.getScore()); //setCell shouldn't change the score

    }


    // --------- getEmptyPositions + hasEmptyCells + isFull ---------
    @Test
    @DisplayName("Testing getEmptyPoisitions and hasEmptyCells and isFull")
    void emptyCellsTest(){
        Board b = Board.of(new int[][]{{2, 0}, {0, 4}});
        assertTrue(b.hasEmptyCells());
        assertFalse(b.isFull());

        Set<Position> res = b.getEmptyPositions();
        Set<Position> exp = Set.of(new Position(0,1), new Position(1,0));
        assertEquals(exp, res);

        b.setCell(0, 1, new Cell(2));
        b.setCell(1, 0, new Cell(2));
        assertFalse(b.hasEmptyCells());
        assertTrue(b.isFull());
        assertEquals(Set.of(), b.getEmptyPositions());
    }


    // --------- getMaxValue ---------
    @Test
    @DisplayName("getMaxValueReturnsLargestTile")
    void getMaxValueReturnsLargestTile(){
        Board b0 = Board.of(new int[][]{{2, 0}, {0, 4}});
        assertEquals(4, b0.getMaxValue());

        Board b1 = Board.of(new int[][]{{8, 0}, {0, 4}});
        assertEquals(8, b1.getMaxValue());

        Board b2 = new Board(1);
        assertEquals(b2.getCell(0,0).getValue(), b2.getMaxValue());
    }


    // --------- isWinningBoard + isLosingBoard ---------
    @Test
    @DisplayName("a board wins with a 2048 tile and loses when full with no possible merge")
    void isWinningAndLosingBoard(){
        Board b = Board.of(new int[][]{{2, 0}, {0, 4}});
        assertFalse(b.isWinningBoard());
        assertFalse(b.isLosingBoard());

        Board b2 = Board.of(new int[][]{{2, 4}, {4, 16}});
        assertFalse(b2.isWinningBoard());
        assertTrue(b2.isLosingBoard());

        Board b3 = Board.of(new int[][]{{2, Board.WINNING_VALUE}, {4, 16}});
        assertTrue(b3.isWinningBoard());
        assertTrue(b3.isLosingBoard());

        Board b4 = Board.of(new int[][]{{2, 2}, {4, 16}});
        assertFalse(b4.isWinningBoard());
        assertFalse(b4.isLosingBoard());

        Board b5 = Board.of(new int[][]{{2, 4}, {2, 16}});
        assertFalse(b5.isWinningBoard());
        assertFalse(b5.isLosingBoard());
    }


    // --------- mergeLeft ---------

    @Test
    @DisplayName("moving left merges two equal tiles and adds the new tile to the score")
    void moveLeftMergesTwoEqualTiles() {
        Board board = Board.of(new int[][]{
                {2, 2, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        Board copy = new Board(board);
        boolean changed = board.moveLeft();

        assertTrue(changed);
        assertArrayEquals(new int[][]{
                {4, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board));
        assertEquals(4, board.getScore());

        copy.move(Board.Direction.LEFT);
        assertArrayEquals(valuesOf(copy), valuesOf(board));
    }

    @Test
    @DisplayName("moving left: a merged tile does not merge again in the same move")
    void moveLeftMergesEachTileOnlyOnce(){
        Board board2 = Board.of(new int[][]{
                {2, 2, 4, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        boolean changed2 = board2.moveLeft();

        assertTrue(changed2);
        assertArrayEquals(new int[][]{
                {4, 4, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board2));
        assertEquals(4, board2.getScore());



        Board board3 = Board.of(new int[][]{
                {2, 2, 2, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        boolean changed3 = board3.moveLeft();

        assertTrue(changed3);
        assertArrayEquals(new int[][]{
                {4, 2, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board3));
        assertEquals(4, board3.getScore());
    }


    @Test
    @DisplayName("moveLeft slides tiles without merging, the score do not change")
    void moveLeftSlidesTilesWithoutMerging() {
        Board board = Board.of(new int[][]{
                {0, 2, 0 ,4},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        Board copy = new Board(board);
        boolean changed = board.moveLeft();

        assertTrue(changed);
        assertArrayEquals(new int[][]{
                {2, 4, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board));
        assertEquals(0, board.getScore());

        copy.move(Board.Direction.LEFT);
        assertArrayEquals(valuesOf(copy), valuesOf(board));
    }



    // --------- moveRight ---------
    @Test
    @DisplayName("moving right merges two equal tiles and adds the new tile to the score")
    void moveRightMergesTwoEqualTiles() {
        Board board = Board.of(new int[][]{
                {0, 0, 2, 2},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        Board copy = new Board(board);
        boolean changed = board.moveRight();

        assertTrue(changed);
        assertArrayEquals(new int[][]{
                {0, 0, 0, 4},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board));
        assertEquals(4, board.getScore());

        copy.move(Board.Direction.RIGHT);
        assertArrayEquals(valuesOf(copy), valuesOf(board));
    }


    @Test
    @DisplayName("moving right: a merged tile does not merge again in the same move")
    void moveRightMergesEachTileOnlyOnce(){
        Board board2 = Board.of(new int[][]{
                {0, 4, 2, 2},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        boolean changed2 = board2.moveRight();

        assertTrue(changed2);
        assertArrayEquals(new int[][]{
                {0, 0, 4, 4},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board2));
        assertEquals(4, board2.getScore());



        Board board3 = Board.of(new int[][]{
                {0, 2, 2, 2},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        boolean changed3 = board3.moveRight();

        assertTrue(changed3);
        assertArrayEquals(new int[][]{
                {0, 0, 2, 4},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board3));
        assertEquals(4, board3.getScore());
    }

    @Test
    @DisplayName("moveRight slides tiles without merging, the score do not change")
    void moveRightSlidesTilesWithoutMerging() {
        Board board = Board.of(new int[][]{
                {2, 0 ,4, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        Board copy = new Board(board);
        boolean changed = board.moveRight();

        assertTrue(changed);
        assertArrayEquals(new int[][]{
                {0, 0 ,2, 4},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board));
        assertEquals(0, board.getScore());

        copy.move(Board.Direction.RIGHT);
        assertArrayEquals(valuesOf(copy), valuesOf(board));

    }


    // --------- moveUp ---------
    @Test
    @DisplayName("moving up merges two equal tiles and adds the new tile to the score")
    void moveUpMergesTwoEqualTiles() {
        Board board = Board.of(new int[][]{
                {0, 0, 0, 2},
                {0, 0, 0, 2},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        Board copy = new Board(board);
        boolean changed = board.moveUp();

        assertTrue(changed);
        assertArrayEquals(new int[][]{
                {0, 0, 0, 4},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board));
        assertEquals(4, board.getScore());

        copy.move(Board.Direction.UP);
        assertArrayEquals(valuesOf(copy), valuesOf(board));
    }


    @Test
    @DisplayName("moving up: a merged tile does not merge again in the same move")
    void moveUpMergesEachTileOnlyOnce(){
        Board board2 = Board.of(new int[][]{
                {0, 0, 0, 2},
                {0, 0, 0, 2},
                {0, 0, 0, 4},
                {0, 0, 0, 0},
        });

        boolean changed2 = board2.moveUp();

        assertTrue(changed2);
        assertArrayEquals(new int[][]{
                {0, 0, 0, 4},
                {0, 0, 0, 4},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board2));
        assertEquals(4, board2.getScore());



        Board board3 = Board.of(new int[][]{
                {0, 0, 0, 2},
                {0, 0, 0, 2},
                {0, 0, 0, 2},
                {0, 0, 0, 0},
        });

        boolean changed3 = board3.moveUp();

        assertTrue(changed3);
        assertArrayEquals(new int[][]{
                {0, 0, 0, 4},
                {0, 0, 0, 2},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board3));
        assertEquals(4, board3.getScore());
    }

    @Test
    @DisplayName("moveUp slides tiles without merging, the score do not change")
    void moveUpSlidesTilesWithoutMerging() {
        Board board = Board.of(new int[][]{
                {0, 0, 0, 0},
                {2, 0, 0, 0},
                {0, 0, 0, 0},
                {4, 0, 0, 0},
        });

        Board copy = new Board(board);
        boolean changed = board.moveUp();

        assertTrue(changed);
        assertArrayEquals(new int[][]{
                {2, 0 ,0, 0},
                {4, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        }, valuesOf(board));
        assertEquals(0, board.getScore());

        copy.move(Board.Direction.UP);
        assertArrayEquals(valuesOf(copy), valuesOf(board));
    }



    // --------- moveDown ---------
    @Test
    @DisplayName("moving down merges two equal tiles and adds the new tile to the score")
    void moveDownMergesTwoEqualTiles() {
        Board board = Board.of(new int[][]{
                {0, 0, 0, 2},
                {0, 0, 0, 2},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        Board copy = new Board(board);
        boolean changed = board.moveDown();

        assertTrue(changed);
        assertArrayEquals(new int[][]{
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 4},
        }, valuesOf(board));
        assertEquals(4, board.getScore());

        copy.move(Board.Direction.DOWN);
        assertArrayEquals(valuesOf(copy), valuesOf(board));
    }


    @Test
    @DisplayName("moving down: a merged tile does not merge again in the same move")
    void moveDownMergesEachTileOnlyOnce(){
        Board board2 = Board.of(new int[][]{
                {0, 0, 0, 0},
                {0, 0, 0, 4},
                {0, 0, 0, 2},
                {0, 0, 0, 2},
        });

        boolean changed2 = board2.moveDown();

        assertTrue(changed2);
        assertArrayEquals(new int[][]{
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 4},
                {0, 0, 0, 4},
        }, valuesOf(board2));
        assertEquals(4, board2.getScore());



        Board board3 = Board.of(new int[][]{
                {0, 0, 0, 0},
                {0, 0, 0, 2},
                {0, 0, 0, 2},
                {0, 0, 0, 2},
        });

        boolean changed3 = board3.moveDown();

        assertTrue(changed3);
        assertArrayEquals(new int[][]{
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 2},
                {0, 0, 0, 4},
        }, valuesOf(board3));
        assertEquals(4, board3.getScore());
    }


    @Test
    @DisplayName("moveDown slides tiles without merging, the score do not change")
    void moveDownSlidesTilesWithoutMerging() {
        Board board = Board.of(new int[][]{
                {2, 0, 0 ,0},
                {0, 0, 0, 0},
                {4, 0, 0, 0},
                {0, 0, 0, 0},
        });

        Board copy = new Board(board);
        boolean changed = board.moveDown();

        assertTrue(changed);
        assertArrayEquals(new int[][]{
                {0, 0, 0, 0},
                {0, 0, 0 ,0},
                {2, 0, 0, 0},
                {4, 0, 0, 0},
        }, valuesOf(board));
        assertEquals(0, board.getScore());

        copy.move(Board.Direction.DOWN);
        assertArrayEquals(valuesOf(copy), valuesOf(board));
    }

    @Test
    @DisplayName("move with input null throws an exception")
    void moveNull(){
        Board b = new Board(2);
        assertThrows(NullPointerException.class, ()->b.move(null));
    }



    // --------- equals ---------
    @Test
    @DisplayName("equal boards have the same cells, score and size and same hashCode")
    void boardsEquality(){
        Board b1 = Board.of(new int[][]{
                {4, 0, 0 ,0},
                {2, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
        });

        assertTrue(b1.equals(b1));   //an object is equal to itself
        assertFalse(b1.equals(null));    //o shouldn't be null
        assertFalse(b1.equals(1));   //different class types



        Board b3 = Board.of(new int[][]{
                {2, 0, 0 ,0},
                {2, 0, 0, 0},
                {2, 0, 0, 0},
                {0, 0, 0, 0},
        });

        b3.moveUp();
        assertFalse(b1.equals(b3));   //b3 and b1 have the same cells and size but different scores
        assertNotEquals(b1.hashCode(), b3.hashCode());

        Board b4 = new Board(1);
        assertFalse(b1.equals(b4));   //different sizes
        assertNotEquals(b1.hashCode(), b4.hashCode());


        Board b2 = new Board(b1);
        assertTrue(b1.equals(b2));      //copy constructor should make an "equal" copy of the board
        assertTrue(b2.equals(b1));
        assertEquals(b1.hashCode(), b2.hashCode());

        b2.setCell(0, 0, new Cell(8));     //different cells result in inequality
        assertFalse(b1.equals(b2));
        assertFalse(b2.equals(b1));
        assertNotEquals(b1.hashCode(), b2.hashCode());
    }


    // --------- toString ---------
    @Test
    @DisplayName("toString shows the score and the cells")
    void toStringShowsScoreAndCells() {
        String s = Board.of(new int[][]{{2, 0}, {0, 1024}}).toString();
        assertTrue(s.startsWith("Score: 0\n"));
        assertTrue(s.contains("     2|"));
        assertTrue(s.contains("  1024|"));
        assertTrue(s.contains("+------+------+"));
    }


    //--------- addRandomTile ---------

    @Test
    @DisplayName("addRandomTile on a full board returns false and changes nothing")
    void addRandomTileOnFullBoardReturnsFalse() {
        int[][] v = {{2, 4}, {8, 16}};
        Board b = Board.of(v);
        assertFalse(b.addRandomTile());
        assertArrayEquals(v, valuesOf(b));
    }

    @Test
    @DisplayName("addRandomTile fills exactly one of several empty cells")
    void addRandomTileFillsOneOfSeveralEmptyCells() {
        Board b = Board.of(new int[][]{{2, 0}, {0, 4}});   // two empty cells

        assertTrue(b.addRandomTile());

        assertEquals(1, b.getEmptyPositions().size());   // exactly one cell was filled
        assertEquals(2, b.getCell(0, 0).getValue());     // existing tiles unchanged
        assertEquals(4, b.getCell(1, 1).getValue());
        assertEquals(0, b.getScore());
    }


}
