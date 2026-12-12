import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import com.camelgames.tools.MathUtils;

public class TestScheduledExecutors {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);

    public static void main(String[] args) {
        new TestScheduledExecutors().beepForAnHour();
    }

    public void beepForAnHour() {
        System.out.println(Runtime.getRuntime().freeMemory());
        final ScheduledFuture<?>[] beeperHandles = new ScheduledFuture<?>[2000];
        // for (int i = 0; i < beeperHandles.length; i++) {
        // beeperHandles[i] = scheduler.scheduleAtFixedRate(new Beeper(i), 10, i + 1, TimeUnit.SECONDS);
        // }

        for (int j = 0; j < 20000; j++) {
            int randomSeconds = MathUtils.randomInt(200) + 200;
            scheduler.schedule(new Beeper(j, randomSeconds), randomSeconds, TimeUnit.SECONDS);
        }

        System.out.println(Runtime.getRuntime().freeMemory());
    }

    static class Beeper implements Runnable {
        private int id;
        private int randomSeconds;

        public Beeper(int id, int randomSeconds) {
            this.id = id;
            this.randomSeconds = randomSeconds;
        }

        public void run() {
            System.out.println(System.currentTimeMillis() + " -beep by " + id + ",randomSeconds:" + randomSeconds);
        }
    };
}
