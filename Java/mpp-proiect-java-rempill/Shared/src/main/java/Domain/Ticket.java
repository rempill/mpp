package Domain;

import java.io.Serializable;
import java.util.List;

public class Ticket extends Entity<Long> implements Serializable {
    private Flight flight;
    private Employee employee;
    private List<String> passengers;

    public Ticket(Long id, Flight flight, Employee employee, List<String> passengers) {
        super(id);
        this.flight = flight;
        this.employee = employee;
        this.passengers = passengers;
    }

        public Ticket() {
            super(null);
        }

    public Flight getFlight() {
        return flight;
    }
    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public Employee getEmployee() {
        return employee;
    }
    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public List<String> getPassengers() {
        return passengers;
    }
    public void setPassengers(List<String> passengers) {
        this.passengers = passengers;
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "id=" + getId() +
                ", flight=" + flight +
                ", employee=" + employee +
                ", passengers=" + passengers +
                '}';
    }
}
