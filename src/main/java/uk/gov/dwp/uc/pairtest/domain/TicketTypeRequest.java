package uk.gov.dwp.uc.pairtest.domain;

/**
 * Immutable Object
 */
public final class TicketTypeRequest {

    private final int noOfTickets;
    private final Type type;

    public TicketTypeRequest(Type type, int noOfTickets) {
        if (type == null) {
            throw new IllegalArgumentException("Ticket type cannot be null");
        }
        if (noOfTickets < 0) {
            throw new IllegalArgumentException("Number of tickets cannot be negative");
        }
        this.type = type;
        this.noOfTickets = noOfTickets;
    }

    public int getNoOfTickets() {
        return noOfTickets;
    }

    public Type getTicketType() {
        return type;
    }

    public enum Type {
        ADULT, CHILD, INFANT
    }

    // Ensure immutability with proper equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TicketTypeRequest that = (TicketTypeRequest) o;
        return noOfTickets == that.noOfTickets && type == that.type;
    }

    @Override
    public int hashCode() {
        int result = type != null ? type.hashCode() : 0;
        result = 31 * result + noOfTickets;
        return result;
    }

    @Override
    public String toString() {
        return "TicketTypeRequest{" +
                "noOfTickets=" + noOfTickets +
                ", type=" + type +
                '}';
    }
}