package com.gymxxx.gymxxx.repository;

import com.gymxxx.gymxxx.model.MembershipPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {

    List<MembershipPlan> findAllByActivoTrueOrderByPrecioAsc();
}
