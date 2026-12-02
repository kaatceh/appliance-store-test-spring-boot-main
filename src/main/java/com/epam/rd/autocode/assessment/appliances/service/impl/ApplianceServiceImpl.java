package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository applianceRepository;

    @Override
    @Loggable
    public List<Appliance> findAll() {
        return applianceRepository.findAll();
    }

    @Override
    @Loggable
    public List<Appliance> findAllSorted(String sortField, String sortDir) {
        return applianceRepository.findAll(buildSort(sortField, sortDir));
    }

    @Override
    @Loggable
    public List<Appliance> searchAndSort(String keyword, String sortField, String sortDir) {
        Sort sort = buildSort(sortField, sortDir);
        if (keyword == null || keyword.trim().isEmpty()) {
            return applianceRepository.findAll(sort);
        }
        return applianceRepository.search(keyword.trim(), sort);
    }

    @Override
    @Loggable
    public Page<Appliance> findPaginated(String keyword, String sortField, String sortDir, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);
        Pageable pageable = PageRequest.of(safePage, safeSize, buildSort(sortField, sortDir));

        if (keyword == null || keyword.trim().isEmpty()) {
            return applianceRepository.findAll(pageable);
        }
        return applianceRepository.search(keyword.trim(), pageable);
    }

    @Override
    @Loggable
    public Appliance findById(Long id) {
        return applianceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appliance not found with id: " + id));
    }

    @Override
    @Transactional
    @Loggable
    public Appliance save(Appliance appliance) {
        return applianceRepository.save(appliance);
    }

    @Override
    @Transactional
    @Loggable
    public void deleteById(Long id) {
        applianceRepository.deleteById(id);
    }

    private Sort buildSort(String sortField, String sortDir) {
        String field = switch (sortField == null ? "" : sortField) {
            case "name", "model", "price", "power" -> sortField;
            default -> "id";
        };
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direction, field);
    }
}