import java.awt.Point;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.naming.Name;

public class Task {

  record NamedPoint ( String name, Point point) {
    Point midPoint(Point other) {
      return new Point((point.x + other.x) / 2, (point.y + other.y) / 2);
    }
  }

  static void main() throws IOException {
    var commands = getCommands();
    var points = parseCommands(commands);

    Point shovel = points.get("SHOVEL");
    System.out.println("Shovel: " + shovel.x + "," + shovel.y);

    Point x = points.get("X");
    System.out.println("X: " + x.x + "," + x.y);
  }

  static Map<String, Point> parseCommands(List<String> c) {
    Map<String, Point> points = new HashMap<>();
    List<String> commands = new ArrayList<>(List.copyOf(c));

    int index = 0;
    while (!commands.isEmpty()) {
      if (index >= commands.size()) {
        break;
      }

      String command = commands.get(index);
      System.out.println(command);

      NamedPoint point = null;
      if (command.contains("is at")) {
        point = parseExactPoint(command);
      } else if (command.contains("from")) {
        point = parseFromPoint(command, points);
      } else if (command.contains("between")) {
        point = parseBetweenPoint(command, points);
      }

      if (point == null) {
        index++;
        continue;
      } else {
        commands.remove(index);
        index = 0;
      }

      points.put(point.name(), point.point);
    }

    return points;
  }

  static NamedPoint parseExactPoint(String command) {
    var parts = command.split(" ");
    return new NamedPoint(parts[0], parsePoint(parts[3]));
  }

  static NamedPoint parseFromPoint(String command, Map<String, Point> points) {
    var parts = command.split(" ");

    String from = parts[4];

    if (!points.containsKey(from)) {
      return null;
    }

    var point = (Point) points.get(from).clone();
    var offset = parsePoint(parts[2]);
    point = new Point(point.x + offset.x, point.y + offset.y);

    return new NamedPoint(parts[0], point);
  }

  static NamedPoint parseBetweenPoint(String command, Map<String, Point> points) {
    var parts = command.split(" ");

    Point p1 = points.get(parts[3]);
    Point p2 = points.get(parts[5]);

    if (p1 == null || p2 == null) {
      return null;
    }

    NamedPoint p = new NamedPoint(parts[0], midPoint(p1, p2));
    return p;
  }

  static Point midPoint(Point one, Point two) {
    return new Point((one.x + two.x) / 2, (one.y + two.y) / 2);
  }



  static Point parsePoint(String coordinates) {
    var parts = coordinates.split(",");
    int x = Integer.parseInt(parts[0]);
    int y = Integer.parseInt(parts[1]);
    return new Point(x, y);
  }

  static List<String> getCommands() throws IOException {
    return Files.readAllLines(Paths.get("2026/07/src/data.txt"));
  }
}
