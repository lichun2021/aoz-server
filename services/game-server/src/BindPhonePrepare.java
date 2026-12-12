import com.camelgames.Assertion;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class BindPhonePrepare {
    public static final String DIR = "C:\\Users\\Liguoping\\Desktop\\手机号不走境外\\";

    /**
     * select * from aoz_sso.user_bind_channel where channel='cell';
     */
    private static final String SsoCsv = DIR + "aoz_sso.user_bind_channel.csv";
    private static final String SsoSql = SsoCsv + ".sql";
    private static Multimap<String, String> SsoMap = ArrayListMultimap.create(); // Map<user_id, [cell_11, uuid_36]>

    /**
     * SELECT * FROM aoz_idcard.phone;
     */
    private static final String PhoneCsv = DIR + "aoz_idcard.phone.csv";
    private static final String PhoneSql = PhoneCsv + ".sql";
    private static Map<String, String> PhoneMap = Maps.newHashMap(); // Map<cell_11, uuid_36>

    /**
     * 由于是分批更新的原因,程序需要反复执行N次,直到全服更新完成
     *
     * 每次执行前最好是保证 SsoCsv, PhoneCsv 文件最新
     */
    public static void main(String[] args) throws Exception {
        Set<String> sso_cell_11 = Sets.newHashSet();
        Set<String> sso_uuid_36 = Sets.newHashSet();

        Files.readAllLines(Paths.get(SsoCsv), Charset.defaultCharset()).stream().filter(l -> !l.contains("channel")) //
                .forEach(l -> {
                    String user_id = l.split(",")[1].replace("\"", "");
                    String ch_uid = l.split(",")[3].replace("\"", "");
                    SsoMap.put(user_id, ch_uid);
                    if (ch_uid.length() == 11) {
                        sso_cell_11.add(ch_uid);
                    } else if (ch_uid.length() == 36) {
                        sso_uuid_36.add(ch_uid);
                    } else {
                        Assertion.isTrue(false, RPCErrorType.ErrorDataError, "单点库 ch_uid 长度必须位11位或者36位, 如果为 null, 需要先从单点上删除", ch_uid);
                    }
                });
        System.out.println(new StringBuilder().append("第一步:读取 " + SsoCsv).append("\n")//
                .append("单点库 cell_11 数量=" + sso_cell_11.size()).append("\n")//
                .append("单点库 uuid_36 数量=" + sso_uuid_36.size()).append("\n"));

        Files.readAllLines(Paths.get(PhoneCsv), Charset.defaultCharset()).stream().filter(l -> !l.contains("channel_user_id")) //
                .forEach(l -> {
                    String phone = l.split(",")[1].replace("\"", "");
                    String uuid = l.split(",")[2].replace("\"", "");
                    PhoneMap.put(phone, uuid);
                });
        System.out.println(new StringBuilder().append("第二步:读取 " + PhoneCsv).append("\n") //
                .append("手机库 cell_11<->uuid_36 数量:" + PhoneMap.size()).append("\n"));

        List<String> phoneLines = sso_cell_11.stream().filter(l -> !PhoneMap.containsKey(l)) //
                .map(l -> "INSERT INTO `aoz_idcard`.`phone` (`phone`, `channel_user_id`) VALUES ('" + l + "', '" + UUID.randomUUID().toString() + "');").collect(Collectors.toList());
        write(PhoneSql, phoneLines);
        System.out.println(new StringBuilder().append("第三步:处理 cell_11<->uuid_36").append("\n") //
                .append(phoneLines.isEmpty() ? "已全部映射" : phoneLines.size() + "条记录未映射, 需要执行文件:" + PhoneSql + " 后重新运行此程序").append("\n"));
        if (phoneLines.size() > 0) {
            return;
        }

        System.out.println();
        List<String> ssoLines = Lists.newArrayList();
        SsoMap.asMap().entrySet().stream().forEach(entry -> {
            List<String> temp = entry.getValue().stream().filter(l -> l.length() == 11).distinct()// 找出所有11位的手机号
                    .map(l -> PhoneMap.get(l)) // 11位手机号映射为36位uuid
                    .filter(l -> !entry.getValue().contains(l)) // 找出未完成映射的uuid
                    .map(uuid -> "INSERT INTO `aoz_sso`.`user_bind_channel` (`user_id`, `channel`, `ch_uid`) VALUES ('" + entry.getKey() + "', 'cell', '" + uuid + "');").collect(Collectors
                            .toList());
            ssoLines.addAll(temp);
        });
        write(SsoSql, ssoLines);
        System.out.println(new StringBuilder().append("第四步:处理 user_id<->uuid_36").append("\n") //
                .append(ssoLines.isEmpty() ? "已全部映射" : ssoLines.size() + "条记录未映射, 需要执行文件:" + SsoSql).append("\n"));

        System.out.println("第五步:注意sso数据不要重复插入; phone无法重复插入,会报错");
    }

    public static void write(String name, List<String> content) throws Exception {
        StringBuilder sb = new StringBuilder();
        content.stream().forEach(l -> sb.append(l).append("\n"));

        BufferedWriter writer = null;
        try {
            try {
                FileOutputStream fos = new FileOutputStream(name);
                writer = new BufferedWriter(new OutputStreamWriter(fos, "UTF8"));
                writer.write(sb.toString());
            } catch (IOException e) {
                e.printStackTrace();
                if (writer != null) {
                    writer.close();
                }
            }
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }
}
