package com.epam.rd.autocode.assessment.appliances;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ManufacturerServiceImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ManufacturerServiceImplTest {

    @Mock
    private ManufacturerRepository manufacturerRepository;

    @InjectMocks
    private ManufacturerServiceImpl manufacturerService;

    @Test
    void shouldFindAllManufacturers() {
        List<Manufacturer> manufacturers = List.of(new Manufacturer(), new Manufacturer());
        when(manufacturerRepository.findAll()).thenReturn(manufacturers);

        List<Manufacturer> result = manufacturerService.findAll();

        assertEquals(2, result.size());
        verify(manufacturerRepository).findAll();
    }

    @Test
    void shouldFindManufacturerById() {
        Manufacturer manufacturer = new Manufacturer();
        manufacturer.setId(1L);
        when(manufacturerRepository.findById(1L)).thenReturn(Optional.of(manufacturer));

        Manufacturer result = manufacturerService.findById(1L);

        assertEquals(1L, result.getId());
        verify(manufacturerRepository).findById(1L);
    }

    @Test
    void shouldThrowWhenManufacturerNotFoundById() {
        when(manufacturerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> manufacturerService.findById(99L));
        verify(manufacturerRepository).findById(99L);
    }

    @Test
    void shouldSaveManufacturer() {
        Manufacturer manufacturer = new Manufacturer();
        when(manufacturerRepository.save(manufacturer)).thenReturn(manufacturer);

        Manufacturer result = manufacturerService.save(manufacturer);

        assertEquals(manufacturer, result);
        verify(manufacturerRepository).save(manufacturer);
    }

    @Test
    void shouldDeleteManufacturerById() {
        manufacturerService.deleteById(1L);

        verify(manufacturerRepository).deleteById(1L);
    }
}