package com.camelgames.doomsdayserver.configs;

import java.util.Set;

import com.camelgames.doomsdayserver.ServerEnums.TutorialType;
import com.google.common.collect.Sets;

public class TutorialTaskConf {

    private int taskGid;
    private TutorialType type;
    private Set<Integer> v1;
    private int v2;

    public TutorialTaskConf() {

    }

    public void init(Row row) {
        this.taskGid = row.getCellByName("TaskID").getInt();
        this.type = TutorialType.getById(row.getCellByName("TaskType").getInt());
        String v1Str = row.getCellByName("TaskData1").getString();
        v1 = Sets.newHashSet();
        String[] v1s = v1Str.split(",");
        if (v1s == null || v1s.length == 0) {
            v1.add(0);
        } else {
            for (String s : v1s) {
                v1.add(Integer.parseInt(s));
            }
        }
        this.v2 = row.getCellByName("TaskData2").getInt();
    }

    public int getTaskGid() {
        return taskGid;
    }

    public TutorialType getType() {
        return type;
    }

    public Set<Integer> getV1() {
        return v1;
    }

    public int getV2() {
        return v2;
    }

}
