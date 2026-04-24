package com.gymxxx.gymxxx.config;

import com.gymxxx.gymxxx.enums.MembershipStatus;
import com.gymxxx.gymxxx.enums.Role;
import com.gymxxx.gymxxx.model.ClassType;
import com.gymxxx.gymxxx.model.MembershipPlan;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.ClassTypeRepository;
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
            ClassTypeRepository classTypeRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            seedAdmin(userRepository, passwordEncoder);
            seedReceptionist(userRepository, passwordEncoder);
            seedSampleMember(userRepository, passwordEncoder);
            seedInstructor(userRepository, passwordEncoder);
            seedPlans(membershipPlanRepository);
            seedClassTypes(classTypeRepository);
            seedInstructorSpecialties(userRepository, classTypeRepository);
        };
    }

    private void seedAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        if (userRepository.existsByEmailIgnoreCase("admin@gymxxx.com")) {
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
    }

    private void seedReceptionist(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        if (userRepository.existsByEmailIgnoreCase("recepcion@gymxxx.com")) {
            return;
        }

        User receptionist = new User();
        receptionist.setNombre("Recepcion");
        receptionist.setApellido("Gymxxx");
        receptionist.setDocumento("RECEP-001");
        receptionist.setEmail("recepcion@gymxxx.com");
        receptionist.setTelefono("3000000001");
        receptionist.setFechaNacimiento(LocalDate.of(1995, 2, 2));
        receptionist.setContactoEmergencia("Soporte Gymxxx");
        receptionist.setPassword(passwordEncoder.encode("Recepcion123*"));
        receptionist.setRol(Role.RECEPCION);

        userRepository.save(receptionist);
    }

    private void seedSampleMember(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        if (userRepository.existsByEmailIgnoreCase("miembro@gymxxx.com")) {
            return;
        }

        User member = new User();
        member.setNombre("Miembro");
        member.setApellido("Demo");
        member.setDocumento("MIEM-001");
        member.setEmail("miembro@gymxxx.com");
        member.setTelefono("3000000002");
        member.setFechaNacimiento(LocalDate.of(2000, 3, 3));
        member.setContactoEmergencia("Contacto Demo");
        member.setPassword(passwordEncoder.encode("Miembro123*"));
        member.setRol(Role.MIEMBRO);
        member.setEstadoMembresia(MembershipStatus.PENDIENTE);

        userRepository.save(member);
    }

    private void seedInstructor(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        if (userRepository.existsByEmailIgnoreCase("instructor@gymxxx.com")) {
            return;
        }

        User instructor = new User();
        instructor.setNombre("Instructor");
        instructor.setApellido("Demo");
        instructor.setDocumento("INST-001");
        instructor.setEmail("instructor@gymxxx.com");
        instructor.setTelefono("3000000003");
        instructor.setFechaNacimiento(LocalDate.of(1992, 4, 4));
        instructor.setContactoEmergencia("Coordinacion Gymxxx");
        instructor.setPassword(passwordEncoder.encode("Instructor123*"));
        instructor.setRol(Role.INSTRUCTOR);

        userRepository.save(instructor);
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

    private void seedClassTypes(ClassTypeRepository classTypeRepository) {
        if (!classTypeRepository.findAllByOrderByNombreAsc().isEmpty()) {
            return;
        }

        classTypeRepository.save(createClassType("CrossFit", "Entrenamiento funcional de alta intensidad.", 50, 18, true));
        classTypeRepository.save(createClassType("Spinning", "Clase cardiovascular en bicicleta fija.", 45, 20, true));
        classTypeRepository.save(createClassType("Yoga", "Clase de movilidad, respiracion y equilibrio.", 60, 25, true));
        classTypeRepository.save(createClassType("Zumba", "Clase aerobica con enfoque ritmico.", 55, 30, false));
    }

    private void seedInstructorSpecialties(UserRepository userRepository, ClassTypeRepository classTypeRepository) {
        User instructor = userRepository.findByEmailAndRol("instructor@gymxxx.com", Role.INSTRUCTOR).orElse(null);
        if (instructor == null || !instructor.getEspecialidades().isEmpty()) {
            return;
        }

        instructor.getEspecialidades().addAll(classTypeRepository.findAllByOrderByNombreAsc());
        userRepository.save(instructor);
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

    private ClassType createClassType(
            String nombre,
            String descripcion,
            int duracionMinutos,
            int capacidadMaxima,
            boolean requiereReserva
    ) {
        ClassType classType = new ClassType();
        classType.setNombre(nombre);
        classType.setDescripcion(descripcion);
        classType.setDuracionMinutos(duracionMinutos);
        classType.setCapacidadMaxima(capacidadMaxima);
        classType.setRequiereReserva(requiereReserva);
        classType.setActivo(true);
        return classType;
    }
}
