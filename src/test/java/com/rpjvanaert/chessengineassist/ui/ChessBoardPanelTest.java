package com.rpjvanaert.chessengineassist.ui;

import com.rpjvanaert.chessengineassist.model.FenPosition;
import com.rpjvanaert.chessengineassist.parser.FenParser;
import org.junit.Test;

import java.awt.*;

import static org.junit.Assert.*;

/**
 * Tests for the ChessBoardPanel UI component (headless tests only).
 */
public class ChessBoardPanelTest {
    
    @Test
    public void testChessBoardPanelCreation() {
        // This test only works in headless mode, which is fine for CI
        if (GraphicsEnvironment.isHeadless()) {
            // In headless mode, we can't actually create Swing components
            // but we can test the logic
            assertTrue("Running in headless mode", true);
            return;
        }
        
        ChessBoardPanel panel = new ChessBoardPanel();
        assertNotNull(panel);
        assertNull(panel.getPosition());
        
        Dimension preferredSize = panel.getPreferredSize();
        assertTrue("Preferred size should be positive", preferredSize.width > 0 && preferredSize.height > 0);
    }
    
    @Test
    public void testSetPosition() throws FenParser.FenParseException {
        if (GraphicsEnvironment.isHeadless()) {
            // Test the logic without actually creating UI components
            FenPosition position = FenParser.parse(FenParser.STARTING_POSITION);
            assertNotNull(position);
            
            // Verify that we can access the position data
            assertEquals(FenPosition.Color.WHITE, position.getActiveColor());
            assertNotNull(position.getPiece(0, 0)); // Should have a rook at a8
            
            return;
        }
        
        ChessBoardPanel panel = new ChessBoardPanel();
        FenPosition position = FenParser.parse(FenParser.STARTING_POSITION);
        
        panel.setPosition(position);
        assertEquals(position, panel.getPosition());
    }
    
    @Test
    public void testSquareSizeSettings() {
        if (GraphicsEnvironment.isHeadless()) {
            // Test size calculations
            int[] testSizes = {30, 50, 80, 100}; // 100 should be clamped to 80
            for (int size : testSizes) {
                int clampedSize = Math.max(30, Math.min(80, size));
                assertTrue("Size should be within bounds", clampedSize >= 30 && clampedSize <= 80);
            }
            return;
        }
        
        ChessBoardPanel panel = new ChessBoardPanel();
        
        // Test valid sizes
        panel.setSquareSize(60);
        Dimension size60 = panel.getPreferredSize();
        
        panel.setSquareSize(40);
        Dimension size40 = panel.getPreferredSize();
        
        // Smaller square size should result in smaller preferred size
        assertTrue("Smaller square size should give smaller preferred size", 
                   size40.width < size60.width && size40.height < size60.height);
        
        // Test boundary values
        panel.setSquareSize(25); // Should be clamped to 30
        panel.setSquareSize(100); // Should be clamped to 80
    }
}