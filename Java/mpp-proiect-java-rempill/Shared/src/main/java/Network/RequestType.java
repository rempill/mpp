package Network;

import java.io.Serializable;

public enum RequestType implements Serializable {
    LOGIN,
    LOGOUT,
    GET_ALL_FLIGHTS,
    SEARCH_FLIGHTS,
    BUY_TICKET,
    UPDATE_TOURISTS,
    GET_TICKETS_FOR_EMPLOYEE,
    REGISTER_OBSERVER,
    UNREGISTER_OBSERVER,
    FLIGHT_UPDATED,
    TICKET_UPDATED
}
