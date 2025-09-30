package com.notifyme.customersupport.repository;

import com.notifyme.customersupport.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

}
