import java.awt.*;
import java.awt.event.*;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

// Scene inside the elevator: floor display, one button per floor
// and, on the right side, half of the door.
public class InsidePanel extends JPanel {

    private final Floors floors;
    private final Elevator elevator;
    private final Person person;

    private final JButton[] buttons = new JButton[8];
    private final Display display = new Display();
    private final DoorView doorView = new DoorView();

    private double doorProgress = 0.0;

    public InsidePanel(Floors floors, Elevator elevator, Person person) {

        this.floors = floors;
        this.elevator = elevator;
        this.person = person;

        setLayout(new BorderLayout());
        setBackground(new Color(60, 60, 65));

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(20, 20, 20, 20));

        display.setPreferredSize(new Dimension(0, 70));
        center.add(display, BorderLayout.NORTH);

        // 7 is at the top, 0 at the bottom, like a real panel
        JPanel grid = new JPanel(new GridLayout(4, 2, 15, 15));
        grid.setOpaque(false);

        int[] order = { 6, 7, 4, 5, 2, 3, 0, 1 };

        for (int floor : order) {
            buttons[floor] = createButton(floor);
            grid.add(buttons[floor]);
        }

        center.add(grid, BorderLayout.CENTER);

        doorView.setPreferredSize(new Dimension(170, 0));

        add(center, BorderLayout.CENTER);
        add(doorView, BorderLayout.EAST);
    }

    private JButton createButton(final int floor) {

        JButton b = new JButton(String.valueOf(floor));

        b.setFont(new Font("SansSerif", Font.BOLD, 30));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorder(new LineBorder(new Color(40, 40, 40), 3, true));
        b.setBackground(new Color(215, 215, 220));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        b.addActionListener(e -> person.selectDestination(floor));

        return b;
    }

    // Called by the GUI timer
    public void update(double doorProgress) {

        this.doorProgress = doorProgress;

        Set<Integer> requests = elevator.getRequests();

        for (int i = 0; i < buttons.length; i++) {

            buttons[i].setBackground(requests.contains(i)
                ? new Color(255, 170, 40)
                : new Color(215, 215, 220));
        }

        display.repaint();
        doorView.repaint();
    }

    // Floor number and arrows
    private class Display extends JPanel {

        Display() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g0) {

            Graphics2D g = (Graphics2D) g0.create();

            int w = Math.min(getWidth(), 300);
            int x = (getWidth() - w) / 2;

            IndicatorPainter.draw(g, x, 0, w, getHeight() - 4,
                floors.getElevatorFloor(),
                elevator.isMoving() || !elevator.getRequests().isEmpty(),
                elevator.isDirectionUp());

            g.dispose();
        }
    }

    // Half of the door (the other half is outside the visible area)
    private class DoorView extends JPanel {

        private Rectangle doorRect = new Rectangle();

        DoorView() {

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {

                    if (doorRect.contains(e.getPoint())
                        && doorProgress >= 0.9) {

                        person.leaveElevator();
                    }
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {

                    boolean hand = doorRect.contains(e.getPoint())
                        && doorProgress >= 0.9;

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

            int w = getWidth();
            int h = getHeight();

            // Cabin wall
            g.setColor(new Color(85, 85, 92));
            g.fillRect(0, 0, w, h);

            int doorW = 300;               // wider than the panel on purpose
            int doorH = (int) (h * 0.75);
            int doorX = 20;
            int doorY = (h - doorH) / 2;

            doorRect = new Rectangle(doorX, doorY, Math.max(0, w - doorX), doorH);

            // Frame
            g.setColor(new Color(50, 50, 55));
            g.fillRect(doorX - 10, doorY - 10, doorW + 20, doorH + 10);

            Shape oldClip = g.getClip();
            g.setClip(new Rectangle(doorX, doorY, doorW, doorH));

            // What is seen through the open door: the corridor
            g.setColor(new Color(205, 218, 228));
            g.fillRect(doorX, doorY, doorW, doorH);
            g.setColor(new Color(150, 160, 170));
            g.fillRect(doorX, doorY + doorH - 25, doorW, 25);

            int leafW = doorW / 2;
            int offset = (int) Math.round(leafW * doorProgress);

            drawLeaf(g, doorX - offset, doorY, leafW, doorH);
            drawLeaf(g, doorX + leafW + offset, doorY, leafW, doorH);

            g.setClip(oldClip);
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
