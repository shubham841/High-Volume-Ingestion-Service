package com.shubham.ingestionapi.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {



    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(
            IllegalArgumentException ex) {

        return ResponseEntity
                .badRequest()
                .body("Invalid input");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneric(
            Exception ex) {

        return ResponseEntity
                .status(500)
                .body("Unexpected error occurred");
    }


    @ExceptionHandler(FileProcessingException.class)
    public ResponseEntity<String> handleFileProcessing(
            FileProcessingException ex) {

        return ResponseEntity
                .status(500)
                .body("Error processing file: " + ex.getMessage());
    }







}
