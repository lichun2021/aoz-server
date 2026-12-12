package com.camelgames.chatserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.chatserver.rpc.RPCAnnotation;
import com.camelgames.chatserver.rpc.RPCMethodAnnotation;
import com.camelgames.chatserver.rpc.RequestContext;
import com.camelgames.chatserver.service.BattleChatService;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.battlechat.BattleChatIdManager;
import com.camelgames.doomsdayserver.battlechat.BattleChatType;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatComment;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatLike;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatShare;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTip;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopic;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopicContentText;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCCreateBattleChatComment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCCreateBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCDeleteBattleChatComment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCDeleteBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCForceTranslateBattleChatComment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCForceTranslateBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCLikeBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCShareBattleChatGiveFlower;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCShareBattleChatPvp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCTranslateBattleChatTopic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat.RPCTranslateBattleChatTopicComment;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;

import java.util.List;

@RPCAnnotation
public class BattleChatHandler {
    
    @RPCMethodAnnotation(auth = false)
    public RPCTranslateBattleChatTopic.Response translateBattleChatTopic(RequestContext context, RPCTranslateBattleChatTopic.Request request) {
        RPCTranslateBattleChatTopic.Response resp = new RPCTranslateBattleChatTopic.Response();
        long userId = request.userId;
        long chatId = request.chatId;
        int lan = request.language;
        int serverId = request.fromServerId;
        
        if (BattleChatService.instance.translateBattleChatTopic(userId, chatId, lan, serverId)) {
            resp.tranlateSucc = true;
            BattleChatTopic topic = BattleChatService.instance.findTopic(chatId);
            resp.topic = topic.createViewTopic(true, null, 0);
            BattleChatService.instance.fillTopicContent(resp.topic, IdEnum.get(GameLanguage.class, request.language));
        } else {
            resp.tranlateSucc = false;
        }
        resp.innerReq = request;
        resp.chatType = 7;
        return resp;
    }
    
    @RPCMethodAnnotation(auth = false)
    public void forceTranslateBattleChatTopic(RequestContext context, RPCForceTranslateBattleChatTopic.Request request) {
        long userId = request.userId;
        long chatId = request.chatId;
        int serverId = request.fromServerId;
        BattleChatService.instance.translateBattleChatTopic(userId, chatId, GameLanguage.zh_CN.id(), serverId);
    }
    
    
    @RPCMethodAnnotation(auth = false)
    public RPCTranslateBattleChatTopicComment.Response translateBattleChatTopicComment(RequestContext context, RPCTranslateBattleChatTopicComment.Request request) {
        RPCTranslateBattleChatTopicComment.Response resp = new RPCTranslateBattleChatTopicComment.Response();
        long userId = request.userId;
        long chatId = request.chatId;
        int lan = request.language;
        int serverId = request.fromServerId;
        if (BattleChatService.instance.translateBattleChatTopicComment(userId, chatId, lan, serverId)) {
            resp.tranlateSucc = true;
            BattleChatComment comment = BattleChatService.instance.findComment(chatId);
            resp.comment = comment.createViewComment();
            BattleChatService.instance.fillTopicComment(resp.comment, IdEnum.get(GameLanguage.class, request.language));
        } else {
            resp.tranlateSucc = false;
        }
        resp.innerReq = request;
        resp.chatType = 8;
        return resp;
    }
    
    @RPCMethodAnnotation(auth = false)
    public void forceTranslateBattleChatComment(RequestContext context, RPCForceTranslateBattleChatComment.Request request) {
        long userId = request.userId;
        long chatId = request.chatId;
        int serverId = request.fromServerId;
        BattleChatService.instance.translateBattleChatTopicComment(userId, chatId, GameLanguage.zh_CN.id(), serverId);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCreateBattleChatTopic.Response createBattleChatTopic(RequestContext context, RPCCreateBattleChatTopic.Request request) {
        long userId = request.userId;
        Assertion.isTrue(request.mojoOk, RPCErrorType.ErrorDataError, "user %d create battle chat mojo not enough error", userId);

        long warId = request.warId;
        BattleChatType chatType = IdEnum.get(BattleChatType.class, request.warType);
        BattleChatTopicContentText topicContent = null;
        if (!Strings.isNullOrEmpty(request.content)) {
            topicContent = BattleChatService.instance.createTopicContextText(IdEnum.get(GameLanguage.class, request.language), request.content);
        }
        
        BattleChatTopic topic = new BattleChatTopic();
        topic.setBattleId(BattleChatIdManager.getBattleId(warId, chatType));
        topic.setWarId(warId);
        topic.setWarType(chatType);
        topic.setCreateUser(request.viewUser);
        topic.setServers(request.warServerIds);
        topic.setFromServerId(request.fromServerId);
        if (request.gif != null) {
            topic.setGif(request.gif);
        }
        if (request.emoji != null) {
            topic.setEmojiGid(request.emoji);
        }
        if (topicContent != null) {
            topic.setTextId(topicContent.getId());
        } else {
            topic.setTextId(-1);
        }
        BattleChatService.instance.createTopic(topic);

        RPCCreateBattleChatTopic.Response resp = new RPCCreateBattleChatTopic.Response();
        if (chatType == BattleChatType.AlliBattle) {
            resp.alliBattleChat = topic.createViewChat();
        } else {
            BattleChatService.instance.tryCreateTip(topic.getUserId(), topic.getId(), topic.getBattleId());
            resp.topic = topic.createViewTopic(true, null, 0);
            BattleChatService.instance.fillTopicContent(resp.topic, IdEnum.get(GameLanguage.class, request.language));
        }
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCreateBattleChatComment.Response createBattleChatComment(RequestContext context, RPCCreateBattleChatComment.Request request) {
        long userId = request.userId;
        Assertion.isTrue(request.mojoOk, RPCErrorType.ErrorDataError, "user %d create battle chat mojo not enough error", userId);

        long topicId = request.topicId;
        long warId = request.warId;
        BattleChatType chatType = IdEnum.get(BattleChatType.class, request.warType);

        BattleChatTopic topic = BattleChatService.instance.findTopic(topicId);
        Assertion.notNull(topic, RPCErrorType.ErrorDataError, "user %d topic %d null", userId, topic.getId());
        topic.addCommentNum();
        BattleChatService.instance.updateTopic(topic);
        
        BattleChatTopicContentText topicContent = null;
        if (!Strings.isNullOrEmpty(request.comment)) {
            topicContent = BattleChatService.instance.createTopicContextText(IdEnum.get(GameLanguage.class, request.language), request.comment);
        }

        BattleChatComment comment = new BattleChatComment();
        comment.setTopicId(topicId);
        comment.setBattleId(BattleChatIdManager.getBattleId(warId, chatType));
        comment.setWarId(warId);
        comment.setWarType(chatType);
        comment.setCreateUser(request.viewUser);
        if (!Strings.isNullOrEmpty(request.atUser)) {
            comment.setAtUser(request.atUser);
        }
        if (request.gif != null) {
            comment.setGif(request.gif);
        }
        if (request.emoji != null) {
            comment.setEmojiGid(request.emoji);
        }
        if (topicContent != null) {
            comment.setTextId(topicContent.getId());
        } else {
            comment.setTextId(-1);
        }
        BattleChatService.instance.createComment(comment);
        BattleChatService.instance.tryCreateTip(comment.getUserId(), comment.getTopicId(), comment.getBattleId());

        List<BattleChatTip> tips = BattleChatService.instance.findTips(topicId);
        for (BattleChatTip tip : tips) {
            if (tip.getUserId() == userId) {
                continue;
            }
            tip.addTip();
            BattleChatService.instance.updateTip(tip);
        }
        BattleChatShare share = topic.getBattleReport() == 0 ? null : BattleChatService.instance.findShare(topic.getBattleReport());
        RPCCreateBattleChatComment.Response resp = new RPCCreateBattleChatComment.Response();
        resp.topic = topic.createViewTopic(true, share, 0);
        BattleChatService.instance.fillTopicContent(resp.topic, IdEnum.get(GameLanguage.class, request.language));
        resp.comment = comment.createViewComment();
        BattleChatService.instance.fillTopicComment(resp.comment, IdEnum.get(GameLanguage.class, request.language));
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCDeleteBattleChatTopic.Response deleteBattleChatTopic(RequestContext context, RPCDeleteBattleChatTopic.Request request) {
        long userId = request.userId;
        BattleChatTopic topic = BattleChatService.instance.findTopic(request.topicId);
        Assertion.isTrue(topic != null, RPCErrorType.ErrorDataError, "");
        Assertion.isTrue(topic.getUserId() == userId, RPCErrorType.ErrorDataError, "user %d topic %d not the same user", userId, request.topicId);
        topic.subCommentNum();
        BattleChatService.instance.deleteTopic(topic);
        List<BattleChatTip> tips = BattleChatService.instance.findTips(topic.getId());
        for (BattleChatTip tip : tips) {
            BattleChatService.instance.deleteTip(tip);
        }
        RPCDeleteBattleChatTopic.Response resp = new RPCDeleteBattleChatTopic.Response();
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCDeleteBattleChatComment.Response deleteBattleChatComment(RequestContext context, RPCDeleteBattleChatComment.Request request) {
        long userId = request.userId;
        BattleChatComment comment = BattleChatService.instance.findComment(request.commentId);
        Assertion.isTrue(comment != null && comment.getUserId() == request.userId, RPCErrorType.ErrorDataError, "");
        BattleChatTopic topic = BattleChatService.instance.findTopic(comment.getTopicId());
        Assertion.isTrue(topic != null, RPCErrorType.ErrorDataError, "");
        topic.subCommentNum();
        BattleChatService.instance.updateTopic(topic);
        BattleChatService.instance.deleteComment(comment);
        int tipNum = BattleChatService.instance.getTipNum(topic.getId(), userId);
        BattleChatShare share = topic.getBattleReport() == 0 ? null : BattleChatService.instance.findShare(topic.getBattleReport());
        RPCDeleteBattleChatComment.Response resp = new RPCDeleteBattleChatComment.Response();
        resp.innerReq = request;
        resp.topic = topic.createViewTopic(true, share, tipNum);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCLikeBattleChatTopic.Response likeBattleChatTopic(RequestContext context, RPCLikeBattleChatTopic.Request request) {
        long userId = request.userId;
        long topicId = request.topicId;

        BattleChatTopic topic = BattleChatService.instance.findTopic(topicId);
        Assertion.notNull(topic, RPCErrorType.ErrorDataError, "user %d topic %d null", userId, topic.getId());
        topic.addLikeNum();
        BattleChatService.instance.updateTopic(topic);

        BattleChatLike like = BattleChatService.instance.findLike(topicId, userId);
        Assertion.isNull(like, RPCErrorType.ErrorDataError, "user %d like topic %d is null", userId, topicId);
        like = new BattleChatLike();
        like.setTopicId(topicId);
        like.setBattleId(topic.getBattleId());
        like.setUserId(userId);
        BattleChatService.instance.createLike(like);

        int tipNum = BattleChatService.instance.getTipNum(topic.getId(), userId);

        BattleChatShare share = topic.getBattleReport() == 0 ? null : BattleChatService.instance.findShare(topic.getBattleReport());
        boolean isFollow = BattleChatService.instance.isFollowTopic(userId, topicId);
        RPCLikeBattleChatTopic.Response resp = new RPCLikeBattleChatTopic.Response();
        resp.topic = topic.createViewTopic(isFollow, share, tipNum);
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCShareBattleChatPvp.Response shareBattleChatPvp(RequestContext context, RPCShareBattleChatPvp.Request request) {
        long userId = request.userId;
        Assertion.isTrue(request.mojoOk, RPCErrorType.ErrorDataError, "user %d create battle chat mojo not enough error", userId);

        long warId = request.warId;
        BattleChatType chatType = IdEnum.get(BattleChatType.class, request.warType);

        BattleChatShare share = new BattleChatShare();
        share.setSenderId(userId);
        share.setMailType(MailType.Pvp);
        share.setMailData(request.mailData);
        share.setSendTime(Time.nowInt());
        if (request.battleData != null) {
            share.setData(request.battleData);
        }
        BattleChatService.instance.createShare(share);

        BattleChatTopic topic = new BattleChatTopic();
        topic.setBattleId(BattleChatIdManager.getBattleId(warId, chatType));
        topic.setWarId(warId);
        topic.setWarType(chatType);
        topic.setDefaultText("");
        topic.setCreateUser(request.viewUser);
        topic.setServers(request.warServerIds);
        topic.setFromServerId(request.fromServerId);
        topic.setBattleReport(share.getId());
        BattleChatService.instance.createTopic(topic);

        int tipNum = BattleChatService.instance.getTipNum(topic.getId(), userId);

        RPCShareBattleChatPvp.Response resp = new RPCShareBattleChatPvp.Response();
        BattleChatService.instance.tryCreateTip(topic.getUserId(), topic.getId(), topic.getBattleId());
        resp.topic = topic.createViewTopic(true, share, tipNum);
        resp.innerReq = request;
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCShareBattleChatGiveFlower.Response shareBattleChatGiveFlower(RequestContext context, RPCShareBattleChatGiveFlower.Request request) {
        long userId = request.userId;
        Assertion.isTrue(request.mojoOk, RPCErrorType.ErrorDataError, "user %d create battle chat mojo not enough error", userId);

        long warId = request.warId;
        BattleChatType chatType = BattleChatType.GiveFlower;

        BattleChatShare share = new BattleChatShare();
        share.setSenderId(userId);
        share.setMailType(MailType.SysAnno);
        share.setMailData("");
        share.setSendTime(Time.nowInt());
        share.setShareGiveFlower(request.viewShareGiveFlower);
        BattleChatService.instance.createShare(share);

        BattleChatTopic topic = new BattleChatTopic();
        topic.setBattleId(BattleChatIdManager.getBattleId(warId, chatType));
        topic.setWarId(warId);
        topic.setWarType(chatType);
        topic.setDefaultText("");
        topic.setCreateUser(request.viewUser);
        topic.setServers(request.warServerIds);
        topic.setFromServerId(request.fromServerId);
        topic.setBattleReport(share.getId());
        BattleChatService.instance.createTopic(topic);

        int tipNum = BattleChatService.instance.getTipNum(topic.getId(), userId);

        RPCShareBattleChatGiveFlower.Response resp = new RPCShareBattleChatGiveFlower.Response();
        BattleChatService.instance.tryCreateTip(topic.getUserId(), topic.getId(), topic.getBattleId());
        resp.innerReq = request;
        resp.topic = topic.createViewTopic(true, share, tipNum);
        return resp;
    }

}
