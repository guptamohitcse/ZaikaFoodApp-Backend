package com.foodapp.admin.repository;

import com.foodapp.admin.entity.CookSalary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CookSalaryRepository extends JpaRepository<CookSalary, Long> {
    List<CookSalary> findAllByOrderBySalaryMonthDescIdDesc();
    List<CookSalary> findByCookIdOrderBySalaryMonthDescIdDesc(Long cookId);
}
