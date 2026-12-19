import java.awt.*;

// Draws the display with the elevator floor number and the direction arrows.
// Used above the door (outside) and at the top of the button screen (inside).
public class IndicatorPainter {

    public static void draw(Graphics2D g, int x, int y, int w, int h,
                            int floor, boolean showArrow, boolean up) {

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                           RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(20, 20, 20));
        g.fillRoundRect(x, y, w, h, 14, 14);

        g.setColor(new Color(110, 110, 115));
        g.drawRoundRect(x, y, w, h, 14, 14);

        // Floor number
        g.setFont(new Font("Monospaced", Font.BOLD, (int) (h * 0.7)));
        FontMetrics fm = g.getFontMetrics();
        String text = String.valueOf(floor);

        g.setColor(new Color(255, 90, 40));
        g.drawString(text,
            x + (w - fm.stringWidth(text)) / 2,
            y + (h + fm.getAscent() - fm.getDescent()) / 2);

        // Arrows
        int aw = h / 3;
        int ah = h / 3;
        int cy = y + h / 2;
        int upX = x + w / 6;
        int downX = x + w - w / 6;

        Color on = new Color(60, 220, 90);
        Color off = new Color(55, 55, 55);

        Polygon upTri = new Polygon(
            new int[] { upX - aw / 2, upX + aw / 2, upX },
            new int[] { cy + ah / 2, cy + ah / 2, cy - ah / 2 }, 3);

        Polygon downTri = new Polygon(
            new int[] { downX - aw / 2, downX + aw / 2, downX },
            new int[] { cy - ah / 2, cy - ah / 2, cy + ah / 2 }, 3);

        g.setColor(showArrow && up ? on : off);
        g.fillPolygon(upTri);

        g.setColor(showArrow && !up ? on : off);
        g.fillPolygon(downTri);
    }
}
