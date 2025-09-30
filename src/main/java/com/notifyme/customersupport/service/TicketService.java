package com.notifyme.customersupport.service;

import com.notifyme.customersupport.model.Ticket;
import com.notifyme.customersupport.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository repo;

    public TicketService(TicketRepository repo) {
        this.repo = repo;
    }

    public Ticket createTicket(Ticket t) {
        return repo.save(t);
    }

    public List<Ticket> getAll() {
        return repo.findAll();
    }

    public Ticket getById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    public Ticket updateStatus(Long id, String statusStr) {
        Ticket t = getById(id);
        try {
            t.setStatus(Ticket.Status.valueOf(statusStr.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid status");
        }
        return repo.save(t);
    }

    public void deleteTicket(Long id) {
        // Check if ticket exists first
        if (!repo.existsById(id)) {
            throw new RuntimeException("Ticket not found");
        }
        repo.deleteById(id);
    }


}
