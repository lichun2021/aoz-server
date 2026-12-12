package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.GameEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.google.common.collect.Lists;
import org.dom4j.Element;

import java.util.List;

public class AnniversaryCakeActivityConf extends CommonActivityConf {

    public static enum AnniCakeActivityType implements GameEnum {
        ChristmasGift(1)
        ;

        AnniCakeActivityType(int id) {
            this.id = id;
        }

        private final int id;

        @Override
        public int id() {
            return id;
        }
    }

    protected List<Reward> extraReward = Lists.newArrayList();
    protected List<AnniversaryCakeTask> tasks = Lists.newArrayList();
    protected int actType; // 活动关联类型，1：关联城内掉落，使用城内掉落的levelRewardConf

    @Override
    public void init() {
        parseBase();
        parseTasks();
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            extraReward = ConfUtil.parseRewardStr(row.getString("addReward"));
            actType = row.getInt("type", 1);
        }
    }

    private void parseTasks() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null) return;
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            AnniversaryCakeTask task = new AnniversaryCakeTask(row.getInt("taskId"), row.getInt("typeID"),
                    row.getInt("requirement"), row.getInt("jump", 0));
            tasks.add(task);
        }
    }

    public List<Reward> getExtraReward() {
        return extraReward;
    }

    public List<AnniversaryCakeTask> getTasks() {
        return tasks;
    }

    public List<String> getTitles(GameLanguage lan) {
        List<String> ret = Lists.newArrayList();
        for (int i = 1; i <= tasks.size(); i++) {
            String text = base.getl10nText(i + "_title", lan);
            if (text == null) {
                break;
            }
            ret.add(text);
        }
        return ret;
    }

    public List<String> getDes(GameLanguage lan) {
        List<String> ret = Lists.newArrayList();
        for (int i = 1; i <= tasks.size(); i++) {
            String text = base.getl10nText(i + "_des", lan);
            if (text == null) {
                break;
            }
            ret.add(text);
        }
        return ret;
    }

    public AnniversaryCakeTask getTask(int id) {
        for (AnniversaryCakeTask task : tasks) {
            if (task.getId() == id) {
                return task;
            }
        }
        return null;
    }

    public int getActType() {
        return actType;
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        ActivityExhibitionItem view = super.toExhibitonItem(userId);
        if (view != null) {
            view.actTheme = this.base.getTheme();
        }
        return view;
    }

    public static class AnniversaryCakeTask {
        private int id;
        private int type;
        private int target;
        private int jump;
        public AnniversaryCakeTask() {

        }

        public AnniversaryCakeTask(int id, int type, int target, int jump) {
            this.id = id;
            this.type = type;
            this.target = target;
            this.jump = jump;
        }

        public int getId() {
            return id;
        }

        public int getType() {
            return type;
        }

        public int getTarget() {
            return target;
        }

        public int getJump() {
            return jump;
        }
    }
}
