package gui;

import java.net.URL;
import java.util.ResourceBundle;

import chess.ChessMatch;
import chess.ChessPiece;
import chess.Color;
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

	private void updateView() {
		ChessPiece[][] pieces = chessMatch.getPieces();

		for (int row = 0; row < 8; row++) {
			for (int col = 0; col < 8; col++) {
				Button btn = squareButtons[row][col];
				ChessPiece piece = pieces[row][col];
				btn.getStyleClass().removeAll("piece-white", "piece-black");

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
	}
}
