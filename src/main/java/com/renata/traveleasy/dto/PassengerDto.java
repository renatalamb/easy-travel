package com.renata.traveleasy.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PassengerDto {
    @NotBlank(message = "O nome próprio não pode estar em branco.")
    private String firstName;

    @NotBlank(message = "O apelido não pode estar em branco.")
    private String lastName;

    @NotBlank(message = "O email não pode estar em branco.")
    @Email(message = "Por favor, insira um email válido.")
    private String email;

    @NotBlank(message = "O número do documento não pode estar em branco.")
    @Size(min = 6, max = 15, message = "O número do documento deve ter entre 6 e 15 caracteres.")
    private String documentNumber;

    @NotBlank(message = "A nacionalidade é obrigatória.")
    @Size(min = 2, max = 2, message = "A nacionalidade deve ser um código de 2 letras (ex: PT).")
    private String nationality;

    @NotBlank(message = "A data de nascimento é obrigatória.")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use o formato AAAA-MM-DD.")
    private String dateOfBirth;

    @NotBlank(message = "O género é obrigatório.")
    private String gender;

    @NotBlank(message = "A data de validade do documento é obrigatória.")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Use o formato AAAA-MM-DD.")
    private String documentExpiryDate;
}