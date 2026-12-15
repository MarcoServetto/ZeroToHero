import io.github.humbleui.skija.EncoderPNG;
import io.github.humbleui.skija.ImageInfo;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.skija.Surface;
import io.github.humbleui.types.Rect;
import java.nio.file.Files;
import java.nio.file.Path;

public class RenderSheet{
  public static void main(String[] a) throws Exception{
    var lines= Files.readAllLines(Path.of(a[0]));
    int cell= Integer.parseInt(a[2]);
    int cols= Integer.parseInt(a[3]);
    int gap= 6;
    int rows= (lines.size()+cols-1)/cols;
    try (var surf= Surface.makeRaster(ImageInfo.makeN32Premul(gap+cols*(cell+gap), gap+rows*(cell+gap))); var white= new Paint().setColor(0xFFFFFFFF)){
      var c= surf.getCanvas();
      c.clear(0xFFE6E8EB);
      for (int i= 0; i < lines.size(); i++){
        var line= lines.get(i).strip();
        if (line.isEmpty()){ continue; }
        float x= gap+(i%cols)*(cell+gap);
        float y= gap+(i/cols)*(cell+gap);
        c.drawRect(Rect.makeXYWH(x, y, cell, cell), white);
        Preview.draw(c, Files.readAllBytes(Path.of(line)), x, y, cell);
      }
      try (var img= surf.makeImageSnapshot(); var png= EncoderPNG.encode(img)){ Files.write(Path.of(a[1]), png.getBytes()); }
    }
  }
}
