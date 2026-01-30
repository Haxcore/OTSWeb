<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html style="height: 100%;width: 100%;">
<head>
<meta charset="utf-8">
<title>Insert title here</title>

<link rel="stylesheet" href="../css/global.css" />
<style>
.exam_com_wrap .col-md-11{
	width: 87%;
}
.right-answersheet{
	width: 260px;
	margin-left:10px;
	background: #fff;
	position: absolute;
	top: 1%;
	right: 26px;
	box-shadow: 0px 2px 2px 2px #eee;
	max-height: 100%;
	overflow-y: auto;
	overflow-x: hidden;
}

#exam .row .sheetIcon{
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

#exam .answerSheetIcon{
	background-color: #fff;
	position: absolute;
	background-repeat: no-repeat;
	background-size:22px;
	background-position: 5px center;
	border: 1px solid #1b6aaa;
	right: 26px;
	top: 1%;
	color: #1b6aaa;
	height: 40px;
	padding-left: 30px;
	line-height: 40px;
	right: 26px;
	padding-right: 7px;
	top: 5px;
	border-color: #f5f5f5;
	border-radius: 5%;
	background-image: url('data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAwCAYAAABXAvmHAAADWElEQVRoQ+2aQVLbMBSG/+dxgF1tLtBkhmTbcIKmJ4AbUJYkC8IJSk9AWBCWDTcIJyg9QdMt6Qz0AtjdFeLqdWSqjOI4xjgyUWeaXZJn+f+kp6f3JBFSPt7JjeesTU4YaBJRM83mJX5j5hEBI/FQOQqPamHaOyn5o9f/vkvMn4jgvYTIPO9gRshE+2F7a5i0nwHwzm+qJKKvNolXgmMIx90OD2q3OsQMgH82HhJhJ0+vrMKGGZdBp767EGCzP+YZYYyP4sHtLfK/MiEe52HUBeGDPgpBp+6nAkj3cTi60f+8a9fn5kiZotPaTnaqILemu9FUoHc+bjmMz/YD4F14UL9SOv8DlO1S8y605Aj8nSuHcpErQzwzD/FQuVCBwziA378eEehNGeKnbTKd3nW2uvK7cYC5UFsCCQNfgna9VQrASyx2AjgK2/VeKQCyUe/suumAZlZEEwMhCCHIHepx3rgLmRD6nDb+A8yl248px9JhlJhvhUMX+qqaL5VYch0wGUZlipxMzpIQxl3I749DAl49x4+zbAXzdthpjBbZGAfY7F8PANozAcDgb0G7kbmiGwdQYRQOLVdyCg6zel51UCkAJno/bxvGAWSlhPXfOw5xNY8IITiEU7lM1rJ5ni1lJS6aSoh71y9SmhofgaLJnKDZ+K0qQLn3w8Bg0SgZBzA5Aro4GZGY0Qs7jYHuXsYB4jmwNtl1QPnmQEqCpgSqzpDiwfRa7kcJ5n0dwjhA3smXxy7eBYQ4VuLVMzqEPuIM/Aza9ZnwvfKi3u+Prwh4mwRWEHKukEAXxNU0F1s5gHRJWp9cpZWpSXdKG9WVA8Qr+xIQVgAsA2ENQFEIqwCKQFgHkAXBjB9M1NUPOqwESIOQ4kHMAPl871ZVXmUtgA4BJm8qnrml1xFWA0wh1qIBCC1OiJf/Ww+gILABL62m+CcAsvIq6wHi7XxEexBcTdtHsh5A3wVh8G3QbtT0EdEA7Dzk88/GgX5unSxNZ04h58pFwrH45Z4WqWXz1ANZNvEx60Z0CMaxssusB6RR0XJxWbF5n3/yoDu+asCRvGBhbOswr7in7GTvM7nNzKsGccyNyzwe2AQRiwe9f/Kyh+qF2P/WJ734uk3ZB3oZXS+L/fi6zX2lu2ge/gFAiuRPYB/jCwAAAABJRU5ErkJggg==')
} 

#exam .answerSheetIcon:hover,
#exam .right-answersheet .closeIcon:hover{
   cursor: pointer;
}
</style>
</head>
<body
	style="height: 100%;width: 100%;background-color: rgb(138, 138, 138); font-family: Helvetica Neue, Helvetica, PingFang SC, Hiragino Sans GB, Microsoft YaHei, Arial, sans-serif">
	<form style="height: 100%;width: 100%;">
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<script type="text/javascript">
	InitQuestionExam()  
	</script>

		<!-- #section:basics/navbar.layout -->

		<div style="height: 100%;width: 100%;overflow: auto;">
			<div style="width: 1140px; margin: auto" id="exam">
				<div class="row questionblock" style="padding: 20px;margin-bottom:20px">
					<h3 class="questionExamName">&nbsp&nbsp{{QuestionnaireName}}</h3>
				</div>


					<div class="row ">

						<div style="padding: 0px">

							<div v-for="(item ,i) in data" :key="i" class="row questionblock" style="margin: 0px; ">
								<component :is=item.questiontype :no=item.no :data=item></component>
							</div>

							<div class="row " style="margin: 0px;  padding: 20px">

								<div class="col-md-12 text-center">
									<button v-if="isReadOnly() == false" type='button' class="btn btn-primary" v-on:click='sub'>
										<spring:message code="submit" />
									</button>
								</div>
							</div>

						</div>
					</div>
					<div class="right-answersheet" v-show="showAnswerSheet">
						<div class="row " style="padding: 0px">
					
							<div class="col-md-12 questionblock" style="margin: 0px;  padding: 20px">
					
								<answersheet :data="data" @changeshow="switchQuestion" />
							</div>
							<div class="closeIcon icon sheetIcon" @click="changeAnswerSheet"></div>
						</div>
					</div>
					<div class="answerSheetIcon" v-show="!showAnswerSheet" @click="changeAnswerSheet">
						<spring:message code="auto_2545" />
					</div>
					</div>
	
			</div>


 
	</form>
	<script type="text/javascript">
	 var vue=null;
	 var g_curQuestionID= GetRequest()["id"];
	 var g_curmemID= GetRequest()["memid"];
	 var g_answerid= GetRequest()["answerid"];
	 var fromType = null;

	 function requestCallback(data) {
		 
			if (!IsNull(data.result__code)) {
				if (data.result__code == "701") {
					tologin();
				} else if (data.result__code === "400") {
					OpenMsgDlg(data.message, function () {
						backRoutePath(1, true);
					});
				} else {
					var message = data.message || getLanguage("s_error_0001");
					OpenMsgDlg(data.message);
				}
				return;
			}
			if (data["result"] == "success") {

				debugger;

				//判断是否任务是否需要电子签名
				if (vue.needsign === "1") {

					OpenSignDlg(function (signUrl) {
						var param = {
							"signUrl": signUrl,
							"answerid": JSON.parse(data.param).answerid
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
					}, { title: vue.signTitle });

				} else {
					backRoutePath(1, true);
				}



			}
		}


	 function postTask(url,param,requestType=""){

		
		if (requestType === "loopPostRequest") {

			 loopPostRequest(url, function (data) {
				requestCallback(data);
			 }, param,function () {
				backRoutePath(1, true);
			 });

		 } else {
			 formatAjaxToPromise({
				 url: url,
				 data: param,
				 processData: true
			 }).then((data) => {
				 requestCallback(data);
			 }).catch((err) => {
				 OpenMsgDlg(getLanguage("s_error_0001"));
			 })
		 }
		
	 }


	 function submitFunction(){
		 if(g_readonly){
			return;
		}
		OpenConfirmDlg(getLanguage("auto_2015") + "?", function(param){	
			var url = "/mainFrame/trainWeb/subQuestionnaireExam";
			var retype="";
			if(GetRequest()["type"] == "forCourse"){
				url="/mainFrame/trainWeb/Course/subTask";
				param["courseid"] = GetRequest()["courseId"];
				param["taskid"] = GetRequest()["taskid"];
				param["useTime" ] = g_timeCount;
				param["memid" ] =g_curmemID;
				retype="loopPostRequest";
			}
            param["fromType" ] =fromType;
            param["questionnaireid" ] =g_curQuestionID;


			postTask(url,param,retype);
		
		}, {
			
			"memid":g_curmemID,
			"data":JSON.stringify(	vue.data)
		});
	 }
	 var g_readonly = null;
	 if(IsNull(GetRequest()["readonly"])){
	 	  g_readonly = false;
	 }else{
 		  g_readonly = GetRequest()["readonly"]
	 }
	 var g_timeCount = 0;
	$(function() {  
			g_interval =setInterval(function(){
				g_timeCount++;
			}, 1000);
			fromType = GetRequest()["fromType"]
			var param={
				"memid":g_curmemID,
				"answerid":g_answerid,	
				"id":g_curQuestionID,
			};
			if(GetRequest()["type"] == "forCourse"){
				param["taskid"] = GetRequest()["taskid"];
			}


			formatAjaxToPromise({
				url: "/mainFrame/trainWeb/getQuestionnaireExam",
				data: param,
				processData: true
			}).then((data)=>{
				if(!IsNull(data.result__code)){
					if(data.result__code=="701"){
						tologin();
					}else{
						var message = data.message || getLanguage("s_error_0001");
						OpenMsgDlg(message, function() {
							backRoutePath(1, true);
						});
					}
					return;
				}
				if(IsNull(GetRequest()["pre"])){
		 			data['pre']=true;
				 }
				 data.showAnswerSheet = true;
				vue=  new Vue({el:"#exam",
					methods:{
						isReadOnly:function(e){
							return g_readonly;
						},
						sub:function(e){
							submitFunction();						
						},
						changeAnswerSheet: function() {
							this.showAnswerSheet = !this.showAnswerSheet;
						},
						switchQuestion: function (i, id) {
							 
							//滚动到指定id位置
							$("#" + id)[0].scrollIntoView({ behavior: "smooth", block: "center", inline: "start" });
							
						},
	
					},
				   data() {
					  	return data;
				  }
			  });  
			}).catch((err)=>{
				OpenMsgDlg(getLanguage("s_error_0001"), function() {
					backRoutePath(1, true);
				});
			})
		});
	</script>
</body>
</html>