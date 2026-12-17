
public class Elevator {

    private Floors floors;
    private boolean doorsOpen = false;
    private volatile boolean moving = false;

    public boolean isMoving() {
    return moving;
    }

    public Elevator(Floors floors) {
        this.floors = floors;
    }

    public boolean areDoorsOpen() {
        return doorsOpen;
    }

    public void openDoors() {
        doorsOpen = true;
        System.out.println("Elevator doors opened.");
    }

    public void closeDoors() {
        doorsOpen = false;
        System.out.println("Elevator doors closed.");
    }

    public void moveToFloor(int destination, boolean personInside) {

        if (moving) {
            System.out.println("Elevator is already moving.");
        return;
        }

        moving = true;

        try {

            if (destination < 0 || destination > 7) {
            System.out.println("Invalid destination.");
            return;
            }

            if (destination == floors.getElevatorFloor()) {
            System.out.println("Elevator is already on this floor.");

            if (!doorsOpen) {
                openDoors();
                }

                return;
            }

        closeDoors();

        int currentFloor = floors.getElevatorFloor();

        while (currentFloor != destination) {

            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Elevator movement interrupted.");
                return;
            }

            if (destination > currentFloor) {
                currentFloor++;
            } else {
                currentFloor--;
            }

            floors.setElevatorFloor(currentFloor);

            if (personInside) {
                floors.setPersonFloor(currentFloor);
            }

            System.out.println("Elevator passing floor " + currentFloor);
        }

        System.out.println("Elevator arrived at floor " + destination + "!");

        openDoors();

    } finally {
        moving = false;
    }
}
}
