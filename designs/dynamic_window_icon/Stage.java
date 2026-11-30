import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.WindowConstants;

final class Stage extends MouseAdapter{
  enum Mode{ decorated, fearless, fullScreen }
  @SuppressWarnings("serial")
  final class Win extends JFrame{
    Win(){ super(device.getDefaultConfiguration()); }
    Stage stage(){ return Stage.this; }
  }
  final Gui gui;
  final GraphicsDevice device= GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
  Win f;
  Mode mode;
  Point pressAt;

  Stage(Gui gui, Mode start){
    this.gui= gui;
    gui.surface.addMouseListener(this);
    gui.surface.addMouseMotionListener(this);
    realize(Desk.managed ? Mode.decorated : start);
  }
  private Win makeFrame(boolean undecorated){
    var res= new Win();
    res.setUndecorated(undecorated);
    res.setTitle(gui.name);
    res.setIconImage(gui.image);
    res.setContentPane(gui.surface);
    res.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    res.addWindowListener(new WindowAdapter(){ @Override public void windowClosing(WindowEvent e){ gui.close(); } });
    res.addNotify();
    Desk.windowClass(res, gui.slot.windowClass());
    return res;
  }
  void realize(Mode m){
    var old= f;
    var r= old == null || mode == Mode.fullScreen ? opening() : old.getBounds();
    if (old != null && device.getFullScreenWindow() == old){ device.setFullScreenWindow(null); }
    if (m == Mode.fullScreen && device.getFullScreenWindow() instanceof Win w){ w.stage().realize(Mode.fearless); }
    var undecorated= m != Mode.decorated;
    if (old == null || old.isUndecorated() != undecorated){ f= makeFrame(undecorated); }
    if (old != null && old != f){ old.dispose(); }
    mode= m;
    f.setBounds(r);
    f.setVisible(true);
    if (m == Mode.fullScreen){ device.setFullScreenWindow(f); }
    f.toFront();
    gui.surface.requestFocusInWindow();
  }
  void fullScreenKey(){
    var on= mode != Mode.fullScreen;
    if (!Desk.managed){ realize(on ? Mode.fullScreen : Mode.fearless); return; }
    Desk.fullScreen(f, on);
    mode= on ? Mode.fullScreen : Mode.decorated;
    gui.surface.repaint();
  }
  private Rectangle opening(){
    var gc= device.getDefaultConfiguration();
    var s= gc.getBounds();
    var in= Toolkit.getDefaultToolkit().getScreenInsets(gc);
    var k= gui.number%6*s.width/12;
    return new Rectangle(s.x+in.left+s.width/8+k, s.y+in.top+s.height/6+k/2, s.width/3, s.height/3);
  }
  @Override public void mousePressed(MouseEvent e){ pressAt= e.getPoint(); }
  @Override public void mouseDragged(MouseEvent e){
    if (mode == Mode.fearless){ f.setLocation(e.getXOnScreen()-pressAt.x, e.getYOnScreen()-pressAt.y); }
  }
}
