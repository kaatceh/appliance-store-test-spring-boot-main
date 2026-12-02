package com.epam.rd.autocode.assessment.appliances.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingServices {

    @Around("@annotation(com.epam.rd.autocode.assessment.appliances.aspect.Loggable)")
    public Object logServiceMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();
        log.info("Executing {} with arguments: {}", methodName, Arrays.toString(args));
        try {
            Object result = joinPoint.proceed();
            log.info("Completed {} with result: {}", methodName, result);
            return result;
        } catch (Throwable ex) {
            log.error("Exception in {}: {}", methodName, ex.getMessage());
            throw ex;
        }
    }
}