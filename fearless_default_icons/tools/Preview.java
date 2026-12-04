import io.github.humbleui.skija.Canvas;
import io.github.humbleui.skija.Data;
import io.github.humbleui.skija.EncoderPNG;
import io.github.humbleui.skija.ImageInfo;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.skija.Surface;
import io.github.humbleui.skija.svg.SVGDOM;
import io.github.humbleui.skija.svg.SVGLength;
import io.github.humbleui.types.Rect;
import java.nio.file.Files;
import java.nio.file.Path;

public class Preview{
  static void draw(Canvas c, byte[] svg, float x, float y, int size){
    try (var data= Data.makeFromBytes(svg); var dom= new SVGDOM(data)){
      var root= dom.getRoot();
      root.setWidth(new SVGLength(size));
      root.setHeight(new SVGLength(size));
      dom.setContainerSize(size, size);
      c.save();
      c.translate(x, y);
      c.clipRect(Rect.makeWH(size, size));
      dom.render(c);
      c.restore();
    }
  }
  public static void main(String[] a) throws Exception{
    var svg= Files.readAllBytes(Path.of(a[0]));
    try (var surf= Surface.makeRaster(ImageInfo.makeN32Premul(624, 272)); var p= new Paint()){
      var c= surf.getCanvas();
      c.clear(0xFFE6E8EB);
      p.setColor(0xFFFFFFFF);
      c.drawRect(Rect.makeXYWH(8, 8, 256, 256), p);
      c.drawRect(Rect.makeXYWH(536, 8, 80, 256), p);
      p.setColor(0xFF1E242B);
      c.drawRect(Rect.makeXYWH(272, 8, 256, 256), p);
      draw(c, svg, 8, 8, 256);
      draw(c, svg, 272, 8, 256);
      draw(c, svg, 544, 16, 64);
      draw(c, svg, 552, 88, 48);
      draw(c, svg, 560, 144, 32);
      draw(c, svg, 564, 184, 24);
      try (var img= surf.makeImageSnapshot(); var png= EncoderPNG.encode(img)){ Files.write(Path.of(a[1]), png.getBytes()); }
    }
  }
}
