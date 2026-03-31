package com.example.ecommerce.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class VNPayService {
    private static final Logger logger = LoggerFactory.getLogger(VNPayService.class);

    @Value("${vnpay.tmn-code:TEST}")
    private String tmnCode;

    @Value("${vnpay.hash-secret:TESTSECRET}")
    private String hashSecret;

    @Value("${vnpay.payment-url:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}")
    private String vnpayUrl;

    @Value("${vnpay.return-url:http://localhost:8080/order/vnpay-return}")
    private String returnUrl;

    private static final String CHARSET = "UTF-8";
    private static final String VNP_COMMAND = "pay";
    private static final String VNP_VERSION = "2.1.0";
    private static final String VNP_ORDER_TYPE = "other";

    /**
     * Tạo payment URL để redirect tới VNPAY
     */
    public String createPaymentUrl(String orderId, Long amount, String orderInfo, String clientIpAddr) {
        Map<String, String> params = new LinkedHashMap<>();
        
        // Thêm các tham số theo thứ tự
        params.put("vnp_Version", VNP_VERSION);
        params.put("vnp_Command", VNP_COMMAND);
        params.put("vnp_TmnCode", tmnCode);
        params.put("vnp_Amount", String.valueOf(amount * 100)); // VNPAY tính bằng đồng (x100)
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", orderId); // Mã tham chiếu giao dịch (unique)
        params.put("vnp_OrderInfo", orderInfo);
        params.put("vnp_OrderType", VNP_ORDER_TYPE);
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", returnUrl);
        params.put("vnp_IpAddr", clientIpAddr != null ? clientIpAddr : "127.0.0.1");
        params.put("vnp_CreateDate", getCurrentDateTime());

        // Tạo query string và hash
        String queryString = buildQueryString(params);
        String hash = hmacSHA512(hashSecret, queryString);
        
        if (hash == null || hash.isEmpty()) {
            logger.error("Failed to generate VNPAY hash for order: {}", orderId);
            return null;
        }
        
        return vnpayUrl + "?" + queryString + "&vnp_SecureHash=" + hash;
    }

    /**
     * Xác minh callback từ VNPAY
     */
    public boolean validateResponse(Map<String, String> params) {

    String vnpSecureHash = params.get("vnp_SecureHash");

    Map<String, String> filteredParams = new HashMap<>();

    for (Map.Entry<String, String> entry : params.entrySet()) {
        if (entry.getValue() != null 
            && !entry.getValue().isEmpty()
            && !entry.getKey().equals("vnp_SecureHash")
            && !entry.getKey().equals("vnp_SecureHashType")) {

            filteredParams.put(entry.getKey(), entry.getValue());
        }
    }

    String queryString = buildQueryString(filteredParams);
    String hash = hmacSHA512(hashSecret, queryString);

    return hash.equalsIgnoreCase(vnpSecureHash);
}

    /**
     * Kiểm tra kết quả thanh toán từ response
     */
    public boolean isPaymentSuccessful(String responseCode) {
        return "00".equals(responseCode); // 00 = thành công
    }

    /**
     * Build query string từ map
     */
    private String buildQueryString(Map<String, String> params) {
        List<String> fieldNames = new ArrayList<>(params.keySet());
        Collections.sort(fieldNames);

        StringBuilder sb = new StringBuilder();
        boolean first = true;

        for (String fieldName : fieldNames) {
            String value = params.get(fieldName);
            if (value != null && !value.isEmpty()) {
                if (!first) {
                    sb.append("&");
                }
                try {
                    sb.append(fieldName)
                      .append("=")
                      .append(URLEncoder.encode(value, StandardCharsets.US_ASCII.toString()));
                } catch (Exception e) {
                    logger.error("Error encoding URL parameter: {}", fieldName, e);
                }
                first = false;
            }
        }

        return sb.toString();
    }

    /**
     * HMAC SHA512
     */
    private String hmacSHA512(String key, String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac.init(secretKeySpec);
            byte[] hash = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return toHexString(hash);
        } catch (Exception e) {
            logger.error("HMAC-SHA512 calculation failed", e);
            return null;
        }
    }

    /**
     * Chuyển byte array thành hex string
     */
    private String toHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                sb.append('0');
            }
            sb.append(hex);
        }
        return sb.toString();
    }

    /**
     * Lấy thời gian hiện tại dạng yyyyMMddHHmmss
     */
    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        return sdf.format(new Date());
    }
}
