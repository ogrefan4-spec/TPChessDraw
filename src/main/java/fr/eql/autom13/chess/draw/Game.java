package fr.eql.autom13.chess.draw;

import fr.eql.autom13.chess.logic.Board;
import fr.eql.autom13.chess.logic.Coordinates;
import fr.eql.autom13.chess.logic.InvalidMoveException;
import fr.eql.autom13.chess.logic.Move;
import fr.eql.autom13.chess.logic.MoveRecord;
import fr.eql.autom13.chess.logic.Piece;
import fr.eql.autom13.chess.logic.PlayerColour;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Game {
    public static final int SIZE = 8;
    private final Board board;
    private PlayerColour nextPlayer = PlayerColour.WHITE;
    private boolean isEnded = false;
    private String result = null;
    private final List<MoveRecord> history = new ArrayList<>();

    public Game(Board board) {
        this.board = board;
    }

    public Piece pieceAt(int row, int col) {
        return board.get(new Coordinates(row, col));
    }

    public List<Move> getAllowedMoves(Coordinates from) {
        if (isEnded) return new ArrayList<>();
        Piece piece = board.get(from);
        if (piece == null || piece.getColour() != nextPlayer) return new ArrayList<>();
        // On filtre les mouvements qui laisseraient notre propre roi en échec
        return filterLegalMoves(piece.getAllowedMoves(from, board), nextPlayer);
    }

    public void makeMove(Move move) throws InvalidMoveException {
        if (isEnded) throw new InvalidMoveException("Game has ended!");

        Coordinates from = move.getFrom();
        Coordinates to   = move.getTo();
        Piece piece = board.get(from);

        if (piece == null)
            throw new InvalidMoveException("No piece at " + from);
        if (piece.getColour() != nextPlayer)
            throw new InvalidMoveException("Wrong colour - it is " + nextPlayer + "'s turn");
        if (!getAllowedMoves(from).contains(move))
            throw new InvalidMoveException("Illegal move");

        Piece captured = board.get(to);
        board.move(from, to);
        history.add(new MoveRecord(move, piece, captured, nextPlayer));

        nextPlayer = nextPlayer == PlayerColour.WHITE ? PlayerColour.BLACK : PlayerColour.WHITE;

        // Vérifier échec et mat pour le joueur suivant
        if (isInCheck(nextPlayer) && hasNoLegalMoves(nextPlayer)) {
            isEnded = true;
            PlayerColour winner = nextPlayer == PlayerColour.WHITE ? PlayerColour.BLACK : PlayerColour.WHITE;
            result = (winner == PlayerColour.WHITE ? "Les Blancs gagnent" : "Les Noirs gagnent") + " par échec et mat !";
        }
    }

    public void abandon() {
        isEnded = true;
        result = nextPlayer == PlayerColour.WHITE
                ? "Les Noirs gagnent par abandon !"
                : "Les Blancs gagnent par abandon !";
    }

    // -----------------------------------------------------------------------
    // Logique d'échec et mat
    // -----------------------------------------------------------------------

    public boolean isInCheck(PlayerColour colour) {
        Coordinates kingPos = findKing(colour);
        if (kingPos == null) return false;

        PlayerColour opponent = colour == PlayerColour.WHITE ? PlayerColour.BLACK : PlayerColour.WHITE;
        return isSquareAttackedBy(kingPos, opponent);
    }

    private boolean hasNoLegalMoves(PlayerColour colour) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = board.get(new Coordinates(row, col));
                if (piece != null && piece.getColour() == colour) {
                    List<Move> moves = piece.getAllowedMoves(new Coordinates(row, col), board);
                    if (!filterLegalMoves(moves, colour).isEmpty()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Filtre les mouvements qui laisseraient le roi de `colour` en échec.
     * On simule chaque mouvement sur un board temporaire.
     */
    private List<Move> filterLegalMoves(List<Move> moves, PlayerColour colour) {
        List<Move> legal = new ArrayList<>();
        for (Move move : moves) {
            if (!moveLeavesKingInCheck(move, colour)) {
                legal.add(move);
            }
        }
        return legal;
    }

    /** Simule un mouvement et vérifie si le roi de `colour` serait en échec */
    private boolean moveLeavesKingInCheck(Move move, PlayerColour colour) {
        Piece moving  = board.get(move.getFrom());
        Piece target  = board.get(move.getTo());

        board.move(move.getFrom(), move.getTo());

        boolean inCheck = isInCheck(colour);

        board.placePiece(move.getFrom(), moving);
        board.placePiece(move.getTo(), target);

        return inCheck;
    }

    private Coordinates findKing(PlayerColour colour) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = board.get(new Coordinates(row, col));
                if (piece != null
                        && piece.getColour() == colour
                        && piece.getType() == Piece.PieceType.KING) {
                    return new Coordinates(row, col);
                }
            }
        }
        return null;
    }

    private void recordResultInAFile() {

    }

    /** Vérifie si une case est attaquée par une couleur donnée */
    private boolean isSquareAttackedBy(Coordinates target, PlayerColour attackerColour) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = board.get(new Coordinates(row, col));
                if (piece != null && piece.getColour() == attackerColour) {
                    List<Move> moves = piece.getAllowedMoves(new Coordinates(row, col), board);
                    for (Move move : moves) {
                        if (move.getTo().equals(target)) return true;
                    }
                }
            }
        }
        return false;
    }

    // -----------------------------------------------------------------------
    // Getters
    // -----------------------------------------------------------------------

    public List<MoveRecord> getHistory() { return Collections.unmodifiableList(history); }
    public MoveRecord getLastMove() { return history.isEmpty() ? null : history.get(history.size() - 1); }
    public boolean isEnded() { return isEnded; }
    public String getResult() { return result; }
    public PlayerColour getNextPlayer() { return nextPlayer; }
}