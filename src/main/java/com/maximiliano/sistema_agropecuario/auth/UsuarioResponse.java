package com.maximiliano.sistema_agropecuario.auth;

public record UsuarioResponse(Long id, String nombre, String apellido, String email,
                              RolUsuario rol, boolean activo, Long empleadoId) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getEmpleado().getNombre(), u.getEmpleado().getApellido(),
                u.getEmail(), u.getRol(), u.isActivo(), u.getEmpleado().getId());
    }
}
