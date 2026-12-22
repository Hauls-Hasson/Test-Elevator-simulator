import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                // Metal look and feel respects custom button colors on every OS
                UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName()
                );
            } catch (Exception ignored) {
            }

            Floors floors = new Floors();

            Elevator elevator = new Elevator(floors);

            Person person = new Person(floors, elevator);

            ElevatorGUI gui = new ElevatorGUI(floors, elevator, person);

            gui.setVisible(true);
        });
    }
}