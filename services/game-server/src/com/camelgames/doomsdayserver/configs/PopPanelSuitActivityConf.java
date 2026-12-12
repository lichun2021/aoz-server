package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPopPanelSuit;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class PopPanelSuitActivityConf extends CommonActivityConf {

    // 开启等级
    private int cityLevelLimit;
    // 装饰
    private int decoGid;
    private List<PopPanelSuitConf> suitConfList;

    @Override
    public void init() {
        parseBase();
        parseJump();
    }

    private void parseBase() {
        elements("base_image").forEach(e -> {
            Row row = new Row(e);
            this.cityLevelLimit = row.getInt("level");
            this.decoGid = row.getInt("suitGid");
        });
    }

    private void parseJump() {
        Map<Integer, PopPanelSuitConf> sortSuitConfMap = Maps.newTreeMap();
        elements("jump").forEach(e -> {
            PopPanelSuitConf conf = new PopPanelSuitConf(new Row(e));
            sortSuitConfMap.put(conf.getId(), conf);
        });
        this.suitConfList = Lists.newArrayList(sortSuitConfMap.values());
    }

    public List<PopPanelSuitConf> getSuitConfList() {
        return suitConfList;
    }

    public boolean isLevelValid(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        return user.getCityLevel() + 1 >= cityLevelLimit;
    }

    public int getDecoGid() {
        return decoGid;
    }

    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        return super.toExhibitonItem(userId);
    }

    public static class PopPanelSuitConf {
        // 用来排序
        private final int id;
        //装饰gid
        private final int gid;
        //活动开始时间
        private final int startTime;
        //活动结束时间
        private final int endTime;
        //跳转位置
        private final int jump;
        //跳转类型
        private final int type;

        public PopPanelSuitConf(Row row) {
            id = row.getInt("id");
            gid = row.getInt("gid");
            startTime = (int) (Time.getDateTime1(row.getString("StartTime")) / Time.Second);
            endTime = (int) (Time.getDateTime1(row.getString("EndTime")) / Time.Second);
            jump = row.getInt("jump");
            type = row.getInt("type");
        }

        public ViewPopPanelSuit toView() {
            ViewPopPanelSuit view = new ViewPopPanelSuit();
            view.gid = gid;
            view.startTime = startTime;
            view.endTime = endTime;
            view.jump = jump;
            view.type = type;
            return view;
        }

        public int getId() {
            return id;
        }

        public int getGid() {
            return gid;
        }

        public int getStartTime() {
            return startTime;
        }

        public int getEndTime() {
            return endTime;
        }

        public int getJump() {
            return jump;
        }

        public int getType() {
            return type;
        }
    }
}
