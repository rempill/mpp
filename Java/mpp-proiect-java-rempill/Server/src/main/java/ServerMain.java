import Repo.*;
import Server.TravelAgencyObjectConcurrentServer;
import Service.TravelAgencyService;
import Services.ITravelAgencyService;

import java.io.FileInputStream;
import java.util.Properties;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.load(new FileInputStream("travelAgency.config"));

        EmployeeRepository employeeRepository = new EmployeeRepo(props);
        FlightRepository flightRepository = new FlightRepo(props);
        TicketRepository ticketRepository = new TicketRepo(props);

        ITravelAgencyService service= new TravelAgencyService(employeeRepository, flightRepository, ticketRepository);

        int port=Integer.parseInt(props.getProperty("server.port"));
        TravelAgencyObjectConcurrentServer server= new TravelAgencyObjectConcurrentServer(port, service);
        server.start();
    }
}
