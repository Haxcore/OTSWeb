/**
 * 
 */
package com.supcon.trainWeb.Entity;

import com.supcon.commonResource.LangHelper;

import java.util.Map;

/**
 * @author liyiwei
 *
 */
public interface PracticeInterface {
	
	
	default void updateSetting(Map<String, String[]> map)
    {
        System.out.println(LangHelper.getMessage("x_0206"));
    }

}
