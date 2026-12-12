package com.camelgames.iconserver;

import java.io.File;

import com.aliyun.oss.OSSClient;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.DeleteObjectsRequest;
import com.aliyun.oss.model.PutObjectRequest;
import com.camelgames.iconserver.bean.UserIconInfo;
import com.camelgames.iconserver.service.LoggerService;
import com.google.common.io.Files;

public class IconUploadAliyunOSS extends IconUpload{
	private static OSSClient client = null;
	
	private void connect() {
		if(client == null) {
			client = new OSSClient(ConstantConfig.aliyun_oss_endpoint,ConstantConfig.aliyun_oss_access_key_id, ConstantConfig.aliyun_oss_access_key_secret);

		}
	}
	@Override
	public boolean put(UserIconInfo iconInfo, byte[] fileUpload) {
		
		 boolean success = true;
	        File tempFile = null;
	        try {
	        	connect();
	            tempFile = new File(ConstantConfig.temp_repository + iconInfo.getS3Name());
	            Files.write(fileUpload, tempFile);
	        	client.putObject(new PutObjectRequest(ConstantConfig.bucket_name, ConstantConfig.aliyun_bucket_sub_path+iconInfo.getS3Name(), tempFile));
				client.setObjectAcl(ConstantConfig.bucket_name, ConstantConfig.aliyun_bucket_sub_path+iconInfo.getS3Name(), CannedAccessControlList.PublicRead);
	        } catch (Exception exp) {
	            LoggerService.debug(exp.getMessage());
	            exp.printStackTrace();
	            success = false;
	        } finally {
	            if (tempFile != null && tempFile.exists()) {
	                tempFile.delete();
	            }
	        }
	        return success;
	}

	@Override
	public boolean delete(UserIconInfo iconInfo) {
		 boolean success = true;
	        try {
	        	this.connect();
	        	client.deleteObject(ConstantConfig.bucket_name, ConstantConfig.aliyun_bucket_sub_path+iconInfo.getS3Name());
	        } catch (Exception exp) {
	            exp.printStackTrace();
	            success = false;
	        }
	        return success;
	    }
	
	

}
