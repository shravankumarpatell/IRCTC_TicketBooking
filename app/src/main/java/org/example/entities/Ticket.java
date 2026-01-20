package org.example.entities;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Ticket {
    @JsonProperty("ticket_id")
    private String ticketId;

    @JsonProperty("user_id")
    private String userId;

    private String source;
    private String destination;

    @JsonProperty("date_of_travel")
    private Date dateOfTravel;

    private Train train;

    public Ticket(String userId, String ticketId, Train train, String source, String destination, Date dateOfTravel) {
        this.userId = userId;
        this.ticketId = ticketId;
        this.train = train;
        this.source = source;
        this.destination = destination;
        this.dateOfTravel = dateOfTravel;
    }

    public Ticket() {}

    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public Date getDateOfTravel() { return dateOfTravel; }
    public void setDateOfTravel(Date dateOfTravel) { this.dateOfTravel = dateOfTravel; }
    public Train getTrain() { return train; }
    public void setTrain(Train train) { this.train = train; }

    public String getTicketInfo(){
        return String.format("Ticket ID: %s belongs to user %s from %s to %s on %s", ticketId, userId, source, destination, dateOfTravel);
    }
}