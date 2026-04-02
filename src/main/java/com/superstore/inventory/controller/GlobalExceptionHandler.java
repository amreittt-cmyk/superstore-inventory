package com.superstore.inventory.controller;

import com.superstore.inventory.dto.ApiMessageResponse;
import com.superstore.inventory.exception.DuplicateResourceException;
import com.superstore.inventory.exception.InsufficientStockException;
import com.superstore.inventory.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
            .collect(Collectors.toMap(
                FieldError::getField,
                fieldError -> fieldError.getDefaultMessage() == null ? "Invalid value" : fieldError.getDefaultMessage(),
                (existing, replacement) -> existing,
                LinkedHashMap::new
            ));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler({ResourceNotFoundException.class, InsufficientStockException.class, DuplicateResourceException.class,
        ConstraintViolationException.class, BadCredentialsException.class})
    public Object handleBusinessExceptions(RuntimeException ex, HttpServletRequest request) {
        boolean apiRequest = request.getRequestURI().startsWith("/api") || request.getRequestURI().startsWith("/auth");
        HttpStatus status = ex instanceof ResourceNotFoundException ? HttpStatus.NOT_FOUND
            : ex instanceof InsufficientStockException ? HttpStatus.BAD_REQUEST
            : ex instanceof BadCredentialsException ? HttpStatus.UNAUTHORIZED
            : HttpStatus.BAD_REQUEST;

        if (apiRequest) {
            return ResponseEntity.status(status).body(Map.of("error", ex.getMessage()));
        }

        ModelAndView mav = new ModelAndView("error");
        mav.addObject("status", status.value());
        mav.addObject("error", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(Exception.class)
    public Object handleGenericException(Exception ex, HttpServletRequest request) {
        boolean apiRequest = request.getRequestURI().startsWith("/api") || request.getRequestURI().startsWith("/auth");
        if (apiRequest) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiMessageResponse("An unexpected error occurred"));
        }
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("status", 500);
        mav.addObject("error", "An unexpected error occurred");
        return mav;
    }
}
