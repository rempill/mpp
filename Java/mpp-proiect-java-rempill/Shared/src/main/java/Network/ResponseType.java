package Network;

import java.io.Serializable;

public enum ResponseType implements Serializable {
    OK,
    ERROR,
    FLIGHTS,
    TICKETS,
    AUTH_SUCCESS,
    AUTH_FAILED,
    TICKET_BOUGHT,
    TICKET_UPDATED,
    TOURISTS_UPDATED,
    EMPLOYEE_TICKETS,
    UPDATE_NOTIFICATION
}
