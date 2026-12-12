package com.camelgames.doomsdayserver.survivalwar.replay;

import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

import java.io.Serializable;

public class SurvivalWarReplayInitAlli implements Serializable {
    private static final long serialVersionUID = 1L;
    @JSONField(name = "id")
    public long id;
    @JSONField(name = "n")
    public String name;
    @JSONField(name = "sn")
    public String shortName;
    @JSONField(name = "l")
    public GameLanguage language;
    @JSONField(name = "f")
    public String flag;
    @JSONField(name = "cf")
    public long customFlag;
    @JSONField(name = "cfe")
    public int customFlagEffect;
    @JSONField(name = "p")
    public long power;
    @JSONField(name = "s")
    public int serverId;

    @JSONField(serialize = false, deserialize = false)
    public ViewAlliance toView() {
        ViewAlliance view = new ViewAlliance();
        view.id = this.id;
        view.name = this.name;
        view.shortName = this.shortName;
        view.language = this.language.id();
        view.flag = AllianceService.instance.getFlag(this.flag, this.customFlag, this.customFlagEffect);
        view.power = this.power;
        view.serverId = this.serverId;
        return view;
    }
}
