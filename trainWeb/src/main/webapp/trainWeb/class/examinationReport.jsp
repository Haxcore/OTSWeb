<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="auto_2019"/></title>

<link rel="stylesheet" href="../css/global.css" />
<style>
	html, body, form, .examinationReportPage {
		height: 100%;
		width: 100%;
		overflow: hidden;
	} 
	.examinationReportPage #exam{
	    width: 100%;
	    margin: auto;
	    display: flex;
	    flex-direction: column;
	    height: 100%;
	    overflow: auto;
	    position: relative;
    }
     .examinationReportPage .answerSheet{
   	    width: 260px;
    	margin-left: 10px;
    	background: #fff;
   	    position: absolute;
	    top: 1%;
	    right: 16px;
	    box-shadow: 0px 2px 2px 2px #eee;
	    padding: 8px;
	    max-height: 100%;
	    overflow-y: auto;
    }
    .examinationReportPage .answerSheet .closeIcon {
        position: absolute;
	    width: 24px;
	    height: 24px;
	    top: 1%;
	    z-index: 3;
	    left: 100%;
	    transform: translateX(-110%);
	    background-repeat: no-repeat;
	    background-position: center;
	    background-size: 60%;
	    background-image: url("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAYAAACqaXHeAAAE8ElEQVR4Xu2b3WscVRTAz7m7m2hbJQp+/AOiiKUPCraYNIYW0ahFFKqgYHwNYWZuDNF/oSHZvTObp7wY8EGLYF+kTdW0tgqKX6APPogfFbXFUjDRtlsT5h65sBN2p7uzOzP3zuyS7OPunTP397vn3LlzZxZhm39wm/PDjoA8M8C27VeI6JrneSfy6kcuGTA5OblnYGDgJACM1MFPra2tPb+8vHwjaxGZC5iZmdm9ubm5ioiPhmDP+L4/Xq1W/8tSQqYCIuAD5swlZCagC/hcJGQiQNV8qVT6CBH3h9K7BgC3hlOeiFbX19efyWJOMC6gDv9xuOaJ6AYiPo2Iu4nofQAo5jEnGBXQLu0VPBGNe553VkFzzp/NS4IxAd3CB6OelwQjAuLC5ylBu4Ck8HlJ0CogLXweErQJ0AWftQQtAnTDZykhtQBT8FlJSCXANHwnCUS0UqvVjiwtLW0mvYFKLCAreNMSEgnIGt6khNgC8oJvlCClPIGIhca0T1oOsQTkDR8A27b9AgAc1yGhawG9Aq9bQlcCeg1ep4SOAkzBz87O3raxsfEcEV0vlUor8/Pz15JcytKWQ6SAiG2sDSnlk8H9fNyO27Z9PwB8ioh3qWOJ6I9isTi8sLDwW9xYqn0aCW0FRMET0RHXdU8n7GwTfBAjLwktBWQNn6eEmwTkBZ+XhCYBpuCnpqYeKBaL5wDg7tDi5Toi7mpRSr8DwEEhxIWEZdb1OmFLgEn4QqFwPpjwGoBqUsrDjLFdRHQSEUshOZlMjFsCHMd5CwAmWhgfF0KcSjgSLSc8AFDPAw4JIT5XcR3HOWxCgmVZLzHG3gn3nYgWXNedUd9vCbBt+3KLUTIOH3TOlATbtl9ExHdD2fW967r7mgQ4jrMMAK8GDaWUT3met6Jz5InoKiI+EYx8OLYpCZzzo0R0vOF8c0KIN5oETExM3DI0NPQmET1IRMc8z/tGNzxjbKxSqXwdFbcu4QNEHNQ5J1iWNcwY40T0peu6x4LYHZfCcSSEV3gNl7ar3cAH7Tnno1LK07oltGLRJkAXfNYStAiIgP+HMXaoU9q3y7IsMiG1gCj4QqFwsFwufxenjMJtlQQiUpfhpsfo6t6BMba/Uqn8mSZ+KgGm4RsukQcAYLXFuwQXEHE4jYTEArKCNy0hkYAI+L8LhcJY2rRvl9KO42jPhNgCouCllMPVavWHNDXZ6VglgYg+RMQ9obaJyiGWgLzhGy6Rj0gpz+qQ0LWAXoHXLaErAe3gAeCK7/ujptM+Yp2QOhM6CoiCZ4w9Vi6Xf+xUtyZ/55ynkhApoNfhQ+WgXr+9Pe7E2FZAv8AHwNPT0/t831c7T7EktBQQMeH9VV/e5pr27UoqiYSbBETB+75/YHFx8VeTNZ02dlwJTQL6HT5UDmqdcEenOWFLgGVZ9zHGPgtvXQPAJd/3R6rV6s9pRyfL4znne6WU5zpJaNwUPYOIY6FtqIuMsdFKpfJTlp3XdS5VDlLKTwBgKMT1nuu6R9V3jQIuIeK9QUMiuoiII0KIX3R1KI84KhOI6HxIwrdCiIfDAl5HxPl6J9VT2seTPpnJAzTqnJZlPYSI6pX9e+rtXhNCqF3w5r/Ncc5HpJR7BwcH356bm/u310DS9IdzficRvUxEX7iu+1UQq+NSOM1J++HYHQH9MEom+7iTASbt9kPsbZ8B/wMuoAWMEM+81wAAAABJRU5ErkJggg=="); 
     }
    .examinationReportPage .answerSheetIcon{
    	background-color: #fff;
    	position: absolute;
    	background-repeat: no-repeat;
    	background-size:22px;
    	background-position: 5px center;
	    border: 1px solid #1b6aaa;
	    right: 16px;
	    top: 1%;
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
    .examinationReportPage .answerSheetIcon:hover,
    .examinationReportPage .answerSheet .closeIcon:hover{
   	    cursor: pointer;
    }
	.test-pass .score-state, .test-pass .score{
		color: 	#2E8B57;
	}
	.test-fail .score-state, .test-fail .score{
		color: red;
	}
	.questionblock img{
		max-width: 100%;
    	max-height: 800px;
	}
	.examinationExamReportContent{
		height: 100%;
		width: 100%;
		overflow: auto;
		background: #fff;
	}
	.examinationReportPage .questionblock {
		margin: 0;
	}
	video{
		max-width: 100%;
	}
</style>
</head>
<body style="width: 100%;overflow-x: hidden;background-color: rgb(138, 138, 138); font-family: Helvetica Neue, Helvetica, PingFang SC, Hiragino Sans GB, Microsoft YaHei, Arial, sans-serif">
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
			<script type="text/javascript">
				InitQuestionExam()  
			</script>
		<!-- #section:basics/navbar.layout -->
		<div class="examinationReportPage">
			<div :readonly="readonly" style="width: 100%; margin: auto" id="examReportDom">
				<template id="examinationExamReportTemplate">
					<div class="examinationExamReportContent">
						<div :readonly="readonly" style="width: 100%; margin: auto" id="exam" >
							<div  v-if="report.examinationTitle!=''" class="questionblock" style="padding: 20px; width: 100%;">
								<h3 class="questionExamName">&nbsp&nbsp{{report.examinationTitle}}</h3>
							</div>
							<div class="questionblock" style="padding: 20px; width: 100%"  :class="[report.isPass === '1' ? 'test-pass':'test-fail']"  >
									<p  v-if="report.examinationProfile!=''" style="font-family:arial;color:black;font-size:18px;">&nbsp&nbsp{{report.examinationProfile}}</p>
									<p><spring:message code="auto_1787"/>{{report.number}}<spring:message code="auto_2020"/>    <spring:message code="auto_2021"/>{{report.allScore}}<spring:message code="auto_1790"/>,   <spring:message code="auto_2012"/>{{report.overLineScore}}<spring:message code="auto_1790"/> </p>
									<p><spring:message code="auto_2022"/>:{{report.answer}}<spring:message code="auto_1448"/>   <spring:message code="auto_2023"/>:{{report.submitTime}}
									<span v-if="canlookscore === '1'">,  <spring:message code="auto_2024"/>:<span class= "score" style="font-size:20px">{{report.getScore}}<spring:message code="auto_1790"/></span><spring:message code="auto_1448"/>   <spring:message code="4000_28"/>:<span class= "score-state"  style="font-size:20px">{{report.state}}</span></span></p>
									
							</div>
							<div >
								<div class="" style="padding: 0px">
									<div v-for="(item ,i) in report.data" :key="i" class="questionblock" :style="{'margin': '0px'}">
										<component v-if="initDone||item.questiontype!='questionGroup'" :group="autoGroup" :is=item.questiontype @change-score="changeScore" :no=item.no :data=item :canlookanswer="canlookanswer" :canlookscore="canlookscore" :groupinfo="groupInfo"></component> <!-- v-bind:is 切换不同组件 -->
									</div> 
								</div>
							</div>
						</div>
						<div class="answerSheet" v-show="showAnswerSheet">
							<div class="" style="padding: 0px">
								<div class="col-md-12 questionblock" style="margin: 0px; padding: 20px;padding-bottom: 0px;">
									<div class="row " style="padding: 0px">
										<div class="col-md-12 questionblock" style=" padding: 20px">
										 <answersheet :data="report.data" :canlookscore="canlookscore" from="report" @changeshow="switchQuestion"/>
										</div>
									</div>
								</div>
							</div>
							<div class="closeIcon icon"  @click="changeAnswerSheet"></div>
						</div>
						<div class="answerSheetIcon" v-show="!showAnswerSheet" @click="changeAnswerSheet">
							<spring:message code="auto_2545"/>
						</div>
					</div>
				</template>
			</div>
		</div>
	</form>
	<script type="text/javascript">
	 var vue = null;
	 var examinationID = GetRequest()["id"];
	 var examinationMemberID= GetRequest()["memberId"];
	 var canlookanswer = GetRequest()["canlookanswer"];
	 var canlookscore = GetRequest()["canlookscore"];
	 var g_readonly = null;
 
	 if(IsNull(GetRequest()["readonly"])){
	 	  g_readonly = false;
	 }else{
 		  g_readonly = GetRequest()["readonly"]
	 }
		$(function() {  
			ShowLoading();
				PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/getExaminationReport",
						function(data) {

							if(data && data.result == "Failed"){

								OpenMsgDlg(data.param);
								HidenLoading();
								return ;
							}
							if(!data.isMarking){
								OpenMsgDlg(getLanguage('x_0287'));
								HidenLoading();
								return;
							}
							data["readonly"]=!g_readonly;							
							// 生成一个groupInfo的参数，用来管理分组component的显示和隐藏
							var groupInfo = {};
							$.each(data.data, function(index, item) {
								if(item.questiontype === "questionGroup"){
									groupInfo[item.groupQuestiontype] = item;
								}
							})
							var autoGroup = Object.keys(groupInfo).length > 0 ? true :false;
							vue=new Vue({
								el:"#examReportDom",
								template: "#examinationExamReportTemplate",
								methods:{
								},/* method */
								data:{
									report:data,
									canlookanswer: canlookanswer,
									canlookscore: canlookscore,
									groupInfo: groupInfo,
									autoGroup: autoGroup,
									readonly: g_readonly,
									showAnswerSheet: true,
									initDone:false
								},
								methods: {
									changeScore() {
										var _this = this;
										PostRequest(
											"/mainFrame/trainWeb/ExaminationPageFolder/getExaminationReport",
											function(ndata) {
												ndata["readonly"]=!g_readonly;
												_this.report = Object.assign({}, ndata);
												
											},
											{"id":examinationID,"memberId":examinationMemberID}
										)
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
									switchQuestion: function(i,id) {
										//滚动到指定id位置
										$("#"+id)[0].scrollIntoView({behavior:"smooth",block:"center",inline:"start"});
									}
								},
								mounted:function(){
						  			this.initDone=true;
									initVideo();
						  			HidenLoading();
							  	},
						    });
						  vue.$nextTick(function(){
							  vue.$children.filter(function(item){
								 if(typeof(item.getStateValue ) != 'undefined'){ 
										 var data = item.getStateValue();
										 vue.$children.filter(function(iter){
											 if(typeof(iter.refCellChange) != 'undefined'){ 
												if(data && $.isArray(data)){
													$.each(data, function(_i, _e) {
														iter.refCellChange(_e);
													})
												} else{
													iter.refCellChange(data);
												}
											 }
											// item.
										 });
									 }
								// item.
							 });
						  });
							/* vue */
						},/* PostRequest*/
				{"id":examinationID,"memberId":examinationMemberID}		
				);
		});
	</script>
</body>
</html>
