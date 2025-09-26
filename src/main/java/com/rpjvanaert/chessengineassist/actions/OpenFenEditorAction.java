package com.rpjvanaert.chessengineassist.actions;

import com.rpjvanaert.chessengineassist.ui.FenEditorWindow;

import javax.swing.*;

/**
 * Action to open the FEN editor window from IntelliJ IDEA menu.
 * 
 * Note: This is a stub implementation that works without IntelliJ SDK.
 * When building as IntelliJ plugin with proper SDK, replace with:
 * - extends AnAction
 * - actionPerformed(AnActionEvent e)
 * - get Project from e.getProject()
 */
public class OpenFenEditorAction {
    
    /**
     * When used as IntelliJ plugin, this should be:
     * public void actionPerformed(AnActionEvent e) {
     *     Project project = e.getProject();
     *     // ... implementation
     * }
     */
    public void actionPerformed(Object e) {
        // Fallback implementation for standalone use
        SwingUtilities.invokeLater(() -> {
            FenEditorWindow window = new FenEditorWindow();
            window.setTitle("Chess FEN Editor");
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
    
    // Main method for testing
    public static void main(String[] args) {
        new OpenFenEditorAction().actionPerformed(null);
    }
}