<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="examinationtask"/></title>

<link rel="stylesheet" href="../css/global.css" />
<style>
	html, body, form {
		height: 100%;
		width: 100%;
		overflow: hidden;
	} 
	.questionblock img{
		max-width: 100%;
		max-height: 800px;
	}
	.questionblock video{
		max-width: 100%;
		max-height: 800px;
	}
	.examPage {
		height: 100%;
		width: 100%;
		overflow: hidden;
		display: flex;
        background: #fafafa;

		/* flex-direction: column; */
	}
	.examPage #exam{
	    width: 100%;
	    margin: auto;
		display: flex;
		justify-content: center;
	    height: 100%;
	    overflow: hidden;
	    position: relative;
    }
    .examPage .examDetail{
    	padding: 0px;
	    flex: 1;
	    overflow: auto;
        background: #fff;
    }
    .examPage #exam .examWrap{
   	    flex: 1;
		overflow: hidden;
		box-shadow: 0 9px 12px rgba(0,0,0,0.18);
		/* border-left: 1px solid #dad8d8; */
		/* border-right: 1px solid #dad8d8; */
	}
	.examPage .examDetail::-webkit-scrollbar{ /*滚动条优化*/
		width:6px;
		height:10px;
    }
	.examPage .examDetail::-webkit-scrollbar-track{
		background: rgb(239, 239, 239);
		border-radius:8px;
	}
	.examPage .examDetail::-webkit-scrollbar-thumb{
		background: #dad8d8;
		border-radius:10px;
	}
	.examPage .examDetail::-webkit-scrollbar-thumb:hover{
		background: rgba(180, 179, 179, 0.835);
	}
	.examPage .face-camera{
   	    width: 17%;
    	background: #fff;
		padding: 5px;
	    box-shadow: 0px 2px 2px 2px #eee;
	    max-height: 100%;
		margin-right: 40px;
		overflow: hidden;
    }
    .examPage .answerSheet{
   	    width: 15%;
    	margin-left: 40px;
    	background: #fff;
	    box-shadow: 0px 2px 2px 2px #eee;
	    padding: 8px;
	    max-height: 100%;
	    overflow-y: auto;
    }
    .examPage .answerSheet .closeIcon {
		position: absolute;
		right: 0;
		top: 15px;
	    width: 24px;
	    height: 24px;
	    transform: translateX(-110%);
	    background-repeat: no-repeat;
	    background-position: center;
	    background-size: 60%;
	    background-image: url("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAYAAACqaXHeAAAE8ElEQVR4Xu2b3WscVRTAz7m7m2hbJQp+/AOiiKUPCraYNIYW0ahFFKqgYHwNYWZuDNF/oSHZvTObp7wY8EGLYF+kTdW0tgqKX6APPogfFbXFUjDRtlsT5h65sBN2p7uzOzP3zuyS7OPunTP397vn3LlzZxZhm39wm/PDjoA8M8C27VeI6JrneSfy6kcuGTA5OblnYGDgJACM1MFPra2tPb+8vHwjaxGZC5iZmdm9ubm5ioiPhmDP+L4/Xq1W/8tSQqYCIuAD5swlZCagC/hcJGQiQNV8qVT6CBH3h9K7BgC3hlOeiFbX19efyWJOMC6gDv9xuOaJ6AYiPo2Iu4nofQAo5jEnGBXQLu0VPBGNe553VkFzzp/NS4IxAd3CB6OelwQjAuLC5ylBu4Ck8HlJ0CogLXweErQJ0AWftQQtAnTDZykhtQBT8FlJSCXANHwnCUS0UqvVjiwtLW0mvYFKLCAreNMSEgnIGt6khNgC8oJvlCClPIGIhca0T1oOsQTkDR8A27b9AgAc1yGhawG9Aq9bQlcCeg1ep4SOAkzBz87O3raxsfEcEV0vlUor8/Pz15JcytKWQ6SAiG2sDSnlk8H9fNyO27Z9PwB8ioh3qWOJ6I9isTi8sLDwW9xYqn0aCW0FRMET0RHXdU8n7GwTfBAjLwktBWQNn6eEmwTkBZ+XhCYBpuCnpqYeKBaL5wDg7tDi5Toi7mpRSr8DwEEhxIWEZdb1OmFLgEn4QqFwPpjwGoBqUsrDjLFdRHQSEUshOZlMjFsCHMd5CwAmWhgfF0KcSjgSLSc8AFDPAw4JIT5XcR3HOWxCgmVZLzHG3gn3nYgWXNedUd9vCbBt+3KLUTIOH3TOlATbtl9ExHdD2fW967r7mgQ4jrMMAK8GDaWUT3met6Jz5InoKiI+EYx8OLYpCZzzo0R0vOF8c0KIN5oETExM3DI0NPQmET1IRMc8z/tGNzxjbKxSqXwdFbcu4QNEHNQ5J1iWNcwY40T0peu6x4LYHZfCcSSEV3gNl7ar3cAH7Tnno1LK07oltGLRJkAXfNYStAiIgP+HMXaoU9q3y7IsMiG1gCj4QqFwsFwufxenjMJtlQQiUpfhpsfo6t6BMba/Uqn8mSZ+KgGm4RsukQcAYLXFuwQXEHE4jYTEArKCNy0hkYAI+L8LhcJY2rRvl9KO42jPhNgCouCllMPVavWHNDXZ6VglgYg+RMQ9obaJyiGWgLzhGy6Rj0gpz+qQ0LWAXoHXLaErAe3gAeCK7/ujptM+Yp2QOhM6CoiCZ4w9Vi6Xf+xUtyZ/55ynkhApoNfhQ+WgXr+9Pe7E2FZAv8AHwNPT0/t831c7T7EktBQQMeH9VV/e5pr27UoqiYSbBETB+75/YHFx8VeTNZ02dlwJTQL6HT5UDmqdcEenOWFLgGVZ9zHGPgtvXQPAJd/3R6rV6s9pRyfL4znne6WU5zpJaNwUPYOIY6FtqIuMsdFKpfJTlp3XdS5VDlLKTwBgKMT1nuu6R9V3jQIuIeK9QUMiuoiII0KIX3R1KI84KhOI6HxIwrdCiIfDAl5HxPl6J9VT2seTPpnJAzTqnJZlPYSI6pX9e+rtXhNCqF3w5r/Ncc5HpJR7BwcH356bm/u310DS9IdzficRvUxEX7iu+1UQq+NSOM1J++HYHQH9MEom+7iTASbt9kPsbZ8B/wMuoAWMEM+81wAAAABJRU5ErkJggg=="); 
     }
    .examPage .answerSheetIcon{
    	background-color: #fff;
    	position: absolute;
    	background-repeat: no-repeat;
    	background-size:22px;
    	background-position: 5px center;
	    border: 1px solid #1b6aaa;
        color: #1b6aaa;
	    height: 40px;
	    padding-left: 30px;
	    line-height: 40px;
	    right: 26px;
	    padding-right: 7px;
	    top: 5px;
	    border-radius: 5%;
    	background-image: url('data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAwCAYAAABXAvmHAAADWElEQVRoQ+2aQVLbMBSG/+dxgF1tLtBkhmTbcIKmJ4AbUJYkC8IJSk9AWBCWDTcIJyg9QdMt6Qz0AtjdFeLqdWSqjOI4xjgyUWeaXZJn+f+kp6f3JBFSPt7JjeesTU4YaBJRM83mJX5j5hEBI/FQOQqPamHaOyn5o9f/vkvMn4jgvYTIPO9gRshE+2F7a5i0nwHwzm+qJKKvNolXgmMIx90OD2q3OsQMgH82HhJhJ0+vrMKGGZdBp767EGCzP+YZYYyP4sHtLfK/MiEe52HUBeGDPgpBp+6nAkj3cTi60f+8a9fn5kiZotPaTnaqILemu9FUoHc+bjmMz/YD4F14UL9SOv8DlO1S8y605Aj8nSuHcpErQzwzD/FQuVCBwziA378eEehNGeKnbTKd3nW2uvK7cYC5UFsCCQNfgna9VQrASyx2AjgK2/VeKQCyUe/suumAZlZEEwMhCCHIHepx3rgLmRD6nDb+A8yl248px9JhlJhvhUMX+qqaL5VYch0wGUZlipxMzpIQxl3I749DAl49x4+zbAXzdthpjBbZGAfY7F8PANozAcDgb0G7kbmiGwdQYRQOLVdyCg6zel51UCkAJno/bxvGAWSlhPXfOw5xNY8IITiEU7lM1rJ5ni1lJS6aSoh71y9SmhofgaLJnKDZ+K0qQLn3w8Bg0SgZBzA5Aro4GZGY0Qs7jYHuXsYB4jmwNtl1QPnmQEqCpgSqzpDiwfRa7kcJ5n0dwjhA3smXxy7eBYQ4VuLVMzqEPuIM/Aza9ZnwvfKi3u+Prwh4mwRWEHKukEAXxNU0F1s5gHRJWp9cpZWpSXdKG9WVA8Qr+xIQVgAsA2ENQFEIqwCKQFgHkAXBjB9M1NUPOqwESIOQ4kHMAPl871ZVXmUtgA4BJm8qnrml1xFWA0wh1qIBCC1OiJf/Ww+gILABL62m+CcAsvIq6wHi7XxEexBcTdtHsh5A3wVh8G3QbtT0EdEA7Dzk88/GgX5unSxNZ04h58pFwrH45Z4WqWXz1ANZNvEx60Z0CMaxssusB6RR0XJxWbF5n3/yoDu+asCRvGBhbOswr7in7GTvM7nNzKsGccyNyzwe2AQRiwe9f/Kyh+qF2P/WJ734uk3ZB3oZXS+L/fi6zX2lu2ge/gFAiuRPYB/jCwAAAABJRU5ErkJggg==')
    } 
    .examPage .answerSheetIcon:hover,
    .examPage .answerSheet .closeIcon:hover{
   	    cursor: pointer;
	}
	.username{
		display: flex;
		justify-content: center;
		padding: 10px 5px 20px 5px;
		border-bottom: 1px solid #d8d8d8;
		font-size: 16px;
		font-weight: 600;
	}
	.btn-primary[disabled]{
		color: #fff !important;
	}
	.btn[disabled]:hover{
		cursor: not-allowed;
	}
</style>
</head>
<body
	style="background-color: rgb(138, 138, 138); font-family: Helvetica Neue, Helvetica, PingFang SC, Hiragino Sans GB, Microsoft YaHei, Arial, sans-serif">
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<script type="text/javascript">
			InitQuestionExam()  
		</script>	
		<!-- #section:basics/navbar.layout -->		<div class="examPage">
			<div :readonly="readonly" style="width: 100%; margin: auto" id="examDom">
				<template id="examinationExamTemplate">
					<div :readonly="readonly" style="width: 100%; margin: auto" id="exam">
						<div class="face-camera">
							<div style="display: flex;justify-content: center;">
								<img :src="emheader ? '/mainFrame/CommonResource/downTrainHeadFile?imgUrl='+emheader : '/mainFrame/mainFrame/images/avatar.png'" width="100" height="100" style="border-radius: 50%;" alt="">
							</div>
							<div class="username"><spring:message code='2001_16'/>：<span style="color: #ff9e2e;">{{userName}}</span> </div>
							<div class="countTime" v-show="!isExercise && examinationTime>0">
								<div style="text-align: center; margin: 30px 0 10px 0;font-size: 16px;color: #000;"><spring:message code='x_0281'/></div>
								<div v-show="examinationTime > 0" style="text-align: center; margin: 0 0 20px 0;">
									<div v-show="readonly && !isExercise" style="font-family:arial;color:red;font-size:20px ;  " id="eTime">{{examinationTime|formatDate}}</div>
								</div>
							</div>
							<iframe src="/mainFrame/trainWeb/trackingjs/examples/face_camera.html" frameborder="0" height="220"></iframe>
						</div>
						<div class="examWrap diF">	
							<div class="examDetail" style="padding: 0px">
								<div class="questionblock" style="padding: 20px;margin-bottom:10px;">
									<div>
										<h3 class="questionExamName">&nbsp&nbsp{{examinationTitle}}</h3>
									</div>
									<div>
										<div>&nbsp&nbsp {{calcExaminationQuestionDesc}}</div>
										<div style="margin:5px 0 0 12px;font-family:arial;color:red;">
											{{answerModel == 1 && (!canCheckBack || canCheckBack ==='false' || canCheckBack ===false) ? backCheck : ''}}
										</div>
										<div style="margin-top:10px;font-family:arial;color:black;font-size:18px;">&nbsp&nbsp{{examinationProfile}}</div>
										
									</div>
								</div>
								<div 
									v-for="(item ,i) in data" 
									:key="i" 
									class="row questionblock" 
									:style="{'margin': '0px'}"
								>
									<component v-if="(initDone||item.questiontype!='questionGroup')" v-show="(answerModel === '1' && defaultShowNum === i) || answerModel !== '1' " :group="JSON.parse(autoGroup)" :pre="pre" :is=item.questiontype :no=item.no :data=item :groupinfo="groupInfo"></component>
								</div>
								<div class="row"
									style="margin: 0px;   padding: 20px">
									<div class="col-md-12 text-center" v-if="initDone">
										<button  type='button' class="btn btn-primary" v-if="showSwitchBtnFlag" :disabled="previousDisableFlag" v-on:click='previous'><spring:message code="s_exam_0010"/></button>
										<button  type='button' class="btn btn-primary" v-if="showSwitchBtnFlag" :disabled="nextDisableFlag"  v-on:click='next'  ><spring:message code="s_exam_0011"/></button>
										<button  type='button' class="btn btn-primary" v-if="showSubmitBtnFlag" v-on:click='sub'><spring:message code="submit"/></button>
									</div>
								</div>
							</div>
						</div>
						<div class="answerSheet" v-show="showAnswerSheet">
							<div class="" style="padding: 0px">
								<div class="col-md-12 questionblock" style="margin: 0px;  ; padding: 20px;padding-bottom: 0px;">
									
									<div class="row ">
										<answersheet :data="data" :pre="pre" @changeshow="switchQuestion"/>
									</div>
								</div>
							</div>
							<div class="closeIcon icon"  @click="changeAnswerSheet"></div>
						</div>
						<div class="answerSheetIcon" v-show="!showAnswerSheet" @click="changeAnswerSheet">
							<spring:message code="auto_2545"/>
							<span v-show="examinationTime > 0"  v-if="readonly && !isExercise" style="font-family:arial;color:red;font-size:20px ;  ">({{examinationTime|formatDate}})</span>
						</div>
					</div>
				</template>
			</div>
		</div>
	</form>
	<script type="text/javascript">
	 var vue=null;
	 var rootId=GetRequest()["rootId"];
	 var paperId=GetRequest()["paperId"];
	 var parentId=GetRequest()["parentId"];
	 var examinationMemberID= GetRequest()["memid"];
	 var type= GetRequest()["type"];

	 var canSwitch= GetRequest()["canSwitch"] === "true";//可以切换浏览器
	 var switchTime= GetRequest()["switchTime"];
	 var canCheckOnline= GetRequest()["canCheckOnline"] === "true";//是否弹出验证码
	 var checkOnlineTime= GetRequest()["checkOnlineTime"];
	// var ifameID=window.frameElement.id;
	 var g_readonly = null;
	  var isExercise=false;
 	// 提交之后清除全局提示 
	function clearBackTip() {
		$(window.frameElement).attr("cache", '');
		$(window.frameElement).attr("stopChange", '');
	}
	 //是否只读
	 if(IsNull(GetRequest()["readonly"])){
	 	  g_readonly = false;
	 }else{
 		  g_readonly = GetRequest()["readonly"]
	 }
	 //是否为随机考试
	 if(IsNull(GetRequest()["isExercise"])){
		 isExercise = false;
	 }else{
		 isExercise = GetRequest()["isExercise"]
	 }
	 function clearTimeInterval(){
		clearInterval(vue.timer);
	 }

	 function getCurrnetVue(){
		 return vue;
	 }

	 $(function(){
		
		if(isExercise){
			window.removeEventListener("keydown", refreshKeyDown);
			ShowLoading();
			//课程的练习与考试的练习
			var execiseParam={"memid":examinationMemberID,"id":paperId,"type":type,"parentId":parentId,"rootId":rootId};
			var execiseUrl="/mainFrame/trainWeb/ExaminationPageFolder/getExaminationPaperPreExercise";
			PostRequest(execiseUrl,function(data) {
				HidenLoading();
				data["readonly"]=!g_readonly;
				if(!IsNull(GetRequest()["pre"])){
		 			data['pre']=true;
		 		}else{
		 			data["pre"] = false;
		 		}
				$("#eTime").hide();	 
				data.autoGroup = false;
				data.groupInfo ={};
				data.showAnswerSheet = true;
				data.isExercise = true;
				data.answerModel = g_readonly ? "0" : (data.state || "0"); // 顺序加载题目
				if(data.answerModel === "1") {
					data.autoGroup = false
				}
				data.defaultShowNum = 0;
				data.totalquestion = data._totalquestion;
				data.initDone=false;
				$.each(data.data, function(index, item) {
								
					if(data.isCache){
						item.isCache=true;
					}
				})
					vue=new Vue({
						el:"#examDom",
						template: $("#examinationExamTemplate").html(),
						computed : {
							calcExaminationQuestionDesc: function(){
								var title = ""+getLanguage("auto_1787")+"" +this._data._totalquestion +   " "+getLanguage("auto_1788")+""  +parseFloat(this._data._totalScore).toFixed(1) + ""+getLanguage("auto_1790")+"";
								if(!IsNull(this._data._passmark )){
									 title += ","+getLanguage("auto_2012")+""
									   	+ (parseFloat(this._data._totalScore) > 0 ?((parseFloat(this._data._passmark) * parseFloat(this._data._totalScore)) / 100).toFixed(1):0)
									 	+""+getLanguage("auto_1790")+"";
								 }
								 if(!IsNull(this._data._time )){
									 title += ","+getLanguage("auto_1791")+" "+ this._data._time +" "+getLanguage("auto_1792")+"";
								 }
								 return title;	
							} ,
							showSwitchBtnFlag: function() {
								var flag = false;
								if(this.answerModel === "1" && this.readonly && this.totalquestion > 1) {
									flag = true;
								}
								return flag
							},
							showSubmitBtnFlag: function() {
								var flag = this.readonly;
								var item = this.data[this.defaultShowNum];
								if(flag && this.answerModel === "1" && this.defaultShowNum >= 0 ) {
									if(item.questiontype === "fillquestionexam" || item.questiontype=== "essayquestionexam") {
										var no = g_componentParentmap[item.id].data.no;
										if(no !== this.totalquestion){
											flag = false
										}
									}else if(item.no !== this.totalquestion) {
										flag = false;
									}
								} 
								return flag;
							},
							nextDisableFlag: function() {
								if(this.answerModel === "0") {
									return true;
								}
								var flag = true;
								var item = this.data[this.defaultShowNum];
								var no = this.defaultShowNum;
								if(item.questiontype === "fillquestionexam" || item.questiontype=== "essayquestionexam") {
									var no = g_componentParentmap[item.id].data.no;
								}else{
									no = item.no;
								}
								if(no !== this.totalquestion){
									flag = false;
								}
								return flag;
							},
							previousDisableFlag : function() {
								if(this.answerModel === "0") {
									return true;
								}
								var flag = true;
								var item = this.data[this.defaultShowNum];
								var no = this.defaultShowNum;
								if(item.questiontype === "fillquestionexam" || item.questiontype=== "essayquestionexam") {
									no = g_componentParentmap[item.id].data.no;
								}else{
									no = item.no;
								}
								if(no !== 1){
									flag = false;
								}
								return flag;
							}
						},
						methods:{
							sub:function(e){ // 提交
								submitFunction();
							},
							changeAnswerSheet: function() {
								this.showAnswerSheet = !this.showAnswerSheet;
							},
							previous: function() {
								var that = this;
								function getPrevious(i) {
									var item = that.data[i];
									if(i < 0 && !item){
										return;
									}
									if(item.questiontype === "questionGroup"){
										getPrevious(i-1);
									}else if(IsNull(item.refShowList)){
										that.defaultShowNum = i;
									}else if(g_componentParentmap[item.id].data.canshow){
										that.defaultShowNum = i;
									}else{
										getPrevious(i-1);
									}
								}
								getPrevious(that.defaultShowNum - 1);
							},
							next: function() {
								var that = this;
								function getNext(i) {
									var item = that.data[i];
									if(!item){
										return;
									}
									if(item.questiontype === "questionGroup"){
										getNext(i+1);
									}else if(IsNull(item.refShowList)){
										that.defaultShowNum = i;
									}else if(g_componentParentmap[item.id].data.canshow){
										that.defaultShowNum = i;
									}else{
										getNext(i+1);
									}
								}
								getNext(that.defaultShowNum+1);
							},
							switchQuestion: function(i,id) {
								if(this.answerModel === "1"){
									this.defaultShowNum = i;
								}else{
									//滚动到指定id位置
									$("#"+id)[0].scrollIntoView({behavior:"smooth",block:"center",inline:"start"});
								}
								
							},
							setAutoSave:function(){
										
										//定时器30秒保存一次考试信息
										this.autoSaveFunc=setInterval(()=>{
											console.log("定时器自动保存成绩");
											vue.tempSave();
											
										},10000);
									},
							tempSave:function(){
								var courseId=GetRequest()["courseId"];

								var taskId=GetRequest()["taskId"];
								
								var courseParam={
									"id":vue.execiseId,	 
									"taskid":taskId,
									"courseid":courseId,
									"parentId":parentId,
									...vue._data,
									"data":JSON.stringify(vue.data),
								};
								courseParam["token"]=sGet("token");

								PostRequest("/mainFrame/trainWeb/autoSaveTempExamination", 
									function(data){
										//alert("保存成功");
										//缓存进度成功后初始化全局变化次数为0
										vue.globleChangeCount=0;
									},
									courseParam);

							},
						},/* method */
						data(){
							  return {
								...data,
								globleChangeCount:0,
								userName:sGet('UserName'),
								backCheck:getLanguage('x_0282')
							};
					  	},
						mounted(){
					  		this.initDone=true;
							//自动中断保存
							if(IsNull(GetRequest()["pre"])){
								this.setAutoSave();
							}
							initVideo();
					  	},
					  });/* vue */
					  if(!IsNull(data["result"])){
							if(data["result"] == "Failed"){
								var errorInfo = data["param"] || ""+getLanguage("auto_2013")+""
								OpenMsgDlg(errorInfo);
								backRoutePath(0);						
								window.top.deleteElement("openExaminationInner");
								window.top.deleteElement("examinationDlg");
								return;
							}
						
						}
					},/* PostRequest*/
						execiseParam	
				);
		}else{
			ShowLoading();
			window.removeEventListener("keydown", refreshKeyDown);
			window.addEventListener("keydown", refreshKeyDown, false);
			PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/getExaminationPaperInner",
					function(data) {
						HidenLoading();
						data["readonly"]=!g_readonly;
						if(!IsNull(GetRequest()["pre"])){
							data['pre']=true;
						}else{
							data["pre"] = false;
						}
						//判断禁止复制、粘贴、剪切
						if(data.forbidOper&&data.forbidOper==true){
							document.oncontextmenu=function(){
								return false;
							};
							document.onselectstart=function(){
								return false;
							}
							document.oncopy=function(){
								return false;
							}
							document.oncut=function(){
								return false;
							}
							document.onpaste=function(){
								return false;
							}
						}
						// console.log(data);
						//保存开始时间
						var startTime=new Date();
						//data["examinationTime"] = 0;
						// 生成一个groupInfo的参数，用来管理分组component的显示和隐藏
						var groupInfo = {};
						var defaultShowNum =  -1;
						$.each(data.data, function(index, item) {
							
							if(data.isCache){
								item.isCache=true;
							}
							
							if(data.autoGroup && item.questiontype === "questionGroup"){
								groupInfo[item.groupQuestiontype] = item;
							}else{
								if(defaultShowNum < 0 && (IsNull(data.data[index].refShowList) || data.data[index].refShowList.length <= 0)) {
									defaultShowNum = index
								}
							} 
							
						})
						data.groupInfo = Object.assign({}, groupInfo);
						data.showAnswerSheet = true;
						data.isExercise = false;
						data.initDone=false;
						data.answerModel = g_readonly ? "0" : (data.state || "0"); // 顺序加载题目
						data.defaultShowNum = defaultShowNum;
						data.totalquestion = data._totalquestion;
						if(data.answerModel === "1") {
							data.autoGroup = false
						}
						data.switchTime = data.isCache ?data.restSwitch:switchTime
						data.canCheckOnline = canCheckOnline
						data.checkOnlineTime = checkOnlineTime
						console.log('data',data);
						vue=new Vue({
							el:"#examDom",
							template: $("#examinationExamTemplate").html(),
							computed : {
								calcExaminationQuestionDesc: function(){
										var title = ""+getLanguage("auto_1787")+"" +this._data._totalquestion +   " "+getLanguage("auto_1788")+""  +parseFloat(this._data._totalScore).toFixed(1) + ""+getLanguage("auto_1790")+"";
										if(!IsNull(this._data._passmark )){
											title += ","+getLanguage("auto_2012")+""+ 
										(parseFloat(this._data._totalScore) > 0 ?((parseFloat(this._data._passmark)* parseFloat(this._data._totalScore))/100).toFixed(1):0)
										+""+getLanguage("auto_1790")+"";
										}
										if(!IsNull(this._data._time )){
											title += ","+getLanguage("auto_1791")+" "+ this._data._time +" "+getLanguage("auto_1792")+"";
										}
									return title;
								}, 
								showSwitchBtnFlag: function() {
									var flag = false;
									if(this.answerModel === "1" && this.readonly && this.totalquestion > 1) {
										flag = true;
									}
									return flag
								},
								showSubmitBtnFlag: function() {
									var flag = this.readonly;
									var item = this.data[this.defaultShowNum];
									if(flag && this.answerModel === "1" && this.defaultShowNum >= 0 ) {
										if(item.questiontype === "fillquestionexam" || item.questiontype=== "essayquestionexam") {
											var no = g_componentParentmap[item.id].data.no;
											if(no !== this.totalquestion){
												flag = false
											}
										}else if(item.no !== this.totalquestion) {
											flag = false;
										}
									} 
									return flag;
								},
								nextDisableFlag: function() {
									if(this.answerModel === "0") {
										return true;
									}
									var flag = true;
									var item = this.data[this.defaultShowNum];
									var no = this.defaultShowNum;
									if(item.questiontype === "fillquestionexam" || item.questiontype=== "essayquestionexam") {
										var no = g_componentParentmap[item.id].data.no;
									}else{
										no = item.no;
									}
									if(no !== this.totalquestion){
										flag = false;
									}
									return flag;
								},
								previousDisableFlag : function() {
									if(this.answerModel === "0") {
										return true;
									}
									var flag = true;
									var item = this.data[this.defaultShowNum];
									var no = this.defaultShowNum;
									if(item.questiontype === "fillquestionexam" || item.questiontype=== "essayquestionexam") {
										no = g_componentParentmap[item.id].data.no;
									}else{
										no = item.no;
									}
									if(no !== 1){
										flag = false;
									}
									return flag;
								}
							},
							methods:{
								getCodeValue: function(e){
									var ret = "";
										this.$children.filter(function(item){
											if(typeof(item.getCodeValue) != 'undefined'){
											ret = item.getCodeValue(e);
										
										if(ret != "")
											{
											return false;
											}
												}
										// item.
										});
										return ret;
								},
								change: function(e){
										this.$children.filter(function(item){
											if(typeof(item.refCellChange) != 'undefined'){ 
											item.refCellChange(e);
											}
										// item.
										});
										this.$nextTick(()=>{
											this.updateInfo();
											
											//超过三次自动保存
											if(++this.globleChangeCount==3){
											console.log("到达修改次数限制");
											vue.tempSave();
											this.globleChangeCount=0;
											}
									}) 
								},
								updateInfo(){
									var total = 0;
									var count = 0;
									var _this = this;
										for(var i=0; i<_this.data.length; i++){									 
											if((IsNull(_this.data[i].canshow) || (_this.data[i].canshow) ) && !IsNull(_this.data[i].questiontype) && _this.data[i].questiontype != "questionGroup" ) {
												total +=_this.data[i].score;
												count++;
											var newItem;
												if(g_componentParentmap[_this.data[i].id]){
													newItem = Object.assign({}, g_componentParentmap[_this.data[i].id].data);
												}else{
													newItem = Object.assign({}, _this.data[i]);
												}
											newItem.no = count;
											if(newItem.questiontype === "fillquestionexam" || newItem.questiontype=== "essayquestionexam") {
												Vue.set(g_componentParentmap[newItem.id].data, "no" , count);
											}			
											_this.$set(_this.data, i, newItem );
											}												 
										}
										this._data._totalquestion = count;
										this.totalquestion = count;
										this._data._totalScore = total;
										this.switchTime = this.restSwitch
								},
								sub:function(e)//提交 
								{
									submitFunction();
								},
								setTimer:function(){
									this.timer=setInterval(()=>{
										
										if(this.examinationTime=="60000"){
											
											OpenMsgDlg("1"+getLanguage("auto_2014")+"");
										}
										if(this.examinationTime===0){
											
											submitFunctionUnCheck();
											clearInterval(this.timer);
											return;
										}
										this.examinationTime-=1000;//计时器对象

										let me = this
										if(this.codeVerifyList.length){
											let flag = this.codeVerifyList.findIndex(el=>{return el == this.examinationTime })
											if( flag >=0 ){
												me.verifyState = true
												openCaptchaControlDlg({},function(result){
													me.verifyState = false
												})
											}
										}

										
									},1000);
								},
								setAutoSave:function(){
									
									//定时器30秒保存一次考试信息
									this.autoSaveFunc=setInterval(()=>{
										// console.log("定时器自动保存成绩");
										vue.tempSave();
										
									},10000);
								},
								tempSave:function(){
									var courseId=GetRequest()["courseId"];

									var taskId=GetRequest()["taskId"];
									// console.log('vue.data',vue.data);
									var courseParam={
										"id":paperId,	 
										"taskid":taskId,
										"courseid":courseId,
										"parentId":parentId,
										...vue._data,
										"data":JSON.stringify(vue.data),
									};
									courseParam["token"]=sGet("token");
									// 非练习
									PostRequest("/mainFrame/trainWeb/autoSaveTempExamination", 
										function(data){
											//alert("保存成功");
											//缓存进度成功后初始化全局变化次数为0
											vue.globleChangeCount=0;
										},courseParam);

								},
								changeShow: function(item, showFlag){
									var newGroupInfo = Object.assign({},this.groupInfo);
									if(showFlag){
										newGroupInfo[item.questiontype] && newGroupInfo[item.questiontype].questionnumber++
									}else{
										newGroupInfo[item.questiontype] && newGroupInfo[item.questiontype].questionnumber--
									}
									this.groupInfo = Object.assign({}, newGroupInfo);
								},
								changeAnswerSheet: function() {
									this.showAnswerSheet = !this.showAnswerSheet;
								},
								previous: function() {
									console.log('上一题');
									var that = this;
									function getPrevious(i) {
										var item = that.data[i];
										if(i < 0 && !item){
											return;
										}
										if(item.questiontype === "questionGroup"){
											getPrevious(i-1);
										}else if(IsNull(item.refShowList)){
											that.defaultShowNum = i;
										}else if(g_componentParentmap[item.id].data.canshow){
											that.defaultShowNum = i;
										}else{
											getPrevious(i-1);
										}
									}
									//后台判断是否允许回头查看
									if (!this.canCheckBack || this.canCheckBack===false ||this.canCheckBack==='false') {
										OpenMsgDlg(getLanguage('x_0283'));
										return;
									}
									getPrevious(that.defaultShowNum - 1);
								},
								next: function() {
									var that = this;
									function getNext(i) {
										var item = that.data[i];
										if(!item){
											return;
										}
										if(item.questiontype === "questionGroup"){
											getNext(i+1);
										}else if(IsNull(item.refShowList)){
											that.defaultShowNum = i;
										}else if(g_componentParentmap[item.id].data.canshow){
											that.defaultShowNum = i;
										}else{
											getNext(i+1);
										}
									}
									getNext(that.defaultShowNum+1);
								},
								switchQuestion: function(i,id) {
									console.log('switchQuestion',i,id);
									if(this.answerModel === "1"){
										if (!this.canCheckBack || this.canCheckBack==='false'|| this.canCheckBack===false) {
											OpenMsgDlg(getLanguage('x_0284'));
											return;
										}
										this.defaultShowNum = i;
									}else{
										//滚动到指定id位置
										$("#"+id)[0].scrollIntoView({behavior:"smooth",block:"center",inline:"start"});
									}
								},
								visiblefun:function() {
									var _this=this;
									if (document.visibilityState == "hidden") {//离开该页面时执行
										console.error("visibilitychange","hidden");
										_this.restSwitch--;
										
									} else if (document.visibilityState == "visible") {//切换到该页面时执行
										console.log('切换到该页面时执行',_this.restSwitch);	
										console.error("visibilitychange","visible");
										
										if( 0 <=  _this.restSwitch  && _this.restSwitch <= 3){
											
											OpenMsgDlg(getLanguage('x_0285') + "："+(_this.restSwitch ) + getLanguage('auto_758'));

										}

										

									}
									_this.switchTime = _this.restSwitch
								}
							},/* method */
							watch:{
								restSwitch(){
									if(this.restSwitch  < 0){

										if(!this.examLock){
											submitFunctionUnCheck();
											OpenMsgDlg(getLanguage('x_0286') + '！');
										} 

										
									}
								}
							},
							data(){
								return {
									...data,
									globleChangeCount:0,
									restSwitch:'',//有缓存时剩余的切换次数
									userName:sGet('UserName'),
									codeVerifyList:[],
									verifyState:false,
									backCheck:getLanguage('x_0282')
								};
							},
							mounted(){

								if(canSwitch){

									this.restSwitch =data.isCache? data.switchTime :switchTime
									let _this = this

									document.addEventListener("visibilitychange", _this.visiblefun,false);
								}
								if(canCheckOnline && checkOnlineTime >0){
									let timeList = []
									let restTime = this._data._time * 60
									let totalTime = restTime - 30
									let gap = Math.floor(totalTime / checkOnlineTime)

									for (let i = 0; i < checkOnlineTime; i++) {
										let time =''
										time = gap*(i+1)
										timeList.push(time*1000)
									} 
									this.codeVerifyList = timeList
									console.log('timeList',timeList);
								}
								this.initDone=true;
								this.startTime=startTime.getTime();
								clearInterval(this.timer);
								if(this.examinationTime!=0&&IsNull(GetRequest()["pre"])){
									this.setTimer();
								}
								//自动中断保存
								if(IsNull(GetRequest()["pre"])){
									this.setAutoSave();
								}
								this.updateInfo();
								initVideo();
							},
							beforeDestroy(){
										clearInterval(this.timer);
										clearInterval(this.autoSaveFunc);
										console.error("visibilitychange","beforeDestroy");
										document.removeEventListener("visibilitychange", this.visiblefun);
								},
							filters:{
								formatDate:function(value){
										var eleH=1000*60*60;
										
										var eleM=1000*60;
										
										var hour=parseInt((value%(eleH*24))/eleH);
										
										var minutes=parseInt(value%eleH/eleM);
										
										var seconds=parseInt(value%eleM/1000);
											
										return hour+":"+minutes+":"+seconds;
									}
							}
						});/* vue */
								
							
							
					},/* PostRequest*/
			{"memid":examinationMemberID,"id":paperId,"type":type,"parentId":parentId,"rootId":rootId});
		}
		
	});
		function submitFunction(){
			 
			OpenConfirmDlg(""+getLanguage("auto_2015")+"?", function(param){
			 
				
				if(typeof(param) == 'string')
				{
				if(g_cancle == param)
					{
					 
					
					return;
					}
				}
				
				
				
				submitFunctionUnCheck();

			}, null);/* function(param) */
		}

		function afterCallBackFunc(data){
			window.top.OpenConfirmDlg("" + getLanguage("auto_2016") + "?", function (param) {

				if (typeof (param) == 'string') {
					if (g_cancle == param) {
						//parent.AddItem("trainWeb/class/examinationDetail.jsp?parentId="+parentId);
						backRoutePath(0);

						window.top.deleteElement("openExaminationInner");
						window.top.deleteElement("examinationDlg");
						return;
					}
				}
				var paramItem = { "id": data["examinationReportid"], "memberId": examinationMemberID };

				window.top.openExaminationReport(paramItem);

				//parent.AddItem("trainWeb/class/examinationDetail.jsp?parentId="+parentId);
				backRoutePath(0);

				window.top.deleteElement("openExaminationInner");
				window.top.deleteElement("examinationDlg");

				//	window.top.closeIFrame(ifameID);
			}, { "needCancleBack": true });/* function(param) */
		}
		function submitExaminationSuccess(data, param) {
				if (param.needShowSign) {
					OpenSignDlg(function (signUrl) {
						// var param = {
						// 	"signUrl": signUrl,
						// 	"answerid": JSON.parse(data.param).answerid
						// };

						// PostRequest("/mainFrame/trainWeb/Course/signCourseTask", function (rdata) {
						// 	if (rdata["result"] == "success") {
						// 		OpenMsgDlg(getLanguage("z_0277"), function () {

						// 			exerciseCallback(data);

						// 		});
						// 	} else {
						// 		OpenMsgDlg(getLanguage("z_0278"), function () {

						// 			exerciseCallback(data);

						// 		});
						// 	}

						// }, param);
						OpenMsgDlg(getLanguage("auto_1218"), function () {
							backRoutePath(0);
							window.top.deleteElement("openExaminationInner");
							window.top.deleteElement("examinationDlg");
						});

					}, function () {

						backRoutePath(0);
							window.top.deleteElement("openExaminationInner");
							window.top.deleteElement("examinationDlg");

					}, { title: vue.examinationTitle });
				} else {
					if (GetRequest()["back"] == "myExamination") {
						backRoutePath(0);
						//parent.AddItem("/mainFrame/trainWeb/class/myExamination.jsp");

					} else if (GetRequest()["back"] == "examinationDetail") {
						afterCallBackFunc(data);
					} else if (GetRequest()["back"] == "/mainFrame/trainWeb/course/CourseDetail") {
						
						if (!IsNull(GetRequest()["execise"])) {
							//课程中的练习，界面显示返回按钮
							window.open("/mainFrame/trainWeb/class/examinationReport.jsp?id=" + data["examinationReportid"] + "&readonly=1" + "&memberId=" + "", "_blank");
							//关闭当前页面
							window.close();
						} else {
							//如果时间到则强制结束
							if (vue.examinationTime <= 0) {
								//提示
								OpenMsgDlg("" + getLanguage("auto_2017") + "");
							}
							backRoutePath(1, true);
						}

					} else {
						//删除顶部考试弹出框
						//parent.AddItem("trainWeb/class/examinationDetail.jsp?parentId="+parentId+"&paperId="+paperId);
						
						backRoutePath(0);
						window.top.deleteElement("openExaminationInner");
						window.top.deleteElement("examinationDlg");
					}
				} 
			}


		function exerciseCallback(data){
			clearBackTip();
			window.top.OpenConfirmDlg("" + getLanguage("auto_2016") + "?", function (param) {
				if (typeof (param) == 'string') {
					if (g_cancle == param) {
						window.top.deleteElement("openExaminationInner");
						window.top.deleteElement("examinationDlg");
						if (GetRequest()["back"] === "trainWeb/course/CourseDetail") {
							parent.backRoutePath(1);
						} else {
							backRoutePath(0);
						}
						return;
					}
					// 取消的时候回到上一页
				}
				var paramData = eval("(" + data["param"] + ")");
				var param2 = { "id": paramData["examinationReportid"], "memberId": examinationMemberID };
				window.top.openExaminationReport(param2);
				if (GetRequest()["back"] === "trainWeb/course/CourseDetail") {
					parent.backRoutePath(1);
				} else {
					backRoutePath(0);
				}
				window.top.deleteElement("openExaminationInner");
				window.top.deleteElement("examinationDlg");
			}, { "needCancleBack": true });/* function(param) */
		}


		function courseErrorBack(){
			vue.examLock=false;
			clearInterval(vue.autoSaveFunc);
			// HidenLoading();
			if(!IsNull(GetRequest()["execise"])){

				clearBackTip();

				window.top.deleteElement("openExaminationInner");
				window.top.deleteElement("examinationDlg");
				if (GetRequest()["back"] === "trainWeb/course/CourseDetail") {
					parent.backRoutePath(1);
				} else {
					backRoutePath(0);
				}
				return;

			}else{
				if (GetRequest()["back"] == "myExamination") {
					backRoutePath(0);

				} else if (GetRequest()["back"] == "examinationDetail") {
					
					backRoutePath(0);

					window.top.deleteElement("openExaminationInner");
					window.top.deleteElement("examinationDlg");
					return;

				} else if (GetRequest()["back"] == "/mainFrame/trainWeb/course/CourseDetail") {
					
					if (!IsNull(GetRequest()["execise"])) {
						//关闭当前页面
						window.close();
					} else { 
						backRoutePath(1, true);
					}

				} else {
					//删除顶部考试弹出框				
					backRoutePath(0);
					window.top.deleteElement("openExaminationInner");
					window.top.deleteElement("examinationDlg");
				}

			}
			
		}


		function postCourseTask(){
			var courseId=GetRequest()["courseId"];
			var taskId=GetRequest()["taskId"];
			var backUrl=GetRequest()["back"]+".jsp?id="+courseId+"&time=1";
			var courseParam={"id":paperId,	 
							"taskid":taskId,
							"courseid":courseId,
							"startTime":vue.startTime,
							"endTime":new Date().getTime(),
							"fihishTime":  vue.examinationTime,
							"parentId":parentId,
							"data":JSON.stringify(vue._data.data)};
			if(!IsNull(GetRequest()["execise"])){
				courseParam["isExercise"]=true;
			}
		 
			courseParam[  "token"]=sGet("token");
			 
			loopPostRequest("/mainFrame/trainWeb/Course/subTask", function(data){
				 
				vue.examLock=false;
				if(!IsNull(data.result__code)){
					if(data.result__code=="601"||data.result__code=="602"){
						OpenMsgDlg(data.message);
					}else if(data.result__code=="701"){
						tologin();
					}else if(data.result__code === "400"){
						OpenMsgDlg(data.message, function() {
							window.top.deleteElement("openExaminationInner");
							window.top.deleteElement("examinationDlg");
							backRoutePath(1,true);
						});
					}else{
						OpenMsgDlg(data.message);
					}
					return;
				}
				
				if(!IsNull(GetRequest()["execise"])){

							//判断是否任务是否需要电子签名
							if (vue.needsign === "1") {

								OpenSignDlg(function (signUrl) {
									var param = {
										"signUrl": signUrl,
										"answerid": JSON.parse(data.param).answerid
									};

									PostRequest("/mainFrame/trainWeb/Course/signCourseTask", function (rdata) {
										if (rdata["result"] == "success") {
											OpenMsgDlg(getLanguage("z_0277"), function () {

												exerciseCallback(data);

											});
										} else {
											OpenMsgDlg(getLanguage("z_0278"), function () {

												exerciseCallback(data);

											});
										}

									}, param);
								}, function () {

									exerciseCallback(data);

								}, { title: vue.examinationTitle });

							} else {
								exerciseCallback(data);
							}

				}else{
					if(data["result"] == "success"){
						
						
						//判断是否任务是否需要电子签名
						if (vue.needsign === "1") {

							OpenSignDlg(function (signUrl) {
								var param = {
									"signUrl": signUrl,
									"answerid": JSON.parse(data.param).answerid
								};

								PostRequest("/mainFrame/trainWeb/Course/signCourseTask", function (rdata) {
									if (rdata["result"] == "success") {
										OpenMsgDlg(getLanguage("z_0277"), function () {

											data = eval("(" + data["param"] + ")");
											submitExaminationSuccess(data, courseParam);


										});
									} else {
										OpenMsgDlg(getLanguage("z_0278"), function () {

											data = eval("(" + data["param"] + ")");
											submitExaminationSuccess(data, courseParam);


										});
									}

								}, param);
							}, function () {

								data = eval("(" + data["param"] + ")");
								submitExaminationSuccess(data, courseParam);


							}, { title: vue.examinationTitle });

						} else {
							data = eval("("+data["param" ] +")");
							submitExaminationSuccess(data, courseParam); 

						}




						




					}else{
						
						if (data["param"] == "neednext") {
							//还需判断考试是否需要签名
							//先查询考试制单是否需要电子签名
							
							PostRequest("/mainFrame/workflow/queryeditfieldbytableStep", function (rdata) {

								var needShowSign = rdata.needsign === "1" ? true : false;//1或者0
								if (needShowSign) {
									OpenSignDlg(function (signUrl) {

										courseParam.signUrl = signUrl;
										subExamTaskFunc(courseParam);

									}, function () {

										subExamTaskFunc(courseParam);

									}, { title: vue.examinationTitle ,showMode:"examMode"});
								} else {
									subExamTaskFunc(courseParam);
								}
							}, { "tabletype": "ApplyCheckExaminationTable", "wfid": "" });


							
						}else{
							var errorInfo = data["param"] || ""+getLanguage("auto_2013")+"";
							OpenMsgDlg(errorInfo);
						}
					}
				}
				
			},courseParam,function(){
				courseErrorBack();
			});
		}
		
		function subExamTaskFunc(courseParam){
			courseParam["close"]=true;
			loopDealworkflowSubResult("/mainFrame/trainWeb/Course/subTask", courseParam, function(data){

				
					//判断是否任务是否需要电子签名
					if (vue.needsign === "1") {

						OpenSignDlg(function (signUrl) {
							var param = {
								"signUrl": signUrl,
								"answerid": data.param ? JSON.parse(data.param).answerid : data.answerid
							};

							PostRequest("/mainFrame/trainWeb/Course/signCourseTask", function (data) {
								if (data["result"] == "success") {
									OpenMsgDlg(getLanguage("z_0277"), function () {

										backRoutePath(1, true);

									});
								} else {
									OpenMsgDlg(getLanguage("z_0278"), function () {

										backRoutePath(1, true);

									});
								}

							}, param);
						}, function () {

							backRoutePath(1, true);

						}, { title: vue.examinationTitle });

					} else {
						backRoutePath(1,true);


					}

			});
		}

		function examErrorBack(){
			vue.examLock=false;
			clearInterval(vue.autoSaveFunc);
			// HidenLoading();
			if (GetRequest()["back"] == "myExamination") {
				backRoutePath(0);

			} else if (GetRequest()["back"] == "examinationDetail") {

				backRoutePath(0);

				window.top.deleteElement("openExaminationInner");
				window.top.deleteElement("examinationDlg");
				return;

			} else if (GetRequest()["back"] == "/mainFrame/trainWeb/course/CourseDetail") {
				
				if (!IsNull(GetRequest()["execise"])) {
					//关闭当前页面
					window.close();
				} else { 
					backRoutePath(1, true);
				}

			} else {
  				
				backRoutePath(0);
				window.top.deleteElement("openExaminationInner");
				window.top.deleteElement("examinationDlg");
			}
 		}

		//提交考试
		function postExamFunc(param) {
				loopPostRequest("/mainFrame/trainWeb/ExaminationPageFolder/submitExamination", function (data) {

					vue.examLock=false;

					//存在错误码,递归调用知道到达重试次数
					clearInterval(vue.autoSaveFunc);
					if (!IsNull(data.result__code)) {
						if (data.result__code == "601" || data.result__code == "602") {
							OpenMsgDlg(data.message);
						} else if (data.result__code == "701") {
							tologin();
						} else if (data.result__code === "400") {
							OpenMsgDlg(data.message, function () {
								AddItem("trainWeb/class/myExamination.jsp", getLanguage("3000_79"))
								window.top.deleteElement("openExaminationInner");
								window.top.deleteElement("examinationDlg");
							});
						} else {
							OpenMsgDlg(data.message);
						}
					} else {
						clearInterval(vue.autoSaveFunc);
						if (data["result"] == "success") {

							data = eval("(" + data["param"] + ")");
							submitExaminationSuccess(data, param);

						} else {
							if (data["param"] == "neednext") {
								// top.$("#examinationDlg").parent().hide();

								//先查询考试制单是否需要电子签名
								PostRequest("/mainFrame/workflow/queryeditfieldbytableStep", function (rdata) {

									var needShowSign = rdata.needsign === "1" ? true : false;//1或者0
									if (needShowSign) {
										OpenSignDlg(function (signUrl) {

											param.signUrl = signUrl;
											param["close"] = true;
											loopDealworkflowSubResult("/mainFrame/trainWeb/ExaminationPageFolder/submitExamination", param, submitExaminationSuccess);

										}, function () {

											param["close"] = true;
											loopDealworkflowSubResult("/mainFrame/trainWeb/ExaminationPageFolder/submitExamination", param, submitExaminationSuccess);

										}, { title: vue.examinationTitle, showMode: "examMode" });
									} else {
										param["close"] = true;
										loopDealworkflowSubResult("/mainFrame/trainWeb/ExaminationPageFolder/submitExamination", param, submitExaminationSuccess);
									}

								}, { "tabletype": "ApplyCheckExaminationTable", "wfid": "" });

							} else {
								var errorInfo = data["param"] || "" + getLanguage("auto_2013") + "";
								OpenMsgDlg(errorInfo);
							}
						}
					}

				}, param,function(){
					examErrorBack();
				})
			}
 
		
		function submitFunctionUnCheck(){

			vue.examLock=true;
			var url="";
			if(type=="forexam"){
				var param={"id":paperId,	 
						"memid":examinationMemberID,
						"parentId":parentId,
						"data":JSON.stringify(vue._data.data),
						"startTime":vue.startTime,
						"endTime":new Date().getTime()
					};
				if(isExercise){
					param["isExercise"]="exercise";
				}
				param[  "token"]=sGet("token");
				
				
				if (true) {

					postExamFunc(param);
 					return;
				}

			}else if(type=="forCourse"){


				postCourseTask();

				
			}
			closed();
 		}
		function closed(){	
			if(!IsNull(vue.timer)){
				clearInterval(vue.timer);
			}
			if(!IsNull(vue.autoSaveFunc)){
				clearInterval(vue.autoSaveFunc);
			}
		}
		// 屏蔽掉右键菜单的刷新
		document.addEventListener("contextmenu", function(e){
			e = window.event || e;
			try{
				var the = event.srcElement;
				if(!((the.tagName === "INPUT" && the.type.toLowerCase() === "text")|| the.tagName === "TEXTAREA")){
					e.returnValue = false;
					e.cancelBubble = true;
					return false;
				}
				return true;
			}catch(e){
				e.returnValue = false;
				e.cancelBubble = true;
				return false;
		   }
		},false)
	</script>
</body>
</html>
