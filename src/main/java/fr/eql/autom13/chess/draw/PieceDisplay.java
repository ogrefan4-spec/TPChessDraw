package fr.eql.autom13.chess.draw;

import fr.eql.autom13.chess.logic.Piece;
import fr.eql.autom13.chess.logic.PlayerColour;

import java.util.HashMap;
import java.util.Map;

public class PieceDisplay {
    private static final Map<PlayerColour, Map<Piece.PieceType, String>> SYMBOLS = new HashMap<>();

    static {
        Map<Piece.PieceType, String> whiteSymbols = new HashMap<>();
        whiteSymbols.put(Piece.PieceType.PAWN, "♙");
        whiteSymbols.put(Piece.PieceType.KNIGHT, "♘");
        whiteSymbols.put(Piece.PieceType.BISHOP, "♗");
        whiteSymbols.put(Piece.PieceType.ROOK, "♖");
        whiteSymbols.put(Piece.PieceType.QUEEN, "♕");
        whiteSymbols.put(Piece.PieceType.KING, "♔");

        Map<Piece.PieceType, String> blackSymbols = new HashMap<>();
        blackSymbols.put(Piece.PieceType.PAWN, "♟");
        blackSymbols.put(Piece.PieceType.KNIGHT, "♞");
        blackSymbols.put(Piece.PieceType.BISHOP, "♝");
        blackSymbols.put(Piece.PieceType.ROOK, "♜");
        blackSymbols.put(Piece.PieceType.QUEEN, "♛");
        blackSymbols.put(Piece.PieceType.KING, "♚");

        SYMBOLS.put(PlayerColour.WHITE, whiteSymbols);
        SYMBOLS.put(PlayerColour.BLACK, blackSymbols);
    }

    public static String displayFor(Piece piece) {
        if (piece == null) return "";
        return switch (piece.getType()) {
            case KING   -> piece.getColour() == PlayerColour.WHITE ? "♔" : "♚";
            case QUEEN  -> piece.getColour() == PlayerColour.WHITE ? "♕" : "♛";
            case ROOK   -> piece.getColour() == PlayerColour.WHITE ? "♖" : "♜";
            case BISHOP -> piece.getColour() == PlayerColour.WHITE ? "♗" : "♝";
            case KNIGHT -> piece.getColour() == PlayerColour.WHITE ? "♘" : "♞";
            case PAWN   -> piece.getColour() == PlayerColour.WHITE ? "♙" : "♟";
        };
    }
}
