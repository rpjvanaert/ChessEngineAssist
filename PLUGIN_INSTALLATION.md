# IntelliJ IDEA Plugin Installation Guide

This guide explains how to install and use ChessEngineAssist as an IntelliJ IDEA plugin.

## Quick Start

### Option 1: Use as Standalone Application (Immediate)
If you want to use the chess FEN editor right away without setting up the full IntelliJ plugin:

```bash
git clone https://github.com/rpjvanaert/ChessEngineAssist.git
cd ChessEngineAssist
mvn compile
java -cp target/classes com.rpjvanaert.chessengineassist.ui.FenEditorWindow
```

### Option 2: Build as IntelliJ Plugin (Requires Setup)

## Prerequisites

- **IntelliJ IDEA**: 2023.2 or later
- **Java**: 11 or higher
- **Maven**: 3.6 or higher
- **Network Access**: To JetBrains repositories (cache-redirector.jetbrains.com)

## Step-by-Step Plugin Installation

### 1. Clone the Repository
```bash
git clone https://github.com/rpjvanaert/ChessEngineAssist.git
cd ChessEngineAssist
```

### 2. Configure Maven for IntelliJ Plugin Development

Update the `pom.xml` file to include IntelliJ Platform SDK:

**Add to the `<repositories>` section:**
```xml
<repositories>
    <repository>
        <id>jetbrains</id>
        <url>https://cache-redirector.jetbrains.com/intellij-dependencies</url>
    </repository>
</repositories>

<pluginRepositories>
    <pluginRepository>
        <id>jetbrains-plugins</id>
        <url>https://cache-redirector.jetbrains.com/plugins.jetbrains.com/maven</url>
    </pluginRepository>
</pluginRepositories>
```

**Add to the `<dependencies>` section:**
```xml
<dependency>
    <groupId>com.jetbrains.intellij.idea</groupId>
    <artifactId>ideaIC</artifactId>
    <version>2023.2.5</version>
    <scope>provided</scope>
</dependency>
```

**Add to the `<build><plugins>` section:**
```xml
<plugin>
    <groupId>org.jetbrains.intellij</groupId>
    <artifactId>intellij-maven-plugin</artifactId>
    <version>1.17.4</version>
    <configuration>
        <version>2023.2.5</version>
        <type>IC</type>
        <downloadSources>true</downloadSources>
        <updateSinceUntilBuild>false</updateSinceUntilBuild>
    </configuration>
</plugin>
```

### 3. Update Source Code for IntelliJ SDK

**Update `src/main/java/com/rpjvanaert/chessengineassist/actions/OpenFenEditorAction.java`:**
```java
package com.rpjvanaert.chessengineassist.actions;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.rpjvanaert.chessengineassist.ui.FenEditorWindow;

import javax.swing.*;

public class OpenFenEditorAction extends AnAction {
    
    @Override
    public void actionPerformed(AnActionEvent e) {
        Project project = e.getProject();
        if (project != null) {
            SwingUtilities.invokeLater(() -> {
                FenEditorWindow window = new FenEditorWindow();
                window.setTitle("Chess FEN Editor - " + project.getName());
                window.pack();
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            });
        }
    }
}
```

**Update `src/main/java/com/rpjvanaert/chessengineassist/toolwindow/FenEditorToolWindowFactory.java`:**
```java
package com.rpjvanaert.chessengineassist.toolwindow;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import com.rpjvanaert.chessengineassist.ui.FenEditorToolPanel;
import org.jetbrains.annotations.NotNull;

public class FenEditorToolWindowFactory implements ToolWindowFactory {
    
    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        FenEditorToolPanel fenEditorPanel = new FenEditorToolPanel();
        ContentFactory contentFactory = ContentFactory.SERVICE.getInstance();
        Content content = contentFactory.createContent(fenEditorPanel, "", false);
        toolWindow.getContentManager().addContent(content);
    }
}
```

### 4. Build the Plugin
```bash
mvn clean compile intellij:buildPlugin
```

This will create a plugin ZIP file in `target/distributions/`.

### 5. Install in IntelliJ IDEA

1. Open IntelliJ IDEA
2. Go to `File → Settings` (or `IntelliJ IDEA → Preferences` on macOS)
3. Navigate to `Plugins`
4. Click the gear icon (⚙️) and select `Install Plugin from Disk...`
5. Browse to your project's `target/distributions/` folder
6. Select the generated ZIP file (e.g., `chess-engine-assist-1.0.0.zip`)
7. Click `OK` and restart IntelliJ IDEA

## Using the Plugin

Once installed and IntelliJ IDEA is restarted, you can access the chess engine tools:

### Tool Window
1. Go to `View → Tool Windows → Chess FEN Editor`
2. The tool window will appear on the right side (by default)
3. You can dock, undock, or move it to any side of the IDE

### Menu Action
1. Go to `Tools → Chess Engine → Open FEN Editor`
2. This opens a standalone FEN editor window

## Features in IntelliJ IDEA

### Tool Window Features
- **Compact Design**: Optimized for IDE integration
- **Real-time Validation**: FEN strings are validated as you type
- **Chess Board Display**: Visual representation with piece symbols
- **Position Information**: Shows active color, castling rights, en passant
- **Example Positions**: Quick access to common chess positions
- **Auto-update**: Board updates automatically when FEN changes

### Standalone Window Features
- **Full-featured Editor**: Complete FEN editing environment
- **Larger Chess Board**: Better for detailed position analysis
- **Extended Examples**: More position examples and test cases
- **Export/Import**: Easy copying of FEN strings

## Troubleshooting

### Build Issues

**Problem**: Cannot access JetBrains repositories
```
Could not transfer artifact from cache-redirector.jetbrains.com
```

**Solutions**:
1. **Check Network**: Ensure you can access jetbrains.com
2. **Proxy Settings**: Configure Maven proxy if needed
3. **Alternative Repositories**: Use local IntelliJ installation
4. **Standalone Mode**: Use without IntelliJ SDK (current configuration)

### Plugin Not Loading

**Problem**: Plugin appears installed but doesn't work

**Solutions**:
1. **Check IntelliJ Version**: Ensure you're using 2023.2 or later
2. **Check Plugin Compatibility**: Verify build target matches your IntelliJ version
3. **Restart Required**: Always restart IntelliJ after plugin installation
4. **Check Logs**: Look in `Help → Show Log in Explorer/Finder`

### Tool Window Not Appearing

**Problem**: Can't find "Chess FEN Editor" in tool windows

**Solutions**:
1. **Check Plugin Status**: Go to Settings → Plugins, ensure plugin is enabled
2. **Manual Activation**: Go to `View → Tool Windows` and look for "Chess FEN Editor"
3. **Reset Layout**: Try `Window → Restore Default Layout`

## Development and Debugging

### Running Plugin in Development Mode
```bash
mvn intellij:runIde
```

This starts a new IntelliJ IDEA instance with your plugin loaded for testing.

### Plugin Structure
```
src/main/resources/META-INF/plugin.xml    # Plugin configuration
src/main/java/.../actions/                # Menu actions
src/main/java/.../toolwindow/             # Tool window components
src/main/java/.../ui/                     # UI components
```

### Debugging
1. **Enable Debug Logging**: Add to `plugin.xml`:
   ```xml
   <idea-version since-build="232" until-build="240.*"/>
   ```
2. **Use IntelliJ SDK Docs**: https://plugins.jetbrains.com/docs/intellij/
3. **Check Plugin DevKit**: Install the Plugin DevKit plugin for better development support

## Support

If you encounter issues:

1. **Check README.md**: For general usage and troubleshooting
2. **GitHub Issues**: Report bugs or request features
3. **IntelliJ Plugin Documentation**: https://plugins.jetbrains.com/docs/intellij/

## Alternative: Standalone Usage

If plugin installation is too complex, you can always use the tools as standalone applications:

```bash
# Full FEN editor window
java -cp target/classes com.rpjvanaert.chessengineassist.ui.FenEditorWindow

# Compact tool panel
java -cp target/classes com.rpjvanaert.chessengineassist.toolwindow.FenEditorToolWindowFactory

# Example demonstrations
java -cp target/classes com.rpjvanaert.chessengineassist.examples.FenParserExample
```

The standalone versions provide the same functionality without requiring IntelliJ IDEA integration.