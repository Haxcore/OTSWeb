package com.supcon.trainPano.Server;


import com.alibaba.fastjson.JSONArray;
import com.supcon.Mediator.IMediator;
import com.supcon.Mediator.IWebServer;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.trainPano.Entity.OperationNavAuthority;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Component
public class TrainPanoServer implements IWebServer {
	
	private IMediator mediator;

	public IMediator getMediator() {
		return mediator;
	}
	public void setMediator(IMediator vxOtsServer) {
		this.mediator = vxOtsServer;
	}
	@Override
	public void getLeftMenu(HttpServletRequest request, JSONArray oJSONArray) {
		// TODO Auto-generated method stub
		
	}
	@Override
	public AuthorityGroup init() {
		// 全景培训模块
//		AuthorityGroup trainPanoModule = new AuthorityGroup();
//		trainPanoModule.setId("TrainPanoModule");
//		trainPanoModule.setName("panoTrainTask");
//		trainPanoModule.setDes("");
//
//		// 全景培训权限项
//		// 仿真实训
//		{
//			AuthorityItem oItem1 = new AuthorityItem();
//			oItem1.setDesc("");
//			oItem1.setName("simtraintask");
//			oItem1.setCode(TrainAuthorityCode._Train_SIMPRACTICE_MGR.toString());
//			oItem1.setOwner(trainPanoModule);
//			oItem1.setPageName("simtraintask");
//			trainPanoModule.getChildAuthorityItemList().add(oItem1);
//		}
//		// 全景实训
//		{
//			AuthorityItem oItem1 = new AuthorityItem();
//			oItem1.setDesc("");
//			oItem1.setName("panoTrainTask");
//			oItem1.setCode(TrainAuthorityCode._Train_PANOPRACTICE_MGR.toString());
//			oItem1.setOwner(trainPanoModule);
//			oItem1.setPageName("panoTrainTask");
//			oItem1.setHasBasicDataRange(true);
//			trainPanoModule.getChildAuthorityItemList().add(oItem1);
//		}

		// 九江现场添加任务导航权限组，因为要避免新建模块所以写在这里
		AuthorityGroup taskNavigationGroup = new AuthorityGroup();
		taskNavigationGroup.setId("taskNavAuthorityGroup");
		taskNavigationGroup.setName("x_0839");
		taskNavigationGroup.setDes("");

		// 任务管理
		AuthorityItem oItem1 = new AuthorityItem();
		oItem1.setCode("Task_Management_Code");
		oItem1.setName("x_0836");
		oItem1.setDesc("");
		oItem1.setOwner(taskNavigationGroup);
		oItem1.setPageName("x_0836");
		oItem1.setHasBasicDataRange(true);
		taskNavigationGroup.getChildAuthorityItemList().add(oItem1);

		// 增加任务管理
		AuthorityItem oItem2 = new AuthorityItem();
		oItem2.setCode("Add_Task_Management_Code");
		oItem2.setName("x_0840");
		oItem2.setDesc("");
		oItem2.setOwner(taskNavigationGroup);
		oItem2.setPageName("x_0836");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem2);

		// 修改任务管理
		AuthorityItem oItem3 = new AuthorityItem();
		oItem3.setCode("Update_Task_Management_Code");
		oItem3.setName("x_0841");
		oItem3.setDesc("");
		oItem3.setOwner(taskNavigationGroup);
		oItem3.setPageName("x_0836");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem3);

		// 删除任务管理
		AuthorityItem oItem4 = new AuthorityItem();
		oItem4.setCode("Delete_Task_Management_Code");
		oItem4.setName("x_0842");
		oItem4.setDesc("");
		oItem4.setOwner(taskNavigationGroup);
		oItem4.setPageName("x_0836");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem4);

		// 生效/作废任务管理
		AuthorityItem oItem5 = new AuthorityItem();
		oItem5.setCode("Effect_Or_Revoke_Task_Management_Code");
		oItem5.setName("x_0860");
		oItem5.setDesc("");
		oItem5.setOwner(taskNavigationGroup);
		oItem5.setPageName("x_0836");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem5);

		// 下发任务管理
		AuthorityItem oItem6 = new AuthorityItem();
		oItem6.setCode("Publish_Task_Management_Code");
		oItem6.setName("x_0847");
		oItem6.setDesc("");
		oItem6.setOwner(taskNavigationGroup);
		oItem6.setPageName("x_0836");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem6);

		// 添加任务管理组
		AuthorityItem oItem7 = new AuthorityItem();
		oItem7.setCode("Add_Task_Management_Group_Code");
		oItem7.setName("x_0848");
		oItem7.setDesc("");
		oItem7.setOwner(taskNavigationGroup);
		oItem7.setPageName("x_0836");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem7);

		// 编辑任务管理组
		AuthorityItem oItem8 = new AuthorityItem();
		oItem8.setCode("Update_Task_Management_Group_Code");
		oItem8.setName("x_0849");
		oItem8.setDesc("");
		oItem8.setOwner(taskNavigationGroup);
		oItem8.setPageName("x_0836");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem8);

		// 删除任务管理组
		AuthorityItem oItem9 = new AuthorityItem();
		oItem9.setCode("Delete_Task_Management_Group_Code");
		oItem9.setName("x_0850");
		oItem9.setDesc("");
		oItem9.setOwner(taskNavigationGroup);
		oItem9.setPageName("x_0836");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem9);


		// 操作导航
		AuthorityItem oItem10 = new OperationNavAuthority();
		oItem10.setCode("Operation_Nav_Code");
		oItem10.setName("x_0837");
		oItem10.setDesc("OperationNavigation");
		oItem10.setOwner(taskNavigationGroup);
		oItem10.setPageName("x_0837");
		oItem10.setParamurl("");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem10);

		// 增加操作导航
		AuthorityItem oItem11 = new AuthorityItem();
		oItem11.setCode("Add_Operation_Nav_Code");
		oItem11.setName("x_0843");
		oItem11.setDesc("");
		oItem11.setOwner(taskNavigationGroup);
		oItem11.setPageName("x_0837");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem11);

		// 修改操作导航
		AuthorityItem oItem12 = new AuthorityItem();
		oItem12.setCode("Update_Operation_Nav_Code");
		oItem12.setName("x_0844");
		oItem12.setDesc("");
		oItem12.setOwner(taskNavigationGroup);
		oItem12.setPageName("x_0837");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem12);

		// 删除操作导航
		AuthorityItem oItem13 = new AuthorityItem();
		oItem13.setCode("Delete_Operation_Nav_Code");
		oItem13.setName("x_0845");
		oItem13.setDesc("");
		oItem13.setOwner(taskNavigationGroup);
		oItem13.setPageName("x_0837");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem13);

		// 发布操作导航
		AuthorityItem oItem14 = new AuthorityItem();
		oItem14.setCode("Publish_Operation_Nav_Code");
		oItem14.setName("x_0851");
		oItem14.setDesc("");
		oItem14.setOwner(taskNavigationGroup);
		oItem14.setPageName("x_0837");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem14);

		// 添加操作导航组
		AuthorityItem oItem15 = new AuthorityItem();
		oItem15.setCode("Add_Operation_Nav_Group_Code");
		oItem15.setName("x_0852");
		oItem15.setDesc("");
		oItem15.setOwner(taskNavigationGroup);
		oItem15.setPageName("x_0837");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem15);

		// 编辑操作导航组
		AuthorityItem oItem16 = new AuthorityItem();
		oItem16.setCode("Update_Operation_Nav_Group_Code");
		oItem16.setName("x_0853");
		oItem16.setDesc("");
		oItem16.setOwner(taskNavigationGroup);
		oItem16.setPageName("x_0837");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem16);

		// 删除操作导航组
		AuthorityItem oItem17 = new AuthorityItem();
		oItem17.setCode("Delete_Operation_Nav_Group_Code");
		oItem17.setName("x_0854");
		oItem17.setDesc("");
		oItem17.setOwner(taskNavigationGroup);
		oItem17.setPageName("x_0837");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem17);

		// 桌面助手
		AuthorityItem oItem18 = new AuthorityItem();
		oItem18.setCode("Desktop_Assistant_Code");
		oItem18.setName("x_0838");
		oItem18.setDesc("DesktopAssistant");
		oItem18.setOwner(taskNavigationGroup);
		oItem18.setPageName("x_0838");
		taskNavigationGroup.getChildAuthorityItemList().add(oItem18);

		return taskNavigationGroup;
	}
	@Override
	public  List<Object> initDictionary() {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public Object initJobTask() {
		// TODO Auto-generated method stub
		return null;
	}

}
