package com.gymxxx.gymxxx.repository;

import com.gymxxx.gymxxx.enums.MembershipStatus;
import com.gymxxx.gymxxx.model.Membership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    List<Membership> findByMiembroIdOrderByFechaInicioDesc(Long miembroId);

    List<Membership> findByMiembroIdAndEstadoOrderByFechaFinDesc(Long miembroId, MembershipStatus estado);

    Optional<Membership> findFirstByMiembroIdOrderByFechaFinDesc(Long miembroId);
}
