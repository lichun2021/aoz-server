package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.CustomPaymentConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class OpenCustomActivityConf {

    protected ActivityBaseConf base;
    protected int time1;
    protected int time2;
    protected int time3;
    protected List<CustomPaymentConf> ruleList = Lists.newArrayList();

    private final String mail_title = "4";
    private final String mail_content = "5";

    public OpenCustomActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseRules();
        parseTime();
    }

    private void parseRules() {
        Element root = base.getXml().getRootElement().element("rules");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int size = row.getCellByName("channel").getString().split(",").length;
            for (int index = 0; index < size; index++) {
                CustomPaymentConf conf = new CustomPaymentConf(row, index);
                ruleList.add(conf);
            }
        }
    }

    private void parseTime() {
        Element root = base.getXml().getRootElement().element("time");
        if (root == null) {
            return;
        }
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String s = row.getCellByName("time1").getString();
            if (Strings.isNullOrEmpty(s))
                return;
            time1 = row.getCellByName("time1").getInt();
            time2 = row.getCellByName("time2").getInt();
            time3 = row.getCellByName("time3").getInt();
        }
    }

    public long getId() {
        return base.getId();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public int getBeginHour() {
        return time1;
    }

    public int getFinishHour() {
        return time2;
    }

    public ActivityExhibitionItem toExhibitonItem(GameLanguage language) {
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(language)) && !StringUtils.isEmpty(this.base.getDesc(language))) {
                String desc = this.base.getDesc(language);
                String title = this.base.getTitle(language);
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = this.base.getBeginTime();
                item.endTime = this.base.getEndTime();
                item.desc = desc;
                item.title = title;
                item.type = this.base.getType().id();
                return item;
            }
        }
        return null;
    }

    public String getMailTitle(GameLanguage language) {
        return this.base.getl10nText(this.mail_title, language);
    }

    public String getMailContent(GameLanguage language) {
        return this.base.getl10nText(this.mail_content, language);
    }

    public List<CustomPaymentConf> getRuleList() {
        return ruleList;
    }

}
