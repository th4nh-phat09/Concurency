# Bài 5.5: Reentrancy — Tính vào lại

## Định nghĩa

**Reentrant** = 1 thread **đã giữ** 1 lock rồi thì được phép **vào lại chính lock đó** thêm lần nữa mà không tự kẹt mình.

Monitor của Java **luôn reentrant**. Nó đếm số lần vào (**hold count**):
- Vào 1 khối `synchronized` cùng lock → count **+1**.
- Ra → count **−1**.
- Count về **0** mới thực sự nhả lock cho thread khác.

---

## Vì sao cần?

Không có reentrancy → đoạn này **deadlock chính mình**:

```java
synchronized void outer() {
    inner();   // inner() cũng synchronized, CÙNG lock (this)
}
synchronized void inner() { ... }
```

`outer()` đang giữ lock `this` → gọi `inner()` lại đòi lock `this`.
Nếu monitor không cho vào lại → nó tự đợi lock **do chính nó đang giữ** → treo vĩnh viễn.
Reentrant → thấy "à, chính tao đang giữ" → cho vào luôn, count +1.

---

## Ví dụ đời thường

Bạn vào nhà (khóa cửa sau lưng). Trong nhà bạn đi từ phòng khách → phòng bếp,
**cả 2 phòng đều thuộc nhà bạn đang khóa**. Bạn không phải xin phép lại chính mình
để qua bếp. Ra khỏi nhà (đủ số lần) mới mở khóa ngoài cho người khác.

---

## Điểm dễ nhầm

Reentrant nói về **CÙNG 1 thread vào lại CÙNG 1 lock**.
KHÁC với 2 thread tranh lock (đó là chuyện chặn nhau bình thường).

Tên `ReentrantLock` (Phase 6) đặt theo đúng tính chất này — nó cũng reentrant như monitor,
chỉ khác là lock tường minh (phải `new`).

## Mapping game server

Method `synchronized` gọi lồng nhau trong cùng object (vd `xoaCa()` gọi `capNhatDiem()`,
cả 2 `synchronized` trên cùng `player`) → chạy được nhờ reentrancy, không tự deadlock.
