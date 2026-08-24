package com.gymslot.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.io.PrintWriter;
import java.io.StringWriter;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private String getStackTrace(Throwable ex) {
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    @ExceptionHandler(RuntimeException.class)
    public String handleRuntimeException(RuntimeException ex, Model model) {
        log.error("Runtime exception caught: ", ex);
        model.addAttribute("errorType", ex.getClass().getName());
        model.addAttribute("errorMessage", ex.getMessage() != null ? ex.getMessage() : "Null or no message");
        model.addAttribute("errorTrace", getStackTrace(ex));
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model) {
        log.error("Unhandled exception caught: ", ex);
        model.addAttribute("errorType", ex.getClass().getName());
        model.addAttribute("errorMessage", ex.getMessage() != null ? ex.getMessage() : "Null or no message");
        model.addAttribute("errorTrace", getStackTrace(ex));
        return "error";
    }
}
