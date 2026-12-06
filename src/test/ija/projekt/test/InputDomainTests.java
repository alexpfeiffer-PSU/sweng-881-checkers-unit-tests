package ija.projekt.test;

import static org.junit.Assert.*;

import ija.projekt.basis.Desk;
import ija.projekt.basis.Figure;
import ija.projekt.basis.Position;
import ija.projekt.basis.Step;
import ija.projekt.game.Game;
import ija.projekt.game.Game.StepStatus;
import ija.projekt.players.HumanPlayer;

import org.junit.Before;
import org.junit.Test;

// Input space partitioning tests (section 5.2.1 of our report)
// F1 = Desk.getPositionAt, F2 = Step.parseStep, F3 = Pawn.canMove
public class InputDomainTests {

    Game game;
    Desk desk;

    // new game before every test so nothing carries over from the last one
    // two human players so the computer doesnt move on its own
    @Before
    public void setUp() {
        game = new Game(new HumanPlayer(true), new HumanPlayer(false));
        desk = new Desk(8);
    }

    // gets a square from the game board, ex: getPos("c3")
    private Position getPos(String square) {
        char col = square.charAt(0);
        int row = square.charAt(1) - '0';
        return game.getPositionAt(col, row);
    }

    // gets the piece on a square and makes sure there actually is one
    private Figure getPiece(String square) {
        Figure piece = getPos(square).getFigure();
        assertNotNull("no piece on " + square, piece);
        return piece;
    }

    // plays a move to set up the board
    // if the game doesnt accept the move the test fails here
    private void makeMove(String from, String to) {
        StepStatus result = game.doMove(getPos(from), getPos(to));
        assertEquals("setup move " + from + "-" + to + " didnt work", StepStatus.OK, result);
    }

    // checks the position isnt null and has the right column and row
    private void checkPosition(Position p, char col, int row) {
        assertNotNull(p);
        assertEquals(col, p.getImagCol());
        assertEquals(row, p.getImagRow());
    }

    // ===================== F1: Desk.getPositionAt =====================

    @Test
    public void testF1_T01() {
        // middle of the board
        checkPosition(desk.getPositionAt('d', 4), 'd', 4);
    }

    @Test
    public void testF1_T02() {
        // bottom left corner
        checkPosition(desk.getPositionAt('a', 1), 'a', 1);
    }

    @Test
    public void testF1_T03() {
        // top right corner
        checkPosition(desk.getPositionAt('h', 8), 'h', 8);
    }

    @Test
    public void testF1_T04() {
        // ` is the character right before a
        assertNull(desk.getPositionAt('`', 4));
    }

    @Test
    public void testF1_T05() {
        // i is one past h
        assertNull(desk.getPositionAt('i', 4));
    }

    @Test
    public void testF1_T06() {
        // uppercase column
        assertNull(desk.getPositionAt('D', 4));
    }

    @Test
    public void testF1_T07() {
        // row 0 is below the board
        assertNull(desk.getPositionAt('d', 0));
    }

    @Test
    public void testF1_T08() {
        // row 9 is above the board
        assertNull(desk.getPositionAt('d', 9));
    }

    @Test
    public void testF1_T09() {
        // top left corner
        checkPosition(desk.getPositionAt('a', 8), 'a', 8);
    }

    // ===================== F2: Step.parseStep =====================

    @Test
    public void testF2_T01() {
        // normal move
        Step step = Step.parseStep("c3-d4", game);
        assertNotNull(step);
        assertSame(getPos("c3"), step.getFrom());
        assertSame(getPos("d4"), step.getTo());
        assertEquals('-', step.getReadedSeparator());
    }

    @Test
    public void testF2_T02() {
        // capture move uses x instead of -
        Step step = Step.parseStep("c3xe5", game);
        assertNotNull(step);
        assertSame(getPos("c3"), step.getFrom());
        assertSame(getPos("e5"), step.getTo());
        assertEquals('x', step.getReadedSeparator());
    }

    @Test
    public void testF2_T03() {
        assertNull(Step.parseStep(null, game));
    }

    // T04, T05 and T12 should return null according to our report but the
    // method throws an exception instead (DEF-004 and DEF-005)
    // so for now these tests check for the exception
    // if parseStep gets fixed change them to assertNull

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testF2_T04() {
        // empty string (DEF-004)
        Step.parseStep("", game);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testF2_T05() {
        // only half a move (DEF-004)
        Step.parseStep("c3", game);
    }

    @Test
    public void testF2_T06() {
        // one character too long
        assertNull(Step.parseStep("c3-d44", game));
    }

    @Test
    public void testF2_T07() {
        // : is not a valid separator
        assertNull(Step.parseStep("c3:d4", game));
    }

    @Test
    public void testF2_T08() {
        assertNull(Step.parseStep("i3-d4", game));
    }

    @Test
    public void testF2_T09() {
        assertNull(Step.parseStep("c0-d4", game));
    }

    @Test
    public void testF2_T10() {
        assertNull(Step.parseStep("c3-i4", game));
    }

    @Test
    public void testF2_T11() {
        assertNull(Step.parseStep("c3-d9", game));
    }

    @Test(expected = NullPointerException.class)
    public void testF2_T12() {
        // good notation but no game (DEF-005)
        Step.parseStep("c3-d4", null);
    }

    @Test
    public void testF2_T13() {
        // letter where the first row number should be
        assertNull(Step.parseStep("cA-d4", game));
    }

    @Test
    public void testF2_T14() {
        // letter where the second row number should be
        assertNull(Step.parseStep("c3-dA", game));
    }

    // ===================== F3: Pawn.canMove =====================

    @Test
    public void testF3_T01() {
        // white moves forward to an empty square
        Step step = getPiece("c3").canMove(getPos("d4"));
        assertNotNull(step);
        assertNull(step.getX()); // not a capture
    }

    @Test
    public void testF3_T02() {
        // black moves forward (down the board) to an empty square
        Step step = getPiece("b6").canMove(getPos("c5"));
        assertNotNull(step);
        assertNull(step.getX());
    }

    @Test
    public void testF3_T03() {
        // d2 has a white piece at the start, so we move it out first
        // that way the move only fails because its backwards
        makeMove("e3", "f4");
        makeMove("b6", "a5");
        makeMove("d2", "e3");
        makeMove("a7", "b6");
        assertNull(getPos("d2").getFigure());

        assertNull(getPiece("c3").canMove(getPos("d2")));
    }

    @Test
    public void testF3_T04() {
        // straight up is not allowed
        assertNull(getPiece("c3").canMove(getPos("c4")));
    }

    @Test
    public void testF3_T05() {
        // trying to jump 2 squares with nothing to capture
        assertNull(getPos("d4").getFigure());
        assertNull(getPiece("c3").canMove(getPos("e5")));
    }

    @Test
    public void testF3_T06() {
        // black pawn on d4 and e5 is empty so white can capture
        setupBlackOnD4();

        Step step = getPiece("c3").canMove(getPos("e5"));
        assertNotNull(step);
        assertSame(getPos("d4"), step.getX()); // d4 is the piece that gets captured
    }

    @Test
    public void testF3_T07() {
        // cant jump over your own piece
        makeMove("e3", "d4");
        assertNull(getPiece("c3").canMove(getPos("e5")));
    }

    @Test
    public void testF3_T08() {
        // black captures c5 and lands on d4, and black is also on e5
        // so white cant capture because there is nowhere to land
        makeMove("a3", "b4");
        makeMove("d6", "e5");
        makeMove("b4", "c5");
        makeMove("b6", "d4");
        assertNotNull(getPos("e5").getFigure());
        assertNotNull(getPos("d4").getFigure());

        assertNull(getPiece("c3").canMove(getPos("e5")));
    }

    @Test
    public void testF3_T09() {
        // d4 already has a piece on it
        makeMove("e3", "d4");
        assertNull(getPiece("c3").canMove(getPos("d4")));
    }

    @Test
    public void testF3_T10() {
        // moving to the square its already on
        assertNull(getPiece("c3").canMove(getPos("c3")));
    }

    @Test
    public void testF3_T11() {
        assertNull(getPiece("c3").canMove(null));
    }

    @Test
    public void testF3_T12() {
        // a3 is on the edge of the board
        assertNotNull(getPiece("a3").canMove(getPos("b4")));
    }

    @Test
    public void testF3_T13() {
        // white has a capture on the right so the normal move left should be blocked
        setupBlackOnD4();
        assertNull(getPos("b4").getFigure());

        assertNull(getPiece("c3").canMove(getPos("b4")));
    }

    // used by T06 and T13
    // black pawn goes f6 -> e5 -> d4 so e5 ends up empty again
    private void setupBlackOnD4() {
        makeMove("a3", "b4");
        makeMove("f6", "e5");
        makeMove("b4", "a5");
        makeMove("e5", "d4");
        assertNull(getPos("e5").getFigure());
        assertNotNull(getPos("d4").getFigure());
    }
}
