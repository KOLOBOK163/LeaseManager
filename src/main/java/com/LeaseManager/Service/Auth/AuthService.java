package com.LeaseManager.Service.Auth;

import com.LeaseManager.Dto.Auth.AuthResponse;
import com.LeaseManager.Dto.Auth.LoginRequest;
import com.LeaseManager.Dto.Auth.RegisterRequest;
import com.LeaseManager.Entity.AuditLog;
import com.LeaseManager.Entity.Client;
import com.LeaseManager.Entity.User;
import com.LeaseManager.Entity.UserRole;
import com.LeaseManager.Repository.ClientRepository;
import com.LeaseManager.Repository.UserRepository;
import com.LeaseManager.Security.JWT.JwtUtil;
import com.LeaseManager.Security.UserDetailsImpl;
import com.LeaseManager.Service.Audit.AuditService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final ClientRepository clientRepository;
    private final AuditService auditService;
    private final HttpServletRequest request;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil, 
                       ClientRepository clientRepository,
                       AuditService auditService,
                       HttpServletRequest request) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.clientRepository = clientRepository;
        this.auditService = auditService;
        this.request = request;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Пользователь с таким именем уже существует");
        }

        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Пользователь с таким email уже существует");
        }

        Client client = Client.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .clientType(Client.ClientType.INDIVIDUAL)
                .build();

        Client savedClient = clientRepository.save(client);

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(UserRole.CLIENT)
                .client(savedClient)
                .build();

        User savedUser = userRepository.save(user);

        String ipAddress = getClientIpAddress();
        auditService.log(
            savedUser.getId(),
            AuditLog.AuditAction.CREATE,
            "User",
            savedUser.getId(),
            "Регистрация нового клиента: " + savedUser.getUsername(),
            ipAddress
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
            user.getId(),
            AuditLog.AuditAction.LOGIN,
            "User",
            user.getId(),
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
