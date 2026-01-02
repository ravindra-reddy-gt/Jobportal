package com.sarthakab.jobportal;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Custom Error Controller
 * Handles errors and displays error information
 */
@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object exception = request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object requestUri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);

        System.out.println("[ErrorController] === Error occurred ===");
        System.out.println("[ErrorController] Status: " + status);
        System.out.println("[ErrorController] Exception: " + exception);
        System.out.println("[ErrorController] Message: " + message);
        System.out.println("[ErrorController] Request URI: " + requestUri);

        if (status != null) {
            Integer statusCode = Integer.valueOf(status.toString());
            model.addAttribute("status", statusCode);
            model.addAttribute("statusText", HttpStatus.valueOf(statusCode).getReasonPhrase());
        }

        if (exception != null) {
            Throwable throwable = (Throwable) exception;
            model.addAttribute("exception", throwable.getClass().getName());
            model.addAttribute("message", throwable.getMessage());
            
            // Print full stack trace for debugging
            System.out.println("[ErrorController] Exception type: " + throwable.getClass().getName());
            System.out.println("[ErrorController] Exception message: " + throwable.getMessage());
            throwable.printStackTrace();
        } else if (message != null) {
            model.addAttribute("message", message);
        } else {
            model.addAttribute("message", "An unknown error occurred");
        }

        if (requestUri != null) {
            model.addAttribute("requestUri", requestUri);
        }

        return "error";
    }
}

