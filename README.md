# ChessEngineAssist

A tool for IntelliJ IDEA to assist in developing chess engines, with features for FEN (Forsyth-Edwards Notation) string visualization and editing.

## Features

- **FEN String Parser**: Complete parsing and validation of FEN strings with detailed error messages
- **Chess Board Visualization**: Interactive chess board display with piece symbols
- **FEN Editor**: Standalone application for editing and testing FEN positions
- **Example Positions**: Quick access to common chess positions and test cases
- **Position Information**: Display of all FEN components (active color, castling rights, en passant, etc.)

## Building and Running

### Prerequisites
- Java 11 or higher
- Maven 3.6 or higher

### Build
```bash
mvn clean compile
```

### Run Tests
```bash
mvn test
```

### Run Standalone FEN Editor
```bash
mvn compile exec:java -Dexec.mainClass="com.rpjvanaert.chessengineassist.ui.FenEditorWindow"
```

Or compile and run manually:
```bash
mvn compile
java -cp target/classes com.rpjvanaert.chessengineassist.ui.FenEditorWindow
```

## Usage

### FEN Parser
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

### Chess Board UI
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
- Endgame Scenarios
- Empty Board

## Development

### Project Structure
```
src/main/java/com/rpjvanaert/chessengineassist/
├── model/
│   └── FenPosition.java          # Chess position model
├── parser/
│   └── FenParser.java            # FEN string parser
└── ui/
    ├── ChessBoardPanel.java      # Chess board visualization
    └── FenEditorWindow.java      # Standalone FEN editor

src/test/java/                    # Unit tests
```

### Running Tests
All tests pass in both GUI and headless environments:
```bash
mvn test
# Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
```

## Future Plans

- IntelliJ IDEA plugin integration
- Advanced position analysis
- PGN (Portable Game Notation) support
- Chess engine protocol integration
- Move validation and generation helpers

## License

MIT License - see LICENSE file for details.