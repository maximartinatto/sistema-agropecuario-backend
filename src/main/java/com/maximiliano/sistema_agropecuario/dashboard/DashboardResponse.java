package com.maximiliano.sistema_agropecuario.dashboard;

import java.time.*;
import java.util.*;

public record DashboardResponse(
        Instant generadoEn, Resumen resumen,
        Map<String, Long> porEstado, Map<String, Long> porEspecie, Map<String, Long> porSexo,
        Map<String, Long> porTipoSanitario, Map<String, Long> porResultadoReproductivo,
        Map<String, Long> empleadosPorRol, Map<String, Long> insumosPorTipo,
        List<ActividadMes> actividad, List<Ocupacion> ocupacion, List<Alerta> alertas
) {
    public record Resumen(long totalAnimales, long animalesActivos, long bovinos, long equinos,
            long totalPotreros, double superficieHa, long capacidadTotal, double pesoPromedio,
            long empleadosActivos, long insumosActivos, long registrosSanitarios, long registrosReproductivos,
            long dosisVencidas, long dosisProximas, long partosProximos, Long usuariosPendientes) { }
    public record ActividadMes(String mes, long sanidad, long reproduccion, long altas) { }
    public record Ocupacion(Long id, String nombre, Double superficieHa, Integer capacidad, long animales) { }
    public record Alerta(String tipo, Long registroId, String animal, LocalDate fecha, String detalle) { }
}
