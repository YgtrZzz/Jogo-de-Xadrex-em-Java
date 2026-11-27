package gui;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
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
	}
}
