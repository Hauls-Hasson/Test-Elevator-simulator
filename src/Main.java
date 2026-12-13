
public class Main {

    public static void main(String[] args) {

        Floors floors = new Floors();

        Elevator elevator = new Elevator(floors);

        Person person = new Person(floors, elevator);

        person.start();
    }
}
