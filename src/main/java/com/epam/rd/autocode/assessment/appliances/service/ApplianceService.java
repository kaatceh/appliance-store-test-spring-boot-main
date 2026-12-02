package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ApplianceService {
    List<Appliance> findAll();
    List<Appliance> findAllSorted(String sortField, String sortDir);
    List<Appliance> searchAndSort(String keyword, String sortField, String sortDir);
    Page<Appliance> findPaginated(String keyword, String sortField, String sortDir, int page, int size);
    Appliance findById(Long id);
    Appliance save(Appliance appliance);
    void deleteById(Long id);
}