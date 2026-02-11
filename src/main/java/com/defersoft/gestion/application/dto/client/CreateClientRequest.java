package com.defersoft.gestion.application.dto.client;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.defersoft.gestion.infrastructure.config.CreateClientRequestDeserializer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonDeserialize(using = CreateClientRequestDeserializer.class)
public class CreateClientRequest {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    @NotNull
    private Long brokerId;

    @Valid
    @NotNull
    private ClientRequest clientData;
}
