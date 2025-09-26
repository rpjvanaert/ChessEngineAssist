package com.rpjvanaert.chessengineassist.examples;

import com.rpjvanaert.chessengineassist.model.FenPosition;
import com.rpjvanaert.chessengineassist.parser.FenParser;

/**
 * Example demonstrating how to use the FEN parser and position model.
 */
public class FenParserExample {
    
    public static void main(String[] args) {
        System.out.println("Chess Engine Assist - FEN Parser Example");
        System.out.println("========================================");
        
        // Example 1: Parse starting position
        System.out.println("\n1. Parsing starting position:");
        String startingFen = FenParser.STARTING_POSITION;
        System.out.println("FEN: " + startingFen);
        
        try {
            FenPosition position = FenParser.parse(startingFen);
            printPositionInfo(position);
            printBoardSummary(position);
        } catch (FenParser.FenParseException e) {
            System.err.println("Error parsing FEN: " + e.getMessage());
        }
        
        // Example 2: Parse a mid-game position
        System.out.println("\n2. Parsing Scholar's Mate position:");
        String scholarsMate = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 4 4";
        System.out.println("FEN: " + scholarsMate);
        
        try {
            FenPosition position = FenParser.parse(scholarsMate);
            printPositionInfo(position);
        } catch (FenParser.FenParseException e) {
            System.err.println("Error parsing FEN: " + e.getMessage());
        }
        
        // Example 3: Test FEN validation
        System.out.println("\n3. Testing FEN validation:");
        String[] testFens = {
            FenParser.STARTING_POSITION,
            "8/8/8/8/8/8/8/8 w - - 0 1", // Empty board
            "invalid fen string", // Invalid
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w", // Incomplete
        };
        
        for (String fen : testFens) {
            boolean valid = FenParser.isValid(fen);
            System.out.printf("%-60s -> %s%n", 
                fen.length() > 55 ? fen.substring(0, 55) + "..." : fen, 
                valid ? "VALID" : "INVALID");
        }
        
        // Example 4: Position manipulation
        System.out.println("\n4. Working with position data:");
        try {
            FenPosition position = FenParser.parse(startingFen);
            
            // Check specific squares
            System.out.println("Pieces on the back rank:");
            for (int col = 0; col < 8; col++) {
                FenPosition.Piece piece = position.getPiece(0, col); // Black's back rank
                char file = (char)('a' + col);
                if (piece != null) {
                    System.out.printf("  %c8: %s %s%n", file, piece.getColor(), piece.getType());
                }
            }
            
            // Convert back to FEN
            String regeneratedFen = position.toFenString();
            System.out.println("\nRegenerated FEN: " + regeneratedFen);
            System.out.println("Matches original: " + startingFen.equals(regeneratedFen));
            
        } catch (FenParser.FenParseException e) {
            System.err.println("Error: " + e.getMessage());
        }
        
        System.out.println("\nExample complete!");
    }
    
    private static void printPositionInfo(FenPosition position) {
        System.out.println("Position Information:");
        System.out.println("  Active Color: " + position.getActiveColor());
        System.out.println("  Castling Rights: " + position.getCastlingRights());
        System.out.println("  En Passant Target: " + position.getEnPassantTarget());
        System.out.println("  Halfmove Clock: " + position.getHalfmoveClock());
        System.out.println("  Fullmove Number: " + position.getFullmoveNumber());
    }
    
    private static void printBoardSummary(FenPosition position) {
        System.out.println("Board Summary:");
        int whitePieces = 0, blackPieces = 0;
        
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                FenPosition.Piece piece = position.getPiece(row, col);
                if (piece != null) {
                    if (piece.getColor() == FenPosition.Color.WHITE) {
                        whitePieces++;
                    } else {
                        blackPieces++;
                    }
                }
            }
        }
        
        System.out.println("  White pieces: " + whitePieces);
        System.out.println("  Black pieces: " + blackPieces);
        System.out.println("  Total pieces: " + (whitePieces + blackPieces));
    }
}