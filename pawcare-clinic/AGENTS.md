# AGENTS.md – Quy ước dự án PawCare cho coding agent

Ứng dụng nội bộ quản lý lịch lưu trú thú cưng. Backend Java 17 + Spring Boot 3 (Gradle) + MySQL 8 (cổng 8080),
Frontend React + Vite (cổng 5173, proxy `/api` sang 8080).

## Lệnh (chạy được, dùng để kiểm chứng)
- Nạp lại dữ liệu mẫu: `Get-Content database/init.sql | mysql -u root -p` (macOS: `mysql -u root -p < database/init.sql`)
  hoặc chạy backend với profile `reset`: `gradle bootRun --args="--spring.profiles.active=reset"`
- Chạy backend: `cd backend; $env:PAWCARE_TODAY="2026-12-20"; gradle bootRun` → `GET http://localhost:8080/api/health`
  phải trả `{"ok":true,"today":"2026-12-20"}`
- Biên dịch backend: `cd backend; gradle compileJava` (phải `BUILD SUCCESSFUL`)
- Build frontend: `cd frontend; npm run build` (phải không lỗi)
- Bằng chứng API: `bash scripts/evidence.sh` (cần backend đang chạy trên dữ liệu mẫu vừa nạp lại)

## Quy ước mã
- Mọi tên tệp, lớp, biến, hàm, cột mới bằng tiếng Anh có nghĩa. Cột MySQL snake_case, trường JSON camelCase.
- Phân tầng: `model` (Entity, enum) → `repository` (Spring Data JPA) → `service` (toàn bộ nghiệp vụ) → `controller` (chỉ nhận/trả HTTP).
- Lỗi nghiệp vụ ném `ApiException(HttpStatus, message)`; `GlobalExceptionHandler` trả JSON đúng một dạng `{ "error": "..." }`.
  400 = đầu vào sai; 404 = không có đơn; 409 = trái trạng thái/sức chứa/giới hạn.
- Ngày hôm nay chỉ lấy từ `TodayProvider` (đọc `pawcare.today` ← `PAWCARE_TODAY`, mặc định `2026-12-20`).
  Cấm `LocalDate.now()` trong `service`/`controller`.
- Ngày đầu vào chỉ nhận đúng `YYYY-MM-DD` và ngày lịch có thật (parse STRICT; `2026-02-31` là sai).
- Tiền là số nguyên VND (`int`); làm tròn bằng `Math.round`.
- Hằng số nghiệp vụ đặt một chỗ trong service: sức chứa 4 đơn BOOKED/ngày/loại chuồng, giá SMALL 200.000, LARGE 250.000,
  tối đa 2 lần đổi lịch, PAW10 = 10% (đơn ≥ 2 đêm, trần 100.000).
- Không xoá dòng dữ liệu đơn; huỷ/hoàn tất chỉ đổi `status`.

## Không được làm
- Không mở, không in, không commit `.env` (bí mật). Backend tự nạp `.env` qua `spring.config.import`.
- Không commit `backend/build/`, `backend/.gradle/`, `frontend/node_modules/`, `frontend/dist/`.
- Không sửa `sample-agent.diff`; không đổi mốc `PAWCARE_TODAY` mặc định; không đổi 9 đơn mẫu trong `init.sql`.
- Không thêm thư viện ngoài danh sách đang có trong `build.gradle` / `package.json`.
- Không báo "xong" nếu chưa chạy `gradle compileJava`, `npm run build` và `scripts/evidence.sh` thật.
