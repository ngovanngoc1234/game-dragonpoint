# Đưa trang quản trị lên VPS an toàn

Trang quản trị (cổng 999) **chỉ nghe trên 127.0.0.1**, không bao giờ mở thẳng cổng 999 ra Internet.
Có 2 cách vào từ xa:

## Cách 1 (đơn giản, an toàn nhất): đường hầm SSH
Trên máy của bạn:

```
ssh -L 999:127.0.0.1:999 user@IP_VPS
```

Rồi mở http://127.0.0.1:999/admin như bình thường. Không cần đổi gì trong server.

## Cách 2: tên miền HTTPS (Caddy làm reverse proxy trên chính VPS)
1. Trỏ tên miền phụ, ví dụ `admin.tengame.vn`, về IP VPS.
2. Trong `server/conf/gateway.properties`:
   ```
   topup_admin_token=<chuỗi ngẫu nhiên ít nhất 12 ký tự, KHÔNG dùng adminrubi>
   admin_host=admin.tengame.vn
   ```
   Nếu token còn yếu, trang quản trị qua tên miền sẽ tự khóa và báo lỗi.
3. Caddyfile (Caddy tự lấy chứng chỉ HTTPS):
   ```
   admin.tengame.vn {
       reverse_proxy /admin* 127.0.0.1:999
       respond 404
   }
   ```
4. Tường lửa VPS: chỉ mở 80, 443 (Caddy), 6751 và 7000 (game). Đóng 999, 3306 (MySQL), 10002 (RMI).
5. Khởi động lại server.

Qua tên miền: trang nạp điểm `/admin/topup` và lệnh tắt server `/admin/shutdown` vẫn **chỉ dùng được trên chính VPS** (localhost).

## Bảo vệ đã có
- Đăng nhập bằng token, phiên 30 phút, cookie HttpOnly + SameSite=Strict (+ Secure khi qua HTTPS), chống CSRF.
- Sai mật khẩu 5 lần / IP thì khóa 15 phút; tổng 30 lần sai trong 15 phút thì khóa đăng nhập chung.
- Nhật ký: mọi thao tác ghi vào bảng `game_admin_action_log` (người làm = `admin@IP`, gồm cả đăng nhập đúng/sai), xem ở mục Hoạt động.
