package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.HeroType;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HeroSkinConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCChangeHeroOfficer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCComposeHeroSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCConfirmSelectHeroSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDecomposeHeroSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForgetHeroSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLearnHeroActiveSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenHeroStarPanel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenSelectHeroSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRecruitHero;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCReforgeHeroSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCResetHero;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPopRecordHeroSkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShareHeroSkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStarUpHero;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStarUpHeroSkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStudyHeroSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSubstituteHeroSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeHeroActiveSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeHeroSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeHeroSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseHeroSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseHeroXpCard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWearHeroSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareHero;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;

import java.util.List;

@RPCAnnotation
public class HeroHandler {

    @RPCMethodAnnotation
    public void useHeroXpCard(RequestContext context, RPCUseHeroXpCard.Request request) {
        UserInfo user = context.getUser();
        HeroService.instance.useHeroXpCards(user, request.heroGid, request.items);
    }

    @RPCMethodAnnotation
    public void resetHero(RequestContext context, RPCResetHero.Request request) {
        UserInfo user = context.getUser();
        HeroService.instance.resetHero(user, request.heroGid);
        AllianceBountyActivityManager.instance.recordTaskDecay(user.getId(), RPCAction.resetHero);
    }

    @RPCMethodAnnotation
    public RPCStarUpHero.Response starUpHero(RequestContext context, RPCStarUpHero.Request request) {
        RPCStarUpHero.Response response = new RPCStarUpHero.Response();
        UserInfo user = context.getUser();
        response.attribute = HeroService.instance.starUpHero(user, request.heroGid);
        return response;
    }

    @RPCMethodAnnotation
    public void changeHeroOfficer(RequestContext context, RPCChangeHeroOfficer.Request request) {
        UserInfo user = context.getUser();
        HeroService.instance.changeHeroOfficer(user, IdEnum.get(HeroType.class, request.heroType), request.pos1, request.pos2,request.pos3,request.pos4,request.pos5,request.pos6);
    }

    @RPCMethodAnnotation
    public RPCRecruitHero.Response recruitHero(RequestContext context, RPCRecruitHero.Request request) {
        UserInfo user = context.getUser();
        List<Reward> rewards = HeroService.instance.recruit(user, request.commonRecruit, request.multiRecruit);
        CommonResponse.getUpdate(user.getId()).heroRecruitGuaranteed = HeroService.instance.getHeroRecruitGuaranteed(user.getId());
        RPCRecruitHero.Response response = new RPCRecruitHero.Response();
        response.rewards = rewards;
        return response;
    }
    
    /**
     * 英雄技能合成
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public void composeHeroSkill(RequestContext context, RPCComposeHeroSkill.Request request){
        UserInfo user = context.getUser();
        HeroService.instance.composeHeroSkill(user,request.skillGid);
    }
    
    /**
     * 英雄技能分解
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public void decomposeHeroSkill(RequestContext context, RPCDecomposeHeroSkill.Request request){
        UserInfo user = context.getUser();
        HeroService.instance.decomposeHeroSkill(user, request.gid, request.count);
    }
    /**
     * 英雄技能学习
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public void studyHeroSkill(RequestContext context, RPCStudyHeroSkill.Request request){
        UserInfo userInfo = context.getUser();
        HeroService.instance.studyHeroSkill(userInfo,request.heroGid, request.skillGid, request.skillPos);
    }
    
    /**
     * 英雄技能升级
     * @param context
     * @param requese
     */
    @RPCMethodAnnotation
    public void upgradeHeroSkill(RequestContext context, RPCUpgradeHeroSkill.Request request){
        UserInfo userInfo = context.getUser();
        HeroService.instance.upgradeHeroSkill(userInfo, request.heroGid, request.skillPos, request.items);
    }
    
    /**
     * 英雄技能遗忘
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public void forgetHeroSkill(RequestContext context, RPCForgetHeroSkill.Request request){
        UserInfo userInfo = context.getUser();
        HeroService.instance.forgetHeroSkill(userInfo, request.heroGid, request.skillPos);
        AllianceBountyActivityManager.instance.recordTaskDecay(userInfo.getId(), RPCAction.forgetHeroSkill);
    }
    
    /**
     * 英雄主动技能升级
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public void upgradeHeroActiveSkill(RequestContext context, RPCUpgradeHeroActiveSkill.Request request) {
        UserInfo user = context.getUser();
        HeroService.instance.upgradeHeroActiveSkill(user, request.heroGid);
    }
    
    /**
     * 英雄主动技能释放
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCUseHeroSkill.Response useSkill(RequestContext context, RPCUseHeroSkill.Request request) {
        RPCUseHeroSkill.Response response = new RPCUseHeroSkill.Response();
        response.extData = HeroService.instance.useSkill(context.getUser(), request.heroGid,request.targetUserId);
        return response;
    }
    
    /**
     * 英雄突破技能学习
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public void learnHeroActiveSkill(RequestContext context, RPCLearnHeroActiveSkill.Request request) {
        UserInfo user = context.getUser();
        HeroService.instance.learnHeroActiveSkill(user, request.heroGid);
    }
    
    @RPCMethodAnnotation
    public  RPCReforgeHeroSuperAttribute.Response reforgeHeroSuperAttribute(RequestContext context, RPCReforgeHeroSuperAttribute.Request request) {
        UserInfo user = context.getUser();
        int heroGid = request.heroGid;
        List<Boolean> reforge = request.reforge;
        RPCReforgeHeroSuperAttribute.Response response = HeroService.instance.reforgeHeroSuperAttribute(user, heroGid, reforge);
        return response;
    }
    
    @RPCMethodAnnotation
    public void substituteHeroSuperAttribute(RequestContext context, RPCSubstituteHeroSuperAttribute.Request request) {
        UserInfo user = context.getUser();
        int heroGid = request.heroGid;
        HeroService.instance.substitudeHeroSuperAttribute(user, heroGid);
    }

    @RPCMethodAnnotation
    public RPCOpenSelectHeroSuperAttribute.Response openSelectHeroSuperAttribute(RequestContext context, RPCOpenSelectHeroSuperAttribute.Request request) {
        // 打开自选面板
        return HeroService.instance.openSelectHeroSuperAttribute(context.getUser().getId(), request.heroGid, request.attriId);
    }

    @RPCMethodAnnotation
    public void confirmSelectHeroSuperAttribute(RequestContext context, RPCConfirmSelectHeroSuperAttribute.Request request) {
        // 确认自选的属性
        HeroService.instance.confirmSelectHeroSuperAttribute(context.getUser(), request.heroGid, request.attriId, request.attriNewId);
    }
    
    @RPCMethodAnnotation
    public RPCUpgradeHeroSuperAttribute.Response upgradeHeroSuperAttribute(RequestContext context, RPCUpgradeHeroSuperAttribute.Request request) {
        RPCUpgradeHeroSuperAttribute.Response response = new RPCUpgradeHeroSuperAttribute.Response();
        UserInfo user = context.getUser();
        int heroGid = request.heroGid;
        int pos = request.upgradePosition;
        List<Integer> heroExpItems = request.heroExpItems;
        List<Integer> heroSkillExpItems = request.heroSkillExpItems;
        response.attribute = HeroService.instance.upgradeSuperAttribute(user, heroGid, pos, heroExpItems, heroSkillExpItems);
        return response;
    }

    @RPCMethodAnnotation
    public void openHeroStarPanel(RequestContext context, RPCOpenHeroStarPanel.Request request) {
        HeroService.instance.selfSelectSuperAttriGuide(context.getUser());
    }

    @RPCMethodAnnotation
    public RPCStarUpHeroSkin.Response starUpHeroSkin(RequestContext context, RPCStarUpHeroSkin.Request request) {
        UserInfo user = context.getUser();
        HeroService.instance.starUpHeroSkin(user, request.heroSkinGid);
        return new RPCStarUpHeroSkin.Response();
    }

    @RPCMethodAnnotation
    public RPCWearHeroSkin.Response wearHeroSkin(RequestContext context, RPCWearHeroSkin.Request request) {
        UserInfo user = context.getUser();
        HeroSkinConf conf = ConfigManager.getInstance().getHeroSkinConfs().get(request.heroSkinGid);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "hero skin gid %d config error.", request.heroSkinGid);
        Assertion.isTrue(request.wear == 1 || request.wear == 0, RPCErrorType.ErrorDataError, "wear hero skin error argue %d.", request.wear);
        boolean wear = request.wear == 1;
        HeroInfo heroInfo = HeroService.instance.getUserHero(user.getId(), conf.getHeroGid());
        if (wear) {
            heroInfo.setSkinGid(conf.getGid());
        } else {
            heroInfo.setSkinGid(0);
        }
        HeroService.instance.update(heroInfo);
        return new RPCWearHeroSkin.Response();
    }

    @RPCMethodAnnotation
    public RPCShareHeroSkin.Response shareHeroSkin(RequestContext context, RPCShareHeroSkin.Request request) {
        UserInfo user = context.getUser();
        int heroSkinGid = request.heroSkinGid;
        int heroGid = ConfigManager.getInstance().getHeroSkinConfs().get(heroSkinGid).getHeroGid();
        ViewShareHero shareHero = HeroService.instance.getHeroShareInfo(user.getId(), heroGid, heroSkinGid);
        if (request.world != null && request.world == true) {
            TopicInfo topic = ChatService.instance.shareHeroToWorld(user, shareHero);
            ChatService.instance.pushCreateTopicMessageToWorld(topic);
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
        } else {
            AllianceChat chatMsg = ChatService.instance.shareHeroToAlliance(user, shareHero);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        }
        return new RPCShareHeroSkin.Response();
    }

    @RPCMethodAnnotation
    public RPCPopRecordHeroSkin.Response popRecordHeroSkin(RequestContext context, RPCPopRecordHeroSkin.Request request) {
        UserInfo user = context.getUser();
        int popId = (request != null) ? request.popId : 0;
        if (user != null && popId > 0) {
            HeroService.instance.recordHeroSkinPop(user.getId(), popId);
        }
        RPCPopRecordHeroSkin.Response response = new RPCPopRecordHeroSkin.Response();
        response.popId = popId;
        return response;
    }

}