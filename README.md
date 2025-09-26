# ChessEngineAssist

A tool for IntelliJ IDEA to assist in developing chess engines, with features for FEN (Forsyth-Edwards Notation) string visualization and editing.

## Features

- **FEN String Parser**: Complete parsing and validation of FEN strings with detailed error messages
- **Chess Board Visualization**: Interactive chess board display with piece symbols
- **FEN Editor**: Standalone application for editing and testing FEN positions
- **IntelliJ IDEA Integration**: Tool window and menu actions for seamless IDE integration
- **Example Positions**: Quick access to common chess positions and test cases
- **Position Information**: Display of all FEN components (active color, castling rights, en passant, etc.)

## Installation and Usage

### Option 1: IntelliJ IDEA Plugin Installation

#### Prerequisites for Plugin Build
- IntelliJ IDEA 2023.2 or later
- Java 11 or higher
- Maven 3.6 or higher
- Access to JetBrains repositories (for IntelliJ Platform SDK)

#### Building the Plugin
1. **Clone the repository:**
   ```bash
   git clone https://github.com/rpjvanaert/ChessEngineAssist.git
   cd ChessEngineAssist
   ```

2. **Build the plugin (requires access to JetBrains repositories):**
   ```bash
   # Update pom.xml to include IntelliJ Platform SDK
   # Add the following dependencies and plugin configuration:
   ```
   
   Add to `pom.xml` dependencies section:
   ```xml
   <dependency>
       <groupId>com.jetbrains.intellij.idea</groupId>
       <artifactId>ideaIC</artifactId>
       <version>2023.2.5</version>
       <scope>provided</scope>
   </dependency>
   ```
   
   Add to `pom.xml` build plugins section:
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

3. **Update the action and tool window classes:**
   Replace the stub implementations in:
   - `src/main/java/com/rpjvanaert/chessengineassist/actions/OpenFenEditorAction.java`
   - `src/main/java/com/rpjvanaert/chessengineassist/toolwindow/FenEditorToolWindowFactory.java`
   
   With the proper IntelliJ SDK imports and method signatures (see comments in the files).

4. **Build the plugin:**
   ```bash
   mvn clean compile intellij:buildPlugin
   ```

5. **Install in IntelliJ IDEA:**
   - Go to `File → Settings → Plugins`
   - Click the gear icon → `Install Plugin from Disk`
   - Select the generated plugin ZIP file from `target/distributions/`
   - Restart IntelliJ IDEA

#### Using the Plugin in IntelliJ IDEA
After installation, you can access the chess engine tools:

1. **Tool Window**: View → Tool Windows → Chess FEN Editor
2. **Menu Action**: Tools → Chess Engine → Open FEN Editor

### Option 2: Standalone Application

#### Prerequisites
- Java 11 or higher
- Maven 3.6 or higher

#### Building and Running
```bash
# Clone and build
git clone https://github.com/rpjvanaert/ChessEngineAssist.git
cd ChessEngineAssist
mvn clean compile

# Run standalone FEN editor window
java -cp target/classes com.rpjvanaert.chessengineassist.ui.FenEditorWindow

# Run compact tool panel (IntelliJ-style)
java -cp target/classes com.rpjvanaert.chessengineassist.toolwindow.FenEditorToolWindowFactory

# Run example demonstrations
java -cp target/classes com.rpjvanaert.chessengineassist.examples.FenParserExample
```

#### Alternative Maven Execution
```bash
# Run with Maven
mvn compile exec:java -Dexec.mainClass="com.rpjvanaert.chessengineassist.ui.FenEditorWindow"
```

### Run Tests
```bash
mvn test
```
All 11 tests should pass in both GUI and headless environments.

## Usage Examples

### FEN Parser API
```java
import com.rpjvanaert.chessengineassist.parser.FenParser;
import com.rpjvanaert.chessengineassist.model.FenPosition;

// Parse a FEN string
String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
try {
    FenPosition position = FenParser.parse(fen);
    System.out.println("Active color: " + position.getActiveColor());
    System.out.println("Castling rights: " + position.getCastlingRights());
    
    // Get piece at specific square
    FenPosition.Piece piece = position.getPiece(0, 0); // a8 square
    if (piece != null) {
        System.out.println("Piece at a8: " + piece.getColor() + " " + piece.getType());
    }
} catch (FenParser.FenParseException e) {
    System.err.println("Invalid FEN: " + e.getMessage());
}

// Validate FEN without parsing
boolean isValid = FenParser.isValid(fen);
```

### Chess Board UI Component
```java
import com.rpjvanaert.chessengineassist.ui.ChessBoardPanel;

// Create chess board panel
ChessBoardPanel boardPanel = new ChessBoardPanel();
boardPanel.setPosition(position);
boardPanel.setSquareSize(60);
boardPanel.setShowCoordinates(true);

// Add to your Swing application
frame.add(boardPanel);
```

## Supported FEN Features

- **Board Position**: Complete 8x8 board with all piece types (K, Q, R, B, N, P)
- **Active Color**: White (w) or Black (b) to move
- **Castling Rights**: KQkq format for kingside/queenside castling availability
- **En Passant Target**: Square notation (e.g., e3) or dash (-) if not available
- **Halfmove Clock**: Number of halfmoves since last capture or pawn move
- **Fullmove Number**: Number of complete moves in the game

## Example Positions

The application includes several example positions:
- Starting Position
- Scholar's Mate
- Common Openings (Sicilian Defense, French Defense)
- Endgame Scenarios (King + Queen vs King)
- Empty Board

## Development

### Project Structure
```
src/main/java/com/rpjvanaert/chessengineassist/
├── model/
│   └── FenPosition.java              # Chess position model
├── parser/
│   └── FenParser.java                # FEN string parser
├── ui/
│   ├── ChessBoardPanel.java          # Chess board visualization
│   ├── FenEditorWindow.java          # Standalone FEN editor
│   └── FenEditorToolPanel.java       # IntelliJ tool panel
├── actions/
│   └── OpenFenEditorAction.java      # IntelliJ menu action
├── toolwindow/
│   └── FenEditorToolWindowFactory.java # IntelliJ tool window
└── examples/
    └── FenParserExample.java         # Usage examples

src/main/resources/META-INF/plugin.xml   # IntelliJ plugin configuration
src/test/java/                           # Unit tests (11 tests)
```

### Testing
All functionality is thoroughly tested:
```bash
mvn test
# Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
```

Tests run in both GUI and headless environments for CI compatibility.

## Troubleshooting

### Common Issues

1. **JetBrains Repository Access**: If you can't access `cache-redirector.jetbrains.com`, you may need to:
   - Configure proxy settings
   - Use a different network
   - Build without IntelliJ SDK (standalone mode only)

2. **Headless Environment**: The GUI components automatically detect headless environments and adapt accordingly.

3. **Java Version**: Ensure you're using Java 11 or higher. Check with:
   ```bash
   java -version
   mvn -version
   ```

### Building Without IntelliJ SDK
The current configuration allows building and running in standalone mode without requiring the IntelliJ Platform SDK. This is useful for:
- Development environments without JetBrains repository access
- Testing core functionality
- Running as standalone applications

## Future Enhancements

- PGN (Portable Game Notation) support
- Advanced position analysis
- Chess engine protocol integration
- Move validation and generation helpers
- Position search and filtering

## License

MIT License - see LICENSE file for details.