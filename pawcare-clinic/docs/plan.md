# Kế hoạch triển khai (mỗi bước có lệnh kiểm chứng)

| Bước | Việc | Tệp chính | Kiểm chứng |
|---|---|---|---|
| 1 | Commit gốc bộ khung | toàn bộ starter | `git log --oneline` có commit gốc; `git status` không có `.env` |
| 2 | Quy ước, đặc tả, kế hoạch | `AGENTS.md`, `docs/spec.md`, `docs/plan.md` | đọc lại đủ quy tắc + biên + ngoài phạm vi |
| 3 | Mở rộng MySQL | `database/init.sql` (cột `reschedule_count, total_fee, discount, final_amount`; bảng `reschedule_logs`) | nạp lại init.sql, vẫn 9 đơn mẫu |
| 4 | Entity, Repository, TodayProvider, ApiException + handler | `model/`, `repository/`, `config/`, `exception/` | `gradle compileJava` |
| 5 | Vấn đề 1: list/lọc, tạo, huỷ | `StayService`, `StayController` | evidence: `" milo "`, status sai 400, đầy 4 SMALL 409, huỷ đơn đã huỷ 409 |
| 6 | Vấn đề 2: đổi lịch + lịch sử | `StayService.rescheduleStay`, `RescheduleLog` | evidence: phí 0/15%/30%, lần 3 409, đầy 409, 400 các ngày sai |
| 7 | Vấn đề 3: hoàn tất + báo cáo | `StayService.completeStay`, `ReportService`, `ReportController` | evidence: #2 PAW10, mã sai/đơn 1 đêm 400, báo cáo 2026-12-29, 2026-12-26 |
| 8 | Nối React | `frontend/src/App.jsx`, `api.js` | `npm run build`; thao tác trên UI, tải lại trang dữ liệu còn |
| 9 | Bằng chứng & phản biện diff | `scripts/evidence.sh`, `submission.md` | kết quả chạy thật dán vào submission; `git diff --stat` chỉ trong phạm vi |
