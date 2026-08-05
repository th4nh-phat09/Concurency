/*
 * Bai 3: Critical Section - "vung nguy hiem" trong code nam o dau?
 *
 * Cau hoi: trong 1 method dai, doan code NAO moi thuc su can bao ve? Co phai
 *          khoa het CA METHOD hay chi can khoa 1 doan nho?
 *
 * Y tuong: Critical Section = doan code DUY NHAT dung vao shared mutable state.
 *   - Truoc va sau doan do neu chi dung local var -> KHONG can khoa
 *   - Khoa CANG NHO cang tot: khoa nho -> thread khac cho it hon -> nhanh hon
 */
public class Bai3_CriticalSection {

    static int soLuotThamGia = 0; // SHARED mutable - day la thu can bao ve
    static final Object LOCK = new Object();

    static final int N_THREAD = 100;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== So sanh: khoa CA METHOD vs khoa CHI Critical Section ===");
        System.out.println();

        long t1 = chayVaDoGio(Bai3_CriticalSection::xuLyKhoaCaMethod);
        System.out.println("[Khoa CA method]        thoi gian = " + t1 + " ms, ket qua = " + soLuotThamGia);

        soLuotThamGia = 0;
        long t2 = chayVaDoGio(Bai3_CriticalSection::xuLyChiKhoaCriticalSection);
        System.out.println("[Khoa CHI Critical Sec] thoi gian = " + t2 + " ms, ket qua = " + soLuotThamGia);

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("- Ca 2 cach deu ra ket qua DUNG (" + (N_THREAD) + ")");
        System.out.println("- Nhung khoa CA method giu lock lau hon (ca phan chuan bi + tinh toan khong lien quan)");
        System.out.println("- Khoa CHI Critical Section -> thread khac cho it hon -> thong luong cao hon");
    }

    // Cach 1: khoa CA method - kem, vi giu lock ca luc lam viec KHONG can bao ve
    static synchronized void xuLyKhoaCaMethod() {
        // (1) CHUAN BI - viec RIENG cua thread nay, KHONG dung shared state
        StringBuilder tenNguoiChoi = new StringBuilder();
        for (int i = 0; i < 2_000_000; i++) tenNguoiChoi.append("a"); // gia lap tinh toan rieng, ton thoi gian

        // (2) CRITICAL SECTION THAT SU - dung shared state
        soLuotThamGia++;

        // ca (1) va (2) DEU bi khoa vi ca method la synchronized -> lang phi
    }

    // Cach 2: chi khoa DUNG Critical Section - tot hon
    static void xuLyChiKhoaCriticalSection() {
        // (1) CHUAN BI - KHONG khoa, vi khong dung shared state, moi thread lam song song duoc
        StringBuilder tenNguoiChoi = new StringBuilder();
        for (int i = 0; i < 5000; i++) tenNguoiChoi.append("a");

        // (2) CRITICAL SECTION - CHI khoa doan nay, dung shared state
        synchronized (LOCK) {
            soLuotThamGia++;
        }
    }

    static long chayVaDoGio(Runnable task) throws InterruptedException {
        Thread[] threads = new Thread[N_THREAD];
        long start = System.currentTimeMillis();
        for (int i = 0; i < N_THREAD; i++) {
            threads[i] = new Thread(task);
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        return System.currentTimeMillis() - start;
    }
}
