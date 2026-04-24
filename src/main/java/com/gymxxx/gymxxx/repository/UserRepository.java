package com.gymxxx.gymxxx.repository;

import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailAndRol(String email, Role rol);

    Optional<User> findByEmailAndRolAndActivoTrue(String email, Role rol);

    Optional<User> findByIdAndRol(Long id, Role rol);

    Optional<User> findByDocumentoAndRol(String documento, Role rol);

    List<User> findAllByRolOrderByNombreAscApellidoAsc(Role rol);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByDocumento(String documento);
}
