package gui.util;

import chess.ChessPiece;

public class PieceSymbols {

	public static String getSymbol(ChessPiece piece) {
		if (piece == null) {
			return "";
		}
		return getSymbol(piece.toString());
	}

	public static String getSymbol(String type) {
		switch (type) {
		case "K":
			return "\u265A";
		case "Q":
			return "\u265B";
		case "R":
			return "\u265C";
		case "B":
			return "\u265D";
		case "N":
			return "\u265E";
		case "P":
			return "\u265F";
		default:
			return "";
		}
	}
}
