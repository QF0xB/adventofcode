import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Task {

  static final long UNLIMITED = Long.MAX_VALUE;
  static final long FOUR_DIGITS = 9999;

  @FunctionalInterface
  interface Button {
    long press(long value);

    static Button parse(String token) {
      String label = token.substring(1, token.length() - 1);
      if (label.equals("oct")) {
        return v -> Long.parseLong(Long.toOctalString(v));
      }
      if (label.equals("bksp")) {
        return v -> v / 10;
      }
      if (label.startsWith("*")) {
        long factor = Long.parseLong(label.substring(1));
        return v -> v * factor;
      }
      if (label.startsWith("/")) {
        long divisor = Long.parseLong(label.substring(1));
        return v -> v / divisor;
      }
      if (label.contains("->")) {
        String[] parts = label.split("->");
        return v -> Long.parseLong(String.valueOf(v).replace(parts[0], parts[1]));
      }
      return v -> Long.parseLong(v + label);
    }
  }

  static void main() throws IOException {
    List<Button> buttons = readButtons(Path.of("2026/05/src/data.txt"));

    System.out.println("Part 1: " + sumReachable(buttons, 3, UNLIMITED));
    System.out.println("Part 2: " + sumReachable(buttons, Integer.MAX_VALUE, FOUR_DIGITS));
  }

  static List<Button> readButtons(Path path) throws IOException {
    return Arrays.stream(Files.readString(path).strip().split("\\s+"))
        .map(Button::parse)
        .toList();
  }

  static long sumReachable(List<Button> buttons, int maxPresses, long maxValue) {
    Set<Long> seen = new HashSet<>(Set.of(0L));
    Set<Long> frontier = Set.of(0L);

    for (int presses = 0; presses < maxPresses && !frontier.isEmpty(); presses++) {
      Set<Long> next = new HashSet<>();
      for (long value : frontier) {
        for (Button button : buttons) {
          long result = button.press(value);
          if (result <= maxValue && seen.add(result)) {
            next.add(result);
          }
        }
      }
      frontier = next;
    }

    return seen.stream().mapToLong(Long::longValue).sum();
  }
}
