import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/** Dibujo 16x16 para el marco de addon de Cobblemon: círculo partido en las 4 estaciones. Uso: java SeasonsArt16.java <salida.png> */
public class SeasonsArt16 {
	public static void main(String[] args) throws Exception {
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		int[][] q = {{0x7BC64A, 0x4E9A2E}, {0xF2C230, 0xC9921A}, {0xA8D8F0, 0x6FA8C8}, {0xE0782E, 0xA8501C}}; // primavera, verano, invierno, otoño
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				double dx = x - 7.5, dy = y - 7.5, r = Math.sqrt(dx * dx + dy * dy);
				if (r > 7.6) continue;
				boolean edge = r > 6.6;
				boolean gap = x == 7 || x == 8 || y == 7 || y == 8;
				int qi = (y < 8 ? 0 : 2) + (x < 8 ? 0 : 1);
				int c;
				if (edge) c = 0x2A2A2A;
				else if (gap) c = 0xF4F4F4;
				else c = q[qi][(x + y) % 5 == 0 ? 1 : 0];
				img.setRGB(x, y, 0xFF000000 | c);
			}
		}
		ImageIO.write(img, "png", new File(args[0]));
	}
}
