package com.camelgames.legendwarserver.rpc.impl;

import com.camelgames.legendwarserver.rpc.RPCAnnotation;

@RPCAnnotation
public class RealmChatHandler {

//    @RPCMethodAnnotation(auth = false)
//    public RPCCreateRealmTopic.Response createRealmTopic(RequestContext context, RPCCreateRealmTopic.Request request) {
//        ViewUserSimple user = request.viewUser;
//        Assertion.isTrue(request.enoughMojo, RPCErrorType.ErrorDataError, "user %d not enought mojo", user.id);
//        Assertion.isTrue(request.otherServerValid, RPCErrorType.ErrorDataError, "user %d other server %d not valid", user.id, request.otherServerId);
//        Assertion.isTrue(request.fromServerId != request.otherServerId, RPCErrorType.ErrorDataError, "user %d atk %d def %d is the same", user.id, request.fromServerId, request.otherServerId);
//
//        RealmTopic topic = new RealmTopic();
//        topic.initData(user, request.fromServerId, request.otherServerId);
//        topic.setDefaultText(request.content);
//        RealmChatService.instance.create(topic);
//
//        RPCCreateRealmTopic.Response resp = new RPCCreateRealmTopic.Response();
//        resp.innerReq = request;
//        resp.viewTopic = topic.createViewTopic(user.serverId);
//        return resp;
//    }
//
//    @RPCMethodAnnotation(auth = false)
//    public RPCCommentRealmTopic.Response commentRealmTopic(RequestContext context, RPCCommentRealmTopic.Request request) {
//        ViewUserSimple user = request.viewUser;
//
//        Assertion.isTrue(request.enoughMojo, RPCErrorType.ErrorDataError, "user %d not enought mojo", user.id);
//        RealmTopic topic = RealmChatService.instance.findRealmTopic(request.topicId);
//        Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "user %d topic %d not exists", user.id, request.topicId);
//        topic.addComment();
//        RealmChatService.instance.update(topic);
//
//        RealmComment comment = new RealmComment();
//        comment.initData(user, topic.getFromServerId(), topic.getToServerId());
//        comment.setTopicId(topic.getId());
//        comment.setDefaultText(request.comment);
//        if (!StringUtils.isNullOrEmpty(request.atUser)) {
//            comment.setAtUser(request.atUser);
//        }
//        RealmChatService.instance.create(comment);
//        RPCCommentRealmTopic.Response resp = new RPCCommentRealmTopic.Response();
//        resp.topic = topic.createViewTopic(user.serverId);
//        resp.comment = comment.createViewComment();
//        resp.innerReq = request;
//        return resp;
//    }
//
//    @RPCMethodAnnotation(auth = false)
//    public RPCLikeRealmTopic.Response likeRealmTopic(RequestContext context, RPCLikeRealmTopic.Request request) {
//        ViewUserSimple user = request.viewUser;
//
//        Assertion.isTrue(RealmChatService.instance.notLike(request.topicId, user.id), RPCErrorType.ErrorDataError, "user %d topic %d already liked", user.id, request.topicId);
//        RealmTopic topic = RealmChatService.instance.findRealmTopic(request.topicId);
//        Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "user %d topic %d not exists", user.id, request.topicId);
//        topic.addLike();
//        RealmChatService.instance.update(topic);
//
//        RealmTopicLike like = new RealmTopicLike();
//        like.initData(user, topic.getFromServerId(), topic.getToServerId());
//        like.setTopicId(topic.getId());
//        RealmChatService.instance.create(like);
//
//        RPCLikeRealmTopic.Response resp = new RPCLikeRealmTopic.Response();
//        resp.innerReq = request;
//        resp.topic = topic.createViewTopic(user.serverId);
//        resp.topic.isLiked = true;
//        return resp;
//    }
//
//    @RPCMethodAnnotation(auth = false)
//    public RPCDeleteRealmTopic.Response deleteRealmTopic(RequestContext context, RPCDeleteRealmTopic.Request request) {
//        ViewUserSimple user = request.viewUser;
//
//        RealmTopic topic = RealmChatService.instance.findRealmTopic(request.topicId);
//        Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "user %d topic %d not exists", user.id, request.topicId);
//        Assertion.isTrue(topic.getUserId() == user.id, RPCErrorType.ErrorDataError, "user %d not the creator of topic %d", user.id, topic.getId());
//        RealmChatService.instance.delete(topic);
//
//        RPCDeleteRealmTopic.Response resp = new RPCDeleteRealmTopic.Response();
//        resp.innerReq = request;
//        return resp;
//    }
//
//    @RPCMethodAnnotation(auth = false)
//    public RPCDeleteRealmComment.Response deleteRealmComment(RequestContext context, RPCDeleteRealmComment.Request request) {
//        ViewUserSimple user = request.viewUser;
//
//        RealmTopic topic = RealmChatService.instance.findRealmTopic(request.topicId);
//        Assertion.notNull(topic, RPCErrorType.ErrorTopicNotExists, "user %d topic %d not exists", user.id, request.topicId);
//
//        RealmComment comment = RealmChatService.instance.findRealmComment(request.commentId);
//        Assertion.notNull(comment, RPCErrorType.ErrorTopicCommentNotExists, "user %d comment %d not exists", user.id, request.commentId);
//        RealmChatService.instance.delete(comment);
//
//        topic.subComment();
//        RealmChatService.instance.update(topic);
//
//        RPCDeleteRealmComment.Response resp = new RPCDeleteRealmComment.Response();
//        resp.topic = topic.createViewTopic(user.serverId);
//        resp.innerReq = request;
//        return resp;
//    }

}
