import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.util.Set;
import javax.swing.*;

// Scene outside the elevator: wall, door, floor display and call button.
// The vertical bar on the left chooses the floor the person is on.
public class OutsidePanel extends JPanel {

    private final Floors floors;
    private final Elevator elevator;
    private final Person person;

    private final JSlider slider;
    private final Scene scene = new Scene();

    private double doorProgress = 0.0;

    public OutsidePanel(Floors floors, Elevator elevator, Person person) {

        this.floors = floors;
        this.elevator = elevator;
        this.person = person;

        setLayout(new BorderLayout());

        slider = new JSlider(JSlider.VERTICAL, 0, 7, floors.getPersonFloor());
        slider.setMajorTickSpacing(1);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setSnapToTicks(true);
        slider.setPreferredSize(new Dimension(80, 0));
        slider.addChangeListener(e -> person.changeFloor(slider.getValue()));

        add(slider, BorderLayout.WEST);
        add(scene, BorderLayout.CENTER);
    }

    // Called by the GUI timer
    public void update(double doorProgress) {

        this.doorProgress = doorProgress;

        // Keep the bar in sync (e.g. after leaving the elevator)
        int personFloor = floors.getPersonFloor();

        if (slider.getValue() != personFloor) {
            slider.setValue(personFloor);
        }

        scene.repaint();
    }

    private class Scene extends JPanel {

        private Rectangle doorRect = new Rectangle();
        private Ellipse2D callButton = new Ellipse2D.Double();

        Scene() {

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {

                    if (callButton.contains(e.getPoint())) {

                        person.callElevator(floors.getPersonFloor());

                    } else if (doorRect.contains(e.getPoint())
                               && doorProgress >= 0.9) {

                        person.enterElevator();
                    }
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {

                    boolean hand = callButton.contains(e.getPoint())
                        || (doorRect.contains(e.getPoint())
                            && doorProgress >= 0.9);

                    setCursor(hand
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g0) {

            super.paintComponent(g0);

            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                               RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            int groundH = (int) (h * 0.12);
            int doorH = (int) (h * 0.60);
            int doorW = (int) Math.min(w * 0.30, doorH * 0.6);
            int doorX = (int) (w * 0.42 - doorW / 2.0);
            int doorY = h - groundH - doorH;

            doorRect = new Rectangle(doorX, doorY, doorW, doorH);

            // Wall
            g.setColor(new Color(226, 221, 205));
            g.fillRect(0, 0, w, h);

            // Ground
            g.setColor(new Color(120, 110, 100));
            g.fillRect(0, h - groundH, w, groundH);
            g.setColor(new Color(90, 82, 74));
            g.fillRect(0, h - groundH, w, 5);

            // Floor number plate on the wall
            g.setFont(new Font("SansSerif", Font.BOLD, (int) (h * 0.12)));
            FontMetrics fm = g.getFontMetrics();
            String label = String.valueOf(floors.getPersonFloor());
            g.setColor(new Color(190, 184, 165));
            g.drawString(label,
                Math.max(10, doorX / 2 - fm.stringWidth(label) / 2),
                doorY + (int) (h * 0.12));

            // Door frame
            g.setColor(new Color(85, 85, 92));
            g.fillRect(doorX - 12, doorY - 12, doorW + 24, doorH + 12);

            // Inside of the cabin + sliding leaves (clipped to the doorway)
            Shape oldClip = g.getClip();
            g.setClip(doorRect);

            g.setPaint(new GradientPaint(
                0, doorY, new Color(245, 240, 220),
                0, doorY + doorH, new Color(200, 195, 170)));
            g.fillRect(doorX, doorY, doorW, doorH);

            int leafW = doorW / 2;
            int offset = (int) Math.round(leafW * doorProgress);

            drawLeaf(g, doorX - offset, doorY, leafW, doorH);
            drawLeaf(g, doorX + leafW + offset, doorY, leafW, doorH);

            g.setClip(oldClip);

            // Display above the door
            Set<Integer> requests = elevator.getRequests();

            int ih = Math.max(36, (int) (h * 0.09));
            int iw = Math.max(doorW + 24, ih * 3);
            int ix = doorX + doorW / 2 - iw / 2;
            int iy = doorY - 12 - 14 - ih;

            IndicatorPainter.draw(g, ix, iy, iw, ih,
                floors.getElevatorFloor(),
                elevator.isMoving() || !requests.isEmpty(),
                elevator.isDirectionUp());

            // Call button on the wall beside the door
            int cx = doorX + doorW + (int) (doorW * 0.45);
            int cy = doorY + doorH / 2;
            int r = Math.max(12, doorW / 8);

            g.setColor(new Color(150, 150, 155));
            g.fillRoundRect(cx - r - 8, cy - r - 8, 2 * r + 16, 2 * r + 16, 12, 12);

            boolean lit = requests.contains(floors.getPersonFloor());

            callButton = new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r);

            g.setColor(lit ? new Color(255, 170, 40) : new Color(205, 205, 210));
            g.fill(callButton);
            g.setColor(new Color(60, 60, 60));
            g.draw(callButton);

            g.dispose();
        }

        private void drawLeaf(Graphics2D g, int x, int y, int w, int h) {

            g.setPaint(new GradientPaint(
                x, 0, new Color(185, 189, 198),
                x + w, 0, new Color(150, 154, 164)));
            g.fillRect(x, y, w, h);

            g.setColor(new Color(105, 109, 120));
            g.drawRect(x, y, w, h);
        }
    }
}
