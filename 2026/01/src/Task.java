import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class Task {

  static void main() throws IOException {
    Map<Integer, Integer> counts = countValues(Path.of("2026/01/src/data.csv"));

    System.out.println("Part 1: " + productOfFirst3(counts, Comparator.reverseOrder()));
    System.out.println("Part 2: " + productOfFirst3(counts, Comparator.naturalOrder()));
  }

  static Map<Integer, Integer> countValues(Path path) throws IOException {
    Map<Integer, Integer> counts = new HashMap<>();
    for (String line : Files.readAllLines(path)) {
      if (!line.isBlank()) {
        counts.merge(Integer.parseInt(line.strip()), 1, Integer::sum);
      }
    }
    return counts;
  }

  static long productOfFirst3(Map<Integer, Integer> counts, Comparator<Integer> byCount) {
    return counts.entrySet()
        .stream()
        .sorted(Map.Entry.comparingByValue(byCount))
        .limit(3)
        .mapToLong(Map.Entry::getKey)
        .reduce(1, (a, b) -> a * b);
  }
}
