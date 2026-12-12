import java.util.Map;
import java.util.Random;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

public class Test1 {

    public static void main(String[] args) {
        // TODO Auto-generated method stub
        Map<Long, Integer> m = new ConcurrentHashMap<Long, Integer>();
        Random random = new Random();
        for (int i = 0; i < 10 * 3000; ++i) {
            m.put(new Long(i), random.nextInt(1000));
        }

        long total = 0;
        long before = System.currentTimeMillis();
        for (int i = 0; i < 30000; ++i) {
            total += m.get(new Long(i));
        }
        long after = System.currentTimeMillis();
        System.out.println(after - before);
        System.out.println(total);
        System.out.println("com.ios.pack1".replaceAll("com.ios.pack", "aa.bb.cc.ddd"));

        SortedSet<Long> hehe = new TreeSet<>();
        hehe.add(1L);
        System.out.println(hehe.headSet(0L).size());
    }

}
