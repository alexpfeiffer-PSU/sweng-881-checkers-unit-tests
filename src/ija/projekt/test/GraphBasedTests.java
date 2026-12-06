package ija.projekt.test;

import static org.junit.Assert.*;

import ija.projekt.basis.Position;
import ija.projekt.basis.Step;
import ija.projekt.game.Game;
import ija.projekt.players.HumanPlayer;

import org.junit.Before;
import org.junit.Test;

// Graph based tests for Step.parseStep (section 5.2.2 of our report)
// goal is edge coverage on the control flow graph
//
// decision points in parseStep:
//   D1 - is s null?
//   D2 - s.charAt(2), throws an exception if the string is shorter than 3
//   D3 - is the length 5 and is the separator - or x?
//   D4 - parseInt on the row numbers, returns null if its not a number
//   D5 - game.getPositionAt, throws an exception if game is null
//   D6 - are from and to both on the board?
//
// which test covers which edge:
//   D1 true, return null ................ G-T03
//   D1 false ............................ every other test
//   D2 exception ........................ G-T04, G-T05
//   D3 false, wrong length .............. G-T06
//   D3 false, wrong separator ........... G-T07
//   D3 true ............................. G-T01, G-T02, G-T08 to G-T14
//   D4 first row not a number ........... G-T13
//   D4 second row not a number .......... G-T14
//   D4 ok ............................... G-T01, G-T02, G-T08 to G-T12
//   D5 exception ........................ G-T12
//   D6 false, from is off the board ..... G-T08, G-T09
//   D6 false, to is off the board ....... G-T10, G-T11
//   D6 true with - ...................... G-T01
//   D6 true with x ...................... G-T02
public class GraphBasedTests {

    Game game;

    // fresh game for each test
    @Before
    public void setUp() {
        game = new Game(new HumanPlayer(true), new HumanPlayer(false));
    }

    // gets a square from the board, ex: getPos("c3")
    private Position getPos(String square) {
        char col = square.charAt(0);
        int row = square.charAt(1) - '0';
        return game.getPositionAt(col, row);
    }

    @Test
    public void testG_T01() {
        // goes all the way through and returns a step
        Step step = Step.parseStep("c3-d4", game);
        assertNotNull(step);
        assertSame(getPos("c3"), step.getFrom());
        assertSame(getPos("d4"), step.getTo());
        assertEquals('-', step.getReadedSeparator());
    }

    @Test
    public void testG_T02() {
        // same path but with the x separator
        Step step = Step.parseStep("c3xe5", game);
        assertNotNull(step);
        assertSame(getPos("c3"), step.getFrom());
        assertSame(getPos("e5"), step.getTo());
        assertEquals('x', step.getReadedSeparator());
    }

    @Test
    public void testG_T03() {
        assertNull(Step.parseStep(null, game));
    }

    // T04 and T05 hit the exception path because the length isnt checked
    // before charAt(2)
    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testG_T04() {
        Step.parseStep("", game);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testG_T05() {
        Step.parseStep("c3", game);
    }

    @Test
    public void testG_T06() {
        assertNull(Step.parseStep("c3-d44", game));
    }

    @Test
    public void testG_T07() {
        assertNull(Step.parseStep("c3:d4", game));
    }

    @Test
    public void testG_T08() {
        assertNull(Step.parseStep("i3-d4", game));
    }

    @Test
    public void testG_T09() {
        assertNull(Step.parseStep("c0-d4", game));
    }

    @Test
    public void testG_T10() {
        assertNull(Step.parseStep("c3-i4", game));
    }

    @Test
    public void testG_T11() {
        assertNull(Step.parseStep("c3-d9", game));
    }

    // game is never checked for null so this throws
    @Test(expected = NullPointerException.class)
    public void testG_T12() {
        Step.parseStep("c3-d4", null);
    }

    @Test
    public void testG_T13() {
        assertNull(Step.parseStep("cA-d4", game));
    }

    @Test
    public void testG_T14() {
        assertNull(Step.parseStep("c3-dA", game));
    }
}
