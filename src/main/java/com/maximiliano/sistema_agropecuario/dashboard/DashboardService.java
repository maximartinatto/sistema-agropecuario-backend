package com.maximiliano.sistema_agropecuario.dashboard;

import com.maximiliano.sistema_agropecuario.auth.UsuarioRepository;
import com.maximiliano.sistema_agropecuario.ganaderia.entity.*;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional(readOnly = true)
public class DashboardService {
    private final EntityManager em;
    private final UsuarioRepository usuarios;
    // Una dosis deja de estar pendiente cuando hay una aplicación posterior del mismo insumo.
    private static final String DOSIS = " from RegistroSanitario r where r.animal.estado = 'ACTIVO' and r.proximaDosis is not null "
            + "and not exists (select s.id from RegistroSanitario s where s.animal = r.animal and s.insumo = r.insumo "
            + "and s.fecha >= r.proximaDosis and s.id <> r.id) ";

    public DashboardResponse obtener(boolean administrador) {
        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusDays(30);
        var estados = grupos("select a.estado, count(a) from Animal a group by a.estado");
        var especies = grupos("select a.raza.especie, count(a) from Animal a where a.estado = 'ACTIVO' group by a.raza.especie");
        var sexo = grupos("select a.sexo, count(a) from Animal a where a.estado = 'ACTIVO' group by a.sexo");
        var roles = grupos("select e.rol, count(e) from Empleado e where e.activo = true group by e.rol");
        var insumos = grupos("select i.tipo, count(i) from Insumo i where i.activo = true group by i.tipo");
        var tipos = grupos("select r.tipoSanitario, count(r) from RegistroSanitario r group by r.tipoSanitario");
        var resultados = grupos("select r.resultado, count(r) from RegistroReproductivo r group by r.resultado");

        List<DashboardResponse.Ocupacion> ocupacion = em.createQuery(
                "select p.id, p.nombre, p.superficieHa, p.capacidad, count(a) from Potrero p "
                + "left join Animal a on a.potrero = p and a.estado = 'ACTIVO' "
                + "group by p.id, p.nombre, p.superficieHa, p.capacidad order by p.nombre", Object[].class)
                .getResultList().stream().map(r -> new DashboardResponse.Ocupacion((Long) r[0], (String) r[1],
                        (Double) r[2], (Integer) r[3], ((Number) r[4]).longValue())).toList();

        long vencidas = em.createQuery("select count(r)" + DOSIS + "and r.proximaDosis < :hoy", Long.class)
                .setParameter("hoy", hoy).getSingleResult();
        long proximas = em.createQuery("select count(r)" + DOSIS + "and r.proximaDosis between :hoy and :limite", Long.class)
                .setParameter("hoy", hoy).setParameter("limite", limite).getSingleResult();
        String partos = " from RegistroReproductivo r where r.madre.estado = 'ACTIVO' and r.resultado = 'PRENIADA' "
                + "and r.fechaPartoEstimada between :hoy and :limite";
        long partosProximos = em.createQuery("select count(r)" + partos, Long.class)
                .setParameter("hoy", hoy).setParameter("limite", limite).getSingleResult();

        List<DashboardResponse.Alerta> alertas = new ArrayList<>();
        em.createQuery("select r" + DOSIS + "and r.proximaDosis <= :limite order by r.proximaDosis", RegistroSanitario.class)
                .setParameter("limite", limite).setMaxResults(8).getResultList().forEach(r -> alertas.add(
                        new DashboardResponse.Alerta(r.getProximaDosis().isBefore(hoy) ? "VENCIDA" : "DOSIS", r.getId(),
                                r.getAnimal().getIdentificador(), r.getProximaDosis(), r.getInsumo().getNombre())));
        em.createQuery("select r" + partos + " order by r.fechaPartoEstimada", RegistroReproductivo.class)
                .setParameter("hoy", hoy).setParameter("limite", limite).setMaxResults(8).getResultList().forEach(r -> alertas.add(
                        new DashboardResponse.Alerta("PARTO", r.getId(), r.getMadre().getIdentificador(), r.getFechaPartoEstimada(), "Parto estimado")));
        alertas.sort(Comparator.comparing(DashboardResponse.Alerta::fecha));

        List<DashboardResponse.ActividadMes> actividad = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth mes = YearMonth.from(hoy).minusMonths(i);
            LocalDate desde = mes.atDay(1), hasta = mes.plusMonths(1).atDay(1);
            actividad.add(new DashboardResponse.ActividadMes(mes.toString(),
                    contarEntre("RegistroSanitario", "fecha", desde, hasta),
                    contarEntre("RegistroReproductivo", "fechaServicio", desde, hasta),
                    em.createQuery("select count(a) from Animal a where a.fechaCreacion >= :desde and a.fechaCreacion < :hasta", Long.class)
                            .setParameter("desde", desde.atStartOfDay()).setParameter("hasta", hasta.atStartOfDay()).getSingleResult()));
        }
        var resumen = new DashboardResponse.Resumen(sumar(estados), estados.getOrDefault("ACTIVO", 0L),
                especies.getOrDefault("BOVINO", 0L), especies.getOrDefault("EQUINO", 0L), ocupacion.size(),
                ocupacion.stream().mapToDouble(p -> p.superficieHa() == null ? 0 : p.superficieHa()).sum(),
                ocupacion.stream().mapToLong(p -> p.capacidad() == null ? 0 : p.capacidad()).sum(),
                em.createQuery("select coalesce(avg(a.peso), 0.0) from Animal a where a.estado = 'ACTIVO'", Double.class).getSingleResult(),
                sumar(roles), sumar(insumos), sumar(tipos), sumar(resultados), vencidas, proximas, partosProximos,
                administrador ? usuarios.countByActivoFalse() : null);
        return new DashboardResponse(Instant.now(), resumen, estados, especies, sexo, tipos, resultados, roles, insumos, actividad, ocupacion, alertas);
    }
    private Map<String, Long> grupos(String jpql) {
        Map<String, Long> result = new LinkedHashMap<>();
        em.createQuery(jpql, Object[].class).getResultList().forEach(r -> result.put(r[0] == null ? "SIN_DATO" : r[0].toString(), ((Number) r[1]).longValue()));
        return result;
    }
    private long sumar(Map<String, Long> grupos) { return grupos.values().stream().mapToLong(Long::longValue).sum(); }
    private long contarEntre(String entidad, String campo, LocalDate desde, LocalDate hasta) {
        return em.createQuery("select count(r) from " + entidad + " r where r." + campo + " >= :desde and r." + campo + " < :hasta", Long.class)
                .setParameter("desde", desde).setParameter("hasta", hasta).getSingleResult();
    }
}
