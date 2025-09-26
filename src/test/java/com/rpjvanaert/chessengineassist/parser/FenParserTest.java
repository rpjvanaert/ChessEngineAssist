package com.rpjvanaert.chessengineassist.parser;

import com.rpjvanaert.chessengineassist.model.FenPosition;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for the FEN parser.
 */
public class FenParserTest {
    
    @Test
    public void testParseStartingPosition() throws FenParser.FenParseException {
        String startingFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        FenPosition position = FenParser.parse(startingFen);
        
        assertNotNull(position);
        assertEquals(FenPosition.Color.WHITE, position.getActiveColor());
        assertEquals("KQkq", position.getCastlingRights());
        assertEquals("-", position.getEnPassantTarget());
        assertEquals(0, position.getHalfmoveClock());
        assertEquals(1, position.getFullmoveNumber());
        
        // Check some pieces
        FenPosition.Piece whiteKing = position.getPiece(7, 4);
        assertNotNull(whiteKing);
        assertEquals(FenPosition.PieceType.KING, whiteKing.getType());
        assertEquals(FenPosition.Color.WHITE, whiteKing.getColor());
        
        FenPosition.Piece blackQueen = position.getPiece(0, 3);
        assertNotNull(blackQueen);
        assertEquals(FenPosition.PieceType.QUEEN, blackQueen.getType());
        assertEquals(FenPosition.Color.BLACK, blackQueen.getColor());
    }
    
    @Test
    public void testParseCustomPosition() throws FenParser.FenParseException {
        String fen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 4 4";
        FenPosition position = FenParser.parse(fen);
        
        assertNotNull(position);
        assertEquals(FenPosition.Color.BLACK, position.getActiveColor());
        assertEquals(4, position.getHalfmoveClock());
        assertEquals(4, position.getFullmoveNumber());
    }
    
    @Test
    public void testToFenString() throws FenParser.FenParseException {
        String originalFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        FenPosition position = FenParser.parse(originalFen);
        String regeneratedFen = position.toFenString();
        
        assertEquals(originalFen, regeneratedFen);
    }
    
    @Test
    public void testValidateFen() {
        assertTrue(FenParser.isValid("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"));
        assertFalse(FenParser.isValid("invalid fen string"));
        assertFalse(FenParser.isValid("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR")); // Too few parts
        assertFalse(FenParser.isValid("")); // Empty string
        assertFalse(FenParser.isValid(null)); // Null string
    }
    
    @Test(expected = FenParser.FenParseException.class)
    public void testInvalidFenThrowsException() throws FenParser.FenParseException {
        FenParser.parse("invalid fen string");
    }
    
    @Test(expected = FenParser.FenParseException.class)
    public void testInvalidActiveColor() throws FenParser.FenParseException {
        FenParser.parse("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR x KQkq - 0 1");
    }
    
    @Test(expected = FenParser.FenParseException.class)
    public void testInvalidPieceCharacter() throws FenParser.FenParseException {
        FenParser.parse("rnbqkbnz/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
    }
    
    @Test
    public void testEmptyBoard() throws FenParser.FenParseException {
        String emptyBoardFen = "8/8/8/8/8/8/8/8 w - - 0 1";
        FenPosition position = FenParser.parse(emptyBoardFen);
        
        assertNotNull(position);
        
        // Check that all squares are empty
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertNull(position.getPiece(row, col));
            }
        }
    }
}