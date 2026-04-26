import { useEffect, useState } from 'react';
import { api } from '../../lib/api.js';
import { currency, monthLabel } from '../../lib/format.js';
import { SectionCard } from '../../components/SectionCard.jsx';

const initialUtility = {
  roomId: '',
  userId: '',
  billingMonth: new Date().toISOString().slice(0, 10),
  electricityPrevious: 0,
  electricityCurrent: 0,
  electricityUnitPrice: 3500,
  waterPrevious: 0,
  waterCurrent: 0,
  waterUnitPrice: 18000,
  electricityImage: null,
  waterImage: null,
};

export function AdminOperationsPage() {
  const [month, setMonth] = useState(new Date().toISOString().slice(0, 10));
  const [utilityForm, setUtilityForm] = useState(initialUtility);
  const [utilities, setUtilities] = useState([]);
  const [payments, setPayments] = useState([]);
  const [incidents, setIncidents] = useState([]);

  const loadData = async (selectedMonth = month) => {
    const [utilitiesResponse, paymentsResponse, incidentsResponse] = await Promise.all([
      api.get('/api/admin/utilities', { params: { month: selectedMonth } }),
      api.get('/api/admin/payments', { params: { month: selectedMonth } }),
      api.get('/api/admin/incidents'),
    ]);
    setUtilities(utilitiesResponse.data);
    setPayments(paymentsResponse.data);
    setIncidents(incidentsResponse.data);
  };

  useEffect(() => {
    loadData();
  }, []);

  const submitUtility = async (event) => {
    event.preventDefault();
    const formData = new FormData();
    Object.entries(utilityForm).forEach(([key, value]) => {
      if (value !== null && value !== '') {
        formData.append(key, value);
      }
    });
    await api.post('/api/admin/utilities', formData);
    setUtilityForm(initialUtility);
    loadData();
  };

  return (
    <>
      <SectionCard title="Ghi nhận điện nước theo tháng" subtitle="Upload ảnh công tơ và tạo phiếu thu tự động">
        <form className="grid-form" onSubmit={submitUtility}>
          <label>
            Room ID
            <input value={utilityForm.roomId} onChange={(event) => setUtilityForm((current) => ({ ...current, roomId: event.target.value }))} />
          </label>
          <label>
            User ID
            <input value={utilityForm.userId} onChange={(event) => setUtilityForm((current) => ({ ...current, userId: event.target.value }))} />
          </label>
          <label>
            Tháng
            <input type="date" value={utilityForm.billingMonth} onChange={(event) => setUtilityForm((current) => ({ ...current, billingMonth: event.target.value }))} />
          </label>
          <label>
            Điện cũ
            <input type="number" value={utilityForm.electricityPrevious} onChange={(event) => setUtilityForm((current) => ({ ...current, electricityPrevious: Number(event.target.value) }))} />
          </label>
          <label>
            Điện mới
            <input type="number" value={utilityForm.electricityCurrent} onChange={(event) => setUtilityForm((current) => ({ ...current, electricityCurrent: Number(event.target.value) }))} />
          </label>
          <label>
            Đơn giá điện
            <input type="number" value={utilityForm.electricityUnitPrice} onChange={(event) => setUtilityForm((current) => ({ ...current, electricityUnitPrice: Number(event.target.value) }))} />
          </label>
          <label>
            Nước cũ
            <input type="number" value={utilityForm.waterPrevious} onChange={(event) => setUtilityForm((current) => ({ ...current, waterPrevious: Number(event.target.value) }))} />
          </label>
          <label>
            Nước mới
            <input type="number" value={utilityForm.waterCurrent} onChange={(event) => setUtilityForm((current) => ({ ...current, waterCurrent: Number(event.target.value) }))} />
          </label>
          <label>
            Đơn giá nước
            <input type="number" value={utilityForm.waterUnitPrice} onChange={(event) => setUtilityForm((current) => ({ ...current, waterUnitPrice: Number(event.target.value) }))} />
          </label>
          <label>
            Ảnh điện
            <input type="file" accept="image/*" onChange={(event) => setUtilityForm((current) => ({ ...current, electricityImage: event.target.files?.[0] ?? null }))} />
          </label>
          <label>
            Ảnh nước
            <input type="file" accept="image/*" onChange={(event) => setUtilityForm((current) => ({ ...current, waterImage: event.target.files?.[0] ?? null }))} />
          </label>
          <button className="primary-button" type="submit">Lưu kỳ sử dụng</button>
        </form>
      </SectionCard>

      <SectionCard
        title="Tiền điện nước và phiếu thu"
        subtitle="Thống kê theo tháng"
        actions={(
          <input
            className="inline-date"
            type="date"
            value={month}
            onChange={(event) => {
              setMonth(event.target.value);
              loadData(event.target.value);
            }}
          />
        )}
      >
        <div className="two-column">
          <div className="table-shell">
            <table>
              <thead>
                <tr>
                  <th>Tháng</th>
                  <th>Điện</th>
                  <th>Nước</th>
                  <th>Tổng</th>
                </tr>
              </thead>
              <tbody>
                {utilities.map((item) => (
                  <tr key={item.id}>
                    <td>{monthLabel(item.billingMonth)}</td>
                    <td>{item.electricityUsage} kWh</td>
                    <td>{item.waterUsage} m³</td>
                    <td>{currency(item.totalCost)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="table-shell">
            <table>
              <thead>
                <tr>
                  <th>Tháng</th>
                  <th>Số tiền</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody>
                {payments.map((item) => (
                  <tr key={item.id}>
                    <td>{monthLabel(item.billingMonth)}</td>
                    <td>{currency(item.amount)}</td>
                    <td>{item.status}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </SectionCard>

      <SectionCard title="Sự cố cần xử lý" subtitle="Các báo cáo từ cư dân">
        <div className="table-shell">
          <table>
            <thead>
              <tr>
                <th>Tiêu đề</th>
                <th>Mức độ</th>
                <th>Trạng thái</th>
                <th>Mô tả</th>
              </tr>
            </thead>
            <tbody>
              {incidents.map((item) => (
                <tr key={item.id}>
                  <td>{item.title}</td>
                  <td>{item.priority}</td>
                  <td>{item.status}</td>
                  <td>{item.description}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </SectionCard>
    </>
  );
}
