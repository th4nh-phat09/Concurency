# Phase 0.5 — Object Layout, Reference & Pass-by-value: Ghi chú

> Mở rộng sâu của [0.4 JVM Memory](Bai0_4_JVMMemory_GhiChu.md) — soi cụ thể object trên Heap chứa gì, reference là gì, và cơ chế pass-by-value. Chat-only, không có file Java demo. Quên thì đọc lại.
>
> Liên quan: [Bai0_4_JVMMemory_GhiChu.md](Bai0_4_JVMMemory_GhiChu.md) (Heap/Stack/Metaspace), `Phase05_Synchronization/Bai3_Synchronized.java` (monitor nằm trong header), `Phase03_SharedMemory/Bai1_SharedState.java` + `Phase09_LockFreeProgramming` (bug autoboxing).

---

## 0. Câu thần chú

> **Stack giữ local var + reference (con trỏ), riêng mỗi thread. Heap giữ object thật, chung mọi thread. Java pass-by-value LUÔN: copy giá trị (primitive) hoặc copy địa chỉ (object).**

---

## 1. Stack vs Heap

```
   STACK (rieng moi thread)          HEAP (chung moi thread)
   +----------------------+          +-------------------------+
   | local var: int x = 5 |          |   Object Player @0xA1   |
   | reference: p --------|--------> |   header + fields       |
   | call frames...       |          +-------------------------+
   +----------------------+
```

- **Stack**: local var + reference. Nhỏ, nhanh, tự dọn khi method return.
- **Heap**: object thật (`new` ra). To, chậm hơn, GC dọn.
- Race condition chỉ xảy ra trên **heap** (chung), không bao giờ trên local var (stack riêng).

---

## 2. Object trên heap = HEADER + FIELDS

```
+------------------------+
| HEADER (~12-16 byte)   |  <- mark word (khoa/hashcode/GC info) + class pointer
+------------------------+
| FIELDS (du lieu thuc)  |  <- name, hp, ...
+------------------------+
```
→ "Ổ khóa monitor" mà `synchronized` mượn (Bài 3) nằm trong **mark word** của header.

---

## 3. Reference = con trỏ (8 byte trên JVM 64-bit)

```java
Player p = new Player();
// p (stack) = dia chi 0xA1 ----> Object Player (heap)
```
Biến object KHÔNG chứa object, chỉ chứa **địa chỉ** (như tờ giấy ghi địa chỉ nhà, không phải căn nhà).

---

## 4. Primitive vs Reference + Autoboxing

| | Chứa gì | Ở đâu |
|---|---|---|
| `int x = 5` | giá trị 5 **trực tiếp** | stack/field (4 byte) |
| `Integer x = 5` | **địa chỉ** trỏ object Integer | reference ở stack, object ở heap |

- **Autoboxing**: `Integer x = 5` thực ra là `Integer.valueOf(5)` → **tạo object**.
- ⚠️ Đây là gốc **bug Bài 4/8**: `synchronized(integerVar)` + `integerVar++` → mỗi lần autobox ra Integer MỚI → ổ khóa đổi → vô dụng.

---

## 5. ⭐ Pass-by-value LUÔN LUÔN (bẫy fresher #1)

Java luôn **copy** biến khi truyền vào method:
- Primitive → copy **giá trị**.
- Object → copy **địa chỉ** (KHÔNG copy object).

### VD1 — primitive: không đổi được biến gốc
```java
void tang(int n) { n = n + 1; }
int x = 5; tang(x);
// x VAN = 5 (n la ban copy cua 5)
```

### VD2 — object SỬA NỘI DUNG: biến gốc THẤY
```java
void doiTen(Player p) { p.name = "Bob"; }
Player player = new Player("Alice"); doiTen(player);
// player.name = "Bob" (p copy dia chi nhung tro CUNG object -> sua noi dung -> thay)
```

### VD3 — object REASSIGN: biến gốc KHÔNG đổi (BẪY)
```java
void thay(Player p) { p = new Player("Charlie"); }
Player player = new Player("Alice"); thay(player);
// player VAN "Alice" (gan p = obj moi chi doi BAN COPY dia chi)
```

**Mẹo nhớ**: method nhận 1 **bản photo địa chỉ**.
- Sửa nội dung nhà ở địa chỉ đó → ngoài thấy (VD2). ✅
- Ghi địa chỉ khác lên bản photo → bản gốc ngoài không đổi (VD3). ❌

→ Liên hệ JS: y chang. Sửa property của object tham số thì thấy; `p = {...}` (reassign) thì không.

---

## 6. Garbage Collection (lướt)

Object hết reference trỏ tới → GC tự dọn. Không cần `free()` thủ công (khác C).
→ Giống V8 của Node.js: không ai trỏ tới = rác = dọn.

---

## 7. Tóm tắt 1 dòng/ý
- Stack = local var + reference, riêng thread; Heap = object thật, chung thread.
- Object = HEADER (mark word + class ptr) + FIELDS; monitor nằm trong header.
- Reference = địa chỉ 8 byte, không phải object.
- int = giá trị trực tiếp; Integer = reference (autoboxing tạo object → gốc bug khóa Integer).
- Pass-by-value LUÔN: sửa field tham số → thấy; reassign tham số → KHÔNG thấy.
- GC tự dọn object hết reference (giống V8).
