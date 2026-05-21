# PHÂN TÍCH BÀI 3: BẢO MẬT ĐỘNG BẰNG CUSTOM ANNOTATION

## 1. ĐỊNH NGHĨA INPUT / OUTPUT

### Input
| Tham số | Kiểu    | Mô tả                                      | Ràng buộc                        |
|---------|---------|---------------------------------------------|----------------------------------|
| `otp`   | String  | Mã xác thực một lần do người dùng nhập vào | Không được null, không được rỗng |
| `amount`| double  | Số tiền giao dịch (rút / chuyển khoản)     | > 0                              |
| `toUser`| String  | Tài khoản đích khi chuyển khoản            | Không được null / rỗng           |

### Output
| Trường hợp               | Kết quả trả về                          |
|--------------------------|-----------------------------------------|
| OTP hợp lệ               | Chuỗi thành công của nghiệp vụ          |
| OTP sai / không đúng     | `"Thất bại: OTP không hợp lệ"`         |
| OTP null hoặc rỗng `""`  | `"Thất bại: OTP không được để trống"`  |
| Hàm không có @RequiresOTP| Thực thi bình thường, không qua Aspect  |

---

## 2. TẠI SAO DÙNG CUSTOM ANNOTATION TỐI ƯU HƠN POINTCUT THEO TÊN HÀM?

### Vấn đề của Pointcut theo tên hàm (cách thông thường)

```java
// Cách cũ — Pointcut dựa trên tên hàm
@Pointcut("execution(* com.fintech.service.*.*withdraw*(..))" +
       "|| execution(* com.fintech.service.*.*transfer*(..))")
public void sensitiveOperations() {}
```

**Nhược điểm nghiêm trọng:**

| Vấn đề | Giải thích |
|--------|-----------|
| **Giòn, dễ vỡ** | Đổi tên hàm `withdraw` → `doWithdraw` là Aspect ngừng hoạt động ngay lập tức, không có cảnh báo compile-time |
| **Không rõ ý định** | Đọc code service không biết hàm này có bảo mật OTP không — phải sang file Aspect tra cứu |
| **Khó mở rộng** | Thêm hàm `payBill`, `topUp`... phải nhớ vào Aspect sửa tay — rất dễ quên |
| **Tight coupling ẩn** | Logic bảo mật bị ghép ngầm với tên hàm — vi phạm nguyên tắc tách biệt |
| **Không type-safe** | Compiler không kiểm tra được — lỗi chỉ phát hiện lúc runtime |

---

### Ưu điểm của Custom Annotation `@RequiresOTP`

```java
// Cách mới — Pointcut dựa trên Annotation
@Pointcut("@annotation(com.fintech.annotation.RequiresOTP)")
public void otpProtectedMethods() {}
```

**Lợi ích rõ ràng:**

| Tiêu chí | Custom Annotation | Pointcut theo tên |
|----------|-------------------|-------------------|
| **Tường minh** |  Nhìn vào hàm là biết ngay cần OTP |  Phải đọc Aspect mới biết |
| **An toàn khi refactor** |  Đổi tên hàm — Annotation vẫn theo |  Đổi tên hàm — mất bảo mật |
| **Mở rộng dễ dàng** |  Thêm hàm mới chỉ cần thêm `@RequiresOTP` |  Phải sửa Pointcut expression |
| **Tách biệt concern** |  Service code sạch, không có logic OTP |  Service cũng sạch nhưng không rõ ràng |
| **Tái sử dụng** |  Dùng được ở bất kỳ package nào |  Chỉ áp dụng cho package trong expression |
| **Tự tài liệu hóa** |  Annotation chính là tài liệu sống |  Logic nằm trong chuỗi string khó đọc |

---

### Kết luận kiến trúc

Custom Annotation `@RequiresOTP` biến **ý định bảo mật thành một phần của API** — ai gọi hàm cũng thấy,
IDE cũng hiểu, compiler cũng kiểm tra. Đây là nguyên tắc **"Make Security Visible"** trong thiết kế
phần mềm an toàn.

```
Không dùng Annotation:  withdraw() ──────────────────────────────▶ [Ai biết có OTP không?]
Dùng @RequiresOTP:      @RequiresOTP withdraw() ──────────────────▶ [Rõ ràng, tường minh!]
```