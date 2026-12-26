package com.maximiliano.sistema_agropecuario.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CrearUsuarioRequest(@NotNull @Valid RegistroRequest datos, @NotNull RolUsuario rol) { }
