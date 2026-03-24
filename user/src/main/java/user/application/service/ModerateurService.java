package user.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import user.application.dto.in.ModerateurResponse;
import user.application.dto.out.RegisterModerateurRequest;
import user.application.exception.EmailAlreadyExistsException;
import user.domain.model.ModerateurEntity;
import user.domain.repository.UserRepository;
import user.infrastructure.persistence.UserRepositoryImpl;

@Service
@RequiredArgsConstructor
public class ModerateurService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;


    public ModerateurResponse registerModerateur(RegisterModerateurRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists!");
        }
        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new IllegalArgumentException("Phone number already exists");
        }
        String rawPassword = request.password();
        ModerateurEntity moderateur = new ModerateurEntity();
        moderateur.setUsername(request.username());
        moderateur.setFirstname(request.firstname());
        moderateur.setLastname(request.lastname());
        moderateur.setEmail(request.email());
        moderateur.setPassword(passwordEncoder.encode(request.password()));
        moderateur.setPhoneNumber(request.phoneNumber());
        moderateur.setRib(request.rib());


        moderateur = ((UserRepositoryImpl) userRepository).saveModerateur(moderateur);
        emailService.sendWelcomeEmail(moderateur.getEmail(), moderateur.getUsername(), rawPassword, "MODERATEUR");
        return new ModerateurResponse(
                moderateur.getUsername(),
                moderateur.getFirstname(),
                moderateur.getLastname(),
                moderateur.getEmail(),
                moderateur.getPhoneNumber(),
                moderateur.getRib()
        );
    }
}