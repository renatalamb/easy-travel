package com.renata.traveleasy.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {

        @NotBlank(message = "Email não pode ser em branco.")
        @Email(message = "Email precisa ser válido.")
        private String email;

        @NotBlank(message = "Senha não pode estar em branco.")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres.")
        private String password;

        @NotBlank(message = "Nome não pode estar em branco.")
        private String fullName;
}