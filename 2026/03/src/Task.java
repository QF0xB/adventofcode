import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Task {

  record Point(int x, int y) {}

  static void main() throws IOException {
    List<Point> points = readPoints(Path.of("2026/03/src/data.txt"));

    System.out.println("Part 1: " + countAxisAlignedSquares(points));
    System.out.println("Part 2: " + countAllSquares(points));
  }

  static List<Point> readPoints(Path path) throws IOException {
    List<String> lines = Files.readAllLines(path);
    List<Point> points = new ArrayList<>();
    for (int y = 0; y < lines.size(); y++) {
      String line = lines.get(y);
      for (int x = 0; x < line.length(); x++) {
        if (line.charAt(x) == '#') {
          points.add(new Point(x, y));
        }
      }
    }
    return points;
  }

  static int countAxisAlignedSquares(List<Point> points) {
    Set<Point> lookup = new HashSet<>(points);
    int count = 0;
    for (Point a : points) {
      for (Point b : points) {
        int side = b.x() - a.x();
        if (a.y() == b.y() && side > 0
            && lookup.contains(new Point(a.x(), a.y() + side))
            && lookup.contains(new Point(b.x(), b.y() + side))) {
          count++;
        }
      }
    }
    return count;
  }
  
  static int countAllSquares(List<Point> points) {
    Set<Point> lookup = new HashSet<>(points);
    int count = 0;
    for (Point a : points) {
      for (Point b : points) {
        int dx = b.x() - a.x();
        int dy = b.y() - a.y();
        if ((dx != 0 || dy != 0)
            && lookup.contains(new Point(b.x() - dy, b.y() + dx))
            && lookup.contains(new Point(a.x() - dy, a.y() + dx))) {
          count++;
        }
      }
    }
    return count / 4;
  }
}
