# Bài 3 — Critical Section

## Roadmap

Thuộc [A.RoadMap.md](../A.RoadMap.md):

- 3.6 Critical Section

Outcome Phase 3: ✔ Biết vùng nguy hiểm của chương trình.

Bài trước: [Bai2_Mutable_vs_Immutable_GhiChu.md](Bai2_Mutable_vs_Immutable_GhiChu.md).
Bài liên quan: [Bai3_Synchronized.java](../Phase05_Synchronization/Bai3_Synchronized.java), [BAi4_SHARED_MEMORY.md](BAi4_SHARED_MEMORY.md).

---

## 1. Ví dụ đời thường

Cả văn phòng dùng chung 1 cái máy photocopy (shared mutable state). Mỗi người trước khi photo phải: (1) chuẩn bị tài liệu tại bàn riêng — việc này ai làm việc nấy, không đụng ai; (2) tới máy photo bấm nút — đúng lúc này mới cần xếp hàng, vì máy chỉ 1 cái.

**Critical Section** = đúng đoạn (2) — đoạn PHẢI xếp hàng vì đụng vào tài nguyên chung. Đoạn (1) không cần xếp hàng, ai làm việc đó cũng được, làm song song thoải mái.

Nếu bắt cả phòng phải xếp hàng ngay từ lúc CHUẨN BỊ tài liệu (dù chưa cần máy photo) → lãng phí, cả phòng chờ nhau không cần thiết.

---

## 2. Critical Section là gì?

**Critical Section** là đoạn code DUY NHẤT thật sự đụng vào **shared mutable state** — đoạn này cần bảo vệ (khóa) để tránh race. Phần code còn lại trong cùng method, nếu chỉ dùng local variable, KHÔNG cần bảo vệ.

```java
void xuLy() {
    // (1) khong dung shared state -> KHONG can khoa
    int ketQua = tinhToanPhuTap();

    // (2) CRITICAL SECTION - dung shared state -> can khoa
    synchronized (LOCK) {
        soLuotThamGia++;
    }
}
```

---

## 3. Nguyên tắc: khóa CÀNG NHỎ càng tốt

Khóa (`synchronized`, `Lock`) làm thread khác phải chờ. Khóa càng RỘNG (bọc cả đoạn code không cần bảo vệ) → thread khác chờ càng LÂU, dù phần đó có bảo vệ hay không cũng chẳng ảnh hưởng đến tính đúng đắn.

Nguyên tắc vàng: **chỉ khóa đúng phần đụng vào shared state, không hơn không kém.**

---

## 4. Bằng chứng qua code (Bai3_CriticalSection.java)

2 cách xử lý cùng logic, 100 thread:

| Cách | Khóa | Kết quả | Thời gian |
|---|---|---|---|
| `xuLyKhoaCaMethod()` | `synchronized` phủ CẢ method (kể cả đoạn chuẩn bị không liên quan) | Đúng (100) | ~308ms |
| `xuLyChiKhoaCriticalSection()` | `synchronized` CHỈ bọc `soLuotThamGia++` | Đúng (100) | ~20ms |

Cả 2 đều ĐÚNG (vì đều bảo vệ đủ chỗ cần) — nhưng cách khóa cả method chậm hơn ~15 lần vì bắt thread khác chờ cả đoạn tính toán không cần bảo vệ.

---

## 5. So với Node.js

Node.js không có "critical section" theo nghĩa lock, vì chỉ 1 thread chạy code JS tại 1 thời điểm — không ai chen được vào giữa 2 dòng code đồng bộ. Khái niệm gần giống nhất là race giữa các `async`/callback khi có `await` xen giữa (interleaving ở tầng event loop), nhưng cơ chế hoàn toàn khác cấp độ CPU-thread như Java.

---

## 6. Sai lầm phổ biến

### Sai lầm 1: Khóa cả method cho "chắc ăn"

```java
public synchronized void xuLyDonHang() {
    validate();      // khong dung shared state
    tinhTongTien();   // khong dung shared state
    tongDonHang++;    // CHI dong nay moi can khoa
    guiEmail();       // khong dung shared state, co the RAT CHAM (goi network)
}
```

Nếu `guiEmail()` gọi network chậm, TOÀN BỘ method bị khóa trong lúc đó → mọi thread khác đứng hình chờ, dù chẳng liên quan gì tới việc gửi email.

### Sai lầm 2: Khóa quá nhỏ, BỎ SÓT 1 phần Critical Section thật sự

```java
synchronized (LOCK) { tongTien++; }
soLanGiaoDich++; // QUEN khoa dong nay -> van con race o day!
```

Phải xác định ĐỦ và ĐÚNG những dòng nào đụng shared state — thiếu 1 dòng vẫn còn race, dù trông có vẻ "đã khóa rồi".

### Sai lầm 3: Tưởng critical section càng lớn càng an toàn

Sai — an toàn phụ thuộc vào việc khóa ĐÚNG chỗ cần, không phụ thuộc kích thước khóa. Khóa lớn hơn cần thiết chỉ tổn hại performance, không tăng thêm độ an toàn.

---

## 7. Mapping với game server

```text
xuLyBanTrung(request) {
    parseRequest(...)          // rieng, khong dung shared -> khong khoa
    tinhSatThuong(...)         // rieng, khong dung shared -> khong khoa

    synchronized (canLock) {   // CRITICAL SECTION that su
        ca.hp -= satThuong;
        if (ca.hp <= 0) worldMap.remove(ca.id);
    }

    ghiLog(...)                // rieng, khong dung shared -> khong khoa
}
```

Nếu khóa nguyên hàm `xuLyBanTrung`, mọi request bắn cá của MỌI người chơi trong phòng phải xếp hàng chờ nhau — kể cả lúc chỉ đang parse request hay ghi log, hoàn toàn không cần thiết. Server sẽ lag rõ rệt khi đông người chơi.

---

## 8. Trade-off

| Cách | Ưu | Nhược |
|---|---|---|
| Khóa cả method | Dễ viết, khó bỏ sót chỗ cần bảo vệ | Chậm, giữ lock lâu không cần thiết, dễ nghẽn khi nhiều thread |
| Khóa đúng Critical Section | Nhanh, thread khác chờ ít | Dễ bỏ sót nếu xác định sai phạm vi shared state |

---

## 9. Chạy bài

```bash
java Phase03_SharedMemory/Bai3_CriticalSection.java
```

---

## 10. Cần nhớ

```text
Critical Section = doan code DUY NHAT dung shared mutable state
Truoc/sau doan do, neu chi dung local var -> KHONG can khoa
Khoa CANG NHO cang tot -> thread khac cho it hon -> nhanh hon
Khoa thieu 1 dong dung shared state -> van con race, du trong co ve "co khoa"
```

---

## 11. Tự nghịch

1. Tăng số vòng lặp `2_000_000` lên `10_000_000`, xem chênh lệch thời gian có tăng thêm không.
2. Thử thêm 1 dòng `soLuotThamGia++` NGOÀI khối `synchronized` ở cách 2 (cố tình để lọt), chạy nhiều lần xem kết quả có còn luôn đúng 100 không.
3. Đo lại bằng `N_THREAD = 500`, xem độ chênh lệch giữa 2 cách rõ hơn hay kém hơn.
