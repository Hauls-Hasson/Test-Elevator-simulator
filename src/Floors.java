
public class Floors {

    private int personFloor = 0;
    private int elevatorFloor = 7;

    private boolean passengerInside = false;

    public synchronized int getPersonFloor() {
        return personFloor;
    }

    public synchronized void setPersonFloor(int floor) {
        personFloor = floor;
    }

    public synchronized int getElevatorFloor() {
        return elevatorFloor;
    }

    public synchronized void setElevatorFloor(int floor) {
        elevatorFloor = floor;

        // Move passenger together with elevator
        if (passengerInside) {
            personFloor = floor;
        }
    }

    public synchronized boolean isPassengerInside() {
        return passengerInside;
    }

    public synchronized void setPassengerInside(boolean inside) {
        passengerInside = inside;
    }
}
