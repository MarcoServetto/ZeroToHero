import java.util.List;
import java.util.stream.Stream;

public final class Launch{
  public static void main(String[] args) throws Exception{
    IconSlots.start("Icon demo");
    var handed= IconSlots.spares.removeFirst();
    Thread.sleep(Long.getLong("compileMillis", 0));
    var java= ProcessHandle.current().info().command().orElseThrow();
    var flags= List.of("-ea", "-DfearlessGui.slot="+handed.windowClass(), "--add-opens", "java.desktop/sun.awt.X11=ALL-UNNAMED", "--add-opens", "java.desktop/java.awt=ALL-UNNAMED", "--add-opens", "java.desktop/sun.awt=ALL-UNNAMED", "--enable-native-access=ALL-UNNAMED", "Demo.java");
    var child= new ProcessBuilder(Stream.of(List.of(java), flags, List.of(args)).flatMap(List::stream).toList()).inheritIO().start();
    System.out.println("child "+child.pid());
    child.onExit().join();
    IconSlots.sweep();
  }
}
