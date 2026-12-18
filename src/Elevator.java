
import java.util.TreeSet;

public class Elevator {

    private Floors floors;

    private boolean doorsOpen = false;
    private volatile boolean moving = false;

    private final TreeSet<Integer> requests = new TreeSet<>();

    private enum Direction {
        UP, DOWN
    }

    private Direction direction = Direction.UP;

    private final Object lock = new Object();

    public Elevator(Floors floors) {
        this.floors = floors;

        Thread movementThread = new Thread(this::movementLoop);
        movementThread.setDaemon(true);
        movementThread.start();
    }

    public boolean areDoorsOpen() {
        synchronized (lock) {
            return doorsOpen;
        }
    }

    public boolean isMoving() {
        return moving;
    }

    public Direction getDirection() {
        synchronized (lock) {
            if (areDoorsOpen()) {
    waitAtFloor();
}
            return direction;
        }
    }

    

    // Add a new floor request
    public boolean requestStop(int floor) {

        if (floor < 0 || floor > 7) {
            System.out.println("Invalid floor.");
            return false;
        }

        synchronized (lock) {

            // Already being served
            if (floor == floors.getElevatorFloor() && doorsOpen) {
                System.out.println("Elevator is already serving this floor.");
                return false;
            }

            // Avoid duplicate requests
            if (requests.contains(floor)) {
                System.out.println("Floor " + floor + " is already requested.");
                return false;
            }

            requests.add(floor);

            System.out.println("Floor " + floor + " added to the request list.");

            lock.notifyAll();

            return true;
        }
    }

    // Main elevator movement controller
    private void movementLoop() {

        while (true) {

            int currentFloor;

            synchronized (lock) {

                // Wait until there is a request
                while (requests.isEmpty()) {

                    moving = false;

                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                currentFloor = floors.getElevatorFloor();

                // Check if the elevator must stop here
                if (requests.remove(currentFloor)) {

                    moving = false;

                    openDoors();

                    System.out.println(
                        "Elevator stopped at floor " + currentFloor
                    );

                } else {

                    // Determine the next direction
                    updateDirection(currentFloor);

                    moving = true;

                    // Close doors before moving
                    if (doorsOpen) {
                        closeDoors();
                    }
                }
            }

            // If there are no requests ahead, the elevator
            // will reverse direction in updateDirection().
            if (areDoorsOpen()) {

                waitAtFloor();

                continue;
            }

            // Move one floor at a time
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }


synchronized (lock) {

    currentFloor = floors.getElevatorFloor();

    // Check whether someone requested the current floor
    if (requests.remove(currentFloor)) {

        moving = false;

        openDoors();

        System.out.println(
            "Elevator stopped at floor " + currentFloor
        );

    }

    else {

        // Move one floor
        if (direction == Direction.UP) {
            currentFloor++;
        } else {
            currentFloor--;
        }

        floors.setElevatorFloor(currentFloor);

        System.out.println(
            "Elevator passing floor " + currentFloor
        );
    }
}   }

    }

    // Decide which direction the elevator should follow
    private void updateDirection(int currentFloor) {

        if (direction == Direction.UP) {

            // Check if there are requests above
            Integer nextUp = ((TreeSet<Integer>) requests)
                .higher(currentFloor);

            if (nextUp == null) {

                // No requests above: reverse if necessary
                Integer nextDown = ((TreeSet<Integer>) requests)
                    .lower(currentFloor);

                if (nextDown != null) {
                    direction = Direction.DOWN;
                    System.out.println("Elevator direction: DOWN");
                }
            }
        }

        else {

            // Check if there are requests below
            Integer nextDown = ((TreeSet<Integer>) requests)
                .lower(currentFloor);

            if (nextDown == null) {

                // No requests below: reverse if necessary
                Integer nextUp = ((TreeSet<Integer>) requests)
                    .higher(currentFloor);

                if (nextUp != null) {
                    direction = Direction.UP;
                    System.out.println("Elevator direction: UP");
                }
            }
        }
    }

    // Wait 5 seconds at a requested floor
    private void waitAtFloor() {

        System.out.println("Doors will remain open for 5 seconds.");

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }

    public void openDoors() {

        doorsOpen = true;

        System.out.println("Elevator doors opened.");
    }

    public void closeDoors() {

        doorsOpen = false;

        System.out.println("Elevator doors closed.");
    }

    // Display pending requests
    public void showRequests() {

        synchronized (lock) {

            System.out.println("Pending floors: " + requests);
            System.out.println("Direction: " + direction);
        }
    }
}
