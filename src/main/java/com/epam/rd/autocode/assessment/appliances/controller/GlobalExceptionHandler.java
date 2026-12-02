package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.exception.ExceptionDetails.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.ExceptionDetails.InvalidRequestException;
import com.epam.rd.autocode.assessment.appliances.exception.ExceptionDetails.OperationNotAllowedException;
import com.epam.rd.autocode.assessment.appliances.exception.ExceptionDetails.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        log.warn("Access denied: {}", ex.getMessage());
        model.addAttribute("status", HttpStatus.FORBIDDEN.value());
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
        log.warn("Resource not found: {}", ex.getMessage());
        model.addAttribute("status", HttpStatus.NOT_FOUND.value());
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    @ExceptionHandler({InvalidRequestException.class, MethodArgumentNotValidException.class, BindException.class})
    public String handleBadRequest(Exception ex, Model model) {
        log.warn("Bad request: {}", ex.getMessage());
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public String handleDuplicateResource(DuplicateResourceException ex, Model model) {
        log.warn("Duplicate resource: {}", ex.getMessage());
        model.addAttribute("status", HttpStatus.CONFLICT.value());
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(OperationNotAllowedException.class)
    public String handleOperationNotAllowed(OperationNotAllowedException ex, Model model) {
        log.warn("Operation not allowed: {}", ex.getMessage());
        model.addAttribute("status", HttpStatus.UNPROCESSABLE_ENTITY.value());
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(ResponseStatusException.class)
    public String handleResponseStatus(ResponseStatusException ex, Model model) {
        int statusCode = ex.getStatusCode().value();
        log.warn("Response status exception ({}): {}", statusCode, ex.getReason());
        model.addAttribute("status", statusCode);
        model.addAttribute("message", ex.getReason());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception ex, Model model) {
        log.error("Unhandled exception occurred: {}", ex.getMessage(), ex);
        model.addAttribute("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("message", ex.getMessage());
        return "error";
    }
}