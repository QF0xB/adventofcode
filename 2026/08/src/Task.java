import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Task {
  record Input(String seed, long passwordStart, long passwordLength) {
    Input withOffset(long offset) {
      return new Input(seed, passwordStart + offset, passwordLength);
    }
  }

  static void main() throws IOException {
    Input input = getInput();

    // String password = getPassword(0, input.seed(), input.passwordStart(), input.passwordLength());
    System.out.println("Step 1: " + getPassword(input));

    Input offset = input.withOffset(100_000_000_000_000L);
    String passwordWithOffset = getPassword(offset);
    System.out.println("Step 2: " + passwordWithOffset);
  }

  static String getPassword(Input input) {
    StringBuilder result = new StringBuilder();

    for (int i = 0; i < input.passwordLength(); i++) {
      result.append(charAt(input.seed(), input.passwordStart + i));
    }

    return result.toString();
  }

  static long stepForPosition(long position, long seedLength) {
    // find the step m where seedLength + (1 + 2 + ... + m) reaches position
    double steps = (Math.sqrt(1 + 8.0 * (position - seedLength)) - 1) / 2;
    return (long) Math.ceil(steps);
  }

  static char charAt(String seed, long position) {
    long seedLength = seed.length();

    while (position > seedLength) {
      long step = stepForPosition(position, seedLength);

      // seedLength + 1 + 2 + ... + (step - 1)
      long lengthBeforeStep =
          seedLength + (step - 1) * step / 2;

      // how far into the new block we are, starting at 0
      long offsetInNewBlock =
          position - lengthBeforeStep - 1;

      // the block is a mirrored copy, so jump back to the original character
      position = 2 * step - 1 - offsetInNewBlock;
    }
    return seed.charAt((int) position - 1);
  }

  private static String reverse(String s) {
    return new StringBuilder(s).reverse().toString();
  }

  static Input getInput() throws IOException {
    List<String> lines = Files.readAllLines(Path.of("2026/08/src/data.txt"));

    String seed = lines.get(0).replace("Seed: ", "");
    int passwordStart = Integer.parseInt(lines.get(1).replace("Password start: ", ""));
    int passwordLength = Integer.parseInt(lines.get(2).replace("Password length: ", ""));
    return new Input(seed, passwordStart, passwordLength);
  }
}
