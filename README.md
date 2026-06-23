# BT05: HR Portal - Token-based Authentication

## Kiến trúc hệ thống

### Cơ chế Token
- **Access Token**: JWT, thời hạn 15 phút, dùng để truy cập API bảo vệ.
- **Refresh Token**: JWT, thời hạn 7 ngày, dùng để cấp Access Token mới.
- **Token Blacklist**: Danh sách đen lưu token bị thu hồi trong bộ nhớ.

### Edge Cases đã xử lý

**Kịch bản 1: Access Token hết hạn**
- JwtAuthFilter phát hiện ExpiredJwtException → trả về HTTP 401 + `"Access token has expired. Please refresh your token."`

**Kịch bản 2: Refresh Token bị revoked**
- AuthService.refreshAccessToken() kiểm tra `entity.isRevoked()` → trả về HTTP 403 + `"Refresh token has been revoked"`

**Kịch bản 3: Token sai định dạng**
- JwtAuthFilter bắt MalformedJwtException → trả về HTTP 400 + `"Malformed token"`

### Panic Button
- `POST /api/auth/revoke-all` với `{"username": "..."}` → thu hồi toàn bộ Refresh Token của user.
- Sau khi revoke, tất cả Refresh Token cũ không thể đổi Access Token mới.
- Admin có thể gọi API này khi nhân viên nghỉ việc.

### Luồng hoạt động
1. `POST /api/auth/login` → trả về accessToken + refreshToken
2. Các request tiếp theo gửi accessToken trong header `Authorization: Bearer <token>`
3. Khi accessToken hết hạn → `POST /api/auth/refresh` với refreshToken → nhận accessToken mới
4. `POST /api/auth/logout` → thu hồi refreshToken
5. `POST /api/auth/revoke-all` → admin thu hồi toàn bộ phiên của user

### API Endpoints
| Method | Endpoint | Auth Required | Mô tả |
|--------|----------|--------------|-------|
| POST | /api/auth/login | No | Đăng nhập, nhận cặp token |
| POST | /api/auth/refresh | No | Làm mới access token |
| POST | /api/auth/logout | No | Đăng xuất |
| POST | /api/auth/revoke-all | No | Admin thu hồi tất cả phiên |
| GET | /api/hr/salary | Yes | Xem lương |
| GET | /api/hr/contract | Yes | Xem hợp đồng |
| GET | /api/hr/profile | Yes | Xem hồ sơ cá nhân |
