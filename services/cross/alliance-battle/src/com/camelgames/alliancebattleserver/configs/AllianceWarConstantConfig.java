package com.camelgames.alliancebattleserver.configs;

import com.camelgames.tools.FileConfig;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;

public class AllianceWarConstantConfig {

    public static final int cache_timeout = 10;
    public static final float replay_frame_time = 0.1f;
    public static final long frame_requency = (long) (replay_frame_time * 1000);
    public static int alli_battle_server_id;
    public static String alli_battle_server_url;
    // 观战延迟时间
    // 每次下发给用户30秒的播放数据
    final public static long replay_time = Time.Second * 30;

    public void init() {
        FileConfig config = new FileConfig();
        config.setConfigFileName("system.conf");
        config.init();

        alli_battle_server_id = MathUtils.parseInt(config.getProperty("alli_battle_server_id"));
        alli_battle_server_url = config.getProperty("alli_battle_server_url");

    }

}
