package com.gymxxx.gymxxx.config;

import com.gymxxx.gymxxx.enums.Role;
import com.gymxxx.gymxxx.model.MembershipPlan;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.MembershipPlanRepository;
import com.gymxxx.gymxxx.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedData(
            UserRepository userRepository,
            MembershipPlanRepository membershipPlanRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.existsByEmailIgnoreCase("admin@gymxxx.com")) {
                seedPlans(membershipPlanRepository);
                return;
            }

            User admin = new User();
            admin.setNombre("Admin");
            admin.setApellido("Gymxxx");
            admin.setDocumento("ADMIN-001");
            admin.setEmail("admin@gymxxx.com");
            admin.setTelefono("3000000000");
            admin.setFechaNacimiento(LocalDate.of(1990, 1, 1));
            admin.setContactoEmergencia("Soporte Gymxxx");
            admin.setPassword(passwordEncoder.encode("Admin123*"));
            admin.setRol(Role.ADMIN);

            userRepository.save(admin);
            seedPlans(membershipPlanRepository);
        };
    }

    private void seedPlans(MembershipPlanRepository membershipPlanRepository) {
        if (!membershipPlanRepository.findAllByActivoTrueOrderByPrecioAsc().isEmpty()) {
            return;
        }

        membershipPlanRepository.save(createPlan(
                "Plan Basico",
                "Acceso al gimnasio, evaluacion inicial y hasta 4 clases grupales.",
                30,
                new BigDecimal("59.90"),
                4,
                false
        ));

        membershipPlanRepository.save(createPlan(
                "Plan Plus",
                "Acceso completo, 12 clases grupales y casillero incluido.",
                30,
                new BigDecimal("89.90"),
                12,
                true
        ));

        membershipPlanRepository.save(createPlan(
                "Plan Elite",
                "Acceso completo con clases grupales ilimitadas y casillero incluido.",
                30,
                new BigDecimal("129.90"),
                null,
                true
        ));
    }

    private MembershipPlan createPlan(
            String nombre,
            String descripcion,
            int duracionDias,
            BigDecimal precio,
            Integer maxClasesGrupales,
            boolean incluyeCasillero
    ) {
        MembershipPlan plan = new MembershipPlan();
        plan.setNombre(nombre);
        plan.setDescripcion(descripcion);
        plan.setDuracionDias(duracionDias);
        plan.setPrecio(precio);
        plan.setMaxClasesGrupales(maxClasesGrupales);
        plan.setIncluyeCasillero(incluyeCasillero);
        plan.setActivo(true);
        return plan;
    }
}
