package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DecorateConfManager {

    public static DecorateConf getDecorateConf(int gid) {
        return ConfigManager.getInstance().getDecoConfMap().get(gid);
    }

    public static DecorateLevelupConf getDecorateLevelupConf(int gid, int level) {
        DecorateConf conf = getDecorateConf(gid);
        if (!conf.canLevelup()) {
            return null;
        }
        for (DecorateLevelupConf lvConf : conf.getLevels()) {
            if (lvConf.getLevel() == level) {
                return lvConf;
            }
        }
        return null;
    }

    public static DecorateSuitConf getDecorateSuitConf(int gid, int level) {
        DecorateConf conf = getDecorateConf(gid);
        if (!conf.isSuit()) {
            return null;
        }
        Map<Integer, DecorateSuitConf> suitConfs = conf.getSuits().stream().collect(Collectors.toMap(c -> c.getLevel(), c -> c));
        if (level > suitConfs.size()) {
            return suitConfs.get(suitConfs.size());
        } else {
            return suitConfs.get(level);
        }
    }
    
    public static DecorateDockConf getDecorateDockConf(int gid, int level) {
        List<DecorateDockConf> confs = ConfigManager.getInstance().getDecorateDockConf().get(gid);
        if (confs == null || level >= confs.size()) {
            return null;
        }
        return confs.get(level);
    }

    public static DecoratePatchConf getDecoratePatchConf(int piecesGid) {
        return ConfigManager.getInstance().getDecoratePatchConfMap().get(piecesGid);
    }

    public static boolean isDecoratePatch(int gid) {
        return ConfigManager.getInstance().getDecoratePatchConfMap().containsKey(gid);
    }
}
