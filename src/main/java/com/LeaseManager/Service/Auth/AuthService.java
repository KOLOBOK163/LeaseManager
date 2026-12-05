package com.LeaseManager.Service.Auth;

import com.LeaseManager.Dto.Auth.AuthResponse;
import com.LeaseManager.Dto.Auth.LoginRequest;
import com.LeaseManager.Dto.Auth.RegisterRequest;
import com.LeaseManager.Entity.*;
import com.LeaseManager.Repository.ClientRepository;
import com.LeaseManager.Repository.UserRepository;
import com.LeaseManager.Security.JWT.JwtUtil;
import com.LeaseManager.Security.UserDetailsImpl;
import com.LeaseManager.Service.Audit.AuditService;
import com.LeaseManager.Service.Invite.InvitationService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final ClientRepository clientRepository;
    private final AuditService auditService;
    private final HttpServletRequest request;
    private final InvitationService invitationService;

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${keycloak.token-url}")
    private String keycloakTokenUrl;

    @Value("${keycloak.client-id}")
    private String keycloakClientId;

    @Value("${keycloak.client-secret}")
    private String keycloakClientSecret;

    @Value("${keycloak.userinfo-uri}")
    private String keycloakUserinfoUri;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       ClientRepository clientRepository,
                       AuditService auditService,
                       HttpServletRequest request,
                       InvitationService invitationService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.clientRepository = clientRepository;
        this.auditService = auditService;
        this.request = request;
        this.invitationService = invitationService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        Client client;
        User user;

        if (request.getInviteToken() != null && !request.getInviteToken().isBlank()) {
            Invitation invitation = invitationService.validateToken(request.getInviteToken());
            client = invitation.getClient();

            if (client.getStatus() == Client.ClientStatus.BLOCKED) {
                throw new IllegalArgumentException("Клиент заблокирован");
            }

            String username = client.getEmail();
            if (username == null || username.isBlank()) {
                username = "client" + client.getId();
            }
            if (userRepository.existsByUsername(username)) {
                throw new IllegalArgumentException("Пользователь с именем " + username + " уже существует");
            }

            user = User.builder()
                    .username(username)
                    .password(passwordEncoder.encode(request.getPassword()))
                    .email(client.getEmail())
                    .fullName(client.getFullName())
                    .role(UserRole.CLIENT)
                    .client(client)
                    .active(true)
                    .build();

            client.setStatus(Client.ClientStatus.VERIFIED);
            clientRepository.save(client);

            invitationService.markUsed(invitation);

        } else {
            if (request.getUsername() == null || request.getUsername().isBlank()) {
                throw new IllegalArgumentException("Имя пользователя обязательно");
            }
            if (request.getEmail() == null || request.getEmail().isBlank()) {
                throw new IllegalArgumentException("Email обязателен");
            }
            if (request.getFullName() == null || request.getFullName().isBlank()) {
                throw new IllegalArgumentException("ФИО обязательно");
            }

            if (userRepository.existsByUsername(request.getUsername())) {
                throw new IllegalArgumentException("Пользователь с таким именем уже существует");
            }
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Пользователь с таким email уже существует");
            }

            client = Client.builder()
                    .fullName(request.getFullName())
                    .email(request.getEmail())
                    .phoneNumber(request.getPhoneNumber())
                    .clientType(Client.ClientType.INDIVIDUAL)
                    .status(Client.ClientStatus.PENDING_VERIFICATION)
                    .build();
            client = clientRepository.save(client);

            user = User.builder()
                    .username(request.getUsername())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .email(request.getEmail())
                    .fullName(request.getFullName())
                    .role(UserRole.CLIENT)
                    .client(client)
                    .active(true)
                    .build();
        }

        User savedUser = userRepository.save(user);

        auditService.log(
                savedUser.getUsername(),
                AuditLog.AuditAction.CREATE,
                "User",
                savedUser.getUsername(),
                (request.getInviteToken() != null
                        ? "Регистрация по приглашению: "
                        : "Самостоятельная регистрация: ") + savedUser.getUsername(),
                getClientIpAddress()
        );

        return generateAuthResponse(savedUser);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));

        String ipAddress = getClientIpAddress();
        auditService.log(
            user.getUsername(),
            AuditLog.AuditAction.LOGIN,
            "User",
            user.getUsername(),
            "Вход в систему: " + user.getUsername() + " (роль: " + user.getRole() + ")",
            ipAddress
        );

        return generateAuthResponse(user);
    }

    private String getClientIpAddress() {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String remoteAddr = request.getRemoteAddr();
        return remoteAddr != null ? remoteAddr : "unknown";
    }

    @Transactional
    public void verifyOidcToken(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response;
        try {
            response = restTemplate.exchange(
                keycloakUserinfoUri,
                HttpMethod.GET,
                entity,
                Map.class
            );
        } catch (org.springframework.web.client.RestClientException e) {
            throw new IllegalArgumentException("Invalid OIDC token or unable to verify");
        }

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            Map<String, Object> userInfo = response.getBody();
            String username = (String) userInfo.get("preferred_username");

            if (username == null || username.isBlank()) {
                throw new IllegalArgumentException("Invalid OIDC token: username not found");
            }

            User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: " + username));

            String ipAddress = getClientIpAddress();
            auditService.log(
                user.getUsername(),
                AuditLog.AuditAction.LOGIN,
                "User",
                user.getUsername(),
                "Вход в систему (OIDC): " + user.getUsername() + " (роль: " + user.getRole() + ")",
                ipAddress
            );
        } else {
            throw new IllegalArgumentException("Invalid OIDC token or unable to verify");
        }
    }

    private AuthResponse generateAuthResponse(User user) {
        UserDetailsImpl userDetails = UserDetailsImpl.build(user);
        String jwt = jwtUtil.generateToken(userDetails);

        return AuthResponse.builder()
                .accessToken(jwt)
                .userId(user.getId())
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }
}
