package com.example.ecommerce.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Base64;

@Service
public class QRCodeService {

    public String generatePaymentQR(String amount, String orderId, String shopName) {
        try {
            // VietQR format cho VNPAY: https://qr.sepay.vn/img?bank=970436&account=YOUR_ACCOUNT&amount=AMOUNT&addInfo=ORDER_ID
            String bankCode = "970436"; // VNPay code
            String accountNumber = "0703029999"; // Số tài khoản VNPay
            String qrData = "https://qr.sepay.vn/img?bank=" + bankCode + "&account=" + accountNumber + 
                           "&amount=" + amount + "&addInfo=DonHang" + orderId + "&template=compact";

            BitMatrix bitMatrix = new MultiFormatWriter().encode(qrData, BarcodeFormat.QR_CODE, 300, 300);
            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);

            byte[] pngData = pngOutputStream.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(pngData);
        } catch (Exception e) {
            System.err.println("Lỗi tạo QR Code: " + e.getMessage());
            return null;
        }
    }

    public String generateSimpleQR(String text) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, 200, 200);
            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
            byte[] pngData = pngOutputStream.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(pngData);
        } catch (Exception e) {
            System.err.println("Lỗi tạo QR Code: " + e.getMessage());
            return null;
        }
    }
}
