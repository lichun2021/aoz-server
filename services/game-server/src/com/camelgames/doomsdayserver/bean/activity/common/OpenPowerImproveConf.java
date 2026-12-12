package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.OpenPowerImproveActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class OpenPowerImproveConf extends CommonActivityConf {
    
    int endShowTime;
    int rankLimit;
    OpenPowerImproveTask type;

//    Map<Integer, OpenPowerImproveGroupConf> groupConfMap = Maps.newHashMap();
    OpenPowerImproveGroupConf groupConf;
    Map<Integer, Integer> scoreConf = Maps.newHashMap();
    List<OpenPowerImproveRankConf> rankConfs = Lists.newArrayList();
    
    public static final String PERSONAL_MAIL_TITLE = "OpenPowerImrpove_mail_losetitle01";
    public static final String PERSONAL_MAIL_CONTENT = "OpenPowerImrpove_mail_losemsg01";
    public static final String RANK_MAIL_TITLE = "OpenPowerImrpove_mail_endtitle01";
    public static final String RANK_MAIL_CONTENT = "OpenPowerImrpove_mail_endmsg01";
    public static final String TOP10_MAIL_TITLE = "OpenPowerImrpove_mail_ranktitle01";
    public static final String TOP10_MAIL_CONTENT = "OpenPowerImrpove_mail_rankmsg01";
    public static final String TOP10_MAIL_LEFT = "lord";
    public static final String TOP10_MAIL_RIGHT = "score";

    @Override
    public void init() {
        parseBase();
        parseTaskGroup();
        parseScore();
        parseRankRewards();
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        Element child = (Element) root.elements().get(0);
        Row row = new Row(child);
        endShowTime = row.getInt("showtime");
    }

    private void parseTaskGroup() {
        Element root = base.getXml().getRootElement().element("phase_reward");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            groupConf = new OpenPowerImproveGroupConf(row);
            type = OpenPowerImproveTask.get(groupConf.getGid());
        }
    }

    private void parseScore() {
        Element root = base.getXml().getRootElement().element("power_point");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int type = row.getInt("type");
            int score = row.getInt("point");
            scoreConf.put(type, score);
        }
    }

    private void parseRankRewards() {
        Element root = base.getXml().getRootElement().element("ranking_reward");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            OpenPowerImproveRankConf conf = new OpenPowerImproveRankConf(row);
            rankConfs.add(conf);
            rankLimit = Math.max(rankLimit, conf.getMaxRank());
        }
    }

    public class OpenPowerImproveGroupConf {
        int gid;
        List<OpenPowerImproveGroupTaskConf> tasks = Lists.newArrayList();

        public OpenPowerImproveGroupConf(Row row) {
            gid = row.getInt("index");
            int i = 1;
            while (true) {
                if (row.getString("phase_" + i) == null || row.getString("phase_" + i + "_reward") == null) {
                    break;
                }
                tasks.add(new OpenPowerImproveGroupTaskConf(Long.valueOf(row.getString("phase_" + i)),
                        ConfUtil.parseRewardStr(row.getString("phase_" + i + "_reward"))));
                i++;
            }
        }

        public int getGid() {
            return gid;
        }

        public List<OpenPowerImproveGroupTaskConf> getTasks() {
            return tasks;
        }
    }

    public class OpenPowerImproveGroupTaskConf {
        long score;
        List<Reward> rewards;

        public OpenPowerImproveGroupTaskConf(long score, List<Reward> rewards) {
            this.score = score;
            this.rewards = rewards;
        }

        public long getScore() {
            return score;
        }

        public List<Reward> getRewards() {
            return rewards;
        }
    }

    public static enum OpenPowerImproveTask implements GameEnum {
        building(1001), hero(1002), equip(1003), titan(1004), pet(1005);

        static {
            IdEnum.check(OpenPowerImproveTask.class);
        }

        private final int id;

        private OpenPowerImproveTask(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        public static OpenPowerImproveTask get(int id) {
            for (OpenPowerImproveTask ty : OpenPowerImproveTask.values()) {
                if (ty.id() == id) {
                    return ty;
                }
            }
            return null;
        }
    }

    public static enum OpenPowerImproveScore implements GameEnum {
        building(1001), hero(1002), equip(1003), titan(1004), petHealth(1005), petIntimacy(1006);

        static {
            IdEnum.check(OpenPowerImproveScore.class);
        }

        private final int id;

        private OpenPowerImproveScore(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }
    
    public boolean isGoingValid() {
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(base.getId());
        if (info == null) {
            return false;
        }
        int now = Time.nowInt();
        return  now < info.getEndViewTime();
    }
    
    public boolean isViewValid() {
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(base.getId());
        if (info == null) {
            return false;
        }
        int now = Time.nowInt();
        return now >= info.getStartTime() && now < info.getEndViewTime();
    }
    
    public boolean isValid() {
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(base.getId());
        if (info == null) {
            return false;
        }
        int now = Time.nowInt();
        return now >= info.getStartTime() && now < info.getEndTime();
    }

    public int getEndShowTime() {
        return endShowTime;
    }

    public int getEndViewTime() {
        return base.getEndTime() + endShowTime;
    }

    public long powerToScore(OpenPowerImproveScore type, long power) {
        return scoreConf.get(type.id()) * power;
    }

    public Map<Integer, Integer> getScoreConf() {
        return scoreConf;
    }

    public OpenPowerImproveGroupConf getGroupConf() {
        return groupConf;
    }

    public OpenPowerImproveTask getTaskType() {
        return type;
    }
    
    public List<Long> getGroupTasks(long score) {
        OpenPowerImproveGroupConf groupConf = getGroupConf();
        List<Long> tasks = Lists.newArrayList();
        for (OpenPowerImproveGroupTaskConf task : groupConf.getTasks()) {
            tasks.add(Math.min(score, task.getScore()));
        };
        return tasks;
    }

    public List<Integer> initGroupTaskStatus() {
        OpenPowerImproveGroupConf groupConf = getGroupConf();
        List<Integer> status = Lists.newArrayList();
        for (int i = 0; i < groupConf.getTasks().size(); i++) {
            status.add(0);
        };
        return status;
    }

    public ActivityExhibitionItem toExhibitonItem(UserPowerImproveActInfo info, GameLanguage language) {
        if (this.isViewValid()) {
            return createExhibitonItem(info, language);
        }
        return null;
    }

    private ActivityExhibitionItem createExhibitonItem(UserPowerImproveActInfo info, GameLanguage language) {
        String desc = base.getDesc(language);
        String title = base.getTitle(language);
        ActivityExhibitionItem item = new ActivityExhibitionItem();
        item.background = base.getBackGround();
        item.icon = base.getIcon();
        item.id = base.getId();
        item.startTime = info.getStartTime();
        item.endTime = info.getEndTime();
        item.desc = desc;
        item.title = title;
        item.type = base.getType().id();
        item.banner = base.getBanner();
        if (base.getRecommend()) {
            item.recommend = base.isRecommend();
        }
        return item;
    }

    public int getRankLimit() {
        return rankLimit;
    }
    
    public List<OpenPowerImproveRankConf> getRankConfs() {
        return rankConfs;
    }
    
    public OpenPowerImproveRankConf getRankConf(int rank) {
        for (OpenPowerImproveRankConf conf : rankConfs) {
            if (conf.inRank(rank)) {
                return conf;
            }
        }
        return null;
    }
    
}
