package gui;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import application.ChessGuiApp;
import chess.ChessException;
import chess.ChessMatch;
import chess.ChessPiece;
import chess.ChessPosition;
import chess.Color;
import chess.pieces.King;
import gui.listeners.DataChangeListener;
import gui.util.Alerts;
import gui.util.PieceSymbols;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ChessViewController implements Initializable, DataChangeListener {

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

	@FXML
	private FlowPane capturedWhitePane;

	@FXML
	private FlowPane capturedBlackPane;

	@FXML
	private ListView<String> moveHistoryList;

	@FXML
	private Button btNewGame;

	private ChessMatch chessMatch;
	private Button[][] squareButtons = new Button[8][8];
	private List<ChessPiece> captured = new ArrayList<>();
	private ObservableList<String> moveHistory = FXCollections.observableArrayList();

	private ChessPosition selectedSource;
	private boolean[][] possibleMoves;
	private ChessPosition lastMoveSource;
	private ChessPosition lastMoveTarget;
	private String feedbackMessage = "";

	@FXML
	public void onMenuItemNewGameAction() {
		if (!moveHistory.isEmpty()) {
			Optional<ButtonType> result = Alerts.showConfirmation("Nova Partida", "Deseja reiniciar a partida atual?");
			if (result.isEmpty() || result.get() != ButtonType.OK) {
				return;
			}
		}
		resetGame();
	}

	@FXML
	public void onMenuItemExitAction() {
		Platform.exit();
	}

	@FXML
	public void onMenuItemAboutAction() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/AboutView.fxml"));
			Parent parent = loader.load();

			Stage dialogStage = new Stage();
			dialogStage.setTitle("Sobre");
			Scene scene = new Scene(parent);
			scene.getStylesheets().add(getClass().getResource("/gui/chess.css").toExternalForm());
			dialogStage.setScene(scene);
			dialogStage.setResizable(false);
			if (ChessGuiApp.getMainScene() != null) {
				dialogStage.initOwner(ChessGuiApp.getMainScene().getWindow());
			}
			dialogStage.initModality(Modality.WINDOW_MODAL);
			dialogStage.showAndWait();
		}
		catch (IOException e) {
			Alerts.showAlert("Erro", "Erro ao carregar tela Sobre", e.getMessage(), AlertType.ERROR);
		}
	}

	@Override
	public void initialize(URL uri, ResourceBundle rb) {
		moveHistoryList.setItems(moveHistory);
		chessMatch = new ChessMatch();
		buildBoardGrid();
		updateView();
	}

	@Override
	public void onDataChanged() {
		updateView();
	}

	private void resetGame() {
		chessMatch = new ChessMatch();
		captured.clear();
		moveHistory.clear();
		lastMoveSource = null;
		lastMoveTarget = null;
		feedbackMessage = "";
		clearSelection();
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
			int turnBefore = chessMatch.getTurn();
			Color playerBefore = chessMatch.getCurrentPlayer();
			ChessPiece capturedPiece = chessMatch.performChessMove(origin, clicked);

			if (capturedPiece != null) {
				captured.add(capturedPiece);
			}

			lastMoveSource = origin;
			lastMoveTarget = clicked;
			feedbackMessage = "";
			clearSelection();

			String promotedSuffix = "";
			if (chessMatch.getPromoted() != null) {
				String chosenType = openPromotionDialog();
				promotedSuffix = "=" + chosenType;
			}

			String playerLabel = playerBefore == Color.WHITE ? "Brancas" : "Pretas";
			String actionSymbol = capturedPiece != null ? " x " : " -> ";
			String suffix = "";
			if (chessMatch.getCheckMate()) {
				suffix = " #";
			}
			else if (chessMatch.getCheck()) {
				suffix = " +";
			}
			moveHistory.add(turnBefore + ". " + playerLabel + ": " + origin + actionSymbol + clicked + promotedSuffix + suffix);
			moveHistoryList.scrollTo(moveHistory.size() - 1);

			updateView();

			if (chessMatch.getCheckMate()) {
				String winner = chessMatch.getCurrentPlayer() == Color.WHITE ? "BRANCAS" : "PRETAS";
				Alerts.showAlert("Fim de Jogo", "XEQUE-MATE!", "Vencedor: " + winner, AlertType.INFORMATION);
			}
		}
		catch (ChessException e) {
			feedbackMessage = e.getMessage();
			clearSelection();
			updateView();
		}
	}

	private String openPromotionDialog() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/PromotionDialog.fxml"));
			Parent parent = loader.load();

			PromotionDialogController controller = loader.getController();
			controller.setChessMatch(chessMatch);
			controller.subscribeDataChangeListener(this);

			Stage dialogStage = new Stage();
			dialogStage.setTitle("Promoção");
			Scene scene = new Scene(parent);
			scene.getStylesheets().add(getClass().getResource("/gui/chess.css").toExternalForm());
			dialogStage.setScene(scene);
			dialogStage.setResizable(false);
			if (ChessGuiApp.getMainScene() != null) {
				dialogStage.initOwner(ChessGuiApp.getMainScene().getWindow());
			}
			dialogStage.initModality(Modality.WINDOW_MODAL);
			dialogStage.showAndWait();

			return controller.getSelectedType();
		}
		catch (IOException e) {
			Alerts.showAlert("Erro", "Erro ao abrir janela de promoção", e.getMessage(), AlertType.ERROR);
			return "Q";
		}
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
		lblCurrentPlayer.getStyleClass().removeAll("player-white-turn", "player-black-turn");
		if (chessMatch.getCurrentPlayer() == Color.WHITE) {
			lblCurrentPlayer.setText("Vez: BRANCAS");
			lblCurrentPlayer.getStyleClass().add("player-white-turn");
		}
		else {
			lblCurrentPlayer.setText("Vez: PRETAS");
			lblCurrentPlayer.getStyleClass().add("player-black-turn");
		}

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

		updateCapturedPanes();
	}

	private void updateCapturedPanes() {
		capturedWhitePane.getChildren().clear();
		capturedBlackPane.getChildren().clear();

		List<ChessPiece> whiteCaptured = captured.stream().filter(x -> x.getColor() == Color.WHITE).collect(Collectors.toList());
		List<ChessPiece> blackCaptured = captured.stream().filter(x -> x.getColor() == Color.BLACK).collect(Collectors.toList());

		for (ChessPiece p : whiteCaptured) {
			Label lbl = new Label(PieceSymbols.getSymbol(p));
			lbl.getStyleClass().add("captured-piece-white");
			capturedWhitePane.getChildren().add(lbl);
		}

		for (ChessPiece p : blackCaptured) {
			Label lbl = new Label(PieceSymbols.getSymbol(p));
			lbl.getStyleClass().add("captured-piece-black");
			capturedBlackPane.getChildren().add(lbl);
		}
	}
}
