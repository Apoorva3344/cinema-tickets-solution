package uk.gov.dwp.uc.pairtest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceImplTest {

    @Mock
    private TicketPaymentService paymentService;

    @Mock
    private SeatReservationService reservationService;

    private TicketServiceImpl ticketService;

    @BeforeEach
    void setUp() {
        ticketService = new TicketServiceImpl(paymentService, reservationService);
    }

    @Test
    void purchaseTickets_SingleAdultTicket_Success() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);

        // When
        ticketService.purchaseTickets(accountId, request);

        // Then
        verify(paymentService).makePayment(1L, 25);
        verify(reservationService).reserveSeat(1L, 1);
    }

    @Test
    void purchaseTickets_MultipleAdultTickets_Success() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 3);

        // When
        ticketService.purchaseTickets(accountId, request);

        // Then
        verify(paymentService).makePayment(1L, 75);
        verify(reservationService).reserveSeat(1L, 3);
    }

    @Test
    void purchaseTickets_MixedTickets_Success() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 3);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);

        // When
        ticketService.purchaseTickets(accountId, adult, child, infant);

        // Then
        verify(paymentService).makePayment(1L, 95); // 2*25 + 3*15 = 95
        verify(reservationService).reserveSeat(1L, 5); // 2 adults + 3 children
    }

    @Test
    void purchaseTickets_ChildWithoutAdult_ThrowsException() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2);

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, request));
        
        assertEquals("Child and Infant tickets require at least one Adult ticket", exception.getMessage());
    }

    @Test
    void purchaseTickets_InfantWithoutAdult_ThrowsException() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, request));
        
        assertEquals("Child and Infant tickets require at least one Adult ticket", exception.getMessage());
    }

    @Test
    void purchaseTickets_MoreThan25Tickets_ThrowsException() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 26);

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, request));
        
        assertEquals("Cannot purchase more than 25 tickets", exception.getMessage());
    }

    @Test
    void purchaseTickets_ZeroAccountId_ThrowsException() {
        // Given
        Long accountId = 0L;
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, request));
        
        assertEquals("Invalid account ID", exception.getMessage());
    }

    @Test
    void purchaseTickets_NegativeAccountId_ThrowsException() {
        // Given
        Long accountId = -1L;
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, request));
        
        assertEquals("Invalid account ID", exception.getMessage());
    }

    @Test
    void purchaseTickets_NullAccountId_ThrowsException() {
        // Given
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(null, request));
        
        assertEquals("Account ID cannot be null", exception.getMessage());
    }

    @Test
    void purchaseTickets_MoreInfantsThanAdults_ThrowsException() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2);

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, adult, infant));
        
        assertEquals("Not enough adults for infants", exception.getMessage());
    }

    @Test
    void purchaseTickets_ZeroTickets_ThrowsException() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 0);

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, request));
        
        assertEquals("Ticket count must be positive", exception.getMessage());
    }

    @Test
    void purchaseTickets_NullTicketRequest_ThrowsException() {
        // Given
        Long accountId = 1L;

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, (TicketTypeRequest[]) null));
        
        assertEquals("No ticket requests provided", exception.getMessage());
    }

    @Test
    void purchaseTickets_EmptyTicketRequests_ThrowsException() {
        // Given
        Long accountId = 1L;

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, new TicketTypeRequest[0]));
        
        assertEquals("No ticket requests provided", exception.getMessage());
    }

    @Test
    void purchaseTickets_OnlyInfantTickets_ThrowsException() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2);

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, request));
        
        assertEquals("Child and Infant tickets require at least one Adult ticket", exception.getMessage());
    }

    @Test
    void purchaseTickets_ValidMaximumTickets_Success() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest request = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 25);

        // When
        ticketService.purchaseTickets(accountId, request);

        // Then
        verify(paymentService).makePayment(1L, 625);
        verify(reservationService).reserveSeat(1L, 25);
    }

    @Test
    void purchaseTickets_ComplexScenario_Success() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 4);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 5);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2);

        // When
        ticketService.purchaseTickets(accountId, adult, child, infant);

        // Then
        verify(paymentService).makePayment(1L, 175); // 4*25 + 5*15 = 175
        verify(reservationService).reserveSeat(1L, 9); // 4 adults + 5 children
    }

    @Test
    void purchaseTickets_NullTicketRequestInArray_ThrowsException() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest validRequest = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest[] requests = new TicketTypeRequest[] { validRequest, null };

        // When & Then
        InvalidPurchaseException exception = assertThrows(InvalidPurchaseException.class, 
            () -> ticketService.purchaseTickets(accountId, requests));
        
        assertEquals("Ticket request cannot be null", exception.getMessage());
    }

    @Test
    void purchaseTickets_AdultWithMultipleInfants_Success() {
        // Given: 2 adults can handle 2 infants
        Long accountId = 1L;
        TicketTypeRequest adult = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2);
        TicketTypeRequest infant = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 2);

        // When
        ticketService.purchaseTickets(accountId, adult, infant);

        // Then
        verify(paymentService).makePayment(1L, 50); // 2*25 = 50
        verify(reservationService).reserveSeat(1L, 2); // 2 adults
    }

    @Test
    void purchaseTickets_MultipleSeparateRequests_Success() {
        // Given
        Long accountId = 1L;
        TicketTypeRequest adult1 = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        TicketTypeRequest adult2 = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1);
        TicketTypeRequest child = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2);

        // When
        ticketService.purchaseTickets(accountId, adult1, adult2, child);

        // Then
        verify(paymentService).makePayment(1L, 80); // 2*25 + 2*15 = 80
        verify(reservationService).reserveSeat(1L, 4); // 2 adults + 2 children
    }

    @Test
    void purchaseTickets_ValidCombination1_Success() {
        // Test case 1: Only adults
        Long accountId = 1L;
        assertDoesNotThrow(() -> 
            ticketService.purchaseTickets(accountId, 
                new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 1)));
    }

    @Test
    void purchaseTickets_ValidCombination2_Success() {
        // Test case 2: Adults and children
        Long accountId = 1L;
        assertDoesNotThrow(() -> 
            ticketService.purchaseTickets(accountId, 
                new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2),
                new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 3)));
    }

    @Test
    void purchaseTickets_ValidCombination3_Success() {
        // Test case 3: Adults and infants
        Long accountId = 1L;
        assertDoesNotThrow(() -> 
            ticketService.purchaseTickets(accountId, 
                new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 2),
                new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1)));
    }

    @Test
    void purchaseTickets_ValidCombination4_Success() {
        // Test case 4: All types
        Long accountId = 1L;
        assertDoesNotThrow(() -> 
            ticketService.purchaseTickets(accountId, 
                new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 3),
                new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 2),
                new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1)));
    }
}