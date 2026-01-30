<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="auto_2128"/></title>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />  
<link rel="stylesheet" href="../css/global.css" />
<link rel="stylesheet" href="../css/train_mini.css" />
<style>
	.statusDesc{
		top: 50%;
	    transform: translateY(-50%);
	}
	.statusDesc>span{
		font-weight: 600;
	}
	.statusDesc .status_0, .statusDesc .status_4{
		color: #b3b3b3;
	}
	.statusDesc .status_1{
		color:#71C2D6;
	}
	.statusDesc .status_2{
		color: #bfb738;
	}
	.statusDesc .status_needsign{
		color: #bf3843;
	}
	.statusDesc .status_3{
		color:#00ca81;
	}
	.button-close{
		opacity: 0.5;
	}
	.lang-en .box-container .task_item{
		margin-right: 80px !important;
	}
	.red{
		display: table-cell;
		color: #F00;
		font-size: 15px;
		font-family: tahoma, arial, "Hiragino Sans GB", "Hiragino Sans GB W3", "Microsoft Yahei";
		margin-left: 2px;
	}	

	.el_btn_add{
		background: #fff;
		border: 1px solid #dcdfe6;
		color: #409eff;
	}

	.el_btn_add:hover,.el_btn_add:focus,.el_btn_add:active{
		background: #fff;
		border: 1px solid #dcdfe6;
		color: #409eff;
	}
	
	.el_btn_del{
		color: #F56C6C;
		background: #fef0f0;
		border-color: #fbc4c4;
	}

	.el_btn_del:hover,.el_btn_del:focus,.el_btn_del:active{
		color: #F56C6C;
		background: #fef0f0;
		border-color: #fbc4c4;
	}

	.card-rate-dis{
		display:flex;
		flex-direction: row;
		box-shadow: -1px 2px 7px 1px hsla(210,1%,49%,.1);
		border-radius: 10px;
		padding: 10px 20px;
	}

	.rate-content-show{
		display: flex;
		flex-direction: row;
	}

	.row-title-display{
		flex:1;
		padding-top: 4px;
	}

	.row-rate-display{
		flex:1;
		/* padding: 2px 0; */
	}
	.el-message, .el-message--warning{
		z-index: 9999 !important;
	}
	.overlay {
      position: fixed;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background-color: rgba(0, 0, 0, 0.5);
      z-index: 9999;
      display: flex;
      align-items: center;
      justify-content: center;
	}
	.el-progress__text{
		color: #fff !important;
	}
</style>
</head>
<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
        <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script> 
        <div id="questionAnswerDlg"  style="display: hidden;">
			<div class="form-group">
						<textarea type="text" id="questionAnswerDlg_content_question" name="questionAnswerDlg_content_question" style="width: 100%" placeholder="<spring:message code='0000_required'/>" name="questionDlg_content" required
							class="from-group questionAnswer_needcheck questionAnwserDlg_cell"></textarea>
						<input type="hidden" id="questionAnswerQuestionId"  name="questionAnswerQuestionId"  class="questionAnwserDlg_cell"></input>
			</div>
		</div>     
		<div id="taskMarkDlg" style="display: hidden;">

			<div class="form-group">
				<textarea type="text" id="questionAnswerDlg_content"
					style="width: 100%" placeholder="<spring:message code='0000_required'/>" name="questionDlg_content"
					required
					class="from-group questionAnswer_needcheck questionAnwserDlg_cell"></textarea>
				<input type="hidden" id="questionAnswerId"
					class="questionAnwserDlg_cell"></input>
			</div>
		</div>

		<div id="videoTaskListDetailDlg"  style="display: hidden;">
			<div class="form-group">
				<ul class="content" style="padding: 15px 36px;">
					<li style="position: relative;    border: 1px solid #ddd; border-radius: 9px; box-shadow: 0 5px 10px 0 hsla(210, 1%, 49%, .1); margin: 5px 0;"
					  v-for="(item ,i) in data.fileList" :key="i" >
						<div class="diF" style="display: flex;flex-direction: row; width: 100%;"> 
							<div><img src="../img/play.jpg" class="iplay aligncenter" /></div> 
							<div class="taskDescDom" style="flex:2">
								<div class="aligncenter taskName" style="word-break: break-all;display: flex;flex-direction: column;">
									<span><spring:message code="auto_1993"/>:{{item.fileName || item.otherName}}</span>
									<span v-if="data.watchMode === 'detail' && item.id === data.itemId " style="color: #00ca81;font-weight: 600;font-size: 14px; padding: 5px 0;">
										<spring:message code='Learned'/>
									 </span>
								 </div>
								  
							</div>
							<div  class="taskDescDom"  style="flex:1">
								<div class="aligncenter taskName">
									<spring:message code="auto_1938"/>{{item.lectureName}}
								 </div>
							 </div>

													

						</div>
						<div class="task_item" v-if="data.watchMode !== 'detail' ">
							<button v-on:click="into"   type="button" class="el-button btn-primary text-button el-button--text el-button--medium"
							v-bind:itemid='item.id' >
								<span style="color: #f5f5f5;" v-bind:itemid='item.id' > <spring:message code="4000_41"/></span>
							</button>
						</div>
						<div class="task_item" v-else >
							<button v-on:click="intoDetail"  type="button" class="el-button btn-primary text-button el-button--text el-button--medium"
							v-bind:itemid='item.id' >
								<span style="color: #f5f5f5;" v-bind:itemid='item.id'><spring:message code='auto_1697'/></span>
							</button>
						
						</div>
					</li>
				</ul>
 				
			</div>
		</div>  
		<div id="OTSExamTaskNodeDlg"  style="display: hidden;">
			<div class="form-group">
				<ul class="content" style="padding: 15px 36px;">
					<li style="position: relative;    border: 1px solid #ddd; border-radius: 9px; box-shadow: 0 5px 10px 0 hsla(210, 1%, 49%, .1); margin: 5px 0;"
					  v-for="(item ,i) in data.items" :key="i" >
						<div class="diF" style="display: flex;flex-direction: row; width: 100%;"> 
							<div><img src="../img/play.jpg" class="iplay aligncenter" /></div> 
							<div class="taskDescDom" style="flex:2">
								<div class="aligncenter taskName" style="word-break: break-all;">
									<spring:message code='x_0319'/>:{{item}}
								 </div>
							</div>
						</div>
						<div class="task_item">
							<button v-if="i==1" type='button' class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium button-close"><spring:message code='x_0389'/></button>
							<button v-else v-on:click="into"   
								type="button" 
								class="el-button btn-primary text-button el-button--text el-button--medium"
								v-bind:itemid='item' >
								<span style="color: #f5f5f5;" v-bind:itemid='item' > <spring:message code="4000_41"/></span>
							</button>
						</div>
					</li>
				</ul>
 				
			</div>
		</div>  
		<div style=" background:#f3f5f7;">
			<section class="el-container-exam">
				<section class="lrn-main-exam">
					<div class="class-wrapper-exam" id="examinationDetail"  style="display:none">
						<section>
							<div class="header-container-exam" id="header-container-exam">
								<div class="header-main-exam"
									style="background-image: url(../img/bg_type5.png); background-repeat: no-repeat; background-size: 100% 100%">
									
									<div class="content-wap-exam">

										<div class="header-main-nav"></div>
										<h1  v-bind:title="data.name">{{data.name}}<span class="closeStatus" v-if="data.isclose"><spring:message code="auto_1997"/></span></h1>
										<div class="info">
											<p>
												<span class="info-detail"><spring:message code="4000_31"/> {{data.score}}</span> 
												<span class="info-detail"><spring:message code="auto_2129"/> {{data.memberNumber}}</span>
												<span class="info-detail"><spring:message code="auto_2103"/> {{data.courseOverRate}} </span>
 											</p>
										</div>
										<div class="info-exam">
											<section
												class="exam-info-exam progress-info-exam box-container-exam" :style="{ height: (data.activeOpenfireServer && hasOTSbutState())  ? '280px' : ((data.activeOpenfireServer || hasOTSbutState()) ) ? '230px' : '150px'}">

												<span v-if="data.hasin" class="el-tooltip-exam item-exam"
													aria-describedby="el-tooltip-8678" tabindex="0">
													<button v-if="data.isclose" type='button' class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium button-close"><spring:message code="auto_1998"/></button>
													
													<button v-if="!data.isclose" type='button'
												  			v-bind:id = "data.curTask.id"  
														   	v-bind:name = "data.curTask.name"  
															v-bind:disabled="!data.useful"					
															class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium"
															v-on:click='data.curTask.type=="examinationtask"?beforeExam($event):intoExam($event, data.curTask)'
													><spring:message code="auto_2130"/></button>
													<button v-if="hasOTSbutState()" 
															type='button'
															@click="stopOTSExam"
															class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium" 
													><spring:message code="y_0026"/></button>
														
												</span>
												<span v-else class="el-tooltip-exam item-exam"
													aria-describedby="el-tooltip-8678" tabindex="0">
													<button v-on:click='applyCourse' type='button' class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium" >
														<spring:message code="auto_2245"/></button>
													 
												</span>
												<h5>
												<spring:message code="auto_2131"/>:{{data.curTask.name}}
												</h5>
										 								
												<span v-if="data.activeOpenfireServer">
 													<div style="display: flex;">
														<span class="el-tooltip-exam item-exam" aria-describedby="el-tooltip-8678" tabindex="0" style="flex:1">
															<button v-on:click="enterOrExitRoom('enter')" type='button' style="width:100%;margin-top:10px;"
																class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium" >
																{{data.hasJoinedRoom ? '<spring:message code="z_0501"/>' :'<spring:message code="z_0502"/>'  }}
															</button>
													
														</span>
														<!-- <span  v-if="data.hasJoinedRoom" class="el-tooltip-exam item-exam" aria-describedby="el-tooltip-8678" tabindex="0" style="margin-left:10px;flex:1" >
															<button v-on:click="enterOrExitRoom('exit')" type='button'  style="width: 100%;margin-top:10px;"
																class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium">
																<spring:message code="z_0503"/> 
															</button>
													
														</span> -->
													</div>
												</span>
											</section>
										</div>
									</div>
								</div>
							</div>
							<div class="header-nav">
								<ul class="header-tags content-wap-exam" id="header-tag">
									<li class="el-text--normal" style="margin-left: 0;"><a
										href="javascript:void(0)" v-on:click='switchto(0)'
										v-bind:class="{active:0==current}"><spring:message code="auto_2132"/></a></li>
									<li class="el-text--normal"><a href="javascript:void(0)"
										v-on:click='switchto(1)' v-bind:class="{active:1==current}"><spring:message code="auto_2133"/></a></li>
									<li class="el-text--normal"><a href="javascript:void(0)"
										v-on:click='switchto(2)' v-bind:class="{active:2==current}"><spring:message code="auto_2134"/></a></li>
									<li class="el-text--normal"><a href="javascript:void(0)"
										v-on:click='switchto(3)' v-bind:class="{active:3==current}"><spring:message code="auto_2135"/></a></li>
								</ul>
							</div>
						</section>
						<div class="content-wap-exam el-row--flex-exam">
							<div class="el-main-exam list-container-exam"
								style="padding-left: 0; padding-top: 0;">
								<!-- mainContent  :class="data.hasin ? course-right-show : course-no-right-show"-->
								<div class="overlay" v-if="startProcess">
									<div style="color: #fff;line-height: 25px;"><spring:message code='x_0390'/>：</div>
									<el-progress style="width: 30%;display: flex;align-items: center;color: #fff;" :percentage="fakeProcess" :stroke-width="strokeWidth"></el-progress>
								</div>
								<div v-loading="!data.hasin">

									<section class="item-exam exam-detail-exam">

										<div class="contentbox">


											<div class="box" :class="0==current ? 'active' : 'hidden' ">
												<div>
													<div class="description-exam box-container-exam">
														<p>
															<span><span class="lab"><spring:message code="auto_2136"/></span></span> {{data.goal}}
														</p>
														<p>
															<span><span class="lab"><spring:message code="auto_2137"/></span></span>
															{{data.remark}}
														</p>
														<p v-if="data.start">
															<span><span class="lab"><spring:message code="auto_1403"/></span></span>
															{{data.start}}
														</p>
														<p v-if="data.end">
															<span><span class="lab"><spring:message code="auto_1405"/></span></span>
															{{data.end}}
														</p>
														<p v-if="showDetect()">
															<span class="lab"><spring:message code='x_0391'/></span>：
															<span v-if="isLocalEnviroment === null" class="iconLoad"><i class="el-icon-loading"></i><spring:message code='x_0392'/></span>
															<el-tag v-else :type="isLocalEnviroment ? 'success':'danger'">
																{{ isLocalEnviroment ? testpass : nolocal }}
															</el-tag>
														</p>
														<p v-if="showDetect()">
															<span class="lab"><spring:message code='x_0395'/></span>：
															<span v-if="isOTSEnviroment == null" class="iconLoad"><i class="el-icon-loading"></i><spring:message code='x_0396'/></span>
															<el-tag v-else :type=" isOTSEnviroment ? 'success':'danger'">
																{{ isOTSEnviroment ? testpass  : nosoft }}
															</el-tag>
														</p>
													</div>
												</div>

												<ul>
													<li :class="item.type!='taskblock'? 'item box-container' : '' "  
														v-for="(item, i) in data.tasks" :key="i">
														<component 
															:ref="item.id +'myTask'"
															:isclose="data.isclose"
															:is="item.type!='taskblock'?item.type:'taskblock'"
															:data=item 
															:no=item?.index
															:isotsenviroment = isOTSEnviroment
															:lockedid = lockedId
															:islocalenviroment = isLocalEnviroment
															:isotsconfiguration = item.isotsconfiguration
															:websocket  = "isWSOpen ? WEBSOCKET : null" 
															:usercode = data.usercode
															:constent=item.constent
															@wsconnect="wsConnect"
															@changestate="changeProState"
 														>
														</component>
													</li>
												</ul>
											</div>
											<div class="box" :class="1==current ? 'active' : 'hidden' ">
												<div class="item" v-for="(item, i) in data.questions"
													:key="i">
													<coursequestion :data=item v-on:answer="answerFunc"> </coursequestion>
												</div>
											</div>
											<div class="box" :class="2==current ? 'active' : 'hidden' ">
												<div class="list-item box-container"
													v-for="(item, i) in data.marks" :key="i">
													<coursemark :data=item> </coursemark>
												</div>
											</div>
											<div class="box" :class="3==current ? 'active' : 'hidden' ">
												<div class="list-item" style="background-color: transparent;padding: 0px;box-shadow:none;">
												
													<!--用户未完成该课程则不显示该区域 -->
													<div style="height: 119px; line-height: 119px; text-align: center; color: rgb(144, 147, 153); margin-bottom: 20px;"  v-if="data.process !== undefined && data.process < 100">
														<i  class="el-icon-warning"
															style="font-size: 20px; color: rgb(230, 162, 60); margin-right: 10px;"></i><spring:message code="auto_2143"/>
													</div>
													<!--用户发表完成了课程且未发表评论则显示该区域 -->
													
													<div class="mt-20 my-comment box-container"  v-if="data.process !== undefined && data.process >= 100 && data.hasComment !== undefined && data.hasComment == false">
														<div class="comment-data box-container" style="margin-bottom: 15px;font-weight: bold;">
															<spring:message code="z_0313"/>
														</div>
														 <courseoverallcomment :canedit=true :data=data> </courseoverallcomment> 

													</div>
													
													
													<div class="mt-20 ">
															<div class="comment-data box-container" style="margin-bottom: 15px;font-weight: bold;">
																<spring:message code="z_0314"/>
															</div>
														<div class="comment-data box-container"
															style="margin-bottom: 15px;"
															v-for="(item, i) in data.comments" :key="i">
 															<courseoverallcomment :data=item :canedit=false> </courseoverallcomment> 
														</div>

													</div>
												</div>
											</div>
										</div>
									</section>
								</div>
							</div>

							<aside   class="aside-right mt-55" style="width: 320px" :style="{marginTop: (data.activeOpenfireServer && hasOTSbutState())  ? '150px': (data.activeOpenfireServer || hasOTSbutState()) ?'90px':'16px'}">
								<section class="box-container">
									<h3 class="title" style="padding-top: 15px;"><spring:message code="auto_2147"/></h3>
									<ul>
										<li v-for="(item, i) in data.lecturers" :key="i"><courselecturer
												:data=item> </courselecturer></li>
									</ul>
								</section>
							</aside>
						</div>
					</div>
				<div id="nav"  style="margin: 0 200px;padding-right: 320px; display: none;" >
					<pagenav :data="data" :reloadcallback="reloadcallback" :id="navid" ref="navref"
						:total="total"> </pagenav>
				</div>
				</section>
			</section>
			
		</div>
<template id="Questionnairetasktemplete">
	<ul class="content" style="padding: 15px 36px; margin-top: 20px;">
		<li style="position: relative;">
			<div class="diF"> 
				<div><img src="../img/Questionnairetask.svg" class="iplay aligncenter" /></div> 
				<div class="taskDescDom">
					<div class="aligncenter taskName">
						<spring:message code="auto_1671"/>{{no}}<spring:message code="auto_1603"/>{{data.name}}
						<div v-if="data.startTime && data.endTime" class="taskTime">{{data.startTime}}~{{data.endTime}}</div>
					</div>
				</div>
				<div style="position: absolute; right: 10px;" class="statusDesc">
					<span class="status_0" v-if="data.taskStatusCode === 'status_0'"><spring:message code="auto_1202"/></span> <!--未开始-->
					<span class="status_1" v-if="data.taskStatusCode === 'status_1'"><spring:message code="4000_39"/></span><!--未完成-->
					<span class="status_2" v-if="data.taskStatusCode === 'status_2'"><spring:message code="auto_1775"/></span><!--待批阅-->
					<span class="status_3" v-if="data.taskStatusCode === 'status_3'"><spring:message code="4000_38"/></span><!--已完成-->
					<span class="status_4" v-if="data.taskStatusCode === 'status_4'"><spring:message code="auto_2115"/></span><!--已结束-->
					<span class="status_needsign" v-if="data.taskStatusCode === 'status_needsign'"><spring:message code="z_0275"/></span><!--待补签-->
 				</div>
			</div>
			<div style="margin-right:60px" class="task_item">
				<button v-on:click="signTask" v-if="data.taskStatusCode === 'status_needsign'" type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="z_0276"/></span>
				</button>

				<button v-on:click="detail" v-if="data.taskStatusCode === 'status_3' || data.taskStatusCode === 'status_needsign'"  type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="auto_2008"/></span>
				</button>
				<button v-on:click="into" v-if="data.taskStatusCode === 'status_1'"  type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="4000_41"/></span>
				</button>
			</div>
		</li>
	</ul>
</template>


<%@ include file="../userControl/routeCompent.jsp"%>
<script type="text/javascript">
	InitrouterTemplate();
	InitCourseCompent();
	Initpagenav();
</script>
<script type="text/javascript">
	 var vue=null;
	 var nav=null;
	 var videoTaskDetailVue;//vue实例对象
	 var g_courseID= GetRequest()["id"];
	
	 var examinationMemberID= GetRequest()["memid"];
	 //var routeParam =  sGet( ( GetRequest()["routeid"]));
	  var g_routeCompent = null;
	 var route = [];
	 var langStr = getLangCode();

	 var currentUser = localStorage.getItem('UserId')
	 if(langStr === "en"){
		 $("body").addClass("lang-en")
	 }
	 Vue.component('Questionnairetask'/*名字不能有大寫*/, {
			template : $('#Questionnairetasktemplete').html(),
			props : {
				data : null,
				no : null,
				isclose: false
			},
			methods : {
				into : function(e) {
					var that = this;
					if(this.isclose){
						OpenMsgDlg(""+getLanguage("auto_2123")+"");
						return;
					}
					//在后台进行验证判断
					PostRequest('/mainFrame/trainWeb/startupTask',function(e) {

						if(e["result"] == "success"){
							//进入任务详情
							parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
								+ g_courseID + "&taskid=" + that.data.id
								+ "&back=trainWeb/course/CourseDetail", that.data.name,
								false, {"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"});
						}
						else{
							
							OpenMsgDlg(e["param"]);
						}
						 
					},{"taskId":that.data.id,"courseId":g_courseID});
				},
				detail: function(e) {
					debugger
					openQuestionnarieView({
						"id" : this.data.questionnaireid,
						"answerid" : this.data.answerid
					});
				},
				signTask: function(e) {

					var that= this;

					OpenSignDlg(function (signUrl) {
						var param={
							"signUrl":signUrl,
 							"answerid" : that.data.answerid
						};
						
						debugger;

						PostRequest("/mainFrame/trainWeb/Course/signCourseTask",function(data) {			
							if(data["result"] == "success")	
							{		
								OpenMsgDlg(getLanguage("z_0277"));
								reloadPage();
							}else{
							   OpenMsgDlg(getLanguage("z_0278"));
							}
						},param);
					},null,{ title: that.data.name });

				},
			}
		});

		
	//视频任务列表
	videoTaskDetailVue = new Vue({
			el: "#videoTaskListDetailDlg",
			methods: {
				into: function (e) {
				var that = this;

				debugger;

				parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
						+ g_courseID + "&taskid=" + that.data.id + "&tasktype=" + that.data.type + "&itemId=" + e.target.getAttribute("itemid")
						+ "&back=trainWeb/course/CourseDetail", that.data.name,
						false, { "cache": "0", "stopChange": "" + getLanguage("auto_2121") + "?" });

				},
				intoDetail: function (e) {
				var that = this;
				parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
						+ g_courseID + "&taskid=" + that.data.id + "&tasktype=" + that.data.type + "&itemId=" + e.target.getAttribute("itemid")
						+ "&back=trainWeb/course/CourseDetail&type=detail", that.data.name,
						false);
				}
			},
			data: function (e) {
				return {
					data: {
						fileList: []
					}
				}

			}
	});
	//OTS考试任务
	var OTSExamTaskNodes = new Vue({
			el: "#OTSExamTaskNodeDlg",
			methods: {
				into: function (e) {
					debugger;
					//进入远程虚拟机界面
					//在这里替换制定的ip地址后端口号
					var rserver =-1;//e.server;;
					var targetUrl="http://60.12.1.39:10253/guacamole-1.0.0/#/client/cmRwXzEwLjMwLjcyLjI0AGMAZGVmYXVsdA==?username=administrato";
					if (rserver != "-1") {
						if (targetUrl.indexOf("//") == -1) {
							OpenMsgDlg(getLanguage("z_0473"));
							return;
						}
						var sub1=targetUrl.substring(0,targetUrl.indexOf("//"));

						if (targetUrl.indexOf("/guacamole") == -1) {
							OpenMsgDlg(getLanguage("z_0473"));
							return;
						}
						var sub2=targetUrl.substring(targetUrl.indexOf("/guacamole")+1,targetUrl.length);
						
						targetUrl=sub1+"//"+rserver+"/"+sub2;
					}
					console.error(targetUrl);
					window.open(targetUrl);
				}
			},
			data: function (e) {
				return {
					data: {
						
					}
				}

			}
	});

	var formatDataList = function(data) {
		 
		var newData =Object.assign({}, data);
		
		var taskList = newData.tasks;

		newData.courseid=g_courseID;

		var allCourseTaskArray=[];//课程的所有任务数据
		var allCourseTeacherArray=[];//课程的讲师

		var taskConentItems=[];//课程的任务初始化数据
		var teachConentItems=[];//课程的讲师初始化数据


		var lecturersList = newData.lecturers;
		for(var i = 0; i< lecturersList.length; i++){
		allCourseTeacherArray.push(lecturersList[i]);

		teachConentItems.push({
				"id": guidGenerator(),
				"tid": lecturersList[i].id,
				"knowledgeRate": 0,
				"attitudeRate": 0,
				"interactionRate": 0,
				"flexibleRate": 0,
				"explainRate": 0,
			});

		}
		newData.allCourseTeacherArray=allCourseTeacherArray;

		newData.teachConentItems=teachConentItems;

		let index = 0
		for(var i = 0; i< taskList.length; i++){

			if(taskList[i].type === "taskblock"  && taskList[i].childTasklist && taskList[i].childTasklist.length > 0){
				var childTaskList =  taskList[i].childTasklist;
				for(var j = 0; j < childTaskList.length; j++){
					var item = childTaskList[j];

					allCourseTaskArray.push(item);

					taskConentItems.push({
						"id": guidGenerator(),
						"taskid": item.id,
						"necessityRate": 0,
						"pertinenceRate": 0,
						"processRate": 0,
					});

					newData.tasks[i].childTasklist[j].taskStatusCode= getTaskStatus(item,data);
				}
			}
			else if(taskList[i].type !== "taskblock"){//非章节
				index++;
				if (taskList[i - 1]?.type === 'taskblock') { 
					index = 1; // 重置索引值
				}
				var item = taskList[i];

				allCourseTaskArray.push(item);

				taskConentItems.push({
					"id": guidGenerator(),
					"taskid": item.id,
					"necessityRate": 0,
					"pertinenceRate": 0,
					"processRate": 0,
				});
				
				newData.tasks[i].taskStatusCode= getTaskStatus(item,data);
				newData.tasks[i].index= index;
			}
		}
		newData.allCourseTaskArray=allCourseTaskArray;
		newData.taskConentItems=taskConentItems;
		newData.activeOpenfireServer=hasRight("_Web_Chat") === true && sGet("activeOpenfireServer") === 'true';
		return newData;	 
	}
	
	$(function() {	
		ShowLoading() ;
		
		formatAjaxToPromise({
			url: "/mainFrame/trainWeb/Course/queryCourseInfo",
			data: {"id":g_courseID},
			processData: true
		}).then((data)=>{
			HidenLoading();
			if(!IsNull(data.result__code)){
				if(data.result__code=="701"){
					tologin();
				}else if(data.result__code === "400"){
					var message = data.message || getLanguage("s_error_0001");
					OpenMsgDlg(message, function() {
						parent.backRoutePath(1);
					});
				}
				return;
			}
			
			
			$("#examinationDetail").show();
			data = formatDataList(data);
			vue= new Vue({
				el:"#examinationDetail",
				data:{
					strokeWidth:20,
					fakeProcess:0,
					startProcess:false,
					intervalProcess:null,
					data: data,
					current:'0',
					voverViewRate: data.overViewRate,
					WEBSOCKET:null,
					isWSOpen:false,
					isOTSEnviroment:null,
					isLocalEnviroment:null,
					testpass:getLanguage('x_0393'),
					nolocal:getLanguage('x_0394'),
					nosoft:getLanguage('x_0397'),
					lockedId:'',
					userOverallComment:{
						"taskCommentArray":[],
						"teacherCommentArray":[],
						"arrangeRate":5,
						"serviceRate":5,
						"materialsRate":5,
						"siteFacilityRate":5,
						"teachOrganizationRate":5,
						"helpfulnessRate":5,
						"strictRate":5,
						"recommendabilityRate":5,
						"impressionContent":"",
						"suggestionsContent":"",
					},
				},
				watch: {
					
				},	
				methods:{
					startProgressFun(){
						
						this.fakeProcess = 0
						let _this = this
						let num = 0

						if(this.intervalProcess){
							return
						}
						this.intervalProcess = setInterval(() => {
							if(_this.fakeProcess < 90){
								_this.fakeProcess += 5;
							}
							num += 0.5
							console.log('num',num);
							if(num >= 120){
								_this.startProcess = false
								clearInterval(_this.intervalProcess);
								_this.intervalProcess = null
								_this.$message.error(getLanguage('x_0398'))
							}
						}, 500); 
						
					},
					changeProState(){
						this.startProcess = !this.startProcess
						if(this.startProcess){
							this.startProgressFun()
						}else{
							clearInterval(this.intervalProcess);
							_this.intervalProcess = null
						}
					},
					intoCourse:function(e){
						var memid = $("#"+e.target.id).attr("memid"); 
						parent.AddItem("/mainFrame/trainWeb/course/CourseDetail.jsp?id="+e.target.id  +"&memid="+memid +"&back=course/mycourse");
					},
					intoExam:function(e, data){
						if(e.target.id == "###")
							{
							OpenMsgDlg(""+getLanguage("auto_2150")+"");
							return;
							}
						if(this.data.curTask.type === "execisetask"){
							var url=this.data.curTask.url;
							parent.AddItem(url+"&execise="+true + "&back=trainWeb/course/CourseDetail", this.data.curTask.name,false,  {"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"});
							return;
						}else if(this.data.curTask.type === "virtualtask"){
							
							OpenMsgDlg(""+getLanguage("auto_2151")+"");
							return;
						}
						else if(this.data.curTask.type === "simtraintask"){
							var StartApplicationRequestConfig ={'courseid': this.data.curTask.courseid, 'examid': this.data.curTask.examid,"taskid":this.data.curTask.taskid,"type":1};
								
							PostRequest('/mainFrame/trainWeb/startupApplication',function(data) {
									if(!IsNull(data["param"])){
										OpenMsgDlg(data["param"]);
										return;
									}
									location.href = data.data;
										
							},StartApplicationRequestConfig);
						}else if(this.data.curTask.type === "videotask"){
							openDetailFunc(e,data);
						}else if(this.data.curTask.type === "otsexam"){
							openDetailFunc(e,data);
						}else if(this.data.curTask.type === "otstraintask" || this.data.curTask.type === "otstraintaskpractice"){
							let child = this.data.curTask.id+'myTask'
							if(this.$refs[child][0].checkNeedUpdate()){
								OpenMsgDlg(getLanguage('otstraintask_startLearn'));
								return
							}
							this.$refs[child][0].intoOTSExam(); 
						}else if(this.data.curTask.type === "trainPanoTask"){
							let item = data
							PostRequest('/mainFrame/trainPano/panoPractice/checkPanoPractice', function (res) {
								let panoSceneStr = res.data.panoScenes;
								let list = JSON.parse(panoSceneStr);
								if(list.length>0){
									let url = "trainPractice/index.html#/pano/"+list[0].id+'/'+item.panoramicTrainid+'/myTrain/myTrain_taskId_'+e.target.id
									parent.AddItem(url, ""+getLanguage("h_scenarioDetail")+"" , false,{"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?", "taskid": item.id})	
								}
							}, {
								id: item.panoramicTrainid
							});
							return
						}else{
							
							parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
									+ g_courseID + "&taskid=" + e.target.id+"&tasktype=" + data.type 
									+ "&back=trainWeb/course/CourseDetail",  $("#"+e.target.id).attr("name"),
									false, {"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"});	
						}
					},
					beforeExam:function(e){
						PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/startupBeforExamination",function(data) {			
							if(data["result"] == "success")	
							{		
								parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
										+ g_courseID + "&taskid=" + e.target.id
										+ "&tasktype=examinationtask"						
										+ "&back=trainWeb/course/CourseDetail",  $("#"+e.target.id).attr("name"),
										false, {"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"});
							}else{
								OpenMsgDlg(data["param"]);
							}
						},{"parentId":e.target.id,"type":"forCourse"});
					},
					stopOTSExam(){
						
						let subProcess = sessionStorage.getItem('subProcess')
						OpenConfirmDlg(""+getLanguage("y_0027")+"", function(){
							//发送关闭进程的请求
							$.ajax({
								url: 'http://127.0.0.1:12581/closeAllProcess?subProcess='+subProcess, 
								method: 'GET', 
								dataType: 'json', 
								timeout: 3000, 
								success: function(data) {
									console.log('closeAllProcess发送成功');
								},
								error: function(xhr, textStatus, errorMessage) { 
								},
								timeout: function() { 
								}
							});

						});
						
					},
					switchto:function(index){
						console.log("index:"+index+",current:"+this.current);							  
						this.current=index;
						$("#nav").show();
						if(index == 1){//跳转到有问有答页面
							nav.type='taskQuestion';
							nav.reloadcallback(1);
						}else  if(index == 2){
							nav.type='taskMark';
							nav.reloadcallback(1);
						}else  if(index == 3){
							nav.type='taskComment';
							nav.reloadcallback(1);
						}else{
							nav.type='taskChapter';
							$("#nav").hide();
						}
					},
					beforeCreate: function () {
						console.log(this.current)
					},
					answerFunc: function(item) {
						openAnswerWindow(item.id)
					},
					openVideoDetail: function(e, data){
						openDetailFunc(e, data);
					},
					openOTSExamDetail: function(e, data){
						openOTSExamDetailFunc(e, data);
					},
					applyCourse:function(){
						openApplyAddCourseDlg({
						"actionStartId": data.wfid, 
						"mode": 0, 
						"tableid": null, 
						"tabletype": "ApplyAddCourseTable", 
						"initdata": {
							"ApplyCourseEmployee": getEmployeeName(),
							"ApplyCourseEmployeeid": getEmployeeId(),
							"ApplyCourse": data.name,
							"ApplyCourseid": g_courseID
						},
							"callback":reloadPage
						});
					},
					enterOrExitRoom:function(state){

						PostRequest("/mainFrame/trainWeb/Course/updateUserWithRoom", 
							function(data) { 
								if(data != null && data.result == "success"){

									if(state == "enter"){
										enterChartCerterPagefun({"groupid":g_courseID});
										
									}else{
										OpenMsgDlg(getLanguage("auto_1218"));
									}
									reloadPage();
									
								}
							}, {"id":g_courseID,"option":state });

					},
					wsConnect(param){
						// console.log('重连。。。。。。。。',param);
						let _this = this
						this.WEBSOCKET = new WebSocket(`ws://\${window.location.host}/mainFrame/OTS?webClient`);
						const timeout = 2*60*60*1000;// 设置超时时间为10min
						let timer = null
						timer = setTimeout( function () {
							console.log('10min断开连接');
							if (_this.WEBSOCKET.readyState === WebSocket.OPEN) { // 判断WebSocket连接是否已经打开
								_this.WEBSOCKET.close(); // 关闭WebSocket连接
							}
						}, timeout);
						
						this.WEBSOCKET.onopen = function(){
							console.log("websocket连接成功");
							_this.isWSOpen = true

							_this.wsOpen(param);
							
						}
						this.WEBSOCKET.onmessage = function(e){
							let res = JSON.parse(e.data)
							// console.log('监听返回',res);
							switch (res.type) {
								case 'detectOTSEnvoroment':
									if(res.state == 1){
										sessionStorage.setItem(currentUser+'_OTSdetect',true)
									}
									_this.isOTSEnviroment = res.state == 1 ? true : false

									//若缺少OTS环境则不检测ots组态
									if(!_this.isOTSEnviroment){
										_this.data.allCourseTaskArray.map((val) => {
											val.isotsconfiguration = false;

										})
									}
									break;
								case 'detectLocalEnvoroment':
									_this.isLocalEnviroment = res.state == 1 ? true : false
									break;
								case 'detectOTSConfiguration':
								    _this.data.allCourseTaskArray.map((val)=>{
										if(val.id === res.id){
											//state为1检测通过
											val.isotsconfiguration  = res.state == 1 ? true : false

											//const为一致性判断,为false则显示感叹号提示或显示更新
											val.constent=res.constent;
											if(res.state ==1 && res.constent != -1 ){
												sessionStorage.setItem(currentUser+'_'+val.id+'_ConfigDetect',true)
											}
										}
									})
									_this.$forceUpdate();
									break;
								case 'downloadOTSConfiguration':
									
									_this.$message({
										type:res.state==0?'error':res.mes == getLanguage('x_0366') ? 'warning':res.mes == getLanguage('x_0367') ? 'success' : null,
										message: res.mes == getLanguage('x_0366') ? getLanguage('x_0368'):res.mes == getLanguage('x_0367') ? getLanguage('x_0369') : getLanguage('x_0370'),
										duration:5000,
									})
									if(res.state==1){
										_this.data.allCourseTaskArray.map((val)=>{
											if(val.id === res.id){
												//修改后不会触发视图更新
												val.isotsconfiguration  = res.state == 1 ? true : false

											}
										})
										//下载完成强制更新
										_this.$forceUpdate();
									}
                                    break;
                                case 'downloadOTS':
                                    _this.$message({
                                        type:res.state==0?'error':'success',
                                        message: res.mes == getLanguage('x_0366') ? getLanguage('x_0371') : res.mes,
                                        duration:5000,
                                    })
									if(res.state==1){
										_this.data.allCourseTaskArray.map((val)=>{
											if(val.id === res.id){
												//修改后不会触发视图更新
												val.isotsconfiguration  = res.state == 1 ? true : false

											}
										})
										//下载完成强制更新
										_this.$forceUpdate();
									}
                                    break;
                                case 'openClient':
									if (res.state == 1) {
										_this.lockedId = res.taskid
										let postParam = {
											eid: localStorage.getItem('UserId'),
											eip: res.localOTSIp,
											taskid: res.taskid,
										}
										PostRequestPlugin({
											data: postParam,
											src: '/mainFrame/trainWeb/Course/configStudentStationIP',
											needshowloading: true,
											callback: function (err) {
												console.log('拿到学院站配置的ip',err);
												

												postParam = {
													...postParam,
													...res
												}
												//三秒后下发考试
												setTimeout(function () {
													PostRequestPlugin({
														data: postParam,
														contentTypeP: "application/JSON; charset=UTF-8",
														src: '/mainFrame/trainWeb/Course/publishOTSExam',
														needshowloading: true,
														callback: function (res) {
															// 加载进度100%
															_this.fakeProcess = 100
															clearInterval(_this.intervalProcess);
															_this.startProcess = false
															_this.intervalProcess = null
															console.log('_this.intervalProcess下发成功',_this.intervalProcess);
															


															if(res.result == 'success'){
																_this.data.allCourseTaskArray.map((val)=>{
																	if(val.id == _this.lockedId){
																		sessionStorage.setItem('subProcess',val.subProcess)
																	}
																	
																})
																//启动外部程序子程序
																if(postParam.subProcess){
																	$.ajax({
																		url: 'http://127.0.0.1:12581/openSubProcess?subProcess='+postParam.subProcess, 
																		method: 'GET', 
																		dataType: 'json', 
																		timeout: 3000, 
																		success: function(res_sub) {
																			//todo 检测有误 
																			//if(res_sub.result !== 'success'){
																			// 	OpenMsgDlg('3D工程软件启动失败，请重试')
																			// }
																			console.log("openSubprocess Success",res_sub);
																		},
																		error: function(xhr, textStatus, errorMessage) {
																			console.log("xhr",xhr, textStatus, errorMessage);

																		},
																		timeout: function() { 
																		}
																 	});
																}
																console.log('下发考试',err);
															}
														}
													})
												}, 3000);

											}
										})

									}else if(res.state==2){
										_this.startProcess = false
										clearInterval(_this.intervalProcess);
										_this.intervalProcess = null

										_this.$message({
											type: 'error',
											message: getLanguage('x_0399'),
											duration:5000,
										})
										break;
									}else if(res.state==-1){
										_this.$message({
											type: 'error',
											message: getLanguage('x_0400'),
											duration:5000,
										})
										break;
									}
                                    _this.$message({
                                        type:res.state == 1 ? 'success' : 'error',
                                        message: res.state == 1 ? getLanguage('x_0372') : getLanguage('x_0373'),
                                        duration:5000,
                                    })
                                    break;
                                case 'detectHmiConfiguration':
                                    console.log('detectHmiConfiguration',res);

                                    _this.$message({
                                        type:res.state == 1 ? 'success' : 'error',
                                        message: res.state == 1 ? res.mes : getLanguage('x_0374'),
                                        duration:5000,
									});
									break;
								case 'updateOTSState':
								
									console.log("updateOTSState",JSON.parse(res.content) );
									_this.lockedId = '';

									nav.reloadcallback()

									// 提交考试后根据ws更新整个列表，但不会整个页面刷新，因此下面代码不需要
									// _this.data.allCourseTaskArray.map((val)=>{
									// 	if(val.id === res.taskId){
									// 		nav.reloadcallback()
									// 		// val.process="100";

									// 		// let content = JSON.parse(res.content);
									// 		// val.caninto=content.caninto;
									// 		// val.needSignPic=content.needSignPic;
									// 		// val.answerid=content.answerid;
									// 		// val.taskStatusCode =getTaskStatus(val,_this.data);
									// 	}
									// })
									// _this.$forceUpdate();
									break;
								default:
									break;
							}
						}
						this.WEBSOCKET.onclose = function(e){
							console.log("websocket已断开");
						}
						this.WEBSOCKET.onerror = function(e){
							console.log("websocket发生错误"+error);
						}
					},
					hasOTS(){
						let hasit=false;
						this.data.tasks.forEach(function(item) {
							//因为OTS培训练习可以无限次练习，所以只要有OTS练习任务就要检测环境
							if( ( item.type==="otstraintask" && (item.process !== 100 || item.caninto !== "0") ) || item.type === "otstraintaskpractice"){
								hasit=true;
							}
						});
						return hasit;
					},
					// 只判断是否有ots任务，不判断状态
					hasOTSbutState(){
						let hasots=false;
						this.data.tasks.forEach((item)=> {
							if( item.type==="otstraintask" || item.type === "otstraintaskpractice"){
								hasots=true;
							}
						});

						return hasots;
					},
					showDetect(){
						let show=false;
						this.data.tasks.forEach(function(item) { 
							if( item.type==="otstraintask" || item.type === "otstraintaskpractice"){
								show=true;
							}
						});
						return show;
					},
					wsOpen(param){
						const _this=this;
						if(param == 'connect'){
							_this.$message.success('websocket' + getLanguage('x_0401'))
						}
						let sendRequest = {
							"host": "webClient",
							"type": "detectOTSConfiguration",
							"mes" : "",
							"name": "",
							"id":""
						}
						setTimeout(()=>{
							_this.data.allCourseTaskArray.map((val)=>{
								if(val.type === 'otstraintask' || val.type === 'otstraintaskpractice'){
									sendRequest.name = val.project
									sendRequest.id = val.id
									sendRequest.hmi=val.hmi
									let sid = sessionStorage.getItem(currentUser+'_'+val.id+'_ConfigDetect')
									if(!sid){
										_this.WEBSOCKET.send(JSON.stringify(sendRequest)); 
									}
								}
							})
						},10000)
					},
					wsInit(){
						let _this = this
						//请求本地服务器，设置允许跨域并设置超时时间
						//若不存在OTS培训任务则不进行初始化
						if(!_this.hasOTS()){
							return;
						}
						
						$.ajax({
								url: 'http://127.0.0.1:12581/detectLocalEnvoroment', 
								method: 'GET', 
								dataType: 'json', 
								timeout: 3000, 
								success: function(data) {
									_this.isLocalEnviroment = true
									sessionStorage.setItem(currentUser+'_LocalServerDetect',true)
									_this.wsConnect()
									if(nav.type == null || nav.type === 'taskChapter'){
										_this.$message({
										type:'success',
                                        message: getLanguage('x_0402'),
                                        duration:5000,
										});
									}
									
									console.log('检测通过');
								},
								error: function(xhr, textStatus, errorMessage) {
									_this.isLocalEnviroment = false
									_this.data.allCourseTaskArray.map((val) => {
										val.isotsconfiguration = false;
									})
									location.href="OTSWebLocalServer:\\";
									_this.loopOTSDetect();
								},
								timeout: function() {
									_this.isLocalEnviroment = false;
									_this.data.allCourseTaskArray.map((val) => {
										val.isotsconfiguration = false;
									})
									location.href="OTSWebLocalServer:\\";
									_this.loopOTSDetect();
								}
							});
					},
					loopOTSDetect(){
						var count=0;
						var _this=this;
						function poll() {
								$.ajax({
									url: 'http://127.0.0.1:12581/detectLocalEnvoroment', 
									method: 'GET', 
									dataType: 'json', 
									timeout: 3000, 
									success: function(data) {
										_this.isLocalEnviroment = true
										_this.wsConnect()
										clearInterval(intervalId);
										_this.$message({
											type:'success',
											message: getLanguage('x_0402'),
											duration:5000,
										});
									},
									error: function(xhr, textStatus, errorMessage) {
										count++;
										if(count>10){
											clearInterval(intervalId);
										}
									},
									timeout: function() {
										count++;
										if(count>10){
											clearInterval(intervalId);
										}
									}
							});
						}
						// 每隔 5 秒钟执行一次轮询操作
						var intervalId = setInterval(poll, 5000)
					}
				},
				mounted(){

					this.data.allCourseTaskArray.map((val)=>{
						let key = currentUser+'_'+val.id+'_ConfigDetect'
						sessionStorage.removeItem(key);
					})
					if(this.hasOTS()){
						this.wsConnect()

						if(sessionStorage.getItem(currentUser+'_OTSdetect')){
							this.isOTSEnviroment =true

						}	
						if(!sessionStorage.getItem(currentUser+'_LocalServerDetect')){
							this.wsInit();
						}else{
							this.isLocalEnviroment = true
						}
					}
					
				},
			
			});
			vue.data=data;

		}).catch(()=>{
			OpenMsgDlg(getLanguage("s_error_0001"), function() {
				parent.backRoutePath(1);
				//AddItem("trainWeb/course/mycourse.jsp", getLanguage("4000_30"))
			});
		})		 
		nav = new Vue({
			el:"#nav",
			data(){
				return {"data":nav,'index':1,'total':0,'navid':'1','type':null};
			},
			methods:{
				reloadcallback:function(pageIndex){
					ShowLoading();
					PostRequest( "/mainFrame/trainWeb/Course/queryCourseInfo", 
						function(data) {
							if(data != null){
								data = formatDataList(data);
								vue.data = data;
								vue.voverViewRate= data.overViewRate;//更新星级标签
								var size=data["total"];
								var navdata = [];
								for(var i=1; i<= parseInt(data["total"]) ; ++i){
									navdata.push(i);
								}
								nav.data = navdata;													
								nav.total=parseInt(data["total"] );
								// vue.wsInit();
								// vue.wsOpen();
								HidenLoading();
								vue.data.allCourseTaskArray.map((val)=>{
									let sid = sessionStorage.getItem(currentUser+'_'+val.id+'_ConfigDetect')
									if(sid){
										val.isotsconfiguration  = true
									}
								})
							}
					}, {"id":g_courseID,"page":pageIndex,"rows":5,'pageType':this.type });
										
				}
			}
			
		});

		$("#back").click(function(){
			parent.AddItem("/mainFrame/trainWeb/course/mycourse.jsp");
		});  		
		//笔记编辑窗口
		$("#taskMarkDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 800,
			modal : true,
			appendTo : "form",
			resizable : true,
			//show: 'fade',
			////hide: 'fade',
			title : ""+getLanguage("auto_2091")+"",
			buttons : [
				{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						if (!$(".questionAnwserDlg_cell").valid()) { 
							return;
						}
						var param = {
							"content":$("#questionAnswerDlg_content").val(),
							'title':'',
							"id":$("#questionAnswerId").val()
						};
						
						var  url="/mainFrame/trainWeb/postCourseMark";
						PostRequest(url,function(data) {
							
							if(data["result"]=="Failed"){
								$(".questionAnwserDlg_cell").val('');
								OpenMsgDlg(data["param"]);
								return;
							}else{
								$(".questionAnwserDlg_cell").val('');
								reloadPage();
								OpenMsgDlg(""+getLanguage("auto_2153")+"");
							}
							$("#taskMarkDlg").dialog("close");
						}, param);
					}
				},
				{
					text : "<spring:message code='0000_cancle'/>",
					"class" : "btn btn-default btn-minier",
					click : function() {
						$(this).dialog("close");
					}
				}
			],
			close : function() {
			}
		});
		//问题回答窗口
		$("#questionAnswerDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 800,
			modal : true,
			appendTo : "form",
			resizable : true,
			//show: 'fade',
			////hide: 'fade',
			title : ""+getLanguage("auto_2112")+"",
			buttons : [
				{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						if (!$(".questionAnswer_needcheck").valid()) {
						
							return;
						}
						var param = {
							"id":$("#questionAnswerQuestionId").val(),
							"content":$("#questionAnswerDlg_content_question").val(),
							"courseid": g_courseID
						};
						
						var url=""; 
						if($("#questionAnswerDlg").dialog("option","title") == ""+getLanguage("auto_2112")+""){
							
							url="/mainFrame/trainWeb/Course/postCourseQuestionAnswer";
						}else{
							
							url="/mainFrame/trainWeb/Course/editCourseQuestionAnswer";
						}
						PostRequest(url,function(data) {
							
							if(data["result"]=="Failed"){
								OpenMsgDlg(data["param"]);
								return;
							}else{
								reloadPage();
								OpenMsgDlg(""+getLanguage("auto_2154")+"");
							}
							$("#questionAnswerDlg").dialog("close");
						}, param);
					}
				},
				{
					text : "<spring:message code='0000_cancle'/>",
					"class" : "btn btn-default btn-minier",
					click : function() {
						$(this).dialog("close");
					}
				} ],
			close : function() {
			}
		});

		//视频任务列表窗口
		$("#videoTaskListDetailDlg").dialog({
			closeText: "" + getLanguage("0000_close") + "",
			autoOpen: false,
			width: 800,
			maxHeight :getClientHeight()-50,
			modal: true,
			appendTo: "form",
			resizable: true,
			
			//show: 'fade',
			////hide: 'fade',
			title: getLanguage("z_0283"),

			buttons: [
				// {
				// 	text : "<spring:message code='0000_ok'/>",
				// 	"class" : "btn btn-primary btn-minier",
				// 	click : function() {

				// 	}
				// },
				{
					text: "<spring:message code='0000_cancle'/>",
					"class": "btn btn-default btn-minier",
					click: function () {
						$(this).dialog("close");
					}
				}],
			close: function () {
			}
		});
		$("#OTSExamTaskNodeDlg").dialog({
			closeText: "" + getLanguage("0000_close") + "",
			autoOpen: false,
			width: 800,
			maxHeight :getClientHeight()-50,
			modal: true,
			appendTo: "form",
			resizable: true,
			title: getLanguage('x_0403'),
			buttons: [
				{
					text: "<spring:message code='0000_cancle'/>",
					"class": "btn btn-default btn-minier",
					click: function () {
						$(this).dialog("close");
					}
				}],
			close: function () {
			}
		});
	});

	function getTaskStatus(item,data){
		var taskStatusCode = "status_0";
		// 处理状态 0 未开始 1 未完成 2 待批阅 3已完成 4  已结束 
		if(item.finishType+"" === "2"){
			var today = new Date();
			var start = Date.parse(item["start"]);
			var end = Date.parse(item["end"]);
			//end = Date.parse(getNextDate(end));	//结束日期转化为第二天的时间,解决设置任务的结束时间为当天，任务已结束的问题
			if(start > today){
				taskStatusCode = "status_0";
			}	
			if(end < today){
				taskStatusCode = "status_4";
			}
			if(today >= start && today <= end){
				var process = "" +item.process;
				if(process === "0"){
					taskStatusCode = "status_1"
				}
				if(process === "100"){
					taskStatusCode = "status_3"
				}
				if(process === "100" && item.hasMarked === false){
					taskStatusCode = "status_2"
				}
				if(process === "100" && (IsNull(item.hasMarked)  || item.hasMarked) && item.needSignPic){
					taskStatusCode = "status_needsign"
				}
			}
		}else{
			var process = "" +item.process;
			if(process === "0"){
				taskStatusCode = "status_1"
			}
			if(process === "100"){
				taskStatusCode = "status_3"
			}
			if(process === "100" && item.hasMarked === false){
				taskStatusCode = "status_2"
			}
			if(process === "100" && (IsNull(item.hasMarked)  || item.hasMarked) && item.needSignPic){
				taskStatusCode = "status_needsign"
			}
		}
		// 判断整体任务的开始时间和结束时间
		if(data.start){
			var today = new Date();
			var start = Date.parse(data.start);
			if(start > today){
				taskStatusCode = "status_0";
			}
		}
		//判断课程的整体时间,对状态做一次矫正
		if(data.end){
			console.error(""+getLanguage("auto_2148")+"")
			var today = new Date();
			var end = Date.parse(data.end);	
			//end = Date.parse(getNextDate(end));	//结束日期转化为第二天的时间,解决设置任务的结束时间为当天，任务已结束的问题
			if(taskStatusCode === "status_0" || taskStatusCode === "status_1"){
				if(today > end){
					taskStatusCode = "status_4";
				}
			}
		}
		if(item.needfinishPerTask ==="1")
		{
			if(taskStatusCode == "status_1")
			{ 
				taskStatusCode = "status_5";
			}
		}
		if(item.refTask&&item.refTask.finished===false){
			if(taskStatusCode == "status_1")
			{ 
				taskStatusCode = "status_6";
			}
		}
	  return taskStatusCode;
	}


	function deleteCourseMark(id){
		OpenConfirmDlg(""+getLanguage("auto_2155")+"", function(){
				PostRequest("/mainFrame/trainWeb/Course/deleteCourseMark", function(){
					//局部刷新
					nav.type='taskMark';
					//判断当前页的数据为空，若为空，则将分页中的cur-1
					if(vue.data.marks.length == 1){//删除前只有一条数据
						nav.$refs.navref.cur =nav.$refs.navref.cur >1? nav.$refs.navref.cur-1 : 1;
					}
					reloadPage();
				}, {"id":id}
				);

			});
	}
	function editCourseMark(id,content){
		
			$("#taskMarkDlg").dialog("option","title",""+getLanguage("auto_2156")+""); 
			$("#questionAnswerId").val(id);
			$("#questionAnswerDlg_content").val(content);
			$("#taskMarkDlg").dialog("open");
	}
	function  reloadPage(){//更新当前分页
			nav.reloadcallback(IsNull(nav.$refs.navref.cur)? '1': nav.$refs.navref.cur);//解决分页无数据时nav.$refs.navref.cur为undefined的问题
	}
	function deleteCourseComment(id){

		OpenConfirmDlg(""+getLanguage("auto_2157")+"", function(){
				PostRequest("/mainFrame/trainWeb/Course/deleteCourseOverallComment", function(){
					//局部刷新
					nav.type='taskComment';
					//判断当前页的数据为空，若为空，则将分页中的cur-1
					if(vue.data.comments.length == 1){//删除前只有一条数据
						nav.$refs.navref.cur =nav.$refs.navref.cur >1? nav.$refs.navref.cur-1 : 1;
					}	
					
				//   vue.scoreContentRate=5;
				//   vue.scoreEasyRate=5;
				//   vue.scoreLogicRate=5;		
					reloadPage();
				}, {"id":id}
				);											  
			});
	}
	function openAnswerWindow(id){
		$("#questionAnswerDlg").dialog("option", "title",""+getLanguage("auto_2112")+""); 
		$(".questionAnwserDlg_cell").val("");
		$("#questionAnswerQuestionId").val(id);
		
		$("#questionAnswerDlg").dialog("open");
	}

	
	function openDetailFunc(e, data) {

		var watchMode=data.watchMode; 


		videoTaskDetailVue.data =data || [];

		//只有一个视频时直接打开视频文件
		if(videoTaskDetailVue.data && videoTaskDetailVue.data.fileList && videoTaskDetailVue.data.fileList.length === 1){

			var that =videoTaskDetailVue;
			let isFinished = that.data.taskStatusCode == 'status_3' ? true : false
			if(watchMode === "detail" ){

				parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
				+ g_courseID + "&taskid=" + that.data.id + "&tasktype=" + that.data.type + "&itemId=" + that.data.fileList[0].id +"&isFinished="+isFinished
				+ "&back=trainWeb/course/CourseDetail&type=detail", that.data.name,	false);


			}else{
				parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
					+ g_courseID + "&taskid=" + that.data.id + "&tasktype=" + that.data.type + "&itemId=" + that.data.fileList[0].id+"&isFinished="+isFinished
					+ "&back=trainWeb/course/CourseDetail", that.data.name,
					false, { "cache": "0", "stopChange": "" + getLanguage("auto_2121") + "?" });
			}

			

				

		}else{
			$("#videoTaskListDetailDlg").dialog("open");

		}

	}
	function openOTSExamDetailFunc(e, data) {
		
		OTSExamTaskNodes.data =data || [];

		$("#OTSExamTaskNodeDlg").dialog("open");
	}

	</script>

	</form>
</body>
</html>
