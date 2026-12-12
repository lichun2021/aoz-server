package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUser;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUserCross;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUserOperation;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.newPortfolioActivities.DecorateChrisTreeService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;


public class DecorateChrisTreeUserOperationEvent extends ScheduleEvent {
    public DecorateChrisTreeUserOperationEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            try {
            	JdbcDBTool gameDBbTool = GameStorageManager.getInstance().getDbTool();
                List<DecorateChrisTreeUserOperation> batchList = gameDBbTool.queryList("select * from " + DecorateChrisTreeUserOperation.EntryTableName + " limit 100", DecorateChrisTreeUserOperation.class, new Object[] {});
                for(DecorateChrisTreeUserOperation operation : batchList) {
                	DecorateChrisTreeUser user = DecorateChrisTreeService.instance.getUserDecorateChrisTree(operation.getUserId(), operation.getActivityId());
                	
                	DecorateChrisTreeUserCross tree = DecorateChrisTreeService.instance.getUserDecorateChrisTreeCross(operation.getUserId(), operation.getActivityId(), operation.getGroupId());
                	if( tree == null) {
                		tree = new DecorateChrisTreeUserCross();
	                	tree.setUserId(user.getUserId());
	                	tree.setActivityId(user.getActivityId());
	                	tree.setGroupId(operation.getGroupId());
	                	tree.setServerId(ConstantConfig.server_id);
						tree.setScore(user.getScore());
						tree.setLastUpdateTimeInt(Time.nowInt());
	                	
	                	tree.setAllianceName(operation.getAllianceName());
	                	tree.setAllianceShortName(operation.getAllianceShortName());
	                	WorldUser worldUser = WorldUserManager.getInstance().getUserRead(tree.getUserId());
	                	if(worldUser != null) {
	                		tree.setUserName(worldUser.getName());
	                		tree.setIcon(worldUser.getSystemIcon());
	                		tree.setCustomIcon(worldUser.getCustomIcon());
	                		tree.setIconBox(worldUser.getIconBox());
	                	}
	                	
	                	DecorateChrisTreeService.instance.createCrossUser(tree);
                	}else {
                		tree.setUserId(user.getUserId());
	                	tree.setActivityId(user.getActivityId());
	                	tree.setGroupId(operation.getGroupId());
	                	tree.setServerId(ConstantConfig.server_id);
						tree.setScore(user.getScore());
						tree.setLastUpdateTimeInt(Time.nowInt());
	                	
	                	tree.setAllianceName(operation.getAllianceName());
	                	tree.setAllianceShortName(operation.getAllianceShortName());
	                	WorldUser worldUser = WorldUserManager.getInstance().getUserRead(tree.getUserId());
	                	if(worldUser != null) {
	                		tree.setUserName(worldUser.getName());
	                		tree.setIcon(worldUser.getSystemIcon());
	                		tree.setCustomIcon(worldUser.getCustomIcon());
	                		tree.setIconBox(worldUser.getIconBox());
	                	}
	                	
	                	DecorateChrisTreeService.instance.updateCrossUser(tree);
					}
	                	
            }
                
            List<Long> deleteIds = Lists.newArrayList();
            for (DecorateChrisTreeUserOperation b : batchList) {
                deleteIds.add(b.getId());
            }
            LoggerService.debug("DecorateChrisTreeUserOperationEvent deleteIds :{}" ,deleteIds);
            if(deleteIds.size() > 0) {
            	gameDBbTool.executeUpdate("delete from " + DecorateChrisTreeUserOperation.EntryTableName + " where id in (" + GameUtility.convertListToString(deleteIds) + ")", new Object[] {});
            }
            } catch (Exception e) {
                LoggerService.error("", e);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
