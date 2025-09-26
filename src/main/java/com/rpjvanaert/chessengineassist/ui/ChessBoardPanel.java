package com.rpjvanaert.chessengineassist.ui;

import com.rpjvanaert.chessengineassist.model.FenPosition;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * A standalone Swing panel that displays a chess board with pieces based on a FEN position.
 */
public class ChessBoardPanel extends JPanel {
    
    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);
    private static final Color HIGHLIGHT_COLOR = new Color(255, 255, 0, 128);
    private static final Color BORDER_COLOR = new Color(139, 69, 19);
    
    private FenPosition position;
    private int squareSize = 50;
    private int highlightedRow = -1;
    private int highlightedCol = -1;
    private boolean showCoordinates = true;
    
    public ChessBoardPanel() {
        setPreferredSize(calculatePreferredSize());
        setBackground(Color.WHITE);
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (position != null) {
                    int boardStartX = showCoordinates ? 20 : 0;
                    int boardStartY = showCoordinates ? 10 : 0;
                    
                    int col = (e.getX() - boardStartX) / squareSize;
                    int row = (e.getY() - boardStartY) / squareSize;
                    
                    if (row >= 0 && row < 8 && col >= 0 && col < 8) {
                        highlightedRow = row;
                        highlightedCol = col;
                        repaint();
                        
                        // Show piece info
                        FenPosition.Piece piece = position.getPiece(row, col);
                        String info = "Square: " + (char)('a' + col) + (8 - row);
                        if (piece != null) {
                            info += " - " + piece.getColor() + " " + piece.getType();
                        } else {
                            info += " - Empty";
                        }
                        setToolTipText(info);
                    }
                }
            }
        });
    }
    
    public void setPosition(FenPosition position) {
        this.position = position;
        repaint();
    }
    
    public FenPosition getPosition() {
        return position;
    }
    
    public void setSquareSize(int squareSize) {
        this.squareSize = Math.max(30, Math.min(80, squareSize));
        setPreferredSize(calculatePreferredSize());
        revalidate();
        repaint();
    }
    
    public void setShowCoordinates(boolean showCoordinates) {
        this.showCoordinates = showCoordinates;
        setPreferredSize(calculatePreferredSize());
        revalidate();
        repaint();
    }
    
    private Dimension calculatePreferredSize() {
        int boardSize = 8 * squareSize;
        int margin = showCoordinates ? 25 : 5;
        return new Dimension(boardSize + margin * 2, boardSize + margin * 2);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        int boardStartX = showCoordinates ? 20 : 5;
        int boardStartY = showCoordinates ? 15 : 5;
        
        // Draw board squares
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                int x = boardStartX + col * squareSize;
                int y = boardStartY + row * squareSize;
                
                Color squareColor = (row + col) % 2 == 0 ? LIGHT_SQUARE : DARK_SQUARE;
                g2d.setColor(squareColor);
                g2d.fillRect(x, y, squareSize, squareSize);
                
                // Draw highlight
                if (row == highlightedRow && col == highlightedCol) {
                    g2d.setColor(HIGHLIGHT_COLOR);
                    g2d.fillRect(x, y, squareSize, squareSize);
                }
            }
        }
        
        // Draw coordinates
        if (showCoordinates) {
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            FontMetrics fm = g2d.getFontMetrics();
            
            // Rank numbers (1-8)
            for (int row = 0; row < 8; row++) {
                String rank = String.valueOf(8 - row);
                int y = boardStartY + row * squareSize + squareSize / 2 + fm.getAscent() / 2;
                g2d.drawString(rank, 5, y);
            }
            
            // File letters (a-h)  
            for (int col = 0; col < 8; col++) {
                String file = String.valueOf((char)('a' + col));
                int x = boardStartX + col * squareSize + squareSize / 2 - fm.stringWidth(file) / 2;
                g2d.drawString(file, x, boardStartY + 8 * squareSize + 15);
            }
        }
        
        // Draw pieces
        if (position != null) {
            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    FenPosition.Piece piece = position.getPiece(row, col);
                    if (piece != null) {
                        int x = boardStartX + col * squareSize;
                        int y = boardStartY + row * squareSize;
                        drawPiece(g2d, piece, x, y, squareSize);
                    }
                }
            }
        }
        
        // Draw border
        g2d.setColor(BORDER_COLOR);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(boardStartX - 1, boardStartY - 1, 8 * squareSize + 2, 8 * squareSize + 2);
        
        g2d.dispose();
    }
    
    private void drawPiece(Graphics2D g2d, FenPosition.Piece piece, int x, int y, int size) {
        String pieceSymbol = getPieceSymbol(piece);
        
        // Try to use chess symbols if available, otherwise use letters
        Font font = new Font("DejaVu Sans", Font.PLAIN, (int)(size * 0.7));
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        
        // Calculate text position
        int textX = x + (size - fm.stringWidth(pieceSymbol)) / 2;
        int textY = y + ((size - fm.getHeight()) / 2) + fm.getAscent();
        
        // Draw piece shadow for better visibility
        g2d.setColor(Color.GRAY);
        g2d.drawString(pieceSymbol, textX + 1, textY + 1);
        
        // Draw piece
        Color pieceColor = piece.getColor() == FenPosition.Color.WHITE ? Color.WHITE : Color.BLACK;
        g2d.setColor(pieceColor);
        g2d.drawString(pieceSymbol, textX, textY);
        
        // Draw outline for better visibility
        g2d.setColor(piece.getColor() == FenPosition.Color.WHITE ? Color.BLACK : Color.WHITE);
        g2d.setStroke(new BasicStroke(1));
        // Simple outline by drawing the text slightly offset
        g2d.drawString(pieceSymbol, textX - 1, textY);
        g2d.drawString(pieceSymbol, textX + 1, textY);
        g2d.drawString(pieceSymbol, textX, textY - 1);
        g2d.drawString(pieceSymbol, textX, textY + 1);
    }
    
    private String getPieceSymbol(FenPosition.Piece piece) {
        // Try to use Unicode chess symbols first, fall back to letters
        try {
            switch (piece.getType()) {
                case KING: return piece.getColor() == FenPosition.Color.WHITE ? "♔" : "♚";
                case QUEEN: return piece.getColor() == FenPosition.Color.WHITE ? "♕" : "♛";
                case ROOK: return piece.getColor() == FenPosition.Color.WHITE ? "♖" : "♜";
                case BISHOP: return piece.getColor() == FenPosition.Color.WHITE ? "♗" : "♝";
                case KNIGHT: return piece.getColor() == FenPosition.Color.WHITE ? "♘" : "♞";
                case PAWN: return piece.getColor() == FenPosition.Color.WHITE ? "♙" : "♟";
                default: return "?";
            }
        } catch (Exception e) {
            // Fallback to letters if Unicode symbols are not available
            char symbol;
            switch (piece.getType()) {
                case KING: symbol = 'K'; break;
                case QUEEN: symbol = 'Q'; break;
                case ROOK: symbol = 'R'; break;
                case BISHOP: symbol = 'B'; break;
                case KNIGHT: symbol = 'N'; break;
                case PAWN: symbol = 'P'; break;
                default: symbol = '?'; break;
            }
            return piece.getColor() == FenPosition.Color.WHITE ? 
                String.valueOf(symbol) : String.valueOf(Character.toLowerCase(symbol));
        }
    }
    
    public void clearHighlight() {
        highlightedRow = -1;
        highlightedCol = -1;
        repaint();
    }
    
    @Override
    public Dimension getPreferredSize() {
        return calculatePreferredSize();
    }
}