import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Much more complicated, but can solve 1 and 2
public class TaskWithLinalg {
  enum Type { AT, FROM, BETWEEN }

  record Rule(String name, Type type, String arg1, String arg2, double dx, double dy) { }

  static final double EPS = 1e-9;

  static void main() throws IOException {
   var commands = getCommands();
   var rules = parse(commands);

   var idx = buildIndex(rules);
   int n = idx.size();
   var mat = buildMatrix(rules, idx);

   int[] pivotRowOfCol = reduceToRref(mat, n);
   checkConsistent(mat, n);
   double[] sol = solve(mat, n, pivotRowOfCol);

   print("SHOVEL", idx.get("SHOVEL"), sol);
   print("X", idx.get("X"), sol);
  }

  static void print(String name, int col, double[] sol) {
    if (Double.isNaN(sol[col * 2])) {
      System.out.println(name + ": not determined by the input");
    } else {
      System.out.println(name + ": " + sol[col * 2] + ", " + sol[col * 2 + 1]);
    }
  }

  static List<Rule> parse(List<String> lines) {
    List<Rule> rules = new ArrayList<>();

    for (String line : lines) {
      Rule rule;
      if (line.contains("between")) {
        rule = parseBetweenPoint(line);
      } else if (line.contains("is at")) {
        rule = parseExactPoint(line);
      } else {
        rule = parseFromPoint(line);
      }

      rules.add(rule);
    }

    return rules;
  }

  static Rule parseExactPoint(String line) {
    var parts = line.split(" ");

    var cords = parts[3].split(",");

    return new Rule(
        parts[0],
        Type.AT,
        null,
        null,
        Double.parseDouble(cords[0]),
        Double.parseDouble(cords[1]));
  }

  static Rule parseFromPoint(String line) {
    var parts = line.split(" ");
    var diff = parts[2].split(",");

    return new Rule(
        parts[0],
        Type.FROM,
        parts[4],
        null,
        Double.parseDouble(diff[0]),
        Double.parseDouble(diff[1]));
  }

  static Rule parseBetweenPoint(String line) {
    var parts = line.split(" ");

    return new Rule(
        parts[0],
        Type.BETWEEN,
        parts[3],
        parts[5],
        0,
        0);
  }

  // One row per rule, one column per name, plus two right-hand sides (x and y).
  // A name defined several times contributes several equations.
  static double[][] buildMatrix(List<Rule> rules, Map<String, Integer> idx) {
    int n = idx.size();
    double[][] matrix = new double[rules.size()][n + 2];

    for (int row = 0; row < rules.size(); row++) {
      Rule r = rules.get(row);

      switch (r.type()) {
        case AT -> {
          matrix[row][idx.get(r.name())] += 1;
          matrix[row][n] = r.dx();
          matrix[row][n + 1] = r.dy();
        }
        case FROM -> {
          matrix[row][idx.get(r.name())] += 1;
          matrix[row][idx.get(r.arg1())] -= 1;
          matrix[row][n] = r.dx();
          matrix[row][n + 1] = r.dy();
        }
        case BETWEEN -> {
          // P = (A + B) / 2  ->  2P - A - B = 0
          matrix[row][idx.get(r.name())] += 2;
          matrix[row][idx.get(r.arg1())] -= 1;
          matrix[row][idx.get(r.arg2())] -= 1;
        }
      }
    }

    return matrix;
  }

  // Gauss-Jordan elimination to reduced row echelon form.
  // Returns, for each column, the row holding its pivot, or -1 for a free column.
  static int[] reduceToRref(double[][] matrix, int n) {
    int m = matrix.length;
    int[] pivotRowOfCol = new int[n];
    Arrays.fill(pivotRowOfCol, -1);

    int row = 0;
    for (int col = 0; col < n && row < m; col++) {
      int pivot = row;
      for (int r = row; r < m; r++) {
        if (Math.abs(matrix[r][col]) > Math.abs(matrix[pivot][col])) {
          pivot = r;
        }
      }

      if (Math.abs(matrix[pivot][col]) < EPS) {
        continue;
      }

      var tmp = matrix[row];
      matrix[row] = matrix[pivot];
      matrix[pivot] = tmp;

      double pv = matrix[row][col];
      for (int c = 0; c < n + 2; c++) {
        matrix[row][c] /= pv;
      }

      for (int r = 0; r < m; r++) {
        double factor = matrix[r][col];
        if (r == row || Math.abs(factor) < EPS) continue;
        for (int c = 0; c < n + 2; c++) {
          matrix[r][c] -= factor * matrix[row][c];
        }
      }

      pivotRowOfCol[col] = row++;
    }

    return pivotRowOfCol;
  }

  // A row with no coefficients left but a non-zero right-hand side means 0 = k.
  static void checkConsistent(double[][] matrix, int n) {
    for (double[] row : matrix) {
      boolean empty = true;
      for (int c = 0; c < n && empty; c++) {
        empty = Math.abs(row[c]) < EPS;
      }
      if (empty && (Math.abs(row[n]) > 1e-6 || Math.abs(row[n + 1]) > 1e-6)) {
        throw new IllegalStateException("Rules contradict each other");
      }
    }
  }

  // A name is determined when its pivot row has no free columns left in it.
  // Undetermined names are NaN.
  static double[] solve(double[][] matrix, int n, int[] pivotRowOfCol) {
    double[] sol = new double[n * 2]; // interleaved: sol[i*2] = x, sol[i*2+1] = y
    Arrays.fill(sol, Double.NaN);

    for (int col = 0; col < n; col++) {
      int row = pivotRowOfCol[col];
      if (row < 0) continue;

      boolean determined = true;
      for (int c = 0; c < n && determined; c++) {
        determined = c == col || Math.abs(matrix[row][c]) < EPS;
      }

      if (determined) {
        sol[col * 2] = matrix[row][n];
        sol[col * 2 + 1] = matrix[row][n + 1];
      }
    }

    return sol;
  }

  static Map<String, Integer> buildIndex(List<Rule> rules) {
    List<String> names = new ArrayList<>();
    Set<String> seen = new HashSet<>();

    for (Rule rule : rules) {
      if (seen.add(rule.name())) names.add(rule.name());
      if (rule.arg1() != null && seen.add(rule.arg1())) names.add(rule.arg1());
      if (rule.arg2() != null && seen.add(rule.arg2())) names.add(rule.arg2());
    }

    Map<String, Integer> idx = new HashMap<>();
    for (int i = 0; i < names.size(); i++) {
      idx.put(names.get(i), i);
    }

    return idx;
  }

  static List<String> getCommands() throws IOException {
    return Files.readAllLines(Paths.get("2026/07/src/data.txt"));
  }
}
