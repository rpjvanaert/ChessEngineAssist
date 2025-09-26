package com.rpjvanaert.chessengineassist.parser;

import com.rpjvanaert.chessengineassist.model.FenPosition;

/**
 * Parser for FEN (Forsyth-Edwards Notation) strings.
 */
public class FenParser {
    
    public static final String STARTING_POSITION = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    
    /**
     * Parses a FEN string into a FenPosition object.
     * @param fenString The FEN string to parse
     * @return FenPosition object representing the chess position
     * @throws FenParseException if the FEN string is invalid
     */
    public static FenPosition parse(String fenString) throws FenParseException {
        if (fenString == null || fenString.trim().isEmpty()) {
            throw new FenParseException("FEN string cannot be null or empty");
        }
        
        String[] parts = fenString.trim().split("\\s+");
        if (parts.length != 6) {
            throw new FenParseException("FEN string must have exactly 6 parts separated by spaces");
        }
        
        // Parse board position
        FenPosition.Piece[][] board = parseBoardPosition(parts[0]);
        
        // Parse active color
        FenPosition.Color activeColor = parseActiveColor(parts[1]);
        
        // Parse castling rights
        String castlingRights = parseCastlingRights(parts[2]);
        
        // Parse en passant target
        String enPassantTarget = parseEnPassantTarget(parts[3]);
        
        // Parse halfmove clock
        int halfmoveClock = parseHalfmoveClock(parts[4]);
        
        // Parse fullmove number
        int fullmoveNumber = parseFullmoveNumber(parts[5]);
        
        return new FenPosition(board, activeColor, castlingRights, enPassantTarget, halfmoveClock, fullmoveNumber);
    }
    
    private static FenPosition.Piece[][] parseBoardPosition(String boardString) throws FenParseException {
        FenPosition.Piece[][] board = new FenPosition.Piece[8][8];
        String[] ranks = boardString.split("/");
        
        if (ranks.length != 8) {
            throw new FenParseException("Board position must have exactly 8 ranks separated by '/'");
        }
        
        for (int rank = 0; rank < 8; rank++) {
            String rankString = ranks[rank];
            int file = 0;
            
            for (int i = 0; i < rankString.length(); i++) {
                char c = rankString.charAt(i);
                
                if (Character.isDigit(c)) {
                    int emptySquares = Character.getNumericValue(c);
                    if (emptySquares < 1 || emptySquares > 8) {
                        throw new FenParseException("Invalid number of empty squares: " + emptySquares);
                    }
                    file += emptySquares;
                } else {
                    if (file >= 8) {
                        throw new FenParseException("Too many pieces in rank " + (rank + 1));
                    }
                    try {
                        board[rank][file] = FenPosition.Piece.fromFenChar(c);
                        file++;
                    } catch (IllegalArgumentException e) {
                        throw new FenParseException("Invalid piece character: " + c);
                    }
                }
            }
            
            if (file != 8) {
                throw new FenParseException("Rank " + (rank + 1) + " does not have exactly 8 squares");
            }
        }
        
        return board;
    }
    
    private static FenPosition.Color parseActiveColor(String colorString) throws FenParseException {
        if ("w".equals(colorString)) {
            return FenPosition.Color.WHITE;
        } else if ("b".equals(colorString)) {
            return FenPosition.Color.BLACK;
        } else {
            throw new FenParseException("Active color must be 'w' or 'b', got: " + colorString);
        }
    }
    
    private static String parseCastlingRights(String castlingString) throws FenParseException {
        if ("-".equals(castlingString)) {
            return castlingString;
        }
        
        // Validate castling rights string
        for (char c : castlingString.toCharArray()) {
            if (c != 'K' && c != 'Q' && c != 'k' && c != 'q') {
                throw new FenParseException("Invalid castling rights character: " + c);
            }
        }
        
        return castlingString;
    }
    
    private static String parseEnPassantTarget(String enPassantString) throws FenParseException {
        if ("-".equals(enPassantString)) {
            return enPassantString;
        }
        
        // Validate en passant target square
        if (enPassantString.length() != 2) {
            throw new FenParseException("En passant target must be 2 characters or '-'");
        }
        
        char file = enPassantString.charAt(0);
        char rank = enPassantString.charAt(1);
        
        if (file < 'a' || file > 'h') {
            throw new FenParseException("En passant file must be a-h, got: " + file);
        }
        
        if (rank != '3' && rank != '6') {
            throw new FenParseException("En passant rank must be 3 or 6, got: " + rank);
        }
        
        return enPassantString;
    }
    
    private static int parseHalfmoveClock(String halfmoveString) throws FenParseException {
        try {
            int halfmoveClock = Integer.parseInt(halfmoveString);
            if (halfmoveClock < 0) {
                throw new FenParseException("Halfmove clock cannot be negative: " + halfmoveClock);
            }
            return halfmoveClock;
        } catch (NumberFormatException e) {
            throw new FenParseException("Invalid halfmove clock: " + halfmoveString);
        }
    }
    
    private static int parseFullmoveNumber(String fullmoveString) throws FenParseException {
        try {
            int fullmoveNumber = Integer.parseInt(fullmoveString);
            if (fullmoveNumber < 1) {
                throw new FenParseException("Fullmove number must be at least 1: " + fullmoveNumber);
            }
            return fullmoveNumber;
        } catch (NumberFormatException e) {
            throw new FenParseException("Invalid fullmove number: " + fullmoveString);
        }
    }
    
    /**
     * Validates a FEN string without parsing it completely.
     * @param fenString The FEN string to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValid(String fenString) {
        try {
            parse(fenString);
            return true;
        } catch (FenParseException e) {
            return false;
        }
    }
    
    public static class FenParseException extends Exception {
        public FenParseException(String message) {
            super(message);
        }
    }
}