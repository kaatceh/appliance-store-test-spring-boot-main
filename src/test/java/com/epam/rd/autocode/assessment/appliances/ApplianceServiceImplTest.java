package com.epam.rd.autocode.assessment.appliances;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ApplianceServiceImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class ApplianceServiceImplTest {

    @Mock
    private ApplianceRepository applianceRepository;

    @InjectMocks
    private ApplianceServiceImpl applianceService;

    @Test
    void shouldFindAllAppliances() {
        List<Appliance> list = List.of(new Appliance());
        when(applianceRepository.findAll()).thenReturn(list);

        assertEquals(1, applianceService.findAll().size());
        verify(applianceRepository).findAll();
    }

    @Test
    void shouldFindAllSortedAscAndDescAndDefaultField() {
        when(applianceRepository.findAll(any(Sort.class))).thenReturn(List.of());

        applianceService.findAllSorted("price", "desc");
        applianceService.findAllSorted("name", "asc");
        applianceService.findAllSorted("model", null);
        applianceService.findAllSorted("power", "ASC");
        applianceService.findAllSorted("unknown", "asc");
        applianceService.findAllSorted(null, "desc");

        verify(applianceRepository, org.mockito.Mockito.times(6)).findAll(any(Sort.class));
    }

    @Test
    void shouldSearchAndSortWithBlankAndNonBlankKeyword() {
        when(applianceRepository.findAll(any(Sort.class))).thenReturn(List.of(new Appliance()));
        when(applianceRepository.search(eq("Bosch"), any(Sort.class))).thenReturn(List.of(new Appliance()));

        assertEquals(1, applianceService.searchAndSort(null, "name", "asc").size());
        assertEquals(1, applianceService.searchAndSort("   ", "name", "asc").size());
        assertEquals(1, applianceService.searchAndSort("  Bosch  ", "price", "desc").size());

        verify(applianceRepository, org.mockito.Mockito.times(2)).findAll(any(Sort.class));
        verify(applianceRepository).search(eq("Bosch"), any(Sort.class));
    }

    @Test
    void shouldFindPaginatedWithBlankAndNonBlankKeywordAndClampNegativePageSize() {
        Page<Appliance> page = new PageImpl<>(List.of(new Appliance()));
        when(applianceRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(applianceRepository.search(eq("LG"), any(Pageable.class))).thenReturn(page);

        assertEquals(1, applianceService.findPaginated("", "name", "asc", -2, 0).getContent().size());
        assertEquals(1, applianceService.findPaginated("  LG  ", "power", "desc", 1, 5).getContent().size());

        verify(applianceRepository).findAll(any(Pageable.class));
        verify(applianceRepository).search(eq("LG"), any(Pageable.class));
    }

    @Test
    void shouldFindPaginatedWithNullKeyword() {
        Page<Appliance> page = new PageImpl<>(List.of(new Appliance()));
        when(applianceRepository.findAll(any(Pageable.class))).thenReturn(page);

        assertEquals(1, applianceService.findPaginated(null, "name", "asc", 0, 5).getContent().size());
        verify(applianceRepository).findAll(any(Pageable.class));
    }

    @Test
    void shouldFindByIdOrThrow() {
        Appliance appliance = new Appliance();
        appliance.setId(5L);
        when(applianceRepository.findById(5L)).thenReturn(Optional.of(appliance));
        when(applianceRepository.findById(404L)).thenReturn(Optional.empty());

        assertEquals(5L, applianceService.findById(5L).getId());
        assertThrows(IllegalArgumentException.class, () -> applianceService.findById(404L));
    }

    @Test
    void shouldSaveAndDeleteAppliance() {
        Appliance appliance = new Appliance();
        when(applianceRepository.save(appliance)).thenReturn(appliance);

        assertEquals(appliance, applianceService.save(appliance));
        verify(applianceRepository).save(appliance);

        applianceService.deleteById(3L);
        verify(applianceRepository).deleteById(3L);
    }
}