import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

public class Task {

  static final int TARGET = 2026;
  static final Map<Integer, BfsGraph.Point> KNOWN_POSITIONS = Map.of(
      1, new BfsGraph.Point(47, 30),
      2, new BfsGraph.Point(29, 59),
      3, new BfsGraph.Point(56, 35));

  static void main() throws IOException {
    BfsGraph graph = BfsGraph.read(Path.of("2026/06/src/data.txt"));

    System.out.println("Part 1: " + graph.center());
    System.out.println("Part 2: " + absolutePosition(graph.gridCoordinates(), KNOWN_POSITIONS, TARGET));
  }

  static BfsGraph.Point absolutePosition(
      Map<Integer, BfsGraph.Point> grid, Map<Integer, BfsGraph.Point> known, int node) {
    BfsGraph.Point gridA = grid.get(1);
    BfsGraph.Point r1 = grid.get(2).minus(gridA);
    BfsGraph.Point r2 = grid.get(3).minus(gridA);
    BfsGraph.Point a = known.get(1);
    BfsGraph.Point a1 = known.get(2).minus(a);
    BfsGraph.Point a2 = known.get(3).minus(a);

    BfsGraph.Point q = grid.get(node).minus(gridA);
    long det = r1.cross(r2);
    long s = q.cross(r2);
    long t = r1.cross(q);
    return new BfsGraph.Point(
        a.x() + (int) ((s * a1.x() + t * a2.x()) / det),
        a.y() + (int) ((s * a1.y() + t * a2.y()) / det));
  }
}
