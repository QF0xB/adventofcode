import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class BfsGraph {

  public record Point(int x, int y) {
    Point minus(Point other) {
      return new Point(x - other.x, y - other.y);
    }

    long cross(Point other) {
      return (long) x * other.y - (long) y * other.x;
    }

    @Override
    public String toString() {
      return x + "," + y;
    }
  }

  private final Map<Integer, List<Integer>> neighbours = new HashMap<>();

  public static BfsGraph read(Path path) throws IOException {
    BfsGraph graph = new BfsGraph();
    for (String line : Files.readAllLines(path)) {
      String[] parts = line.split("-");
      int source = Integer.parseInt(parts[0]);
      for (String target : parts[1].split(",")) {
        graph.addEdge(source, Integer.parseInt(target));
      }
    }
    return graph;
  }

  public void addEdge(int a, int b) {
    neighbours.computeIfAbsent(a, k -> new ArrayList<>()).add(b);
    neighbours.computeIfAbsent(b, k -> new ArrayList<>()).add(a);
  }

  public int width() {
    return (int) Math.sqrt(neighbours.size()) - 1;
  }

  public Map<Integer, Integer> distancesFrom(int start) {
    Map<Integer, Integer> distances = new HashMap<>(Map.of(start, 0));
    Queue<Integer> queue = new ArrayDeque<>(List.of(start));
    while (!queue.isEmpty()) {
      int current = queue.remove();
      for (int next : neighbours.get(current)) {
        if (distances.putIfAbsent(next, distances.get(current) + 1) == null) {
          queue.add(next);
        }
      }
    }
    return distances;
  }

  public Map<Integer, Point> gridCoordinates() {
    int width = width();
    List<Integer> corners = neighbours.keySet().stream()
        .filter(node -> neighbours.get(node).size() == 2)
        .toList();

    Map<Integer, Integer> fromOrigin = distancesFrom(corners.getFirst());
    int adjacentCorner = corners.stream()
        .filter(corner -> fromOrigin.get(corner) == width)
        .findFirst()
        .orElseThrow();
    Map<Integer, Integer> fromAdjacent = distancesFrom(adjacentCorner);

    Map<Integer, Point> grid = new HashMap<>();
    for (int node : neighbours.keySet()) {
      int a = fromOrigin.get(node);
      int b = fromAdjacent.get(node);
      grid.put(node, new Point((a - b + width) / 2, (a + b - width) / 2));
    }
    return grid;
  }

  public int center() {
    Point center = new Point(width() / 2, width() / 2);
    return gridCoordinates().entrySet().stream()
        .filter(entry -> entry.getValue().equals(center))
        .map(Map.Entry::getKey)
        .findFirst()
        .orElseThrow();
  }
}
