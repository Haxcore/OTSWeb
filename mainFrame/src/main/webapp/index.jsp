<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<title>SUPCON OTSWeb</title>
<title>VXOTS</title>
<!-- Tell the browser to be responsive to screen width -->
<meta
	content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no"
	name="viewport">
<!-- Bootstrap 3.3.7 -->
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
<link rel="stylesheet"
	href="/mainFrame/commonResource/theme/bower_components/bootstrap/dist/css/bootstrap.min.css">
<!-- Font Awesome -->
<link rel="stylesheet"
	href="/mainFrame/commonResource/theme/assets/css/font-awesome.min.css">
<!-- Ionicons -->

<!-- Theme style -->
<link rel="stylesheet"
	href="/mainFrame/commonResource/theme/dist/css/AdminLTE.min.css">
<!-- AdminLTE Skins. Choose a skin from the css/skins
       folder instead of downloading all of them to reduce the load. -->
<link rel="stylesheet"
	href="/mainFrame/commonResource/theme/dist/css/skins/_all-skins.min.css">
<!-- Morris chart -->

<!-- jvectormap -->

<!-- Date Picker -->

<!-- Daterange picker -->

<!-- bootstrap wysihtml5 - text editor -->

<link rel="stylesheet"
	href="/mainFrame/commonResource/theme/assets/css/bootstrap.css" />
<link rel="stylesheet"
	href="/mainFrame/commonResource/theme/assets/css/jquery-ui.css" />
	<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/bootstrap-datepicker3.css" />
<link rel="stylesheet"
	href="/mainFrame/commonResource/theme/assets/css/ace.css"
	class="ace-main-stylesheet" id="main-ace-style" />
<link rel="stylesheet"
	href="/mainFrame/commonResource/theme/assets/css/ui.jqgrid.css" />
<link rel="stylesheet"
	href="/mainFrame/commonResource/js/jstree/themes/default/style.css" />
<link rel="stylesheet"
	href="/mainFrame/commonResource/js/jqwidgets/styles/jqx.base.css"
	type="text/css" />

<link rel="stylesheet"
	href="/mainFrame/commonResource/js/jqwidgets/styles/jqx.light.css"
	type="text/css" />
<!-- <script src="https://unpkg.com/vue/dist/vue.js"></script> -->

<link rel="stylesheet" href="/mainFrame/commonResource/css/common-header9.css" type="text/css" />
	

<link rel="stylesheet" href="/mainFrame/commonResource/css/jquery.qtip.min.css" type="text/css" >     

<link rel="stylesheet"   type="text/css" href="/mainFrame/commonResource/js/showLoading/css/showLoading.css"/>

<link rel="stylesheet"   type="text/css" href="/mainFrame/commonResource/css/jquery.growl.css" />
<link rel="stylesheet" type="text/css" href="/mainFrame/mainFrame/css/format.css" />
<link rel="stylesheet" href="/mainFrame/commonResource/js/contextMenu/src/jquery.contextMenu.css" />

<script src="/mainFrame/commonResource/js/vue.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TableSelectMode.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/InputWrap.js"></script>

<script type="text/javascript" src="/mainFrame/commonResource/js/polyfill/promise-polyfill.js"></script>

<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/guideDrawer.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/logNumData.js"></script>


<script type="text/javascript" src="/mainFrame/commonResource/js/shepherd/js/shepherd.js"></script>
<link rel="stylesheet" href="/mainFrame/commonResource/js/shepherd/css/shepherd.css">

<script src="/mainFrame/commonResource/js/element-ui/element-ui.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

<link rel="stylesheet" href="/mainFrame/commonResource/js/element-ui/element-ui.css" />
<style>
	body{
		font-family: "Helvetica Neue",Helvetica,Tahoma,Arial,'PingFang SC','Source Han Sans CN','Source Han Sans','Source Han Serif','Hiragino Sans GB','WenQuanYi Micro Hei','Microsoft YaHei',sans-serif;
	}
	#web_chat{
		position: absolute;
		/* border: 1px solid #909399; */
		border-radius: 50%;
		cursor: pointer;
		background: #fff;
		box-shadow: 0 2px 12px 0 rgb(0,0,0.5);
	}
	.web_chat_sub{
		right: 17px;
		bottom: 48px;
	}
	.systemName{
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		max-width: 300px;
		width: fit-content;
	}
	.menu_pop,.languageSelect{
		padding: 5px;
	}
	.menu_pop:hover,.languageSelect:hover{
		background-color: #ecf5ff;
		color: #377df8;
	}
	.language_menu{
		position: absolute;
		opacity: 1 !important;
		right: 0px;
		top: 32px;
		padding: 10px;
		line-height: 1.8 !important;
		border-radius: 6px;
		color: #fff;
		border: 1px solid #d6d5d5;
		background: rgb(89, 119, 211,0.7);
	}
	.language_downmenu{
		padding: 0 14px;
		border-radius: 4px;
	}
	.language_downmenu:hover{
		color: #5977d3;
		background: #fff;
	}
	.GlobalSearchNav{
		display: flex;
		align-items: center;
		margin-top: 15px;
	}
	#GlobalSearchSelect{
		width: 80px !important;
		background:  rgba(0, 0, 0, 0.2) !important;
		border: none !important;
		color: #fff !important;
		height: 31px !important;
		white-space: nowrap !important;
		overflow: hidden !important;
		text-overflow: ellipsis !important;
	}
	.GlobalSearchNav select option{
		background:#fff !important;
		border: none !important;
		color: #444 !important;
	}
	.GlobalSearchNav select option:hover{
		background: red !important;
	}
	.GlobalSearchInput{
		position: relative;
	}
	.GlobalSearchInputText{
		background: rgba(0, 0, 0, 0.2) !important;
		border: none !important;
		color: #fff !important;
	}
	.GlobalSearchIcon{
		color: #fff;
		position: absolute;
		right: 12px;
		top: 8px;
		cursor: pointer;
	}
	.UserNameTop2{
		max-width: 120px;
		display: inline-block;
		text-overflow: ellipsis;
		overflow: hidden;
		white-space: nowrap;
		padding-right: 20px;
	}
	#menudg{
		display: flex;
		align-items: center;
	}
	#user_avator_img{
		width: 26px !important;
		height: 26px !important;
		border-radius: 50% !important;
		margin-right: 6px;
	}
	#user_avator_big_img{
		width: 56px !important;
		height: 56px !important;
		border-color: none !important;
		border-radius: 50% !important;
	}
	.TopMenuRight{
		display: flex;
	}
	.activity_dogAuthTip{
		position: relative;
		display: inline-block;
		background: #262626;
		color: #fff;
		padding: 14px 20px;
		border-radius: 8px;
		box-shadow: 0 3px 6px 4px rgba(0, 0, 0, 0.2);
		transform: translateX(50%);
	}

	/* 箭头样式 */
	.activity_dogAuthTip:after {
		content: "";
		position: absolute;
		top: -20px;
		left: 50%;
		margin-left: -20px;
		border-width: 10px;
		border-style: solid;
		border-color: transparent transparent #262626 transparent;
	}
	.activity_dogAuthTip_item{
		line-height: 28px;
		height: 28px;
	}
	#closeModal{
		width: 20px;
		height: 20px;
		margin-right: 8px;
	}
	#allWindowSize{
		width: 20px;
		height: 20px;
	}
	[v-cloak] {
		display: none;
	}
</style>
</head>
<body class="hold-transition skin-blue sidebar-mini"   style="overflow: hidden">
	<div id="robotImg"
		 style="position: fixed; z-index: 999999;  top: 50%; right: -26px;width: 0;overflow: hidden;">
		<img src="./robot.gif" style="width: 90px;cursor: pointer;"/>
	</div>
	<div style="width: 0;height: 100%;background-color: rgba(0, 0, 0, 0.2);
			overflow: hidden;position: fixed; z-index: 999999;  top: 0px; right: 0px;">
		<div id="robotModal"
			 style="width: 0px;height: 100%;overflow: hidden;margin-left: auto;position: relative;">
			<div style="position: absolute;width: max-content;
					top: 0px;left: 18px;display: flex;align-items: center;justify-content: center;">
				<div id="closeModal" style="cursor: pointer;">
					<img src="./mainFrame/images/closeQuire.svg"/>
				</div>
				<div id="allWindowSize" allWindow="false" style="cursor: pointer;">
					<img src="./mainFrame/images/allWindow.svg" style="width: 20px"/>
				</div>
			</div>
			<iframe src=""
					style="width: 100%;height: 100%;border: none;box-shadow: -2px -2px 2px #ddd;"
					id="iframeId"></iframe>
		</div>
	</div>
     <div id="showloading"
         style="position: absolute; width: 100%; height: 99%; z-index: -1; margin: auto; top: 0px; left: 0px;">
     </div>
	<div id="modal-container" class="wrapper wrapper-guide-close" >
		<!-- <header class="main-header"> -->
		<div class="ali-common-header">
			<!-- 运营专区 -->
			<div class="activity item " style="margin-left: 0;display: flex;">
				<div class="main-header" style="height: 62px;">
					<!-- Logo -->
					<a class="logo" style="background: #2A54D1; height: 62px; line-height: 62px;width: fit-content;">
						<!-- mini logo for sidebar mini 50x50 pixels --> 
						<span class="logo-mini"><b>O</b>TS</span>
						<span class="logo-mini"><b>V</b>XOTS</span>
						<!-- logo for regular state and mobile devices --> 
						<span class="logo-lg systemName"><b id="logoName">SUPCON</b> OTSWeb</span>
						<span class="logo-lg"><b>V</b>XOTS</span>
					</a>
				</div>
			</div>
			
			<div class="ali-common-header-inner common-header-clearfix">
			
				<!-- 导航菜单 -->
				<ul class="menu item pull-left" id="J_common_header_menu" name="J_common_header_menu" data-spm="201"
					style="list-style: none;">
					<li class="top-menu-item" has-dropdown="true" menu-type="solution">
						<span class="menu-hd" id="workCenterMenue" title='<spring:message code="0000_8" /> '>
							<spring:message code="0000_8" />
						</span>

					</li>
			
				</ul>
				<!-- 全局检索在拆分时暂时不展示 -->
				<!-- <div class="GlobalSearchNav">
					<select name="GlobalSearchSelect" id="GlobalSearchSelect">
						<option value="*"><spring:message code="4000_08" /></option>
						<option value="course"><spring:message code="4000_30" /></option>
						<option value="examination"><spring:message code="c_0007" /></option>
						<option value="trainclass"><spring:message code="3000_78" /></option>
						<option value="questionnaire"><spring:message code="Questionnairetask" /></option>
						<option value="file"><spring:message code="auto_1976" /></option>
						<option value="employee"><spring:message code="auto_1763" /></option>
					</select>
					<div class="GlobalSearchInput">
						<input type="text" class="GlobalSearchInputText" id="GlobalSearchInputTextId" placeholder="<spring:message code='auto_624' />" autocomplete="off">
						<img src="/mainFrame/mainFrame/images/globalSearch.svg" class="GlobalSearchIcon" id="GlobalSearchIconId" alt="<spring:message code='z_0958' />"/>
					</div>
				</div> -->
			
			</div>
			<!-- 右侧菜单栏 -->
			<div class="TopMenuRight">
				<div class="activity item " style="margin-left: 0;display: none;" id="chatCenterPage">
					<div class="main-header" style="height: 62px;">
						<a class="logo" id="chatCenter" onClick="return enterChartCerterPage();"
							style="background: #2A54D1; height: 62px; line-height: 62px;width: auto;">
							<span class="logo-lg" style="font-size: 17px;  font-weight: bolder;    display: inline-block;"><spring:message code="z_0498" />
							</span>
						</a>
					</div>
				</div>

				<div class="activity item " style="display: flex;flex-direction: column;align-items: flex-end;">
					<div style="height: 62px;line-height: 62px;">
						<img src="/mainFrame/mainFrame/images/dog.svg" width="24" height="24" style="cursor: pointer;" id="dogAuthTip" />
					</div>
					<div class="activity_dogAuthTip" style="display: none;">
						<div class="activity_dogAuthTip_item">
							<spring:message code="y_0234" />：
							<span id="hasAuth"></span>
						</div>
<%--						<div class="activity_dogAuthTip_item">--%>
<%--							<spring:message code="y_0235" />：--%>
<%--							<span id="hasTimeAuth"></span>--%>
<%--						</div>--%>
<%--						<div class="activity_dogAuthTip_item">--%>
<%--							<spring:message code="y_0232" />：--%>
<%--							<span id="authTime"></span>--%>
<%--						</div>--%>
						<div class="activity_dogAuthTip_item" id="trailTime_item" style="display: none;">
							<spring:message code="y_0233" />：
							<span id="trailTime"></span>
						</div>						
					</div>
				</div>
				<!-- 站内信、数据中心、新手引导在拆分时暂时不展示 -->
				<!-- <div class="activity item logoSlot" style="margin-left: 20px;">
					<img src="/mainFrame/mainFrame/images/message.svg" width="20" height="20" style="cursor: pointer;" id="logoNumDataMain"/>
					<div class="activity_logoNum" style="display: none;" id="logoNumData"></div>
					<div class="logoSlotContent" id="logoNumDataMain_child">
						<div class="logoSlotContent_title"><spring:message code="z_0748" /></div>
						<div class="logoSlotCotent_data">
							<img src="/mainFrame/mainFrame/images/avatar.png" width="20" height="20"/>
							<div class="logoSlotContent_text"><spring:message code="y_0086" /></div>
							<div class="logoSlotContent_num" id="dayUpcoming">0</div>
						</div>
						<div class="logoSlotCotent_data">
							<img src="/mainFrame/mainFrame/images/avatar.png" width="20" height="20"/>
							<div class="logoSlotContent_text"><spring:message code="y_0087" /></div>
							<div class="logoSlotContent_num" id="weekUpcoming">0</div>
						</div>
						<div class="logoSlotBottomBtn" id="showMoreLogoNumData"><spring:message code="z_0959" /></div>
					</div>
				</div>
				<div class="activity item " style="margin-left: 0;display: none;" id="dataCenterPage">
					<div class="main-header" style="height: 62px;">
						<a href="./trainWeb/report/bigViewReport/index.jsp" target="_blank" class="logo"
							style="background: #2A54D1; height: 62px; line-height: 62px;width: auto;">
							<span class="logo-lg" style="font-size: 17px;  font-weight: bolder;    display: inline-block;"><spring:message code="z_0497" />
							</span>
						</a>
					</div>
				</div>
				<div class="activity item " style="margin-left: 0;">
					<div class="main-header" style="height: 62px;">
						<span onClick="return changeIfCreatedGuide(true);" class="logo"
							style="background: #2A54D1; height: 62px; line-height: 62px;width: auto;cursor: pointer;">
							<span class="logo-lg" style="font-size: 17px;  font-weight: bolder;    display: inline-block;"><spring:message code="z_0713" />
							</span>
						</span>
					</div>
				</div> -->
				<!-- 不需要更新日志了 -->
				<!-- <div class="activity item " style="margin-left: 0;">
					<div class="main-header" style="height: 62px;">
						<a href="./trainPractice/index.html#/Docs/updateLog" target="_blank" class="logo"
							style="background: #2A54D1; height: 62px; line-height: 62px;width: auto;">
							<span class="logo-lg" style="font-size: 17px;  font-weight: bolder;    display: inline-block;">
								<spring:message code="z_0115" />
							</span>
						</a>
					</div>
				</div> -->
				<div class="activity item" style="margin-right: 0;width: auto;max-width: 500px;">
					<div class="main-header psize">
						<div class="navbar-custom-menu psize">
							<ul class="nav navbar-nav psize" >
								<!-- User Account: style can be found in dropdown.less -->
								<li class="dropdown user user-menu psize">
									<a href="/mainFrame/mainFrame/#" class="logo dropdown-toggle psize"
										data-toggle="dropdown" style="padding: 0; background: #2A54D1;"
										id="menudg"> 
										<span id="user_avator" class="fa fa-user-circle-o" style="padding: 21.5px 15px; font-size: 1em;"> 
										</span>
										<img id="user_avator_img" src="" alt="" width="20px">
										<span class="hidden-xs UserNameTop UserNameTop2" style="font-size: large;"></span>
	
									</a>
									<ul class="dropdown-menu" style="width: 250px;">
										<!-- User image -->
										<li class="user-header" style="background:rgb(89 119 211);height: 125px;">
											<span id="user_avator_big" class="fa fa-user-circle-o fa-4x"></span>
											<img id="user_avator_big_img" src="" alt="" width="56px">
											<p>
												<span class="dropdown-toggle" data-toggle="dropdown">
													<span class="hidden-xs UserNameTop"></span>
												</span> <span class="dropdown-toggle" data-toggle="dropdown">
													<span class="hidden-xs QuartersTop"></span>
												</span> <small class="EmailTop"></small>
											</p></li>
										<!-- Menu Body -->
										<li class="user-body">
											<div id="personalCenMenue" class="menu_pop" style="cursor: pointer;display: none;">
												<img src="mainFrame/images/personal.svg" width="14px" alt="">
												<span style="padding-left: 8px;font-size: 15px;" ><spring:message code="z_0506" /></span>
											</div>
											<div id="editPassWord" class="menu_pop" style="cursor: pointer;margin: 5px 0;">
												<span class="el-icon-setting" style="width: 14px;"></span>
												<span style="padding-left: 8px;font-size: 15px;" ><spring:message code="auto_1379" /></span>
											</div>
											<div id="changeToStudent" class="menu_pop" style="cursor: pointer;margin: 5px 0;">
												<span class="el-icon-setting" style="width: 14px;"></span>
												<span style="padding-left: 8px;font-size: 15px;" ><spring:message code="z_0960" /></span>
											</div>
											<div id="languageSelect" class="languageSelect" style="cursor: pointer;margin: 5px 0;position: relative;">
												<div style="display: inline-flex;align-items: center;width: 100%;">
													<img src="mainFrame/images/language.svg" width="14px" alt="">
													<span style="padding-left: 12px;font-size: 15px;display: inline-flex;justify-content: space-between;flex: 1;" >
														<span><spring:message code="y_0065" /></span>
														<span>
															<span id="currentLanguage"></span>
															<i class="el-icon-caret-bottom"></i>
														</span>
														
													</span>
												</div>
												<div class="language_menu" style="display: none;">
													<div class="language_downmenu" id="swtichChinese">简体中文</div><!-- 注意这里简体中文不要国际化 -->
													<div class="language_downmenu" id="swtichEnglish">English</div>
												</div>
											</div>
											
											<div class="menu_pop" style="padding: 5px;cursor: pointer;border-top: 1px solid #e8e8e8;display: flex;align-items: center;" onClick="return signOutFunction();">
												<img src="mainFrame/images/logout.svg" width="12px" alt="">
												<span id="signOut" style="padding-left: 12px;font-size: 15px;"><spring:message code="y_0064" /></span>
											</div>
										</li> 
									</ul>
								</li>
							</ul>
						</div>
					</div>
				</div>
			</div>
			

		</div>

		
		<div class="content-wrapper" style="margin-left: 0;">
			<!-- Content Header (Page header) -->
			<div id="indexPage" style="height: calc(100% - 37px);">
				<section class="content-header" v-show="!ifIndex">
					<h1  style="height: 30px">
						 <span id="content_header_title" v-cloak>{{subtitle}}</span> <span id="time" style="padding-left:400px;display: none;" ></span>
					</h1>
					
					<ol class="breadcrumb" id="newPage">
					 
						<li v-for="(item , i) in data">
							<a v-on:click='gotoroute' style="cursor: pointer" src="#" v-bind:title=getbreadcrumbName(item) v-bind:index=i v-bind:param=item.url>
								<i class="fa fa-dashboard"></i> 
								{{getbreadcrumbName(item)}}
							</a></li>
					</ol>
				</section>
				<section class="content" id="workcenter" style="padding-bottom: 0px">
					
				</section>
				<iframe src="/mainFrame/trainWeb/userControl/BatchAddFile.jsp" style="visibility: hidden;" width="0" height="0" frameborder="0" id="BatchAddFile"></iframe>
			</div>
			
			
			<div class="homeBottomWrap" id="footer-tools">
				<div class="homeBottomBar">
 					<div id="dbDown" v-on:click="dbDown"  style="display:none" ><spring:message code="z_0961" /></div>
					<div class="minDialog" v-show="isfinished" @click="minShowMultiAdd">
						<img width="18px" src="./mainFrame/images/zuixiaohua.svg" alt="">
					</div>
					<div class="clearLocal" v-on:click="clearSort"><spring:message code="auto_1247"/></div>
					<div class="workUpcoming" v-on:click="toUpcoming"><spring:message code="auto_1178"/>  
						<span :class="{'normalNum': upcomingNum > 0 && upcomingNum <= 10, 'moreNum': upcomingNum > 10}">{{upcomingNum}}</span>
					<spring:message code="l_0006"/></div>
				</div>

			</div>
			 
		</div>
		
		<!-- <div class="control-sidebar-bg"></div> -->
	</div>
	<div id="guide-right"  class="guide-right-close">
		<guide-drawer
			@quitGuide="quitGuide"
			v-bind:tour="tour"
		></guide-drawer>
	</div>
	
	<div id="logNum-modal"  class="logNum-modal-close">
		<lognum-data></lognum-data>
	</div>

	<!-- <div id="web_chat" class="web_chat_sub">
		<img src="/mainFrame/mainFrame/images/Reply2x.png" style="width: 55px;height: 55px;" title="<spring:message code="z_0962" />"/>
	</div> -->
	
	<!-- <iframe src="" style="visibility: hidden;" width="100%" height="100%" frameborder="0" id="studentPortal"></iframe> -->


	</div>
	
	 
	<!-- ./wrapper -->
	<!-- jQuery 3 -->
<!-- 	<script
		src="/mainFrame/commonResource/js/JqueryUI/js/jquery-1.11.2.min.js"></script> -->
		<script
		src="/mainFrame/commonResource/js/JqueryUI/js/jquery-1.11.2.js"></script>

		<script src="/mainFrame/commonResource/js/jquery.growl.js" type="text/javascript"></script>
	<!-- Resolve conflict in jQuery UI tooltip with Bootstrap tooltip -->
	<!-- Bootstrap 3.3.7 -->
	
	<!-- Morris.js charts -->


	<!-- Sparkline -->

	<!-- jvectormap -->

	<!-- jQuery Knob Chart -->

	<!-- daterangepicker -->


	<!-- Bootstrap WYSIHTML5 -->

	<!-- Slimscroll -->

	<!-- FastClick -->

	<!-- AdminLTE App -->
	<script src="/mainFrame/mainFrame/dist/js/adminlte.min.js"></script>
	<!-- AdminLTE dashboard demo (This is only for demo purposes) -->
	<script src="/mainFrame/mainFrame/dist/js/pages/dashboard.js"></script>
	<!-- AdminLTE for demo purposes -->
	<script src="/mainFrame/mainFrame/dist/js/demo.js"></script>

	<script src="/mainFrame/commonResource/js/common.js?v=<spring:message code='jsVersion'/>"></script>
	<script src="/mainFrame/commonResource/js/json/json2.js"></script>
	<script src="/mainFrame/commonResource/theme/assets/js/jquery-ui.js"></script>
   	<script
		src="/mainFrame/commonResource/theme/bower_components/bootstrap/dist/js/bootstrap.js"></script>
		<!-- 时间控件 -->
		<script src="/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-datepicker.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-timepicker.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/date-time/locales/bootstrap-datepicker.zh-CN.js"></script>

		
		<script src="/mainFrame/commonResource/theme/assets/js/date-time/moment.js"></script>
		<script src="/mainFrame/commonResource/theme/assets/js/date-time/locales/dateTimePicker.zh-CN.js"></script>
		<script src="/mainFrame/commonResource/theme/assets/js/date-time/bootstrap-datetimepicker.js"></script>
		



	<script src="/mainFrame/commonResource/theme/assets/js/jqGrid/i18n/grid.locale-cn.js"></script>
	<script
		src="/mainFrame/commonResource/theme/assets/js/jqGrid/plugins/jquery.tablednd.js"></script>
	<script
		src="/mainFrame/commonResource/theme/assets/js/jqGrid/js/jquery.jqGrid.js"></script>
	<script
		src="/mainFrame/commonResource/theme/assets/js/jquery.validate.js"></script>
	<script
		src="/mainFrame/commonResource/theme/assets/js/jqGrid/plugins/grid.postext.js"></script>

	<script src="/mainFrame/commonResource/js/jstree/jquery.jstree.js"></script>
	<script type="text/javascript"
		src="/mainFrame/commonResource/js/jqwidgets/jqxcore.js"></script>
	<script type="text/javascript"
		src="/mainFrame/commonResource/js/jqwidgets/jqxbuttons.js"></script>
	<script type="text/javascript"
		src="/mainFrame/commonResource/js/jqwidgets/jqxscrollbar.js"></script>
	<script type="text/javascript"
		src="/mainFrame/commonResource/js/jqwidgets/jqxlistbox.js"></script>
	<script type="text/javascript"
		src="/mainFrame/commonResource/js/jqwidgets/jqxdropdownlist.js"></script>
	<script type="text/javascript"
		src="/mainFrame/commonResource/js/jqwidgets/jqxcombobox.js"></script>
	<script type="text/javascript"
		src="/mainFrame/commonResource/js/jqwidgets/jqxinput.js"></script>
	<script type="text/javascript"
		src="/mainFrame/commonResource/js/jqwidgets/jqxmenu.js"></script>
	<script type="text/javascript"
		src="/mainFrame/commonResource/js/common-header.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/showLoading/js/jquery.showLoading.js"></script>

 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>


<script src="/mainFrame/commonResource/theme/assets/js/jquery.validate.js"></script>
<script type="text/javascript"   src="/mainFrame/commonResource/js/tinymce/tinymce.min.js"  ></script>
<script src="/mainFrame/commonResource/js/SliceUpload.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/TwoLayout.js"></script>

<script type="text/javascript" src="/mainFrame/commonResource/js/jquery.qtip.min.js"></script>

<script type="text/javascript" language="javascript">
	if(localStorage.getItem("isTPT") === 'true'){
		document.getElementById('robotImg').style.width = "max-content";
	}
	document.getElementById('robotImg').addEventListener('click', function(event){
		document.getElementById('robotModal').style.width = '925px';
		document.getElementById('robotModal').parentElement.style.width = '100%';
		document.getElementById('robotImg').style.width = '0px';
		document.getElementById('allWindowSize').attributes.allwindow.value = 'false'
	})
	document.getElementById('closeModal').addEventListener('click', function(e){
		document.getElementById('robotModal').style.width = '0px'
		document.getElementById('robotModal').parentElement.style.width = '0';
		document.getElementById('robotImg').style.width = '90px';
	})
	document.getElementById('allWindowSize').addEventListener('click', function(e){
		if("true" == document.getElementById('allWindowSize').attributes.allwindow.value){
			document.getElementById('robotModal').style.width = '925px'
			document.getElementById('allWindowSize').attributes.allwindow.value = 'false'
			document.getElementById('allWindowSize').children[0].style.rotate = ''
		}else{
			document.getElementById('robotModal').style.width = '100%'
			document.getElementById('allWindowSize').attributes.allwindow.value = 'true'
			document.getElementById('allWindowSize').children[0].style.rotate = '180deg'
		}
	})
    function GetTptPath(){
        $.get("/mainFrame/signature",
            function(ret) {
                try{
                    document.getElementById("iframeId").src = ret.param
                }catch(e){}
            });
    }
    GetTptPath();

var num=0/*当前节点的数的个数*/, ee=0,/*记录迭代*/  ff=0,/*记录迭代对应的列*/	maxrow=18,/*最大的行数*/ $wrap=null/*对应的行Id*/;
var lang = getLangCode();

if(lang && lang.toLocaleLowerCase() === "en"){
	$("body").addClass("lang-en");
	asyncLoadJS("/mainFrame/commonResource/theme/assets/js/jqGrid/i18n/grid.locale-en.js");
	ELEMENT.locale(ELEMENT.lang.en);
}
function createMenuItem(node, parentRoot){
	console.log('createMenuItem',node, parentRoot);
	var itemW = lang && lang.toLocaleLowerCase() === "en" ? 230 : 160;
	maxrow = lang && lang.toLocaleLowerCase() === "en" ? 20 : 18;
	//1:获取总数据总数	
	var menuParams = nodeDataNums(node);
	//2:设置div的宽度和高度
	var w=menuParams.cols*(itemW)+25;
	var h=menuParams.rows*(28)+20; 
	if(menuParams.cols === 1){
		h += 10;
	}
	if(menuParams.cols == 0){//没有数据直接退出
		return;
	}
	let marginL = (sessionStorage.getItem('ifCreatedGuide') == 'true'&&w>800) ?-135:0;

	let childrenMenu = !IsNull(node.children) ?  
			'<div class="menu-dropdown solutions dev-bg" style="width: '+w+'px;margin-left: '+ marginL +'px; left: 0px; height: 0px; z-index: 0;">'+
				'<div class="menu-dropdown-inner module-padding dev-inner common-header-clearfix menu-dropdown-container" style="height:auto;max-height:550px;" id="'+node.id+'_dv">'+
			'</div></div>' : ''

    var $NodeItem =$('<li class="top-menu-item" has-dropdown="true" menu-type="solution">'+
			'<span class="menu-hd" code="'+node.name+'" src="'+node.url+'" id="'+node.id+'">'+getLanguage(node.name)+' </span>'
			+ childrenMenu +
			'</li>').appendTo(parentRoot);
 
    //4:根据列数建立module-wrap
    var $nodeul = $("#"+node.id +'_dv');

	if(IsNull(node.children)){
		return;
	}
	//5:将数据项依次填入
	$.each(node.children,function(i, v){
		if(node.type && node.type === 3){
			var menuItemHtml = "";
			if(v.children){
				$.each(v.children, function(i, e){
					menuItemHtml += '<div class="module-bd">'+
					'<a id="menu_'+e.id+'" class="menuitem" code="'+e.name+'" title="'+getLanguage(e.name)+'"  src="'+e.url+'" > '+getLanguage(e.name)+' </a> '+
					'</div>'
				})	
			}else{
				menuItemHtml = '<div class="module-bd">'+
				'<a id="menu_'+v.id+'" class="menuitem" code="'+v.name+'" title="'+getLanguage(v.name)+'"  src="'+v.url+'"> '+getLanguage(v.name)+' </a> '+
				'</div>'
			}
			$('<div class="menuBox"><div class="module-title" id="'+v.id+'">'+getLanguage(v.name)+''+
			'</div>'+menuItemHtml+'<div>').appendTo($nodeul);
		}else{
			//节点无子节点
			$(	'<div class="module-bd">'+
					'<a id="menu_'+v.id+'" class="menuitem" code="'+v.name+'" title="'+getLanguage(v.name)+'"  src="'+v.url+'"> '+getLanguage(v.name)+' </a> '+
				'</div>').appendTo($nodeul);	
		}	
	});
		
	//console.log("num:"+num+"rows:"+rows+"cols:"+cols);
	num=0/*当前节点的数的个数*/, ee=0,/*记录迭代*/  ff=0,/*记录迭代对应的列*/ $wrap=null/*对应的行Id*/;//初始化
	
}

$('#GlobalSearchInputTextId').keypress(function(event) {
	if (event.which === 13) {

		let route = g_RouteVue.data[g_RouteVue.data.length-1]
		if(route.url.indexOf('globalSearchPage') < 0){
			AddItem('/mainFrame/mainFrame/globalSearchPage.jsp', ''+getLanguage('y_0104'),true,);
			
		}else{
			const frame = document.getElementById('globalSearchPage');
			const frameWindow = frame.contentWindow;
			frameWindow.postMessage('search_globalSearchPageVue', '*');
		}		
		
	}
});

$('#GlobalSearchIconId').click(function() {
	let route = g_RouteVue.data[g_RouteVue.data.length-1]
	if(route.url.indexOf('globalSearchPage') < 0){
		AddItem('/mainFrame/mainFrame/globalSearchPage.jsp', ''+getLanguage('y_0104'),true,);
	}else{
		const frame = document.getElementById('globalSearchPage');
		const frameWindow = frame.contentWindow;
		frameWindow.postMessage('search_globalSearchPageVue', '*');
	}		
	
})

function createItem(node,parent){	
	if(IsNull(node.children))//无子节点
	{
		ff=parseInt((ee++)/maxrow)+1;//根据迭代次数找到对应的列
		$wrap = $("#"+parent.id+"_"+ff+"_wrap");		
		//节点无子节点
			$(	'<div class="module-bd">'+
					'<a id="menu_'+node.id+'" class="menuitem"  title="'+node.name+'"  src="'+node.url+'"> '+node.name+' </a> '+
				'</div>').appendTo($wrap);	
	}else{
	
		//节点有子节点
		ff=parseInt((ee++)/maxrow)+1;//根据迭代次数找到对应的列
		$wrap = $("#"+parent.id+"_"+ff+"_wrap");	
		$(	'<div class="module-hd" id="'+node.id+'">'+node.name+''+
				'</div>').appendTo($wrap);	
		$.each(node.children,function(i, v){		 
			if(IsNull(  v.children)){
				//节点无子节点
					$(	'<div class="module-bd">'+
							'<a id="menu_'+v.id+'" class="menuitem"  title="'+v.name+'"  src="'+v.url+'"> '+v.name+' </a> '+
						'</div>').appendTo($nodeul);	
			}else{
				//节点有子节点
				ff=parseInt((ee++)/maxrow)+1;//根据迭代次数找到对应的列
				$wrap = $("#"+parent.id+"_"+ff+"_wrap");	
				$(	'<div class="module-hd" id="'+v.id+'">'+v.name+''+
						'</div>').appendTo($wrap);
				
				$.each(v.children, function(ii,iv){
					createItem(iv,parent);	
				});	 
			}
		}); 
	}
}

function setTitle(param){ 
	// $("#content_header_title").html(param);
}

function getTitle( ){ 
    return 	$("#content_header_title").html();
}

function signOutFunction(){
	let message = getLanguage("auto_1373");
	return OpenConfirmDlg(message, function(data){
		if(typeof(data) == 'string' && data == g_cancle){
			return;
		}
		signout();
	},null);
}

function nodeDataNums(node){
	if(IsNull(node)){
     	return {
     		cols: 0,
     		rows: 0
     	};
   	}
	var res = {};
	//三级导航的算法不一样 需要特殊计算
	if(node.type === 3){
		var arr = [];
		var sum= 0;
		var cols = 1;
		var rows = maxrow
		$.each(node.children, function(i, menu) {
			var l = 0;
			if(menu.children){
				l = menu.children.length+2;
			}else{
				l = 3;
			}
			sum += l;
			// 特殊处理不够列的情况
			if(i === node.children.length-1 && sum <= maxrow && cols ===1){
				cols = 1;
				rows = sum;
			}else if(sum >= maxrow){
				cols += 1;
				sum = l;
			}
		})
		res = {
			cols: cols,
			rows: rows,
		}

	}else{
		var len = node?.children?.length;
		if(len > maxrow){
			res = {
				cols: Math.ceil(len/maxrow),
				rows: maxrow
			}
		}else{
			res = {
				cols: 1,
				rows: len
			}
		}
	}
	return res;
}
/** 
 * 格式化导航栏数据信息
 * @method formatMenuData
 * @params {array} data 导航栏的数据信息
 * @return {array} 返回值为格式化的data数据
 */
function formatMenuData(data) {
	if(!data || data.length === 0){
		return [];
	}
	var needFormat = false;
	// 判断是渲染什么类型的导航
	$.each(data, function(i, item){
		if(item.children && item.children.length > 0){	
			$.each(item.children, function(t, menu){
				if(menu.children && menu.children.length > 0){
					data[i].type = 3;
				}
			})
		}
	})
	return data;
}


//打开聊天室页面
function enterChartCerterPage(params={}){
	enterChartCerterPagefun(params);
}

//打开日志更多窗口
var logoNumDataVue = ''
function openLogNumData(){
	$("#logNum-modal").removeClass("logNum-modal-close")
	if(logoNumDataVue){
		logoNumDataVue.$children[0].visibleOpen = true
	}else{
		logoNumDataVue = new Vue({
			el:"#logNum-modal",
			data: function() {
				return {
					
				}
			},
		})
	}
}

var ifCreatedGuide = false;

// 打开右侧新手引导
function changeIfCreatedGuide () {
	if(!sessionStorage.getItem('ifCreatedGuide') || sessionStorage.getItem('ifCreatedGuide') == 'false') {
		sessionStorage.setItem('ifCreatedGuide','true')
	}else {
		sessionStorage.setItem('ifCreatedGuide','false')
	}
	window.location.reload(true)
}
function changeDrawerVisible(value){
	// if(!sessionStorage.getItem('ifCreatedGuide') || sessionStorage.getItem('ifCreatedGuide') == 'false') {
	if(sessionStorage.getItem('ifCreatedGuide') == 'true') {
		// sessionStorage.setItem('ifCreatedGuide','true')
		$("#guide-right").removeClass("guide-right-close")
		$("#guide-right").addClass("guide-right-open")
		$("#modal-container").removeClass("wrapper-guide-close")
		$("#modal-container").addClass("wrapper-guide-open")
		
	}else {
		$("#guide-right").removeClass("guide-right-open")
		$("#guide-right").addClass("guide-right-close")
		$("#modal-container").removeClass("wrapper-guide-open")
		$("#modal-container").addClass("wrapper-guide-close")
	}
	const vmDrawer = new Vue({
		el:"#guide-right",
		data: function() {
			return {
				data:1,
				tour:{},
				centerDialogVisible: false,
				showClose: false
			}
		},
		created() {
			$("#trainWeb_dv").css({"left": "-300px"})
			let domNode = document.getElementById('modal-container')

			this.tour = new Shepherd.Tour({
				defaultStepOptions: {     
					cancelIcon: {       
						enabled: true     
					},
					scrollTo: { behavior: 'smooth', block: 'center' },
					popperOptions: { modifiers: [{ name: 'offset', options: { offset: [26, 20] } }] } ,
				},
				useModalOverlay:true,
				classes: 'shadow-md bg-purple-dark', 
				modalContainer: domNode,
				stepsContainer: domNode,
				tourName:'main'
				
			})
		},
		methods:{
			quitGuide(){
				let _this = this
				OpenConfirmDlg(getLanguage('z_0963'),() => {
					_this.reloadGuide()
				}); 
			},
			reloadGuide() {
				this.centerDialogVisible = false
				sessionStorage.setItem('ifCreatedGuide','false')
				window.location.reload(true)
			},
		}
	});
	
}

//获取右上角日志数据
function initLogoDataNum(type){

	if(type  == 'update_header'){
		var myFrame = document.getElementById('workCenter');
		var iframeWindow = myFrame.contentWindow;
		iframeWindow?.homeVue?.queryWorkWaitingData()

	}
	PostRequest("/mainFrame/trainWeb/getMessageCount",   function(object){
		if(object.result !== 'Failed'){
			let num = 0
			num = object.allUpcoming +object.dayUpcoming +object.weekUpcoming +object.monthUpcoming 
			let dom = $("#logoNumData")
			dom.show();
			if(dom[0]){
				dom[0].innerHTML = num
			}
			let dayUp = $("#dayUpcoming")
			if(dayUp[0]){
				dayUp[0].innerHTML = object.dayUpcoming;
				dayUp[0].title = object.dayUpcoming;
			}

			let weekUp = $("#weekUpcoming")
			if(weekUp[0]){
				weekUp[0].innerHTML = object.weekUpcoming;
				weekUp[0].title = object.weekUpcoming;
			}
			
		}
	},null,false);
}

var position;
var isGuiding = false //是否正在进行帮助引导
var getLogoId = ''

$(function(){

	var p_token = GetRequest()["token"];
	var p_courseId = GetRequest()["courseId"];

	if(p_token){

		sAdd('token',p_token)
		if(p_courseId){
			$('.ali-common-header').attr('style','display: none')
			$('#footer-tools').attr('style','display: none')
			$('.content-header').attr('style','display: none')
			$("#modal-container").removeClass("wrapper")
			let param ={
				token:p_token,
				id:p_courseId
			}
			PostRequest("/mainFrame/trainWeb/Course/autoAddMember",function(res){
				console.log('res',res);
				if(res.result === 'success' && res.param){
					AddItem("trainWeb/course/CourseDetail.jsp?id=" + p_courseId + "&memid=" + res.param + "&back=course/mycourse",);
				}else if(res.result === 'Failed'){
					OpenMsgDlg(res.param);
				}
			},param,true);
		}
	}
	if(!IsNull(p_courseId)){
      sessionStorage.setItem("hsgySingle_pass","1");
	}

	if(getLogoId){
		clearInterval(getLogoId)
	}

	initLogoDataNum()
	HeartFunc()
	getLogoId = setInterval(()=>{
		initLogoDataNum()
	}, 1000*60)
	$("#logoNumDataMain_child").hide()
	$("#logoNumDataMain").click(function(e){
		initLogoDataNum()
		if($("#logoNumDataMain_child")[0].style.display == 'block'){
			$("#logoNumDataMain_child").hide()
		}else{
			$("#logoNumDataMain_child").show()
		}
		e.stopPropagation()
	})
	window.addEventListener('click', function(){
		$("#logoNumDataMain_child").hide()
	})
	$("#showMoreLogoNumData").click(function(){
		openLogNumData()
	})

	$('#dogAuthTip').mousemove(function () {
		$('.activity_dogAuthTip').show()
	}).mouseleave(function () {
		$('.activity_dogAuthTip').hide()
	})

	window.addEventListener('message',function(e){// 监听是否正在进行帮助引导
		
		isGuiding = e.data.msg.isGuiding
	})

	if(sessionStorage.getItem('ifCreatedGuide') == 'true') {
		changeDrawerVisible()
	}
	// document.addEventListener('event',handle)
    $("#time").css({	 
		"width": "150px",
        "height": "57px",
        "text-align":"center",
        "position": "absolute",
        "z-index": "100",
        "left": "8px",
        "top": "53px",
        "border": "1px solid black",
         "background-color": "#fff",
         "border": "0",
         "box-shadow": "rgba(0,0,0,0.3) 0 0 6px, rgba(0,0,0,0.15) 0 1px 6px",
         "font-family": "'Google Sans',sans-serif",
          "margin": "8px",
          "padding": "16px",
          "font-weight": "bolder",
          "font-size": "larger",
          //"line-height": "27px",
          "cursor": "move",
          "opacity":"0.8"
     })
  	$("#time").draggable();
	//无参数
	//PostRequest("getLeftMenu1", {}, function(data){
		//console.log( (data));
	//});


	checkVersion(function (res) {
			let text = res.languageType =='CN'? getLanguage('y_0066') : 'English'
			$('#currentLanguage').text(text);


			let sinopec_signal  = res.sinopec_single_signal;//海南单点登录标志
			let sinopec_empty_accout  = res.sinopec_signal_empty_accout;//海南单点登录账户是否存在标志
			let sinopec_accoutcode  = res.sinopec_signal_accoutcode;//海南单点登录账户编号标志
			if(sinopec_signal && (IsNull(sGet("token")) || sessionStorage.getItem('sinopec_accoutcode') !== sinopec_accoutcode) ){
				if(sinopec_empty_accout){
					location.href = "/mainFrame/sinopec/no_access.jsp";
				}else{
					//如果有code则调用接口换取token
					$.get('/mainFrame/accessSinOpecToken', {
						"ecode":sinopec_accoutcode
					}).then((res) => {
						if(res.result !== 'error'){
							if(res.result === 'hasMore'){//拥有多个应用账号
								//回到首页弹出对用户对话框列表
								location.href="/mainFrame/login";
							}else{
								let data =res;
								//请求结束获取到数据
								if(data.result === "error" || data["error"] != null){
									sRemove("token");
									window.location.href="/mainFrame/SSO/GLO/Redirect"
									return;
								}
								if(!data instanceof Object){
									return
								}
								sessionStorage.setItem('sinopec_accoutcode',sinopec_accoutcode); 

								sAdd("token", data["token"]);
								
								sAdd("ucode", data["ucode"]);

								sAdd("needMark", data["needMark"]);

								sAdd("UserName", data["UserName"]);
								
								sAdd("_employeename", data["UserName"]);

								sAdd("UserId", data["UserId"]);
								
								sAdd("_employeenameid", data["UserId"]);

								sAdd("_depmarent", data["_Department"]);

								sAdd("_Department", data["_Department"]);

								sAdd("_Quarters", data["_Quarters"]);

								sAdd("_Email", data["_Email"]);

								initFunction();
							}

						}else{
							location.href = "/mainFrame/sinopec/no_access.jsp";
						}
					})
				}

			}else{
				initFunction();
			}
		})	



	// 处理登陆人员身份
	if(localStorage.getItem('inStudent') == 'true') {
		changeToStudentPortal()
	}

})

function initFunction(){
	initrule();
	getLogoDetails();

	getChatServerUrl(function(){
	 authorityContorlPage();
	});


	PostRequest("getLeftMenu",   function(data){
		console.error('getLeftMenu',data);
		// 格式化导航数据。二级导航/三级导航展示数据不一样
		var menuData = formatMenuData(data);
		$.each(menuData, function(i,v){ 
			createMenuItem(v, $("#J_common_header_menu"));
		}); 
		bindHeadMenuMouseEvent();//重新绑定菜单鼠标事件		
		$(".menuitem").click(function(){
			if(isGuiding) {
				alert(getLanguage('z_0964'))
				return
			}
			//隐藏点击项所在的div区域
			var c=$(this).parent().parent().parent().parent().parent('li');
			var a=c.find(".menu-dropdown");
			a.removeClass("animate").css({height:0,zIndex:999});

			c.data("showing",!1);
			var src= $(this).attr("src");//$(this)一个js对象，this一个html对象
			
			debugger
			var menuId = $(this).attr("id")
			if(menuId == 'menu_desktopAssistant'){
				PostRequest("authorityWeb/openDesktopAssistant", function(res){
					if(res.result == 'Failed' && res.param){
						OpenMsgDlg(res.param)
						return
					}
				});
			}
			if(!IsNull(src)&&src !="undefined" ){
				
				let newUrl = src+'&&id='+localStorage.getItem('UserId')+'&&name='+localStorage.getItem('UserName')
				if(url = menuId == 'menu_taskManagement' || menuId == 'menu_operationNav'){
					window.open(newUrl)
				}else{
					AddItem($(this).attr("src"), $(this).attr("title"),true,{code:$(this).attr("code")},'',$(this).attr("src").indexOf("trainPractice")!=-1);
					setTitle($(this).attr("title"));
				}
				

			}
		});
	} );
	removeCourseTaskPageTimmer();//定时清除无效的课程任务iframe

	var userName= sGet("UserName");
	$(".UserNameTop").html(userName);
	$(".QuartersTop").html(sGet("_Quarters")== null ? "":sGet("_Quarters"));
	$(".EmailTop").html(sGet("_Email")== null ? "":sGet("_Email"));
	$("#UserNameSide").html(userName);
}


function authorityContorlPage(){
	if(hasRight("_Data_Center")){
		$("#dataCenterPage").show();
	}else{
		$("#dataCenterPage").hide();
	}

	if(hasRight("_Web_Chat") &&  sGet("activeOpenfireServer") === "true"){

		$("#chatCenterPage").show();
	}else{
		$("#chatCenterPage").hide();
	}

	if(hasRight("2000PersonalCenter")){

		$("#personalCenMenue").show();
	}else{
		$("#personalCenMenue").hide();
	}

	
}


function getLogoDetails(){

	var logoDetails=sGet("logoDetails");
	if(IsNull(logoDetails)){
		PostRequest("CommonResource/GetCompanyDetails",   function(data){
			if(data.logoName){
				$("#logoName").html(data.logoName);
				sAdd("logoDetails",data.logoName);
			}
		});
	}else{
		$("#logoName").html(logoDetails);	
	}
}




var lastTime = new Date().getTime();
var currentTime = new Date().getTime();
var timeOut = 4 * 60 * 60 * 1000; //设置超时时间： 15分

function toLoginPage(){
    currentTime = new Date().getTime(); //更新当前时间
    if(currentTime - lastTime > timeOut){ //判断是否超时
		window.close();//关闭当前页
		sRemove("token");
        window.parent.location.replace("login");//刷新父级页面;
    }
}

var loadingMager = new LoadingMager();
setInterval(function() {
	loadingMager.execute();
}, 100)

var errorFlag = false;
var trialTime = 7200//试用2h

var heartIntervalId =setInterval(HeartFunc, 10*1000)

function HeartFunc(params) {
	PostRequest("/mainFrame/heart",   function(data){
		console.log("检测狗权限", data)
		$('#dogAuthTip').hide()
		if(data["result"] != 'success'){
			//狗失败 
			if(data.param == 'dog_auth_failed'){
				
				if(!errorFlag){
					OpenMsgDlg(''+getLanguage('z_1128'),function (params) {
					
					},{autoClose:true,seconds:3})
					setTimeout(() => {
						location.href="/mainFrame/login?signout=1";
						sRemove("token");
					}, 30000);
				}
				errorFlag = true			
				return;
			}
			else{
				const authObj = data.param
				if(Object.keys(authObj).length > 0){
					$('#dogAuthTip').show()

					let bHasAuth = authObj.bHasAuth ==1 ? getLanguage('auto_676') : getLanguage('auto_677')
					$('#hasAuth').text(bHasAuth)
					if(authObj.bHasAuth != 1){
						$('#trailTime_item').show()
						trialTime = trialTime -10
						let showTime2 = trialTime >0 ? formatSeconds(trialTime,false) : '00:00:00'
						$('#trailTime').text(showTime2)
						if(trialTime==0){
							OpenMsgDlg(''+getLanguage('y_0237'),function (params) {
								location.href="/mainFrame/login?signout=1";
							},{autoClose:true,seconds:3})
						}
					}else{
						trialTime = 7200;
						$('#trailTime_item').hide()
					}
				}
				return;

			}
			sRemove("token");
			var logOutUrl= sessionStorage.getItem("logOutUrl");
			if(!IsNull(logOutUrl)){
				
				sessionStorage.removeItem("logOutUrl");
				//调用saas登出接口
				PostRequest("/mainFrame/Organize/saasLogout",   function(data){
					sessionStorage.removeItem("saastoken");

					OpenMsgDlg(getLanguage('z_0965'),function (params) {
						location.href=logOutUrl;

					},{autoClose:true,seconds:3})

				},{"stoken" : sessionStorage.getItem("saastoken")});

			}else{
				OpenMsgDlg(getLanguage('z_0965'),function (params) {
					location.href="/mainFrame/login?signout=1";

				},{autoClose:true,seconds:3})
			}
			
		}else{
			
			const authObj = data.param
			if(Object.keys(authObj).length > 0){
				$('#dogAuthTip').show()

				let bHasAuth = authObj.bHasAuth ==1 ? getLanguage('auto_676') : getLanguage('auto_677')
				// let bHasTime = authObj.bHasTime ==1 ? getLanguage('auto_676') : getLanguage('auto_677')
				$('#hasAuth').text(bHasAuth)
				// $('#hasTimeAuth').text(bHasTime)

				if(authObj.bHasAuth != 1){
					$('#trailTime_item').show()
					trialTime = trialTime -10
					let showTime2 = trialTime >0 ? formatSeconds(trialTime,false) : '00:00:00'
					$('#trailTime').text(showTime2)
					if(trialTime==0){
						OpenMsgDlg(''+getLanguage('y_0237'),function (params) {
							location.href="/mainFrame/login?signout=1";
						},{autoClose:true,seconds:3})
					}
				}else{
					trialTime = 7200;
					$('#trailTime_item').hide()
				}
				// let showTime = ''
				// let lLeftTime = authObj?.lLeftTime
				
				// if(lLeftTime >= 0){
				// 	showTime = lLeftTime==0 ? formatSeconds(trialTime,false): formatSeconds(lLeftTime,false)
				// 	if(lLeftTime == 0){
				// 		OpenMsgDlg(''+getLanguage('y_0236'),function (params) {
				// 		},{autoClose:true,seconds:3})
				// 	}
				// 	$('#authTime').text(showTime)
				// }else{
				// 	$('#authTime').text('00:00:00')
				// 	$('#trailTime_item').show()
				// 	trialTime = trialTime -10
				// 	let showTime2 = trialTime >0 ? formatSeconds(trialTime,false) : '00:00:00'
				// 	$('#trailTime').text(showTime2)
				// 	if(trialTime==0){
				// 		OpenMsgDlg(''+getLanguage('y_0237'),function (params) {
				// 			location.href="/mainFrame/login?signout=1";
				// 		},{autoClose:true,seconds:3})
				// 	}
				//
				// }
			}
			
			if(data["param"] === "sinopec_auth_failed" ){//海南单点登录状态失效判断
				sRemove("token");
				window.location.href="/mainFrame/SSO/GLO/Redirect"
			}
			

		}
	},null,false);
}

// var headtInternetDog = setInterval(InterDogFunc, 10*1000)
// function InterDogFunc() {
// 	PostRequest("http://127.0.0.1:12581/heartInternetDog", function(){}, null, false);
// }
//
// InterDogFunc()


/*let isReloading = false;
window.addEventListener('keydown', function (e) {
	if ((e.key === 'F5') ||
			(e.key.toLowerCase() === 'r' && (e.ctrlKey || e.metaKey))) {
		isReloading = true;
	}
});
window.addEventListener('beforeunload', function (e) {
	if (!isReloading) {
		e.preventDefault();
		e.returnValue = "aaa";
		return "aaa";
	}
});*/



$(function(){
	var footerTools =null
	var backClick =null
	var p_token = GetRequest()["token"];
	var p_courseId = GetRequest()["courseId"];

	if(!IsNull(p_courseId)){
      sessionStorage.setItem("hsgySingle_pass","1");
	}
	if(!IsNull(sGet('_avator'))){
		$('#user_avator').hide()
		$('#user_avator_big').hide()
		let url = window.location.origin+'/mainFrame/CommonResource/downTrainHeadFile?imgUrl='+sGet('_avator')
		$('#user_avator_img').attr('src',url)
		$('#user_avator_big_img').attr('src',url)
		$('#user_avator_img').show()
		$('#user_avator_big_img').show()
	}else{
		$('#user_avator').show()
		$('#user_avator_big').show()
		$('#user_avator_img').hide()
		$('#user_avator_big_img').hide()
	}

	if( localStorage.getItem('useOneAuth')=="true" ){
		$('#changeToStudent').hide()
	}else{
		$('#changeToStudent').show()
	}

	// 监听学员端的登出操作
	window.addEventListener('message', handleMessage);

	function handleMessage(event) {
		if(event.data == 'user_logout'){
			signout()
		}
	}

	var p_memberId = null;

	if(p_token && p_courseId){
		$('.ali-common-header').attr('style','display: none')
		$('#footer-tools').attr('style','display: none')
		$('.content-header').attr('style','display: none')
		$("#modal-container").removeClass("wrapper")
		sAdd('token',p_token)
		let param ={
			token:p_token,
			id:p_courseId
		}
		PostRequest("/mainFrame/trainWeb/Course/autoAddMember",function(res){
			console.log('res',res);
			if(res.result === 'success' && res.param){
				AddItem("trainWeb/course/CourseDetail.jsp?id=" + p_courseId + "&memid=" + res.param + "&back=course/mycourse",);
			}else if(res.result === 'Failed'){
				OpenMsgDlg(res.param);
			}
		},param,true);
		return
	}

	

	$(document).ready(function () {	
		
	
		$('#languageSelect').hover(
			function() {
				$('.language_menu').css('display','block');
			},
			function() {
				$('.language_menu').css('display','none');

			}
		);

		if(sessionStorage.getItem('SaaS') =='TranList'){
			AddItem("remoteLoginWeb/TranList.jsp",''+getLanguage('2000_1'),true);
			sessionStorage.removeItem('SaaS')
			return
		}
		

		if (window.history && window.history.pushState) {
			
            $(window).on('popstate', function () {
				if(localStorage.getItem('inStudent') !== 'true'){
					history.pushState(null, null, document.URL);
				
					let list = JSON.parse(window.sessionStorage.getItem('historyUrl'))
					if(list && list.length){
						list = list.slice(0,list.length-1)
						let len = list.length-1
						let backUrl = list[len].url
						let backName =list[len].title
						let backParam =list[len].param

						AddItem(backUrl, backName, true,backParam);
						setTitle(backName);

						window.sessionStorage.setItem('historyUrl',JSON.stringify(list))
					}
				}

            });
		}
		
		
    });
    
	clearRoute();
    var g_routeVueMount = false;
	g_RouteVue = new Vue({
		el : '#indexPage',
		data(){  
			return	{
				"data":g_Route,
				flag: new Date().getTime(),
				extendInfo: {},
				ifIndex:true,
				updateBreadCrumb:false,
				subtitle:getLanguage("0000_8"),//标题
			};
		},
		watch: {
			data: {
				handler(newVal,oldVal){ 
					g_Route = this.data;
					let len = this.data.length
					let urlList=['/mainFrame/workCenter']

					if(len<=1 || this.data[1] && urlList.indexOf(this.data[len -1].url) >= 0 ){
						this.ifIndex= true;
						this.subtitle=getLanguage("0000_8");
						// $('#workCenter').attr('height',(getContentHeight()+45 ) + "px")
				
					}else{
						this.ifIndex=false;
						let currentPage = this.data[len -1]
						let pageTitle = (currentPage.param && currentPage.param?.code )? getLanguage(currentPage.param.code) : currentPage.title
						this.subtitle= pageTitle;
					}


					if(g_routeVueMount && this.extendInfo && !$.isEmptyObject(this.extendInfo)){
						this.extendInfo = {};
					}
					g_routeVueMount= true;

					window.sessionStorage.setItem("mainFrame"+this.flag, JSON.stringify(newVal))

					if(newVal[1] && newVal[1]?.url?.indexOf('globalSearchPage') < 0 && window.sessionStorage.getItem('globalSearchObj')) {
						window.sessionStorage.removeItem('globalSearchObj')
					}

					let historyList = [{title: getLanguage('0000_9'),url: "/mainFrame/workCenter",clear:true,param:{code:'0000_9'}}]
					historyList = window.sessionStorage.getItem('historyUrl') ?JSON.parse(window.sessionStorage.getItem('historyUrl'))  :historyList
					
					$(window).on('popstate', function () {
						backClick = true
					})
						backClick = false
					if(this.data[len-1].title !==historyList[historyList.length-1].title && !backClick){
						
						historyList.push({
							title:this.data[len-1].title,
							url:this.data[len-1].url,
							param:this.data[len-1].param,
						})
						window.sessionStorage.setItem('historyUrl',JSON.stringify(historyList))
												
					}
					
					
				},
				deep: true
			}
		},
		created() {
			// AddItem("/mainFrame/workCenter", getLanguage("0000_8"), true,{code:'0000_8'});
			
		},
		mounted() {
			
			if(GetRequest().flag){
				this.flag = GetRequest().flag;
				var sessionRoute = window.sessionStorage.getItem("mainFrame"+GetRequest().flag);
				var extendInfo = window.sessionStorage.getItem("extendInfo"+GetRequest().flag);
				if(sessionRoute){
					g_Route = JSON.parse(sessionRoute);
					console.error('g_Route===>',g_Route);

					if(g_Route.length > 0){
						var showPageRoute = g_Route[g_Route.length -1];
						this.data = [];
						this.data = g_Route;
						this.extendInfo = extendInfo ? JSON.parse(extendInfo): {};
						AddItem(showPageRoute.url, showPageRoute.title, true, showPageRoute.param);
						setTitle(showPageRoute.title);
					}else{
						showWorkCenter();
					}
				}else{
					showWorkCenter();
				}
			}else{
				let url =  "?flag="+this.flag 
				window.history.pushState(null, null, url);
				showWorkCenter();
			}
			sessionStorage.setItem('timeFlag',this.flag)
		},
		methods : {
			getbreadcrumbName(page){
				let _title = page?.param?.code ? getLanguage(page.param.code) : page.title
				return _title
				
			},
			gotoroute: function(e) {
				if(isGuiding) {
					alert(getLanguage('z_0966'))
					return
				}
				 var _this = this;
				 var url = $(e.target).attr("param");
				 var index = parseInt( $(e.target).attr("index"));
				if(!IsNull(url)){ 	
					if(url =='/mainFrame/workCenter'){
						window.history.go(-0)
					}	
					var glength=g_Route.length;//存储临时长度
					let routeItem = g_Route.find(v=>v.url == url)
					parent.AddItem(url,$(e.target).attr("title") ,false, routeItem?.param || '',  function(flag) {
						if(flag){
							g_Route.splice(index, glength - index);
							_this.data = [];
							_this.data = g_Route;
						}
					})
			 	}
			},
			//添加当前界面的附加信息
			addExtendInfo(url, info) {
				var newExtendInfo = {};
				newExtendInfo[url] = info;
				
				window.sessionStorage.setItem("extendInfo"+GetRequest().flag, JSON.stringify(newExtendInfo));
				this.extendInfo = Object.assign({}, newExtendInfo);
			}
		},

	});
	
	$('#swtichChinese').click(function() {
		if(sGet('languageType') !== 'CN'){
			sAdd('languageType','CN');
			setCookie("local","CN");

			checkVersion(()=>{
				location.reload()
				g_RouteVue.updateBreadCrumb = true
				// sessionStorage.removeItem('mainFrame'+g_RouteVue.flag)

			})
			
		}
	})

	$('#swtichEnglish').click(function() {
		if(sGet('languageType') !== 'EN'){
			sAdd('languageType','EN');
			setCookie("local","EN");
			checkVersion(()=>{
				location.reload()
				g_RouteVue.updateBreadCrumb = true
				// sessionStorage.removeItem('mainFrame'+g_RouteVue.flag)

			})

		}
	})

	var obj=$(".profile");
	var url="/mainFrame/profile";
	contentWrapperChange(url,obj)
	
	// showWorkCenter();
	
	$('#menudg').hover(function(){
		$(this).addClass('hovermenu');
		$('#menudg').css('background','rgb(89 119 211)');
	},function(){//鼠标离开移除样式
		$(this).removeClass('hovermenu');
		$('#menudg').css('background','#2A54D1');
	});
	initIdle();
})	
	
	function dragAction(obj) {
     obj.on("mousedown", start);
            function start(event) {
                console.log(event.button);
                if (event.button == 0) { //判断是否点击鼠标左键  
                    /*  
                     * clientX和clientY代表鼠标当前的横纵坐标  
                     * offset()该方法返回的对象包含两个整型属性：top 和 left，以像素计。此方法只对可见元素有效。  
                     * bind()绑定事件，同样unbind解绑定，此效果的实现最后必须要解绑定，否则鼠标松开后拖拽效果依然存在  
                     * getX获取当前鼠标横坐标和对象离屏幕左侧距离之差（也就是left）值，  
                     * getY和getX同样道理，这两个差值就是鼠标相对于对象的定位，因为拖拽后鼠标和拖拽对象的相对位置是不变的  
                     */
                    gapX = event.clientX - obj.offset().left;
                    gapY = event.clientY - obj.offset().top;
                    //movemove事件必须绑定到$(document)上，鼠标移动是在整个屏幕上的  
                    $(document).bind("mousemove", move);
                    //此处的$(document)可以改为obj  
                    $(document).bind("mouseup", stop);
 
                }
                return false; //阻止默认事件或冒泡  
            }
 
            function move(event) {
				obj.attr("class","");
                obj.css({
                    "left": (event.clientX - gapX) + "px",
					"top": (event.clientY - gapY) + "px",					 
                });
                return false; //阻止默认事件或冒泡  
            }
 
            function stop() {
                //解绑定，这一步很必要，前面有解释  
                $(document).unbind("mousemove", move);
                $(document).unbind("mouseup", stop);
				OpenWebchatDlg({},null);
            }
		}
		
	function contentWrapperChange(url,jsObject)
	{
			jsObject.click(function(){
	    	var profileHref=url;
	    	var $newiframe=   $('<iframe class="contentframe"  style="margin-top:0px;padding:0px" scrolling="auto" width="100%" height="100%" frameborder="0" src="' + profileHref + '"> </iframe>');
	    	$newiframe.appendTo("#workcenter");
	    	
		console.log('contentWrapperChange1111111',obj)
	    	
	    	$(".contentframe").hide();
	    	$newiframe.show();
	        $(".contentframe").each(function (index, value) {
	          $(value).attr("height", (getContentHeight() ) + "px");
	        });
	    });
	};

	function showWorkCenter(){
		AddItem("/mainFrame/workCenter", getLanguage("0000_8"), true,{code:'0000_8'});
	    setTitle($("#workCenterMenue").attr("title"));
	}

	$("#workCenterMenue").click(function(){
		if(isGuiding) {
			showMessagerDim(getLanguage('0000_msg'),getLanguage('z_0966'))
			alert(getLanguage('z_0966'))
			return
		}
		//window.history.go(-0)
		showWorkCenter();
	})

	$("#personalCenMenue").click(function(){
		AddItem("mainFrame/personalCenter.jsp", getLanguage("z_0506"), true);
		setTitle(getLanguage("z_0506"));

		window.history.go(-0)
	})

	$("#editPassWord").click(function(){

		openEditPswDlg()
	})

	$("#changeToStudent").click(function(){
		changeToStudentPortal()
	})
	function changeToStudentPortal(){
		localStorage.setItem('inStudent','true')
		if(!IsNull(sessionStorage.getItem('student_lastPathname'))){
			let url = '/mainFrame/trainPractice/index.html#'+sessionStorage.getItem('student_lastPathname')
			window.location.href = url
		}else{
			window.location.href = '/mainFrame/trainPractice/index.html#/student'
		}
	}
	function  showMessagerDim(title,msg){
	      /* event.preventDefault();
	      event.stopPropagation(); */ 
	      return $.growl.notice({
	        title: title,
	        message: msg
	  });
	 }
	 


	// 实例化底部状态栏
	footerTools = new Vue({
		el: "#footer-tools",
		data: function() {
			return {
				upcomingNum: 0,
				isfinished:false,
			}
		},
		watch: {
			isfinished: {
				handler(newVal){ 
					if(!newVal){
						this.$notify({
							title:getLanguage('0000_msg'),
							message:getLanguage('z_0967'),
							type:'success'
						})
					}
				},
				deep: true
			}
		},
		methods: {
			minShowMultiAdd(){
				$('#openOnlyDepInner').css('visibility','visible')
			},
			notifyWorkUpcoming(num, flag) {
				if(flag){
					this.upcomingNum = num;
				}else if(this.upcomingNum <= num){
					this.upcomingNum = num;
				}
			},
			clearSort: function() {
				window.localStorage.removeItem("home_upcoming-name");
				window.localStorage.removeItem("home_upcoming-sort");
				this.toUpcoming();
				if( $("#mainFrame_workCenter")){
					var reshSrc = $("#mainFrame_workCenter")[0].src;
       				var iframe1=$("#mainFrame_workCenter");   
		   			$("#mainFrame_workCenter").attr('src', reshSrc) 
				}
				
			},
			dbDown:function(){
				downloadfileFunc("/mainFrame/CommonResource/downloadDateBaseFile?path");
			},
			toUpcoming: function() {
				clearRoute();
				AddItem("/mainFrame/workCenter", getLanguage("0000_8"), true,{code:'0000_8'});
			},
		},
		
	})
	
	var originHeight = $(window).height();
	
	// 递归查询获取table的iframe，调用函数进行格式化
	function setIframeResizeFunc(dom) {
		var domList = $("iframe");
		if(dom){
			domList = dom.find("iframe");
		};
		var showingIframe = [];
		// 寻找显示的iframe
		if(domList.length > 0){
			domList.each(function() {
				if($(this).css("display") !== "none"){
					showingIframe.push(this);
				}
			})
		}
		// 判断table元素
		if(showingIframe.length > 0){
			for(var i=0;i<showingIframe.length;i++){
				var tabelArr = $(showingIframe[i]).contents().find("table[id]");
				// 递归查找可进行格式化的iframe；
				setIframeResizeFunc($(showingIframe[i]).contents());
				if(showingIframe[i].contentWindow.iframeResizeLoad){
					showingIframe[i].contentWindow.iframeResizeLoad();
				}
				// 寻找该元素下的table元素进行格式化
				/* for(var t= 0; t < tabelArr.length; t++){
					var id = $(tabelArr[t]).attr("id");
					if($('#'+id).jqGrid){
						if(showingIframe[i].contentWindow.iframeResizeLoad){
							showingIframe[i].contentWindow.iframeResizeLoad();
						}
					}
				} */
			}
		} 
	}
	// 统一监听resize事件，调用子iframe的iframeResizeLoad事件进行浏览器窗口大小变更处理
	window.onresize = function() {
		// $("iframe[]")
		var showingIframe = [];
		var h = $(window).height();
		var domList = $("iframe.contentframe");
		if(h !== originHeight){
			// (getContentHeight()) + "px"
			var innerH = (getContentHeight()) + "px";
			domList.css("height", innerH);
			originHeight = h;
			setIframeResizeFunc();
		}
	}
	window.onbeforeunload = function() {
		var showRoute = g_Route[g_Route.length-1];
		var urlArr = showRoute.url.split("?");
		//第一步：判断是否是课程详情
		if(urlArr[0] === "trainWeb/course/taskDetail.jsp"){
			var params = urlArr[1] ? GetRequest("?"+urlArr[1]) : {};
			// 第二步： 查一下是什么任务类型
			if(params.tasktype && params.tasktype === "examinationtask"){
				g_Route.pop();
				var newg_route = g_Route;
				g_RouteVue.data = [];
				g_RouteVue.data = newg_route;
			}
		}			
	}
	window.removeEventListener("keydown", refreshKeyDown)
	window.addEventListener("keydown", refreshKeyDown, false)
	//空闲检测 三小时空闲检测 
	var idleTime=0;
	function initIdle(){
		try {
			$(document).ready(function () { 
				//Increment the idle time counter every	minute. 
				var idleInterl = setInterval(checkUserOperation, 60000); 
				// 1 minute //Zero the idle timer on mouse movement.
				 $(this).mousemove(function (e) { idleTime = 0; }); 
				 $(this).keypress(function (e) { idleTime = 0; }); 
			});

		} catch (error) {
			console.error("[IdleDetector] Error: %s", error.message);
		}
	}
	function checkUserOperation(){
		idleTime=idleTime+1;
		if(idleTime>360){
			signout();
		}
	}

	function signout(){
		PostRequest("/mainFrame/signOut",   function(data){
			
					clearInterval(heartIntervalId);
					// clearInterval(headtInternetDog)
					sRemove("token");
					//学员端菜单缓存 
					sessionStorage.removeItem('student_lastPathname')		
					sessionStorage.removeItem('currentMenuKey')		
					
					if(data.single_sinopec_signal){
						window.location.href="/mainFrame/SSO/GLO/Redirect";
						return
					}
					if(data.single_signal&&data.single_url&&data.single_signal==0){
						//注销返回单点登录主页
						//window.location.href=data.single_url+"/inter-api/auth/v1/oauth2/authorize";
						//window.location.href=data.single_url;
						//返回登录界面
						var logOutUrl= sessionStorage.getItem("logOutUrl");

						if(!IsNull(logOutUrl)){
						    sessionStorage.removeItem("logOutUrl");

							window.open(logOutUrl,'_self');
						}else{
							window.location.href="/mainFrame/login?signout=1";
						}


						return
					}
					var logOutUrl= sessionStorage.getItem("logOutUrl");

					if(!IsNull(logOutUrl)){
						sessionStorage.removeItem("logOutUrl");

						//调用saas登出接口
						PostRequest("/mainFrame/Organize/saasLogout",   function(data){
							sessionStorage.removeItem("saastoken");
							window.open(logOutUrl,"_self");
						},{"stoken" : sessionStorage.getItem("saastoken")});

						
					}else{
						window.location.href="/mainFrame/login?signout=1";
					}
				});
	}
	/**
	 * 删除URL中指定search参数,会将参数值一起删除
	 * @param {string} url 地址字符串
	 * @param {array} aParam 要删除的参数key数组，如['name','age']
	 * @return {string} 返回新URL字符串
	 */
	function ridUrlParam(url,aParam){
		aParam.forEach(item => {
		const fromindex = url.indexOf(`${item}=`) //必须加=号，避免参数值中包含item字符串
		if (fromindex !== -1) {
			// 通过url特殊符号，计算出=号后面的的字符数，用于生成replace正则
			const startIndex = url.indexOf('=', fromindex)
			const endIndex = url.indexOf('&', fromindex)
			const hashIndex = url.indexOf('#', fromindex)
			
			let reg;
			if (endIndex !== -1) { // 后面还有search参数的情况
			const num = endIndex - startIndex
			reg = new RegExp(`${item}=.{${num}}`)
			url = url.replace(reg, '')
			} else if (hashIndex !== -1) { // 有hash参数的情况
			const num = hashIndex - startIndex - 1
			reg = new RegExp(`&?${item}=.{${num}}`)
			url = url.replace(reg, '')
			} else { // search参数在最后或只有一个参数的情况
			reg = new RegExp(`&?${item}=.+`)
			url = url.replace(reg, '')
			}
		}
		});
		const noSearchParam = url.indexOf('=') 
		if( noSearchParam === -1 ){
		url = url.replace(/\?/, '') // 如果已经没有参数，删除？号
		}
		return url    
	}
</script>
<form></form>
</body>
</html>
