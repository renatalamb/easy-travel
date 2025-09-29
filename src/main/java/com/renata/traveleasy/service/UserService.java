package com.renata.traveleasy.service;

import com.renata.traveleasy.dto.UserDTO;
import com.renata.traveleasy.dto.UserResponseDTO;
import com.renata.traveleasy.model.Role;
import com.renata.traveleasy.model.User;
import com.renata.traveleasy.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;


    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // Registration of a new user
    public UserResponseDTO registerUser(UserDTO userDTO) {
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            // If the email already exists, throw an exception
            throw new IllegalStateException("Email already in use. Please choose another one.");
        }

        User user = new User(userDTO);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);
        User savedUser = userRepository.save(user);

        emailService.sendRegistrationSuccessEmail(savedUser.getEmail(), savedUser.getFullName());

        return new UserResponseDTO(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getRole());

    }

    // User login and validation
    public Optional<User> authenticate(String email, String password) {
        // Find the user by email
        Optional<User> user = userRepository.findByEmail(email);

        // Checks if the user exists and the password matches
        if (user.isPresent() && passwordEncoder.matches(password, user.get().getPassword())) {
            return user; // Returns the Optional with the user
        }

        return Optional.empty(); // Returns an empty Optional if the credentials are invalid
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }
}
