# 📚 Book Store E-Commerce Application

## Tính năng chính

### 1. **Xác thực & Quản lý người dùng**
- ✅ Đăng ký tài khoản mới
- ✅ Đăng nhập/Đăng xuất
- ✅ Hồ sơ người dùng
- ✅ Phân quyền (USER, ADMIN)

### 2. **Quản lý sản phẩm**
- ✅ Xem danh sách sản phẩm
- ✅ Xem chi tiết sản phẩm
- ✅ Tạo/Sửa/Xóa sản phẩm (ADMIN)
- ✅ Ràng buộc dữ liệu (validation)

### 3. **Giỏ hàng**
- ✅ Thêm sản phẩm vào giỏ
- ✅ Cập nhật số lượng
- ✅ Xóa sản phẩm khỏi giỏ
- ✅ Tính tổng tiền tự động

### 4. **Đơn hàng**
- ✅ Thanh toán (checkout)
- ✅ Tạo đơn hàng
- ✅ Xem chi tiết đơn hàng
- ✅ Lịch sử đơn hàng
- ✅ Theo dõi trạng thái đơn hàng

## Tài khoản mặc định

| Username | Password | Role  |
|----------|----------|-------|
| admin    | 123456   | ADMIN |

## Các URL chính

| URL | Mô tả |
|-----|-------|
| `/` | Trang chủ |
| `/login` | Đăng nhập |
| `/register` | Đăng ký |
| `/product/{id}` | Chi tiết sản phẩm |
| `/cart` | Giỏ hàng |
| `/order/checkout` | Thanh toán |
| `/order/my-orders` | Lịch sử đơn hàng |
| `/user/profile` | Hồ sơ người dùng |
| `/admin/products` | Quản lý sản phẩm |

## Entity & Database

### User
- id, username (unique), password, role

### Product
- id, name, price, quantity, description

### Cart & CartItem
- Cart: user (1-to-1), items (1-to-many)
- CartItem: cart, product, quantity

### Order & OrderItem
- Order: user, fullName, email, phone, address, totalAmount, status, createdAt
- OrderItem: order, product, quantity, price

## Ràng buộc dữ liệu

✅ Username không được trống (NotBlank)
✅ Password không được trống (NotBlank)
✅ Email phải hợp lệ (Email)
✅ Giá sản phẩm phải > 0 (Positive)
✅ Số lượng sản phẩm >= 0 (PositiveOrZero)
✅ Mô tả sản phẩm tối đa 500 ký tự (Size)

## Hướng phát triển tiếp theo

1. Thêm tính năng tìm kiếm/lọc sản phẩm
2. Thêm phân loại sản phẩm (Category)
3. Thêm đánh giá/bình luận sản phẩm
4. Thêm thanh toán online (Payment Gateway)
5. Thêm email notification
6. Thêm Admin Dashboard
