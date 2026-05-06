package fr.eql.autom13.chess.draw;

import fr.eql.autom13.chess.logic.Board;
import fr.eql.autom13.chess.logic.InvalidMoveException;
import fr.eql.autom13.chess.logic.Move;
import fr.eql.autom13.chess.logic.MoveRecord;
import fr.eql.autom13.chess.logic.Piece;
import fr.eql.autom13.chess.logic.PlayerColour;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import javax.swing.JOptionPane;
import java.util.HashSet;
import java.util.Set;

public class ChessApp extends Parent {

    private final Game game;
    private GridPane grid;
    private Square selectedSquare;
    private Set<Square> validMoveSquares = new HashSet<>();
    private Square[][] squares = new Square[Game.SIZE][Game.SIZE];

    private ListView<String> historyList;
    private FlowPane whiteCapturedPane;
    private FlowPane blackCapturedPane;
    private Label turnLabel;

    public ChessApp(Game game) {
        this.game = game;
        buildDisplayBoard();
        redrawPieces();

        VBox sidePanel = buildSidePanel();
        HBox root = new HBox(20, grid, sidePanel);
        root.setPadding(new Insets(10));
        root.setAlignment(Pos.TOP_LEFT);
        getChildren().add(root);
    }

    private VBox buildSidePanel() {
        // Tour du joueur
        turnLabel = new Label("Tour : Blancs");
        turnLabel.setFont(new Font(15));
        turnLabel.setStyle("-fx-font-weight: bold;");

        // Historique
        Label historyTitle = new Label("Historique des coups");
        historyTitle.setFont(new Font(14));
        historyTitle.setStyle("-fx-font-weight: bold;");

        historyList = new ListView<>();
        historyList.setPrefHeight(250);
        historyList.setPrefWidth(220);

        // Pièces capturées
        Label capturedTitle = new Label("Pièces capturées");
        capturedTitle.setFont(new Font(14));
        capturedTitle.setStyle("-fx-font-weight: bold;");

        Label whiteLabel = new Label("Blancs capturés :");
        whiteCapturedPane = new FlowPane(5, 5);
        whiteCapturedPane.setPrefWrapLength(220);

        Label blackLabel = new Label("Noirs capturés :");
        blackCapturedPane = new FlowPane(5, 5);
        blackCapturedPane.setPrefWrapLength(220);

        // Bouton abandonner
        Button abandonBtn = new Button("Abandonner");
        abandonBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-pref-width: 220;");
        abandonBtn.setOnAction(e -> onAbandon());

        VBox sidePanel = new VBox(10,
                turnLabel,
                historyTitle, historyList,
                capturedTitle,
                whiteLabel, whiteCapturedPane,
                blackLabel, blackCapturedPane,
                abandonBtn
        );
        sidePanel.setPadding(new Insets(10));
        sidePanel.setAlignment(Pos.TOP_LEFT);
        return sidePanel;
    }

    private void buildDisplayBoard() {
        grid = new GridPane();
        for (int row = 0; row < Game.SIZE; row++) {
            for (int col = 0; col < Game.SIZE; col++) {
                Square square = new Square(row, col);
                square.setOnMouseClicked(e -> onSquareClicked(square));
                grid.add(square, col, row);
                squares[row][col] = square;
            }
        }
    }

    private void onSquareClicked(Square square) {
        if (game.isEnded()) return;
        if (validMoveSquares.contains(square)) {
            onMoveMade(square);
        } else {
            onNewSquareSelected(square);
        }
    }

    private void onMoveMade(Square moveTo) {
        try {
            game.makeMove(new Move(selectedSquare.getCoordinates(), moveTo.getCoordinates()));
        } catch (InvalidMoveException e) {
            JOptionPane.showMessageDialog(null, "Mouvement Incorrect");
        }

        redrawPieces();
        resetHighlighting();
        highlightLastMove();
        updateSidePanel();

        validMoveSquares.clear();
        selectedSquare = null;

        if (game.isEnded()) {
            onGameEnded(game.getResult());
        }
    }

    private void onNewSquareSelected(Square square) {
        validMoveSquares.clear();
        resetHighlighting();
        highlightLastMove();
        selectedSquare = square;
        square.showAsSelected();

        for (Move move : game.getAllowedMoves(square.getCoordinates())) {
            Square targetSquare = squares[move.getTo().getRow()][move.getTo().getCol()];
            validMoveSquares.add(targetSquare);
            targetSquare.showAsMoveOption();
        }
    }

    private void onAbandon() {
        if (game.isEnded()) return;
        game.abandon();
        onGameEnded(game.getResult());
    }

    private void onGameEnded(String result) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Partie terminée");
        alert.setHeaderText(result);
        alert.setContentText("Voulez-vous rejouer une nouvelle partie ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                restartGame();
            }
        });
    }

    private void restartGame() {
        Stage stage = (Stage) getScene().getWindow();
        Game newGame = new Game(Board.forNewGame());
        ChessApp newApp = new ChessApp(newGame);
        stage.getScene().setRoot(newApp);
    }

    private void highlightLastMove() {
        MoveRecord last = game.getLastMove();
        if (last == null) return;
        squares[last.getMove().getFrom().getRow()][last.getMove().getFrom().getCol()].showAsLastMove();
        squares[last.getMove().getTo().getRow()][last.getMove().getTo().getCol()].showAsLastMove();
    }

    private void updateSidePanel() {
        // Indicateur de tour
        String tour = game.getNextPlayer() == PlayerColour.WHITE ? "Blancs" : "Noirs";
        turnLabel.setText("Tour : " + tour);

        // Historique
        MoveRecord last = game.getLastMove();
        if (last != null) {
            String couleur = last.getPlayer() == PlayerColour.WHITE ? "Blanc" : "Noir";
            String piece   = pieceTypeName(last.getPieceMoved());
            String from    = coordToChess(last.getMove().getFrom());
            String to      = coordToChess(last.getMove().getTo());
            String capture = last.getPieceCaptured() != null
                    ? " x " + pieceTypeName(last.getPieceCaptured()) : "";
            historyList.getItems().add(couleur + " : " + piece + " " + from + "→" + to + capture);
            historyList.scrollTo(historyList.getItems().size() - 1);
        }

        // Pièces capturées
        whiteCapturedPane.getChildren().clear();
        blackCapturedPane.getChildren().clear();

        for (MoveRecord record : game.getHistory()) {
            Piece captured = record.getPieceCaptured();
            if (captured == null) continue;
            Label icon = new Label(PieceDisplay.displayFor(captured));
            icon.setFont(new Font(24));
            if (captured.getColour() == PlayerColour.WHITE) {
                whiteCapturedPane.getChildren().add(icon);
            } else {
                blackCapturedPane.getChildren().add(icon);
            }
        }
    }

    private String pieceTypeName(Piece piece) {
        return switch (piece.getType()) {
            case KING   -> "Roi";
            case QUEEN  -> "Dame";
            case ROOK   -> "Tour";
            case BISHOP -> "Fou";
            case KNIGHT -> "Cavalier";
            case PAWN   -> "Pion";
        };
    }

    private String coordToChess(fr.eql.autom13.chess.logic.Coordinates c) {
        char col = (char) ('a' + c.getCol());
        int  row = 8 - c.getRow();
        return "" + col + row;
    }

    private void redrawPieces() {
        for (int row = 0; row < Game.SIZE; row++)
            for (int col = 0; col < Game.SIZE; col++)
                squares[row][col].setPiece(game.pieceAt(row, col));
    }

    private void resetHighlighting() {
        for (int row = 0; row < Game.SIZE; row++)
            for (int col = 0; col < Game.SIZE; col++)
                squares[row][col].resetHighlighting();
    }
}