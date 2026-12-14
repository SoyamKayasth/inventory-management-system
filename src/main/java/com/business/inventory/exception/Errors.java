package com.business.inventory.exception;

import java.util.*;
import jakarta.servlet.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.ErrorResponse;

@ControllerAdvice
public class Errors {
    @ExceptionHandler(Exception.class)
    public Object handle(Exception e,HttpServletRequest req,HttpServletResponse res) throws java.io.IOException{
        int status=e instanceof AccessDeniedException?403:e instanceof ErrorResponse er?er.getStatusCode().value():
            e instanceof org.springframework.http.converter.HttpMessageNotReadableException||
            e instanceof org.springframework.beans.TypeMismatchException||
            e instanceof IllegalArgumentException||e instanceof java.time.DateTimeException||e instanceof DataIntegrityViolationException&&! (e instanceof DuplicateKeyException)?400:
            e instanceof DuplicateKeyException||e instanceof ConcurrencyFailureException?409:
            e instanceof org.springframework.dao.EmptyResultDataAccessException?404:500;
        String message=e instanceof ResponseStatusException x?x.getReason():switch(status){
            case 403 -> "Administrator access required";
            case 409 -> "Already exists or conflicting update";
            case 400 -> "Check required fields, dates, positive quantities and money precision.";
            case 404 -> "Page or record not found";
            default -> "Could not complete request";
        };
        var correlation=UUID.randomUUID().toString();
        if(status>=500)org.slf4j.LoggerFactory.getLogger(Errors.class).error("Failure {} type {} at {}",correlation,e.getClass().getName(),Arrays.stream(e.getStackTrace()).limit(5).toList());
        var data=Map.of("status",status,"message",message,"code","IPMS_"+status,"path",req.getRequestURI(),"correlationId",correlation);
        res.setStatus(status);
        if(req.getRequestURI().startsWith("/api/")){
            res.setContentType("application/json");
            res.getWriter().write(new tools.jackson.databind.ObjectMapper().writeValueAsString(data));
            return null;
        }
        return new ModelAndView("error",data);
    }
}
