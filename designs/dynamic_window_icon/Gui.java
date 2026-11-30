import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

final class Gui{
  static int opened;
  final String name;
  final int number= opened++;
  final JPanel surface= new JPanel(){ @Override protected void paintComponent(Graphics g){ paintSurface(g); } };
  final AtomicReference<BufferedImage> pending= new AtomicReference<>();
  BufferedImage image;
  IconSlots.Slot slot;
  Stage stage;

  Gui(String name, BufferedImage image, Stage.Mode start){
    assert SwingUtilities.isEventDispatchThread();
    this.name= name;
    this.image= image;
    slot= IconSlots.take(image);
    key("ctrl shift F", () -> stage.fullScreenKey());
    if (!Desk.managed){ key("D", () -> stage.realize(Stage.Mode.decorated)); key("U", () -> stage.realize(Stage.Mode.fearless)); }
    key("ESCAPE", this::close);
    for (int i= 1; i <= 6; i += 1){ var n= i; key(""+n, () -> icon(Demo.sample(n))); }
    stage= new Stage(this, start);
    reassert();
  }
  void icon(BufferedImage i){
    if (pending.getAndSet(Objects.requireNonNull(i)) == null){ SwingUtilities.invokeLater(() -> change(pending.getAndSet(null))); }
  }
  private void change(BufferedImage i){
    if (slot == null){ return; }
    IconSlots.retire(slot);
    slot= IconSlots.take(i);
    image= i;
    Desk.windowClass(stage.f, slot.windowClass());
    stage.f.setIconImage(i);
    reassert();
    surface.repaint();
  }
  private void reassert(){
    var s= slot;
    for (var at : new long[]{ 10_000, 30_000 }){
      var t= new Timer((int) Math.max(0, s.registered()+at-System.currentTimeMillis()), _ -> { if (slot == s){ Desk.windowClass(stage.f, s.windowClass()); } });
      t.setRepeats(false);
      t.start();
    }
  }
  void close(){
    if (slot == null){ return; }
    stage.f.dispose();
    IconSlots.retire(slot);
    slot= null;
  }
  private void key(String stroke, Runnable r){
    surface.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(stroke), stroke);
    surface.getActionMap().put(stroke, new AbstractAction(){ @Override public void actionPerformed(ActionEvent e){ r.run(); } });
  }
  private void paintSurface(Graphics g){
    g.setColor(new Color(0x202830));
    g.fillRect(0, 0, surface.getWidth(), surface.getHeight());
    g.drawImage(image, 20, 20, 96, 96, null);
    g.setColor(Color.white);
    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
    g.drawString(name+"  "+stage.mode, 130, 50);
    g.drawString("1-6 icon, ctrl+shift+F full screen, D decorated, U undecorated, Esc close", 20, 150);
  }
}
