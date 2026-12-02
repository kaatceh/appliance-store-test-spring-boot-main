package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplianceRepository extends JpaRepository<Appliance, Long> {

    @Query("SELECT a FROM Appliance a LEFT JOIN a.manufacturer m " +
           "WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(a.model) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR (m IS NOT NULL AND LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Appliance> search(@Param("keyword") String keyword, Sort sort);

    @Query(value = "SELECT a FROM Appliance a LEFT JOIN a.manufacturer m " +
                   "WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
                   "OR LOWER(a.model) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
                   "OR (m IS NOT NULL AND LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')))",
           countQuery = "SELECT COUNT(a) FROM Appliance a LEFT JOIN a.manufacturer m " +
                        "WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
                        "OR LOWER(a.model) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
                        "OR (m IS NOT NULL AND LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Appliance> search(@Param("keyword") String keyword, Pageable pageable);
}