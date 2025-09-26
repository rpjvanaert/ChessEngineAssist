package com.rpjvanaert.chessengineassist.toolwindow;

import com.rpjvanaert.chessengineassist.ui.FenEditorToolPanel;

import javax.swing.*;

/**
 * Factory for creating the FEN editor tool window in IntelliJ IDEA.
 * 
 * Note: This is a stub implementation that works without IntelliJ SDK.
 * When building as IntelliJ plugin with proper SDK, replace with:
 * - implements ToolWindowFactory
 * - createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow)
 * - Use ContentFactory.SERVICE.getInstance()
 */
public class FenEditorToolWindowFactory {
    
    /**
     * When used as IntelliJ plugin, this should be:
     * public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
     *     FenEditorToolPanel fenEditorPanel = new FenEditorToolPanel();
     *     ContentFactory contentFactory = ContentFactory.SERVICE.getInstance();
     *     Content content = contentFactory.createContent(fenEditorPanel, "", false);
     *     toolWindow.getContentManager().addContent(content);
     * }
     */
    public void createToolWindowContent(Object project, Object toolWindow) {
        // Fallback implementation for standalone testing
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Chess FEN Editor Tool Panel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new FenEditorToolPanel());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
    
    // Main method for testing
    public static void main(String[] args) {
        new FenEditorToolWindowFactory().createToolWindowContent(null, null);
    }
}