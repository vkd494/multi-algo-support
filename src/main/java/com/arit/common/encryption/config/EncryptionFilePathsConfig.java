package com.arit.common.encryption.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "encryption.download-paths")
public class EncryptionFilePathsConfig {

	private String jar;
	private String dll;
	private String zip;
	
	
	public String getJar() {
		return jar;
	}
	public void setJar(String jar) {
		this.jar = jar;
	}
	public String getDll() {
		return dll;
	}
	public void setDll(String dll) {
		this.dll = dll;
	}
	public String getZip() {
		return zip;
	}
	public void setZip(String zip) {
		this.zip = zip;
	}
}
