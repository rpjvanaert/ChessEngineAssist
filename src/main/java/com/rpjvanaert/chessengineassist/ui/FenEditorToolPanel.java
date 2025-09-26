package com.rpjvanaert.chessengineassist.ui;

import com.rpjvanaert.chessengineassist.model.FenPosition;
import com.rpjvanaert.chessengineassist.parser.FenParser;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

/**
 * A tool panel for IntelliJ IDEA that provides FEN editing capabilities.
 */
public class FenEditorToolPanel extends JPanel {
    
    private JTextArea fenTextArea;
    private ChessBoardPanel chessBoardPanel;
    private JLabel statusLabel;
    private JLabel activeColorLabel;
    private JLabel castlingLabel;
    private JLabel enPassantLabel;
    
    public FenEditorToolPanel() {
        setLayout(new BorderLayout());
        initializeComponents();
        layoutComponents();
        addEventListeners();
        
        // Set initial position
        fenTextArea.setText(FenParser.STARTING_POSITION);
        updateChessBoard();
    }
    
    private void initializeComponents() {
        // FEN text area
        fenTextArea = new JTextArea(3, 30);
        fenTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        fenTextArea.setLineWrap(true);
        fenTextArea.setWrapStyleWord(true);
        
        // Chess board panel - smaller for tool window
        chessBoardPanel = new ChessBoardPanel();
        chessBoardPanel.setSquareSize(35);
        chessBoardPanel.setShowCoordinates(true);
        
        // Status and info labels
        statusLabel = new JLabel("Ready");
        activeColorLabel = new JLabel("-");
        castlingLabel = new JLabel("-");
        enPassantLabel = new JLabel("-");
    }
    
    private void layoutComponents() {
        // Top panel - FEN input
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(new TitledBorder("FEN String"));
        
        JScrollPane scrollPane = new JScrollPane(fenTextArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        topPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 2));
        
        JButton updateButton = new JButton("Update");
        updateButton.setToolTipText("Parse FEN and update board");
        updateButton.addActionListener(e -> updateChessBoard());
        
        JButton resetButton = new JButton("Reset");
        resetButton.setToolTipText("Reset to starting position");
        resetButton.addActionListener(e -> {
            fenTextArea.setText(FenParser.STARTING_POSITION);
            updateChessBoard();
        });
        
        JButton examplesButton = new JButton("Examples");
        examplesButton.setToolTipText("Load example positions");
        examplesButton.addActionListener(e -> showExampleMenu(examplesButton));
        
        buttonPanel.add(updateButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(examplesButton);
        
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);
        
        // Center panel - Chess board
        JPanel centerPanel = new JPanel(new FlowLayout());
        centerPanel.setBorder(new TitledBorder("Board"));
        centerPanel.add(chessBoardPanel);
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel - Info
        JPanel infoPanel = createInfoPanel();
        add(infoPanel, BorderLayout.SOUTH);
        
        // Status at very bottom
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.PLAIN, 10f));
        statusPanel.add(statusLabel, BorderLayout.WEST);
        add(statusPanel, BorderLayout.PAGE_END);
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("Position Info"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 3, 2, 3);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Use smaller font for compact display
        Font smallFont = new Font(Font.SANS_SERIF, Font.PLAIN, 10);
        
        String[] labels = {"Color:", "Castling:", "En Passant:"};
        JLabel[] valueLabels = {activeColorLabel, castlingLabel, enPassantLabel};
        
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.gridwidth = 1;
            JLabel label = new JLabel(labels[i]);
            label.setFont(smallFont);
            panel.add(label, gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            valueLabels[i].setFont(smallFont);
            panel.add(valueLabels[i], gbc);
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0.0;
        }
        
        return panel;
    }
    
    private void addEventListeners() {
        // Auto-update on text change with a small delay
        Timer updateTimer = new Timer(500, e -> updateChessBoard());
        updateTimer.setRepeats(false);
        
        fenTextArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updateTimer.restart();
            }
            
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updateTimer.restart();
            }
            
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updateTimer.restart();
            }
        });
    }
    
    private void updateChessBoard() {
        String fenString = fenTextArea.getText().trim();
        
        try {
            FenPosition position = FenParser.parse(fenString);
            chessBoardPanel.setPosition(position);
            
            // Update info labels
            updateInfoLabels(position);
            
            statusLabel.setText("Valid FEN");
            statusLabel.setForeground(new Color(0, 120, 0));
            
        } catch (FenParser.FenParseException e) {
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setForeground(Color.RED);
            clearInfoLabels();
        }
    }
    
    private void updateInfoLabels(FenPosition position) {
        activeColorLabel.setText(position.getActiveColor() == FenPosition.Color.WHITE ? "White" : "Black");
        castlingLabel.setText(position.getCastlingRights());
        enPassantLabel.setText(position.getEnPassantTarget());
    }
    
    private void clearInfoLabels() {
        activeColorLabel.setText("-");
        castlingLabel.setText("-");
        enPassantLabel.setText("-");
    }
    
    private void showExampleMenu(Component source) {
        JPopupMenu menu = new JPopupMenu();
        
        String[] examples = {
            "Starting Position|" + FenParser.STARTING_POSITION,
            "Scholar's Mate|r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 4 4",
            "Sicilian Defense|rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq c6 0 2",
            "Endgame K+Q vs K|8/8/8/8/8/8/4K3/4Q2k w - - 0 1",
            "Empty Board|8/8/8/8/8/8/8/8 w - - 0 1"
        };
        
        for (String example : examples) {
            String[] parts = example.split("\\|");
            JMenuItem item = new JMenuItem(parts[0]);
            item.addActionListener(e -> {
                fenTextArea.setText(parts[1]);
                updateChessBoard();
            });
            menu.add(item);
        }
        
        menu.show(source, 0, source.getHeight());
    }
}