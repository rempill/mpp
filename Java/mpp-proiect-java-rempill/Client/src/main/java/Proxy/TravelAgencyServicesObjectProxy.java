package Proxy;

import DTOs.BuyTicketDTO;
import DTOs.FlightSearchDTO;
import DTOs.LoginDTO;
import Domain.Employee;
import Domain.Flight;
import Domain.Ticket;
import Network.Request;
import Network.RequestType;
import Network.Response;
import Network.ResponseType;
import Services.FlightObserver;
import Services.ITravelAgencyService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.EOFException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class TravelAgencyServicesObjectProxy implements ITravelAgencyService {
    private final String host;
    private final int port;

    private Socket connection;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private FlightObserver clientObserver;

    private final BlockingQueue<Response> qresponses = new LinkedBlockingQueue<>();
    private volatile boolean finished;
    private Thread readerThread;

    private static final Logger logger = LogManager.getLogger(TravelAgencyServicesObjectProxy.class);

    public TravelAgencyServicesObjectProxy(String host, int port) {
        this.host = host;
        this.port = port;
    }

    private void initializeConnection() throws Exception {
        logger.info("Initializing connection to server at {}:{}", host, port);
        connection = new Socket(host, port);
        output = new ObjectOutputStream(connection.getOutputStream());
        output.flush();
        input = new ObjectInputStream(connection.getInputStream());
        finished = false;
        startReader();
        logger.info("Connection established");
    }

    private void startReader() {
        readerThread = new Thread(() -> {
            while (!finished) {
                try {
                    Object obj = input.readObject();
                    if (!(obj instanceof Response response)) {
                        logger.warn("Received unknown object from server: {}", obj);
                        continue;
                    }

                    if (response.getType() == ResponseType.UPDATE_NOTIFICATION) {
                        logger.info("Received update notification from server");
                        handleUpdate(response);
                    } else {
                        logger.debug("Received response from server: {}", response.getType());
                        qresponses.put(response);
                    }
                } catch (EOFException ignored) {
                    logger.warn("Connection closed by server (EOF)");
                    finished = true;
                    signalErrorIfWaiting("Connection closed by server");
                } catch (Exception e) {
                    if (!finished) {
                        logger.error("Connection closed: {}", e.getMessage(), e);
                        signalErrorIfWaiting("Connection closed: " + e.getMessage());
                    }
                    finished = true;
                }
            }
        });
        readerThread.setDaemon(true);
        readerThread.setName("travel-proxy-reader");
        readerThread.start();
    }

    private void signalErrorIfWaiting(String message) {
        logger.error("Signaling error to waiting thread: {}", message);
        qresponses.offer(Response.error(message));
    }

    @SuppressWarnings("unchecked")
    private void handleUpdate(Response response) {
        if (clientObserver == null) {
            return;
        }

        Object data = response.getData();
        if (!(data instanceof List<?> rawList)) {
            return;
        }

        if (rawList.isEmpty() || rawList.get(0) instanceof Flight) {
            clientObserver.flightsUpdated((List<Flight>) rawList);
        }
    }

    private void closeConnection() {
        finished = true;
        logger.info("Closing connection to server");
        try {
            if (input != null) input.close();
        } catch (Exception e) {
            logger.warn("Error closing input stream: {}", e.getMessage());
        }
        try {
            if (output != null) output.close();
        } catch (Exception e) {
            logger.warn("Error closing output stream: {}", e.getMessage());
        }
        try {
            if (connection != null) connection.close();
        } catch (Exception e) {
            logger.warn("Error closing socket: {}", e.getMessage());
        }
    }

    private synchronized void sendRequest(Request request) throws Exception{
        logger.debug("Sending request to server: {}", request.getType());
        output.writeObject(request);
        output.flush();
    }

    private Response readResponse() throws Exception {
        try {
            Response response = qresponses.take();
            logger.debug("Read response from queue: {}", response.getType());
            if (response.getType() == ResponseType.ERROR) {
                logger.warn("Received error response: {}", response.getMessage());
                throw new RuntimeException(response.getMessage());
            }
            return response;
        } catch (InterruptedException e) {
            logger.error("Interrupted while reading response", e);
            throw new Exception("Eroare la citirea răspunsului.");
        }
    }

    @Override
    public Employee login(String username, String password, FlightObserver observer) throws Exception {
        logger.info("Attempting login for user: {}", username);
        initializeConnection();
        this.clientObserver=observer;
        sendRequest(new Request(RequestType.LOGIN,new LoginDTO(username,password)));
        Response response=readResponse();

        if(response.getType()== ResponseType.AUTH_SUCCESS){
            logger.info("Login successful for user: {}", username);
            return (Employee) response.getData();
        }
        if(response.getType()== ResponseType.AUTH_FAILED){
            logger.warn("Login failed for user: {}: {}", username, response.getMessage());
            closeConnection();
            throw new AuthenticationException(response.getMessage());
        }
        if(response.getType()==ResponseType.ERROR){
            logger.warn("Login error for user: {}: {}", username, response.getMessage());
            closeConnection();
            throw new RuntimeException(response.getMessage());
        }
        logger.error("Unexpected response during login: {}", response.getType());
        throw new RuntimeException("Unexpected response: "+response.getType());
    }

    @Override
    public void logout(Employee employee, FlightObserver observer) throws Exception {
        logger.info("Logging out user: {}", employee.getUsername());
        sendRequest(new Request(RequestType.LOGOUT,null));
        Response response=readResponse();
        if(response.getType() == ResponseType.ERROR) {
            logger.warn("Logout error for user {}: {}", employee.getUsername(), response.getMessage());
            throw new RuntimeException(response.getMessage());
        }
        closeConnection();
        logger.info("Logout successful for user: {}", employee.getUsername());
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<Flight> getAllWithAvailableSeats() throws Exception {
        logger.info("Requesting all flights with available seats");
        sendRequest(new Request(RequestType.GET_ALL_FLIGHTS,null));
        Response response=readResponse();
        if(response.getType()== ResponseType.ERROR) {
            logger.warn("Error getting flights: {}", response.getMessage());
            throw new RuntimeException(response.getMessage());
        }
        return (List<Flight>) response.getData();
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<Flight> searchFlights(String destination, LocalDateTime departureDate) throws Exception {
        logger.info("Searching flights for destination: {}, date: {}", destination, departureDate);
        sendRequest(new Request(RequestType.SEARCH_FLIGHTS,new FlightSearchDTO(destination,departureDate)));
        Response response=readResponse();
        if(response.getType()== ResponseType.ERROR) {
            logger.warn("Error searching flights: {}", response.getMessage());
            throw new RuntimeException(response.getMessage());
        }
        return (List<Flight>) response.getData();
    }

    @Override
    public boolean purchaseTicket(Flight flight, List<String> tourists, int numberOfSeats, Employee employee) throws Exception {
        logger.info("Purchasing ticket for flight {} by employee {}", flight.getId(), employee.getUsername());
        sendRequest(new Request(RequestType.BUY_TICKET,new BuyTicketDTO(flight,tourists,numberOfSeats)));
        Response response=readResponse();
        if(response.getType()== ResponseType.ERROR) {
            logger.warn("Error purchasing ticket: {}", response.getMessage());
            throw new RuntimeException(response.getMessage());
        }
        boolean bought = response.getType()== ResponseType.TICKET_BOUGHT;
        logger.info("Ticket purchase result: {}", bought);
        return bought;
    }

    @Override
    public boolean updateTourists(Ticket ticket, List<String> newTourists) throws Exception {
        logger.info("Updating tourists for ticket {}", ticket.getId());
        sendRequest(new Request(RequestType.UPDATE_TOURISTS, new DTOs.UpdateTouristsDTO(ticket, newTourists)));
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            logger.warn("Error updating tourists: {}", response.getMessage());
            throw new RuntimeException(response.getMessage());
        }
        boolean updated = response.getType() == ResponseType.TOURISTS_UPDATED;
        logger.info("Tourists update result: {}", updated);
        return updated;
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<Ticket> getTicketsForEmployee(Long employeeId) throws Exception {
        logger.info("Getting tickets for employee {}", employeeId);
        sendRequest(new Request(RequestType.GET_TICKETS_FOR_EMPLOYEE, employeeId));
        Response response = readResponse();
        if (response.getType() == ResponseType.ERROR) {
            logger.warn("Error getting tickets: {}", response.getMessage());
            throw new RuntimeException(response.getMessage());
        }
        return (List<Ticket>) response.getData();
    }
}
