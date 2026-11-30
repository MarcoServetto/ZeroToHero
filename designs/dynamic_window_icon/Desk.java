import java.awt.Component;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.Window;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.ValueLayout;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;

@SuppressWarnings("restricted")
final class Desk{
  static final List<String> desktops= Stream.of(Objects.requireNonNullElse(System.getenv("XDG_CURRENT_DESKTOP"), "").split(":")).map(d -> d.toLowerCase(Locale.ROOT)).toList();
  static final boolean managed= System.getenv("SWAYSOCK") != null || desktops.stream().anyMatch(List.of("hyprland", "sway", "i3")::contains);
  static final Field peer= open(() -> Component.class.getDeclaredField("peer"));
  static final Method setClass= open(() -> Class.forName("sun.awt.X11.XBaseWindow").getDeclaredMethod("setWMClass", String[].class));
  static final Method enter= open(() -> Class.forName("sun.awt.X11GraphicsDevice").getDeclaredMethod("enterFullScreenExclusive", Window.class));
  static final Method exit= open(() -> Class.forName("sun.awt.X11GraphicsDevice").getDeclaredMethod("exitFullScreenExclusive", Window.class));

  static void nonReparenting(){
    if (System.getenv("SWAYSOCK") == null && !desktops.contains("hyprland")){ return; }
    var linker= Linker.nativeLinker();
    var setenv= linker.downcallHandle(linker.defaultLookup().findOrThrow("setenv"), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.JAVA_INT));
    try (var a= Arena.ofConfined()){ setenv.invoke(a.allocateFrom("_JAVA_AWT_WM_NONREPARENTING"), a.allocateFrom("1"), 1); }
    catch (Throwable t){ throw new Error(t); }
  }
  static void windowClass(Frame f, String c){
    reflect(() -> setClass.invoke(peer.get(f), (Object) new String[]{ c, c }));
    Toolkit.getDefaultToolkit().sync();
  }
  static void fullScreen(Frame f, boolean on){ reflect(() -> (on ? enter : exit).invoke(null, f)); }
  interface Reflective<T>{ T get() throws ReflectiveOperationException; }
  static <T> T reflect(Reflective<T> r){
    try{ return r.get(); }
    catch (ReflectiveOperationException e){ throw new Error(e); }
  }
  static <T extends AccessibleObject> T open(Reflective<T> r){
    var res= reflect(r);
    res.setAccessible(true);
    return res;
  }
}
