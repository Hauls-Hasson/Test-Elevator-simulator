
public class Floors {

    private int personFloor = 0;
    private int elevatorFloor = 7;

    private boolean passengerInside = false;

    // Get passenger floor
    public synchronized int getPersonFloor() {

        return personFloor;
    }

    // Set passenger floor
    public synchronized void setPersonFloor(int floor) {

        personFloor = floor;
    }

    // Get elevator floor
    public synchronized int getElevatorFloor() {

        return elevatorFloor;
    }

    // Set elevator floor
    public synchronized void setElevatorFloor(int floor) {

        elevatorFloor = floor;

        // Passenger follows elevator
        if (passengerInside) {

            personFloor = floor;
        }
    }

    // Check if passenger is inside
    public synchronized boolean isPassengerInside() {

        return passengerInside;
    }

    // Update passenger status
    public synchronized void setPassengerInside(boolean inside) {

        passengerInside = inside;
    }
}
