import java.util.*;

/**
 * Bai A.2: Set family + equals/hashCode + Comparable/Comparator
 *
 * Cau hoi can tra loi:
 * 1. Set khac List o cho nao? Tai sao Set co contains() nhanh hon List?
 * 2. HashSet vs LinkedHashSet vs TreeSet - khac nhau cho nao?
 * 3. Bug kinh dien: Player class quen override equals/hashCode -> chuyen gi xay ra?
 * 4. Comparable vs Comparator - khi nao dung cai nao?
 */
public class BaiA2_SetInternals {

    // ====================================================================
    // DEMO 1: List vs Set - khac biet co ban nhat
    // ====================================================================
    static void demo1_ListVsSet() {
        System.out.println("\n========== DEMO 1: List vs Set ==========");

        // ArrayList: cho phep trung lap, giu thu tu insert
        List<String> list = new ArrayList<>();
        list.add("apple");
        list.add("banana");
        list.add("apple");  // them lai "apple" - OK, list co 3 phan tu
        System.out.println("List: " + list + "  -> size = " + list.size());

        // HashSet: KHONG cho phep trung lap
        Set<String> set = new HashSet<>();
        set.add("apple");
        set.add("banana");
        set.add("apple");  // them lai "apple" - bi LOAI BO, set chi co 2 phan tu
        System.out.println("Set:  " + set + "  -> size = " + set.size());

        // contains tren List la O(n) - duyet tu dau
        // contains tren Set la O(1) - hash thang den vi tri
        System.out.println("\nKiem tra contains:");
        System.out.println("  list.contains(\"banana\") = " + list.contains("banana") + "  (O(n) - duyet)");
        System.out.println("  set.contains(\"banana\")  = " + set.contains("banana") + "  (O(1) - hash)");

        System.out.println("\n>> Tom lai: Set = List + 'khong trung lap' + 'contains nhanh hon'");
    }

    // ====================================================================
    // DEMO 2: 3 loai Set chinh
    // ====================================================================
    static void demo2_ThreeSets() {
        System.out.println("\n========== DEMO 2: HashSet vs LinkedHashSet vs TreeSet ==========");

        String[] data = {"banana", "apple", "cherry", "apple", "date"};

        // HashSet: KHONG dam bao thu tu (thu tu phu thuoc hash function)
        Set<String> hashSet = new HashSet<>();
        for (String s : data) hashSet.add(s);
        System.out.println("HashSet       (khong thu tu):  " + hashSet);

        // LinkedHashSet: giu thu tu insertion
        Set<String> linkedHashSet = new LinkedHashSet<>();
        for (String s : data) linkedHashSet.add(s);
        System.out.println("LinkedHashSet (insert order):  " + linkedHashSet);

        // TreeSet: tu dong sort theo natural order (String -> alphabet)
        Set<String> treeSet = new TreeSet<>();
        for (String s : data) treeSet.add(s);
        System.out.println("TreeSet       (sort alphabet): " + treeSet);

        System.out.println("\n>> HashSet:       nhanh nhat O(1), KHONG dam bao thu tu in ra");
        System.out.println(">> LinkedHashSet: O(1), giu thu tu insert (it ton hon HashSet 1 chut RAM)");
        System.out.println(">> TreeSet:       O(log n), tu dong sort - chon khi can iterate theo thu tu");
    }

    // ====================================================================
    // DEMO 3: BUG kinh dien - quen override equals + hashCode
    // ====================================================================

    // PlayerBug: KHONG override equals/hashCode -> dung mac dinh tu Object
    static class PlayerBug {
        String name;
        int id;
        PlayerBug(String name, int id) { this.name = name; this.id = id; }

        @Override
        public String toString() { return "PlayerBug(" + name + "," + id + ")"; }
        // KHONG co equals, KHONG co hashCode!
    }

    // Player: CO override equals + hashCode dung chuan
    static class Player {
        String name;
        int id;
        Player(String name, int id) { this.name = name; this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Player)) return false;
            Player p = (Player) o;
            return id == p.id && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            // Objects.hash tu tinh hash tu cac field
            return Objects.hash(name, id);
        }

        @Override
        public String toString() { return "Player(" + name + "," + id + ")"; }
    }

    static void demo3_HashCodeBug() {
        System.out.println("\n========== DEMO 3: Bug quen override equals + hashCode ==========");

        // Tao 2 PlayerBug GIONG HET NHAU ve noi dung (cung name, cung id)
        PlayerBug pb1 = new PlayerBug("Alice", 1);
        PlayerBug pb2 = new PlayerBug("Alice", 1);

        Set<PlayerBug> bugSet = new HashSet<>();
        bugSet.add(pb1);
        bugSet.add(pb2);

        System.out.println("HashSet<PlayerBug> sau khi add 2 player giong het nhau:");
        System.out.println("  size = " + bugSet.size() + "    <-- BUG! Le ra la 1");
        System.out.println("  set  = " + bugSet);
        System.out.println("  pb1.equals(pb2) = " + pb1.equals(pb2) + "  (so sanh REFERENCE, == thuan tuy)");
        System.out.println("  pb1.hashCode()  = " + pb1.hashCode());
        System.out.println("  pb2.hashCode()  = " + pb2.hashCode() + "  <-- 2 hash KHAC nhau (dia chi RAM khac)");

        // Lap lai voi Player co override
        Player p1 = new Player("Alice", 1);
        Player p2 = new Player("Alice", 1);

        Set<Player> goodSet = new HashSet<>();
        goodSet.add(p1);
        goodSet.add(p2);

        System.out.println("\nHashSet<Player> (co override) sau khi add 2 player giong het nhau:");
        System.out.println("  size = " + goodSet.size() + "    <-- DUNG! Loai bo trung lap");
        System.out.println("  set  = " + goodSet);
        System.out.println("  p1.equals(p2) = " + p1.equals(p2) + "  (so sanh NOI DUNG: name + id)");
        System.out.println("  p1.hashCode() = " + p1.hashCode());
        System.out.println("  p2.hashCode() = " + p2.hashCode() + "  <-- 2 hash GIONG NHAU");

        System.out.println("\n>> HashSet xai hashCode() de tim BUCKET, roi xai equals() de so sanh trong bucket");
        System.out.println(">> Khong override -> dung mac dinh tu Object:");
        System.out.println("   - Object.equals(o) = (this == o)         -> chi true neu CUNG 1 object trong RAM");
        System.out.println("   - Object.hashCode() = dia chi RAM rieng  -> 2 'new' = 2 hash khac nhau");
        System.out.println(">> Quy tac BAT BUOC: a.equals(b) -> a.hashCode() == b.hashCode()");
    }

    // ====================================================================
    // DEMO 4: Comparable - natural order cua chinh class do
    // ====================================================================

    // Score implements Comparable<Score> -> co 'natural order' rieng
    static class Score implements Comparable<Score> {
        String player;
        int points;
        Score(String player, int points) { this.player = player; this.points = points; }

        @Override
        public int compareTo(Score other) {
            // Natural order: sap xep TANG DAN theo points
            // Tra ve: am neu this < other, 0 neu bang, duong neu this > other
            return Integer.compare(this.points, other.points);
        }

        @Override
        public String toString() { return player + "(" + points + ")"; }
    }

    static void demo4_Comparable() {
        System.out.println("\n========== DEMO 4: Comparable - natural order ==========");

        TreeSet<Score> scores = new TreeSet<>();
        scores.add(new Score("Alice", 100));
        scores.add(new Score("Bob", 50));
        scores.add(new Score("Charlie", 200));
        scores.add(new Score("Dave", 75));

        System.out.println("TreeSet<Score> tu dong sort theo points TANG DAN:");
        System.out.println("  " + scores);

        System.out.println("\n>> String va Integer co san Comparable -> TreeSet<String> sort alphabet luon");
        System.out.println(">> Class tu tao -> phai implements Comparable thi TreeSet moi sort duoc");
    }

    // ====================================================================
    // DEMO 5: Comparator - custom order, linh hoat
    // ====================================================================
    static void demo5_Comparator() {
        System.out.println("\n========== DEMO 5: Comparator - custom order ==========");

        // Comparator 1: sort GIAM DAN theo points
        TreeSet<Score> descByPoints = new TreeSet<>(
            Comparator.comparingInt((Score s) -> s.points).reversed()
        );
        descByPoints.add(new Score("Alice", 100));
        descByPoints.add(new Score("Bob", 50));
        descByPoints.add(new Score("Charlie", 200));
        descByPoints.add(new Score("Dave", 75));
        System.out.println("Sort GIAM DAN theo points:  " + descByPoints);

        // Comparator 2: sort theo TEN alphabet
        TreeSet<Score> byName = new TreeSet<>(
            Comparator.comparing((Score s) -> s.player)
        );
        byName.add(new Score("Alice", 100));
        byName.add(new Score("Bob", 50));
        byName.add(new Score("Charlie", 200));
        byName.add(new Score("Dave", 75));
        System.out.println("Sort theo TEN alphabet:     " + byName);

        System.out.println("\n>> Comparable: 1 class chi co 1 'natural order' (Score natural = points tang)");
        System.out.println(">> Comparator: linh hoat - cung 1 class co the co N Comparator khac nhau");
        System.out.println(">> Quy tac: dung Comparable cho 'thu tu mac dinh', Comparator cho 'thu tu tinh huong'");
    }

    // ====================================================================
    // MAIN
    // ====================================================================
    public static void main(String[] args) {
        demo1_ListVsSet();
        demo2_ThreeSets();
        demo3_HashCodeBug();
        demo4_Comparable();
        demo5_Comparator();

        System.out.println("\n========== TONG KET ==========");
        System.out.println("1. Set != List: KHONG cho trung lap, contains O(1)");
        System.out.println("2. HashSet (khong thu tu) | LinkedHashSet (insert order) | TreeSet (sort)");
        System.out.println("3. Custom class bo vao HashSet -> BAT BUOC override equals + hashCode");
        System.out.println("4. Comparable = natural order trong class | Comparator = custom order tu ngoai");
        System.out.println("\n>> Bai sau (A.3): mo bung HashMap - cau truc bucket, hash, collision, treeify, race");
    }
}
