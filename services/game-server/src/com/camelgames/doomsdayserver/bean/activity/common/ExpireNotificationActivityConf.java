package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.dom4j.Element;

import java.util.List;

public class ExpireNotificationActivityConf extends CommonActivityConf {

    private int type;
    private int theme;

    private List<SubNotificationActivityConf> subtasks = Lists.newArrayList();

    public class SubNotificationActivityConf {
        private int id;
        private String icon;
        private long endTime;
        private int object; // 支付类型或者道具gid
        private int jump;

        public SubNotificationActivityConf(Row row) {
            this.id = row.getInt("id");
            this.icon = row.getString("icon");
            this.endTime = Time.getDateTime1(row.getString("EndTime"));
            this.object = row.getInt("object");
            this.jump = row.getInt("jump");
        }

        public int getId() {
            return id;
        }

        public String getIcon() {
            return icon;
        }

        public long getEndTime() {
            return endTime;
        }

        public int getObject() {
            return object;
        }

        public int getJump() {
            return jump;
        }

        public boolean isPaymentType() {
            return GameEnums.PaymentType.getPaymentTypeById(object) != null;
        }
    }


    @Override
    public void init() {
        parseType();
        parseSubTasks();
    }

    private void parseType() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) return;

        List<Element> elements = root.elements();
        for (Element element : elements) {
            Row row = new Row(element);
            type = row.getInt("type");
            theme = row.getInt("theme");
        }
    }

    private void parseSubTasks() {
        Element root = base.getXml().getRootElement().element("subtasks");
        if (root == null) return;

        List<Element> elements = root.elements();
        for (Element element : elements) {
            Row row = new Row(element);
            SubNotificationActivityConf conf = new SubNotificationActivityConf(row);
            subtasks.add(conf);
        }
    }

    public List<SubNotificationActivityConf> getSubtasks() {
        return subtasks;
    }

    public int getType() {
        return type;
    }

    public int getTheme() {
        return theme;
    }
}
