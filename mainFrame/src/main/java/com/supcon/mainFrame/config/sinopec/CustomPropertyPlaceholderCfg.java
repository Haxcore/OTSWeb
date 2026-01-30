package com.supcon.mainFrame.config.sinopec;

import org.springframework.beans.factory.config.PropertyPlaceholderConfigurer;

import com.supcon.commonResource.CommonHelper;

/*
 * 自定义属性解析器，实现解析过程中自定义的解密操作
 * 
 * */
public class CustomPropertyPlaceholderCfg extends PropertyPlaceholderConfigurer {

	@Override
	protected String convertPropertyValue(String orginalValue) {
		return CommonHelper.decryptStr(orginalValue);
	}
}
