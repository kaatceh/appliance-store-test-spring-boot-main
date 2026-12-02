package com.epam.rd.autocode.assessment.appliances;

import com.epam.rd.autocode.assessment.appliances.aspect.LoggingServices;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoggingAndApplicationTest {

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private Signature signature;

    @Test
    void shouldLogAndReturnResultWhenProceedSucceeds() throws Throwable {
        LoggingServices aspect = new LoggingServices();
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("ApplianceServiceImpl.findAll()");
        when(joinPoint.getArgs()).thenReturn(new Object[]{"arg1"});
        when(joinPoint.proceed()).thenReturn("ok");

        Object result = aspect.logServiceMethod(joinPoint);

        assertEquals("ok", result);
        verify(joinPoint).proceed();
    }

    @Test
    void shouldLogAndRethrowWhenProceedThrows() throws Throwable {
        LoggingServices aspect = new LoggingServices();
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("OrderServiceImpl.save(..)");
        when(joinPoint.getArgs()).thenReturn(new Object[0]);
        RuntimeException boom = new RuntimeException("DB error");
        when(joinPoint.proceed()).thenThrow(boom);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> aspect.logServiceMethod(joinPoint));

        assertEquals("DB error", thrown.getMessage());
    }

    @Test
    void shouldRunMainMethod() {
        String[] args = {"--spring.main.web-application-type=none"};
        try (MockedStatic<SpringApplication> mocked = mockStatic(SpringApplication.class)) {
            ApplianceStoreSpringApplication.main(args);
            mocked.verify(() -> SpringApplication.run(ApplianceStoreSpringApplication.class, args));
        }
    }
}