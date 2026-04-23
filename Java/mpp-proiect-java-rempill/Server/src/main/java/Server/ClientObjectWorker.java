package Server;

import DTOs.BuyTicketDTO;
import DTOs.FlightSearchDTO;
import DTOs.LoginDTO;
import Domain.Employee;
import Domain.Flight;
import Network.Request;
import Network.RequestType;
import Network.Response;
import Network.ResponseType;
import Services.FlightObserver;
import Services.ITravelAgencyService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class ClientObjectWorker implements Runnable, FlightObserver {
    private final ITravelAgencyService service;
    private final Socket connection;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private volatile boolean connected=true;
    private Employee currentEmployee;
    private static final Logger logger = LogManager.getLogger(ClientObjectWorker.class);

    public ClientObjectWorker(ITravelAgencyService service, Socket connection) {
        this.service = service;
        this.connection=connection;
    }

    @Override
    public void flightsUpdated(List<Flight> flights) {
        try{
            sendResponse(new Response(ResponseType.UPDATE_NOTIFICATION,flights,null));
        } catch  (Exception ignored) { }
    }

    @Override
    public void run() {
        try{
            output= new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            input= new ObjectInputStream(connection.getInputStream());

            while(connected){
                Object requestObj=input.readObject();
                if (!(requestObj instanceof Request request)){
                    sendResponse(Response.error("Invalid request object"));
                    continue;
                }
                Response response=handleRequest(request);
                if (response!=null){
                    sendResponse(response);
                }
            }
        } catch (EOFException ignored){
            // Client disconnected
        } catch (Exception e){
            try{
                sendResponse(Response.error("Server error: " + e.getMessage()));
            } catch (Exception ignored){ }
        } finally{
            close();
        }
    }

    private Response handleRequest(Request request){
        try{
            RequestType type=request.getType();
            logger.debug("Handling request of type: {}", type);
            return switch (type){
                case LOGIN -> handleLogin((LoginDTO) request.getData());
                case LOGOUT -> handleLogout();
                case GET_ALL_FLIGHTS -> Response.ok(service.getAllWithAvailableSeats());
                case SEARCH_FLIGHTS -> handleSearch((FlightSearchDTO) request.getData());
                case BUY_TICKET -> handleBuyTicket((DTOs.BuyTicketDTO) request.getData());
                case UPDATE_TOURISTS -> handleUpdateTourists((DTOs.UpdateTouristsDTO) request.getData());
                case GET_TICKETS_FOR_EMPLOYEE -> handleGetTicketsForEmployee(request.getData());
                default -> Response.error("Unknown request type: " + type);
            };
        } catch (Exception e){
            logger.error("Error processing request: {}", e.getMessage(), e);
            return Response.error("Error processing request: " + e.getMessage());
        }
    }

    private Response handleLogin(LoginDTO loginDTO) throws Exception{
        logger.info("Login attempt for user: {}", loginDTO.getUsername());
        Employee emp= service.login(loginDTO.getUsername(),loginDTO.getPassword(),this);
        if (emp==null){
            logger.warn("Login failed for user: {} (invalid credentials)", loginDTO.getUsername());
            return new Response(ResponseType.AUTH_FAILED,null,"Invalid credentials");
        }
        currentEmployee=emp;
        logger.info("Login successful for user: {}", loginDTO.getUsername());
        return new Response(ResponseType.AUTH_SUCCESS,emp,null);
    }

    private Response handleLogout() throws Exception{
        if (currentEmployee!=null){
            service.logout(currentEmployee,this);
            currentEmployee=null;
        }
        connected=false;
        return Response.ok(null);
    }

    private Response handleSearch(FlightSearchDTO flightSearchDTO) throws Exception{
        return Response.ok(service.searchFlights(flightSearchDTO.getDestination(), flightSearchDTO.getDepartureDate()));
    }

    private Response handleBuyTicket(BuyTicketDTO buyTicketDTO) throws Exception{
        service.purchaseTicket(buyTicketDTO.getFlight(), buyTicketDTO.getPassengers(), buyTicketDTO.getSeats(), currentEmployee);
        return new Response(ResponseType.TICKET_BOUGHT,null,null);
    }

    private Response handleUpdateTourists(DTOs.UpdateTouristsDTO dto) throws Exception {
        boolean updated = service.updateTourists(dto.getTicket(), dto.getNewTourists());
        if (updated) {
            return new Response(ResponseType.TOURISTS_UPDATED, null, null);
        } else {
            return Response.error("Failed to update tourists for ticket");
        }
    }

    private Response handleGetTicketsForEmployee(Object data) throws Exception {
        Long employeeId = (Long) data;
        List<Domain.Ticket> tickets = service.getTicketsForEmployee(employeeId);
        return new Response(ResponseType.EMPLOYEE_TICKETS, tickets, null);
    }

    private synchronized void sendResponse(Response response) throws IOException{
        output.writeObject(response);
        output.flush();
    }

    private void close(){
        try{
            connected=false;
            if(input!=null) input.close();
            if(output!=null) output.close();
            if(connection !=null && !connection.isClosed()) connection.close();
        } catch (IOException ignored){ }
    }
}
