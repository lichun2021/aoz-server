import java.util.Collection;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActUser;
import com.google.common.collect.TreeMultimap;

public class Test {

    public static void main(String[] args) {
        TreeMultimap<Long, CrossLabaActUser> multiamp = TreeMultimap.create();

        multiamp.put(1l, createUser(1l, 1l, 1, 1));
        multiamp.put(1l, createUser(2l, 2l, 3, 1));
        multiamp.put(1l, createUser(3l, 3l, 5, 1));

        for (Entry<Long, Collection<CrossLabaActUser>> ent : multiamp.asMap().entrySet()) {
            System.out.println(ent.getKey());
            for (CrossLabaActUser e2 : ent.getValue()) {
                System.out.println(e2.getId() + "," + e2.getUserId() + ", " + e2.getRewardTime() + " , " + e2.getRewrdCount());
            }
        }
    }

    private static CrossLabaActUser createUser(long id, long userId, int rewardTime, int rewardCount) {
        CrossLabaActUser u1 = new CrossLabaActUser();
        u1.setId(id);
        u1.setUserId(userId);
        u1.setRewardTime(rewardTime);
        u1.setRewrdCount(rewardCount);
        return u1;
    }

}
