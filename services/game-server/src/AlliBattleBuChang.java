import java.io.File;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;

public class AlliBattleBuChang {

    public static void main(String[] args) throws Exception {
        Map<Long, List<Reward>> map = Maps.newHashMap();
        List<String> lines = Files.readLines(new File("buchang.txt"), Charset.defaultCharset());
        for (String line : lines) {
            String[] strs1 = line.split("\t");

            long userId = Long.parseLong(strs1[0]);

            String[] strs2 = strs1[1].split(",");
            int gid = Integer.parseInt(strs2[0]);
            int level = 0;
            if (gid == 67174411 || gid == 67174413) {
                level = Integer.parseInt(strs2[1]);
            } else {
                level = Integer.parseInt(strs2[1]) + 1;
            }
            int count = Integer.parseInt(strs2[2]);

            List<Reward> r = map.get(userId);
            if (r == null) {
                r = Lists.newArrayList();
                map.put(userId, r);
            }
            r.add(new Reward(gid, level, count));
        }

        for (Entry<Long, List<Reward>> ent : map.entrySet()) {
            StringBuilder sb = new StringBuilder();
            sb.append("" + ent.getKey() + " ");
            List<Reward> list = RewardUtil.combine(ent.getValue());
            for (Reward r : list) {
                sb.append(r.getId() + "," + r.getLevel() + "," + r.getCount() + ";");
            }
            System.out.println(sb.toString());
        }
    }

}
