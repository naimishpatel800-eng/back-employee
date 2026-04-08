        package com.example.demo.exception;


        import org.springframework.http.HttpStatus;
        import org.springframework.http.ResponseEntity;
        import org.springframework.web.bind.annotation.ControllerAdvice;
        import org.springframework.web.bind.annotation.ExceptionHandler;

        @ControllerAdvice
        public class GlobalExceptionHandler  {

            @ExceptionHandler(ServiceException.class)
            public ResponseEntity<ErrorResponse> handleServiceException(ServiceException ex) {
                ErrorResponse error = new ErrorResponse(
                        ex.getTimestamp(),
                        ex.getCode(),
                        ex.getMessage()
                );
                return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
            }
        }
