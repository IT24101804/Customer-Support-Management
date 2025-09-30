
package com.notifyme.customersupport.controller;

import com.notifyme.customersupport.model.Ticket;
import com.notifyme.customersupport.model.TicketResponse;
import com.notifyme.customersupport.service.EmailService;
import com.notifyme.customersupport.service.TicketResponseService;
import com.notifyme.customersupport.service.TicketService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    private final TicketService ticketService;
    private final TicketResponseService responseService;
    private final EmailService emailService;
    private final Path uploadDir;

    public TicketController(TicketService ticketService,
                            TicketResponseService responseService,
                            EmailService emailService,
                            @Value("${file.upload-dir}") String uploadDir) {
        this.ticketService = ticketService;
        this.responseService = responseService;
        this.emailService = emailService;
        this.uploadDir = Path.of(uploadDir);
    }

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<Ticket> submitTicket(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam(required = false) MultipartFile attachment
    ) {
        try {
            String storedPath = null;
            if (attachment != null && !attachment.isEmpty()) {
                Files.createDirectories(uploadDir);
                String original = StringUtils.cleanPath(attachment.getOriginalFilename());
                String filename = UUID.randomUUID() + "_" + original;
                Path filePath = uploadDir.resolve(filename);
                Files.copy(attachment.getInputStream(), filePath);
                storedPath = filePath.toString();
            }

            Ticket t = new Ticket();
            t.setFirstName(firstName);
            t.setLastName(lastName);
            t.setEmail(email);
            t.setSubject(subject);
            t.setMessage(message);
            t.setAttachmentPath(storedPath);

            Ticket saved = ticketService.createTicket(t);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public List<Ticket> allTickets() {
        return ticketService.getAll();
    }

    @GetMapping("/{id}")
    public Ticket getTicket(@PathVariable Long id) {
        return ticketService.getById(id);
    }

    @PatchMapping("/{id}/status")
    public Ticket updateStatus(@PathVariable Long id, @RequestParam String status) {
        return ticketService.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTicket(@PathVariable Long id) {
        try {
            ticketService.deleteTicket(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Respond to ticket and send email
    @PatchMapping(path = "/{id}/respond", consumes = {"multipart/form-data"})
    public ResponseEntity<TicketResponse> respondToTicket(
            @PathVariable Long id,
            @RequestParam String responderEmail,
            @RequestParam String response,
            @RequestParam(required = false) MultipartFile attachment
    ) {
        try {
            Ticket ticket = ticketService.getById(id);

            String storedPath = null;
            if (attachment != null && !attachment.isEmpty()) {
                Path uploadPath = Path.of("uploads/responses");
                Files.createDirectories(uploadPath);
                String filename = UUID.randomUUID() + "_" + StringUtils.cleanPath(attachment.getOriginalFilename());
                Path filePath = uploadPath.resolve(filename);
                Files.copy(attachment.getInputStream(), filePath);
                storedPath = filePath.toString();
            }

            // Save response in DB
            TicketResponse savedResponse = responseService.addResponse(ticket, responderEmail, response, storedPath);

            // Send email to customer
            emailService.sendResponseEmail(ticket.getEmail(), ticket.getSubject(), response, storedPath);

            return ResponseEntity.ok(savedResponse);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}/responses")
    public List<TicketResponse> getTicketResponses(@PathVariable Long id) {
        return responseService.getResponsesForTicket(id);
    }


}
