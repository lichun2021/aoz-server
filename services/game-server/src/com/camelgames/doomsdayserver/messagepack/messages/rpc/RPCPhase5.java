package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Phase 5 MessagePack Config, View & RPC DTO Definitions.
 *
 * Verified verbatim against official-apk/extracted/lua/:
 *   RPCs (last 2 non-excluded client RPCs -> 100.0% non-excluded RPC coverage):
 *     1. 810042 DirectFinishStageTask ({tid})  -> {tid, finished, g_id, g_f, r, tasks}
 *     2. 810065 RemoveMoveFigureNew   ({gids}) -> {m_f_n, removed, ok}
 *
 *   Conf Static DTOs:
 *     - ConfTLOUSUIOpen  (m_u_o_c / m_u_o_c_1 / m_u_o_c_2 / m_u_o_c_3)
 *       Parsed by configs/tlousuiopenconfigs.txt: {id, ar, ic, s, ty, da}
 *     - ConfGLevel       (g_l_c / g_l_c1)
 *       Parsed by tlousuncharted/configs/tlousunchartedconfig_levels.txt: {id, grp, l_t, re, ty, t_l, ul}
 *     - ConfTDArenaConst (tda_const)
 *       Parsed by configs/configsmanager.txt:775: {random_boss_id}
 *     - ConfTDTowerSkinMap (td_t2_skin)
 *       Parsed by towerdefence/tdglobal.txt:334 & dd_mp_tdtowerinfo.txt:170: {t, gid}
 */
public class RPCPhase5 {

    // =========================================================================
    // Conf Static Config DTOs (Phase 5: TLOUS / TLOUSUncharted / TowerDefence 2.0)
    // =========================================================================

    /**
     * Parsed by official Lua: configs/tlousuiopenconfigs.txt
     * Conf wire keys: m_u_o_c (C), m_u_o_c_1 (D), m_u_o_c_2 (F), m_u_o_c_3 (H)
     */
    public static class ConfTLOUSUIOpen extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "ar")
        public Integer area;

        @MessageField(name = "ic")
        public String icon;

        @MessageField(name = "s")
        public String show;

        /** 1: building level, 2: uncharted/tlous level, 3: whole region building level */
        @MessageField(name = "ty")
        public Integer type;

        /** type=2 -> [unchartedLevel]; type=1/3 -> [buildingId, buildingLevel] */
        @MessageField(name = "da")
        public List<Integer> data = new ArrayList<Integer>();
    }

    /**
     * Parsed by official Lua: tlousuncharted/configs/tlousunchartedconfig_levels.txt
     * Conf wire keys: g_l_c (tlousUnchartedLevelConfigs), g_l_c1 (blockTlousUnchartedLevelConfigs)
     */
    public static class ConfGLevel extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "grp")
        public Integer group;

        /** 0: normal, 1: boss */
        @MessageField(name = "l_t")
        public Integer levelType;

        /** Reward object list [{t, l, c}, ...] parsed via ConvertToRewardList(mp.re) */
        @MessageField(name = "re")
        public List<Reward> reward = new ArrayList<Reward>();

        /** 0: barrel shooting (TLOUS), 1: mowing (Uncharted) */
        @MessageField(name = "ty")
        public Integer type;

        /** mapped level index inside the sub-mode */
        @MessageField(name = "t_l")
        public Integer typeLevel;

        /** 2-tuple flat unlock array [unlockType, unlockData, ...] */
        @MessageField(name = "ul")
        public List<Integer> unlockData = new ArrayList<Integer>();
    }

    /**
     * Parsed by official Lua: configs/configsmanager.txt:775
     * Conf wire key: tda_const
     */
    public static class ConfTDArenaConst extends MessageBase {
        @MessageField(name = "random_boss_id")
        public Integer randomBossId;
    }

    /**
     * Parsed by official Lua: towerdefence/tdglobal.txt:334 & dd_mp_tdtowerinfo.txt:170
     * Conf wire key: td_t2_skin
     */
    public static class ConfTDTowerSkinMap extends MessageBase {
        /** TowerType: 1=Gun, 2=Rocket, 3=Tesla, 4=Laser */
        @MessageField(name = "t")
        public Integer towerType;

        /** Skin item GID: 67829806..67829809 */
        @MessageField(name = "gid")
        public Integer skinGid;
    }

    // =========================================================================
    // 1. DirectFinishStageTask (810042)
    //    Client: ServerAPI:DirectFinishStageTask(taskId) -> { tid = taskId, action = 810042 }
    // =========================================================================

    @MessageAction(action = RPCAction.directFinishStageTask)
    public static class DirectFinishStageTaskRequest extends RequestMessage {
        @MessageField(name = "tid")
        public Integer taskId;
    }

    @MessageAction(action = RPCAction.directFinishStageTask)
    public static class DirectFinishStageTaskResponse extends ResponseMessage {
        @MessageField(name = "tid")
        public Integer taskId;

        @MessageField(name = "finished")
        public Boolean finished;

        @MessageField(name = "g_id")
        public Integer groupId;

        @MessageField(name = "g_f")
        public Boolean groupFinish;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "tasks")
        public List<ViewStageTask> tasks = new ArrayList<ViewStageTask>();
    }

    // =========================================================================
    // 2. RemoveMoveFigureNew (810065)
    //    Client: ServerAPI:RemoveMoveFigureNew(gids) -> { gids = gids, action = 810065 }
    // =========================================================================

    @MessageAction(action = RPCAction.removeMoveFigureNew)
    public static class RemoveMoveFigureNewRequest extends RequestMessage {
        @MessageField(name = "gids")
        public List<Integer> gids;
    }

    @MessageAction(action = RPCAction.removeMoveFigureNew)
    public static class RemoveMoveFigureNewResponse extends ResponseMessage {
        @MessageField(name = "m_f_n")
        public List<Integer> moveFigureNewGids = new ArrayList<Integer>();

        @MessageField(name = "removed")
        public List<Integer> removedGids = new ArrayList<Integer>();

        @MessageField(name = "ok")
        public Boolean ok;
    }
}
