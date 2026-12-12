package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

//同一时间只会生效一个的活动
//完成活动展览板的动态下推,会存储上一次的有效的活动的配置,更新方式为: update,delete,create
public abstract class SingleActivityManager<T extends CommonActivityConf> extends ActivityManager {
    protected T currentConf;
    protected T oldConf;
    protected boolean update;
    protected boolean delete;
    protected boolean create;

    protected abstract T createCustomActivityConf(ActivityBaseConf baseConf);

    @Override
    public void checkStatus() {
        if (isChanged()) {
            if (create) {
                syncCreateActivityExhibition(currentConf);
            } else if (delete) {
                syncDeleteActivityExhibition(oldConf);
            } else if (update) {
                // 生效到不生效
                if (!currentConf.getBase().isValid() && currentConf.getBase().isValid()) {
                    syncDeleteActivityExhibition(currentConf);
                } else if (!oldConf.getBase().isValid() && currentConf.getBase().isValid()) {
                    // 不生效到生效
                    syncCreateActivityExhibition(currentConf);
                } else if (currentConf.getBase().isValid()) {
                    syncUpdateActivityExhibition(currentConf);
                }
            }

        }
        create = false;
        update = false;
        delete = false;
    }

    private boolean isChanged() {
        return create || update || delete;
    }

    protected void syncCreateActivityExhibition(T conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = conf.getBase().toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }
    }

    protected void syncUpdateActivityExhibition(T conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = conf.getBase().toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addUpdateView(userId, item);
            }
        }
    }

    protected void syncDeleteActivityExhibition(T oldConf) {
        if (oldConf == null) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, oldConf.getBase().getId());
        }
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newBaseConf) {
        boolean res = updateActivityConf(newBaseConf);
        if (res) {
            create = true;
        }
        return res;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        if (currentConf != null && currentConf.getBase().getId() == activityConfId) {
            delete = true;
            oldConf = currentConf;
            currentConf = null;
        }
        return true;
    }

    // 严格限制更新的条件
    // 当前活动为null,或者当前活动失效才能更新活动
    @Override
    public boolean updateActivityConf(ActivityBaseConf newBaseConf) {
        // 有新增活动
        boolean canModiftyConf = false;
        if (currentConf == null) {
            canModiftyConf = newBaseConf.isViewValid();
        } else {
            canModiftyConf = (!currentConf.getBase().isViewValid() && newBaseConf.isViewValid()) || newBaseConf.getId().equals(currentConf.getBase().getId());
        }

        if (!canModiftyConf) {
            return false;
        } else {
            LoggerService.debug("loadnewActivity activityType:{},id:{},oldConfId:{} load", newBaseConf.getType(), newBaseConf.getId() + "", (currentConf == null ? "null" : currentConf.getBase()
                    .getId()));
            T newConf = createCustomActivityConf(newBaseConf);
            if (newConf == null) {
                return false;
            }

            update = true;
            oldConf = currentConf;
            currentConf = newConf;
            return true;
        }
    }

    public boolean hasValidAct() {
        return currentConf != null && currentConf.getBase().isViewValid();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        if (hasValidAct() && currentConf.getBase().isVisible()) {
            ActivityExhibitionItem item = currentConf.getBase().toExhibitonItem(language);
            if (item != null) {
                retList.add(item);
            }
        }
        return retList;
    }

    public T getCurrentActivity() {
        if (currentConf != null && currentConf.getBase().isViewValid()) {
            return currentConf;
        }
        return null;
    }
}
