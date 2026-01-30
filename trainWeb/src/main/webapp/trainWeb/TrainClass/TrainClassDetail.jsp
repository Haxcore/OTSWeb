<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="auto_2490"/></title>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />  
<link rel="stylesheet" href="../css/global.css" />
<link rel="stylesheet" href="../css/train_mini.css" />
<style>
	.course-progress{
	    display: flex;
    	margin-top: 20px;
    	margin-bottom: 20px;
	}
	.course-progress .processLabel{
		font-size: 14px;
		line-height: 18px;
		color: #999;
	}
	.course-progress .el-progress{
		width: 400px;
	    display: flex;
   		 align-items: center;
	}
	.course-progress .progress-tip{
		font-size: 14px;
		line-height: 18px;
	    margin-left: 12px;
	}
	.detailWrap{
		display: flex;
	}
	.detailInfo{
		flex: 1;
	    display: flex;
        line-height: 28px;
    	flex-wrap: wrap;
	}
	.detailItem{
		margin-right: 20px;
	}
	.detailItem .detailText {
		color: #333;
	}
	.exam-process .detailInfo.test-pass .score .detailText{
		color: #00ca81;
	}
	.exam-process .detailInfo.test-failed .score  .detailText{
		color: red;
	}
	.exam-process .detailItem .detailText.status_0{
		color: #b3b3b3;
	}
	.exam-process .detailItem .detailText.status_1{
		color: #bfb738;
	}
	.exam-process .detailItem .detailText.status_2{
		color: #00ca81;
	}
	.exam-process .detailItem span{
		font-size: 14px;
	}
	.button-close{
		opacity: 0.5;
	}
	.detailWrap .el-button{
		width: auto;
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
	.class-info{
		display: flex;
		flex-direction: row;
	}

</style>
</head>
<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
        <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>     
		
		
		<div style=" background:#f3f5f7;">

			<section class="el-container-exam">
				<section class="lrn-main-exam">
					<div class="class-wrapper-exam" id="examinationDetail"  style="display:none">
						<section>
							<div class="header-container-exam" id="header-container-exam">
								<div class="header-main-exam"
									style="background-image: url(../img/bg_type4.png); background-repeat: no-repeat; background-size: 100% 100%">
									
									<div class="content-wap-exam">

										<div class="header-main-nav"></div>
										<h1 v-bind:title="title">{{title}}<span class="closeStatus" v-if="isclose"><spring:message code="auto_1997"/></span></h1>

										<div class="info class-info">
											<p>
												<span class="info-detail"><spring:message code="z_0196"/> {{data.coursenumber}} </span>
											 </p>
											 <p>
												<span class="info-detail"><spring:message code="auto_2492"/> {{data.examnumber}} </span>
 											</p>
											<p>
												<span class="info-detail"><spring:message code="auto_2103"/> {{data.classOverRate}} </span>
 											</p>
										</div>
										
										<div class="info-exam">
											<section class="exam-info-exam progress-info-exam box-container-exam">
												<span class="el-tooltip-exam item-exam" aria-describedby="el-tooltip-8678" tabindex="0">
													<button v-if="isclose" type='button' class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium button-close"><spring:message code="auto_1998"/></button>
													<button v-else type='button'  :disabled="useful?null:'disabled'"
														class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium"
														v-bind:id="curTask.id"
														v-bind:paperId='curTask.paperId'
														v-bind:title="curTask.name"
														v-on:click='curTask.type=="course"?intoCourse($event):intoExam($event)'><spring:message code="4000_41"/></button>
												</span>
												<h5>
													<spring:message code="auto_2131"/>:{{curTask.name}}
												</h5>
											</section>
										</div>
									</div>
								</div>
							</div>
							<div class="header-nav">
								<ul class="header-tags content-wap-exam" id="header-tag">
									<li class="el-text--normal" style="margin-left: 0;">
										<a href="javascript:void(0)" v-on:click='switchto(0)'
										v-bind:class="{active:0==current}"><spring:message code="auto_2473"/></a>
									</li>
									<li class="el-text--normal">
										<a href="javascript:void(0)" v-on:click='switchto(1)' 
										v-bind:class="{active:1==current}"> <spring:message code="auto_2135"/></a>
									</li>
								</ul>
							</div>
						</section>
						<div class="content-wap-exam el-row--flex-exam">
							<div class="el-main-exam list-container-exam" style="padding-left: 0; padding-top: 0;">
								<!-- mainContent  :class="data.hasin ? course-right-show : course-no-right-show"-->
								<!-- <div v-loading="!data.hasin"> -->

									<section class="item-exam exam-detail-exam">

										<div class="contentbox">


											<div class="box" :class="0==current ? 'active' : 'hidden' ">
												<div v-if="profile">
													<div class="description-exam box-container-exam">
														<spring:message code="auto_2477"/>{{profile}}</div>
												</div>
												<section class="item-exam box-container-exam exam-detail-exam">
													<main class="el-main list-container" style="width:100%" v-for="(item, i) in items" :key="i"> <!---->
													<div class="steps" style="margin-top: 0px;">
														<div class="el-steps el-steps--vertical">
															<div class="el-step is-vertical" style="flex-basis: 25%;">
																<div class="el-step__head is-process" style="margin-top: 14px;">
																	<div class="el-step__line" style="margin-right: 0px;">
																		<i class="el-step__line-inner" style="transition-delay: 0ms; border-width: 0px; height: 0%;"></i>
																	</div>
																	<div class="el-step__icon is-text">
																		<!---->
																		<div class="el-step__icon-inner">{{item.no}}</div>
																	</div>
																</div>
																<div class="el-step__main">
																	<div class="el-step__title is-wait"></div>
																	<div class="el-step__description is-wait" style="color:#8e8e8e;font-size: 14px;">
																		<button type="button"
																			class="el-button title el-button--text el-button--medium">
																			<span>{{item.name}}</span>
																		</button>
																		
																		<div v-if="item.type=='Course'" class="course-progress">
																			<div class="labelText"><spring:message code="auto_2478"/></div>
																			<div role="progressbar" aria-valuenow="0"
																				aria-valuemin="0" aria-valuemax="100"
																				class="el-progress   el-progress--line el-progress--without-text">
																				<div class="el-progress-bar">
																					<div class="el-progress-bar__outer"
																						style="height: 11px;">
																						<div class="el-progress-bar__inner"
																							v-bind:style="{width: item.scoreRate + '%'}">
																							<!---->
																						</div>
																					</div>
																				</div>
																				<!---->
																			</div>
																			<div class="progress_txt" style="margin-left: 10px;">{{item.scoreRate}}%</div>
																			<span v-if="item.type=='Examination'"
																				class="progress-tip el-text--danger">{{item.hasDone?"<spring:message code='auto_2479'/>":"<spring:message code='auto_1772'/>"}}</span>
																		</div>
																		<div v-else-if="item.type=='Examination'" class="exam-process">
																			<div :class="{
																						'detailInfo': true, 
																						'test-pass': item.status === 'status_2' && item.isPass,
																						'test-waiting': item.status === 'status_1',
																						'test-failed': item.status === 'status_2' && !item.isPass
																					}" 
																			>
																				<div class="detailItem">
																					<span class="labelText"><spring:message code="auto_2480"/></span>
																					<span  v-if="item.status === 'status_0'" class="detailText status_0"><spring:message code="auto_1772"/></span>
																					<span  v-if="item.status === 'status_1'" class="detailText status_1"><spring:message code="auto_1775"/></span>
																					<span  v-if="item.status === 'status_2'" class="detailText status_2"><spring:message code="auto_2479"/></span>
																				</div>
																				<div class="detailItem score"  v-if="item.status === 'status_2'">
																					<span class="labelText"><spring:message code="auto_2481"/></span>
																					<span class="detailText">{{item.score}}<spring:message code="auto_1790"/></span>
																					<span class="detailText">{{item.isPass ? '<spring:message code="auto_1796"/>' : '<spring:message code="auto_1797"/>'}}</span>
																				</div>
																			</div>
																		</div>
																		<div class="detailWrap">
																			<div class="detailInfo">
																				<div class="typeDetail detailItem">
																					<span class="labelText"><spring:message code="auto_2482"/></span>
																					<span  class="detailText">{{item.type=='Course'?'<spring:message code="4000_30"/>':'<spring:message code="examinationtask"/>' }}</span>
																				</div>
																				<div class="allScoreDetail detailItem" v-if="item.type=='Examination'" >
																					<span class="labelText"><spring:message code="auto_2483"/></span>
																					<span class="detailText">{{item.allScore}}<spring:message code="auto_1790"/></span>
																				</div>
																				<div class="typeDetail detailItem" v-if="item.type=='Examination'" >
																					<span class="labelText"><spring:message code="auto_2484"/></span>
																					<span class="detailText"> {{item.passScore}}<spring:message code="auto_1790"/></span>
																				</div>
																				<div class="limitDetail detailItem" v-if="item.type=='Examination'" >
																					<span class="labelText"><spring:message code="auto_2485"/></span>
																					<span class="detailText" v-if= "item.startTime && item.endTime">{{item.startTime}} <spring:message code="auto_1800"/> {{item.endTime}}</span>
																					<span class="detailText" v-if= "item.startTime === null && item.endTime === null"><spring:message code="auto_1801"/></span>
																				</div>
																			</div>
																			<div>
																				<button v-if="item.type=='Examination'" type="button" 
																					v-on:click='intoExam' v-bind:id='item.id'  :disabled="useful&&item.useful?null:'disabled'"
																					v-bind:paperId='item.paperId'
																					v-bind:title='item.name'
																					
																					class="el-button el-button--primary el-button--medium is-plain">
					
																					<spring:message code="auto_2486"/></button>
																				<button v-if="item.type=='Course'" type="button"  :disabled="useful?null:'disabled'"
																					v-bind:id='item.id' v-on:click='intoCourse'
																					v-bind:title='item.name'
																					class="el-button el-button--primary el-button--medium is-plain">
																
																					<spring:message code="auto_2487"/></button>
																			</div>
																		</div>
																	</div>
																</div>
															</div>
														</div>
													</main>
												</section>
											</div>
											<div class="box" :class="1==current ? 'active' : 'hidden' ">
												 
					
												<!--用户未完成该课程则不显示该区域 -->
												<div style="height: 119px; line-height: 119px; text-align: center; color: rgb(144, 147, 153); margin-bottom: 20px;" 
												 v-if="data.process == undefined ||  data.process < 100">
													<i  class="el-icon-warning"	style="font-size: 20px; color: rgb(230, 162, 60); margin-right: 10px;"></i>
													<spring:message code="z_0505"/>
												</div> 
						
												<!-- 用户发表完成了班级任务且未发表评论则显示该区域-->
												<div class="mt-20 my-comment box-container"   v-if="data.process !== undefined && data.process == 100 && data.hasComment !== undefined && data.hasComment == false">
													<div class="comment-data box-container" style="margin-bottom: 15px;padding: 15px; font-weight: bold;">
														<spring:message code="z_0313"/>
													</div>
													<classoverallcomment :canedit=true :comments="propData"> </classoverallcomment> 
						
												</div>
												
												
												<div class="mt-20 " v-if="data.comments">
													<div class="comment-data box-container" style="margin-bottom: 15px;padding:20px;font-weight: bold;">
														<spring:message code="z_0314"/>
													</div>
													
													<div class="comment-data box-container"
														style="margin-bottom: 15px;"
														v-for="(item, i) in data.comments" :key="i">
														<classoverallcomment :comments="item" :canedit=false> </classoverallcomment> 
													</div>
												</div>
											</div>
										</div>
									</section>
								<!-- </div> -->
							</div>
							<aside class="el-aside-exam aside-right-exam mt-123"
								style="width: 320px;"></aside>
							
						</div>
					</div>
				<div id="nav"  style="margin: 0 200px;padding-right: 320px; display: none;" >
					<pagenav :data="data" :reloadcallback="reloadcallback" :id="navid" ref="navref"
						:total="total"> </pagenav>
				</div>
				</section>
			</section>
			
		</div>


<%@ include file="../userControl/routeCompent.jsp"%>
<script type="text/javascript">
	InitrouterTemplate();
	InitClassComment();
	Initpagenav();
</script>
<script type="text/javascript">
	 var vue=null;
	 var nav=null;
	 var parentId= GetRequest()["parentId"];
	 var examinationMemberID= GetRequest()["memid"];
	 var g_routeCompent = null;
	 

	//格式化返回的数据,把考试的状态格式化处理一下
	// status_0  未考试
	// status_1  待批阅
	// status_2  已考试
	function formatData (data) {
		if(data.items.length > 0) {
			for(var i = 0; i< data.items.length; i++){
				var item = data.items[i];
				if(item.type === "Examination"){
					
					if(item.hasDone && item.hasMarked ){
						data.items[i].status = "status_2";
					}else if(!item.hasMarked && item.hasDone){
						data.items[i].status = "status_1";
					}else{
						data.items[i].status = "status_0";
					}
				}
			}
		}
		return data;
	}
	
	
	
	
	$(function() {	
		var taskConentItems =[]
		
		ShowLoading();	
		formatAjaxToPromise({
			url: "/mainFrame/trainWeb/trainClass/queryTrainClassDetail",
			data: {"id":parentId},
			processData: true
		}).then((data)=>{
			$("#examinationDetail").show();
			HidenLoading();
			if(!IsNull(data.result__code)){
				if(data.result__code=="701"){
					tologin();
				}else{
					var message = data.message || getLanguage("s_error_0001");
					OpenMsgDlg(message, function() {
						backRoutePath(1)
					});
				}
				return;
			}
			data = formatData(data);

			for (let i = 0; i < data.items.length; i++) {
				taskConentItems.push({
					"id": guidGenerator(),
					"taskid": data.items[i].taskId,
					"necessityRate": 0,
					"pertinenceRate": 0,
					"processRate": 0,
				});
			}
			data.taskConentItems = taskConentItems
			
			vue= new Vue({
				el:"#examinationDetail",
				methods:{
						
					intoCourse:function(e)
					{
						var memid = $("#"+e.target.id).attr("memid"); 
						
						parent.AddItem("/mainFrame/trainWeb/course/CourseDetail.jsp?id="+e.target.id  +"&memid="+memid +"&back=course/mycourse",
								$("#"+e.target.id).attr("title"),
								false);
				
					},
					intoExam:function(e)
					{
							
						if(e.target.id == "###")
						{
						OpenMsgDlg(""+getLanguage("auto_2488")+"");
						return;
						}
						
						var paperId = $("#"+e.target.id).attr("paperId"); 
						var parentId = e.target.id;
							
						if(IsNull(paperId))
							{
							OpenMsgDlg(""+getLanguage("auto_2489")+"");
							return;
							}
						
						var copyArr = $.extend(true, [], getRoutePath()); 
						copyArr.push({"url":"" , "title":">"});
						copyArr.push({"url":"/mainFrame/trainWeb/TrainClass/TrainClassDetail.jsp"+window.location.search, "title": this.data.title});
						var routeid = guidGenerator();
						
						sAdd(routeid, JSON.stringify(copyArr));
						
						parent.AddItem("/mainFrame/trainWeb/class/examinationDetail.jsp?parentId="+parentId 
								+"&rootId="+parentId  
								+"&paperId="+paperId
								+"&routeid="+routeid  
								
								+"&back=myExamination",
								$("#"+e.target.id).attr("title"),
								false
								);
						
						
						
					},
					intoPreExam:function(e)
					{	//考前练习相当于随机考试
						//打开考试报告
						var param={"paperId":paperId,"memberId":examinationMemberID,"type":"forexam","parentId":parentId,"rootId":parentId,"type":"forexam","title":""+getLanguage("execisetask")+"","back":"examinationDetail","isExercise":true};
						window.top.openExamination(param);
						//parent.AddItem("trainWeb/class/examinationExam.jsp?parentId="+parentId+"&type="+"forexam"+"&rootId="+parentId +"&memid="+examinationMemberID+"&back=examinationDetail"+"&isExercise="+true+"&ifameUUID="+parent.generateUUID());
					
					},
					queryReport:function(e)
					{	//打开考试报告
						var param={"id":e.target.id,"memberId":examinationMemberID};
						window.top.openExaminationReport(param);
					},
					switchto:function(index){							  
						console.log("index:"+index+",current:"+this.current);							  
						this.current=index;
						$("#nav").show();
						if(index == 1){
							nav.type='taskComment';
							nav.reloadcallback(1);
						}else{
							$("#nav").hide();
						} 

					},
				},
				data(){
					return {
						...data,
						data:{...data},
						current:0,
						propData:JSON.parse(JSON.stringify({...data,classId:parentId}))
					};
				},
				computed: {
					routepath:function(){
						var copyArr = $.extend(true, [], getRoutePath());
						
							copyArr.push({"url":"" , "title":">"});
							copyArr.push({"url":"" , "title":""+getLanguage("auto_2490")+""});
						
							
						return   copyArr;
					}
				} 
			});
			vue.data=data;
		}).catch(()=>{
			OpenMsgDlg(getLanguage("s_error_0001"), function() {
				backRoutePath(1)
			});
		})
				
		
		nav = new Vue({
			el:"#nav",
			data() {
				return {"data":nav,'index':1,'total':0,'navid':'1','type':null};
			},
			methods:{
				reloadcallback:function(pageIndex) {
					PostRequest( "/mainFrame/trainWeb/trainClass/queryTrainClassDetail", 
						function(data) { 
							if(data != null){
								// data = formatData(data);
								vue.data = data;
								// vue.voverViewRate= data.overViewRate;//更新星级标签
								var navdata = [];
								for(var i=1; i<= parseInt(data["total"]) ; ++i){
									navdata.push(i);
								}
								nav.data = navdata;													
								nav.total=parseInt(data["total"] );
							}
						}, {"id":parentId,"page":pageIndex,"rows":5,'pageType':this.type });
									
				}
			
			
			}
			
		});
			
			
		$("#back").click(function(){
			parent.AddItem("/mainFrame/trainWeb/class/myExamination.jsp");
		}); 		
	});

	function  reloadPage(){//更新当前分页
		nav.reloadcallback(IsNull(nav.$refs.navref.cur)? '1': nav.$refs.navref.cur);//解决分页无数据时nav.$refs.navref.cur为undefined的问题
	}
	function deleteClassComment(id){
		OpenConfirmDlg(""+getLanguage("auto_2157")+"", function(){
				PostRequest("/mainFrame/trainWeb/trainClass/deleteClassOverallComment", function(){
					//局部刷新
					nav.type='taskComment';
					//判断当前页的数据为空，若为空，则将分页中的cur-1
					if(vue.data.comments.length == 1){//删除前只有一条数据
						nav.$refs.navref.cur =nav.$refs.navref.cur >1? nav.$refs.navref.cur-1 : 1;
					}		
					reloadPage();
				}, {"id":id}
				);											  
			});
	}
	
</script>

</form>
</body>
</html>
