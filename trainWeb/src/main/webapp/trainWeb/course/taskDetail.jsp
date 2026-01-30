<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet" href="../css/global.css" />
<link rel="stylesheet" href="../css/train_mini.css" />
</head>
<style>
	.right_opeation{
		width: auto;
	    position: absolute;
	    top: 0px;
	    right: 0px;
	    display: flex;
	    align-items: center;
	}
	#content {
		padding: 0px;
		margin: 0px;
	    background: #222d32;
	}
	
	#left {
		position: absolute;
		top: 0px;
		width: 60px;
		height: 100%;
		background: #222d32;
	}
	
	#right {
		position: absolute;
		top: 0px;
		width: 60px;
		height: 100%;
		background: #222d32;
	}
	
	#left {
		left: 0px;
	}
	
	#right {
		right: 0px;
	}
	
	.main {
		width: auto;
		margin: 0px 60px 0px 60px;
		height: 100%;
		background: rgb(0, 0, 0);
	}
	.lang-en .main{
	   margin: 0px 70px 0px 70px;
	}
	.lang-en #left, .lang-en #right{
		width: 70px;
	}
</style>
<body>
	<form>

		<%@ include file="../../commonResource/jsp/head.jsp"%>

		<script type="text/javascript">
InitCourseCompent();
	</script>
		<div id="task">

			<div id="content">
				<div id="left">
					<ul style="list-style: none; font-size: 14px; padding: 0px; text-align: center; position: absolute; top: 50%; left: 0; right: 0; margin: 0px">
						<li style="color: rgb(162, 164, 164); cursor: pointer;">
							<svg aria-hidden="true" class="svg-icon" style="width: 1em; height: 1em;">
								<use xlink:href="#icon-lrn-chapter"></use>
							</svg>
							<p id="postMark" style="cursor: pointer;" v-on:click="openMark"><spring:message code="auto_2091"/></p>
						</li>
						<li style="color: rgb(162, 164, 164); cursor: pointer;">
							<svg aria-hidden="true" class="svg-icon" style="width: 1em; height: 1em;">
								<use xlink:href="#icon-lrn-ask"></use>
							</svg>
							<p id="postQuestion" style="cursor: pointer;" v-on:click="openQuestion"><spring:message code="auto_2231"/></p>
						</li>
						<!--  屏蔽章节入口（相关bug：102644 ）
							<li style="color: rgb(162, 164, 164); cursor: pointer;">
								<svg aria-hidden="true" class="svg-icon" style="width: 1em; height: 1em;">
									<use xlink:href="#icon-lrn-chapter"></use>
								</svg>
								<p id="postMark" style="cursor: pointer;" v-on:click="openTaskSelect"><spring:message code="taskblock"/></p>
							</li>
						 -->
					</ul>
				</div>
				<div id="taskSelect" v-if="taskSelectOpen">
					<section class="list-exam">
						<ul class="content-exam" v-for="(item, i) in tasks">
							<li v-if="item.type=='taskblock'">
								<h3 class="title" >
									{{item.name}}	
								</h3>
								<ul v-for="(sitem, i) in item.childTasklist" style="color: rgb(162, 164, 164)">
									<li  class="item">
										<span v-bind:title="sitem.name" v-bind:name="sitem.name" v-bind:id="sitem.id" v-on:click="selectOthersTask">
											{{sitem.name}}
					            		</span>
					            	</li>
					            </ul>	
					         </li>
					         <li v-if="item.type!='taskblock'">
								<ul style="color: rgb(162, 164, 164)">
									<li  class="item">
										<span v-on:click="selectOthersTask" v-bind:id="item.id">
											{{item.name}}	
					            		</span>
					            	</li>
					            </ul>	
					         </li>
			         	</ul>
			        </section>
				</div>
				<div class="main">
					<div style="width: 100%; height: 100%">
						<component :is=type :url=url :minviewtime=minviewtime></component> <!-- 根据type选择使用的组件，例如scorm或者video -->
					</div>
				</div>

				<div id="right"></div>


			</div>



			<div class="tabbable" style="margin: 10px">


				<ul class="nav nav-tabs" id="myTab">


					<li class="active" rootid="1"><a data-toggle="tab"
						href="#page2"> <spring:message code="auto_2133"/> </a></li>

					<li class="dropdown" rootid="2"><a data-toggle="tab"
						href="#page3"> <spring:message code="auto_2134"/> </a></li>
					<div class="right_opeation">
						<div style="cursor:pointer;z-index:100"> 
							<label class="pull-right inline">
								<small class="muted smaller-90"><spring:message code="auto_2232"/>:</small>
	
								<input id="readCheck" v-on:click="readOnlyMyself"  type="checkbox" class="ace ace-switch ace-switch-5">
								
								<span class="lbl middle"></span>
							</label>
						</div>
						<div style="cursor:pointer;z-index:100"> 
							<button  type='button' id="refreshQM" v-on:click="refreshQM" class="btn btn-normal btn-sm">
									<spring:message code="3000_47"/>
							</button>
						</div>
					</div>
					
				</ul>

				<div class="tab-content">
					<div id="page2" class="tab-pane fade in active box" style="width: 80%;margin:0 auto;">
						<!-- <div v-for="(item, i) in questions" :key="i"
							style="width: 840px; margin: auto; margin-top: 10px; margin-botom: 10px">
							<coursequestion :data=item> </coursequestion>
						</div> -->

						<div class="item" v-for="(item, i) in questions" :key="i">
							<coursequestion :data=item v-on:answer="answerFunc"> </coursequestion>
						</div>
					    </div>

					<div id="page3" class="tab-pane fade box" style="width: 80%;margin:0 auto;">

						<!-- <div v-for="(item, i) in marks" :key="i"
							style="width: 840px; margin: auto; margin-top: 10px; margin-botom: 10px">
							<coursemark :data=item> </coursemark>
						</div> -->
						<div class="list-item box-container"
							v-for="(item, i) in marks" :key="i">
							<coursemark :data=item v-on:answer="answerFunc"> </coursemark>
						</div>

					</div>
				</div>

			</div>

		</div>

		<div id="questionDlg">

			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
				<tr>
					<td style="width: 50px"><spring:message code="auto_964"/></td>

					<td>


						<div class="form-group">
							<input type="text" id="questionDlg_title" style="width: 100%"
								placeholder="<spring:message code='0000_required'/>" name="questionDlg_title"
								class="questionDlg_cell questionDlg_needcheck required" />
						</div>

					</td>
				</tr>


				<tr>
					<td><spring:message code="auto_2233"/></td>
					<td>


						<div class="form-group">
							<textarea type="text" id="questionDlg_content"
								style="width: 100%" placeholder="<spring:message code='0000_required'/>" name="questionDlg_content"
								class="questionDlg_cell questionDlg_needcheck required"></textarea>
						</div>


					</td>
				</tr>

			</table>

		</div>
		<div id="questionAnswerDlg">

			<div class="form-group">
						<textarea type="text" id="questionAnswerDlg_content"  name="questionAnswerDlg_content"  style="width: 100%" placeholder="<spring:message code='0000_required'/>" name="questionDlg_content" required
							class="from-group questionAnswer_needcheck questionAnwserDlg_cell"></textarea>
						<input type="hidden" id="questionAnswerId"></input>
			</div>

		</div>
	</form>

	<template id="scormtasktemplete"> 
		<iframe v-bind:src="url" style="width: 100%; height: 100%;"> </iframe> 
	</template>
	<template id="examinationtasktemplete"> 
		<iframe v-bind:src="url" style="width: 100%; height: 100%;"> </iframe> 
	</template>
	<template id="Questionnairetasktemplete"> 
		<iframe v-bind:src="url" style="width: 100%; height: 100%;"> </iframe> 	
	</template>
	<template id="videotasktemplete"> 
		<video v-bind:currentTime="currentTime" v-on:play="play" controls   controlslist="nodownload"    contextmenu="contextmenu()"  v-on:timeupdate="timeupdate" v-on:ended="ended" v-bind:src="url" id="video" style="width: 100%; height: 100%;" controls autoplay  >
			Your browser does not support the
			<code>video</code>
			element.
		</video>
	</template>
	<template id="wordtasktemplate"> 
		<iframe v-bind:src='"/mainFrame/trainWeb/js/generic/web/viewer.html?file=" + url +"#page="+remainPageIndex ' style="width: 100%; height: 100%;background:white;" id="pdfControl"> </iframe>
	</template>
	<SCRIPT LANGUAGE=javascript>
function click() {
}
function click1() {
if (event.button==2) {alert(getLanguage('x_0436')) }}
 
document.onselectstart=click;
document.onmousedown=click1;
</SCRIPT>

	<script type="text/javascript">
	 	var g_vue=null;
		var g_courseTaskid = GetRequest()["taskid"];
		var g_courseid = GetRequest()["courseid"];
		var pageTYpe = GetRequest()["type"];
		var itemId= GetRequest()["itemId"] || g_courseTaskid;//解决itemId为空，使用taskid代替
		var API = null;
		var g_answerid = null;
		var lang = getLangCode();
		function contextmenu()
		{
			return false;
		}
		if(lang === "en"){
			$("body").addClass("lang-en");
		}
		// 倒计时结束或者是其他情景的时候去除界面的提示文案
		function clearBackTip() {
			$(window.frameElement).attr("cache", '');
			$(window.frameElement).attr("stopChange", '');
		}

		function postSubTask(){

			if(g_vue.minviewtime === 0){
				 
				loopPostRequest("/mainFrame/trainWeb/Course/subTask", function(data){  

						g_answerid = eval("("+data["param"]+")")["answerid"];
						if(data["result"] == "success"){
							//判断是否任务是否需要电子签名
							if(g_vue.needsign === "1"){
								OpenSignDlg(function (signUrl) {
										var param = {
											"signUrl": signUrl,
											"answerid": JSON.parse(data.param).answerid
										};

										PostRequest("/mainFrame/trainWeb/Course/signCourseTask", function (data) {
											if (data["result"] == "success") {
												OpenMsgDlg(getLanguage("z_0277"));
											} else {
												OpenMsgDlg(getLanguage("z_0278"));
											}

										}, param);
									}, null, { title: g_vue.signTitle });
							}
						}
					  }, 
					  {
						  "taskid":g_courseTaskid,
					       "time":g_timeCount,
						   "courseid": g_courseid,
						   "itemId":itemId,
 						  },
						  function(){
							OpenConfirmDlg( getLanguage("auto_2235"), function (ret) {
								if (ret != g_cancle) {
									back();
								}
							}, { "needCancleBack": true }, true);  
						  }
					 );
					//parent.AddItem( GetRequest()["back"] + ".jsp?id="+g_courseid);	
				}else{
					 
					loopPostRequest("/mainFrame/trainWeb/Course/subTask", function(data){
						if(data["result"] != "success")
						{
							OpenMsgDlg(  data["param"]);

						}else{

							//判断是否任务是否需要电子签名
							if(g_vue.needsign === "1"){
							
								OpenSignDlg(function (signUrl) {
										var param = {
											"signUrl": signUrl,
											"answerid": JSON.parse(data.param).answerid
										};

										PostRequest("/mainFrame/trainWeb/Course/signCourseTask", function (rdata) {
										if (rdata["result"] == "success") {
											OpenMsgDlg(getLanguage("z_0277"), function () {
												OpenConfirmDlg("" + getLanguage("auto_2236") + "," + getLanguage("auto_2235") + "", function (ret) {
													g_answerid = eval("(" + data["param"] + ")")["answerid"];
													if (ret != g_cancle) {
														back();
													}
												}, { "needCancleBack": true }, true);
											});
										} else {
											OpenMsgDlg(getLanguage("z_0278"), function () {
												OpenConfirmDlg("" + getLanguage("auto_2236") + "," + getLanguage("auto_2235") + "", function (ret) {
													g_answerid = eval("(" + data["param"] + ")")["answerid"];
													if (ret != g_cancle) {
														back();
													}
												}, { "needCancleBack": true }, true);
											});
										}
									}, param);
								}, function () {
									OpenConfirmDlg("" + getLanguage("auto_2236") + "," + getLanguage("auto_2235") + "", function (ret) {
										g_answerid = eval("(" + data["param"] + ")")["answerid"];
										if (ret != g_cancle) {
											back();
										}
									}, { "needCancleBack": true }, true);
								}, { title: g_vue.signTitle });
							
							}else{
								OpenConfirmDlg("" + getLanguage("auto_2236") + "," + getLanguage("auto_2235") + "", function (ret) {
										g_answerid = eval("(" + data["param"] + ")")["answerid"];
										if (ret != g_cancle) {
											back();
										}
									}, { "needCancleBack": true }, true);
							}


							
						}
					  }, 
					  {
					  "taskid":g_courseTaskid,
				       "time":g_timeCount,
					   "courseid": g_courseid,
					   "itemId":itemId,
					  },
					  function(){
						OpenConfirmDlg( getLanguage("auto_2235"), function (ret) {
								if (ret != g_cancle) {
									back();
								}
						}, { "needCancleBack": true }, true);  
					  }
					 );
					
				}
		}
		function submit(){

			if(pageTYpe && pageTYpe ===  'detail'){
				console.error("g_vue.data", g_vue.type)
				if(g_vue.type === "videotask"){
					OpenConfirmDlg(""+getLanguage("auto_2234")+","+getLanguage("auto_2235")+"", function(ret){
						if(ret != g_cancle){
						  back();  
					  	}
					}, {}, true) 	
				}
			}else{
				if(g_hasNote){
					return;
				}
				postSubTask();
				g_hasNote=true; 				

				
			}
		}
	 	function back() {
	 		 clearBackTip();
			 clearInterval(g_interval);
			 parent.backRoutePath(1);
	 	}
		var g_param = {};
		var g_timeCount = 0;
		var g_hasNote = false;
		var g_interval = null; 
		var verifyState = false; 
		var verifyCount = 0;//验证次数
		var currentTime = 0;//视频当前时间 || 文档当前页码
		var g_timeList = [];

		$("video").on("contextmenu", function(){ ;return false;})
		function clearTimeInterval(){
			clearInterval(g_interval);
		}

		function updateRemainTime(params) {

			PostRequest("/mainFrame/trainWeb/Course/updateTaskTempCurrentTime", function () {
			},{
				"itemid":itemId,
				remainTime: params,
				verifyCount:verifyCount,
				currentTime:currentTime,
			});
		}
		function initAPI(){
			// 生成倒计时
			console.error("initAPI 倒计时");
			var pageTYpe = GetRequest()["type"];
			if( !(pageTYpe && pageTYpe ===  'detail') ){

					g_interval =setInterval(function(){
					if(g_vue != null && ( !IsNull(g_vue.minviewtime) || g_vue.minviewtime === 0 ) && parseInt( g_vue.minviewtime) >= 0 && !g_vue.examinationTime && g_vue.type !== "Questionnairetask"){
						if(verifyState){
							if(g_vue.type == 'videotask'){
								var v = document.getElementById("video");
								v.pause();
							}
							return
						}
						
						g_timeCount++;
						var eleH=1000*60*60;
						var eleM=1000*60;
						var falge = g_vue.minviewtime * 60000 > g_timeCount*1000;
						var value =   g_vue.minviewtime * 60000 - g_timeCount*1000;
						

						if(value < 0){
							value = -1 * value;
						}else{
							// 更新剩余时间
							updateRemainTime(g_timeCount)
						}
						var hour=parseInt((value%(eleH*24))/eleH);				
						var minutes=parseInt(value%eleH/eleM);				
						var seconds=parseInt(value%eleM/1000);				 
						if(g_vue.type == "wordtask"|| g_vue.type == "scormtask"|| g_vue.type == "videotask"){
							if(falge) {
								setTime( hour+":"+minutes+":"+seconds);
							}else {
								setTime('00:00:00')
							}
							// setTime( (falge ?"":"-")+ hour+":"+minutes+":"+seconds);
						}else{
							setTime("");
						}
						
					 	if((parseInt( g_vue.minviewtime) * 60 < g_timeCount )&& !g_hasNote){
					 		// 倒计时结束
						    submit();  
						    setTime("");
							   // clearInterval(g_interval);
							   // setTime("");
					    }else if(g_hasNote && g_answerid){
							 //更新观看时间
							 PostRequest("/mainFrame/trainWeb/Course/updateUseTime", function(data){ 

								 console.info("count:"+g_timeCount);
							  },{
								  "answerid":g_answerid,
						          "time":g_timeCount,
					          }, false);
						}
						
						if(g_timeList.length){
							let flag = g_timeList.findIndex(el=>{return el == g_timeCount })
							if( flag >=0 ){
								verifyState = true
								openCaptchaControlDlg({},function(result){
									if(g_vue.type == 'videotask'){
										var v = document.getElementById("video");
										v.play();
									}
									verifyCount--;
									verifyState = false
								})
							}
						}
						
				    }
				}, 1000); 
			}
			window.API = new Object();
			   API.name = "vxots";
			   API.LMSInitialize=function(param) { 
			   	console.log("LMSInitialize "+ param);
			   	return  "true" ;			    
			   };
			 API.LMSFinish=function(param){
			  	console.log("LMSFinish "+ param);
			  	return false;
			 };
		  	API.LMSGetValue=function(element){ 
		 		 console.log("LMSGetValue "+ element + "  " +" ");  
			  	if(typeof(g_param[element]) == 'undefined'){
					  if(element == "cmi.core.lesson_status"){
						  return "not attempted";
					  }
				 	 return "";
				}  
				return  g_param[element];    
		  	};
		 
		 API.LMSSetValue=function(element,value){  
		 	g_param[element]=value;
			  //cmi.core.lesson_status  completed
			console.log(element + " -------  " + value);
			if(element == "cmi.core.lesson_status" && value == "completed"){
				  submit();
				  /*
				  
				  OpenConfirmDlg(""+getLanguage("auto_2239")+","+getLanguage("auto_2240")+"", function(){
					  PostRequest("/mainFrame/trainWeb/Course/subTask", function(){
						  
						  back();
					  }, 
							  {"taskid":g_courseTaskid,
						 	  "courseid": g_courseid}
					  );
						//parent.AddItem( GetRequest()["back"] + ".jsp?id="+g_courseid);
						
					  
				  });*/
			  }  
			  return "true";
		 };
		  API.LMSCommit=function(param){
 			console.log("LMSCommit "+ param);
			return "true";
		  };
		  API.LMSGetLastError=function(){ console.log("LMSGetLastError");
			 return "0";
		  };
		  API.LMSGetErrorString=function(errorCode){console.log("LMSGetErrorString");
			  return "";
		  };
		  API.LMSGetDiagnostic=function(errorCode){console.log("LMSGetDiagnostic");
			  return "";
		  };
		  API.CheckInitialization=function(){
			 
		  }
		  API.init=function(){
			  
		  }
		  API.getAppletInfo=function() { 
			  return "";
		  }
		  API.getParameterInfo=function(){ 
			return [""];
		  } 
		  API.getCookie=function(e){
			 
		  }
		  API.start=function() { 
		  }
		  API.stop=function(){   
		  } 
		  API.destroy=function(){

			  
		  }
		}
		function resize(){
			$("#content").css("height",(	 getClientHeight() -100)+"px");
			$("#left").css("height",(	 getClientHeight() -100)+"px");
			$("#right").css("height",(	 getClientHeight() -100)+"px");
		}
	$(function() {
		$("#questionDlg").dialog(
			{
				closeText : ""+getLanguage("0000_close")+"",
				autoOpen : false,
				width : 800,
				modal : true,
				appendTo : "form",
				resizable : true,
				//show: 'fade',
				////hide: 'fade',
				title : ""+getLanguage("auto_2231")+"",
				buttons : [
						{
							text : "<spring:message code='0000_ok'/>",
							"class" : "btn btn-primary btn-minier",
							click : function() {
								
								if (!$(".questionDlg_needcheck").valid()) {
									return;
								}
								var param = {
								 "title":$("#questionDlg_title").val(),
								 "content":$("#questionDlg_content").val(),
								 "taskid":g_courseTaskid,
								 "courseid":g_courseid
								};
								 
								var url = "";
								
								if($("#questionDlg").dialog("option","title") == ""+getLanguage("auto_2231")+"")//提问
								{
									url = "/mainFrame/trainWeb/postCourseQuestion";
								}
								else if($("#questionDlg").dialog("option","title") == ""+getLanguage("auto_2091")+"")//笔记
								{
								    url = "/mainFrame/trainWeb/postCourseMark";
								}
								else if($("#questionDlg").dialog("option","title") == ""+getLanguage("auto_2156")+"")//笔记编辑
								{
									param["id"]=commonId;
									url = "/mainFrame/trainWeb/postCourseMark";
								}
								
								PostRequest(
										url,
										function(data) {
										 
											if(data["result"]=="Failed"){
												OpenMsgDlg(data["param"]);
												return;
											}
											else
												{
												reloadBottomPage(param);
												OpenMsgDlg(""+getLanguage("auto_2154")+"");
												}
											$("#questionDlg").dialog("close");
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
			$("#postQuestion").click(function(){	
			});
			$("#postMark").click(function(){
			});
		  $(window).resize(function () {
                $(window).unbind("onresize");

                resize();

                $(window).bind("onresize", this);
            });
			Vue.component('scormtask'/*名字不能有大寫*/, {
				template : $('#scormtasktemplete').html(),
				props : {
					url : null
				},
				methods : {
					into:function(e){	 
					}
				}
				
			});
			Vue.component('examinationtask'/*名字不能有大寫*/, {
				template : $('#examinationtasktemplete').html(),
				props : {
					url : null
				},
				methods : {
					into:function(e)
					{
						  
						 
					}
				}
				
			});
			Vue.component('Questionnairetask'/*名字不能有大寫*/, {
				template : $('#Questionnairetasktemplete').html(),
				props : {
					url : null
				},
				methods : {
					into:function(e){
							  
							 
					},
				},
				mounted: function () {
				}
				
			});
		 
			Vue.component('wordtask'/*名字不能有大寫*/, {
				template : $('#wordtasktemplate').html(),
				props : {
					url : null
				},
				data(){
					return{
						remainPageIndex:0,
					}
				},
				methods : {
					into:function(e){
					
					}  
				},
				mounted: function () {
					
					const iframe = document.getElementById('pdfControl');

					iframe.addEventListener('load', () => {
						const iframeDocument = iframe.contentDocument || iframe.contentWindow.document;
						iframeDocument.addEventListener('pagerendered', function (e) {
							var pageNumber = e.detail.pageNumber;
							currentTime = pageNumber -1
						
						}, true);
					})			

					var _this=this;
					var pageTYpe = GetRequest()["type"];
					let minviewtime = _this.$parent.minviewtime
					
					PostRequest("/mainFrame/trainWeb/Course/getTaskTempCurrentTime", function (data) {

						g_timeCount = data?.remainTime || 0
						let totalVerifyCount = _this.$parent.checkOnlineTime
						_this.remainPageIndex = data?.currentTime

						if( GetRequest()["isFinished"] == "false"){

							let timeList = []
							let restTime = minviewtime*60
							let totalTime = restTime - 30
							let gap = Math.floor(totalTime / totalVerifyCount)

							for (let i = 0; i < totalVerifyCount; i++) {
								let time =''
								time = gap*(i+1)
								timeList.push(time)
							} 
							g_timeList = timeList
							console.log('timeList',timeList);
						}

						
					},{ "itemid":itemId });



					SendRequest("/mainFrame/CommonResource/donwloadFile",function(data){

					},{"file": this.url});

					if(_this.$parent.minviewtime==0 && !(pageTYpe && pageTYpe ===  'detail')){
							/*  PostRequest("/mainFrame/trainWeb/Course/subTask", function(){
								//文档类型，若最小时间为0则直接设置为完成	
								
							}, {"taskid":g_courseTaskid,"time":g_timeCount,"courseid": g_courseid}
							); */
					}
				}
				
			});
			Vue.component('videotask'/*名字不能有大寫*/, {
				template: $('#videotasktemplete').html(),
				props: {
					url: null,
					minviewtime: 0,
				},
				data(){
					return {
						timeUpdataCount:0,
					}
				},
				created: function () {
					// `this` 指向 vm 实例
					return;
				},
				mounted () {

					//视频初始化
					let _this = this;

					PostRequest("/mainFrame/trainWeb/Course/getTaskTempCurrentTime", function (data) {

						g_timeCount = data?.remainTime || 0

						if(data.currentTime){
							let video=document.getElementById("video");
							video.currentTime=data.currentTime;
						}
						let totalVerifyCount = _this.$parent.checkOnlineTime


						if( GetRequest()["isFinished"] == "false"){

							let timeList = []
							let restTime = _this.minviewtime*60
							let totalTime = restTime - 30
							let gap = Math.floor(totalTime / totalVerifyCount)

							for (let i = 0; i < totalVerifyCount; i++) {
								let time =''
								time = gap*(i+1)
								timeList.push(time)
							} 
							g_timeList = timeList
							console.log('timeList',timeList);

						}

						
					},{ "itemid":itemId });

					SendRequest("/mainFrame/CommonResource/donwloadFile",function (data) { 

					}, { "file": this.url });					

					if (_this.$parent.minviewtime == 0 && !(pageTYpe && pageTYpe === 'detail')) {
						/* PostRequest("/mainFrame/trainWeb/Course/subTask", function(){//文档类型，若最小时间为0则直接设置为完成	
							
						}, {"taskid":g_courseTaskid,"time":g_timeCount,"courseid": g_courseid}
						); */
					}
				},

				methods:{
					contextmenu: function (e) {
						return false;
					},
					into: function (e) {
					},
					timeupdate: function (e) {
					
						var v = document.getElementById("video");
						currentTime = v.currentTime
				
					},
					play: function (e) {

						/* var that = this;
						var v = document.getElementById("video");
						var i = window.setInterval(function () {
							  if(v.ended){      	
								  clearInterval(i);
										submit();        
							  }
						}, 20);	 */
					},
					ended: function (e) {
						console.error("" + getLanguage("auto_2241") + "");
						//	submit();	
					}
				},
				
			});
		
		
			var param={"taskid": g_courseTaskid,"courseid":	g_courseid ,"itemId":itemId};
			ShowLoading();
			formatAjaxToPromise({
				url: "/mainFrame/trainWeb/Course/getCourseMemberTaskInfo",
				data: param,
				processData: true
			}).then((data)=>{
				HidenLoading();
				if(!IsNull(data.result__code)){
					if(data.result__code=="701"){
						tologin();
					}else{
						var message = data.message || getLanguage("s_error_0001");
						OpenMsgDlg(message, function() {
							back();
						});
					}
					return;
				}
				g_timeCount=data.currentCount;
				initAPI();
				data.taskSelectOpen=false;
				
				if(data.type =='examinationtask' && data.typeText == getLanguage('3000_79')){
					
					const canswtich = data.canSwitch==='1'
					data.url =data.url+ '&canSwitch='+canswtich+'&switchTime='+data.switchTime+'&canCheckOnline='+data.canCheckOnline+'&checkOnlineTime='+data.checkOnlineTime
				}
			
				//本页Vue实例，所有数据在data这里得到
				g_vue = new Vue({
					el : '#task',
					data(){  
						return	data
					},
					methods : {
						openQuestion: function(e) {
								$("#questionDlg").dialog("option", "title",""+getLanguage("auto_2231")+""); 
								$(".questionDlg_cell").val("");
								$("#questionDlg")
								.dialog("open");
						},
						answerFunc: function(item) {
							console.error("didididiidididi", item);
							openAnswerWindow(item.id);
						},
						openMark: function(e) {
							$("#questionDlg").dialog("option","title",""+getLanguage("auto_2091")+""); 
								$(".questionDlg_cell").val("");
								$("#questionDlg")
								.dialog("open");
						},
						openTaskSelect: function(e) {		
							//开关章节选择窗口
							this.taskSelectOpen=!this.taskSelectOpen;		 
						},
						selectOthersTask:function(e){			 
							// OpenConfirmDlg(""+getLanguage("auto_2242")+"", function(){
									//切换课程任务		
								if(parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
											+ g_courseid + "&taskid=" +e.target.id
											+ "&back=trainWeb/course/CourseDetail", $("#"+e.target.id).html(),
											false,{"poplast":"1","cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"}))
									{
									
									}						 
						//});
						},
						refreshQM:function(e){
							//需要单独得到数据刷新tab页
							reloadBottomPage(param);
						},
						readOnlyMyself:function(e){
							var paramData={"taskid":	g_courseTaskid,"courseid":	g_courseid};
							if(e.target.checked){
								
								paramData["readField"]="checked";
							}
							
							reloadBottomPage(paramData);
						}
					}
				});
			}).catch(()=>{
				OpenMsgDlg(getLanguage("s_error_0001"), function() {
					back();
				});
			})			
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
									"id":commonId,
									"content":$("#questionAnswerDlg_content").val(),
									"taskid":g_courseTaskid,
									"courseid": g_courseid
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
													reloadBottomPage(param);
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
				resize();
			});
			var commonId="";
			function openAnswerWindow(id){
				$("#questionAnswerDlg").dialog("option", "title",""+getLanguage("auto_2112")+""); 
				commonId=id;
				$(".questionAnwserDlg_cell").val("");
				$("#questionAnswerDlg").dialog("open");
			}
			function editAnswerWindow(id,content){
				commonId=id;
				$("#questionAnswerDlg").dialog("option", "title",""+getLanguage("0000_title_edit")+""); 
				$(".questionAnwserDlg_cell").val(content);
				$("#questionAnswerDlg").dialog("open");
			}
			function deleteCourseMark(id){
				commonId=id;
				OpenConfirmDlg(""+getLanguage("auto_2155")+"", function(){
					PostRequest("/mainFrame/trainWeb/Course/deleteCourseMark", function(){
						//局部刷新
						var param= {"taskid":g_courseTaskid,"courseid":	g_courseid};
						reloadBottomPage(param);
					}, {"id":commonId}
					);
						//parent.AddItem( GetRequest()["back"] + ".jsp?id="+g_courseid);
						
					
				});
			}
			function editCourseMark(id){
				commonId=id;
				
				$("#questionDlg").dialog("option","title",""+getLanguage("auto_2156")+""); 
					$("#questionDlg_title").val($("#"+id).attr("title"));
					$("#questionDlg_content").val($("#"+id).attr("content"));
					$("#questionDlg").dialog("open");
			}
			function reloadBottomPage(param){
				if(document.getElementById("readCheck").checked){
					param["readField"]="checked";
				}
				PostRequest(
							"/mainFrame/trainWeb/Course/getCourseMemberTaskInfo",
							function(data) {
								g_vue.marks=data["marks"];
								g_vue.questions=data["questions"];
							},param);
			}
	</script>
</body>
</html>
