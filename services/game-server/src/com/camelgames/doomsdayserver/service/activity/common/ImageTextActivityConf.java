package com.camelgames.doomsdayserver.service.activity.common;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

public class ImageTextActivityConf {

    private static final String defaultFormatter = "\"v\": \"%s\",";

    protected ActivityBaseConf base;
    protected Map<String, String> formatConf = Maps.newHashMap();
    protected Map<GameLanguage, String> title1Conf = Maps.newHashMap();
    protected Map<GameLanguage, String> title2Conf = Maps.newHashMap();
    protected Multimap<GameLanguage, String> contentConf = ArrayListMultimap.create();
    protected Map<String, String> jumpConf = Maps.newHashMap();
    protected Map<String, String> jumpLinkConf = Maps.newHashMap();

    public ImageTextActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseFormatConf();
        parseTextConf();
        parseJumpConf();
    }

    private void parseFormatConf() {
        Element root = base.getXml().getRootElement().element("format_conf");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String id = row.getCellByName("id").getString();
            String prototype = row.getCellByName("prototype").getString();
            if (Strings.isNullOrEmpty(id)) {
                break;
            }
            formatConf.put(id, prototype);
        }
    }

    private void parseTextConf() {
        Element root = base.getXml().getRootElement().element("content_conf");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String type = row.getCellByName("type").getString();
            if (Strings.isNullOrEmpty(type)) {
                break;
            }
            if (type.equals("title")) {
                String formatStr = row.getCellByName("format").getString();
                for (GameLanguage lan : GameLanguage.values()) {
                    String t = row.getCellByName(lan.toString()).getString();
                    if (formatStr.equalsIgnoreCase("title_1")) {
                        this.title1Conf.put(lan, t);
                    } else if (formatStr.equals("title_2")) {
                        this.title2Conf.put(lan, t);
                    }
                }
            } else if (type.equals("content")) {
                String formatStr = formatConf.get(row.getCellByName("format").getString());
                for (GameLanguage lan : GameLanguage.values()) {
                    this.contentConf.put(lan, toFormat(formatStr, row.getCellByName(lan.toString()).getString()));
                }
            }
        }
    }

    private void parseJumpConf() {
        Element root = base.getXml().getRootElement().element("jump_conf");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String k = row.getCellByName("ID").getString();
            String v = row.getCellByName("jump").getString();
            int iftrue = row.getCellByName("iftrue").getInt();
            String link = row.getCellByName("link").getString();
            if (!Strings.isNullOrEmpty(k) && iftrue > 0) {
                this.jumpConf.put(k, v);
                this.jumpLinkConf.put(k, link);
            }
        }
    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public ActivityExhibitionItem toExhibitonItem(GameLanguage lan) {
        ActivityExhibitionItem item = this.base.toExhibitonItem(lan);
        if (item != null) {
            item.title = this.title1Conf.get(lan);
            item.desc = this.title1Conf.get(lan);
        }
        return item;
    }

    private String toFormat(String formatter, String str) {
        if (StringUtil.isNullOrTrimEmpty(formatter)) {
            formatter = defaultFormatter;
        }
        return String.format(formatter, str);
    }

    private String getText(Multimap<GameLanguage, String> map, GameLanguage lan) {
        Collection<String> list = map.get(lan);
        if (list.isEmpty()) {
            list = map.get(GameLanguage.en_US);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (String str : list) {
            sb.append("[{");
            sb.append(str);
            sb.append("}],");
        }
        sb.deleteCharAt(sb.lastIndexOf(","));
        sb.append("]");
        return sb.toString();
    }

    public String getContent(GameLanguage lan) {
        return this.getText(this.contentConf, lan);
    }

    public List<String> getJumpIds() {
        List<String> list = Lists.newArrayList();
        for (Entry<String, String> ent : this.jumpConf.entrySet()) {
            list.add(ent.getKey());
            list.add(ent.getValue());
        }
        return list;
    }
    
    public List<String> getJumpLinks() {
        List<String> list = Lists.newArrayList();
        for (Entry<String, String> ent : this.jumpLinkConf.entrySet()) {
            list.add(ent.getKey());
            list.add(ent.getValue());
        }
        return list;
    }

}
