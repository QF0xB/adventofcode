import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Task {

  enum Color {
    RED('r'),
    ORANGE('o'),
    YELLOW('y'),
    GREEN('g'),
    BLUE('b'),
    VIOLET('v'),
    ALL('?');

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
  }

  static void main() throws IOException {
    var codes = readCodes();

    System.out.println("All code values: " + getAllCodeValues(codes));
    System.out.println("All code values as one: " + getAllCodeValuesAsOne(codes));

  }

  static List<String> readCodes() throws IOException {
    List<String> codes = Files.readAllLines(Path.of("2026/04/src/data.txt"));
    return codes;
  }

  static int getAllCodeValues(List<String> codes) {
    int sum = 0;
    for (String code : codes) {
      sum += getCodeValue(code);
    }
    return sum;
  }

  static int getAllCodeValuesAsOne(List<String> codes) {
    String code = String.join("", codes);
    return getCodeValue(code);
  }

  static int getCodeValue(String code) {
    var colors = getColors(code);
    int l = colors.size();

    for (int patternLength = 1; patternLength <= l; patternLength++) {
      Color[] pattern = new Color[patternLength];
      Arrays.fill(pattern, Color.ALL);
      boolean valid = true;

      for (int index = 0; index < l; index++) {
        Color c = colors.get(index);
        int arrayIndex = index % patternLength;

        if (c == Color.ALL) {
          continue;
        }

        if (pattern[arrayIndex] == Color.ALL) {
          pattern[arrayIndex] = c;
        } else if (pattern[arrayIndex] != c) {
          valid = false;
          break;
        }
      }

      if (valid) {
        return patternLength;
      }
    }

    return Integer.MAX_VALUE;
  }

  static List<Color> getColors(String code) {
    List<Color> colors = new ArrayList<>();
    for (char symbol : code.toCharArray()) {
      colors.add(Color.fromSymbol(symbol));
    }
    return colors;
  }
}
