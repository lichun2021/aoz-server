package com.camelgames.doomsdayserver.configs;

import java.io.File;

import org.dom4j.DocumentException;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.ServerEnums.TutorialType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.FileUtils;

public class TutorialShowConf extends MessageBase {

    private int id;
    private int boardType;
    private TutorialType type;
    private int valueGid;
    private int value;
    private String icon;
    private String title;
    private String text;
    private String content;

    public TutorialShowConf() {

    }

    public void init(Row row) throws DocumentException {
        this.id = row.getInt("GuideID");
        this.boardType = row.getInt("BoardType");
        this.type = TutorialType.getById(row.getInt("StartType"));
        Assertion.notNull(this.type, "unknow tutorial show type.id={}", this.id);
        String[] requireStr = row.getCellByName("StartTypeCount").getString().split(",");
        if (requireStr.length == 1) {
            valueGid = Integer.parseInt(requireStr[0]);
            value = Integer.parseInt(requireStr[0]);
        } else {
            valueGid = Integer.parseInt(requireStr[0]);
            value = Integer.parseInt(requireStr[1]);
        }
        this.icon = row.getString("GuideIcon");
        this.title = row.getString("BoardTitle");
        this.text = row.getString("BoardText");
        String fileName = row.getCellByName("GuideContent").getString("");
        if (fileName != null && fileName.length() > 0 && fileName.startsWith("guide")) {
            this.content = FileUtils.readAllText("conf" + File.separator + "guide" + File.separator + fileName + ".conf");
            if (this.content == null || this.content.length() == 0) {
                throw new DocumentException("tutor content file read error.guideId=" + this.id);
            }
        } else {
            this.content = fileName == null ? "" : fileName;
        }
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "b_type")
    public int getBoardType() {
        return boardType;
    }

    public TutorialType getType() {
        return type;
    }

    @MessageField(name = "gid")
    public int getValueGid() {
        return valueGid;
    }

    public int getValue() {
        return value;
    }

    @MessageField(name = "icon")
    public String getIcon() {
        return icon;
    }

    @MessageField(name = "title")
    public String getTitle() {
        return title;
    }

    @MessageField(name = "text")
    public String getText() {
        return text;
    }

    @MessageField(name = "content")
    public String getContent() {
        return content;
    }

}