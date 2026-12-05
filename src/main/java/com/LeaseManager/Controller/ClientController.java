package com.LeaseManager.Controller;

import com.LeaseManager.Dto.Client.ClientResponse;
import com.LeaseManager.Dto.Client.CreateClientRequest;
import com.LeaseManager.Dto.Client.UpdateClientRequest;
import com.LeaseManager.Entity.AuditLog;
import com.LeaseManager.Service.Audit.AuditService;
import com.LeaseManager.Service.Client.ClientService;
import com.LeaseManager.Service.Invite.InvitationService;
import com.LeaseManager.Util.AuditUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;
    private final AuditService auditService;
    private final InvitationService invitationService;

    public ClientController(ClientService clientService, AuditService auditService, InvitationService invitationService) {
        this.clientService = clientService;
        this.auditService = auditService;
        this.invitationService = invitationService;
    }

    @GetMapping
    public ResponseEntity<List<ClientResponse>> getAllClients(
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(clientService.getAllClients(search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> getClientById(@PathVariable Long id) {
        ClientResponse client = clientService.getClientById(id);
        return ResponseEntity.ok(client);
    }

    @PostMapping
    public ResponseEntity<ClientResponse> createClient(@Valid @RequestBody CreateClientRequest request) {
        ClientResponse created = clientService.createClient(request);
        auditService.log(
            AuditUtil.getCurrentUsername(),
            AuditLog.AuditAction.CREATE,
            "Client",
                String.valueOf(created.getId()),
            "Создан клиент: " + created.getFullName(),
            AuditUtil.getClientIp()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientResponse> updateClient(@PathVariable Long id, @Valid @RequestBody UpdateClientRequest request) {
        ClientResponse updated = clientService.updateClient(id, request);
        auditService.log(
                AuditUtil.getCurrentUsername(),
                AuditLog.AuditAction.UPDATE,
                "Client",
                String.valueOf(id),
                "Обновлен клиент: " + updated.getFullName(),
                AuditUtil.getClientIp()
        );
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        ClientResponse client = clientService.getClientById(id);
        clientService.delete(id);
        auditService.log(
                AuditUtil.getCurrentUsername(),
                AuditLog.AuditAction.DELETE,
                "Client",
                String.valueOf(id),
                "Удален клиент: " + client.getFullName(),
                AuditUtil.getClientIp()
            );
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/invite")
    public ResponseEntity<Map<String, String>> inviteClient(@PathVariable Long id) {
        String token = invitationService.createInvite(id);
        auditService.log(
                AuditUtil.getCurrentUsername(),
                AuditLog.AuditAction.CREATE,
                "Invitation",
                String.valueOf(id),
                "Приглашение отправлено клиенту id=" + id,
                AuditUtil.getClientIp()
        );
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PatchMapping("/{id}/verify")
    public ResponseEntity<ClientResponse> verifyClient(@PathVariable Long id) {
        ClientResponse verified = clientService.verifyClient(id);
        auditService.log(
                AuditUtil.getCurrentUsername(),
                AuditLog.AuditAction.APPROVE,
                "Client",
                String.valueOf(id),
                "Клиент подтверждён менеджером: " + verified.getFullName(),
                AuditUtil.getClientIp()
        );
        return ResponseEntity.ok(verified);
    }
}
