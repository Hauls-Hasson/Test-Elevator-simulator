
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
        System.out.println("ELEVATOR MOVING: " + elevator.isMoving());
        System.out.println("-------------------------");
    }

    // Display available commands
    private void showInstructions() {

        if (!insideElevator) {

            System.out.println("\nOUTSIDE THE ELEVATOR");
            System.out.println("0-7: Change floor");
            System.out.println("SPACE: Call elevator");
            System.out.println("E: Enter elevator");
            System.out.println("R: Show pending requests");
            System.out.println("Q: Quit");

        }

        else {

            System.out.println("\nINSIDE THE ELEVATOR");
            System.out.println("0-7: Select destination floor");
            System.out.println("O: Open doors");
            System.out.println("C: Close doors");
            System.out.println("L: Leave elevator");
            System.out.println("R: Show pending requests");
            System.out.println("Q: Quit");
        }
    }

    // Handle commands when outside the elevator
    private void handleOutsideInput(String input) {

        if (input.matches("[0-7]")) {

            changeFloor(Integer.parseInt(input));

        }

        else if (input.equals(" ")) {

            callElevator();

        }

        else if (input.equalsIgnoreCase("e")) {

            enterElevator();

        }

        else if (input.equalsIgnoreCase("r")) {

            elevator.showRequests();

        }

        else {

            invalidInput();
        }
    }

    // Handle commands when inside the elevator
    private void handleInsideInput(String input) {

        if (input.matches("[0-7]")) {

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

        else if (input.equalsIgnoreCase("r")) {

            elevator.showRequests();

        }

        else {

            invalidInput();
        }
    }

    // Change person's floor
    private void changeFloor(int newFloor) {

        if (insideElevator) {

            System.out.println(
                "You cannot change floors manually while inside the elevator."
            );

            return;
        }

        floors.setPersonFloor(newFloor);

        System.out.println("You are now on floor " + newFloor);
    }

    // Call elevator
    private void callElevator() {

        if (insideElevator) {

            System.out.println(
                "You are already inside the elevator."
            );

            return;
        }

        int currentFloor = floors.getPersonFloor();

        System.out.println(
            "Calling elevator from floor " + currentFloor + "..."
        );

        elevator.requestStop(currentFloor);
    }

    // Enter elevator
    private void enterElevator() {

        if (insideElevator) {

            System.out.println("You are already inside the elevator.");

            return;
        }

        if (floors.getPersonFloor() == floors.getElevatorFloor()
            && elevator.areDoorsOpen()
            && !elevator.isMoving()) {

            insideElevator = true;

            floors.setPassengerInside(true);

            floors.setPersonFloor(floors.getElevatorFloor());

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

        if (!insideElevator) {

            System.out.println(
                "You must be inside the elevator to select a destination."
            );

            return;
        }

        System.out.println(
            "Selecting floor " + destination + "..."
        );

        boolean added = elevator.requestStop(destination);

        if (!added) {

            System.out.println(
                "This floor is already in the request list "
                + "or is currently being served."
            );
        }
    }

    // Open elevator doors
    private void openDoors() {

        if (!insideElevator) {

            System.out.println(
                "You must be inside the elevator to operate its doors."
            );

            return;
        }

        if (elevator.isMoving()) {

            System.out.println(
                "You cannot open the doors while the elevator is moving."
            );

            return;
        }

        if (!elevator.areDoorsOpen()) {

            elevator.openDoors();

        }

        else {

            System.out.println("Doors are already open.");
        }
    }

    // Close elevator doors
    private void closeDoors() {

        if (!insideElevator) {

            System.out.println(
                "You must be inside the elevator to operate its doors."
            );

            return;
        }

        if (elevator.isMoving()) {

            System.out.println(
                "The elevator is moving."
            );

            return;
        }

        if (elevator.areDoorsOpen()) {

            elevator.closeDoors();

        }

        else {

            System.out.println("Doors are already closed.");
        }
    }

    // Leave elevator
    private void leaveElevator() {

        if (!insideElevator) {

            System.out.println("You are not inside the elevator.");

            return;
        }

        if (elevator.areDoorsOpen()
            && !elevator.isMoving()) {

            floors.setPersonFloor(floors.getElevatorFloor());

            insideElevator = false;

            floors.setPassengerInside(false);

            System.out.println(
                "You left the elevator on floor "
                + floors.getPersonFloor()
            );

        }

        else {

            System.out.println(
                "You cannot leave while the doors are closed "
                + "or the elevator is moving."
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
