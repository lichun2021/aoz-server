package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMarchSpeedPackageInfo extends MessageBase {

    @MessageField(name = "usr")
    public ViewUserSimple user;
    @MessageField(name = "tc")
    public Integer totalCount;
    @MessageField(name = "gc")
    public Integer gotCount;
    @MessageField(name = "p_gid")
    public Integer packageGid;
    @MessageField(name = "gusr")
    public List<ViewMarchSpeedPackageUser> gotUsers;

    public static class ViewMarchSpeedPackageUser extends MessageBase {

        @MessageField(name = "t")
        public Integer time;
        @MessageField(name = "rew")
        public Reward reward;
        @MessageField(name = "u")
        public Long userId;
        @MessageField(name = "n")
        public String userName;
        @MessageField(name = "ic")
        public Long icon;
        @MessageField(name = "cic")
        public Long customIcon;
        @MessageField(name = "a")
        public String allianceShortName;

    }
}
