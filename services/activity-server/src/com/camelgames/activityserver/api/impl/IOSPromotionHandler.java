package com.camelgames.activityserver.api.impl;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.activityserver.api.JSONRequestContext;
import com.camelgames.activityserver.service.ActivationCodeService;
import com.camelgames.activityserver.service.LoggerService;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.tools.JsonUtils;
/**
 * @author BCF
 * 为ios的短信推广而写
 * */
@RPCAnnotation(internal=false )
public class IOSPromotionHandler {
	/**
	 * 拿手机号换礼包码
	 * */
	@RPCMethodAnnotation(auth=false, name ="exchangeGiftCode", params="tel")
	public Map getIOSGiftCode(JSONRequestContext context,String tel){
		LoggerService.debug("参数：tel="+tel);
		String code=ActivationCodeService.instance.exchangeIOSGiftCode(tel);
		Map retMap = new HashMap();
		retMap.put("giftCode", code);
		return retMap;
	}
}
