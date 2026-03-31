# Hướng dẫn cấu hình các tính năng mới

## 1. Cấu hình Email (Gmail SMTP)

Để gửi OTP qua email, bạn cần:

### Bước 1: Tạo Gmail App Password
1. Truy cập: https://myaccount.google.com/
2. Chọn **Security** (Bảo mật)
3. Bật **2-Step Verification** nếu chưa bật
4. Tìm **App passwords** và tạo password cho ứng dụng
5. Chọn app: Mail
6. Chọn device: Windows Computer
7. Google sẽ cấp cho bạn một password 16 ký tự

### Bước 2: Cập nhật application.properties
```properties
spring.mail.username=your-email@gmail.com
spring.mail.password=xxxx xxxx xxxx xxxx  # 16 ký tự từ Google
```

## 2. Cấu hình Google OAuth2

### Bước 1: Tạo Google OAuth2 Credentials
1. Truy cập: https://console.cloud.google.com/
2. Tạo một dự án mới
3. Kích hoạt **Google+ API**
4. Tạo **OAuth 2.0 Client ID** (Web application)
5. Thêm URI được phép:
   - `http://localhost:8080/login/oauth2/code/google`
6. Sao chép **Client ID** và **Client Secret**

### Bước 2: Cập nhật application.properties
```properties
spring.security.oauth2.client.registration.google.client-id=YOUR_CLIENT_ID.apps.googleusercontent.com
spring.security.oauth2.client.registration.google.client-secret=YOUR_CLIENT_SECRET
```

## 3. Các tính năng mới

### ✅ Đăng ký bằng Gmail với OTP
- Truy cập: `/register`
- Chọn "Đăng ký bằng Gmail"
- Nhập email Gmail, tên đăng nhập, mật khẩu
- Nhấn "Gửi mã OTP"
- Mã OTP sẽ được gửi qua email
- Nhập mã OTP để xác thực
- Tài khoản sẽ được tạo thành công

### ✅ Đăng nhập bằng Google
- Truy cập: `/login`
- Nhấn "Đăng nhập bằng Google"
- Xác thực bằng tài khoản Google
- Nếu lần đầu tiên, hệ thống sẽ tự động tạo tài khoản

### ✅ Thanh toán bằng QR Code
- Sau khi tạo đơn hàng
- Trang xác nhận đơn hàng sẽ hiển thị mã QR
- Quét mã QR bằng ứng dụng banking/payment
- Số tiền thanh toán được tự động điền sẵn
- Mã đơn hàng được đính kèm trong QR

## 4. Các Endpoint mới

### User Registration
- `POST /user/register` - Đăng ký truyền thống
- `POST /user/register/send-otp` - Gửi OTP qua email
- `POST /user/register/verify-otp` - Xác thực OTP

### OAuth2
- `GET /login/oauth2/code/google` - Google callback (tự động xử lý)
- `GET /oauth2/authorization/google` - Bắt đầu Google login

### Order
- `GET /order/{id}` - Xem chi tiết đơn hàng (bao gồm QR code)

## 5. Cơ sở dữ liệu

Các bảng mới:
- `otps` - Lưu trữ mã OTP cho đăng ký email

## 6. Dependencies mới được thêm

```xml
<dependency>
    <groupId>com.google.zxing</groupId>
    <artifactId>core</artifactId>
    <version>3.5.0</version>
</dependency>

<dependency>
    <groupId>com.google.zxing</groupId>
    <artifactId>javase</artifactId>
    <version>3.5.0</version>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

## 7. Troubleshooting

### Email không được gửi
- Kiểm tra username và password trong application.properties
- Kiểm tra app password từ Google
- Kiểm tra 2FA có được bật không

### Google OAuth không hoạt động
- Kiểm tra Client ID và Secret trong application.properties
- Kiểm tra Redirect URI có đúng không
- Port ứng dụng phải là 8080

### QR Code không hiển thị
- Kiểm tra ZXing dependency đã được add vào pom.xml chưa
- Rebuild dự án (mvn clean build)

## 8. Thử nghiệm

### Test OTP Registration
1. Truy cập `/register`
2. Chọn "Đăng ký bằng Gmail"
3. Nhập email test của bạn
4. Check email để lấy OTP
5. Xác thực và đăng nhập

### Test Google Login
1. Truy cập `/login`
2. Nhấn "Đăng nhập bằng Google"
3. Xác thực bằng tài khoản Google

### Test QR Payment
1. Thêm sách vào giỏ
2. Thanh toán
3. Trang xác nhận sẽ hiển thị QR code
4. Quét QR code bằng banking app
