import java.awt.*;
import javax.swing.*;

// Main window. Switches between the outside and inside scenes
// and drives the door animation.
public class ElevatorGUI extends JFrame {

    private static final String OUTSIDE = "outside";
    private static final String INSIDE = "inside";

    private static final int FRAME_MS = 16;
    private static final double DOOR_SPEED = 0.04; // fraction per frame

    private final Floors floors;
    private final Elevator elevator;
    private final Person person;

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final OutsidePanel outsidePanel;
    private final InsidePanel insidePanel;

    private String currentCard = OUTSIDE;

    // 0.0 = closed, 1.0 = fully open
    private double doorProgress = 0.0;

    public ElevatorGUI(Floors floors, Elevator elevator, Person person) {

        super("Elevator Simulator");

        this.floors = floors;
        this.elevator = elevator;
        this.person = person;

        outsidePanel = new OutsidePanel(floors, elevator, person);
        insidePanel = new InsidePanel(floors, elevator, person);

        root.add(outsidePanel, OUTSIDE);
        root.add(insidePanel, INSIDE);

        setContentPane(root);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);

        new Timer(FRAME_MS, e -> tick()).start();
    }

    private void tick() {

        // The door is only drawn open if it is the door the person can see
        boolean open = elevator.areDoorsOpen();
        boolean sameFloor =
            floors.getElevatorFloor() == floors.getPersonFloor();

        double target =
            (open && (person.isInsideElevator() || sameFloor)) ? 1.0 : 0.0;

        if (doorProgress < target) {
            doorProgress = Math.min(target, doorProgress + DOOR_SPEED);
        } else if (doorProgress > target) {
            doorProgress = Math.max(target, doorProgress - DOOR_SPEED);
        }

        // Switch scene when the person enters / leaves
        String wanted = person.isInsideElevator() ? INSIDE : OUTSIDE;

        if (!wanted.equals(currentCard)) {
            currentCard = wanted;
            cards.show(root, wanted);
        }

        if (currentCard.equals(INSIDE)) {
            insidePanel.update(doorProgress);
        } else {
            outsidePanel.update(doorProgress);
        }
    }
}
