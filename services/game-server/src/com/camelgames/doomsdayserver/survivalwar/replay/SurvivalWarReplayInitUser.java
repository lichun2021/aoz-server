package com.camelgames.doomsdayserver.survivalwar.replay;

import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.messages.view.ViewUserSimple;

import java.io.Serializable;

public class SurvivalWarReplayInitUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @JSONField(name = "id")
    public long id;
    @JSONField(name = "n")
    public String name;
    @JSONField(name = "lan")
    public GameLanguage language = GameLanguage.en_US;
    @JSONField(name = "aid")
    public long allianceId;
    @JSONField(name = "si")
    public long systemIcon = -1l;
    @JSONField(name = "ci")
    public long customIcon = -1l;
    @JSONField(name = "s")
    public int serverId;
    @JSONField(name = "p")
    public int power;
    @JSONField(name = "ul")
    public int userLevel;
    @JSONField(name = "ib")
    public int iconBox;
    @JSONField(name = "cl")
    public int cityLevel;

    @JSONField(serialize = false, deserialize = false)
    public ViewUserSimple toView() {
        ViewUserSimple view = new ViewUserSimple();
        view.id = this.id;
        view.name = this.name;
        view.allianceId = this.allianceId;
        view.serverId = this.serverId;
        return view;
    }

}
