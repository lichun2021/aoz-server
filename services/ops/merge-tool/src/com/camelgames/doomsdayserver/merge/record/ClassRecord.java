package com.camelgames.doomsdayserver.merge.record;

import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.camelgames.doomsdayserver.merge.service.modifier.AllianceModifier;
import com.camelgames.doomsdayserver.merge.service.modifier.EntryModifier;
import com.camelgames.doomsdayserver.merge.service.modifier.UserModifier;
import com.camelgames.storage.OwnerType;

public class ClassRecord {
    public Class clasz;
    public boolean clearKey = false; // 是否需要清除主键
    public List<Class> preClasz = null; // 需要先处理的class
    public boolean supportBatch = true;
    public AtomicInteger totalCount = new AtomicInteger(); // 需要处理的源数据库总行数
    public AtomicInteger processCount = new AtomicInteger(); // 已经处理的源数据库行数
    public AtomicInteger targetCount = new AtomicInteger(); // 保存到目标数据库的行数
    public boolean isArray = false;
    public Date startTime = null;
    public Date endTime = null;
    public boolean success = false;
    private final static int batchSize = 100;
    public boolean finished = false;
    public OwnerType ownerType;
    public UserModifier userModifier;
    public AllianceModifier allianceModifier;
    public List<EntryModifier> customModifiers;
    public String toString() {
        return clasz.toString() + ",clearKey:" + clearKey ;
    }

    public String toDebugString() {
        StringBuilder sb = new StringBuilder();
        sb.append(clasz.toString() + "\t");
        sb.append("clearKey:" + clearKey + "\t");

        sb.append("preClasz:" + toDebugString(preClasz) + "\t");

        sb.append("batch:" + supportBatch + "\t");
        sb.append("array:" + isArray + "\t");
        sb.append("owner:" + ownerType.toString() + "\t");
        sb.append("userModifier:" + new Boolean(userModifier != null).toString() + "\t");
        sb.append("allianceModifier:" + new Boolean(allianceModifier != null).toString() + "\t");
        sb.append("customModifier:" + new Integer(customModifiers == null ? 0 : customModifiers.size()).toString() + "\t");
        return sb.toString();
    }

    private String toDebugString(List<Class> preClasz) {
        if (preClasz == null || preClasz.size() == 0) {
            return "null";
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append(preClasz.get(0).getName().toString());
            for (int i = 1; i < preClasz.size(); ++i) {
                sb.append(",");
                sb.append(preClasz.get(i).getName());
            }
            return sb.toString();
        }
    }

    public String getClassName() {
        return clasz.getName();
    }

    public int getbatchSize() {
        return batchSize;
    }
}
