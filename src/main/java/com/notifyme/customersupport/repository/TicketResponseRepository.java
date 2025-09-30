package com.notifyme.customersupport.repository;

import com.notifyme.customersupport.model.TicketResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketResponseRepository extends JpaRepository<TicketResponse, Long> {
    // Get all responses for a given ticket
    List<TicketResponse> findByTicket_TicketId(Long ticketId);
}
