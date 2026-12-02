package com.epam.rd.autocode.assessment.appliances;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FlywayMigrationIntegrationTest {

    @Autowired
    private Flyway flyway;

    @Autowired
    private ManufacturerRepository manufacturerRepository;

    @Autowired
    private ApplianceRepository applianceRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void shouldApplyFlywayMigrationsAndPopulateInitialData() {
        assertNotNull(flyway);
        assertFalse(flyway.info().applied().length == 0, "Flyway migrations should be applied");

        assertFalse(manufacturerRepository.findAll().isEmpty(), "Manufacturers should be populated");
        assertFalse(applianceRepository.findAll().isEmpty(), "Appliances should be populated");
        assertFalse(clientRepository.findAll().isEmpty(), "Clients should be populated");
        assertFalse(employeeRepository.findAll().isEmpty(), "Employees should be populated");
    }
}