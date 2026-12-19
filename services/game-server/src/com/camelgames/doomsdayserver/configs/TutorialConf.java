package com.camelgames.doomsdayserver.configs;

import java.io.File;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.FileUtils;
import com.google.common.collect.Lists;

public class TutorialConf extends MessageBase {

    private int id;
    private int type;
    private int screenType;
    private int startType;
    private int startType2;
    private Set<Integer> startRequire;
    private int startCount;
    private int taskGid;
    private List<String> tutorialContent;
    private List<String> tutorialContent2;
    private int showGid;
    private int isPosterity;
    private String areamark;
    private int story;

    public TutorialConf() {

    }

    private List<String> readContent(String content, boolean canBeNull) {
        if (content == null || content.length() == 0) {
            if (canBeNull) {
                return Lists.newArrayList();
            } else {
                throw new RuntimeException("tutorial conf can not be null.");
            }
        }
        if (!content.startsWith("guide")) {
            return Lists.newArrayList(content);
        }
        String[] races = content.split(",");
        if (races.length == 1) {
            String fileContent = FileUtils.readAllText("conf" + File.separator + "guide" + File.separator + races[0] + ".conf");
            Assertion.isTrue(fileContent != null && fileContent.length() > 0, "read file error.filename=%s", races[0]);
            return Lists.newArrayList(fileContent);
        }
        List<String> res = Lists.newArrayList();
        for (String sub : races) {
            String s[] = sub.split("_");
            String fileContent = FileUtils.readAllText("conf" + File.separator + "guide" + File.separator + sub + ".conf");
            Assertion.isTrue(fileContent != null && fileContent.length() > 0, "read file error.filename=%s", sub);
            res.add(fileContent);
            continue;
        }
        if (res.size() != 1 && res.size() != 4) {
            throw new RuntimeException("tutorial conf length error.content=" + content);
        }
        return res;
    }

    public void init(Row row) {
        this.id = row.getCellByName("GuideID").getInt();
        this.type = row.getCellByName("GuideType").getInt(0);
        this.screenType = row.getCellByName("GuideScreen").getInt();
        this.startType = row.getCellByName("StartType").getInt();
        this.startType2 = row.getCellByName("StartType2").getInt(0);
        String startRequireStr = row.getCellByName("StartTypeCount").getString();
        this.startRequire = GameUtility.parseConfigIdsToIntArr(startRequireStr);
        this.startCount = GameUtility.parseConfigValueToIntArr(startRequireStr);
        this.taskGid = row.getCellByName("TaskGid").getInt(0);
        this.tutorialContent = readContent(row.getCellByName("GuideContent").getString(""), false);
        this.tutorialContent2 = readContent(row.getCellByName("GuideContent2").getString(""), true);
        this.showGid = row.getCellByName("ShowGid").getInt(0);
        this.isPosterity = row.getCellByName("IsPosterity").getInt(0);
        this.areamark = row.getCellByName("areamark").getString();
        this.story = row.getCellByName("story").getInt(0);
    }

    public static TutorialConf fromJson(JSONObject obj) {
        TutorialConf c = new TutorialConf();
        c.id = obj.getIntValue("id");
        c.type = obj.getIntValue("t");
        c.screenType = obj.getIntValue("st");
        c.startType = obj.getIntValue("rt");
        c.startType2 = obj.getIntValue("rt2");
        c.startRequire = new LinkedHashSet<Integer>();
        JSONArray srArr = obj.getJSONArray("sr");
        if (srArr != null) {
            for (int i = 0; i < srArr.size(); i++) {
                c.startRequire.add(srArr.getIntValue(i));
            }
        }
        c.startCount = obj.getIntValue("sc");
        c.taskGid = 0;
        c.tutorialContent = Lists.newArrayList();
        JSONArray tcArr = obj.getJSONArray("tc");
        if (tcArr != null) {
            for (int i = 0; i < tcArr.size(); i++) {
                c.tutorialContent.add(tcArr.getString(i));
            }
        }
        c.tutorialContent2 = Lists.newArrayList();
        JSONArray tc2Arr = obj.getJSONArray("tc2");
        if (tc2Arr != null) {
            for (int i = 0; i < tc2Arr.size(); i++) {
                c.tutorialContent2.add(tc2Arr.getString(i));
            }
        }
        c.showGid = obj.getIntValue("s_gid");
        c.isPosterity = obj.getIntValue("isPosterity");
        c.areamark = obj.getString("areamark") != null ? obj.getString("areamark") : "";
        c.story = obj.getIntValue("story");
        return c;
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "st")
    public int getScreenType() {
        return screenType;
    }

    @MessageField(name = "rt")
    public int getStartType() {
        return startType;
    }

    @MessageField(name = "rt2")
    public int getStartType2() {
        return startType2;
    }

    @MessageField(name = "sr")
    public List<Integer> getStartRequire() {
        return Lists.newArrayList(startRequire);
    }

    @MessageField(name = "sc")
    public int getStartCount() {
        return startCount;
    }

    public int getTaskGid() {
        return taskGid;
    }

    @MessageField(name = "tc")
    public List<String> getTutorialContent() {
        return tutorialContent;
    }

    @MessageField(name = "tc2")
    public List<String> getTutorialContent2() {
        return tutorialContent2;
    }
    
    @MessageField(name = "s_gid")
    public int getShowGid(){
        return showGid;
    }
    
    @MessageField()
    public int getIsPosterity() {
        return isPosterity;
    }
    
    @MessageField()
    public String getAreamark(){
        return areamark;
    }

    @MessageField(name = "story")
    public int getStory() {
        return story;
    }

}
