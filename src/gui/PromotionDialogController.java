package gui;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import chess.ChessMatch;
import chess.Color;
import gui.listeners.DataChangeListener;
import gui.util.PieceSymbols;
import gui.util.Utils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class PromotionDialogController implements Initializable {

	@FXML
	private Button btQueen;

	@FXML
	private Button btRook;

	@FXML
	private Button btBishop;

	@FXML
	private Button btKnight;

	private ChessMatch chessMatch;
	private String selectedType = "Q";
	private List<DataChangeListener> dataChangeListeners = new ArrayList<>();

	public void setChessMatch(ChessMatch chessMatch) {
		this.chessMatch = chessMatch;
		configurePieceIcons();
	}

	public String getSelectedType() {
		return selectedType;
	}

	public void subscribeDataChangeListener(DataChangeListener listener) {
		dataChangeListeners.add(listener);
	}

	private void notifyDataChangeListeners() {
		for (DataChangeListener listener : dataChangeListeners) {
			listener.onDataChanged();
		}
	}

	@FXML
	public void onBtQueenAction(ActionEvent event) {
		promoteAndClose("Q", event);
	}

	@FXML
	public void onBtRookAction(ActionEvent event) {
		promoteAndClose("R", event);
	}

	@FXML
	public void onBtBishopAction(ActionEvent event) {
		promoteAndClose("B", event);
	}

	@FXML
	public void onBtKnightAction(ActionEvent event) {
		promoteAndClose("N", event);
	}

	private void promoteAndClose(String type, ActionEvent event) {
		selectedType = type;
		if (chessMatch != null && chessMatch.getPromoted() != null) {
			chessMatch.replacePromotedPiece(type);
		}
		notifyDataChangeListeners();
		Utils.currentStage(event).close();
	}

	private void configurePieceIcons() {
		boolean isWhite = chessMatch != null && chessMatch.getPromoted() != null && chessMatch.getPromoted().getColor() == Color.WHITE;
		String pieceClass = isWhite ? "promo-glyph-white" : "promo-glyph-black";

		setButtonGlyph(btQueen, "Q", pieceClass);
		setButtonGlyph(btRook, "R", pieceClass);
		setButtonGlyph(btBishop, "B", pieceClass);
		setButtonGlyph(btKnight, "N", pieceClass);
	}

	private void setButtonGlyph(Button button, String type, String styleClass) {
		Label glyph = new Label(PieceSymbols.getSymbol(type));
		glyph.getStyleClass().add(styleClass);
		button.setGraphic(glyph);
	}

	@Override
	public void initialize(URL uri, ResourceBundle rb) {
		configurePieceIcons();
	}
}
