# Traffic BE

Backend Spring Boot cho hệ thống quản lý tài khoản, xác thực OTP/JWT, biển số xe, địa điểm yêu thích, lịch sử tìm kiếm và thông tin người dùng.

## Công nghệ

- Java 21
- Spring Boot 3.4.1
- Spring Security + JWT
- Spring Data JPA
- Redis
- MySQL
- springdoc-openapi

## Chạy dự án

### Với Maven Wrapper

```bash
./mvnw spring-boot:run
```

### Với Docker Compose

```bash
docker compose up -d
```

## Quy ước chung

- Hầu hết response dùng wrapper `ApiResponse<T>`.
- Các endpoint cần xác thực sẽ yêu cầu JWT Bearer token.
- Riêng `POST /v5/auth/refresh-token-new` và `POST /v5/auth/logout` trả object trực tiếp.

## Mô hình response chung

```json
{
	"success": true,
	"message": "Thành công",
	"data": {}
}
```

Các trường:

- `success`: trạng thái thành công hay thất bại
- `message`: thông điệp trả về
- `data`: payload nghiệp vụ

## 1. Auth APIs

Base path: `/v5/auth`

| Method | Path | Auth | Request | Response |
| --- | --- | --- | --- | --- |
| POST | `/login` | No | `EmailRequest` | `ApiResponse<Void>` |
| POST | `/login-with-password` | No | `LoginWithPasswordRequest` | `ApiResponse<AuthDataResponse>` |
| POST | `/verify-otp-code` | No | `VerifyOtpRequest` | `ApiResponse<AuthDataResponse>` |
| POST | `/resend-otp-code` | No | `EmailRequest` | `ApiResponse<Void>` |
| POST | `/register` | No | `VerifyOtpRequest` | `ApiResponse<AuthDataResponse>` |
| POST | `/forgot-password` | No | `EmailRequest` | `ApiResponse<Void>` |
| POST | `/update-password` | No, hoặc có token | `UpdatePasswordRequest` | `ApiResponse<Void>` |
| POST | `/get-account-status` | No | `EmailRequest` | `ApiResponse<AccountStatusResponse>` |
| GET | `/information` | Yes | Không có body | `ApiResponse<UserResponse>` |
| POST | `/refresh-token-new` | No | `RefreshTokenRequest` | `RefreshTokenResponse` |
| POST | `/logout` | Yes | Không có body | `LogoutResponse` |

### `POST /v5/auth/login`

Gửi OTP đăng nhập về email.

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

### `POST /v5/auth/login-with-password`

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

### `POST /v5/auth/verify-otp-code`

Xác thực OTP cho đăng nhập OTP, đăng ký hoặc quên mật khẩu.

Request:

```json
{
	"email": "user@example.com",
	"otp_code": "123456",
	"display_name": "Nguyen Van A",
	"password": "123456"
}
```

Response: `ApiResponse<AuthDataResponse>`.

### `POST /v5/auth/resend-otp-code`

Gửi lại OTP. Nếu email chưa tồn tại thì dùng luồng đăng ký, nếu đã tồn tại thì dùng luồng đăng nhập.

Request:

```json
{
	"email": "user@example.com"
}
```

### `POST /v5/auth/register`

Đăng ký tài khoản bằng OTP.

Request:

```json
{
	"email": "newuser@example.com",
	"otp_code": "123456",
	"display_name": "New User",
	"password": "123456"
}
```

Response: `ApiResponse<AuthDataResponse>`.

### `POST /v5/auth/forgot-password`

Gửi OTP quên mật khẩu về email.

Request:

```json
{
	"email": "user@example.com"
}
```

### `POST /v5/auth/update-password`

Đổi mật khẩu theo 2 cách:

- Có `otp_code` và `email`: đổi mật khẩu bằng OTP quên mật khẩu.
- Có token: đổi mật khẩu bằng mật khẩu cũ.

Request theo OTP:

```json
{
	"email": "user@example.com",
	"otp_code": "123456",
	"new_password": "newpass123"
}
```

Request theo mật khẩu cũ:

```json
{
	"old_password": "oldpass123",
	"new_password": "newpass123"
}
```

### `POST /v5/auth/get-account-status`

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

### `GET /v5/auth/information`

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

### `POST /v5/auth/refresh-token-new`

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

### `POST /v5/auth/logout`

Đăng xuất và thu hồi toàn bộ refresh token của user hiện tại.

Response `LogoutResponse`:

```json
{
	"success": true
}
```

## 2. User APIs

### Legacy v1

Base path: `/api/v1/users`

| Method | Path | Auth | Request | Response |
| --- | --- | --- | --- | --- |
| GET | `/profile` | Yes | Không có body | `ApiResponse<UserResponse>` |
| PUT | `/profile` | Yes | `UpdateProfileRequest` | `ApiResponse<UserResponse>` |
| POST | `/change-password` | Yes | `ChangePasswordRequest` | `ApiResponse<String>` |
| DELETE | `/account` | Yes | Không có body | `ApiResponse<String>` |

### v5

Base path: `/v5/api/user`

| Method | Path | Auth | Request | Response |
| --- | --- | --- | --- | --- |
| GET | `/profile-app` | Yes | Không có body | `ApiResponse<UserResponse>` |
| PUT | `/profile-app` | Yes | `UpdateProfileRequest` | `ApiResponse<UserResponse>` |
| POST | `/change-password` | Yes | `ChangePasswordRequest` | `ApiResponse<String>` |
| DELETE | `/account` | Yes | Không có body | `ApiResponse<String>` |

### Request schemas

`UpdateProfileRequest`

```json
{
	"fullName": "Nguyen Van A",
	"phone": "0900000000",
	"avatarUrl": "https://..."
}
```

`ChangePasswordRequest`

```json
{
	"oldPassword": "oldpass123",
	"newPassword": "newpass123"
}
```

`UserResponse`

```json
{
	"email": "user@example.com",
	"fullName": "Nguyen Van A",
	"phone": "0900000000",
	"avatarUrl": "https://...",
	"isActive": true
}
```

## 3. Car APIs

Base path: `/v5/api/car`

| Method | Path | Auth | Request | Response |
| --- | --- | --- | --- | --- |
| POST | `/add` | Yes | `AddLicensePlateRequest` | `ApiResponse<Void>` |
| GET | `/listLicensePlate` | Yes | Không có body | `ApiResponse<List<String>>` |
| POST | `/deleteLicensePlate` | Yes | `DeleteLicensePlateRequest` | `ApiResponse<Void>` |

### Request schemas

`AddLicensePlateRequest`

```json
{
	"license_plate": "51A-12345"
}
```

`DeleteLicensePlateRequest`

```json
{
	"license_plates": ["51A-12345", "51B-67890"]
}
```

### Response ví dụ

`GET /v5/api/car/listLicensePlate`

```json
{
	"success": true,
	"message": "Thành công",
	"data": ["51A-12345", "51B-67890"]
}
```

## 4. Location APIs

Base path: `/v5/api/location`

| Method | Path | Auth | Request | Response |
| --- | --- | --- | --- | --- |
| POST | `/favorite` | Yes | `LocationRequest` | `ApiResponse<Void>` |
| GET | `/favorite` | Yes | Không có body | `ApiResponse<List<LocationResponse>>` |
| POST | `/history` | Yes | `LocationRequest` | `ApiResponse<Void>` |
| GET | `/recent` | Yes | Không có body | `ApiResponse<List<LocationResponse>>` |

### Request schema

`LocationRequest`

```json
{
	"name": "Ben Thanh Market",
	"address": "District 1, Ho Chi Minh City",
	"latitude": 10.7721,
	"longitude": 106.6984
}
```

### Response schema

`LocationResponse`

```json
{
	"id": 1,
	"name": "Ben Thanh Market",
	"address": "District 1, Ho Chi Minh City",
	"latitude": 10.7721,
	"longitude": 106.6984
}
```

## 5. DTO Schemas

### `EmailRequest`

```json
{
	"email": "user@example.com"
}
```

### `LoginWithPasswordRequest`

```json
{
	"email": "user@example.com",
	"password": "123456"
}
```

### `VerifyOtpRequest`

```json
{
	"email": "user@example.com",
	"otp_code": "123456",
	"display_name": "Nguyen Van A",
	"password": "123456"
}
```

### `UpdatePasswordRequest`

```json
{
	"old_password": "oldpass123",
	"new_password": "newpass123",
	"otp_code": "123456",
	"email": "user@example.com"
}
```

### `RefreshTokenRequest`

```json
{
	"refresh_token": "refresh-token-value"
}
```

### `AddLicensePlateRequest`

```json
{
	"license_plate": "51A-12345"
}
```

### `DeleteLicensePlateRequest`

```json
{
	"license_plates": ["51A-12345", "51B-67890"]
}
```

### `UpdateProfileRequest`

```json
{
	"fullName": "Nguyen Van A",
	"phone": "0900000000",
	"avatarUrl": "https://..."
}
```

### `ChangePasswordRequest`

```json
{
	"oldPassword": "oldpass123",
	"newPassword": "newpass123"
}
```

### `AccountStatusResponse`

```json
{
	"has_password": true,
	"is_registered": true
}
```

### `AuthDataResponse`

```json
{
	"access_token": "...",
	"refresh_token": "...",
	"expire_time": 1710000000000,
	"customer_id": 1,
	"display_name": "Nguyen Van A",
	"email": "user@example.com"
}
```

### `RefreshTokenResponse`

```json
{
	"access_token": "new-access-token",
	"refresh_token": "new-refresh-token",
	"expire_time": 1710000000000
}
```

### `LogoutResponse`

```json
{
	"success": true
}
```

## 6. Ghi chú triển khai

- `ApiResponse.success(T data)` mặc định có message là `Thành công`.
- `ApiResponse.success(String message, T data)` được dùng khi controller muốn trả message rõ ràng hơn.
- `delete account` là soft delete: chỉ khóa `active = false`, không xóa lịch sử.
- Tài liệu chi tiết hơn vẫn có thể xem tại [docs/api-documentation.md](docs/api-documentation.md).
