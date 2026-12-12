package com.camelgames.crosslabaserver.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CommonResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUpdate;

public class CrossLabaCommonResponse {
    RequestContext context;
    CommonResponseMessage message = new CommonResponseMessage();

    public CrossLabaCommonResponse(RequestContext context) {
        this.context = context;
    }

    public static CrossLabaCommonResponse get(long userId) {
        if (RequestContext.localContext.get() != null) {
            return RequestContext.localContext.get().getCommonResponse(userId);
        } else {
            return null;
        }
    }

    public static CommonResponseMessage getMessage(long userId) {
        return CrossLabaCommonResponse.get(userId).getMessage();
    }

    public static void addUpdateView(long userId, ArrayView view) {
        CrossLabaCommonResponse commonResponse = RequestContext.localContext.get().getCommonResponse(userId);
        commonResponse.addUpdateView(view);
    }

    public static void addDeleteView(long userId, Class<? extends ArrayView> clazz, Object uniqueKey) {
        CrossLabaCommonResponse commonResponse = RequestContext.localContext.get().getCommonResponse(userId);
        commonResponse.addDeleteView(clazz, uniqueKey);
    }

    public static void addCreateView(long userId, ArrayView view) {
        CrossLabaCommonResponse commonResponse = RequestContext.localContext.get().getCommonResponse(userId);
        commonResponse.addCreateView(view);
    }

    public static ViewUpdate getUpdate(long userId) {
        return CrossLabaCommonResponse.get(userId).getMessage().getUpdate();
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
