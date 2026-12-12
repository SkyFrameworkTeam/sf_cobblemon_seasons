import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Icono placeholder 128x128: cuatro estaciones y una Poké Ball. Uso: java SeasonsIcon.java <salida.png> */
public class SeasonsIcon {
	public static void main(String[] args) throws Exception {
		int s = 128;
		BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		Shape frame = new RoundRectangle2D.Double(2, 2, s - 4, s - 4, 26, 26);
		g.setClip(frame);
		Color[] seasons = {new Color(0x7BC86C), new Color(0xF2A93B), new Color(0xC2562E), new Color(0x9FD8F5)};
		g.setColor(seasons[0]); g.fillRect(0, 0, s / 2, s / 2);
		g.setColor(seasons[1]); g.fillRect(s / 2, 0, s / 2, s / 2);
		g.setColor(seasons[2]); g.fillRect(0, s / 2, s / 2, s / 2);
		g.setColor(seasons[3]); g.fillRect(s / 2, s / 2, s / 2, s / 2);
		// símbolos: hoja, sol, hoja de otoño, copo
		g.setColor(new Color(0x2E7D32)); g.fill(new Ellipse2D.Double(14, 18, 26, 14));
		g.setColor(new Color(0xFFE082)); g.fill(new Ellipse2D.Double(92, 12, 22, 22));
		g.setColor(new Color(0x7A2E12)); g.fill(new Ellipse2D.Double(14, 96, 24, 14));
		g.setColor(Color.WHITE); g.setStroke(new BasicStroke(3));
		for (int i = 0; i < 3; i++) {
			double a = Math.PI / 3 * i;
			g.draw(new Line2D.Double(103 - 11 * Math.cos(a), 103 - 11 * Math.sin(a), 103 + 11 * Math.cos(a), 103 + 11 * Math.sin(a)));
		}
		g.setClip(null);
		// Poké Ball
		double r = 30, cx = s / 2.0, cy = s / 2.0;
		g.setColor(new Color(0xE53935)); g.fill(new Arc2D.Double(cx - r, cy - r, 2 * r, 2 * r, 0, 180, Arc2D.PIE));
		g.setColor(new Color(0xFAFAFA)); g.fill(new Arc2D.Double(cx - r, cy - r, 2 * r, 2 * r, 180, 180, Arc2D.PIE));
		g.setColor(new Color(0x212121)); g.setStroke(new BasicStroke(5));
		g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
		g.draw(new Line2D.Double(cx - r, cy, cx + r, cy));
		g.setColor(new Color(0xFAFAFA)); g.fill(new Ellipse2D.Double(cx - 9, cy - 9, 18, 18));
		g.setColor(new Color(0x212121)); g.setStroke(new BasicStroke(4)); g.draw(new Ellipse2D.Double(cx - 9, cy - 9, 18, 18));
		// marco
		g.setColor(new Color(0x1F3B57)); g.setStroke(new BasicStroke(4)); g.draw(frame);
		g.dispose();
		ImageIO.write(img, "png", new File(args[0]));
	}
}
