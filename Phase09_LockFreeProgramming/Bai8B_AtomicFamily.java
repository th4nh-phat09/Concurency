/*
 * Bai 8B: Dong ho Atomic - cac nhanh kho (giai thich tu de den kho)
 *
 * Bai 8 da hoc AtomicInteger (de). File nay mo rong 3 thu kho hon:
 *   DEMO 1: AtomicReference        - CAS tren 1 OBJECT (swap nguyen con)
 *   DEMO 2: AtomicReference TRAP   - no atomic REFERENCE, KHONG atomic NOI DUNG
 *   DEMO 3: LongAdder vs AtomicLong- khi tai CAO, LongAdder nhanh hon
 *   DEMO 4: ABA problem            - CAS bi lua, va AtomicStampedReference fix
 *
 * Chay: javac Bai8B_AtomicFamily.java && java Bai8B_AtomicFamily
 */

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicStampedReference;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

public class Bai8B_AtomicFamily {

    // ====================================================================
    // DEMO 1: AtomicReference - CAS tren 1 OBJECT
    // Y tuong: giong AtomicInteger nhung thay vi giu 1 so, no giu 1 REFERENCE
    // toi object. Cac thread co the swap object kieu atomic.
    // ====================================================================

    // Object IMMUTABLE: tao xong khong sua duoc (final field, khong setter)
    static final class GiaConfig {
        final int giaDan;        // gia 1 vien dan
        GiaConfig(int giaDan) { this.giaDan = giaDan; }
        @Override public String toString() { return "GiaConfig(giaDan=" + giaDan + ")"; }
    }

    static void demo1_AtomicReference() {
        System.out.println("\n========== DEMO 1: AtomicReference (swap object) ==========");

        AtomicReference<GiaConfig> ref = new AtomicReference<>(new GiaConfig(10));
        System.out.println("Config ban dau: " + ref.get());

        // set: thay nguyen con (giong volatile set de)
        ref.set(new GiaConfig(20));
        System.out.println("Sau set(20):    " + ref.get());

        // updateAndGet: doc cu -> tinh moi -> CAS swap, tu viet retry loop ho minh
        GiaConfig moi = ref.updateAndGet(cu -> new GiaConfig(cu.giaDan + 5));
        System.out.println("updateAndGet +5: " + moi + "  <- tao OBJECT MOI roi swap reference");

        // compareAndSet: chi swap neu reference hien tai dung la cai minh mong doi
        GiaConfig hienTai = ref.get();                       // (giaDan=25)
        boolean ok = ref.compareAndSet(hienTai, new GiaConfig(100));
        System.out.println("CAS thanh cong:  " + ok + " -> " + ref.get());

        System.out.println(">> AtomicReference = AtomicInteger phien ban cho OBJECT.");
        System.out.println(">> Update = TAO object moi roi swap reference (vi object immutable).");
    }

    // ====================================================================
    // DEMO 2: BAY - AtomicReference atomic REFERENCE, KHONG atomic NOI DUNG
    // Neu object MUTABLE va minh sua noi dung ben trong -> VAN race!
    // ====================================================================

    // Object MUTABLE (co the sua field) - day la cho gay bay
    static final class GiaConfigMutable {
        int giaDan;   // KHONG final -> sua duoc
        GiaConfigMutable(int giaDan) { this.giaDan = giaDan; }
    }

    static void demo2_TrapNoiDung() throws InterruptedException {
        System.out.println("\n========== DEMO 2: BAY - atomic reference != atomic noi dung ==========");

        AtomicReference<GiaConfigMutable> ref =
                new AtomicReference<>(new GiaConfigMutable(0));

        Runnable task = () -> {
            for (int i = 0; i < 1_000_000; i++) {
                // SAI: sua NOI DUNG cua object qua reference -> giaDan++ van la 3 buoc -> race
                ref.get().giaDan++;
            }
        };
        Thread t1 = new Thread(task), t2 = new Thread(task);
        t1.start(); t2.start(); t1.join(); t2.join();

        System.out.println("Sua noi dung qua ref.get().giaDan++ : " + ref.get().giaDan
                + "  (dung phai 2000000)");
        System.out.println(">> VAN RACE! Vi AtomicReference chi bao ve REFERENCE,");
        System.out.println(">> con giaDan++ ben trong object van la 3 buoc khong atomic.");
        System.out.println(">> BAI HOC: object trong AtomicReference phai IMMUTABLE, update = swap object moi.");
    }

    // ====================================================================
    // DEMO 3: LongAdder vs AtomicLong khi TAI CAO
    // ====================================================================
    static void demo3_LongAdderVsAtomicLong() throws InterruptedException {
        System.out.println("\n========== DEMO 3: LongAdder vs AtomicLong (tai cao) ==========");

        final int SO_THREAD = 8;
        final int MOI_THREAD = 2_000_000;

        // --- AtomicLong: nhieu thread cung CAS 1 bien -> fail nhieu -> retry ---
        AtomicLong atomic = new AtomicLong();
        long tAtomic = bench(SO_THREAD, () -> {
            for (int i = 0; i < MOI_THREAD; i++) atomic.incrementAndGet();
        });

        // --- LongAdder: moi thread cong vao 1 o (cell) rieng -> it dung nhau ---
        LongAdder adder = new LongAdder();
        long tAdder = bench(SO_THREAD, () -> {
            for (int i = 0; i < MOI_THREAD; i++) adder.increment();
        });

        System.out.println("AtomicLong:  " + atomic.get() + "  | " + tAtomic + " ms");
        System.out.println("LongAdder:   " + adder.sum() + "  | " + tAdder + " ms");
        System.out.println(">> Ca 2 deu DUNG. Nhung tai cao thi LongAdder thuong NHANH hon.");
        System.out.println(">> LongAdder tach nhieu o rieng -> it tranh chap CAS -> ghi nhanh.");
        System.out.println(">> Danh doi: doc (sum) phai gop cac o lai, khong tuc thoi nhu get().");
    }

    // helper: chay 'task' tren n thread, do thoi gian (ms)
    static long bench(int n, Runnable task) throws InterruptedException {
        Thread[] ts = new Thread[n];
        for (int i = 0; i < n; i++) ts[i] = new Thread(task);
        long start = System.currentTimeMillis();
        for (Thread t : ts) t.start();
        for (Thread t : ts) t.join();
        return System.currentTimeMillis() - start;
    }

    // ====================================================================
    // DEMO 4: ABA problem + AtomicStampedReference fix
    // Mo phong tuan tu (khong dung thread thuc) cho de thay ro thu tu.
    // ====================================================================
    static void demo4_ABA() {
        System.out.println("\n========== DEMO 4: Bay ABA + AtomicStampedReference ==========");

        // --- TRUONG HOP 1: AtomicReference thuong -> BI LUA boi ABA ---
        System.out.println("\n-- AtomicReference thuong --");
        AtomicReference<Integer> acc = new AtomicReference<>(100);

        Integer t1Doc = acc.get();  // T1 doc 100, chuan bi CAS 100 -> 150 (nhung bi tam dung)
        System.out.println("T1 doc gia tri = " + t1Doc + " (dinh CAS 100->150, nhung khoan da)");

        // Trong luc T1 dung, T2 lam: 100 -> 50 -> 100 (rut roi nap lai)
        acc.compareAndSet(100, 50);
        acc.compareAndSet(50, 100);
        System.out.println("T2 da lam: 100 -> 50 -> 100 (gia tri ve lai 100, nhung DA BI DOI)");

        // T1 tiep tuc CAS: thay "van la 100" -> THANH CONG, du da bi doi 2 lan
        boolean ok = acc.compareAndSet(t1Doc, 150);
        System.out.println("T1 CAS(100->150) = " + ok + "  <- BI LUA! Tuong khong ai dung.");

        // --- TRUONG HOP 2: AtomicStampedReference -> PHAT HIEN ABA ---
        System.out.println("\n-- AtomicStampedReference (co version) --");
        AtomicStampedReference<Integer> sacc = new AtomicStampedReference<>(100, 0);

        int t1Stamp = sacc.getStamp();          // T1 doc version = 0
        System.out.println("T1 doc gia tri = 100, version = " + t1Stamp);

        // T2 lam 100->50 (version 0->1), 50->100 (version 1->2)
        sacc.compareAndSet(100, 50, 0, 1);
        sacc.compareAndSet(50, 100, 1, 2);
        System.out.println("T2 da lam: 100 -> 50 -> 100, version gio = " + sacc.getStamp());

        // T1 CAS voi version CU (0) -> THAT BAI vi version gio la 2
        boolean ok2 = sacc.compareAndSet(100, 150, t1Stamp, t1Stamp + 1);
        System.out.println("T1 CAS(100->150, version 0->1) = " + ok2
                + "  <- PHAT HIEN ABA, tu choi!");

        System.out.println("\n>> ABA: gia tri 100 -> 7 -> 100, CAS thuong tuong 'van 100' -> bi lua.");
        System.out.println(">> Voi dem so thi vo hai. Voi linked list/stack lock-free thi NGUY HIEM.");
        System.out.println(">> Fix: AtomicStampedReference gan VERSION tang moi lan doi -> bat duoc.");
    }

    public static void main(String[] args) throws InterruptedException {
        // demo1_AtomicReference();
       // demo2_TrapNoiDung();
       //  demo3_LongAdderVsAtomicLong();
        demo4_ABA();

        // System.out.println("\n========== TONG KET ==========");
        // System.out.println("1. AtomicReference  : CAS tren OBJECT (swap nguyen con). Object nen IMMUTABLE.");
        // System.out.println("2. Bay              : atomic REFERENCE != atomic NOI DUNG.");
        // System.out.println("3. LongAdder        : tai cao thi nhanh hon AtomicLong (tach nhieu o).");
        // System.out.println("4. ABA              : CAS bi lua khi A->B->A; fix bang AtomicStampedReference.");
    }
}
