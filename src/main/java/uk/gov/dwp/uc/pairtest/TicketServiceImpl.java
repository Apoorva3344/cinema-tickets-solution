package uk.gov.dwp.uc.pairtest;

import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

public class TicketServiceImpl implements TicketService {

    private static final int MAX_TICKETS = 25;
    private static final int ADULT_PRICE = 25;
    private static final int CHILD_PRICE = 15;
    private static final int INFANT_PRICE = 0;

    private final TicketPaymentService paymentService;
    private final SeatReservationService reservationService;

    // Constructor for dependency injection
    public TicketServiceImpl(TicketPaymentService paymentService, 
                           SeatReservationService reservationService) {
        this.paymentService = paymentService;
        this.reservationService = reservationService;
    }

    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) 
            throws InvalidPurchaseException {
        
        // Validate account ID
        validateAccountId(accountId);
        
        // Validate ticket requests are not null or empty
        validateTicketRequests(ticketTypeRequests);
        
        // Calculate totals
        int totalTickets = 0;
        int totalAmount = 0;
        int totalSeats = 0;
        int adultCount = 0;
        int childCount = 0;
        int infantCount = 0;

        for (TicketTypeRequest request : ticketTypeRequests) {
            int ticketCount = request.getNoOfTickets();
            totalTickets += ticketCount;

            switch (request.getTicketType()) {
                case ADULT:
                    adultCount += ticketCount;
                    totalAmount += ticketCount * ADULT_PRICE;
                    totalSeats += ticketCount;
                    break;
                case CHILD:
                    childCount += ticketCount;
                    totalAmount += ticketCount * CHILD_PRICE;
                    totalSeats += ticketCount;
                    break;
                case INFANT:
                    infantCount += ticketCount;
                    // Infants don't pay and don't get seats
                    break;
            }
        }

        // Validate business rules
        if (totalTickets > MAX_TICKETS) {
            throw new InvalidPurchaseException("Cannot purchase more than " + MAX_TICKETS + " tickets");
        }

        if ((childCount > 0 || infantCount > 0) && adultCount == 0) {
            throw new InvalidPurchaseException("Child and Infant tickets require at least one Adult ticket");
        }

        if (infantCount > adultCount) {
            throw new InvalidPurchaseException("Not enough adults for infants");
        }

        // Process payment and reservation
        if (totalAmount > 0) {
            paymentService.makePayment(accountId, totalAmount);
        }

        if (totalSeats > 0) {
            reservationService.reserveSeat(accountId, totalSeats);
        }
    }

    private void validateAccountId(Long accountId) {
        if (accountId == null) {
            throw new InvalidPurchaseException("Account ID cannot be null");
        }
        if (accountId <= 0) {
            throw new InvalidPurchaseException("Invalid account ID");
        }
    }

    private void validateTicketRequests(TicketTypeRequest[] ticketTypeRequests) {
        if (ticketTypeRequests == null || ticketTypeRequests.length == 0) {
            throw new InvalidPurchaseException("No ticket requests provided");
        }
        
        for (TicketTypeRequest request : ticketTypeRequests) {
            if (request == null) {
                throw new InvalidPurchaseException("Ticket request cannot be null");
            }
            if (request.getNoOfTickets() <= 0) {
                throw new InvalidPurchaseException("Ticket count must be positive");
            }
        }
    }
}