package com.camelgames.doomsdayserver.platformbind.channel;

import com.camelgames.doomsdayserver.platformbind.GPGamesAPI;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.api.client.auth.oauth2.BearerToken;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.HttpExecuteInterceptor;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.common.base.Strings;

import java.io.IOException;

public class PlatformBindGPGames {

	private static NetHttpTransport HTTPTransport = new NetHttpTransport();
    public static String gpgames(long userId, String authCode, StringBuilder log, String loginChannel) {
        String channelUserId = "";
        if (Strings.isNullOrEmpty(authCode)) {
            return channelUserId;
        }
        try {
        	
        	String clientId = "";
        	String clientSecret = "";
        	String applicationName = "";
        	if("camel_google".equals(loginChannel) || "camel_onestore".equals(loginChannel) || "camel_mobileweb".equals(loginChannel)) {
        		clientId = "REDACTED_GOOGLE_OAUTH_CLIENT_ID.apps.googleusercontent.com";
        		clientSecret = "REDACTED_GOOGLE_OAUTH_CLIENT_SECRET";
				applicationName = "Age of Z Origins";
        	}else if("camel_google_vn".equals(loginChannel)) {
        		clientId = "REDACTED_GOOGLE_OAUTH_CLIENT_ID.apps.googleusercontent.com";
        		clientSecret = "REDACTED_GOOGLE_OAUTH_CLIENT_SECRET";
				applicationName = "Thế Chiến Z";
        	}else if("camel_google_arabic".equals(loginChannel)) {
        		clientId = "REDACTED_GOOGLE_OAUTH_CLIENT_ID.apps.googleusercontent.com";
        		clientSecret = "REDACTED_GOOGLE_OAUTH_CLIENT_SECRET";
				applicationName = "حرب الزومبي";
        	}
    		String applicationId = extractApplicationId(clientId);
    		HttpTransport httpTransport = new NetHttpTransport();
    	    GoogleTokenResponse tokenResponse =
    	            new GoogleAuthorizationCodeTokenRequest(
    	            httpTransport,
    	            JacksonFactory.getDefaultInstance(),
    	            "https://oauth2.googleapis.com/token",
    	            clientId,
    	            clientSecret,
    	            authCode,
    	            "").execute();
        	
        	
        	String accessToken = tokenResponse.getAccessToken();
        	String idToken = tokenResponse.getIdToken();
        	
        	LoggerService.debug("accessToken:{},idToken",accessToken,idToken);
    	    Credential credential = new Credential
    	            .Builder(BearerToken.authorizationHeaderAccessMethod())
    	            .setJsonFactory(JacksonFactory.getDefaultInstance())
    	            .setTransport(HTTPTransport)
    	            .setTokenServerEncodedUrl("https://www.googleapis.com/oauth2/v4/token")
    	            .setClientAuthentication(new HttpExecuteInterceptor() {
    	                @Override
    	                public void intercept(HttpRequest request)
    	                        throws IOException {
    	                        }
    	            })
    	            .build()
    	            .setFromTokenResponse(tokenResponse);

    	    // Now that we have a credential, we can access the Games API.
    	    GPGamesAPI api = new GPGamesAPI(credential, applicationId, applicationName,
    	    		HTTPTransport, JacksonFactory.getDefaultInstance());
        	
    	    channelUserId = api.verifyPlayer();
            log.append("PlatformBind gpgames succ userId=" + userId + "authCode="+ authCode + ", accessToken=" + accessToken + ", idToken=" + idToken +",channelUserId="+channelUserId);
        } catch (Exception e) {
            log.append("PlatformBind gpgames fail userId=" + userId + ", authCode=" + authCode + ", error=" + e.getMessage() + "\r\n");
        }
        return channelUserId;
    }
    
    private static String extractApplicationId(String clientId) {
        // Grab the digits before the -.
        int idx = clientId.indexOf("-");
        return (idx > 0) ? clientId.substring(0, idx) : "";
    }
}
