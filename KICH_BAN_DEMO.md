# KICH BAN DEMO TU DAU DEN CUOI (END-TO-END)

## 1) Muc tieu demo
- Chay duoc luong day du 3 vai tro: Employee -> Admin -> Support -> Employee/Admin.
- Chung minh cac chuc nang bat buoc hoat dong on.
- Chung minh 3 tinh nang nang cao da lam:
  - Thong bao (console + log + thong bao theo user)
  - Bao cao chi phi
  - Phan tich su dung phong

---

## 2) Chuan bi truoc demo (5-10 phut)

### 2.1. Chuan bi DB
- DB: `booking`
- Da chay file: `db/schema.sql`

Neu can reset de demo sach (chi giu admin), chay nhanh SQL sau:

```sql
USE booking;
START TRANSACTION;
DELETE FROM booking_details;
DELETE FROM bookings;
DELETE FROM notifications;
DELETE FROM rooms;
DELETE FROM equipments;
DELETE FROM services;
DELETE FROM users WHERE username <> 'admin';
COMMIT;
```

### 2.2. Tai khoan demo
- Admin mac dinh:
  - Username: `admin`
  - Password: `admin123` (neu ban dang dung hash seed tu schema)

- Se tao them trong luc demo:
  - 1 tai khoan Support
  - 1 tai khoan Employee (dang ky moi)

---

## 3) Kich ban demo chuan (de trinh bay)

## PHAN A - ADMIN CHUAN BI DU LIEU NEN

### A1. Dang nhap Admin
1. Mo chuong trinh, chon `2. Dang nhap`.
2. Nhap user/pass admin.
3. Ket qua mong doi:
   - Vao `MENU QUAN TRI`.

### A2. Tao phong hop
1. Chon `1. Quan ly phong hop` -> `1. Them phong`.
2. Nhap du lieu mau:
   - Ten phong: `A101`
   - Suc chua: `12`
   - Vi tri: `Tang 1`
   - Thiet bi co dinh: `TV 65 inch, HDMI`
3. Lam them 1 phong nua:
   - `B201`, `20`, `Tang 2`, `Projector, Mic`
4. Ket qua mong doi:
   - In thong bao tao thanh cong + ma phong.

### A3. Tao thiet bi
1. Chon `2. Quan ly thiet bi` -> `1. Them thiet bi`.
2. Nhap du lieu mau:
   - `May chieu di dong`, Tong `5`, Kha dung `5`, Tinh trang `HOAT_DONG`
   - `Loa di dong`, Tong `8`, Kha dung `8`, Tinh trang `HOAT_DONG`
3. Ket qua mong doi:
   - Tao thanh cong, co ma thiet bi.

### A4. Tao dich vu
1. Chon `3. Quan ly dich vu`.
2. Them lan luot:
   - `Nuoc suoi`, `5000`
   - `Tra`, `7000`
   - `Banh ngot`, `15000`
3. Ket qua mong doi:
   - Hien bang danh sach dich vu.

### A5. Tao tai khoan Support
1. Chon `5. Tao tai khoan ho tro/quan tri`.
2. Nhap:
   - Vai tro: `SUPPORT`
   - Username: `support01`
   - Password: `123456`
   - Ho ten: `Nguyen Support`
   - Email: `support01@company.local`
   - Phong ban: `Office`
   - So dien thoai noi bo: `1001`
3. Ket qua mong doi:
   - Tao thanh cong.

---

## PHAN B - EMPLOYEE DANG KY + DAT PHONG

### B1. Dang ky Employee
1. Dang xuat Admin -> man hinh chinh.
2. Chon `1. Dang ky (Employee)`.
3. Nhap:
   - Username: `employee01`
   - Password: `123456`
   - Ho ten: `Tran Employee`
   - Email: `employee01@company.local`
   - Phong ban: `IT`
   - So noi bo: `2001`
4. Ket qua mong doi:
   - Dang ky thanh cong.

### B2. Employee dat phong
1. Dang nhap bang `employee01`.
2. Chon `1. Dat phong hop`.
3. Chon phong (vi du `A101`).
4. Nhap thoi gian (NHO nhap tuong lai):
   - Bat dau: `2026-06-25 09:00`
   - Ket thuc: `2026-06-25 11:00`
5. So nguoi tham gia: `8`
6. Ghi chu: `Hop sprint planning`
7. Thiet bi can muon: `1:1` (vd ma 1 la may chieu)
8. Dich vu di kem: `1:10,2:5`
9. Ket qua mong doi:
   - Tao booking thanh cong, trang thai `PENDING`.
   - Employee co thong bao moi.

### B3. Employee xem lich va thong bao
1. Chon `2. Xem lich cua toi`.
2. Kiem tra booking vua tao dang `PENDING`.
3. Chon `5. Xem thong bao cua toi`.
4. Ket qua mong doi:
   - Co thong bao da tao booking.

---

## PHAN C - ADMIN DUYET VA PHAN CONG SUPPORT

### C1. Admin duyet booking
1. Dang xuat Employee, dang nhap lai Admin.
2. Chon `4. Duyet/Tu choi booking`.
3. Chon booking `PENDING` vua tao.
4. Chon `1. Duyet`.
5. Chon support id cua `support01`.
6. Ghi chu: `Da duyet`.
7. Ket qua mong doi:
   - Booking -> `APPROVED`.
   - Employee nhan thong bao da duyet.
   - Support nhan thong bao duoc phan cong.

### C2. Admin xem thong bao
1. Chon `7. Xem thong bao cua toi`.
2. Ket qua mong doi:
   - Co lich su thong bao he thong (neu co).

---

## PHAN D - SUPPORT CAP NHAT TRANG THAI CHUAN BI

### D1. Dang nhap Support
1. Dang xuat Admin, dang nhap `support01`.
2. Chon `1. Xem lich duoc phan cong`.
3. Ket qua mong doi:
   - Thay booking vua duoc gan.

### D2. Cap nhat trang thai
1. Chon `2. Cap nhat trang thai chuan bi`.
2. Chon booking id.
3. Chon lan 1: `1. Dang chuan bi`.
4. Chon lan 2: `2. San sang`.
5. Ket qua mong doi:
   - Trang thai preparation doi dung.
   - Employee nhan thong bao cap nhat trang thai.

---

## PHAN E - EMPLOYEE XAC NHAN KET QUA

### E1. Dang nhap lai Employee
1. Chon `2. Xem lich cua toi`.
2. Ket qua mong doi:
   - Booking da `APPROVED`, preparation la `READY`.

### E2. Xem thong bao
1. Chon `5. Xem thong bao cua toi`.
2. Ket qua mong doi:
   - Co cac thong bao: tao booking, da duyet, cap nhat trang thai.

---

## PHAN F - ADMIN DEMO BAO CAO + PHAN TICH (3 TINH NANG NANG CAO)

### F1. Bao cao chi phi theo phong ban
1. Dang nhap Admin -> chon `6. Bao cao chi phi & phan tich su dung phong`.
2. Nhap ky: `06/2026`.
3. Chon `1. Bao cao chi phi theo phong ban`.
4. Ket qua mong doi:
   - Hien bang phong ban, so cuoc hop, tong chi phi.

### F2. Chi tiet chi phi theo booking
1. O cung menu bao cao, chon `2`.
2. Ket qua mong doi:
   - Hien booking + dich vu + thanh tien.

### F3. Phan tich su dung phong
1. Chon `3` (theo gio), `4` (theo ngay), `5` (theo phong).
2. Ket qua mong doi:
   - Co bang thong ke ro rang.
   - Co phong dung nhieu nhat/it nhat.

### F4. Hoi xem tiep bao cao
1. Sau moi bao cao, he thong hoi:
   - `1. Co | 0. Khong`
2. Ket qua mong doi:
   - `1` -> xem tiep
   - `0` -> quay lai menu Admin

---

## 4) Demo nhanh nhanh (neu bi gio han thoi gian)
- A1, A2, A3, A4, A5 (tao du lieu nen)
- B2 (Employee dat booking)
- C1 (Admin duyet + gan support)
- D2 (Support set READY)
- E1, E2 (Employee xem ket qua + thong bao)
- F1 + F3 (bao cao chi phi + phan tich su dung)

Tong 10-15 phut la dep.

---

## 5) Cac loi thuong gap va cach xu ly khi demo
- Loi "dat lich trong qua khu": doi gio sang thoi diem tuong lai.
- Loi trung lich phong: doi khung gio hoac doi phong.
- Loi vuot suc chua: giam so nguoi hoac chon phong lon hon.
- Khong co du lieu bao cao: kiem tra da co booking APPROVED trong thang da nhap.
- Khong thay thong bao: kiem tra da thuc hien hanh dong tao thong bao (tao booking, duyet, cap nhat).

---

## 6) Cau ket khi bao ve (goi y)
"He thong da hoan thanh day du luong bat buoc theo SRS: xac thuc phan quyen, CRUD tai nguyen, dat phong, duyet va phan cong, support cap nhat trang thai. Ngoai ra da bo sung 3 tinh nang nang cao: thong bao theo user, bao cao chi phi va phan tich su dung phong hop." 

