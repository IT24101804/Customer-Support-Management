package com.notifyme.customersupport.service;

import com.notifyme.customersupport.model.Ticket;
import com.notifyme.customersupport.model.TicketResponse;
import com.notifyme.customersupport.repository.TicketResponseRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TicketResponseService {

    private final TicketResponseRepository repository;

    public TicketResponseService(TicketResponseRepository repository) {
        this.repository = repository;
    }

    public TicketResponse addResponse(Ticket ticket, String responderEmail, String responseText, String attachmentPath) {
        TicketResponse response = new TicketResponse();
        response.setTicket(ticket);
        response.setResponderEmail(responderEmail);
        response.setResponse(responseText);
        response.setAttachmentPath(attachmentPath);
        return repository.save(response);
    }

    public List<TicketResponse> getResponsesForTicket(Long ticketId) {
        return repository.findByTicket_TicketId(ticketId);
    }



}
