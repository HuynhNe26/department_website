import { useEffect, useState } from 'react';
import { api } from '../../lib/api.js';
import { currency } from '../../lib/format.js';
import { SectionCard } from '../../components/SectionCard.jsx';

const initialRoom = {
  code: '',
  floorNumber: 1,
  areaSquareMeters: 20,
  monthlyRent: 2500000,
  depositAmount: 2500000,
  maxOccupants: 2,
  status: 'VACANT',
  note: '',
};

export function AdminRoomsPage() {
  const [rooms, setRooms] = useState([]);
  const [roomForm, setRoomForm] = useState(initialRoom);

  const loadRooms = () => {
    api.get('/api/admin/rooms')
      .then(({ data }) => setRooms(data))
      .catch(() => {});
  };

  useEffect(() => {
    loadRooms();
  }, []);

  const createRoom = async (event) => {
    event.preventDefault();
    await api.post('/api/admin/rooms', roomForm);
    setRoomForm(initialRoom);
    loadRooms();
  };

  return (
    <>
      <SectionCard title="Tạo phòng mới" subtitle="Thiết lập nhanh">
        <form className="grid-form" onSubmit={createRoom}>
          <label>
            Mã phòng
            <input value={roomForm.code} onChange={(event) => setRoomForm((current) => ({ ...current, code: event.target.value }))} />
          </label>
          <label>
            Tầng
            <input type="number" value={roomForm.floorNumber} onChange={(event) => setRoomForm((current) => ({ ...current, floorNumber: Number(event.target.value) }))} />
          </label>
          <label>
            Diện tích
            <input type="number" value={roomForm.areaSquareMeters} onChange={(event) => setRoomForm((current) => ({ ...current, areaSquareMeters: Number(event.target.value) }))} />
          </label>
          <label>
            Tiền thuê
            <input type="number" value={roomForm.monthlyRent} onChange={(event) => setRoomForm((current) => ({ ...current, monthlyRent: Number(event.target.value) }))} />
          </label>
          <label>
            Tiền cọc
            <input type="number" value={roomForm.depositAmount} onChange={(event) => setRoomForm((current) => ({ ...current, depositAmount: Number(event.target.value) }))} />
          </label>
          <label>
            Sức chứa
            <input type="number" value={roomForm.maxOccupants} onChange={(event) => setRoomForm((current) => ({ ...current, maxOccupants: Number(event.target.value) }))} />
          </label>
          <label>
            Trạng thái
            <select value={roomForm.status} onChange={(event) => setRoomForm((current) => ({ ...current, status: event.target.value }))}>
              <option value="VACANT">VACANT</option>
              <option value="OCCUPIED">OCCUPIED</option>
              <option value="MAINTENANCE">MAINTENANCE</option>
            </select>
          </label>
          <label className="full-span">
            Ghi chú
            <textarea rows={3} value={roomForm.note} onChange={(event) => setRoomForm((current) => ({ ...current, note: event.target.value }))} />
          </label>
          <button className="primary-button" type="submit">Lưu phòng</button>
        </form>
      </SectionCard>

      <SectionCard title="Danh sách phòng" subtitle="Dùng cho máy tính bảng và desktop">
        <div className="table-shell">
          <table>
            <thead>
              <tr>
                <th>Mã</th>
                <th>Tầng</th>
                <th>Diện tích</th>
                <th>Thuê tháng</th>
                <th>Tiền cọc</th>
                <th>Trạng thái</th>
              </tr>
            </thead>
            <tbody>
              {rooms.map((room) => (
                <tr key={room.id}>
                  <td>{room.code}</td>
                  <td>{room.floorNumber}</td>
                  <td>{room.areaSquareMeters} m²</td>
                  <td>{currency(room.monthlyRent)}</td>
                  <td>{currency(room.depositAmount)}</td>
                  <td>{room.status}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </SectionCard>
    </>
  );
}
