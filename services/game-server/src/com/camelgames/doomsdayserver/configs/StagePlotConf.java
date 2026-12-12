package com.camelgames.doomsdayserver.configs;

import org.apache.commons.lang.StringUtils;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class StagePlotConf extends MessageBase {

    private int id;
    private int gid;
    private int scenario;
    private int nextScenario;
    private String text;
    private String name;
    private int left;
    private int mid;
    private int right;
    private int lightdark;
    private String stageAction;
    private String soundEffect;
    private String flip;
    
    public void init(Row row) throws Exception {
        this.id = row.getCellByName("id").getInt();
        this.gid = row.getCellByName("gid").getInt();
        this.scenario = row.getCellByName("scenario").getInt(0);
        this.nextScenario = row.getCellByName("nextScenario").getInt(0);
        this.text = row.getCellByName("text").getString("");
        this.name = row.getCellByName("name").getString("");
        this.left = row.getCellByName("left").getInt(0);
        this.mid = row.getCellByName("mid").getInt(0);
        this.right = row.getCellByName("right").getInt(0);
        this.lightdark = row.getCellByName("lightdark").getInt(0);
        this.stageAction = row.getCellByName("action").getString("");
        this.soundEffect = row.getCellByName("soundEffect").getString("");
        this.flip = row.getCellByName("flip").getString("");
        
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }
    
    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "s")
    public int getScenario() {
        return scenario;
    }

    @MessageField(name = "n_s")
    public int getNextScenario() {
        return nextScenario;
    }

    @MessageField(name = "text")
    public String getText() {
        return text;
    }

    @MessageField(name = "n")
    public String getName() {
        return name;
    }

    @MessageField(name = "l")
    public int getLeft() {
        return left;
    }

    @MessageField(name = "m")
    public int getMid() {
        return mid;
    }

    @MessageField(name = "r")
    public int getRight() {
        return right;
    }

    @MessageField(name = "l_d")
    public int getLightdark() {
        return lightdark;
    }

    @MessageField(name = "a")
    public Integer getStageAction() {
        if (StringUtils.isEmpty(stageAction)) {
            return null;
        } else {
            return Integer.parseInt(stageAction);
        }
    }
    
    @MessageField(name = "s_e")
    public String getSoundEffect() {
        return soundEffect;
    }

    @MessageField(name = "f")
    public String getFlip() {
        return flip;
    }


}
