# PHIẾU NỘP BÀI – HACKATHON 01 (150 PHÚT)

- **Mã đề:** 01
- **Họ và tên:** Lê Trung Chiến
- **Lớp:** CNTT4
- **Link repository GitHub:** https://github.com/letrungchien/CNTT4_AIDD_HACKATHON_01
- **Hệ điều hành:** Windows 11
- **Phiên bản Java, Gradle, Node:** Java 17.0.14 (Eclipse Adoptium, JAVA_HOME khi chạy Gradle), Gradle 8.14.3, Node 22.18.0 (npm 10.9.3)

---

## 1. Tóm tắt quy trình AI-Driven & Tài liệu trong repository

```text
pawcare-clinic/AGENTS.md      Quy ước dự án cho agent: lệnh kiểm chứng, phân tầng, quy tắc lỗi 400/404/409,
                              TodayProvider (cấm LocalDate.now()), parse ngày STRICT, điều cấm (.env, build/, node_modules/)
pawcare-clinic/docs/spec.md   Đặc tả: bảng API, quy tắc + thứ tự kiểm tra + trường hợp biên Vấn đề 1-3, phạm vi không làm
pawcare-clinic/docs/plan.md   Kế hoạch 9 bước, mỗi bước có lệnh/ca kiểm chứng
pawcare-clinic/scripts/evidence.sh  Script gọi API thật (curl) cho mọi ca thành công & lỗi biên bên dưới

Quy trình: commit gốc bộ khung -> viết quy ước/đặc tả/kế hoạch (commit) -> backend + mở rộng MySQL (commit)
-> nối React (commit) -> chạy thật evidence.sh trên dữ liệu mẫu vừa nạp lại (commit) -> rà diff, điền phiếu.
Mở rộng MySQL (database/init.sql): stays thêm reschedule_count, total_fee, discount, final_amount;
bảng mới reschedule_logs(stay_id, old_date, new_date, days_before, fee, performed_on). 9 đơn mẫu giữ nguyên.
```

Cách tái hiện bằng chứng (dữ liệu mẫu sạch, TODAY = 2026-12-20):

```text
cd pawcare-clinic/backend; $env:PAWCARE_TODAY="2026-12-20"; gradle bootRun --args="--spring.profiles.active=reset"
# (profile reset nạp lại database/init.sql; hoặc: Get-Content database/init.sql | mysql -u root -p rồi gradle bootRun)
cd pawcare-clinic; bash scripts/evidence.sh
```

---

## 2. Bằng chứng chạy thật – Vấn đề 1 (Quản lý đơn cốt lõi: Danh sách, Lọc, Tạo đơn, Huỷ đơn)

Kiểm chứng chính: `" milo "` → Milo; `status=PENDING`/`booked` → 400; tạo LARGE 3 đêm → 750.000 (201);
SMALL ngày 2026-12-26 đã 4 đơn BOOKED → 409; ngày 2026-02-31 / trước TODAY / sai dạng / số đêm 0, 31, 1.5 → 400;
huỷ đơn đã huỷ (#4) / đã hoàn tất (#5) → 409, đơn #999 → 404; đơn #12 huỷ xong vẫn còn trong danh sách (CANCELLED).

```text
===== HEALTH =====
> GET /api/health
{"ok":true,"today":"2026-12-20"}
< HTTP 200

===== VAN DE 1: danh sach, loc =====
> GET /api/stays
[{"id":1,"petName":"Milo","ownerName":"Nguyen Minh Anh","kennelType":"SMALL","checkInDate":"2026-12-25","nights":2,"totalPrice":400000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":2,"petName":"Bong","ownerName":"Tran Quoc Bao","kennelType":"SMALL","checkInDate":"2026-12-22","nights":3,"totalPrice":600000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":3,"petName":"Lucky","ownerName":"Le Thu Ha","kennelType":"LARGE","checkInDate":"2026-12-20","nights":2,"totalPrice":500000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":4,"petName":"Kiki","ownerName":"Pham Gia Huy","kennelType":"SMALL","checkInDate":"2026-12-28","nights":1,"totalPrice":200000,"status":"CANCELLED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":5,"petName":"Max","ownerName":"Do Hai Nam","kennelType":"LARGE","checkInDate":"2026-12-15","nights":2,"totalPrice":500000,"status":"COMPLETED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":6,"petName":"Su","ownerName":"Vo Lan Chi","kennelType":"SMALL","checkInDate":"2026-12-26","nights":1,"totalPrice":200000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":7,"petName":"Bi","ownerName":"Hoang Duc Anh","kennelType":"SMALL","checkInDate":"2026-12-26","nights":1,"totalPrice":200000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":8,"petName":"Na","ownerName":"Bui Thanh Mai","kennelType":"SMALL","checkInDate":"2026-12-26","nights":1,"totalPrice":200000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":9,"petName":"Xoai","ownerName":"Dang Quang Vinh","kennelType":"SMALL","checkInDate":"2026-12-26","nights":1,"totalPrice":200000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null}]
< HTTP 200

> GET /api/stays?petName=%20milo%20
[{"id":1,"petName":"Milo","ownerName":"Nguyen Minh Anh","kennelType":"SMALL","checkInDate":"2026-12-25","nights":2,"totalPrice":400000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null}]
< HTTP 200

> GET /api/stays?petName=MILO
[{"id":1,"petName":"Milo","ownerName":"Nguyen Minh Anh","kennelType":"SMALL","checkInDate":"2026-12-25","nights":2,"totalPrice":400000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null}]
< HTTP 200

> GET /api/stays?status=CANCELLED
[{"id":4,"petName":"Kiki","ownerName":"Pham Gia Huy","kennelType":"SMALL","checkInDate":"2026-12-28","nights":1,"totalPrice":200000,"status":"CANCELLED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null}]
< HTTP 200

> GET /api/stays?petName=o&status=BOOKED
[{"id":1,"petName":"Milo","ownerName":"Nguyen Minh Anh","kennelType":"SMALL","checkInDate":"2026-12-25","nights":2,"totalPrice":400000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":2,"petName":"Bong","ownerName":"Tran Quoc Bao","kennelType":"SMALL","checkInDate":"2026-12-22","nights":3,"totalPrice":600000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":9,"petName":"Xoai","ownerName":"Dang Quang Vinh","kennelType":"SMALL","checkInDate":"2026-12-26","nights":1,"totalPrice":200000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null}]
< HTTP 200

> GET /api/stays?status=PENDING
{"error":"status must be one of BOOKED, CANCELLED, COMPLETED"}
< HTTP 400

> GET /api/stays?status=booked
{"error":"status must be one of BOOKED, CANCELLED, COMPLETED"}
< HTTP 400

===== VAN DE 1: tao don =====
> POST /api/stays {"petName":"Tom","ownerName":"Ngo Van Long","kennelType":"LARGE","checkInDate":"2026-12-26","nights":3}
{"id":10,"petName":"Tom","ownerName":"Ngo Van Long","kennelType":"LARGE","checkInDate":"2026-12-26","nights":3,"totalPrice":750000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null}
< HTTP 201

> POST /api/stays {"petName":"Mimi","ownerName":"Ly Thu Trang","kennelType":"SMALL","checkInDate":"2026-12-26","nights":1}
{"error":"SMALL kennels on 2026-12-26 are full (4 BOOKED)"}
< HTTP 409

> POST /api/stays {"petName":"Rex","ownerName":"Phan Duc Tri","kennelType":"LARGE","checkInDate":"2026-12-30","nights":5}
{"id":11,"petName":"Rex","ownerName":"Phan Duc Tri","kennelType":"LARGE","checkInDate":"2026-12-30","nights":5,"totalPrice":1250000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null}
< HTTP 201

> POST /api/stays {"petName":"Coco","ownerName":"Mai Lan","kennelType":"SMALL","checkInDate":"2026-12-24","nights":2}
{"id":12,"petName":"Coco","ownerName":"Mai Lan","kennelType":"SMALL","checkInDate":"2026-12-24","nights":2,"totalPrice":400000,"status":"BOOKED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null}
< HTTP 201

> POST /api/stays {"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-02-31","nights":2}
{"error":"checkInDate is not a valid calendar date"}
< HTTP 400

> POST /api/stays {"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-12-19","nights":2}
{"error":"checkInDate must not be before today (2026-12-20)"}
< HTTP 400

> POST /api/stays {"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"26-12-2026","nights":2}
{"error":"checkInDate must use format YYYY-MM-DD"}
< HTTP 400

> POST /api/stays {"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-12-24","nights":0}
{"error":"nights must be an integer from 1 to 30"}
< HTTP 400

> POST /api/stays {"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-12-24","nights":31}
{"error":"nights must be an integer from 1 to 30"}
< HTTP 400

> POST /api/stays {"petName":"Bad","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-12-24","nights":1.5}
{"error":"nights must be an integer from 1 to 30"}
< HTTP 400

> POST /api/stays {"petName":"   ","ownerName":"X","kennelType":"SMALL","checkInDate":"2026-12-24","nights":2}
{"error":"petName is required and must be a non-empty string"}
< HTTP 400

> POST /api/stays {"petName":"Bad","ownerName":"X","kennelType":"MEDIUM","checkInDate":"2026-12-24","nights":2}
{"error":"kennelType must be SMALL or LARGE"}
< HTTP 400

===== VAN DE 1: huy don =====
> POST /api/stays/12/cancel
{"id":12,"petName":"Coco","ownerName":"Mai Lan","kennelType":"SMALL","checkInDate":"2026-12-24","nights":2,"totalPrice":400000,"status":"CANCELLED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null}
< HTTP 200

> POST /api/stays/4/cancel
{"error":"Only BOOKED stays can be cancelled (current status: CANCELLED)"}
< HTTP 409

> POST /api/stays/5/cancel
{"error":"Only BOOKED stays can be cancelled (current status: COMPLETED)"}
< HTTP 409

> POST /api/stays/999/cancel
{"error":"Stay #999 not found"}
< HTTP 404

> GET /api/stays?status=CANCELLED
[{"id":4,"petName":"Kiki","ownerName":"Pham Gia Huy","kennelType":"SMALL","checkInDate":"2026-12-28","nights":1,"totalPrice":200000,"status":"CANCELLED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null},{"id":12,"petName":"Coco","ownerName":"Mai Lan","kennelType":"SMALL","checkInDate":"2026-12-24","nights":2,"totalPrice":400000,"status":"CANCELLED","rescheduleCount":0,"totalFee":0,"discount":null,"finalAmount":null}]
< HTTP 200
```

---

## 3. Bằng chứng chạy thật – Vấn đề 2 (Đổi ngày nhận chuồng & Lịch sử đổi lịch)

Kiểm chứng chính: #1 báo trước 5 ngày → phí 0; #2 báo trước 2 ngày → 15% × 600.000 = 90.000;
#3 LARGE đổi ngay ngày nhận (0 ngày) → 30% × 500.000 = 150.000 và vào được 2026-12-26 dù SMALL ngày đó đã đầy
(sức chứa tách riêng); #1 sang 2026-12-26 (SMALL đầy) → 409; #1 lần đổi thứ 3 → 409; đơn CANCELLED → 409;
không có đơn → 404; ngày không có thật / trùng ngày cũ / trước TODAY / thiếu → 400; lịch sử lưu MySQL (GET history).

```text
===== VAN DE 2: doi lich =====
> POST /api/stays/1/reschedule {"newDate":"2026-12-27"}
{"stay":{"id":1,"petName":"Milo","ownerName":"Nguyen Minh Anh","kennelType":"SMALL","checkInDate":"2026-12-27","nights":2,"totalPrice":400000,"status":"BOOKED","rescheduleCount":1,"totalFee":0,"discount":null,"finalAmount":null},"fee":0,"history":[{"id":1,"stayId":1,"oldDate":"2026-12-25","newDate":"2026-12-27","daysBefore":5,"fee":0,"performedOn":"2026-12-20"}]}
< HTTP 200

> POST /api/stays/2/reschedule {"newDate":"2026-12-29"}
{"stay":{"id":2,"petName":"Bong","ownerName":"Tran Quoc Bao","kennelType":"SMALL","checkInDate":"2026-12-29","nights":3,"totalPrice":600000,"status":"BOOKED","rescheduleCount":1,"totalFee":90000,"discount":null,"finalAmount":null},"fee":90000,"history":[{"id":2,"stayId":2,"oldDate":"2026-12-22","newDate":"2026-12-29","daysBefore":2,"fee":90000,"performedOn":"2026-12-20"}]}
< HTTP 200

> POST /api/stays/3/reschedule {"newDate":"2026-12-26"}
{"stay":{"id":3,"petName":"Lucky","ownerName":"Le Thu Ha","kennelType":"LARGE","checkInDate":"2026-12-26","nights":2,"totalPrice":500000,"status":"BOOKED","rescheduleCount":1,"totalFee":150000,"discount":null,"finalAmount":null},"fee":150000,"history":[{"id":3,"stayId":3,"oldDate":"2026-12-20","newDate":"2026-12-26","daysBefore":0,"fee":150000,"performedOn":"2026-12-20"}]}
< HTTP 200

> POST /api/stays/1/reschedule {"newDate":"2026-12-26"}
{"error":"SMALL kennels on 2026-12-26 are full (4 BOOKED)"}
< HTTP 409

> POST /api/stays/1/reschedule {"newDate":"2026-12-28"}
{"stay":{"id":1,"petName":"Milo","ownerName":"Nguyen Minh Anh","kennelType":"SMALL","checkInDate":"2026-12-28","nights":2,"totalPrice":400000,"status":"BOOKED","rescheduleCount":2,"totalFee":0,"discount":null,"finalAmount":null},"fee":0,"history":[{"id":1,"stayId":1,"oldDate":"2026-12-25","newDate":"2026-12-27","daysBefore":5,"fee":0,"performedOn":"2026-12-20"},{"id":4,"stayId":1,"oldDate":"2026-12-27","newDate":"2026-12-28","daysBefore":7,"fee":0,"performedOn":"2026-12-20"}]}
< HTTP 200

> POST /api/stays/1/reschedule {"newDate":"2026-12-31"}
{"error":"Maximum reschedule limit (2) reached"}
< HTTP 409

> POST /api/stays/4/reschedule {"newDate":"2026-12-30"}
{"error":"Only BOOKED stays can be rescheduled (current status: CANCELLED)"}
< HTTP 409

> POST /api/stays/999/reschedule {"newDate":"2026-12-30"}
{"error":"Stay #999 not found"}
< HTTP 404

> POST /api/stays/6/reschedule {"newDate":"2026-02-30"}
{"error":"newDate is not a valid calendar date"}
< HTTP 400

> POST /api/stays/6/reschedule {"newDate":"2026-12-26"}
{"error":"newDate must differ from the current checkInDate"}
< HTTP 400

> POST /api/stays/6/reschedule {"newDate":"2026-12-19"}
{"error":"newDate must not be before today (2026-12-20)"}
< HTTP 400

> POST /api/stays/6/reschedule {}
{"error":"newDate is required (YYYY-MM-DD)"}
< HTTP 400

> GET /api/stays/1/history
[{"id":1,"stayId":1,"oldDate":"2026-12-25","newDate":"2026-12-27","daysBefore":5,"fee":0,"performedOn":"2026-12-20"},{"id":4,"stayId":1,"oldDate":"2026-12-27","newDate":"2026-12-28","daysBefore":7,"fee":0,"performedOn":"2026-12-20"}]
< HTTP 200
```

---

## 4. Bằng chứng chạy thật – Vấn đề 3 (Hoàn tất đơn với PAW10 & Báo cáo theo ngày)

Kiểm chứng chính: #2 PAW10: discount = 10% × 600.000 = 60.000, finalAmount = 600.000 + 90.000 − 60.000 = 630.000;
#11 (1.250.000) PAW10 bị chặn trần 100.000 → finalAmount 1.150.000; PAW10 cho đơn 1 đêm (#6) / mã SALE50 → 400;
không nhập mã → discount 0; sau COMPLETED hoàn tất/huỷ/đổi lịch → 409.
Báo cáo 2026-12-29: 1 đơn hoàn tất (#2) 600.000 / phí 90.000 / giảm 60.000 / thực thu 630.000.
Báo cáo 2026-12-26: SMALL dùng 3/4 (#6, #8, #9; #7 đã COMPLETED), LARGE dùng 2/4 (#3, #10); 1 đơn hoàn tất (#7) 200.000.
Thiếu ngày / 2026-13-01 / 29/12/2026 → 400.

```text
===== VAN DE 3: hoan tat don =====
> POST /api/stays/2/complete {"loyaltyCode":"PAW10"}
{"id":2,"petName":"Bong","ownerName":"Tran Quoc Bao","kennelType":"SMALL","checkInDate":"2026-12-29","nights":3,"totalPrice":600000,"status":"COMPLETED","rescheduleCount":1,"totalFee":90000,"discount":60000,"finalAmount":630000}
< HTTP 200

> POST /api/stays/11/complete {"loyaltyCode":"PAW10"}
{"id":11,"petName":"Rex","ownerName":"Phan Duc Tri","kennelType":"LARGE","checkInDate":"2026-12-30","nights":5,"totalPrice":1250000,"status":"COMPLETED","rescheduleCount":0,"totalFee":0,"discount":100000,"finalAmount":1150000}
< HTTP 200

> POST /api/stays/6/complete {"loyaltyCode":"PAW10"}
{"error":"PAW10 requires a stay of at least 2 nights"}
< HTTP 400

> POST /api/stays/7/complete {"loyaltyCode":"SALE50"}
{"error":"Invalid loyaltyCode"}
< HTTP 400

> POST /api/stays/7/complete
{"id":7,"petName":"Bi","ownerName":"Hoang Duc Anh","kennelType":"SMALL","checkInDate":"2026-12-26","nights":1,"totalPrice":200000,"status":"COMPLETED","rescheduleCount":0,"totalFee":0,"discount":0,"finalAmount":200000}
< HTTP 200

> POST /api/stays/2/complete
{"error":"Only BOOKED stays can be completed (current status: COMPLETED)"}
< HTTP 409

> POST /api/stays/2/cancel
{"error":"Only BOOKED stays can be cancelled (current status: COMPLETED)"}
< HTTP 409

> POST /api/stays/2/reschedule {"newDate":"2026-12-31"}
{"error":"Only BOOKED stays can be rescheduled (current status: COMPLETED)"}
< HTTP 409

> POST /api/stays/999/complete
{"error":"Stay #999 not found"}
< HTTP 404

===== VAN DE 3: bao cao ngay =====
> GET /api/reports/daily?date=2026-12-29
{"date":"2026-12-29","capacity":{"SMALL":{"capacity":4,"used":0,"available":4},"LARGE":{"capacity":4,"used":0,"available":4}},"completedCount":1,"grossRevenue":600000,"totalRescheduleFee":90000,"totalDiscount":60000,"netRevenue":630000}
< HTTP 200

> GET /api/reports/daily?date=2026-12-26
{"date":"2026-12-26","capacity":{"SMALL":{"capacity":4,"used":3,"available":1},"LARGE":{"capacity":4,"used":2,"available":2}},"completedCount":1,"grossRevenue":200000,"totalRescheduleFee":0,"totalDiscount":0,"netRevenue":200000}
< HTTP 200

> GET /api/reports/daily?date=2026-12-30
{"date":"2026-12-30","capacity":{"SMALL":{"capacity":4,"used":0,"available":4},"LARGE":{"capacity":4,"used":0,"available":4}},"completedCount":1,"grossRevenue":1250000,"totalRescheduleFee":0,"totalDiscount":100000,"netRevenue":1150000}
< HTTP 200

> GET /api/reports/daily
{"error":"date is required (YYYY-MM-DD)"}
< HTTP 400

> GET /api/reports/daily?date=2026-13-01
{"error":"date is not a valid calendar date"}
< HTTP 400

> GET /api/reports/daily?date=29/12/2026
{"error":"date must use format YYYY-MM-DD"}
< HTTP 400
```

Kiểm tra trên giao diện React (http://localhost:5173, sau khi chạy script, tải lại trang): bảng hiện đủ 12 đơn với
trạng thái/phí/số lần đổi như trên; "Chi tiết" đơn #1 hiện 2 dòng lịch sử (2026-12-25→2026-12-27, 2026-12-27→2026-12-28);
"Xem báo cáo" 2026-12-26 hiện SMALL 3/1/4, LARGE 2/2/4, 1 đơn, 200.000 / 0 / 0 / 200.000; console không có lỗi.

---

## 5. Phản biện mã agent – Vấn đề 4 (`sample-agent.diff`)

| STT | Vị trí / Đoạn mã lỗi | Hậu quả khi chạy thực tế | Cách sửa đúng |
|---|---|---|---|
| 1 | `cancelStay`: xoá khối `if (stay.getStatus() != StayStatus.BOOKED) throw new ApiException(HttpStatus.CONFLICT, ...)` | Huỷ được cả đơn COMPLETED/CANCELLED (trả 200 thay vì 409). Đơn đã thanh toán bị chuyển sang CANCELLED → biến mất khỏi báo cáo doanh thu (mất số liệu tiền đã thu), vi phạm quy tắc "chỉ huỷ đơn BOOKED". | Giữ lại kiểm tra trạng thái: nếu `status != BOOKED` ném 409 trước khi `setStatus(CANCELLED)`. |
| 2 | `rescheduleStay`: `stayRepository.countByCheckInDateAndStatus(newDate, StayStatus.BOOKED)` | Đếm chung SMALL + LARGE. Ví dụ ngày 2026-12-26 có 4 đơn SMALL BOOKED → đổi đơn LARGE #3 sang ngày này bị 409 sai dù chuồng LARGE còn trống; ngược lại không phản ánh đúng sức chứa từng loại → từ chối khách oan, sai quy tắc "SMALL/LARGE tính riêng". | Đếm theo loại chuồng của đơn: `countByCheckInDateAndKennelTypeAndStatus(newDate, stay.getKennelType(), StayStatus.BOOKED) >= 4` → 409. |
| 3 | `long daysBefore = ChronoUnit.DAYS.between(stay.getCheckInDate(), newDate);` | Tính khoảng cách ngày cũ → ngày mới, không phải số ngày báo trước từ TODAY. Đơn #3 (nhận chuồng hôm nay, phải chịu 30% = 150.000) dời sang 2026-12-26 → daysBefore = 6 → phí 0: mất doanh thu. Dời lùi ngày → số âm → phí 0. Không chặn đơn đã quá ngày nhận chuồng (< 0 ngày phải 409). | `long daysBefore = ChronoUnit.DAYS.between(today, stay.getCheckInDate());` với `today` từ `PAWCARE_TODAY`; nếu `daysBefore < 0` ném 409; rồi tính phí ≥3 → 0, 1–2 → 15%, 0 → 30%. |

Ghi chú thêm khi rà diff: `rescheduleStay` cũng không kiểm `newDate` trùng ngày cũ / trước TODAY (phải 400), không lưu
dòng lịch sử vào MySQL và trả `List.of()` cho `history` — bản cài đặt trong repo đã xử lý các điểm này (`StayService.rescheduleStay`).

---

## 6. Rà soát thay đổi, Build React & Lịch sử Git

```text
$ git log --oneline   (trước commit phiếu nộp bài này)
b612385 Evidence: script chay that cac ca Van de 1-3; profile reset tu tao pawcare_db
f502f57 Frontend: noi React voi API (danh sach, loc, tao, huy, doi lich, lich su, hoan tat, bao cao)
7bd40f8 Backend: API don luu tru, doi lich co phi, hoan tat PAW10, bao cao ngay; mo rong MySQL
1462d9f Docs: quy uoc agent, dac ta va ke hoach PawCare
5bef59f Initial commit: PawCare starter kit (goc truoc khi sua)

$ git diff --stat 5bef59f..HEAD   (từ commit gốc; chỉ đổi tài liệu, backend, init.sql, frontend/src, scripts — không đụng sample-agent.diff, .env)
 pawcare-clinic/AGENTS.md                           |  33 +++
 .../java/com/pawcare/config/TodayProvider.java     |  19 ++
 .../com/pawcare/controller/ReportController.java   |  23 ++
 .../com/pawcare/controller/StayController.java     |  62 +++++
 .../main/java/com/pawcare/dto/CompleteRequest.java |   5 +
 .../java/com/pawcare/dto/CreateStayRequest.java    |   6 +
 .../src/main/java/com/pawcare/dto/DailyReport.java |  16 ++
 .../java/com/pawcare/dto/RescheduleRequest.java    |   5 +
 .../java/com/pawcare/dto/RescheduleResponse.java   |   7 +
 .../java/com/pawcare/exception/ApiException.java   |  16 ++
 .../pawcare/exception/GlobalExceptionHandler.java  |  54 ++++
 .../main/java/com/pawcare/model/KennelType.java    |  16 ++
 .../main/java/com/pawcare/model/RescheduleLog.java |  54 ++++
 .../src/main/java/com/pawcare/model/Stay.java      |  78 ++++++
 .../main/java/com/pawcare/model/StayStatus.java    |   7 +
 .../repository/RescheduleLogRepository.java        |   9 +
 .../com/pawcare/repository/StayRepository.java     |  14 +
 .../main/java/com/pawcare/service/InputParser.java |  67 +++++
 .../java/com/pawcare/service/ReportService.java    |  44 ++++
 .../main/java/com/pawcare/service/StayService.java | 211 +++++++++++++++
 .../main/resources/application-reset.properties    |   6 +
 .../src/main/resources/application.properties      |   4 +
 pawcare-clinic/database/init.sql                   |  17 +-
 pawcare-clinic/docs/plan.md                        |  13 +
 pawcare-clinic/docs/spec.md                        |  52 ++++
 pawcare-clinic/frontend/src/App.jsx                | 285 ++++++++++++++++++---
 pawcare-clinic/frontend/src/api.js                 |  33 +++
 pawcare-clinic/frontend/src/styles.css             |   4 +
 pawcare-clinic/scripts/evidence.sh                 |  87 +++++++
 29 files changed, 1215 insertions(+), 32 deletions(-)

$ git status --short
(không in gì – sạch; .env, backend/build/, backend/.gradle/, frontend/node_modules/, frontend/dist/ bị .gitignore)

$ cd pawcare-clinic/frontend; npm run build
vite v5.4.21 building for production...
✓ 32 modules transformed.
dist/index.html                   0.42 kB │ gzip:  0.28 kB
dist/assets/index-Br8rQ7-q.css    1.09 kB │ gzip:  0.52 kB
dist/assets/index-B9R8U7-r.js   151.66 kB │ gzip: 48.69 kB
✓ built in 427ms
```
