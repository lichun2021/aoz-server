package com.camelgames.doomsdayserver.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CommonResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUpdate;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;

public class CommonResponse {
    RequestContext context;
    CommonResponseMessage message = new CommonResponseMessage();

    public CommonResponse(RequestContext context) {
        this.context = context;
    }

    public static CommonResponse get(long userId) {
        if (RequestContext.localContext.get() != null) {
            return RequestContext.localContext.get().getCommonResponse(userId);
        } else {
            return null;
        }
    }

    public static CommonResponseMessage getMessage(long userId) {
        return CommonResponse.get(userId).getMessage();
    }

    public static void addUpdateView(long userId, ArrayView view) {
        if (view == null) {
            return;
        }
        if (view instanceof ActivityExhibitionItem) {
            ActivityExhibitionItem item = (ActivityExhibitionItem) view;
            if (item.weight == null) {
                item.weight = ActivityConfManager.instance.getActivityWeight(item.type);
            }
        }
        CommonResponse commonResponse = RequestContext.localContext.get().getCommonResponse(userId);
        commonResponse.addUpdateView(view);
    }

    public static void addDeleteView(long userId, Class<? extends ArrayView> clazz, Object uniqueKey) {
        CommonResponse commonResponse = RequestContext.localContext.get().getCommonResponse(userId);
        commonResponse.addDeleteView(clazz, uniqueKey);
    }

    public static void addCreateView(long userId, ArrayView view) {
        if (view instanceof ActivityExhibitionItem) {
            ActivityExhibitionItem item = (ActivityExhibitionItem) view;
            if (item.weight == null) {
                item.weight = ActivityConfManager.instance.getActivityWeight(item.type);
            }
        }
        CommonResponse commonResponse = RequestContext.localContext.get().getCommonResponse(userId);
        commonResponse.addCreateView(view);
    }

    public static ViewUpdate getUpdate(long userId) {
        return CommonResponse.get(userId).getMessage().getUpdate();
    }

    public static void updateUserSimpleView(long id) {
        CommonResponse.get(id).getMessage().getUpdate().userInfo = ViewService.instance.createUserInfoView(id);
    }

    public void addUpdateView(ArrayView view) {
        if (message.getCreate().contains(view.getClass(), view.getUniqueKey())) {
            message.getCreate().add(view);
        } else {
            message.getUpdate().add(view);
        }
    }

    public void addDeleteView(Class<? extends ArrayView> clazz, Object uniqueKey) {
        message.getUpdate().remove(clazz, uniqueKey);
        if (message.getCreate().contains(clazz, uniqueKey)) {
            message.getCreate().remove(clazz, uniqueKey);
        } else {
            message.getDelete().add(clazz, uniqueKey);
        }
    }

    public void addCreateView(ArrayView view) {
        if (message.getDelete().contains(view.getClass(), view.getUniqueKey())) {
            message.getDelete().remove(view.getClass(), view.getUniqueKey());
            message.getUpdate().add(view);
        } else {
            message.getCreate().add(view);
        }
    }

    public CommonResponseMessage getMessage() {
        return message;
    }

    public boolean isEmpty() {
        return message.isEmpty();
    }

}
