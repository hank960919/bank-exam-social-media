package bank_exam.demo.config;

import bank_exam.demo.constants.ReplyMessage;
import bank_exam.demo.res.BasicRes;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BasicRes<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ResponseEntity
                .badRequest()
                .body(new BasicRes<>(ReplyMessage.BAD_REQUEST, msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BasicRes<Void>> handleGeneral(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity
                .internalServerError()
                .body(new BasicRes<>(ReplyMessage.SERVER_ERROR, ReplyMessage.SERVER_ERROR_MSG));
    }
}
