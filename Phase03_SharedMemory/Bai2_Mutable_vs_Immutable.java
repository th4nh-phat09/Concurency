/*
 * Bai 2: Mutable Object vs Immutable Object - object nao AN TOAN, object nao KHONG?
 *
 * Cau hoi: co 2 object dung chung tren heap. Vi sao 1 loai race, 1 loai KHONG BAO GIO race?
 *
 * Y tuong:
 *   - Mutable object (co the sua field sau khi tao)  -> nhieu thread cung sua -> race
 *   - Immutable object (field final, gan 1 lan luc tao, KHONG co setter) -> du bao nhieu
 *     thread cung doc cung 1 object -> KHONG BAO GIO race, vi khong ai sua duoc nua
 */
public class Bai2_Mutable_vs_Immutable {

    // MUTABLE: field khong final, co the sua sau khi tao
    static class DiemMutable {
        int x;
        int y;
        DiemMutable(int x, int y) { this.x = x; this.y = y; }
        void diChuyen(int dx, int dy) { x += dx; y += dy; } // SUA duoc sau khi tao
    }

    // IMMUTABLE: field final, gan 1 lan trong constructor, KHONG co method sua
    static class DiemImmutable {
        final int x;
        final int y;
        DiemImmutable(int x, int y) { this.x = x; this.y = y; }
        // muon "doi vi tri" phai tao OBJECT MOI, khong sua object cu
        DiemImmutable diChuyenToi(int dx, int dy) { return new DiemImmutable(x + dx, y + dy); }
    }

    static final int N_THREAD = 50;
    static final int N_LOOP = 1000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=== 1. MUTABLE OBJECT - nhieu thread cung sua CHUNG 1 object -> RACE ===");
        DiemMutable diemChung = new DiemMutable(0, 0);
        Thread[] t1 = new Thread[N_THREAD];
        for (int i = 0; i < N_THREAD; i++) {
            t1[i] = new Thread(() -> {
                for (int k = 0; k < N_LOOP; k++) {
                    diemChung.diChuyen(1, 1); // KHONG lock -> 3 buoc doc-cong-ghi bi chen
                }
            });
            t1[i].start();
        }
        for (Thread t : t1) t.join();
        int dung = N_THREAD * N_LOOP;
        System.out.println("Ket qua dung phai la: x=" + dung + ", y=" + dung);
        System.out.println("Ket qua thuc te     : x=" + diemChung.x + ", y=" + diemChung.y
            + (diemChung.x == dung && diemChung.y == dung ? " (tinh co dung)" : " (SAI - mat update do race)"));

        System.out.println();
        System.out.println("=== 2. IMMUTABLE OBJECT - nhieu thread cung DOC chung 1 object -> KHONG BAO GIO RACE ===");
        final DiemImmutable diemGoc = new DiemImmutable(5, 5);
        boolean[] coLoi = { false };
        Thread[] t2 = new Thread[N_THREAD];
        for (int i = 0; i < N_THREAD; i++) {
            t2[i] = new Thread(() -> {
                for (int k = 0; k < N_LOOP; k++) {
                    // moi thread chi DOC diemGoc.x/y (khong sua duoc, final)
                    // hoac tao object MOI rieng cho minh, khong dung chung
                    int x = diemGoc.x;
                    int y = diemGoc.y;
                    if (x != 5 || y != 5) coLoi[0] = true; // khong bao gio true
                    diemGoc.diChuyenToi(k, k); // tao object MOI moi lan goi, KHONG dung diemGoc
                }
            });
            t2[i].start();
        }
        for (Thread t : t2) t.join();
        System.out.println("diemGoc sau khi " + N_THREAD + " thread cung doc: x=" + diemGoc.x + ", y=" + diemGoc.y);
        System.out.println("Co bi sai lech khong? " + coLoi[0] + " (luon la false - object goc KHONG THE bi sua)");

        System.out.println();
        System.out.println("=== Ket luan ===");
        System.out.println("- Mutable + shared + nhieu thread cung SUA  -> can lock (synchronized/Atomic/Lock)");
        System.out.println("- Immutable + shared + nhieu thread chi DOC -> KHONG CAN lock, an toan tuyet doi");
        System.out.println("- Immutable ma 'sua' thi thuc chat la TAO OBJECT MOI, khong dung object cu");
    }
}
