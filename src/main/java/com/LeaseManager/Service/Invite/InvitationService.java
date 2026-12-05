package com.LeaseManager.Service.Invite;

import com.LeaseManager.Entity.Client;
import com.LeaseManager.Entity.Invitation;
import com.LeaseManager.Exception.ClientNotFoundException;
import com.LeaseManager.Repository.ClientRepository;
import com.LeaseManager.Repository.InvitationRepository;
import com.LeaseManager.Service.Notification.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class InvitationService {

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    private static final int INVITATION_TTL_DAYS = 7;

    private final InvitationRepository invitationRepository;
    private final ClientRepository clientRepository;
    private final EmailService emailService;

    public InvitationService(InvitationRepository invitationRepository,
                             ClientRepository clientRepository,
                             EmailService emailService) {
        this.invitationRepository = invitationRepository;
        this.clientRepository = clientRepository;
        this.emailService = emailService;
    }

    @Transactional
    public String createInvite(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException("Клиент не найден с id: " + clientId));

        return client.getInvitations().stream()
                .filter(i -> i.getUsedAt() == null)
                .filter(i -> i.getExpiresAt() != null && i.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(Invitation::getToken)
                .findFirst()
                .orElseGet(() -> {
                    String token = UUID.randomUUID().toString();
                    Invitation invitation = Invitation.builder()
                            .client(client)
                            .email(client.getEmail())
                            .token(token)
                            .createdAt(LocalDateTime.now())
                            .expiresAt(LocalDateTime.now().plusDays(INVITATION_TTL_DAYS))
                            .build();
                    invitationRepository.save(invitation);

                    if (client.getEmail() != null && !client.getEmail().isBlank()) {
                        String link = frontendUrl + "/register?inviteToken=" + token;
                        emailService.sendEmail(client.getEmail(),
                                "Приглашение в личный кабинет LeaseManager",
                                "Здравствуйте, " + client.getFullName() + "!\n\n"
                                        + "Перейдите по ссылке для завершения регистрации:\n"
                                        + link + "\n\n"
                                        + "Ссылка действительна " + INVITATION_TTL_DAYS + " дней.");
                    }
                    return token;
                });
    }

    @Transactional(readOnly = true)
    public Invitation validateToken(String token) {
        Invitation invitation = invitationRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Приглашение не найдено"));

        if (invitation.getUsedAt() != null) {
            throw new IllegalArgumentException("Приглашение уже использовано");
        }
        if (invitation.getExpiresAt() == null
                || !invitation.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Срок действия приглашения истёк");
        }
        return invitation;
    }

    @Transactional
    public void markUsed(Invitation invitation) {
        invitation.setUsedAt(LocalDateTime.now());
        invitationRepository.save(invitation);
    }
}