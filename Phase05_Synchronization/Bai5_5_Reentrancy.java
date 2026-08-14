/*
 * Bai 5.5: Reentrancy (Tinh vao lai)
 *
 * Cau hoi: 1 thread dang giu lock, goi tiep 1 method synchronized khac
 *          CUNG lock do -> co tu ket (deadlock chinh minh) khong?
 *
 * Tra loi: KHONG. Monitor cua Java la REENTRANT:
 *   thread da so huu lock roi thi vao lai lock DO them lan nua -> cho vao luon.
 *   Monitor dem so lan vao (hold count): vao +1, ra -1, ve 0 moi nha lock.
 *
 * Neu monitor KHONG reentrant -> vi du duoi se deadlock ngay lap tuc:
 *   outer() giu lock -> goi inner() doi lock -> nhung lock dang do CHINH no giu.
 */
public class Bai5_5_Reentrancy {

    static final Object lock = new Object();

    static synchronized void outer() {   // lock = Bai5_5_Reentrancy.class
        System.out.println("  vao outer() - da giu lock");
        inner();                          // goi method synchronized KHAC, cung lock
        System.out.println("  ra outer()");
    }

    static synchronized void inner() {   // cung lock = class -> vao lai
        System.out.println("    vao inner() - VAO LAI cung lock, khong ket");
    }

    public static void main(String[] args) {
        System.out.println("1 thread giu lock roi goi tiep method synchronized cung lock:");
        outer();
        System.out.println("Xong. Neu monitor KHONG reentrant -> deadlock o buoc goi inner().");
    }
}
