<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title><spring:message code="auto_803"/></title>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<style>
	body{
		height: 100vh;
		width: 100vw; 
	}
</style>
</head>
<body>
		<div style="height: 100%;">
			<div id="task-preview"  style="height: 100%;">
				<component :is=type :url=url style="width:100%;height:100%"></component> <!-- 根据type选择使用的组件，例如scorm或者video -->
			</div>
		</div>
</body>


	<template id="scormtasktemplete">
	
	 	<iframe v-bind:src="url"> </iframe> 
	 	
	 </template>
		
	<template id="examinationtasktemplete"> 
	
		<iframe v-bind:src="url" > </iframe> 
		
	</template>
	
	<template id="Questionnairetasktemplete"> 
		
			<iframe v-bind:src="url" > </iframe> 
			
	</template>
		
		
	<template id="videotasktemplete"> 
	
		<video v-on:play="play"  v-bind:src="url"
			id="video" controls autoplay  >
			Your browser does not support the
			<code>video</code>
			element.
		</video>
		
	 </template>
		
	<template id="wordtasktemplate"> 
	
		<!-- <iframe v-bind:src="url" style="background:white;"> </iframe>  -->
		<iframe v-bind:src='"/mainFrame/trainWeb/js/generic/web/viewer.html?file=" + url' width="100%" height="100%" > </iframe>

	</template>
<script type="text/javascript" language="javascript">


	$(function(){
		
		var taskId = GetRequest()["taskId"];
		var courseId= GetRequest()["courseId"];
		var itemId= GetRequest()["itemId"];
		var param={"taskid":taskId,"courseid":courseId,"itemId":itemId};
		PostRequest("/mainFrame/trainWeb/Course/getCourseMemberTaskInfo",
				function(data) {
			
					console.log(JSON.stringify(data));
  		   			 data.taskSelectOpen=false;
					//本页Vue实例，所有数据在data这里得到
					g_vue = new Vue({
						el : '#task-preview',
						data:function(){  
						return	data
					 
						},
						methods : {

						}

					});
					
				},param,false);
		
		PostRequest("/mainFrame/Organize/getCurrentUserInfor",
			function(data) {
		
				sAdd("ucode", data["ucode"]);
				sAdd("needMark", data["needMark"]);
				sAdd("UserName", data["userName"]);
				sAdd("_employeename", data["userName"]);
				sAdd("UserId", data["userID"]);
					
			},param,false);
		})
	Vue.component('scormtask'/*名字不能有大寫*/, {
		template : $('#scormtasktemplete').html(),
		props : {
			url : null
		},
		methods : {
		}
		
	});
	Vue.component('examinationtask'/*名字不能有大寫*/, {
		template : $('#examinationtasktemplete').html(),
		props : {
			url : null
		},
		methods : {
	
		}
		
	});
	
	
	Vue.component('Questionnairetask'/*名字不能有大寫*/, {
		template : $('#Questionnairetasktemplete').html(),
		props : {
			url : null
		},
		methods : {
	
		}
		
	});
	
	
	
	Vue.component('wordtask'/*名字不能有大寫*/, {
		template : $('#wordtasktemplate').html(),
		props : {
			url : null,
			//isPublic:false
		},
		methods : {
	
		},
		mounted: function () {
		/* if(isPublic){
				
				this.url="http://view.officeapps.live.com/op/view.aspx?src="+this.url;
			} */

		}
		
	});
	Vue.component('videotask'/*名字不能有大寫*/, {
		template : $('#videotasktemplete').html(),
		props : {
			url : null,
		},
		created: function () {
			// `this` 指向 vm 实例
		 	return;
			},
			
		methods : {	
			play:function(e)
			{
				
			}
		}
		
	});
</script>
</html>
