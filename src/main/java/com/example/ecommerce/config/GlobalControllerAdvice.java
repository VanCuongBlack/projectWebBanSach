package com.example.ecommerce.config;

import com.example.ecommerce.util.CurrencyFormatter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {
    
    @ModelAttribute("formatVND")
    public CurrencyFormatter formatVND() {
        return new CurrencyFormatter();
    }
}
