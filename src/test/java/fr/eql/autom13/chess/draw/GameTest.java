package fr.eql.autom13.chess.draw;

import fr.eql.autom13.chess.logic.Board;
import fr.eql.autom13.chess.logic.MoveRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    private Board boardNG;
    private Board boardEmpty;
    private List<MoveRecord> history;

    @BeforeEach
    void init() {
        boardNG = Board.forNewGame();
        boardEmpty = Board.empty();
    }

    @Test
    void recordResultInAFile() {
        Game game = new Game(boardNG);
        history = game.getHistory();


    }

    @Test
    void getHistory() {
    }

    @Test
    void getLastMove() {
    }

    @Test
    void isEnded() {
    }

    @Test
    void getResult() {
    }

    @Test
    void getNextPlayer() {
    }
}