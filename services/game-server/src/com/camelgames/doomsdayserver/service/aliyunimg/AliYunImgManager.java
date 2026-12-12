package com.camelgames.doomsdayserver.service.aliyunimg;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.IconStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AliYunImg;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.rpc.impl.GSHandler;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;

public class AliYunImgManager {

	public static AliYunImgManager instance = new AliYunImgManager();

	public void onBootstrap() {
			ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
				@Override
				public void exec() {
					checkParams();
				}

				@Override
				public String getId() {
					return "AliYunImgManager";
				}
			}, Time.Second * 10, Time.Second * 10);
		
	}

	private void checkParams() {
		String imageHost = "";
		List<Map> rows = GameStorageManager.getInstance().getActivityDBTool().getList(
				"select * from server_ali_yun_img where server_id=" + ConstantConfig.server_id, new Object[] {});
		for (Map row : rows) {
			imageHost = row.get("image_host").toString();
		}
		checkIcon(imageHost);
		checkFlag(imageHost);
	}

	public void checkIcon(String imageHost) {
		if (!Bootstrap.isStarted() || Strings.isNullOrEmpty(imageHost)) {
			return;
		}
		List<UserIcon> iconList = GameStorageManager.getInstance().getDbTool()
				.queryList("select * from " + UserIcon.EntryTableName
						+ " where need_approve=true and approve_icon>0 and approve_icon not in (select image_id from "
						+ AliYunImg.EntryTableName + ") order by user_id limit 1", UserIcon.class, new Object[] {});
		for (UserIcon icon : iconList) {
			int suggestion = HttpSenderImageCheck.checkImage(imageHost, icon.getApproveIcon() + ".jpg");
			createImage(icon.getApproveIcon(), suggestion);
			if (suggestion == 3) {
				GSHandler.approveIcon(icon.getUserId(), IconStatus.ApproveSuccess, true);
			}
		}
	}

	public void checkFlag(String imageHost) {
		if (!Bootstrap.isStarted() || Strings.isNullOrEmpty(imageHost)) {
			return;
		}
		List<AllianceInfo> alliList = GameStorageManager.getInstance().getDbTool()
				.queryList("select * from " + AllianceInfo.EntryTableName
						+ " where need_approve=true and approve_flag>0 and  approve_flag not in (select image_id from "
						+ AliYunImg.EntryTableName + ") order by id limit 1", AllianceInfo.class, new Object[] {});
		for (AllianceInfo alli : alliList) {
			int suggestion = HttpSenderImageCheck.checkImage(imageHost, alli.getApproveFlag() + ".jpg");
			createImage(alli.getApproveFlag(), suggestion);
			if (suggestion == 3) {
				GSHandler.approveFlag(alli.getId(), IconStatus.ApproveSuccess, true);
			}
		}
	}

	public void createImage(long imageId, int imageSugg) {
		AliYunImg img = new AliYunImg();
		img.setImageId(imageId);
		img.setImageSugg(imageSugg);
		AccountService.instance.getStorageManager().create(img);
	}

}
