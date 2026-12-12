package com.camelgames.iconserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.iconserver.bean.UserIconInfo;
import com.camelgames.iconserver.messagepack.messages.rpc.RPCApproveIcon;
import com.camelgames.iconserver.messagepack.messages.rpc.RPCUploadIcon;
import com.camelgames.iconserver.rpc.RPCAnnotation;
import com.camelgames.iconserver.rpc.RPCMethodAnnotation;
import com.camelgames.iconserver.rpc.RequestContext;
import com.camelgames.iconserver.service.GameService;
import com.camelgames.iconserver.service.LoggerService;
import com.camelgames.iconserver.service.UserIconInfoService;
import com.camelgames.rpc.RPCErrorType;

@RPCAnnotation
public class IconHandler {

    public static final String FBShareEndPrefix = "share_picture.jpg";
    public static final String UserIconEndPrefix = "header_upload.jpg";
    public static final String AllianceFlagEndPrefix = "alli_upload.jpg";

    @RPCMethodAnnotation(auth = false)
    public RPCUploadIcon.Response uploadIcon(RequestContext context, RPCUploadIcon.Request request) {
        long imageId = 0;
        
//        Assertion.isTrue(request.token != null && !"".equals(request.token), RPCErrorType.ErrorCustomCommon,
//                "The current version doesn't support this feature. Please try again after you update to the latest version");
        if (request.token != null) {
            boolean cheakSuccess = false;
            if (request.localPath.endsWith(AllianceFlagEndPrefix)) {
                LoggerService.debug("checkUserToken:{},allianceId:{}", request.token, request.userId);
                cheakSuccess = GameService.instance.checkUserToken(0, request.token, request.userId);
            } else if (request.localPath.endsWith(UserIconEndPrefix)) {
                LoggerService.debug("checkUserToken:{},userId:{}", request.token, request.userId);
                cheakSuccess = GameService.instance.checkUserToken(request.userId, request.token, 0);
            } else {
                cheakSuccess = true;
            }
            Assertion.isTrue(cheakSuccess, "check error ,user_id :" + request.userId + " token : " + request.token);
        }
        
        if (request.localPath.endsWith(FBShareEndPrefix)) {
            imageId = syncFBShare(request.userId, request.fileUpload);
        } else if (request.localPath.endsWith(UserIconEndPrefix)) {
            imageId = syncIcon(request.userId, request.fileUpload);
        } else {
            imageId = syncFlag(request.userId, request.fileUpload);
        }
        RPCUploadIcon.Response resp = new RPCUploadIcon.Response();
        resp.imageId = imageId;
        return resp;
    }

    private long syncFBShare(long userId, byte[] fileUpload) {
        UserIconInfo iconInfo = new UserIconInfo();
        iconInfo.setUserId(userId);
        iconInfo.setFbshare(true);
        UserIconInfoService.instance.createIcon(iconInfo);

        boolean putS3Success = GameService.instance.uploadIcon(iconInfo, fileUpload);
        Assertion.isTrue(putS3Success, "notify s3 server success");

        boolean success = GameService.instance.syncShareStr(iconInfo);
        Assertion.isTrue(success, "notify game server success");

        return iconInfo.getId();
    }

    private long syncIcon(long userId, byte[] fileUpload) {
        UserIconInfo iconInfo = new UserIconInfo();
        iconInfo.setUserId(userId);
        UserIconInfoService.instance.createIcon(iconInfo);

        // UserIconFile iconData = new UserIconFile();
        // iconData.setId(iconInfo.getId());
        // iconData.setFileUpload(fileUpload);
        // UserIconFileService.instance.createIconData(iconData);

        // 读取SSO, 查找server并分类通知server
        boolean putS3Success = GameService.instance.uploadIcon(iconInfo, fileUpload);
        Assertion.isTrue(putS3Success, "notify s3 server success");

        boolean success = GameService.instance.syncIcon(iconInfo);
        Assertion.isTrue(success, "notify game server success");
        return iconInfo.getId();
    }

    private long syncFlag(long allianceId, byte[] fileUpload) {
        UserIconInfo iconInfo = new UserIconInfo();
        iconInfo.setUserId(allianceId);
        iconInfo.setFlag(true);
        UserIconInfoService.instance.createIcon(iconInfo);

        // UserIconFile iconData = new UserIconFile();
        // iconData.setId(iconInfo.getId());
        // iconData.setFileUpload(fileUpload);
        // UserIconFileService.instance.createIconData(iconData);

        // 读取SSO, 查找server并分类通知server
        boolean putS3Success = GameService.instance.uploadIcon(iconInfo, fileUpload);
        Assertion.isTrue(putS3Success, "notify s3 server success");

        boolean success = GameService.instance.syncFlag(iconInfo);
        Assertion.isTrue(success, "notify game server success");
        return iconInfo.getId();
    }

    @RPCMethodAnnotation(auth = false)
    public RPCApproveIcon.Response approveIcon(RequestContext context, RPCApproveIcon.Request request) {
        RPCApproveIcon.Response response = new RPCApproveIcon.Response();
        return response;
    }

}
