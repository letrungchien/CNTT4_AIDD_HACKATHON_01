# Đặc tả: Quản lý lưu trú PawCare (Vấn đề 1–3)

TODAY = `2026-12-20` (từ `PAWCARE_TODAY`). Dữ liệu mẫu: 9 đơn trong `database/init.sql`.
Mọi lỗi trả `{ "error": "<thông điệp>" }`.

## API

| Phương thức | Đường dẫn | Thân yêu cầu | Thành công | Lỗi |
|---|---|---|---|---|
| GET | `/api/stays?petName=&status=` | | 200, mảng đơn tăng dần theo id | 400 trạng thái sai |
| POST | `/api/stays` | `petName, ownerName, kennelType, checkInDate, nights` | 201, đơn vừa tạo | 400 đầu vào sai, 409 đầy chỗ |
| POST | `/api/stays/{id}/cancel` | | 200, đơn đã huỷ | 404, 409 |
| POST | `/api/stays/{id}/reschedule` | `newDate` | 200, `{ stay, fee, history }` | 400, 404, 409 |
| GET | `/api/stays/{id}/history` | | 200, mảng lịch sử đổi | 404 |
| POST | `/api/stays/{id}/complete` | `loyaltyCode` (tuỳ chọn) | 200, đơn đã hoàn tất | 400, 404, 409 |
| GET | `/api/reports/daily?date=` | | 200, báo cáo ngày | 400 |

Một đơn: `id, petName, ownerName, kennelType, checkInDate, nights, totalPrice, status, rescheduleCount, totalFee, discount, finalAmount`.

## Quy tắc và trường hợp biên

### Vấn đề 1
- Lọc `petName`: cắt khoảng trắng hai đầu, không phân biệt hoa thường, chứa chuỗi (`" milo "` → Milo). `petName` rỗng/chỉ khoảng trắng = không lọc.
- `status` chỉ nhận `BOOKED|CANCELLED|COMPLETED` (đúng chữ hoa); giá trị khác (kể cả `booked`, rỗng có ký tự) → 400. Không truyền/rỗng = không lọc.
- Tạo đơn: `petName`, `ownerName` không rỗng sau khi cắt; `kennelType` ∈ {SMALL, LARGE}; `checkInDate` đúng `YYYY-MM-DD`, ngày có thật, ≥ TODAY;
  `nights` số nguyên 1..30 (chuỗi, số lẻ, 0, 31 → 400). JSON hỏng → 400.
- Sức chứa: số đơn BOOKED cùng `checkInDate` và cùng `kennelType` đã đủ 4 → 409. CANCELLED/COMPLETED không chiếm chỗ.
- `totalPrice = pricePerNight × nights` (SMALL 200.000, LARGE 250.000); trạng thái BOOKED; trả 201.
- Huỷ: chỉ BOOKED; CANCELLED/COMPLETED → 409; không có đơn → 404; giữ dòng dữ liệu, chỉ đổi trạng thái.

### Vấn đề 2 – Đổi lịch (thứ tự kiểm tra)
1. Không có đơn → 404. 2. Không phải BOOKED → 409.
3. `newDate` thiếu/sai dạng/ngày không có thật/trùng ngày cũ/trước TODAY → 400.
4. Đã đổi 2 lần → 409. 5. `daysBefore = ngày cũ − TODAY` < 0 → 409.
6. Ngày mới đã đủ 4 đơn BOOKED cùng loại chuồng → 409.
- Phí: `daysBefore ≥ 3` → 0; `1–2` → 15% `totalPrice`; `0` → 30% `totalPrice` (làm tròn).
- Thành công: cập nhật `checkInDate`, `rescheduleCount + 1`, `totalFee += fee`, ghi một dòng `reschedule_logs`
  (old_date, new_date, days_before, fee, performed_on = TODAY).

### Vấn đề 3
- Hoàn tất: 404 → 409 (không phải BOOKED) → kiểm mã. `loyaltyCode` không có/rỗng → discount 0;
  `PAW10` + `nights ≥ 2` → `min(round(totalPrice × 10%), 100.000)`; mã khác hoặc PAW10 với đơn < 2 đêm → 400.
  `finalAmount = totalPrice + totalFee − discount`; trạng thái COMPLETED. Sau đó huỷ/đổi lịch → 409.
- Báo cáo `date` (bắt buộc, `YYYY-MM-DD` có thật; thiếu/sai → 400):
  - Công suất: số đơn BOOKED có `checkInDate = date` theo SMALL, LARGE; `available = 4 − used`.
  - Doanh thu: các đơn COMPLETED có `checkInDate = date`: `completedCount, grossRevenue (Σ totalPrice),
    totalRescheduleFee (Σ totalFee), totalDiscount (Σ discount), netRevenue (Σ finalAmount)`.

## Ngoài phạm vi
- Đăng nhập, phân quyền; sửa thông tin đơn (tên, số đêm, loại chuồng); xoá đơn.
- Công suất theo từng đêm lưu trú (chỉ tính theo ngày nhận chuồng, đúng quy tắc đề).
- Phân trang, sắp xếp khác id; nhiều mã ưu đãi khác PAW10; hoàn tiền.
