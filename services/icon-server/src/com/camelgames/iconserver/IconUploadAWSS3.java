package com.camelgames.iconserver;

import java.io.File;

import com.amazonaws.AmazonClientException;
import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.profile.ProfileCredentialsProvider;
import com.amazonaws.regions.Region;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.camelgames.iconserver.bean.UserIconInfo;
import com.camelgames.iconserver.service.LoggerService;
import com.google.common.io.Files;

public class IconUploadAWSS3 extends IconUpload{
	 private static AWSCredentials credentials = null;
	    private static Region NorthRegion = Region.getRegion(Regions.US_WEST_2);

	    static {
	        try {
	            credentials = new ProfileCredentialsProvider("conf/credentials", "default").getCredentials();
	        } catch (Exception e) {
	            throw new AmazonClientException("Cannot load the credentials from the credential profiles file. " + "Please make sure that your credentials file is at the correct "
	                    + "location (~/.aws/credentials), and is in valid format.", e);
	        }
	    }
	@Override
	public boolean put(UserIconInfo iconInfo, byte[] fileUpload) {
		 boolean success = true;
	        File tempFile = null;
	        try {
	            AmazonS3 s3 = new AmazonS3Client(credentials);
	            s3.setRegion(NorthRegion);

	            tempFile = new File(ConstantConfig.temp_repository + iconInfo.getS3Name());
	            Files.write(fileUpload, tempFile);

	            s3.putObject(new PutObjectRequest(ConstantConfig.bucket_name, iconInfo.getS3Name(), tempFile));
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
	            AmazonS3 s3 = new AmazonS3Client(credentials);
	            s3.setRegion(NorthRegion);
	            s3.deleteObject(ConstantConfig.bucket_name, iconInfo.getS3Name());
	        } catch (Exception exp) {
	            exp.printStackTrace();
	            success = false;
	        }
	        return success;
	    }
	

}
