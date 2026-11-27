package gui;

import java.net.URL;
import java.util.ResourceBundle;

import chess.ChessException;
import chess.ChessMatch;
import chess.ChessPiece;
import chess.ChessPosition;
import chess.Color;
import chess.pieces.King;
import gui.util.PieceSymbols;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.GridPane;

public class ChessViewController implements Initializable {

	@FXML
	private MenuItem menuItemNewGame;

	@FXML
	private MenuItem menuItemExit;

	@FXML
	private MenuItem menuItemAbout;

	@FXML
	private GridPane boardGrid;

	@FXML
	private Label lblTurn;

	@FXML
	private Label lblCurrentPlayer;

	@FXML
	private Label lblStatus;

	private ChessMatch chessMatch;
	private Button[][] squareButtons = new Button[8][8];

	private ChessPosition selectedSource;
	private boolean[][] possibleMoves;
	private ChessPosition lastMoveSource;
	private ChessPosition lastMoveTarget;
	private String feedbackMessage = "";

	@FXML
	public void onMenuItemNewGameAction() {
	}

	@FXML
	public void onMenuItemExitAction() {
		Platform.exit();
	}

	@FXML
	public void onMenuItemAboutAction() {
	}

	@Override
	public void initialize(URL uri, ResourceBundle rb) {
		chessMatch = new ChessMatch();
		buildBoardGrid();
		updateView();
	}

	private void buildBoardGrid() {
		boardGrid.getChildren().clear();

		for (int row = 0; row < 8; row++) {
			Label rankLabel = new Label(String.valueOf(8 - row));
			rankLabel.getStyleClass().add("coord-label");
			rankLabel.setPrefSize(26, 68);
			rankLabel.setAlignment(Pos.CENTER);
			boardGrid.add(rankLabel, 0, row);

			for (int col = 0; col < 8; col++) {
				Button square = new Button();
				square.setPrefSize(68, 68);
				square.setMinSize(68, 68);
				square.setMaxSize(68, 68);
				square.setFocusTraversable(false);
				square.getStyleClass().add("square");
				square.getStyleClass().add((row + col) % 2 == 0 ? "square-light" : "square-dark");

				final int r = row;
				final int c = col;
				square.setOnAction(e -> handleSquareClick(r, c));

				squareButtons[row][col] = square;
				boardGrid.add(square, col + 1, row);
			}
		}

		for (int col = 0; col < 8; col++) {
			Label fileLabel = new Label(String.valueOf((char) ('a' + col)));
			fileLabel.getStyleClass().add("coord-label");
			fileLabel.setPrefSize(68, 24);
			fileLabel.setAlignment(Pos.CENTER);
			boardGrid.add(fileLabel, col + 1, 8);
		}
	}

	private void handleSquareClick(int row, int col) {
		if (chessMatch.getCheckMate()) {
			return;
		}

		ChessPosition clicked = toChessPosition(row, col);
		ChessPiece[][] pieces = chessMatch.getPieces();
		ChessPiece clickedPiece = pieces[row][col];

		if (selectedSource == null) {
			selectPiece(clicked);
			updateView();
			return;
		}

		if (isSamePosition(selectedSource, clicked)) {
			clearSelection();
			feedbackMessage = "";
			updateView();
			return;
		}

		if (clickedPiece != null && clickedPiece.getColor() == chessMatch.getCurrentPlayer() && (possibleMoves == null || !possibleMoves[row][col])) {
			selectPiece(clicked);
			updateView();
			return;
		}

		try {
			ChessPosition origin = selectedSource;
			chessMatch.performChessMove(origin, clicked);
			lastMoveSource = origin;
			lastMoveTarget = clicked;
			feedbackMessage = "";
			clearSelection();
		}
		catch (ChessException e) {
			feedbackMessage = e.getMessage();
			clearSelection();
		}

		updateView();
	}

	private void selectPiece(ChessPosition position) {
		try {
			possibleMoves = chessMatch.possibleMoves(position);
			selectedSource = position;
			feedbackMessage = "";
		}
		catch (ChessException e) {
			clearSelection();
			feedbackMessage = e.getMessage();
		}
	}

	private void clearSelection() {
		selectedSource = null;
		possibleMoves = null;
	}

	private ChessPosition toChessPosition(int row, int col) {
		return new ChessPosition((char) ('a' + col), 8 - row);
	}

	private boolean isSamePosition(ChessPosition a, ChessPosition b) {
		return a != null && b != null && a.getColumn() == b.getColumn() && a.getRow() == b.getRow();
	}

	private void updateView() {
		ChessPiece[][] pieces = chessMatch.getPieces();

		for (int row = 0; row < 8; row++) {
			for (int col = 0; col < 8; col++) {
				Button btn = squareButtons[row][col];
				ChessPiece piece = pieces[row][col];
				ChessPosition currentPos = toChessPosition(row, col);

				btn.getStyleClass().removeAll(
						"piece-white",
						"piece-black",
						"square-selected",
						"square-possible",
						"square-capture",
						"square-last-move",
						"square-check");

				if (isSamePosition(lastMoveSource, currentPos) || isSamePosition(lastMoveTarget, currentPos)) {
					btn.getStyleClass().add("square-last-move");
				}

				if (chessMatch.getCheck() && piece instanceof King && piece.getColor() == chessMatch.getCurrentPlayer()) {
					btn.getStyleClass().add("square-check");
				}

				if (isSamePosition(selectedSource, currentPos)) {
					btn.getStyleClass().add("square-selected");
				}

				if (possibleMoves != null && possibleMoves[row][col]) {
					if (piece != null) {
						btn.getStyleClass().add("square-capture");
					}
					else {
						btn.getStyleClass().add("square-possible");
					}
				}

				if (piece == null) {
					btn.setText("");
				}
				else {
					btn.setText(PieceSymbols.getSymbol(piece));
					btn.getStyleClass().add(piece.getColor() == Color.WHITE ? "piece-white" : "piece-black");
				}
			}
		}

		lblTurn.setText("Turno: " + chessMatch.getTurn());
		lblCurrentPlayer.setText("Vez: " + (chessMatch.getCurrentPlayer() == Color.WHITE ? "BRANCAS" : "PRETAS"));

		if (chessMatch.getCheckMate()) {
			String winner = chessMatch.getCurrentPlayer() == Color.WHITE ? "BRANCAS" : "PRETAS";
			lblStatus.setText("XEQUE-MATE! Vencedor: " + winner);
		}
		else if (chessMatch.getCheck()) {
			lblStatus.setText("XEQUE!");
		}
		else {
			lblStatus.setText(feedbackMessage);
		}
	}
}
