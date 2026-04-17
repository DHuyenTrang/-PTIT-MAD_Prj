# Traffic BE API Documentation

## Tổng quan

Dự án này là backend Spring Boot cho hệ thống quản lý liên quan đến tài khoản, xác thực OTP, biển số xe, địa điểm yêu thích, lịch sử tìm kiếm và thông tin người dùng.

### Công nghệ chính

- Spring Boot 3.4.1
- Java 21
- Spring Security + JWT
- Spring Data JPA
- Redis
- MySQL
- springdoc-openapi

### Quy ước xác thực

- Các API `/v5/auth/*` ngoại trừ `logout` và `information` là public.
- Các API quản lý user, car, location cần JWT Bearer token.
- Endpoint `refresh-token-new` là public vì chỉ cần `refresh_token` trong body.

### Quy ước response

Phần lớn API trả về theo wrapper `ApiResponse<T>`:

```json
{
  "success": true,
  "message": "Thành công",
  "data": {}
}
```

Schema:

- `success`: `boolean`
- `message`: `string`
- `data`: dữ liệu trả về, có thể là `null`

Một số endpoint đặc biệt trả object trực tiếp, không bọc `ApiResponse`:

- `POST /v5/auth/refresh-token-new`
- `POST /v5/auth/logout`

---

## 1. Auth APIs

Base path: `/v5/auth`

| Method | Path | Auth | Request | Response |
| --- | --- | --- | --- | --- |
| `POST` | `/login` | No | `EmailRequest` | `ApiResponse<Void>` |
| `POST` | `/login-with-password` | No | `LoginWithPasswordRequest` | `ApiResponse<AuthDataResponse>` |
| `POST` | `/verify-otp-code` | No | `VerifyOtpRequest` | `ApiResponse<AuthDataResponse>` |
| `POST` | `/resend-otp-code` | No | `EmailRequest` | `ApiResponse<Void>` |
| `POST` | `/register` | No | `VerifyOtpRequest` | `ApiResponse<AuthDataResponse>` |
| `POST` | `/forgot-password` | No | `EmailRequest` | `ApiResponse<Void>` |
| `POST` | `/update-password` | No, nhưng có thể dùng token | `UpdatePasswordRequest` | `ApiResponse<Void>` |
| `POST` | `/get-account-status` | No | `EmailRequest` | `ApiResponse<AccountStatusResponse>` |
| `GET` | `/information` | Yes | Không có body | `ApiResponse<UserResponse>` |
| `POST` | `/refresh-token-new` | No | `RefreshTokenRequest` | `RefreshTokenResponse` |
| `POST` | `/logout` | Yes | Không có body | `LogoutResponse` |

### 1.1 `POST /v5/auth/login`

Gửi OTP đăng nhập tới email.

Request:

```json
{
  "email": "user@example.com"
}
```

Response:

```json
{
  "success": true,
  "message": "OTP đã được gửi đến email của bạn!",
  "data": null
}
```

### 1.2 `POST /v5/auth/login-with-password`

Đăng nhập bằng email và mật khẩu.

Request:

```json
{
  "email": "user@example.com",
  "password": "123456"
}
```

Response `data` là `AuthDataResponse`:

```json
{
  "success": true,
  "message": "Đăng nhập thành công!",
  "data": {
    "access_token": "...",
    "refresh_token": "...",
    "expire_time": 1710000000000,
    "customer_id": 1,
    "display_name": "Nguyen Van A",
    "email": "user@example.com"
  }
}
```

### 1.3 `POST /v5/auth/verify-otp-code`

Xác thực OTP cho 3 luồng: đăng nhập OTP, đăng ký, quên mật khẩu.

Request:

```json
{
  "email": "user@example.com",
  "otp_code": "123456",
  "display_name": "Nguyen Van A",
  "password": "123456"
}
```

Ghi chú:

- `display_name` và `password` chỉ thực sự có ích khi tạo user mới.
- Với user đã tồn tại, hệ thống kiểm tra OTP theo các mục đích phù hợp.

Response: `ApiResponse<AuthDataResponse>`.

### 1.4 `POST /v5/auth/resend-otp-code`

Gửi lại OTP. Nếu email chưa tồn tại thì dùng mục đích đăng ký, nếu đã tồn tại thì dùng mục đích đăng nhập.

Request:

```json
{
  "email": "user@example.com"
}
```

Response:

```json
{
  "success": true,
  "message": "OTP đã được gửi!",
  "data": null
}
```

### 1.5 `POST /v5/auth/register`

Đăng ký tài khoản bằng OTP.

Request: giống `VerifyOtpRequest`

```json
{
  "email": "newuser@example.com",
  "otp_code": "123456",
  "display_name": "New User",
  "password": "123456"
}
```

Response: `ApiResponse<AuthDataResponse>`.

### 1.6 `POST /v5/auth/forgot-password`

Gửi OTP quên mật khẩu về email.

Request:

```json
{
  "email": "user@example.com"
}
```

Response:

```json
{
  "success": true,
  "message": "OTP đã được gửi đến email của bạn!",
  "data": null
}
```

### 1.7 `POST /v5/auth/update-password`

Đổi mật khẩu theo 2 cách:

- Có `otp_code` + `email`: đổi mật khẩu theo luồng quên mật khẩu.
- Có token đăng nhập: đổi mật khẩu bằng `old_password`.

Request theo luồng OTP:

```json
{
  "email": "user@example.com",
  "otp_code": "123456",
  "new_password": "newpass123"
}
```

Request theo luồng mật khẩu cũ:

```json
{
  "old_password": "oldpass123",
  "new_password": "newpass123"
}
```

Response:

```json
{
  "success": true,
  "message": "Đổi mật khẩu thành công!",
  "data": null
}
```

### 1.8 `POST /v5/auth/get-account-status`

Kiểm tra trạng thái tài khoản theo email.

Request:

```json
{
  "email": "user@example.com"
}
```

Response `data` là `AccountStatusResponse`:

```json
{
  "success": true,
  "message": "Thành công",
  "data": {
    "has_password": true,
    "is_registered": true
  }
}
```

### 1.9 `GET /v5/auth/information`

Lấy thông tin tài khoản hiện tại từ token.

Response `data` là `UserResponse`:

```json
{
  "success": true,
  "message": "Thành công",
  "data": {
    "email": "user@example.com",
    "fullName": "Nguyen Van A",
    "phone": "0900000000",
    "avatarUrl": "https://...",
    "isActive": true
  }
}
```

### 1.10 `POST /v5/auth/refresh-token-new`

Làm mới access token bằng refresh token.

Request:

```json
{
  "refresh_token": "refresh-token-value"
}
```

Response `RefreshTokenResponse`:

```json
{
  "access_token": "new-access-token",
  "refresh_token": "new-refresh-token",
  "expire_time": 1710000000000
}
```

### 1.11 `POST /v5/auth/logout`

Đăng xuất và thu hồi toàn bộ refresh token của user hiện tại.

Response `LogoutResponse`:

```json
{
  "success": true
}
```

---

## 2. User APIs

### 2.1 Legacy v1

Base path: `/api/v1/users`

| Method | Path | Auth | Request | Response |
| --- | --- | --- | --- | --- |
| `GET` | `/profile` | Yes | Không có body | `ApiResponse<UserResponse>` |
| `PUT` | `/profile` | Yes | `UpdateProfileRequest` | `ApiResponse<UserResponse>` |
| `POST` | `/change-password` | Yes | `ChangePasswordRequest` | `ApiResponse<String>` |
| `DELETE` | `/account` | Yes | Không có body | `ApiResponse<String>` |

### 2.2 v5

Base path: `/v5/api/user`

| Method | Path | Auth | Request | Response |
| --- | --- | --- | --- | --- |
| `GET` | `/profile-app` | Yes | Không có body | `ApiResponse<UserResponse>` |
| `PUT` | `/profile-app` | Yes | `UpdateProfileRequest` | `ApiResponse<UserResponse>` |
| `POST` | `/change-password` | Yes | `ChangePasswordRequest` | `ApiResponse<String>` |
| `DELETE` | `/account` | Yes | Không có body | `ApiResponse<String>` |

### Request body

`UpdateProfileRequest`:

```json
{
  "fullName": "Nguyen Van A",
  "phone": "0900000000",
  "avatarUrl": "https://..."
}
```

`ChangePasswordRequest`:

```json
{
  "oldPassword": "oldpass123",
  "newPassword": "newpass123"
}
```

Response `UserResponse`:

```json
{
  "email": "user@example.com",
  "fullName": "Nguyen Van A",
  "phone": "0900000000",
  "avatarUrl": "https://...",
  "isActive": true
}
```

---

## 3. Car APIs

Base path: `/v5/api/car`

| Method | Path | Auth | Request | Response |
| --- | --- | --- | --- | --- |
| `POST` | `/add` | Yes | `AddLicensePlateRequest` | `ApiResponse<Void>` |
| `GET` | `/listLicensePlate` | Yes | Không có body | `ApiResponse<List<String>>` |
| `POST` | `/deleteLicensePlate` | Yes | `DeleteLicensePlateRequest` | `ApiResponse<Void>` |

### Request body

`AddLicensePlateRequest`:

```json
{
  "license_plate": "51A-12345"
}
```

`DeleteLicensePlateRequest`:

```json
{
  "license_plates": ["51A-12345", "51B-67890"]
}
```

### Response ví dụ

`GET /v5/api/car/listLicensePlate`:

```json
{
  "success": true,
  "message": "Thành công",
  "data": ["51A-12345", "51B-67890"]
}
```

---

## 4. Location APIs

Base path: `/v5/api/location`

| Method | Path | Auth | Request | Response |
| --- | --- | --- | --- | --- |
| `POST` | `/favorite` | Yes | `LocationRequest` | `ApiResponse<Void>` |
| `GET` | `/favorite` | Yes | Không có body | `ApiResponse<List<LocationResponse>>` |
| `POST` | `/history` | Yes | `LocationRequest` | `ApiResponse<Void>` |
| `GET` | `/recent` | Yes | Không có body | `ApiResponse<List<LocationResponse>>` |

### Request body

`LocationRequest`:

```json
{
  "name": "Ben Thanh Market",
  "address": "District 1, Ho Chi Minh City",
  "latitude": 10.7721,
  "longitude": 106.6984
}
```

### Response body

`LocationResponse`:

```json
{
  "id": 1,
  "name": "Ben Thanh Market",
  "address": "District 1, Ho Chi Minh City",
  "latitude": 10.7721,
  "longitude": 106.6984
}
```

`GET /v5/api/location/favorite` và `GET /v5/api/location/recent` đều trả `ApiResponse<List<LocationResponse>>`.

---

## 5. DTO Schemas

### 5.1 `EmailRequest`

```json
{
  "email": "user@example.com"
}
```

### 5.2 `LoginWithPasswordRequest`

```json
{
  "email": "user@example.com",
  "password": "123456"
}
```

### 5.3 `VerifyOtpRequest`

```json
{
  "email": "user@example.com",
  "otp_code": "123456",
  "display_name": "Nguyen Van A",
  "password": "123456"
}
```

### 5.4 `UpdatePasswordRequest`

```json
{
  "old_password": "oldpass123",
  "new_password": "newpass123",
  "otp_code": "123456",
  "email": "user@example.com"
}
```

### 5.5 `RefreshTokenRequest`

```json
{
  "refresh_token": "refresh-token-value"
}
```

### 5.6 `AddLicensePlateRequest`

```json
{
  "license_plate": "51A-12345"
}
```

### 5.7 `DeleteLicensePlateRequest`

```json
{
  "license_plates": ["51A-12345", "51B-67890"]
}
```

### 5.8 `UpdateProfileRequest`

```json
{
  "fullName": "Nguyen Van A",
  "phone": "0900000000",
  "avatarUrl": "https://..."
}
```

### 5.9 `ChangePasswordRequest`

```json
{
  "oldPassword": "oldpass123",
  "newPassword": "newpass123"
}
```

---

## 6. Ghi chú triển khai

- `ApiResponse.success(T data)` mặc định có message là `"Thành công"`.
- `ApiResponse.success(String message, T data)` được dùng khi controller muốn trả message rõ ràng hơn.
- `refresh-token-new` trả token mới trực tiếp, không bọc `ApiResponse`.
- `logout` trả `{ "success": true }` trực tiếp.
- `delete account` đang là soft delete: chỉ khóa `active = false`, không xóa dữ liệu lịch sử.

---

## 7. Gợi ý sử dụng

Nếu bạn muốn, có thể mở rộng tài liệu này thành:

1. OpenAPI/Swagger markdown chi tiết hơn theo từng endpoint.
2. Tài liệu Postman collection.
3. README tiếng Việt cho người mới chạy project.
