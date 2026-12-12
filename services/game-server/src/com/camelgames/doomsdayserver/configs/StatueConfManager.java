package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStatue;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStatue.ViewStatueJson;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStatueBuff;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStatueBuff.ViewStatueBuffJson;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStatueSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStatueSkill.ViewStatueSkillJson;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class StatueConfManager {

    public static List<ViewStatue> toList(String str) {
        List<ViewStatue> ret = Lists.newArrayList();
        if (Strings.isNullOrEmpty(str)) {
            return ret;
        }
        List<ViewStatueJson> jsonList = JSON.parseObject(str, new TypeReference<List<ViewStatueJson>>() {
        });
        for (ViewStatueJson j : jsonList) {
            ViewStatue v = new ViewStatue();
            v.soliderType = j.soliderType;
            v.state = j.state;
            v.totalLvl = j.totalLvl;
            v.totalPower = j.totalPower;
            for (ViewStatueBuffJson t : j.buffs) {
                ViewStatueBuff b = new ViewStatueBuff();
                b.gid = t.gid;
                b.advanceLvl = t.advanceLvl;
                b.strengthLvl = t.strengthLvl;
                v.buffs.add(b);
            }
            for (ViewStatueSkillJson t : j.skills) {
                ViewStatueSkill b = new ViewStatueSkill();
                b.gid = t.gid;
                b.state = t.state;
                v.skills.add(b);
            }
            ret.add(v);
        }
        return ret;
    }

    public static String toString(List<ViewStatue> jsonList) {
        List<ViewStatueJson> ret = Lists.newArrayList();
        for (ViewStatue j : jsonList) {
            ViewStatueJson v = new ViewStatueJson();
            v.soliderType = j.soliderType;
            v.state = j.state;
            v.totalLvl = j.totalLvl;
            v.totalPower = j.totalPower;
            for (ViewStatueBuff t : j.buffs) {
                ViewStatueBuffJson b = new ViewStatueBuffJson();
                b.gid = t.gid;
                b.advanceLvl = t.advanceLvl;
                b.strengthLvl = t.strengthLvl;
                v.buffs.add(b);
            }
            for (ViewStatueSkill t : j.skills) {
                ViewStatueSkillJson b = new ViewStatueSkillJson();
                b.gid = t.gid;
                b.state = t.state;
                v.skills.add(b);
            }
            ret.add(v);
        }
        return JSON.toJSONString(ret);
    }

}
