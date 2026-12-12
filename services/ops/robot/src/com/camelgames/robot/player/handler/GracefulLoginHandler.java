package com.camelgames.robot.player.handler;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.robot.enums.LoginStat;
import com.camelgames.robot.msg.MsgHandler;
import com.camelgames.robot.player.PlayerActor;
import com.camelgames.robot.player.PlayerInfo;
import com.camelgames.robot.player.reqmsg.GracefulLogin;
import com.camelgames.robot.player.rspmsg.QueryPlayerInfoRsp;
import com.camelgames.robot.util.DBTool;
import com.google.common.collect.Lists;

public class GracefulLoginHandler implements MsgHandler<PlayerActor, GracefulLogin> {
    @Override
    public void handle(PlayerActor related, GracefulLogin recved) throws Exception {
        PlayerInfo player = related.getPlayer();

        try {
            switch (player.getStrategy().loginStat) {
                case WaitConnectSSO:
                    this.doSSOGetServerList(player);
                    player.getStrategy().loginStat = LoginStat.WaitLogin;
                    break;
                case WaitLogin:
                    this.doTcpLogin(player);
                    player.getStrategy().loginStat = LoginStat.WaitLoginTcpResponse;
                    break;
                case WaitLoginTcpResponse:
                    break;
                case LoginSuccess:
                    this.doInitLogin(player);
                    player.getStrategy().loginStat = LoginStat.Login;
                    break;
                case Login:
                    break;
                case SessionClosed:
                    break;
                default:
                    break;
            }
        } catch (Exception exp) {

        }

        recved.replyTo.tell(new QueryPlayerInfoRsp(player));
    }

    private void doSSOGetServerList(PlayerInfo player) throws Exception {
        // 不弹验证码
        DBTool.getDBTool(DBTool.SSO).executeUpdate("update ip_count set ip='172.58.163.112', ip_country_code='US' where user_id=" + player.getStrategy().playerId, new Object[] {});

        player.log("ssoGetServerList auth_key={} server_url={}", player.getStrategy().authKey, player.getStrategy().serverUrl);
        System.out.println("ssoGetServerList auth_key=" + player.getStrategy().authKey + " server_url=" + player.getStrategy().serverUrl);
    }

    public void doTcpLogin(PlayerInfo player) throws Exception {
        player.getTcp().createSession();

        RPCLogin.Request login = new RPCLogin.Request();
        login.authKey = player.getStrategy().authKey;
        login.channel = "camel_google_dev";
        login.language = GameEnums.GameLanguage.zh_CN.id();
        login.mailIds = Lists.newArrayList();
        login.commonRequest.confVersion = 1;
        login.countryCode = "CN";
        player.getTcp().sendMessage(null, login);
        player.log("send RPCLogin.Request");
        System.out.println("send RPCLogin.Request");
    }

    /**
     * 做一些初始化操作 慎用
     * @param player
     * @throws Exception
     */
    private void doInitLogin(PlayerInfo player) throws Exception {
//        JdbcDBTool dbTool = DBTool.getServer(player.getStrategy().playerServer);
//
//        int mojo = 100000000;
//
//        List<String> sqls = Lists.newArrayList();
//        sqls.add("update user_info set mojo=" + mojo + " where id=" + player.getId());
//        sqls.add("update user_info set create_time=" + Time.nowInt() + " where id=" + player.getId());
//        sqls.add("delete from user_captcha where id=" + player.getId());
//        Map<Integer, Integer> initItems = Maps.newHashMap();
//        initItems.put(GlobalType.itemWarHorn.id(), 0);
//        initItems.put(GlobalType.itemMagicCrystal.id(), 0);
//        initItems.put(GlobalType.itemUserXpCard.id(), 8);
//
//        for (Map.Entry<Integer, Integer> ent : initItems.entrySet()) {
//            sqls.add("delete from item_info where gid=" + ent.getKey() + " and user_id=" + player.getId());
//            sqls.add("insert into item_info (`user_id`, `gid`, `level`, `count`, `expire_time`) VALUES ('" + player.getId() + "', '" + ent.getKey() + "', '" + ent.getValue() + "', '10000000', '0');");
//        }
//
//        sqls.add("UPDATE `user_army` SET `soldier_map`='" + GameUtility.convertListToString(player.getStrategy().initSoliders) + "' WHERE `user_id`=" + player.getId());
//        sqls.add("update tutorial_info set finish=1, agree_user_term=1, eu_term=1 where user_id=" + player.getId());
//
//        // 队列数量上限
//        sqls.add("delete from user_buff_test where user_id=" + player.getId() + " and v1=" + TechEffectType.toQueue.id());
//        sqls.add("insert into user_buff_test (`user_id`, `v1`, `v2`, `info_type`) VALUES (" + player.getId() + ", " + TechEffectType.toQueue.id() + ", '5', '" + UserBuffTest.DevUserInfoType.UserBuff
//                .name() + "');");
//
//        // 队伍士兵上限
//        sqls.add("delete from user_buff_test where user_id=" + player.getId() + " and v1=" + TechEffectType.troopSoldierLimit.id());
//        sqls.add("insert into user_buff_test (`user_id`, `v1`, `v2`, `info_type`) VALUES (" + player.getId() + ", " + TechEffectType.troopSoldierLimit.id() + ", '10000000', '"
//                + UserBuffTest.DevUserInfoType.UserBuff.name() + "');");
//
//        // 协防上限
//        sqls.add("delete from user_buff_test where user_id=" + player.getId() + " and v1=" + TechEffectType.reforcementCapacity.id());
//        sqls.add("insert into user_buff_test (`user_id`, `v1`, `v2`, `info_type`) VALUES (" + player.getId() + ", " + TechEffectType.reforcementCapacity.id() + ", '10000000', '"
//                + UserBuffTest.DevUserInfoType.UserBuff.name() + "');");
//
//        sqls.forEach(sql -> dbTool.executeUpdate(sql, new Object[] {}));
//
//        player.log("send LoginInit");
//
//        String newName = "Robot" + player.getId();
//        if (! StrUtil.equals(newName, player.getPlayerName())) {
//            RPCSetName.Request req = new RPCSetName.Request();
//            req.name = newName;
//            req.useMojo = true;
//            player.getTcp().sendMessage(null, req);
//        }
    }
}
