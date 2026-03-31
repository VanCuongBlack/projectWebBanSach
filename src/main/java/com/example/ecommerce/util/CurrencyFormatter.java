package com.example.ecommerce.util;

public class CurrencyFormatter {
    
    /**
     * Format number to Vietnamese currency format (e.g., 500.000)
     */
    public static String formatVND(Number value) {
        if (value == null) {
            return "0";
        }
        long num = Math.round(value.doubleValue());
        return String.format("%,d", num).replace(",", ".");
    }
}
