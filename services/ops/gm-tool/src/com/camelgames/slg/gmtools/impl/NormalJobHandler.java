package com.camelgames.slg.gmtools.impl;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;

import sun.misc.BASE64Decoder;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.GmOperationLogger;
import com.camelgames.slg.gmtools.RequestContext;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.UserAccount;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.GameUserService;
import com.camelgames.slg.gmtools.service.NormalJobService;
import com.camelgames.slg.gmtools.thread.ScheduleCallEvent;
import com.camelgames.superkingserver.bean.UserData;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.Dom4JDriver;

@RPCAnnotation
public class NormalJobHandler {

    @RPCMethodAnnotation(name = "get_operation_log_list", params = "start_time;end_time;max_count;user?;ope?", auth = true)
    public List<Map> getGmLogList(long startTime, long endTime, int maxCount, String user, String ope) {
        return GmOperationLogger.instance.getGmLogList(startTime, endTime, maxCount, user, ope);
    }

    @RPCMethodAnnotation(name = "clear_idfa_device", params = "group_id;user_id;name;idfa;deivce_id", auth = true)
    public void clearIdfaAndDeviceId(int groupId, String user_id, String user_name, String idfa, String deviceId) throws Exception {
        long userId = 0;
        if (!StringUtils.isEmpty(user_id)) {
            userId = Integer.parseInt(user_id);

        }
        NormalJobService.instance.clearUserIdfaFromsso(groupId, userId, user_name, idfa, deviceId);
    }

    @RPCMethodAnnotation(name = "test_upload", params = "group_id;data", auth = true)
    public void testUpload(int groupId, byte[] testData) {
        Map jo = RequestContext.getCurrent().getRequestParameters();
        String aaaa = (String) jo.get("data");

        System.out.println("aaa");
    }

    private String getObjectXML(String data) {
        try {
            BASE64Decoder decoder = new BASE64Decoder();
            byte[] userDataBytes = decoder.decodeBuffer(data);
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(userDataBytes);
            ObjectInputStream out = new ObjectInputStream(byteArrayInputStream);
            UserData userData = (UserData) out.readObject();
            XStream xstream = new XStream(new Dom4JDriver());
            String string = xstream.toXML(userData);
            return string;
        } catch (Exception e) {
            LoggerService.logError("from string to XML error. string:" + data, e);
            return null;
        }

    }

    private List<Map> getTestData() {
        List<Map> resultList = new ArrayList<Map>();
        Map map = new HashMap();
        map.put("user_id", "123");
        map.put("timestamp", System.currentTimeMillis());
        String aaa = "rO0ABXNyACxjb20uY2FtZWxnYW1lcy5zdXBlcmtpbmdzZXJ2ZXIuYmVhbi5Vc2VyRGF0YZKoPMDR\n\r+0jpAgAWTAALYWNhZGVteVRlY2h0ADFMY29tL2NhbWVsZ2FtZXMvc3VwZXJraW5nc2VydmVyL2Jl\n\rYW4vQWNhZGVteVRlY2g7TAAEYXJteXQAKkxjb20vY2FtZWxnYW1lcy9zdXBlcmtpbmdzZXJ2ZXIv\n\rYmVhbi9Bcm15O0wACWJ1aWxkaW5nc3QAEExqYXZhL3V0aWwvTGlzdDtMAAljaXR5QnVmZnNxAH4A\n\rA0wACmVxdWlwSW5mb3NxAH4AA0wACGl0ZW1JbmZvcQB+AANMAAxtYXRlcmlhbEluZm9xAH4AA0wA\n\rDW1vbnRoQ2FyZEluZm90ADNMY29tL2NhbWVsZ2FtZXMvc3VwZXJraW5nc2VydmVyL2JlYW4vTW9u\n\rdGhDYXJkSW5mbztMAAxvbmxpbmVSZXdhcmR0ADJMY29tL2NhbWVsZ2FtZXMvc3VwZXJraW5nc2Vy\n\rdmVyL2JlYW4vT25saW5lUmV3YXJkO0wADnBheW1lbnRSZWNvcmRzcQB+AANMAAR0YWdzcQB+AANM\n\rAAV0YXNrc3EAfgADTAAMdHV0b3JpYWxJbmZvdAAyTGNvbS9jYW1lbGdhbWVzL3N1cGVya2luZ3Nl\n\rcnZlci9iZWFuL1R1dG9yaWFsSW5mbztMAAh1c2VySWNvbnQALkxjb20vY2FtZWxnYW1lcy9zdXBl\n\rcmtpbmdzZXJ2ZXIvYmVhbi9Vc2VySWNvbjtMAAh1c2VySW5mb3QALkxjb20vY2FtZWxnYW1lcy9z\n\rdXBlcmtpbmdzZXJ2ZXIvYmVhbi9Vc2VySW5mbztMAAt1c2VySW5mb0V4dHQAMUxjb20vY2FtZWxn\n\rYW1lcy9zdXBlcmtpbmdzZXJ2ZXIvYmVhbi9Vc2VySW5mb0V4dDtMAAh1c2VyTGFuZHQALkxjb20v\n\rY2FtZWxnYW1lcy9zdXBlcmtpbmdzZXJ2ZXIvYmVhbi9Vc2VyTGFuZDtMAAp1c2VyU3dpdGNodAAw\n\rTGNvbS9jYW1lbGdhbWVzL3N1cGVya2luZ3NlcnZlci9iZWFuL1VzZXJTd2l0Y2g7TAAIdXNlclRl\n\rY2h0AC5MY29tL2NhbWVsZ2FtZXMvc3VwZXJraW5nc2VydmVyL2JlYW4vVXNlclRlY2g7TAADdmlw\n\rdAAtTGNvbS9jYW1lbGdhbWVzL3N1cGVya2luZ3NlcnZlci9iZWFuL1VzZXJWaXA7TAAId2FsbElu\n\rZm90AC5MY29tL2NhbWVsZ2FtZXMvc3VwZXJraW5nc2VydmVyL2JlYW4vV2FsbEluZm87TAALd29y\n\rc2hpcFVzZXJ0ADFMY29tL2NhbWVsZ2FtZXMvc3VwZXJraW5nc2VydmVyL2JlYW4vV29yc2hpcFVz\n\rZXI7eHBzcgAvY29tLmNhbWVsZ2FtZXMuc3VwZXJraW5nc2VydmVyLmJlYW4uQWNhZGVteVRlY2ig\n\rdVKDB5xCkAIAAkoABnVzZXJJZEwABXRlY2hzdAAPTGphdmEvdXRpbC9NYXA7eHIAImNvbS5jYW1l\n\rbGdhbWVzLnN0b3JhZ2UuRW50cnlPYmplY3TXdJreRhH95QIAAHhwAAAAAAABXidzcgARamF2YS51\n\rdGlsLkhhc2hNYXAFB9rBwxZg0QMAAkYACmxvYWRGYWN0b3JJAAl0aHJlc2hvbGR4cD9AAAAAAAAQ\n\rdwgAAAAQAAAAAHhzcgAoY29tLmNhbWVsZ2FtZXMuc3VwZXJraW5nc2VydmVyLmJlYW4uQXJteZ0v\n\rxmgKqBwcAgADSgAGdXNlcklkTAAKc29sZGllck1hcHQAE0xqYXZhL3V0aWwvSGFzaE1hcDtMAAp3\n\rb3VuZGVkTWFwcQB+ABh4cQB+ABMAAAAAAAFeJ3NxAH4AFT9AAAAAAAAMdwgAAAAQAAAABHNyABFq\n\rYXZhLmxhbmcuSW50ZWdlchLioKT3gYc4AgABSQAFdmFsdWV4cgAQamF2YS5sYW5nLk51bWJlcoas\n\rlR0LlOCLAgAAeHACAQAUc3EAfgAbAAAAlnNxAH4AGwIBACpzcQB+ABsAAAHCc3EAfgAbAgEALnNx\n\rAH4AGwAAAJZzcQB+ABsCAQAdc3EAfgAbAAAAlnhzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3IA\n\rE2phdmEudXRpbC5BcnJheUxpc3R4gdIdmcdhnQMAAUkABHNpemV4cAAAAA93BAAAAA9zcgAsY29t\n\rLmNhbWVsZ2FtZXMuc3VwZXJraW5nc2VydmVyLmJlYW4uQnVpbGRpbmegdVKDB5xCkgIACkkADWJ1\n\raWxkUG9zaXRpb25aAA5jYW5SZXF1ZXN0SGVscEkACmZpbmlzaFRpbWVJAANnaWRKAAJpZEkABWxl\n\rdmVsSgAGdXNlcklkTAAKYnVpbGRRdWV1ZXQAOUxjb20vY2FtZWxnYW1lcy9zdXBlcmtpbmdzZXJ2\n\rZXIvR2FtZUVudW1zJEJ1aWxkUXVldWVUeXBlO0wACHByb2RMaXN0cQB+AANMAAZzdGF0dXN0ADlM\n\rY29tL2NhbWVsZ2FtZXMvc3VwZXJraW5nc2VydmVyL0dhbWVFbnVtcyRCdWlsZGluZ1N0YXR1czt4\n\rcQB+ABMAAABjAVbO5EIBAQADAAAAAAAEkMAAAAADAAAAAAABXid+cgA3Y29tLmNhbWVsZ2FtZXMu\n\rc3VwZXJraW5nc2VydmVyLkdhbWVFbnVtcyRCdWlsZFF1ZXVlVHlwZQAAAAAAAAAAEgAAeHIADmph\n\rdmEubGFuZy5FbnVtAAAAAAAAAAASAAB4cHQABE5vbmVzcQB+ACYAAAAAdwQAAAAAeH5yADdjb20u\n\rY2FtZWxnYW1lcy5zdXBlcmtpbmdzZXJ2ZXIuR2FtZUVudW1zJEJ1aWxkaW5nU3RhdHVzAAAAAAAA\n\rAAASAAB4cQB+AC10AARpZGxlc3EAfgAoAAAAYgFWzuROAQEAEQAAAAAABJDBAAAAAwAAAAAAAV4n\n\rcQB+AC5zcQB+ACYAAAAAdwQAAAAAeHEAfgAyc3EAfgAoAAAAYQBWnuVvAQEAFQAAAAAABJDCAAAA\n\rAAAAAAAAAV4ncQB+AC5zcQB+ACYAAAAAdwQAAAAAeHEAfgAyc3EAfgAoAAAAYABWnuVvAQEAFgAA\n\rAAAABJDDAAAAAAAAAAAAAV4ncQB+AC5zcQB+ACYAAAAAdwQAAAAAeHEAfgAyc3EAfgAoAAAABwFW\n\rzuitAQEACQAAAAAABJDEAAAAAwAAAAAAAV4ncQB+AC5zcQB+ACYAAAAAdwQAAAAAeHEAfgAyc3EA\n\rfgAoAAAAZAFW359QAQIAAwAAAAAABJDKAAAAAQAAAAAAAV4ncQB+AC5zcQB+ACYAAAAAdwQAAAAA\n\reHEAfgAyc3EAfgAoAAAAZQFW359KAQIACQAAAAAABJDLAAAAAQAAAAAAAV4ncQB+AC5zcQB+ACYA\n\rAAAAdwQAAAAAeHEAfgAyc3EAfgAoAAAAaAFW35/3AQIAAwAAAAAABJDnAAAAAQAAAAAAAV4ncQB+\n\rAC5zcQB+ACYAAAAAdwQAAAAAeHEAfgAyc3EAfgAoAAAAaQFW36AcAQIAAwAAAAAABLHrAAAAAQAA\n\rAAAAAV4ncQB+AC5zcQB+ACYAAAAAdwQAAAAAeHEAfgAyc3EAfgAoAAAABgFWy/wTAQEACQAAAAAA\n\rBLHsAAAAAAAAAAAAAV4ncQB+AC5zcQB+ACYAAAAAdwQAAAAAeHEAfgAyc3EAfgAoAAAAawFW36AX\n\rAQIACQAAAAAABLHtAAAAAwAAAAAAAV4ncQB+AC5zcQB+ACYAAAAAdwQAAAAAeHEAfgAyc3EAfgAo\n\rAAAAbQFW36AOAQIACQAAAAAABLHuAAAAAgAAAAAAAV4ncQB+AC5zcQB+ACYAAAAAdwQAAAAAeHEA\n\rfgAyc3EAfgAoAAAAbAFW36ASAQIACQAAAAAABLHvAAAAAwAAAAAAAV4ncQB+AC5zcQB+ACYAAAAA\n\rdwQAAAAAeHEAfgAyc3EAfgAoAAAACAFW358lAQEABQAAAAAABLHwAAAAAQAAAAAAAV4ncQB+AC5z\n\rcQB+ACYAAAAAdwQAAAAAeHEAfgAyc3EAfgAoAAAAXwBW6+ElAQEAFwAAAAAABLIDAAAAAAAAAAAA\n\rAV4ncQB+AC5zcQB+ACYAAAAAdwQAAAAAeHEAfgAyeHNxAH4AJgAAAAB3BAAAAAB4c3EAfgAmAAAA\n\rAHcEAAAAAHhzcQB+ACYAAAAQdwQAAAAQc3IAMmNvbS5jYW1lbGdhbWVzLnN1cGVya2luZ3NlcnZl\n\rci5iZWFuLml0ZW1zLkl0ZW1JbmZvoHVSgwecQpICAAB4cgAxY29tLmNhbWVsZ2FtZXMuc3VwZXJr\n\raW5nc2VydmVyLmJlYW4uaXRlbXMuQWJzSXRlbaB1UoMHnEKSAgAFSQAFY291bnRJAANnaWRKAAJp\n\rZEkABWxldmVsSgAGdXNlcklkeHEAfgATAAAAAgQCAC8AAAAAAA/ATgAAAAAAAAAAAAFeJ3NxAH4A\n\rUwAAAAIEAgBTAAAAAAAPwE8AAAAAAAAAAAABXidzcQB+AFMAAAAHBAIAZAAAAAAAD8BQAAAAAAAA\n\rAAAAAV4nc3EAfgBTAAAAKwQCAFYAAAAAAA/AUQAAAAAAAAAAAAFeJ3NxAH4AUwAAAAYEAgCcAAAA\n\rAAAPwFIAAAACAAAAAAABXidzcQB+AFMAAAAGBAIArgAAAAAAD8BTAAAAAgAAAAAAAV4nc3EAfgBT\n\rAAAADAQCAHIAAAAAAA/iuQAAAAAAAAAAAAFeJ3NxAH4AUwAAABcEAgC8AAAAAAAP4roAAAAAAAAA\n\rAAABXidzcQB+AFMAAAABBAIALAAAAAAAD+K7AAAABQAAAAAAAV4nc3EAfgBTAAAAAQQCADsAAAAA\n\rAA/ivAAAAAAAAAAAAAFeJ3NxAH4AUwAAAAIEAgBWAAAAAAAP4r0AAAABAAAAAAABXidzcQB+AFMA\n\rAAABBAIAMAAAAAAAD+K+AAAAAAAAAAAAAV4nc3EAfgBTAAAAAQQCADIAAAAAAA/ivwAAAAAAAAAA\n\rAAFeJ3NxAH4AUwAAAAEEAgCAAAAAAAAP4sAAAAAAAAAAAAABXidzcQB+AFMAAAALBAIArgAAAAAA\n\rD+LBAAAAAAAAAAAAAV4nc3EAfgBTAAAACwQCAJwAAAAAAA/iwgAAAAAAAAAAAAFeJ3hzcQB+ACYA\n\rAAACdwQAAAACc3IANmNvbS5jYW1lbGdhbWVzLnN1cGVya2luZ3NlcnZlci5iZWFuLml0ZW1zLk1h\n\rdGVyaWFsSW5mb6B1UoMHnEKSAgAAeHEAfgBUAAAAAQQEABwAAAAAADUr4gAAAAAAAAAAAAFeJ3Nx\n\rAH4AZgAAAAEEBAAYAAAAAAA1K+MAAAAAAAAAAAABXid4cHNyADBjb20uY2FtZWxnYW1lcy5zdXBl\n\rcmtpbmdzZXJ2ZXIuYmVhbi5PbmxpbmVSZXdhcmSdL8ZoCqgcHAIABEoAD2xhc3RSZWZyZXNoVGlt\n\rZUkACnNpZ25JbkRheXNKABBzaWduSW5SZXdhcmRUaW1lSgAGdXNlcklkeHEAfgATAAABU4lnfMAA\n\rAAAAAAAAAAAAAAAAAAAAAAFeJ3NxAH4AJgAAAAB3BAAAAAB4c3EAfgAmAAAAAHcEAAAAAHhzcQB+\n\rACYAAABddwQAAABdc3IALGNvbS5jYW1lbGdhbWVzLnN1cGVya2luZ3NlcnZlci5iZWFuLlVzZXJU\n\rYXNr7QzKFWznEOkCAAZJAAdjdXJUYXNrSgACaWRJAARsaW5lSQAGdGFyZ2V0SgAGdXNlcklkTAAF\n\rdGFza3NxAH4AGHhxAH4AEwAACI8AAAAAAAu+nAAAABgAAAAAAAAAAAABXidzcQB+ABU/QAAAAAAA\n\rDHcIAAAAEAAAAAFzcQB+ABsAAAiPc3EAfgAbAAAAAXhzcQB+AG4AAAQbAAAAAAALvp0AAAAIAAAA\n\rAgAAAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAAABAAAAABc3EAfgAbAAAEG3NxAH4AGwAAAAN4c3EA\n\rfgBuAAAACwAAAAAAC76eAAAAAQAAAAQAAAAAAAFeJ3NxAH4AFT9AAAAAAAAMdwgAAAAQAAAAAnNx\n\rAH4AGwAAABBxAH4AdnNxAH4AGwAAAAtxAH4AdnhzcQB+AG4AAAOKAAAAAAALvp8AAAAHAAAABAAA\n\rAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAAABAAAAADc3EAfgAbAAADj3EAfgB2c3EAfgAbAAADinEA\n\rfgB2c3EAfgAbAAADlHEAfgB2eHNxAH4AbgAAAAAAAAAAAAu+oAAAAAkAAAAAAAAAAAABXidzcQB+\n\rABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAHnwAAAAAAC76hAAAADgAAAAAAAAAAAAFeJ3Nx\n\rAH4AFT9AAAAAAAAMdwgAAAAQAAAAAXNxAH4AGwAAB59xAH4AcnhzcQB+AG4AAACcAAAAAAALvqIA\n\rAAACAAAAAgAAAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAAABAAAAABc3EAfgAbAAAAnHEAfgByeHNx\n\rAH4AbgAACD8AAAAAAAu+owAAABAAAAADAAAAAAABXidzcQB+ABU/QAAAAAAADHcIAAAAEAAAAAFz\n\rcQB+ABsAAAg/cQB+AHZ4c3EAfgBuAAAAAAAAAAAAC76kAAAAFAAAAAAAAAAAAAFeJ3NxAH4AFT9A\n\rAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvqUAAAAVAAAAAAAAAAAAAV4nc3EAfgAV\n\rP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAACEQAAAAAAAu+pgAAABEAAAAEAAAAAAABXidzcQB+\n\rABU/QAAAAAAADHcIAAAAEAAAAAFzcQB+ABsAAAhEcQB+AHZ4c3EAfgBuAAAAAAAAAAAAC76nAAAA\n\rEwAAAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAhJAAAAAAALvqgA\n\rAAASAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAAABAAAAABc3EAfgAbAAAISXEAfgByeHNx\n\rAH4AbgAACXAAAAAAAAu+qQAAAB0AAAAAAAAAAAABXidzcQB+ABU/QAAAAAAADHcIAAAAEAAAAAFz\n\rcQB+ABsAAAlwcQB+AHJ4c3EAfgBuAAAAAAAAAAAAC76qAAAACgAAAAAAAAAAAAFeJ3NxAH4AFT9A\n\rAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAmdAAAAAAALvqsAAAAeAAAAyAAAAAAAAV4nc3EAfgAV\n\rP0AAAAAAAAx3CAAAABAAAAABc3EAfgAbAAAJnXEAfgB2eHNxAH4AbgAAAS0AAAAAAAu+rAAAAAMA\n\rAAAAAAAAAAABXidzcQB+ABU/QAAAAAAADHcIAAAAEAAAAAFzcQB+ABsAAAEtcQB+AHJ4c3EAfgBu\n\rAAAAAAAAAAAAC76tAAAAIQAAAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+\n\rAG4AAAAAAAAAAAALvq4AAAAfAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNx\n\rAH4AbgAAAAAAAAAAAAu+rwAAACAAAAAAAAAAAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4\n\rc3EAfgBuAAAAAAAAAAAAC76wAAAAIgAAAMgAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAA\n\rAHhzcQB+AG4AAAneAAAAAAALvrEAAAAjAAAIPwAAAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAAABAA\n\rAAABc3EAfgAbAAAJ3nEAfgByeHNxAH4AbgAACRYAAAAAAAu+sgAAABsAAAAAAAAAAAABXidzcQB+\n\rABU/QAAAAAAADHcIAAAAEAAAAAFzcQB+ABsAAAkWcQB+AHJ4c3EAfgBuAAAF4gAAAAAAC76zAAAA\n\rCwAAAAQAAAAAAAFeJ3NxAH4AFT9AAAAAAAAMdwgAAAAQAAAAAXNxAH4AGwAABeJxAH4AdnhzcQB+\n\rAG4AAAHDAAAAAAALvrQAAAAEAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAAABAAAAABc3EA\n\rfgAbAAABw3EAfgByeHNxAH4AbgAAAAAAAAAAAAu+tQAAAFUAAAAAAAAAAAABXidzcQB+ABU/QAAA\n\rAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC762AAAAVgAAAAAAAAAAAAFeJ3NxAH4AFT9A\n\rAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvrcAAABTAAAAAAAAAAAAAV4nc3EAfgAV\n\rP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+uAAAAFQAAAAAAAAAAAABXidzcQB+\n\rABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC765AAAAUQAAAAAAAAAAAAFeJ3Nx\n\rAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvroAAABSAAAAAAAAAAAAAV4n\n\rc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+uwAAAE8AAAAAAAAAAAAB\n\rXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC768AAAAUAAAAAAAAAAA\n\rAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvr0AAABNAAAAAAAA\n\rAAAAAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+vgAAAE4AAAAA\n\rAAAAAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC76/AAAASwAA\n\rAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvsAAAABM\n\rAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+wQAA\n\rAEkAAAAAAAAAAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77C\n\rAAAASgAAAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAAL\n\rvsMAAABHAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAA\n\rAAu+xAAAAEgAAAAAAAAAAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAA\n\rAAAAC77FAAAARgAAAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAA\n\rAAAAAAALvsYAAABFAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAA\n\rAAAAAAAAAAu+xwAAAEQAAAAAAAAAAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBu\n\rAAAAAAAAAAAAC77IAAAAQwAAAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+\n\rAG4AAAZzAAAAAAALvskAAAAMAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAAABAAAAABc3EA\n\rfgAbAAAGc3EAfgByeHNxAH4AbgAAAAAAAAAAAAu+ygAAAEIAAAAAAAAAAAABXidzcQB+ABU/QAAA\n\rAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77LAAAAQQAAAAAAAAAAAAFeJ3NxAH4AFT9A\n\rAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvswAAABAAAAAAAAAAAAAAV4nc3EAfgAV\n\rP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+zQAAAD8AAAAAAAAAAAABXidzcQB+\n\rABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77OAAAAPgAAAAAAAAAAAAFeJ3Nx\n\rAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvs8AAAA9AAAAAAAAAAAAAV4n\n\rc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+0AAAADwAAAAAAAAAAAAB\n\rXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77RAAAAOwAAAAAAAAAA\n\rAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvtIAAAA6AAAAAAAA\n\rAAAAAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+0wAAADkAAAAA\n\rAAAAAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77UAAAAOAAA\n\rAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvtUAAAA3\n\rAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+1gAA\n\rADEAAAAAAAAAAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77X\n\rAAAANgAAAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAAL\n\rvtgAAAAwAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAACoEAAAAA\n\rAAu+2QAAAC8AAAAAAAAAAAABXidzcQB+ABU/QAAAAAAADHcIAAAAEAAAAAFzcQB+ABsAAAqBcQB+\n\rAHJ4c3EAfgBuAAAAAAAAAAAAC77aAAAALgAAAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQ\n\rAAAAAHhzcQB+AG4AAAJZAAAAAAALvtsAAAAFAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAA\n\rABAAAAABc3EAfgAbAAACWXEAfgByeHNxAH4AbgAAAAAAAAAAAAu+3AAAAGUAAAAAAAAAAAABXidz\n\rcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77dAAAAXwAAAAAAAAAAAAFe\n\rJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvt4AAABgAAAAAAAAAAAA\n\rAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+3wAAAF0AAAAAAAAA\n\rAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77gAAAAXgAAAAAA\n\rAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvuEAAABjAAAA\n\rAAAAAAAAAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+4gAAAGQA\n\rAAAAAAAAAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77jAAAA\n\rYQAAAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvuQA\n\rAABiAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAACjsAAAAAAAu+\n\r5QAAACYAAASwAAAAAAABXidzcQB+ABU/QAAAAAAADHcIAAAAEAAAAAFzcQB+ABsAAAo7cQB+AHJ4\n\rc3EAfgBuAAAAAAAAAAAAC77mAAAAXAAAAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAA\n\rAHhzcQB+AG4AAArFAAAAAAALvucAAAA1AAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAAABAA\n\rAAABc3EAfgAbAAAKxXEAfgByeHNxAH4AbgAAAAAAAAAAAAu+6AAAAFgAAAAAAAAAAAABXidzcQB+\n\rABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77pAAAAVwAAAAAAAAAAAAFeJ3Nx\n\rAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAAAAAAAAAALvuoAAABaAAAAAAAAAAAAAV4n\n\rc3EAfgAVP0AAAAAAABB3CAAAABAAAAAAeHNxAH4AbgAAAAAAAAAAAAu+6wAAAFkAAAAAAAAAAAAB\n\rXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAAAAAAAAAAC77sAAAAWwAAAAAAAAAA\n\rAAFeJ3NxAH4AFT9AAAAAAAAQdwgAAAAQAAAAAHhzcQB+AG4AAAocAAAAAAALvu0AAAAPAAAAAAAA\n\rAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAAABAAAAABc3EAfgAbAAAKHHEAfgByeHNxAH4AbgAAAAAA\n\rAAAAAAu+7gAAACUAAAAAAAAAAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAA\n\rAAAAAAAAC77vAAAAJAAAAAIAAAAAAAFeJ3NxAH4AFT9AAAAAAAAMdwgAAAAQAAAAAXNxAH4AGwAA\n\rCjlxAH4AdnhzcQB+AG4AAAptAAAAAAALvvAAAAAsAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAAAx3\n\rCAAAABAAAAABc3EAfgAbAAAKbXEAfgByeHNxAH4AbgAAAAAAAAAAAAu+8QAAAC0AAAAAAAAAAAAB\n\rXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAAAAB4c3EAfgBuAAAKWQAAAAAAC77yAAAAKgAAAAAAAAAA\n\rAAFeJ3NxAH4AFT9AAAAAAAAMdwgAAAAQAAAAAXNxAH4AGwAACllxAH4AcnhzcQB+AG4AAApjAAAA\n\rAAALvvMAAAArAAAAAAAAAAAAAV4nc3EAfgAVP0AAAAAAAAx3CAAAABAAAAABc3EAfgAbAAAKY3EA\n\rfgByeHNxAH4AbgAAAvQAAAAAAAu+9AAAAAYAAAAEAAAAAAABXidzcQB+ABU/QAAAAAAADHcIAAAA\n\rEAAAAANzcQB+ABsAAAL5cQB+AHZzcQB+ABsAAAL+cQB+AHZzcQB+ABsAAAL0cQB+AHZ4c3EAfgBu\n\rAAAKTwAAAAAAC771AAAAKQAAAMgAAAAAAAFeJ3NxAH4AFT9AAAAAAAAMdwgAAAAQAAAAAXNxAH4A\n\rGwAACk9xAH4AcnhzcQB+AG4AAApFAAAAAAALvvYAAAAnAAAF+gAAAAAAAV4nc3EAfgAVP0AAAAAA\n\rAAx3CAAAABAAAAABc3EAfgAbAAAKRXEAfgByeHNxAH4AbgAACkoAAAAAAAu+9wAAACgAAApkAAAA\n\rAAABXidzcQB+ABU/QAAAAAAADHcIAAAAEAAAAAFzcQB+ABsAAApKcQB+AHJ4c3EAfgBuAAAHCQAA\n\rAAAAC774AAAADQAAAAAAAAAAAAFeJ3NxAH4AFT9AAAAAAAAMdwgAAAAQAAAAAXNxAH4AGwAABwlx\n\rAH4Acnh4c3IAMGNvbS5jYW1lbGdhbWVzLnN1cGVya2luZ3NlcnZlci5iZWFuLlR1dG9yaWFsSW5m\n\rb50vxmgKqBwcAgADWgAGZmluaXNoSgAGdXNlcklkTAAEc3RlcHQAD0xqYXZhL3V0aWwvU2V0O3hx\n\rAH4AEwEAAAAAAAFeJ3NyABFqYXZhLnV0aWwuSGFzaFNldLpEhZWWuLc0AwAAeHB3DAAAABA/QAAA\n\rAAAABXEAfgByc3EAfgAbAAAAAnEAfgB2c3EAfgAbAAAABHNxAH4AGwAAAAZ4c3IALGNvbS5jYW1l\n\rbGdhbWVzLnN1cGVya2luZ3NlcnZlci5iZWFuLlVzZXJJY29unS/GaAqoHBwCAARKAApjdXN0b21J\n\rY29uSQAObmV4dFVwbG9hZFRpbWVKAApzeXN0ZW1JY29uSgAGdXNlcklkeHEAfgAT//////////8A\n\rAAAAAAAAAAAAAAEAAAAAAAFeJ3NyACxjb20uY2FtZWxnYW1lcy5zdXBlcmtpbmdzZXJ2ZXIuYmVh\n\rbi5Vc2VySW5mbz3L4Jra+6GKAgAgSgAKYWxsaWFuY2VJZEoACmNpdHlOb2RlSWRJAApjcmVhdGVU\n\raW1lSQAEZm9vZEkACGZyZWVNb2pvSgACaWRJAARpcm9uSQAVbGFzdFJlZnJlc2hVcGtlZXBUaW1l\n\rSQAMbGFzdFN5bmNUaW1lSQAVbGFzdFVwZGF0ZVN0YW1pbmFUaW1lSQAFbGV2ZWxJAARtb2pvWgAR\n\rbmV2ZXJKb2luQWxsaWFuY2VaAA1ub3ZpY2VQcm90ZWN0SQAFcG93ZXJJAAhzZXJ2ZXJJZEkAB3N0\n\rYW1pbmFJAAVzdG9uZUkABHdvb2RJAAJ4cEwAC2JpbmRDaGFubmVsdAASTGphdmEvbGFuZy9TdHJp\n\rbmc7TAANY2hhbm5lbFVzZXJJZHEAfgFaTAANY2xpZW50VmVyc2lvbnEAfgFaTAALY291bnRyeUNv\n\rZGVxAH4BWkwACGRldmljZUlkcQB+AVpMAAtkZXZpY2VNb2RlbHEAfgFaTAAIbGFuZ3VhZ2V0ADdM\n\rY29tL2NhbWVsZ2FtZXMvc3VwZXJraW5nc2VydmVyL0dhbWVFbnVtcyRHYW1lTGFuZ3VhZ2U7TAAM\n\rbG9naW5DaGFubmVscQB+AVpMAARuYW1lcQB+AVpMAAtyZWZlclNvdXJjZXEAfgFaTAAPcmVnaXN0\n\rZXJDaGFubmVscQB+AVpMAAV0b2tlbnEAfgFaeHEAfgATAAAAAAAAAAAAAAAAAA48Nlae5W4AArog\n\rAAAAAAAAAAAAAV4nAAAAAFae5W5W6+wOVs7k0AAAAAIAB5+aAQAAAAAAAAAAAAAAAGQAAAAAAALZ\n\reAAAAGFwcHQABTAuMC4xdAACVVN0ACQ2ODI0MGM5OC0xNWU0LTRlZmEtOWU2OC05ZmMzNTM3ODdj\n\rMTV0ADRJbnRlbChSKSBDb3JlKFRNKSBpNy01NzAwSFEgQ1BVIEAgMi43MEdIeiAoMTYyNzYgTUIp\n\rfnIANWNvbS5jYW1lbGdhbWVzLnN1cGVya2luZ3NlcnZlci5HYW1lRW51bXMkR2FtZUxhbmd1YWdl\n\rAAAAAAAAAAASAAB4cQB+AC10AAV6aF9DTnQAEGNhbWVsX2dvb2dsZV9kZXZ0AAlMb3JkODk2Mzlw\n\rdAAMY2FtZWxfZ29vZ2xldAAmZGE0ZDc1M2MtOGMzZS00OTA3LTg3NjItZDJlMmMxNjNkMjJmMzRz\n\rcgAvY29tLmNhbWVsZ2FtZXMuc3VwZXJraW5nc2VydmVyLmJlYW4uVXNlckluZm9FeHQ9y+Ca2vuh\n\rigIAA0oAAmlkWgAPb3BlbkFsbExhbmd1YWdlTAAJc2lnbmF0dXJlcQB+AVp4cQB+ABMAAAAAAAFe\n\rJwBwc3IALGNvbS5jYW1lbGdhbWVzLnN1cGVya2luZ3NlcnZlci5iZWFuLlVzZXJMYW5knS/GaAqo\n\rHBwCAAJKAAZ1c2VySWRMAAVsYW5kc3EAfgFQeHEAfgATAAAAAAABXidzcQB+AVJ3DAAAABA/QAAA\n\rAAAAAXEAfgByeHNyAC5jb20uY2FtZWxnYW1lcy5zdXBlcmtpbmdzZXJ2ZXIuYmVhbi5Vc2VyU3dp\n\rdGNonS/GaAqoHBwCAARKAARsYXN0SgAGdXNlcklkTAAIc3dpdGNoZXNxAH4AEkwAEHVudHJhbnNM\n\rYW5ndWFnZXNxAH4AA3hxAH4AEwAAAAAAAAAAAAAAAAABXidzcQB+ABU/QAAAAAAADHcIAAAAEAAA\n\rAAlzcQB+ABsMAAA+cQB+AHJzcQB+ABsMAABYcQB+AHJzcQB+ABsMAAA/cQB+AHJzcQB+ABsMAABB\n\rcQB+AHJzcQB+ABsMAABAcQB+AHJzcQB+ABsMAABDcQB+AHJzcQB+ABsMAABCcQB+AHJzcQB+ABsM\n\rAABFcQB+AHJzcQB+ABsMAABEcQB+AHJ4c3EAfgAmAAAAAHcEAAAAAHhzcgAsY29tLmNhbWVsZ2Ft\n\rZXMuc3VwZXJraW5nc2VydmVyLmJlYW4uVXNlclRlY2igdVKDB5xCkAIAA0oABnVzZXJJZEwABXRl\n\rY2hzcQB+ABJMAAV3ZWFyc3EAfgADeHEAfgATAAAAAAABXidzcQB+ABU/QAAAAAAAEHcIAAAAEAAA\n\rAAB4c3EAfgAmAAAAAHcEAAAAAHhzcgArY29tLmNhbWVsZ2FtZXMuc3VwZXJraW5nc2VydmVyLmJl\n\rYW4uVXNlclZpcJ0vxmgKqBwcAgAFSgANbGFzdExvZ2luVGltZUkABWxldmVsSQAKbG9naW5UaW1l\n\rc0oABnVzZXJJZEkAAnhweHEAfgATAAABU4lnfGcAAAABAAAAAQAAAAAAAV4nAAADcHNyACxjb20u\n\rY2FtZWxnYW1lcy5zdXBlcmtpbmdzZXJ2ZXIuYmVhbi5XYWxsSW5mb50vxmgKqBwbAgADSQAFbGV2\n\rZWxKAAZ1c2VySWRMAAlwdXBwZXRNYXBxAH4AGHhyADRjb20uY2FtZWxnYW1lcy5zdXBlcmtpbmdz\n\rZXJ2ZXIuYmVhbi5CdXJuYWJsZUJ1aWxkaW5nxJTiz/sML6YCAAZaAAdidXJuaW5nSQAOZmluaXNo\n\rQnVyblRpbWVJAAJocFoACnJlY292ZXJpbmdJAA1zdGFydEJ1cm5UaW1lSQAQc3RhcnRSZWNvdmVy\n\rVGltZXhxAH4AEwAAAAAAAAAGQAAAAAAAAAAAAAAAAAMAAAAAAAFeJ3NxAH4AFT9AAAAAAAAQdwgA\n\rAAAQAAAAAHhzcgAvY29tLmNhbWVsZ2FtZXMuc3VwZXJraW5nc2VydmVyLmJlYW4uV29yc2hpcFVz\n\rZXKdL8ZoCqgcHAIAA0oAC3JlZnJlc2hUaW1lSgAGdXNlcklkTAAOdmlzaXRBbGxpYW5jZXNxAH4A\n\rA3hxAH4AEwAAAVOJZ3zFAAAAAAABXidzcQB+ACYAAAAAdwQAAAAAeA==";

        map.put("user", getObjectXML(aaa));
        resultList.add(map);
        map = new HashMap();
        map.put("user_id", "123");
        map.put("timestamp", System.currentTimeMillis());

        map.put("user", getObjectXML(aaa).replace("<?xml version=\"1.0\" encoding=\"UTF-8\"?>", ""));
        resultList.add(map);
        return resultList;
    }

    // ///////////////////////////////////////////////////////////文件发送奖励///////////////////////////////////////////////////////////////////////////
    static boolean isSendMail = false;
    static final String sendFile = "/data/superking_gmtool/already_reward.txt";
    static final String mojoFile = "/data/superking_gmtool/send_reward.txt";

    @RPCMethodAnnotation(name = "send_rallback_mail", auth = false)
    public void sendBackMail() throws Exception {
        if (isSendMail) {
            return;
        } else {
            isSendMail = true;
        }
        Map mailMap = new HashMap();
        mailMap.put(
                "title",
                "{\"zh_CN\":\"购买联盟旗帜钻石补偿\",\"zh_TW\":\"購買聯盟旗幟鑽石補償\",\"en\":\"Alliance Flag Gem Compensation \",\"jp_JP\":\"連盟旗購入の宝石補償 \",\"ko_KR\":\"연맹 깃발 구입 보석 보상\",\"de\":\"Erstattung der Flaggenbau\",\"indo\":\"Kompensasi Permata Bagi Bendera Perserikatan\",\"ru\":\"Компенсация за Флаги Альянса\",\"ar\":\"تعويض ألماس أعلام التحالف\",\"fr\":\"Gemmes Compensées– Drapeaux de l’alliance\"}");
        mailMap.put(
                "content",
                "{\"zh_CN\":\"尊敬的领主：\r\r由于在2016.11.08的更新中，我们对王国地图上的联盟超级矿分布规则的优化引起部分矿点位置发生了变化，根据您建造旗帜的历史（截至服务器时间 UTC 2016年11月8日10点之前）将您花费的钻石补偿如下，我们深刻理解您对联盟做出的努力和贡献，并希望您能够接受我们诚挚的歉意，希望这些宝石能够继续为您的联盟发展有所帮助。\r\r战火与秩序工作室\",\"zh_TW\":\"尊敬的領主：\r\r由於在2016.11.08的更新中，我們對王國地圖上的聯盟超級礦分佈規則的優化引起部分礦點位置發生了變化，根據您建造旗幟的歷史（截至伺服器時間 UTC 2016年11月8日10點之前）將您花費的鑽石補償如下，我們深刻理解您對聯盟做出的努力和貢獻，並希望您能夠接受我們誠摯的歉意，希望這些寶石能夠繼續為您的聯盟發展有所幫助。\r\r戰火與秩序工作室\",\"en\":\"My Lord:\r\rThe resource distribution optimization in our November 8, 2016 update affected the placement of some Elite Mines. Because of this, we have reviewed your flag building history (up to Nov. 8, 2016 at 10:00 GMT), and we are gifting you with the attached Gems accordingly.  We have seen your hard work and heartfelt contribution to your alliance. So, we hope you will accept this gift along with our sincere apologies, and that these Gems help you continue to grow your alliance.\r\rThe War and Order Team\r\",\"jp_JP\":\"ご領主様:\r\r2016.11.08のアップデートで王国の地図資源地分布規則を調節した結果、連盟資源地が変化がありました。ご領主様の建設記録によって、サーバー時間2016年11月8日10時以前に、連盟旗購入で使用した宝石を補償いたします。連盟の発展のためした努力を十分に理解し、ご不便をおかけしまして大変申し訳ありません。補償した宝石が連盟発展の力になりますように、希望します。\r\rWar and Order開発チーム\r\",\"ko_KR\":\"영주님:\r\r2016.11.08의 업데이트에서 왕국 지도 자원지 분포 규칙을 조절한 결과로 연맹자원지가 변화 있었습니다. 영주님 건설 기록에따라 서버 시간 2016년 11월 8일 10시 이전에 연맹 깃발 구입에서 사용하신 보석에대해 보상드립니다. 연맹 발전을 위해 하신 노력을 충분히 이해하고 불편을 끼쳐드려 대단히 죄송합니다. 보상드린 보석이 연맹 발전에 도움이 되길 바랍니다.\r\rWar and Order개발팀\",\"de\":\"Mein Herr,\r\rWegen der Verteilung der Eliteminen im gestrigen Update, wären Sie ein Betroffener in diesem Update, nach Ihre Verhaltensrekorde des Flaggenbaus vor dem Datum 8. November 2016 um 10 Uhr (Serverzeit) werden wir eine Summe von Edelsteine senden. Wir bitten herzlich um Ihre Entschuldigung und wünschen Ihnen viel Spaß!\r\rIhr War and Order Team\",\"indo\":\"Penguasa:\r\rOptimasi distribusi sumber daya pada 8 November, 2016 yang mempengaruhi kedudukan Sumber Daya Elite perserikatan anda. Kami telah meninjau sejarah bangunan bendera anda (sehingga 8 November 2016 pukul 10.00 GMT), dan kami kembali anda dengan Permata yang anda guna. Kita telah melihat kerja keras dan kontribusi yang tulus untuk perserikatan anda. Jadi, kami berharap anda akan menerima hadiah ini bersama dengan minta maaf pihak kami dan harap permata ini membantu anda terus besarkan lagi perserikatan anda.\r\rTim War and Order\r\r\",\"ru\":\"\rМой Лорд:\r\rПередел ресурсов 8 Ноября затронул некоторое количество Элитных Шахт, из-за чего они поменяли свое местоположение. Из-за этого, мы взяли историю постройки флагов вашего альянса ( До 8 Ноября, 2016 10:00 GMT ) и возвращаем Драгоценные камни за них. Мы понимаем что вы проделали тяжелую работу для вашего альянса. Примите наши извинения, надеемся, что эти драгоценные камни помогут вам в дальнейшем развитии альянса\r\rКоманда War and Order\",\"ar\":\"سيدي:\r\rالتحسين في توزيع الموارد في تحديث ٨ نوفمبر ٢٠١٦ أثرت في وضع بعض مناجم النخبة. لهذا السبب، قمنا بمراجعة الأعلام التي بنيتها (وحتى تاريخ ٨ نوفمبر ٢٠١٦ الساعة ١٠:٠٠ بتوقيت جرينتش)، لذلك نهديك الألماسات المرفقة وفقا لذلك. لقد رأينا عملكم الشاق والمساهمة القلبية لتحالفك. لذلك، نأمل أن تقبل هذه الهدية بجانب خالص اعتذارنا، وأن هذه الألماسات سوف تساعدك على الاستمرار في نمو تحالفك.\r\rفريق الحرب والنظام\",\"fr\":\"Mon Seigneur:\r\rL'optimisation de la redistribution des ressources de notre mise à jour du 8 novembre 2016 a affecté le placement de certaines mines élites. Pour cette raison, nous avons vérifié votre histoire de construction des drapeaux (jusqu'au 8 novembre 2016 à 10:00 GMT), et nous vous offrons les Gemmes ci-jointes. Nous avons vu votre travail et votre contribution sincère à votre alliance. Donc, nous espérons que vous accepterez ce cadeau avec nos sincères excuses, et avec ces Gemmes vous pourriez continuer à développer votre alliance.\r\rL'équipe de War and  Order\r\r\"}");

        ConcurrentHashMap<String, String> alreadySend = new ConcurrentHashMap<String, String>();
        readAlreadyUserAndRewards(alreadySend);
        LoggerService.debug("load already send size=" + alreadySend.size());

        FileWriter writer = null;

        try {
            writer = new FileWriter(sendFile, true);

            Map<Integer, List<String[]>> idMap = this.readUserAndRewards(alreadySend);
            for (Entry<Integer, List<String[]>> entry : idMap.entrySet()) {
                LoggerService.debug("load server=" + entry.getKey() + " users=" + entry.getValue().size());

            }
            for (Entry<Integer, List<String[]>> entry : idMap.entrySet()) {
                int serverId = entry.getKey();
                List<String[]> users = entry.getValue();
                LoggerService.debug("send mail server=" + serverId + " start");
                String url = WorkingGroupManager.instance.getGameServerUrl(1, serverId);
                url = url.replace("9721", "9720");

                for (String[] user : users) {
                    if (alreadySend.containsKey(user[0])) {
                        LoggerService.debug("send mail continue server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " is already send");
                        continue;
                    }
                    try {
                        Map param = new HashMap();
                        param.put("et", 0);
                        param.put("s", 0);
                        param.put("lp", false);
                        List<Long> arList = new ArrayList<Long>();
                        arList.add(Long.parseLong(user[0]));
                        param.put("uids", arList);
                        // param.put("aids", new ArrayList());
                        param.put("tm", JsonUtils.fromStringToMap((String) mailMap.get("title")));
                        param.put("cm", JsonUtils.fromStringToMap((String) mailMap.get("content")));
                        param.put("rws", mkrewardList(user[1]));
                        param.put("mt", 100);
                        param.put("token", GMToolServerProtocol.gmtool_token);

                        String result = ServerUtility.call(url, "/api2/gmSendMail", JsonUtils.toString(param).getBytes());
                        if (result != null) {
                            Map map = JsonUtils.fromStringToMap(result);
                            if (map == null) {
                                LoggerService.debug("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " error : result=" + result);

                            }
                            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                                LoggerService.debug("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " success");
                                writer.append(user[0] + "\t" + user[1]);
                                writer.append("\n");
                                writer.flush();
                            } else {
                                LoggerService.debug("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " error :" + result);

                            }
                        } else {
                            LoggerService.debug("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " error : null");
                        }

                    } catch (Exception e) {
                        LoggerService.logError("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " error :" + e.getMessage(), e);
                        LoggerService.debug("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " error : " + e.getMessage());

                    }

                    try {
                        Thread.sleep(5);
                    } catch (InterruptedException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }

                }
                LoggerService.debug("send mail server=" + serverId + " finished");
            }
            LoggerService.debug("send reward mail all servers is  finished");
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Exception e) {
                }

            }
        }
    }

    private List<Integer> mkrewardList(String rewards) {
        List<Integer> rewardList = new ArrayList<Integer>();
        String[] ra = rewards.split(";");
        for (String rai : ra) {
            if (!StringUtils.isEmpty(rai)) {
                String[] rewardItem = rai.split(",");
                for (String s : rewardItem) {
                    rewardList.add(Integer.parseInt(s));
                }
            }

        }
        return rewardList;

    }

    private Map<Integer, List<String[]>> readUserAndRewards(ConcurrentHashMap<String, String> alreadySend) throws Exception {
        BufferedReader breader;
        Map<Integer, List<String[]>> dataMap = new HashMap<Integer, List<String[]>>();
        File f = new File(mojoFile);
        if (!f.exists()) {
            LoggerService.debug(mojoFile + " not exist");

        }
        breader = new BufferedReader(new FileReader(mojoFile));
        List<String[]> allList = new ArrayList<String[]>();
        String line = "";
        while (breader.ready()) {
            LoggerService.debug("load read line =" + line);
            line = breader.readLine();
            if (!StringUtils.isEmpty(line)) {
                String[] array = line.split("\t");
                if (array.length == 2) {
                    String userId = array[0].trim();
                    String rewardStr = array[1].trim();
                    if (alreadySend.containsKey(userId)) {
                        LoggerService.debug("load user continue  user=" + userId + " reward=" + rewardStr + " is already send");
                    } else {
                        allList.add(new String[] { String.valueOf(userId), rewardStr });
                    }
                    // if (!dataMap.containsKey(serverId)) {
                    // List<long[]> list = new ArrayList<long[]>();
                    // dataMap.put(serverId, list);
                    // }
                    // dataMap.get(serverId).add(new long[] { userId, mojo });
                }

            }
        }

        breader.close();
        for (int i = 0; i < allList.size(); i++) {
            UserAccount account = GameUserService.instance.getUserAccount(1, Long.parseLong(allList.get(i)[0]));
            if (account != null) {
                if (!dataMap.containsKey(account.getServerId())) {
                    List<String[]> list = new ArrayList<String[]>();
                    dataMap.put(account.getServerId(), list);
                }
                dataMap.get(account.getServerId()).add(new String[] { allList.get(i)[0], allList.get(i)[1] });

            } else {
                LoggerService.debug("send mail init user server user is null id=" + allList.get(i)[0]);
            }
        }

        return dataMap;

    }

    private void readAlreadyUserAndRewards(Map allreadyMap) throws Exception {
        BufferedReader breader;
        File f = new File(sendFile);
        if (!f.exists()) {
            LoggerService.debug(sendFile + "  not exist");

        }
        breader = new BufferedReader(new FileReader(sendFile));
        String line = "";
        while (breader.ready()) {
            line = breader.readLine();
            LoggerService.debug("load already mojo read line =" + line);
            if (!StringUtils.isEmpty(line)) {
                String[] array = line.split("\t");
                if (array.length == 2) {
                    String userId = array[0];
                    String reward = array[1].trim();
                    allreadyMap.put(userId, reward);
                }

            }
        }

        breader.close();

    }

    private class SendRewardEvent extends ScheduleCallEvent {
        private int serverId;
        private List<long[]> users;
        private ConcurrentHashMap<Long, Long> alreadySend;

        public SendRewardEvent(ConcurrentHashMap<Long, Long> alreadySend, int serverId, List<long[]> users) {
            this.serverId = serverId;
            this.users = users;
            this.alreadySend = alreadySend;

        }

        public Object exec() {
            LoggerService.debug("send mail server=" + serverId + " start");
            String url = WorkingGroupManager.instance.getGameServerUrl(1, serverId);
            Map mailMap = new HashMap();
            mailMap.put("title", "{\"zh_TW\":\"王國地圖調整補發聯盟積分\",\"en_US\":\"Realm Resource Distribution - Alliance Points\",\"zh_CN\":\"王国地图调整补发联盟积分\"}");
            mailMap.put(
                    "content",
                    "{\"zh_TW\":\"尊敬的盟主，\r\r本次更新優化了王國地圖上聯盟超級礦的分佈規則，使整體資源分佈更加合理。\r\r這個調整也會致使部分超級礦的位置發生變化，我們為您發放聯盟積分，您的聯盟可以使用這些積分再次佈局自己的領地。聯盟的固定旗幟科技等級越高，得到的積分會越多。\r\r特別提示：\r1. 聯盟超級礦的等級不會發生變化\r2. 聯盟超級礦的刷新時間不會發生變化\r3. 王國的整體資源佈局不會發生變化\r\r祝願您的聯盟發展更加強大！\r\r戰火與秩序工作組\r\",\"en_US\":\"Dear Alliance Leaders,\r\rOur recent update has optimized the Elite Mine distribution rules so that the overall distribution of resources is more reasonable. This adjustment may change the positioning some Elite Mines. \r\rWe sent Alliance Points to you with system mail attachment, the higher your alliance's \\\"Plant Flags\\\" technology level, the more Alliance Points it will receive. Your alliance can use these points to redistribute your Territory. \r\rSpecial Notes: \r1. Elite Mine levels will not change. \r2. Elite Mine refresh times will not change. \r3. Your Realm's overall resource allocation will not change.\r\rThere's still lots of new content in progress coming to the world of War and Order!  If you have any question or suggestion, please contact us via Feedback system or send email to wao@camel4u.com .\r\rWishing your alliance growth and glory!\r\rThe War and Order Team\",\"zh_CN\":\"尊敬的盟主，\r\r本次更新优化了王国地图上联盟超级矿的分布规则，使整体资源分布更加合理。\r\r这个调整也会致使部分超级矿的位置发生变化，我们为您发放联盟积分，您的联盟可以使用这些积分再次布局自己的领地。联盟的固定旗帜科技等级越高，得到的积分会越多。\r\r特别提示：\r1. 联盟超级矿的等级不会发生变化\r2. 联盟超级矿的刷新时间不会发生变化\r3. 王国的整体资源布局不会发生变化\r\r祝愿您的联盟发展更加强大！\r\r战火与秩序工作组\"}");

            for (long[] user : users) {
                if (alreadySend.containsKey(user[0])) {
                    LoggerService.debug("send mail continue server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " is already send");
                    continue;
                }
                try {
                    Map param = new HashMap();
                    param.put("et", 0);
                    param.put("s", 0);
                    param.put("lp", false);
                    List<Long> arList = new ArrayList<Long>();
                    arList.add(user[0]);
                    param.put("uids", arList);
                    // param.put("aids", new ArrayList());
                    param.put("tm", JsonUtils.fromStringToMap((String) mailMap.get("title")));
                    param.put("cm", JsonUtils.fromStringToMap((String) mailMap.get("content")));
                    param.put("rws", new long[] { 67174413l, 0l, user[1] });
                    param.put("mt", 100);
                    param.put("token", GMToolServerProtocol.gmtool_token);

                    String result = "{\"succ\":true}";// ServerUtility.call(url,
                                                      // "/api2/gmSendMail",
                                                      // JsonUtils.toString(param).getBytes());
                    if (result != null) {
                        Map map = JsonUtils.fromStringToMap(result);
                        if (map == null) {
                            LoggerService.debug("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " error : result=" + result);

                        }
                        if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                            LoggerService.debug("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " success");
                        } else {
                            LoggerService.debug("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " error :" + result);

                        }
                    } else {
                        LoggerService.debug("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " error : null");
                    }

                } catch (Exception e) {
                    LoggerService.logError("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " error :" + e.getMessage(), e);
                    LoggerService.debug("send mail server=" + serverId + " user=" + user[0] + " mojo=" + user[1] + " error : " + e.getMessage());

                }

                try {
                    Thread.sleep(400);
                } catch (InterruptedException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }

            }
            LoggerService.debug("send mail server=" + serverId + " finished");
            return true;
        }

        @Override
        public String getName() {
            return "send_to_server_" + serverId;
        }

    }
    @RPCMethodAnnotation(name = "get_story_list", params = "group_id;start;offset;kept;language", auth = true)
    public List<Map> getStoryList(int groupId,int start, int offset, boolean kept, int language) throws Exception {
        Map param = new HashMap();
        param.put("s", start);
        param.put("l", language);
        param.put("o", offset);
        param.put("k", kept);
        param.put("token", GMToolServerProtocol.gmtool_token);

        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, 1);

        String result = ServerUtility.call(url, "/api2/gmGetStoryList", JsonUtils.toString(param).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmGetStoryList"), JsonUtils.toString(param), result);
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map != null && map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                int startd = (Integer) map.get("s");
                int offd = (Integer) map.get("o");
                List<Map> views = (List) map.get("ss");
                return views;
            } else {
                throw new Exception("get story list error:" + result);
            }
        } else {
            throw new Exception("get story list, result is null");
        }
    }
    @RPCMethodAnnotation(name = "story_kept", params = "group_id;issue_id;story_id;badge_id;withdraw", auth = true)
    public void storyKept(int groupId,int issueId, int storyId, int badgeId, boolean withdraw) throws Exception {
        Map param = new HashMap();
        Map storyKey = new HashMap();
        storyKey.put("ii", issueId);
        storyKey.put("si", storyId);
        param.put("k", storyKey);
        // 徽章ID
        param.put("b", badgeId);
        param.put("w", withdraw);
        param.put("token", GMToolServerProtocol.gmtool_token);
        String url = WorkingGroupManager.instance.getGameServerUrl(groupId, 1);

        String result = ServerUtility.call(url, "/api2/gmKeepStory2Issue", JsonUtils.toString(param).getBytes());
        LoggerService.debug("query from {} param={} result:{}", (url + "/api2/gmKeepStory2Issue"), JsonUtils.toString(param), result);
        if (result != null) {
            Map map = JsonUtils.fromStringToMap(result);
            if (map.containsKey("succ") && (Boolean) map.get("succ") == true) {
                return;
            } else {
                throw new Exception("keep stroy error:" + result);
            }
        } else {
            throw new Exception("keep stroy, result is null");
        }
    }

    public static void main(String[] args) {
        String[] ua = "aaa  aaa".trim().split("\t| ");
        System.out.println(ua.length);
    }

}
