package com.camelgames.doomsdayserver.nppa.test;

import java.util.List;

import com.camelgames.doomsdayserver.nppa.util.NppaUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class NppcTestPre {

    private static final String APPID = "fccec97847d34186b34befda8685455d"; // 应用标识
    private static final String SecretKey = "60d1876314309c7dc847686c5ce8d407"; // 用户密钥
    private static final String bizId = "1101999999"; // 游戏备案识别码

    public static void main(String[] args) throws Exception {
        String timestamps = "" + Time.nowLong(); // 调用时间
        String ai = "23980162058352372"; // 游戏内部成员标识
        String name = "某一"; // 用户姓名
        String idNum = "3776950382014529"; // 用户身份证号码

        // 复制文本到测试页面文本框的时候要特别注意光标一定要在行尾,千万不能放到下一行
        List<String> outputs = Lists.newArrayList();
        // 测试步骤1
        outputs = checkIdCard(timestamps, ai, name, idNum);
        System.out.println("测试步骤1-request-header:" + outputs.get(0));
        System.out.println("测试步骤1-request-body:" + outputs.get(1));

        // 测试步骤2
        outputs = queryIdCard(timestamps, ai);
        System.out.println("测试步骤2-request-header:" + outputs.get(0));
        System.out.println("测试步骤2-request-后缀:" + outputs.get(1));

        // 测试步骤3
        String touristModeStr = "{\"collections\":[{\"no\":1,\"si\":\"c3xy90s5vg25ix9y9xpx5fn8ctvxcmnt\",\"bt\":0,\"ot\":1608619311,\"ct\":2,\"di\":\"cdaxm96a5qy6cqo01zvak3wiwd8t6m7w\"}]}";
        outputs = logInOut(timestamps, touristModeStr);
        System.out.println("测试步骤3-request-header:" + outputs.get(0));
        System.out.println("测试步骤3-request-body:" + outputs.get(1));

        // 测试步骤4
        String playerModeStr = "{\"collections\":[{\"no\":1,\"si\":\"c3xy90s5vg25ix9y9xpx5fn8ctvxcmnt\",\"bt\":0,\"ot\":1608619311,\"ct\":0,\"pi\":\"aga9v6g5y9gixtmf7kzooo7i7wplo7hoofl9gf\"}]}";
        outputs = logInOut(timestamps, playerModeStr);
        System.out.println("测试步骤4-request-header:" + outputs.get(0));
        System.out.println("测试步骤4-request-body:" + outputs.get(1));

    }

    /**
     * 验证实名认证 post
     * 
     * 场景名称： 实名认证接口调用
     * 
     * 场景描述： 请按照以下参数构造实名认证接口调用报文，报文需要和接口调用格式一致，并写在下面固定的窗口内提交，请注意不要出现空格、转义等字符。
     * 
     * @param timestamps
     *            调用时间
     * @param ai
     *            游戏内部成员标识
     * @param name
     *            用户姓名
     * @param idNum
     *            用户身份证号码
     */
    public static List<String> checkIdCard(String timestamps, String ai, String name, String idNum) throws Exception {
        String content = "{\"ai\":\"" + ai + "\",\"name\":\"" + name + "\",\"idNum\":\"" + idNum + "\"}";
        byte[] keyBytes = NppaUtil.hexStringToByte(SecretKey);
        String encryptStr = NppaUtil.aesGcmEncrypt(content, keyBytes);

        StringBuilder sb = new StringBuilder();
        sb.append(SecretKey);
        sb.append("appId" + APPID + "bizId" + bizId + "timestamps" + timestamps);
        sb.append("{\"data\":\"" + encryptStr + "\"}");
        String sign = NppaUtil.sign(sb.toString());

        List<String> ret = Lists.newArrayList();
        ret.add("{\"Content-Type\":\"application/json;charset=utf-8\",\"appId\":\"" + APPID + "\",\"bizId\":\"" + bizId + "\",\"timestamps\":" + timestamps + ",\"sign\":\"" + sign + "\"}");
        ret.add("{\"data\":\"" + encryptStr + "\"}");
        return ret;
    }

    /**
     * 场景名称： 实名认证结果查询接口调用
     * 
     * http://ip:port/api-path?ai=750801558267154
     * 
     * @param timestamps
     *            调用时间
     * @param ai
     *            游戏内部成员标识
     * @param name
     *            用户姓名
     * @param idNum
     *            用户身份证号码
     */
    private static List<String> queryIdCard(String timestamps, String ai) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append(SecretKey);
        sb.append("ai" + ai + "appId" + APPID + "bizId" + bizId + "timestamps" + timestamps);
        String sign = NppaUtil.sign(sb.toString());

        List<String> ret = Lists.newArrayList();
        ret.add("{\"Content-Type\":\"application/json;charset=utf-8\",\"appId\":\"" + APPID + "\",\"bizId\":\"" + bizId + "\",\"timestamps\":" + timestamps + ",\"ai\":\"" + ai + "\",\"sign\":\""
                + sign + "\"}");
        ret.add("ai=" + ai);
        return ret;
    }

    /**
     * 
     * 场景名称： 游戏用户行为数据上报接口调用
     * 
     * @param content
     *            游客模式
     *            {"collections":[{"no":1,"si":"lm52rj2avdjrti8bls3qgu0h9yp5hjqf","bt":0,"ot":1608619311,"ct":2,"di":"96dxe5830sejfd5che29gu966nmme2sf"}]}
     * 
     *            已认证用户模式
     *            {"collections":[{"no":1,"si":"lm52rj2avdjrti8bls3qgu0h9yp5hjqf","bt":0,"ot":1608619311,"ct":0,"pi":"1anhv6witpb94vzkc9vgmgpfe39yi52ovvh09w"}]}
     * 
     */
    private static List<String> logInOut(String timestamps, String content) throws Exception {
        byte[] keyBytes = NppaUtil.hexStringToByte(SecretKey);
        String encryptStr = NppaUtil.aesGcmEncrypt(content, keyBytes);

        StringBuilder sb = new StringBuilder();
        sb.append(SecretKey);
        sb.append("appId" + APPID + "bizId" + bizId + "timestamps" + timestamps);
        sb.append("{\"data\":\"" + encryptStr + "\"}");
        String sign = NppaUtil.sign(sb.toString());

        List<String> ret = Lists.newArrayList();
        ret.add("{\"Content-Type\":\"application/json;charset=utf-8\",\"appId\":\"" + APPID + "\",\"bizId\":\"" + bizId + "\",\"timestamps\":" + timestamps + ",\"sign\":\"" + sign + "\"}");
        ret.add("{\"data\":\"" + encryptStr + "\"}");
        return ret;
    }

}
