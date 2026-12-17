
import java.util.Scanner;

public class Person {

    // Attributes
    private Floors floors;
    private Elevator elevator;
    private boolean insideElevator = false;

    // Constructor
    public Person(Floors floors, Elevator elevator) {
        this.floors = floors;
        this.elevator = elevator;
    }

    // Main interaction loop
    public void start() {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to the Elevator Simulator!");
        System.out.println("You start on floor 0.");
        System.out.println("The elevator starts on floor 7.");

        boolean running = true;

        while (running) {

            showStatus();
            showInstructions();

            System.out.print("Your action: ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("q")) {
                running = false;
                System.out.println("Simulation ended.");
            }

            else if (insideElevator) {
                handleInsideInput(input);
            }

            else {
                handleOutsideInput(input);
            }
        }

        scanner.close();
    }

    // Display current situation
    private void showStatus() {

        System.out.println("\n-------------------------");
        System.out.println("PERSON FLOOR: " + floors.getPersonFloor());
        System.out.println("ELEVATOR FLOOR: " + floors.getElevatorFloor());
        System.out.println("INSIDE ELEVATOR: " + insideElevator);
        System.out.println("DOORS OPEN: " + elevator.areDoorsOpen());
        System.out.println("-------------------------");
    }

    // Display available commands
    private void showInstructions() {

        if (!insideElevator) {

            System.out.println("\nOUTSIDE THE ELEVATOR");
            System.out.println("1-7: Change floor");
            System.out.println("SPACE: Call elevator");
            System.out.println("E: Enter elevator");
            System.out.println("Q: Quit");

        }

        else {

            System.out.println("\nINSIDE THE ELEVATOR");
            System.out.println("1-7: Select destination floor");
            System.out.println("O: Open doors");
            System.out.println("C: Close doors");
            System.out.println("L: Leave elevator (doors must be open)");
            System.out.println("Q: Quit");
        }
    }

    // Handle commands when outside the elevator
    private void handleOutsideInput(String input) {

        if (input.matches("[1-7]")) {

            changeFloor(Integer.parseInt(input));

        }

        else if (input.equals(" ")) {

            callElevator();

        }

        else if (input.equalsIgnoreCase("e")) {

            enterElevator();

        }

        else {

            invalidInput();
        }
    }

    // Handle commands when inside the elevator
    private void handleInsideInput(String input) {

        if (input.matches("[1-7]")) {

            int destination = Integer.parseInt(input);
            selectDestination(destination);

        }

        else if (input.equalsIgnoreCase("o")) {

            openDoors();

        }

        else if (input.equalsIgnoreCase("c")) {

            closeDoors();

        }

        else if (input.equalsIgnoreCase("l")) {

            leaveElevator();

        }

        else {

            invalidInput();
        }
    }

    // Change person's floor
    private void changeFloor(int newFloor) {

        floors.setPersonFloor(newFloor);

        System.out.println("You are now on floor " + newFloor);
    }

    // Call elevator
    private void callElevator() {

    System.out.println("Calling elevator...");

    int destination = floors.getPersonFloor();

    Thread elevatorThread = new Thread(() -> {

        elevator.moveToFloor(destination, false);

        System.out.println("Elevator has arrived!");
        System.out.println("Press E to enter.");

    });

    elevatorThread.start();
    }

    // Enter elevator
    private void enterElevator() {

        if (floors.getPersonFloor() == floors.getElevatorFloor()
            && elevator.areDoorsOpen()) {

            insideElevator = true;

            System.out.println("You entered the elevator!");

        }

        else {

            System.out.println(
                "You cannot enter. The elevator is not available."
            );
        }
    }

    // Select elevator destination
    private void selectDestination(int destination) {

        System.out.println("Selecting floor " + destination + "...");

        elevator.moveToFloor(destination, true);
    }

    // Open elevator doors
    private void openDoors() {

        if (!elevator.areDoorsOpen()) {

            elevator.openDoors();

        }

        else {

            System.out.println("Doors are already open.");
        }
    }

    // Close elevator doors
    private void closeDoors() {

        if (elevator.areDoorsOpen()) {

            elevator.closeDoors();

        }

        else {

            System.out.println("Doors are already closed.");
        }
    }

    // Leave elevator
    private void leaveElevator() {

        if (elevator.areDoorsOpen()) {

            insideElevator = false;

            System.out.println(
                "You left the elevator on floor "
                + floors.getPersonFloor()
            );

        }

        else {

            System.out.println(
                "You cannot leave while the doors are closed."
            );
        }
    }

    // Invalid input message
    private void invalidInput() {

        System.out.println("Please press a valid button.");
    }

    // Check if person is inside elevator
    public boolean isInsideElevator() {

        return insideElevator;
    }
}
