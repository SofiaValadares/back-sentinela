package br.com.canide.sentinela.config.exceptionhandler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final String PARAM_TIME = "time";
    private static final String PARAM_ERROR = "error";
    private static final String PARAM_MESSAGE_KEY = "messageKey";
    private static final String PARAM_MESSAGE = "message";

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String messageKey = error.getDefaultMessage();
            String errorMessage = messageSource.getMessage(messageKey, null, messageKey, Locale.getDefault());
            errors.put(fieldName, errorMessage);
        });
        logger.error("Validation errors: {}", errors);
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        Map<String, String> error = new HashMap<>();
        error.put(PARAM_TIME, new Date().toString());
        error.put(PARAM_ERROR, "Resource not found.");
        error.put(PARAM_MESSAGE_KEY, ex.getMessageKey());
        error.put(PARAM_MESSAGE, ex.getMessage());
        logger.error("Resource not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(ResourceFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceFoundException(ResourceFoundException ex) {
        Map<String, String> error = new HashMap<>();
        error.put(PARAM_TIME, new Date().toString());
        error.put(PARAM_ERROR, "Resource found.");
        error.put(PARAM_MESSAGE_KEY, ex.getMessageKey());
        error.put(PARAM_MESSAGE, ex.getMessage());
        logger.error("Resource found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FOUND).body(error);
    }

    @ExceptionHandler(ResourceBadRequestException.class)
    public ResponseEntity<Map<String, String>> handleResourceBadRequestException(ResourceBadRequestException ex) {
        Map<String, String> error = new HashMap<>();
        error.put(PARAM_TIME, new Date().toString());
        error.put(PARAM_ERROR, "Bad request");
        error.put(PARAM_MESSAGE_KEY, ex.getMessageKey());
        error.put(PARAM_MESSAGE, ex.getMessage());
        logger.error("Bad request: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex) {
        Map<String, String> error = new HashMap<>();
        error.put(PARAM_TIME, new Date().toString());
        error.put(PARAM_ERROR, "An unexpected error occurred.");
        error.put(PARAM_MESSAGE_KEY, "erro.general.exception");
        error.put(PARAM_MESSAGE, ex.getMessage());
        logger.error("General exception: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }



    private String convertMapToJson(Map<String, String> map) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.writeValueAsString(map);
    }
}
