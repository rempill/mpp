package Domain;

import java.io.Serializable;

public class Employee extends Entity<Long> implements Serializable {
    private String username;
    private String password;
    private String agency;

    public Employee(Long id, String username, String password, String agency) {
        super(id);
        this.username = username;
        this.password = password;
        this.agency = agency;
    }

    public Employee() {
        super(null);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAgency() {
        return agency;
    }

    public void setAgency(String agency) {
        this.agency = agency;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "id=" + getId() +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", agency='" + agency + '\'' +
                '}';
    }
}
