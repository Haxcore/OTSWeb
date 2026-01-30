package com.supcon.organizeEntity.mainDataSync;

/**
 * 职位公共接口
 */
public interface MainDataPostInterface {
	
	/**获取编码
	 * @return
	 */
	public String getCode();
	/**获取名称
	 * @return
	 */
	public String getName();
	
	/**
	 * @return
	 */
	public String getDeptCode();
	
	/**获取内部uuid
	 * @return
	 */
	public default String getUUID() {
		
		return "";
	}
}
