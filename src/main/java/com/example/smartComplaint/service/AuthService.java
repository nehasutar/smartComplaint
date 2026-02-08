package com.example.smartComplaint.service;
import com.example.smartComplaint.entity.Role;
import com.example.smartComplaint.entity.User;
import com.example.smartComplaint.exception.BadRequestException;
import com.example.smartComplaint.repository.RoleRepository;
import com.example.smartComplaint.dto.RegisterRequest;
import com.example.smartComplaint.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.smartComplaint.dto.LoginResponse;
import com.example.smartComplaint.dto.LoginRequest;



@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder encoder;

    @Value("${security.admin.secret}")
    private String adminSecret;

    @Value("${security.staff.secret}")
    private String staffSecret;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       BCryptPasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.encoder = encoder;
    }

    public void register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        String roleName = request.getRole().toUpperCase();

        if (roleName.equals("ADMIN")) {
            validateSecret(request.getSecretKey(), adminSecret);
        }

        if (roleName.equals("STAFF")) {
            validateSecret(request.getSecretKey(), staffSecret);
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new BadRequestException("Invalid role"));

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setRole(role);

        userRepository.save(user);
    }

    private void validateSecret(String provided, String actual) {
        if (provided == null || !provided.equals(actual)) {
            throw new BadRequestException("Invalid secret key");
        }
    }



    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        boolean match = encoder.matches(
                request.getPassword(), user.getPassword());

        if (!match) {
            throw new BadRequestException("Invalid email or password");
        }

        return new LoginResponse(
                "Login successful",
                user.getId(),
                user.getRole().getName()
        );
    }

}
