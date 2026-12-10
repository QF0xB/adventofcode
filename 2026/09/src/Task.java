import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class Task {
  enum Direction {
    UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1);

    final int dRow;
    final int dCol;

    Direction(int dRow, int dCol) {
      this.dRow = dRow;
      this.dCol = dCol;
    }

    Direction opposite() {
      return switch (this) {
        case UP -> DOWN;
        case DOWN -> UP;
        case LEFT -> RIGHT;
        case RIGHT -> LEFT;
      };
    }
  }

  enum Types {
    OBSTRUCTION('#', 0),
    DAMAGED('.', 0),
    HORIZONTAL('-', 3, Direction.LEFT, Direction.RIGHT),
    VERTICAL('|', 2, Direction.UP, Direction.DOWN),
    DOWN_RIGHT('F', 5, Direction.DOWN, Direction.RIGHT),
    DOWN_LEFT('7', 7, Direction.DOWN, Direction.LEFT),
    UP_RIGHT('L', 11, Direction.UP, Direction.RIGHT),
    UP_LEFT('J', 13, Direction.UP, Direction.LEFT);

    final char symbol;
    final long printTime;
    final Set<Direction> sides;

    Types(char symbol, long printTime, Direction... sides) {
      this.symbol = symbol;
      this.printTime = printTime;
      this.sides = sides.length == 0 ? EnumSet.noneOf(Direction.class) : EnumSet.of(sides[0], sides);
    }

    boolean isTrace() {
      return !sides.isEmpty();
    }

    static Types of(char symbol) {
      for (Types type : values()) {
        if (type.symbol == symbol) {
          return type;
        }
      }
      throw new IllegalArgumentException("Unknown tile: " + symbol);
    }

    static Types withSides(Set<Direction> sides) {
      for (Types type : values()) {
        if (type.isTrace() && type.sides.equals(sides)) {
          return type;
        }
      }
      throw new IllegalArgumentException("No trace connects " + sides);
    }

    @Override
    public String toString() {
      return String.valueOf(symbol);
    }
  }

  static void main(String[] args) throws IOException {
    var board = getBoard(args.length > 0 ? args[0] : "2026/09/src/data.txt");

    System.out.println("Default board");
    showBoard(board);
    System.out.println("Print Time: " + getPrintTime(board));

    deduceTypes(board);

    System.out.println("Deduced types added");
    showBoard(board);
    System.out.println("Print Time: " + getPrintTime(board));
  }

  static void showBoard(Types[][] board) {
    for (Types[] row : board) {
      StringBuilder line = new StringBuilder();
      for (Types type : row) {
        line.append(type);
      }
      System.out.println(line);
    }
    System.out.println();
  }

  static void deduceTypes(Types[][] board) {
    boolean changed = true;

    while (changed) {
      changed = false;

      for (int rowI = 0; rowI < board.length; rowI++) {
        for (int colI = 0; colI < board[rowI].length; colI++) {
          if (board[rowI][colI] != Types.DAMAGED) {
            continue;
          }

          Types deduced = deduceType(board, rowI, colI);
          if (deduced != Types.DAMAGED) {
            board[rowI][colI] = deduced;
            changed = true;
          }
        }
      }
    }
  }

  static Types deduceType(Types[][] board, int rowI, int colI) {
    Set<Direction> open = EnumSet.noneOf(Direction.class);
    Set<Direction> blocked = EnumSet.noneOf(Direction.class);

    for (Direction side : Direction.values()) {
      Types neighbour = neighbour(board, rowI + side.dRow, colI + side.dCol);

      if (neighbour == Types.DAMAGED) {
        continue;
      }

      if (neighbour.sides.contains(side.opposite())) {
        open.add(side);
      } else {
        blocked.add(side);
      }
    }

    if (open.size() == 2) {
      return Types.withSides(open);
    }

    if (blocked.size() == 2) {
      return Types.withSides(EnumSet.complementOf(EnumSet.copyOf(blocked)));
    }

    return Types.DAMAGED;
  }

  static Types neighbour(Types[][] board, int rowI, int colI) {
    if (rowI < 0 || colI < 0 || rowI >= board.length || colI >= board[rowI].length) {
      return Types.OBSTRUCTION;
    }
    return board[rowI][colI];
  }

  static long getPrintTime(Types[][] board) {
    long time = 0;

    for (int rowI = 0; rowI < board.length; rowI++) {
      for (int colI = 0; colI < board[rowI].length; colI++) {
        long factor = 1 + rowI + colI * 1000L;
        time += board[rowI][colI].printTime * factor;
      }
    }

    return time;
  }

  static Types[][] getBoard(String path) throws IOException {
    List<String> lines = Files.readAllLines(Path.of(path));
    Types[][] board = new Types[lines.size()][];

    for (int rowI = 0; rowI < lines.size(); rowI++) {
      String line = lines.get(rowI);
      board[rowI] = new Types[line.length()];

      for (int colI = 0; colI < line.length(); colI++) {
        board[rowI][colI] = Types.of(line.charAt(colI));
      }
    }

    return board;
  }
}
