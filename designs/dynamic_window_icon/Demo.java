import java.awt.Color;
import java.awt.Font;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.SwingUtilities;

public final class Demo{
  static final List<Color> colors= List.of(Color.red, new Color(0x00a000), Color.blue, new Color(0xc0a000), new Color(0x9000c0), new Color(0x00a0a0));
  static final long t0= System.currentTimeMillis();
  static Path marks;
  static int seq;

  public static void main(String[] args) throws Exception{
    Desk.nonReparenting();
    IconSlots.start("Icon demo");
    if (args.length == 0){ SwingUtilities.invokeLater(() -> new Gui("Gui A", sample(1), Stage.Mode.decorated)); return; }
    marks= Path.of(args[0]);
    if (args.length > 1){ changes(); } else{ script(); }
    mark("done", 0);
    System.exit(0);
  }
  static void script() throws Exception{
    var a= edt(() -> new Gui("Gui A", sample(1), Stage.Mode.decorated));
    mark("a_open", 3);
    mark("a_settled", 10);
    a.icon(sample(2));
    mark("a_icon2", 2);
    if (!Desk.managed){ run(() -> a.stage.realize(Stage.Mode.fearless)); }
    mark("a_fearless", 2);
    run(() -> a.stage.fullScreenKey());
    mark("a_fullscreen", 2);
    a.icon(sample(3));
    mark("a_fullscreen_icon3", 2);
    run(() -> a.stage.fullScreenKey());
    mark("a_left_fullscreen", 2);
    var b= edt(() -> new Gui("Gui B", sample(4), Stage.Mode.decorated));
    mark("b_open", 2);
    b.icon(sample(5));
    a.icon(sample(6));
    mark("burst", 2);
    var c= edt(() -> new Gui("Gui C", sample(1), Stage.Mode.decorated));
    mark("c_open", 2);
    mark("c_settled", 12);
    if (!Desk.managed){ run(() -> a.stage.realize(Stage.Mode.decorated)); }
    mark("a_decorated", 2);
    for (var g : List.of(a, b, c)){ run(() -> g.close()); }
    mark("closed", 2);
  }
  static void changes() throws Exception{
    var a= edt(() -> new Gui("Gui A", sample(1), Stage.Mode.decorated));
    mark("a1_open", 3);
    for (int i= 2; i <= 5; i += 1){
      a.icon(sample(i));
      mark("a"+i+"_after1s", 1);
      mark("a"+i+"_after4s", 3);
    }
    run(() -> a.close());
  }
  static void run(Runnable r) throws InterruptedException, InvocationTargetException{ SwingUtilities.invokeAndWait(r); }
  static <T> T edt(Supplier<T> s) throws InterruptedException, InvocationTargetException{
    var res= new Object[1];
    SwingUtilities.invokeAndWait(() -> res[0]= s.get());
    @SuppressWarnings("unchecked") var t= (T) res[0];
    return t;
  }
  static void mark(String name, int seconds) throws Exception{
    Thread.sleep(seconds*1000L);
    seq += 1;
    var classes= edt(() -> String.join(" ", java.awt.Frame.getFrames().length+"", classes()));
    System.out.println((System.currentTimeMillis()-t0)/1000.0+"s mark "+name+" frames "+classes);
    var m= marks.resolve("%02d_%s".formatted(seq, name));
    Files.writeString(m, "");
    var shot= m.resolveSibling(m.getFileName()+".shot");
    for (int i= 0; i < Integer.getInteger("ack", 3)*10 && !Files.exists(shot); i += 1){ Thread.sleep(100); }
    System.out.println((System.currentTimeMillis()-t0)/1000.0+"s shot "+Files.exists(shot));
  }
  static final java.lang.foreign.Linker linker= java.lang.foreign.Linker.nativeLinker();
  static final java.lang.foreign.SymbolLookup x11= java.lang.foreign.SymbolLookup.libraryLookup("libX11.so.6", java.lang.foreign.Arena.global());
  static java.lang.invoke.MethodHandle fn(String n, java.lang.foreign.MemoryLayout r, java.lang.foreign.MemoryLayout... a){ return linker.downcallHandle(x11.findOrThrow(n), java.lang.foreign.FunctionDescriptor.of(r, a)); }
  static final java.lang.foreign.AddressLayout ptr= java.lang.foreign.ValueLayout.ADDRESS;
  static final java.lang.invoke.MethodHandle getClassHint= fn("XGetClassHint", java.lang.foreign.ValueLayout.JAVA_INT, ptr, java.lang.foreign.ValueLayout.JAVA_LONG, ptr);
  static final java.lang.reflect.Method xid= Desk.open(() -> Class.forName("sun.awt.X11.XBaseWindow").getMethod("getWindow"));
  static final java.lang.invoke.MethodHandle free= fn("XFree", java.lang.foreign.ValueLayout.JAVA_INT, ptr);
  static final java.lang.foreign.MemorySegment display= (java.lang.foreign.MemorySegment) Desk.reflect(() -> { try{ return fn("XOpenDisplay", ptr, ptr).invoke(java.lang.foreign.MemorySegment.NULL); } catch (Throwable t){ throw new Error(t); } });
  static String classes(){
    var res= new StringBuilder();
    for (var f : java.awt.Frame.getFrames()){ if (f.isDisplayable()){ res.append(windowClass(f)).append(' '); } }
    return res.toString();
  }
  static String windowClass(java.awt.Frame f){
    try (var a= java.lang.foreign.Arena.ofConfined()){
      var hint= a.allocate(16);
      var ok= (int) getClassHint.invoke(display, (long) xid.invoke(Desk.peer.get(f)), hint);
      if (ok == 0){ return "none"; }
      var res= hint.get(ptr, 8).reinterpret(256).getString(0);
      free.invoke(hint.get(ptr, 0));
      free.invoke(hint.get(ptr, 8));
      return res;
    }
    catch (Throwable t){ throw new Error(t); }
  }
  static BufferedImage sample(int n){
    var img= new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
    var g= img.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(colors.get(n-1));
    g.fillOval(8, 8, 240, 240);
    g.setColor(Color.white);
    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 180));
    g.drawString(""+n, 78, 192);
    g.dispose();
    return img;
  }
}
