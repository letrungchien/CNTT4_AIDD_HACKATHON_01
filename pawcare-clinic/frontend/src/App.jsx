import { useCallback, useEffect, useState } from "react";
import { api } from "./api.js";

const INITIAL_FORM = {
  petName: "",
  ownerName: "",
  kennelType: "SMALL",
  checkInDate: "2026-12-24",
  nights: 2,
};

const money = (value) => (value === null || value === undefined ? "-" : Number(value).toLocaleString("vi-VN"));

export default function App() {
  const [today, setToday] = useState("...");
  const [stays, setStays] = useState([]);
  const [form, setForm] = useState(INITIAL_FORM);
  const [statusFilter, setStatusFilter] = useState("");
  const [petNameFilter, setPetNameFilter] = useState("");
  const [reportDate, setReportDate] = useState("2026-12-26");
  const [report, setReport] = useState(null);
  const [banner, setBanner] = useState(null);
  const [selected, setSelected] = useState(null); // { stay, history }
  const [newDate, setNewDate] = useState("");
  const [loyaltyCode, setLoyaltyCode] = useState("");

  const showError = (err) => setBanner({ type: "err", text: err.message });
  const showOk = (text) => setBanner({ type: "ok", text });

  const loadStays = useCallback(
    (petName = petNameFilter, status = statusFilter) =>
      api
        .listStays(petName, status)
        .then(setStays)
        .catch(showError),
    [petNameFilter, statusFilter]
  );

  useEffect(() => {
    api
      .health()
      .then((data) => setToday(data.today || "2026-12-20"))
      .catch(() => setBanner({ type: "err", text: "Chưa kết nối được Backend tại cổng 8080." }));
    api.listStays("", "").then(setStays).catch(showError);
  }, []);

  async function refreshSelected(stayId) {
    const history = await api.getHistory(stayId);
    const all = await api.listStays("", "");
    const stay = all.find((s) => s.id === stayId);
    setSelected(stay ? { stay, history } : null);
  }

  async function handleCreate(e) {
    e.preventDefault();
    try {
      const created = await api.createStay({ ...form, nights: Number(form.nights) });
      showOk(`Đã tạo đơn #${created.id} (${created.petName}), tổng tiền ${money(created.totalPrice)} VND.`);
      setForm(INITIAL_FORM);
      await loadStays();
    } catch (err) {
      showError(err);
    }
  }

  async function handleCancel(stay) {
    if (!window.confirm(`Huỷ đơn #${stay.id} (${stay.petName})?`)) return;
    try {
      await api.cancelStay(stay.id);
      showOk(`Đã huỷ đơn #${stay.id}.`);
      await loadStays();
      if (selected?.stay.id === stay.id) await refreshSelected(stay.id);
    } catch (err) {
      showError(err);
    }
  }

  async function openDetail(stay) {
    try {
      const history = await api.getHistory(stay.id);
      setSelected({ stay, history });
      setNewDate("");
      setLoyaltyCode("");
    } catch (err) {
      showError(err);
    }
  }

  async function handleReschedule(e) {
    e.preventDefault();
    const stayId = selected.stay.id;
    try {
      const result = await api.rescheduleStay(stayId, newDate);
      showOk(`Đã đổi đơn #${stayId} sang ${result.stay.checkInDate}, phí lần này ${money(result.fee)} VND.`);
      setSelected({ stay: result.stay, history: result.history });
      await loadStays();
    } catch (err) {
      showError(err);
    }
  }

  async function handleComplete(e) {
    e.preventDefault();
    const stayId = selected.stay.id;
    try {
      const done = await api.completeStay(stayId, loyaltyCode.trim());
      showOk(
        `Đã hoàn tất đơn #${stayId}: giảm ${money(done.discount)} VND, thực thu ${money(done.finalAmount)} VND.`
      );
      await loadStays();
      await refreshSelected(stayId);
    } catch (err) {
      showError(err);
    }
  }

  async function handleReport() {
    try {
      setReport(await api.dailyReport(reportDate));
    } catch (err) {
      setReport(null);
      showError(err);
    }
  }

  return (
    <div>
      <h1>PawCare - Quản lý lịch lưu trú thú cưng</h1>
      <div className="meta">Ngày hệ thống (TODAY): {today}</div>

      {banner && (
        <div className={`banner ${banner.type}`} onClick={() => setBanner(null)}>
          {banner.text}
        </div>
      )}

      <div className="card">
        <h3>Tạo đơn lưu trú mới</h3>
        <form className="form-grid" onSubmit={handleCreate}>
          <input
            placeholder="Tên thú cưng"
            value={form.petName}
            onChange={(e) => setForm({ ...form, petName: e.target.value })}
            required
          />
          <input
            placeholder="Tên chủ nuôi"
            value={form.ownerName}
            onChange={(e) => setForm({ ...form, ownerName: e.target.value })}
            required
          />
          <select value={form.kennelType} onChange={(e) => setForm({ ...form, kennelType: e.target.value })}>
            <option value="SMALL">Chuồng SMALL (200.000/đêm)</option>
            <option value="LARGE">Chuồng LARGE (250.000/đêm)</option>
          </select>
          <input
            type="date"
            value={form.checkInDate}
            onChange={(e) => setForm({ ...form, checkInDate: e.target.value })}
            required
          />
          <input
            type="number"
            min="1"
            max="30"
            value={form.nights}
            onChange={(e) => setForm({ ...form, nights: e.target.value })}
            required
          />
          <button type="submit">Đặt lịch</button>
        </form>
      </div>

      <div className="card">
        <h3>Danh sách đơn lưu trú</h3>
        <form
          className="filter-row"
          onSubmit={(e) => {
            e.preventDefault();
            loadStays();
          }}
        >
          <input
            placeholder="Tìm theo tên thú cưng..."
            value={petNameFilter}
            onChange={(e) => setPetNameFilter(e.target.value)}
          />
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="">Tất cả trạng thái</option>
            <option value="BOOKED">BOOKED</option>
            <option value="CANCELLED">CANCELLED</option>
            <option value="COMPLETED">COMPLETED</option>
          </select>
          <button type="submit">Lọc</button>
          <button
            type="button"
            className="secondary"
            onClick={() => {
              setPetNameFilter("");
              setStatusFilter("");
              loadStays("", "");
            }}
          >
            Bỏ lọc
          </button>
        </form>

        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Thú cưng</th>
              <th>Chủ nuôi</th>
              <th>Chuồng</th>
              <th>Ngày nhận</th>
              <th>Số đêm</th>
              <th>Tổng tiền</th>
              <th>Phí đổi</th>
              <th>Số lần đổi</th>
              <th>Trạng thái</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {stays.length === 0 ? (
              <tr>
                <td colSpan="11">Không có đơn nào.</td>
              </tr>
            ) : (
              stays.map((stay) => (
                <tr key={stay.id}>
                  <td>{stay.id}</td>
                  <td>{stay.petName}</td>
                  <td>{stay.ownerName}</td>
                  <td>{stay.kennelType}</td>
                  <td>{stay.checkInDate}</td>
                  <td>{stay.nights}</td>
                  <td>{money(stay.totalPrice)}</td>
                  <td>{money(stay.totalFee || 0)}</td>
                  <td>{stay.rescheduleCount || 0}</td>
                  <td>{stay.status}</td>
                  <td className="actions">
                    <button type="button" className="secondary" onClick={() => openDetail(stay)}>
                      Chi tiết
                    </button>
                    {stay.status === "BOOKED" && (
                      <button type="button" onClick={() => handleCancel(stay)}>
                        Huỷ
                      </button>
                    )}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {selected && (
        <div className="card">
          <h3>
            Đơn #{selected.stay.id} – {selected.stay.petName} ({selected.stay.kennelType}, {selected.stay.status})
          </h3>
          <div className="meta">
            Ngày nhận {selected.stay.checkInDate} · {selected.stay.nights} đêm · Tổng tiền{" "}
            {money(selected.stay.totalPrice)} · Phí đổi {money(selected.stay.totalFee)} · Đã đổi{" "}
            {selected.stay.rescheduleCount}/2 lần · Giảm giá {money(selected.stay.discount)} · Thực thu{" "}
            {money(selected.stay.finalAmount)}
          </div>
          {selected.stay.status === "BOOKED" && (
            <div className="filter-row">
              <form className="filter-row" onSubmit={handleReschedule}>
                <input type="date" value={newDate} onChange={(e) => setNewDate(e.target.value)} required />
                <button type="submit">Đổi ngày nhận chuồng</button>
              </form>
              <form className="filter-row" onSubmit={handleComplete}>
                <input
                  placeholder="Mã ưu đãi (tuỳ chọn)"
                  value={loyaltyCode}
                  onChange={(e) => setLoyaltyCode(e.target.value)}
                />
                <button type="submit">Hoàn tất & thanh toán</button>
              </form>
            </div>
          )}
          <h4>Lịch sử đổi lịch</h4>
          <table>
            <thead>
              <tr>
                <th>Lần</th>
                <th>Ngày cũ</th>
                <th>Ngày mới</th>
                <th>Số ngày báo trước</th>
                <th>Phí</th>
                <th>Ngày thực hiện</th>
              </tr>
            </thead>
            <tbody>
              {selected.history.length === 0 ? (
                <tr>
                  <td colSpan="6">Chưa đổi lịch lần nào.</td>
                </tr>
              ) : (
                selected.history.map((log, index) => (
                  <tr key={log.id}>
                    <td>{index + 1}</td>
                    <td>{log.oldDate}</td>
                    <td>{log.newDate}</td>
                    <td>{log.daysBefore}</td>
                    <td>{money(log.fee)}</td>
                    <td>{log.performedOn}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
          <button type="button" className="secondary" onClick={() => setSelected(null)}>
            Đóng
          </button>
        </div>
      )}

      <div className="card">
        <h3>Báo cáo công suất và doanh thu theo ngày</h3>
        <div className="filter-row">
          <input type="date" value={reportDate} onChange={(e) => setReportDate(e.target.value)} />
          <button type="button" onClick={handleReport}>
            Xem báo cáo
          </button>
        </div>
        {report && (
          <div>
            <table>
              <thead>
                <tr>
                  <th>Loại chuồng ({report.date})</th>
                  <th>Đã dùng (BOOKED)</th>
                  <th>Còn trống</th>
                  <th>Tổng chỗ</th>
                </tr>
              </thead>
              <tbody>
                {Object.entries(report.capacity).map(([type, c]) => (
                  <tr key={type}>
                    <td>{type}</td>
                    <td>{c.used}</td>
                    <td>{c.available}</td>
                    <td>{c.capacity}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            <table>
              <tbody>
                <tr>
                  <th>Số đơn hoàn tất</th>
                  <td>{report.completedCount}</td>
                </tr>
                <tr>
                  <th>Doanh thu gốc (Σ totalPrice)</th>
                  <td>{money(report.grossRevenue)}</td>
                </tr>
                <tr>
                  <th>Tổng phí đổi lịch (Σ totalFee)</th>
                  <td>{money(report.totalRescheduleFee)}</td>
                </tr>
                <tr>
                  <th>Tổng giảm giá (Σ discount)</th>
                  <td>{money(report.totalDiscount)}</td>
                </tr>
                <tr>
                  <th>Doanh thu thực thu (Σ finalAmount)</th>
                  <td>{money(report.netRevenue)}</td>
                </tr>
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
