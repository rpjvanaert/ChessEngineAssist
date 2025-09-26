package com.rpjvanaert.chessengineassist.ui;

import com.rpjvanaert.chessengineassist.model.FenPosition;
import com.rpjvanaert.chessengineassist.parser.FenParser;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * A standalone window for editing and visualizing FEN strings.
 */
public class FenEditorWindow extends JFrame {
    
    private JTextArea fenTextArea;
    private ChessBoardPanel chessBoardPanel;
    private JLabel statusLabel;
    private JLabel activeColorLabel;
    private JLabel castlingLabel;
    private JLabel enPassantLabel;
    private JLabel halfmoveLabel;
    private JLabel fullmoveLabel;
    
    public FenEditorWindow() {
        initializeWindow();
        createComponents();
        layoutComponents();
        addEventListeners();
        
        // Set initial position to starting position
        fenTextArea.setText(FenParser.STARTING_POSITION);
        updateChessBoard();
    }
    
    private void initializeWindow() {
        setTitle("Chess FEN Editor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        
        // Try to set a nice icon
        try {
            // This would work if we had a proper icon file
            // setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/icons/chess.png")));
        } catch (Exception e) {
            // Ignore if icon is not available
        }
    }
    
    private void createComponents() {
        // FEN text area
        fenTextArea = new JTextArea(4, 50);
        fenTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        fenTextArea.setLineWrap(true);
        fenTextArea.setWrapStyleWord(true);
        fenTextArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Chess board panel
        chessBoardPanel = new ChessBoardPanel();
        chessBoardPanel.setSquareSize(60);
        
        // Status and info labels
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        activeColorLabel = new JLabel("-");
        castlingLabel = new JLabel("-");
        enPassantLabel = new JLabel("-");
        halfmoveLabel = new JLabel("-");
        fullmoveLabel = new JLabel("-");
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Top panel - FEN input
        JPanel topPanel = createFenInputPanel();
        add(topPanel, BorderLayout.NORTH);
        
        // Center panel - Chess board and info
        JPanel centerPanel = new JPanel(new BorderLayout());
        
        // Board in center
        JPanel boardPanel = new JPanel(new FlowLayout());
        boardPanel.setBorder(new TitledBorder("Chess Board"));
        boardPanel.add(chessBoardPanel);
        centerPanel.add(boardPanel, BorderLayout.CENTER);
        
        // Info panel on right
        JPanel infoPanel = createInfoPanel();
        centerPanel.add(infoPanel, BorderLayout.EAST);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel - Status
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        bottomPanel.add(statusLabel, BorderLayout.WEST);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createFenInputPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("FEN String"));
        
        JScrollPane scrollPane = new JScrollPane(fenTextArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton updateButton = new JButton("Update Board");
        updateButton.setToolTipText("Parse FEN and update the chess board display");
        
        JButton resetButton = new JButton("Reset");
        resetButton.setToolTipText("Reset to starting position");
        
        JButton validateButton = new JButton("Validate");
        validateButton.setToolTipText("Validate FEN string without updating board");
        
        JButton examplesButton = new JButton("Examples");
        examplesButton.setToolTipText("Load example positions");
        
        buttonPanel.add(updateButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(validateButton);
        buttonPanel.add(examplesButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new TitledBorder("Position Information"));
        panel.setPreferredSize(new Dimension(200, 0));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 5, 3, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Labels and values
        String[] labels = {"Active Color:", "Castling Rights:", "En Passant:", "Halfmove Clock:", "Fullmove Number:"};
        JLabel[] valueLabels = {activeColorLabel, castlingLabel, enPassantLabel, halfmoveLabel, fullmoveLabel};
        
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.gridwidth = 1;
            panel.add(new JLabel(labels[i]), gbc);
            
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            panel.add(valueLabels[i], gbc);
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0.0;
        }
        
        // Add some spacing at the bottom
        gbc.gridx = 0;
        gbc.gridy = labels.length;
        gbc.weighty = 1.0;
        panel.add(Box.createVerticalGlue(), gbc);
        
        return panel;
    }
    
    private void addEventListeners() {
        // Update button
        JButton updateButton = findButtonByText("Update Board");
        if (updateButton != null) {
            updateButton.addActionListener(e -> updateChessBoard());
        }
        
        // Reset button
        JButton resetButton = findButtonByText("Reset");
        if (resetButton != null) {
            resetButton.addActionListener(e -> {
                fenTextArea.setText(FenParser.STARTING_POSITION);
                updateChessBoard();
            });
        }
        
        // Validate button
        JButton validateButton = findButtonByText("Validate");
        if (validateButton != null) {
            validateButton.addActionListener(e -> validateFenString());
        }
        
        // Examples button
        JButton examplesButton = findButtonByText("Examples");
        if (examplesButton != null) {
            examplesButton.addActionListener(e -> showExampleMenu(examplesButton));
        }
    }
    
    private JButton findButtonByText(String text) {
        return findButtonByText(this, text);
    }
    
    private JButton findButtonByText(Container container, String text) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton && text.equals(((JButton) component).getText())) {
                return (JButton) component;
            } else if (component instanceof Container) {
                JButton found = findButtonByText((Container) component, text);
                if (found != null) return found;
            }
        }
        return null;
    }
    
    private void updateChessBoard() {
        String fenString = fenTextArea.getText().trim();
        
        try {
            FenPosition position = FenParser.parse(fenString);
            chessBoardPanel.setPosition(position);
            
            // Update info labels
            updateInfoLabels(position);
            
            statusLabel.setText("Valid FEN - Board updated");
            statusLabel.setForeground(Color.BLACK);
            
        } catch (FenParser.FenParseException e) {
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setForeground(Color.RED);
            clearInfoLabels();
        }
    }
    
    private void validateFenString() {
        String fenString = fenTextArea.getText().trim();
        
        if (FenParser.isValid(fenString)) {
            statusLabel.setText("FEN string is valid");
            statusLabel.setForeground(Color.GREEN.darker());
        } else {
            try {
                FenParser.parse(fenString);
            } catch (FenParser.FenParseException e) {
                statusLabel.setText("Invalid FEN: " + e.getMessage());
                statusLabel.setForeground(Color.RED);
            }
        }
    }
    
    private void updateInfoLabels(FenPosition position) {
        activeColorLabel.setText(position.getActiveColor() == FenPosition.Color.WHITE ? "White" : "Black");
        castlingLabel.setText(position.getCastlingRights());
        enPassantLabel.setText(position.getEnPassantTarget());
        halfmoveLabel.setText(String.valueOf(position.getHalfmoveClock()));
        fullmoveLabel.setText(String.valueOf(position.getFullmoveNumber()));
    }
    
    private void clearInfoLabels() {
        activeColorLabel.setText("-");
        castlingLabel.setText("-");
        enPassantLabel.setText("-");
        halfmoveLabel.setText("-");
        fullmoveLabel.setText("-");
    }
    
    private void showExampleMenu(Component source) {
        JPopupMenu menu = new JPopupMenu();
        
        String[] examples = {
            "Starting Position|" + FenParser.STARTING_POSITION,
            "Scholar's Mate|r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 4 4",
            "King and Queen vs King|8/8/8/8/8/8/4K3/4Q2k w - - 0 1",
            "Sicilian Defense|rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq c6 0 2",
            "French Defense|rnbqkbnr/pppp1ppp/4p3/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
            "Endgame K+R vs K|8/8/8/8/8/8/4K3/4R2k w - - 0 1",
            "Empty Board|8/8/8/8/8/8/8/8 w - - 0 1",
            "Promotion Example|8/P7/8/8/8/8/7p/8 w - - 0 1"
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
    
    public String getFenString() {
        return fenTextArea.getText().trim();
    }
    
    public void setFenString(String fenString) {
        fenTextArea.setText(fenString);
        updateChessBoard();
    }
    
    // Main method for standalone testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FenEditorWindow window = new FenEditorWindow();
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
}