
import java.util.TreeSet;

public class Elevator {

    private final Floors floors;

    // Elevator state
    private boolean doorsOpen = false;
    private volatile boolean moving = false;

    // Requested floors
    private final TreeSet<Integer> requests = new TreeSet<>();

    // Elevator direction
    private enum Direction {
        UP, DOWN
    }

    private Direction direction = Direction.UP;

    // Synchronization object
    private final Object lock = new Object();

    // Timing
    private static final int MOVEMENT_TIME = 3000;
    private static final int DOOR_WAIT_TIME = 5000;

    // Constructor
    public Elevator(Floors floors) {

        this.floors = floors;

        // Start the elevator controller
        Thread movementThread = new Thread(this::movementLoop);

        movementThread.setDaemon(true);

        movementThread.start();
    }

    // Check if doors are open
    public boolean areDoorsOpen() {

        synchronized (lock) {
            return doorsOpen;
        }
    }

    // Check if elevator is moving
    public boolean isMoving() {

        return moving;
    }

    // Get current direction
    public String getDirection() {

        synchronized (lock) {
            return direction.toString();
        }
    }

    // Add a floor request
    public boolean requestStop(int floor) {

        if (floor < 0 || floor > 7) {

            System.out.println("Invalid floor.");

            return false;
        }

        synchronized (lock) {

            // Check if the elevator is already serving this floor
            if (floor == floors.getElevatorFloor() && doorsOpen) {

                System.out.println(
                    "Elevator is already serving floor " + floor + "."
                );

                return false;
            }

            // Check for duplicate requests
            if (requests.contains(floor)) {

                System.out.println(
                    "Floor " + floor + " is already in the request list."
                );

                return false;
            }

            // Add request
            requests.add(floor);

            System.out.println(
                "Floor " + floor + " added to the request list."
            );

            lock.notifyAll();

            return true;
        }
    }

    // Check if passenger can enter
    public boolean canEnterAtCurrentFloor(int passengerFloor) {

        synchronized (lock) {

            return !moving
                && doorsOpen
                && passengerFloor == floors.getElevatorFloor();
        }
    }

    // Main elevator controller
    private void movementLoop() {

        while (true) {

            boolean mustStop = false;

            synchronized (lock) {

                // Wait until a request arrives
                while (requests.isEmpty()) {

                    moving = false;

                    try {

                        lock.wait();

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        return;
                    }
                }

                int currentFloor = floors.getElevatorFloor();

                // Check whether the current floor is requested
                if (requests.remove(currentFloor)) {

                    moving = false;

                    openDoorsInternal();

                    mustStop = true;

                    System.out.println(
                        "Elevator stopped at floor " + currentFloor + "."
                    );
                }

                else {

                    // Determine the direction of movement
                    updateDirection(currentFloor);

                    // Close doors before moving
                    if (doorsOpen) {

                        closeDoorsInternal();
                    }

                    moving = true;
                }
            }

            // Handle a requested stop
            if (mustStop) {

                waitWithDoorsOpen();

                continue;
            }

            // Wait before moving to the next floor
            if (!waitForMovement()) {

                return;
            }

            synchronized (lock) {

                int currentFloor = floors.getElevatorFloor();

                // A request may have arrived for the current floor
                // while the elevator was waiting to move.
                if (requests.contains(currentFloor)) {

                    moving = false;

                    continue;
                }

                // Move one floor in the current direction
                if (direction == Direction.UP) {

                    if (currentFloor < 7) {

                        currentFloor++;
                    }

                } else {

                    if (currentFloor > 0) {

                        currentFloor--;
                    }
                }

                floors.setElevatorFloor(currentFloor);

                System.out.println(
                    "Elevator passing floor " + currentFloor + "."
                );
            }
        }
    }

    // Decide which direction to move
    private void updateDirection(int currentFloor) {

        if (direction == Direction.UP) {

            // Find requests above the elevator
            Integer nextUp = requests.higher(currentFloor);

            if (nextUp == null) {

                // No more requests above
                // Check for requests below
                Integer nextDown = requests.lower(currentFloor);

                if (nextDown != null) {

                    direction = Direction.DOWN;

                    System.out.println(
                        "Elevator direction changed to DOWN."
                    );
                }
            }
        }

        else {

            // Find requests below the elevator
            Integer nextDown = requests.lower(currentFloor);

            if (nextDown == null) {

                // No more requests below
                // Check for requests above
                Integer nextUp = requests.higher(currentFloor);

                if (nextUp != null) {

                    direction = Direction.UP;

                    System.out.println(
                        "Elevator direction changed to UP."
                    );
                }
            }
        }
    }

    // Wait five seconds with doors open
    private void waitWithDoorsOpen() {

        System.out.println(
            "Doors will remain open for 5 seconds."
        );

        long endTime = System.nanoTime()
            + DOOR_WAIT_TIME * 1_000_000L;

        synchronized (lock) {

            while (true) {

                long remaining = endTime - System.nanoTime();

                if (remaining <= 0) {
                    break;
                }

                try {

                    long milliseconds = remaining / 1_000_000L;

                    int nanoseconds = (int)
                        (remaining % 1_000_000L);

                    lock.wait(milliseconds, nanoseconds);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    return;
                }
            }

            // Close doors after the waiting period
            closeDoorsInternal();

            System.out.println(
                "Five seconds completed. Elevator ready to move."
            );
        }
    }

    // Wait three seconds before moving
    private boolean waitForMovement() {

        long endTime = System.nanoTime()
            + MOVEMENT_TIME * 1_000_000L;

        synchronized (lock) {

            while (true) {

                long remaining = endTime - System.nanoTime();

                if (remaining <= 0) {
                    return true;
                }

                try {

                    long milliseconds = remaining / 1_000_000L;

                    int nanoseconds = (int)
                        (remaining % 1_000_000L);

                    lock.wait(milliseconds, nanoseconds);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    return false;
                }
            }
        }
    }

    // Internal door operations
    // Only the elevator controller can use these methods

    private void openDoorsInternal() {

        doorsOpen = true;

        System.out.println("Elevator doors opened.");
    }

    private void closeDoorsInternal() {

        doorsOpen = false;

        System.out.println("Elevator doors closed.");
    }

    // Display pending requests
    public void showRequests() {

        synchronized (lock) {

            System.out.println("\n----- ELEVATOR REQUESTS -----");

            System.out.println("Pending floors: " + requests);

            System.out.println("Current floor: "
                + floors.getElevatorFloor());

            System.out.println("Direction: " + direction);

            System.out.println("Moving: " + moving);

            System.out.println("Doors open: " + doorsOpen);

            System.out.println("-----------------------------");
        }
    }
}
