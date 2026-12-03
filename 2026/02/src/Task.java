import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Task {

  enum Color {
    RED('r'),
    ORANGE('o'),
    YELLOW('y'),
    GREEN('g'),
    BLUE('b'),
    VIOLET('v');

    private final char symbol;

    Color(char symbol) {
      this.symbol = symbol;
    }

    static Color fromSymbol(char symbol) {
      for (Color color : values()) {
        if (color.symbol == Character.toLowerCase(symbol)) {
          return color;
        }
      }
      throw new IllegalArgumentException("Invalid color symbol: " + symbol);
    }

    int distanceTo(Color target) {
      return Math.floorMod(target.ordinal() - ordinal() - 1, values().length) + 1;
    }
  }

  static void main() throws IOException {
    Color[] program = parse(Files.readString(Path.of("2026/02/src/data.txt")));

    System.out.println("Part 1: " + part1(program));
    System.out.println("Part 2: " + part2(program));
  }

  static Color[] parse(String input) {
    String steps = input.strip();
    Color[] program = new Color[steps.length()];
    for (int i = 0; i < steps.length(); i++) {
      program[i] = Color.fromSymbol(steps.charAt(i));
    }
    return program;
  }

  static int part1(Color[] program) {
    int total = 0;
    Color current = Color.RED;
    for (Color next : program) {
      total += current.distanceTo(next);
      current = next;
    }
    return total;
  }

  static int part2(Color[] program) {
    int[] counts = new int[Color.values().length];
    for (Color color : program) {
      counts[color.ordinal()]++;
    }

    int total = 0;
    Color current = Color.RED;
    for (int step = 0; step < counts.length; step++) {
      Color next = Color.values()[Math.floorMod(-step, counts.length)];
      int count = counts[next.ordinal()];
      if (count == 0) {
        continue;
      }
      total += current.distanceTo(next) + 6 * (count - 1);
      current = next;
    }
    return total;
  }
}
