package com.rpjvanaert.chessengineassist.model;

/**
 * Represents a chess position in FEN (Forsyth-Edwards Notation) format.
 */
public class FenPosition {
    
    public enum PieceType {
        KING, QUEEN, ROOK, BISHOP, KNIGHT, PAWN
    }
    
    public enum Color {
        WHITE, BLACK
    }
    
    public static class Piece {
        private final PieceType type;
        private final Color color;
        
        public Piece(PieceType type, Color color) {
            this.type = type;
            this.color = color;
        }
        
        public PieceType getType() { return type; }
        public Color getColor() { return color; }
        
        public char toFenChar() {
            char baseChar;
            switch (type) {
                case KING: baseChar = 'k'; break;
                case QUEEN: baseChar = 'q'; break;
                case ROOK: baseChar = 'r'; break;
                case BISHOP: baseChar = 'b'; break;
                case KNIGHT: baseChar = 'n'; break;
                case PAWN: baseChar = 'p'; break;
                default: throw new IllegalStateException("Unknown piece type: " + type);
            }
            return color == Color.WHITE ? Character.toUpperCase(baseChar) : baseChar;
        }
        
        public static Piece fromFenChar(char c) {
            Color color = Character.isUpperCase(c) ? Color.WHITE : Color.BLACK;
            char lowerChar = Character.toLowerCase(c);
            
            PieceType type;
            switch (lowerChar) {
                case 'k': type = PieceType.KING; break;
                case 'q': type = PieceType.QUEEN; break;
                case 'r': type = PieceType.ROOK; break;
                case 'b': type = PieceType.BISHOP; break;
                case 'n': type = PieceType.KNIGHT; break;
                case 'p': type = PieceType.PAWN; break;
                default: throw new IllegalArgumentException("Invalid piece character: " + c);
            }
            
            return new Piece(type, color);
        }
    }
    
    private final Piece[][] board; // [row][col], 8x8 board
    private final Color activeColor;
    private final String castlingRights;
    private final String enPassantTarget;
    private final int halfmoveClock;
    private final int fullmoveNumber;
    
    public FenPosition(Piece[][] board, Color activeColor, String castlingRights, 
                      String enPassantTarget, int halfmoveClock, int fullmoveNumber) {
        this.board = board;
        this.activeColor = activeColor;
        this.castlingRights = castlingRights;
        this.enPassantTarget = enPassantTarget;
        this.halfmoveClock = halfmoveClock;
        this.fullmoveNumber = fullmoveNumber;
    }
    
    public Piece getPiece(int row, int col) {
        if (row < 0 || row >= 8 || col < 0 || col >= 8) {
            return null;
        }
        return board[row][col];
    }
    
    public void setPiece(int row, int col, Piece piece) {
        if (row >= 0 && row < 8 && col >= 0 && col < 8) {
            board[row][col] = piece;
        }
    }
    
    public Color getActiveColor() { return activeColor; }
    public String getCastlingRights() { return castlingRights; }
    public String getEnPassantTarget() { return enPassantTarget; }
    public int getHalfmoveClock() { return halfmoveClock; }
    public int getFullmoveNumber() { return fullmoveNumber; }
    
    public String toFenString() {
        StringBuilder fen = new StringBuilder();
        
        // Board position
        for (int row = 0; row < 8; row++) {
            int emptyCount = 0;
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece == null) {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        fen.append(emptyCount);
                        emptyCount = 0;
                    }
                    fen.append(piece.toFenChar());
                }
            }
            if (emptyCount > 0) {
                fen.append(emptyCount);
            }
            if (row < 7) {
                fen.append("/");
            }
        }
        
        fen.append(" ");
        fen.append(activeColor == Color.WHITE ? "w" : "b");
        fen.append(" ");
        fen.append(castlingRights);
        fen.append(" ");
        fen.append(enPassantTarget);
        fen.append(" ");
        fen.append(halfmoveClock);
        fen.append(" ");
        fen.append(fullmoveNumber);
        
        return fen.toString();
    }
}