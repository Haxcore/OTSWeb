<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title><spring:message code="auto_803"/></title>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/bootstrap.css" />
<style>
	.preViewImg{
		display: flex;
		justify-content: center;
	}
	img{
		max-height: 900px;
		width: auto;
	}
	.previewImgMark{
		width: 100vw;
		height: 100vh;
		overflow: hidden;
		position: fixed;
		left: 0;
		top: 0;
	}
	.previewImgMark>.markChild{
		color: rgba(0,0,0,0.4);
		transform: rotate(-45deg);
		width: 20%;
		height: 200px;
		line-height: 200px;
		display: inline-block;
		user-select: none;
		font-family: fantasy;
		text-align: center;
	}
</style>
</head>
<body>
<template id="texttemplete">
	<div style="position: absolute;width: 100%;height: 100%;overflow:hidden;display: flex;flex-direction: column;max-height: 100%;">
		<div  v-if="showPrint" style="width:100%;" id="template_ignoreDiv">
			<div style="float:right;margin:5px">
				<input class="btn btn-primary"  type="button"  @click="printPDF" value="<spring:message code='auto_2371'/>" />
				<input class="btn btn-primary"  type="button" @click="closeWindow" value="<spring:message code='auto_2372'/>" />

			</div>
			<div style="clear:both"></div>
		</div>
		<div id="template_printWrap" style="width:100%;flex: 1;">
		
		
			<iframe  v-if="url.indexOf('.pdf') > 1" v-bind:src='"/mainFrame/trainWeb/js/generic/web/viewer.html?file=" + url' width="100%" height="100%" id="temp_iframe"> </iframe>
		 
			<div v-if="url.indexOf('.pdf') < 0 " id="temp_iframe" class="preViewImg">
				<img v-bind:src="url" alt="">
				<div id="previewImgMark" class="previewImgMark"></div>
			</div>
			<!-- <iframe   v-if="url.indexOf('.pdf') < 0 " v-bind:src="url" width="100%" height="100%" id="temp_iframe"> </iframe> -->
		
		 
		</div>
		<!-- <iframe v-bind:src="url"> </iframe> -->
	</div>

</template>
<template id="videotemplete">

	<video v-on:play="play" controls   controlslist="nodownload"  v-bind:src="url" id="video" controls autoplay>
		Your browser does not support the
		<code>video</code>
		element.
	</video>

</template>

<div>
	<div id="task-preview">
		<component :is=type :url=url :showPrint=showPrint style="width:100%;height:950px"></component> <!-- 根据type选择使用的组件，例如scorm或者video -->
	</div>
</div>
</body>


	
 
<script type="text/javascript" language="javascript">

function click() {
}
function click1() {
if (event.button==2) {alert(getLanguage('x_0436')) }}
function CtrlKeyDown(){
if (event.ctrlKey) {alert(getLanguage('x_0700')) }}
document.onkeydown=CtrlKeyDown;
document.onselectstart=click;
document.onmousedown=click1;


function SendRequest(  src, callback, param ) {
	 
	
	
	if (IsNull(param)) {
		param = {};
	}
	if(sGet("token") != null)
		{ 
	param[  "token"]=sGet("token");
	
		}
 
 
 
	{
		$.ajax({
			url : src,
			type : "post",
			data : param,
			cache : false,
			async : false,
			
			dataType : "json",
			success : function(data) {  
				callback(data); 
			},
			 
			error : function(e) {
				 
			}
		});
	}
	
	
	
}
 
 
 
	$(function(){
		
		 
	Vue.component('texttemplete'/*名字不能有大寫*/, {
		template : $('#texttemplete').html(),
		props : {
			url : null
		},
		mounted: ()=>{
			let needMark=localStorage.getItem('needMark');
			if(needMark === "true"){
				let time = new Date()
				let ownMonth = time.getMonth()+1
				if(ownMonth.length < 2){
				ownMonth  = '0'+ownMonth
				}
				let ownDate = time.getDate()
				if(ownDate.length<2){
				ownDate = '0' + ownDate
				}
				let timeStr = localStorage.getItem('UserName')+ '('+localStorage.getItem('ucode')+')' +time.getFullYear()+'-'+ (ownMonth)+'-' + ownDate

				let parentDom = document.getElementById('previewImgMark')
				let j=0;
				while(j<25){
					let pName = document.createElement('p')
					pName.innerHTML = timeStr
					pName.classList.add('markChild')
					parentDom.append(pName)
					j++
				}
			}
		},
		computed: {
			showPrint: function () {
				return GetRequest()["showPrint"] === "true" || GetRequest()["showPrint"] === true
			},
		},
		methods : {
			printPDF:function(){
				$("#temp_iframe")[0].contentWindow.print();
			},
			closeWindow:function(){
				window.close();
			}
			
		}
		
	});
	Vue.component('videotemplete'/*名字不能有大寫*/, {
		template : $('#videotemplete').html(),
		props : {
			url : null
		},
		methods : {
	
		}
		
	});
	
	
	console.log(unescape( GetRequest()["file"])	)
	 
 
	SendRequest("/mainFrame/CommonResource/donwloadFile", 
			
			function(data){
		 
		
	},
			
			{"file": unescape( GetRequest()["file"])});
	
	 
	 
	g_vue = new Vue({
		el : '#task-preview',
		data:function(){  
		return	{
 
		"url": unescape( GetRequest()["file"])	
 
		}
		 
	 
		},
		
		computed : {
			type:function()
			{
				if(GetRequest()["type"] == "1"||
						GetRequest()["type"] == "2"||
						GetRequest()["type"] == "3"||
						GetRequest()["type"] == "4"||
					 
						GetRequest()["type"] == "6"||
						GetRequest()["type"] == "7"
						
				)
					{
					return "texttemplete";
					}
				
				if(GetRequest()["type"] == "5" 
						
				)
					{
				return "videotemplete";
					}
			}
		},
		methods : {

		}

	});
	
	});
	
  
	 
</script>
</html>
