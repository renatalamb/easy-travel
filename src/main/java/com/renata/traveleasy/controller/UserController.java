package com.renata.traveleasy.controller;

import com.renata.traveleasy.dto.LoginRequest;
import com.renata.traveleasy.dto.UserDTO;
import com.renata.traveleasy.dto.UserResponseDTO;
import com.renata.traveleasy.service.JwtService;
import com.renata.traveleasy.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    // RF001.01 - Endpoint to register a new user
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerUser(@RequestBody UserDTO userDTO) {
        UserResponseDTO registeredUser = userService.registerUser(userDTO);
        System.out.println("Requisição recebida com sucesso. Conteúdo: " + userDTO);
        return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
    }

    @PostMapping("/register-form")
    public String registerUserFromForm(UserDTO userDTO, RedirectAttributes redirectAttributes) {
        try {
            userService.registerUser(userDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Registo concluído com sucesso! Por favor, faça o login.");
            return "redirect:/login";
        } catch (IllegalStateException e) {
            // If the email already exists, return to the registration page with an error message.
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/register";
        }
    }

    // RF001.02 & RF001.03 - Endpoint to log in a user
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {
        return userService.authenticate(loginRequest.getEmail(), loginRequest.getPassword())
                .map(user -> {
                    // If login is successful, generate a token for the user
                    String token = jwtService.generateToken(user.getEmail());
                    // Return the token in the response
                    return ResponseEntity.ok(Map.of("token", token));
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials")));
    }
}