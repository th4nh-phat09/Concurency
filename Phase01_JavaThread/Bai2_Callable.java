import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

/*
 * Bai 2: Callable
 *
 * Cau hoi roadmap Phase 1.3:
 *   Muon task TRA VE KET QUA thi dung gi?
 *
 * Runnable.run()    -> khong return
 * Callable<V>.call() -> return V
 * Thread khong nhan Callable truc tiep -> phai boc qua FutureTask
 *
 * Cach chay uu tien:
 *   java Phase01_JavaThread/Bai2_Callable.java
 */
public class Bai2_Callable {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        Callable<Integer> tinhTong = () -> {
            int tong = 0;
            for (int i = 1; i <= 100; i++) tong += i;
            return tong;
        };

        // FutureTask vua la Runnable (Thread chay duoc), vua giu ket qua cua Callable
        FutureTask<Integer> future = new FutureTask<>(tinhTong);
        new Thread(future, "Worker-TinhTong").start();

        int ketQua = future.get(); // block doi ket qua, giong await Promisejva
        System.out.println("Ket qua = " + ketQua + " (dung phai la 5050)");
    }
}
