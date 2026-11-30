import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HexFormat;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

final class IconSlots{
  record Slot(String windowClass, long registered){
    Path desktop(){ return apps.resolve(windowClass+".desktop"); }
    Path png(){ return apps.resolve(windowClass+".png"); }
  }
  static final Path apps= Optional.ofNullable(System.getenv("XDG_DATA_HOME")).map(Path::of).filter(Path::isAbsolute).orElse(Path.of(System.getenv("HOME"), ".local", "share")).resolve("applications");
  static final Pattern owned= Pattern.compile("fearless_gui_([0-9a-f]+)_([0-9a-f]+)_(\\d+)_(\\d+)_\\d+\\.(desktop|png)");
  static final String machine= HexFormat.of().formatHex(read("/proc/sys/kernel/hostname").strip().getBytes(StandardCharsets.UTF_8));
  static final String boot= read("/proc/sys/kernel/random/boot_id").strip().replace("-", "");
  static final String token= "fearless_gui_"+machine+"_"+boot+"_"+ProcessHandle.current().pid()+"_"+ticks("self").orElseThrow()+"_";
  static final ArrayDeque<Slot> spares= new ArrayDeque<>();
  static String name;
  static int inUse;
  static int count;

  static synchronized void start(String programName){
    name= programName;
    io(() -> Files.createDirectories(apps));
    sweep();
    Runtime.getRuntime().addShutdownHook(new Thread(IconSlots::end));
    Optional.ofNullable(System.getProperty("fearlessGui.slot")).map(c -> new Slot(c, 0)).ifPresent(spares::add);
    refill();
  }
  static void sweep(){ clean(IconSlots::stale); }
  static synchronized Slot take(BufferedImage icon){
    var s= spares.removeFirst();
    var written= io(() -> ImageIO.write(icon, "png", s.png().toFile()));
    assert written;
    inUse += 1;
    refill();
    return s;
  }
  static synchronized void retire(Slot s){
    io(() -> { Files.delete(s.desktop()); Files.delete(s.png()); return s; });
    inUse -= 1;
  }
  private static synchronized void end(){
    clean(f -> f.startsWith(token));
    spares.clear();
  }
  private static void refill(){
    while (spares.size() <= 2*inUse){ spares.addLast(register()); }
  }
  private static Slot register(){
    var s= new Slot(token+count++, System.currentTimeMillis());
    io(() -> Files.writeString(s.desktop(), """
[Desktop Entry]
Type=Application
Name=%s
Exec=true
Icon=%s
StartupWMClass=%s
NoDisplay=true
Terminal=false
""".formatted(name, s.png(), s.windowClass())));
    return s;
  }
  private static synchronized void clean(Predicate<String> gone){
    try (var fs= io(() -> Files.list(apps))){ fs.filter(f -> gone.test(f.getFileName().toString())).forEach(f -> io(() -> Files.deleteIfExists(f))); }
  }
  private static boolean stale(String file){
    var m= owned.matcher(file);
    return m.matches() && m.group(1).equals(machine) && !(m.group(2).equals(boot) && ticks(m.group(3)).equals(Optional.of(m.group(4))));
  }
  private static Optional<String> ticks(String pid){
    try{
      var s= Files.readString(Path.of("/proc", pid, "stat"), StandardCharsets.ISO_8859_1);
      return Optional.of(s.substring(s.lastIndexOf(')')+2).split(" ")[19]);
    }
    catch (IOException _){ return Optional.empty(); }
  }
  private static String read(String file){ return io(() -> Files.readString(Path.of(file))); }
  interface Io<T>{ T run() throws IOException; }
  private static <T> T io(Io<T> io){
    try{ return io.run(); }
    catch (IOException e){ throw new UncheckedIOException(e); }
  }
}
