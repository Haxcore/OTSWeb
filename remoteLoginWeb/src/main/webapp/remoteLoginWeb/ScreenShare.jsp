<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>ScreenShare</title>
</head>
<%@ include file="../commonResource/jsp/head.jsp"%>
<!-- <script src='https://192.168.7.233/external_api.js'></script> -->
<body>
	<div id="ScreenShare">
		<div v-if="!isPush" class="container-fluid  form-horizontal createPaper" style="margin-top: 10px;text-align:center;">
			<div class="row-fluid form-group" style="margin-top:200px">
				<button :disabled="!isMainPusher"  type='button' class="btn btn-primary" @click="pushBegin"><spring:message code="z_0899"/></button>
				<button  type='button' class="btn btn-primary" @click="openPushList"><spring:message code="z_0900"/></button>
				<button  type='button' class="btn btn-primary" @click="getCERT"><spring:message code="z_0901"/></button>
			</div>
		</div>
	</div>
	<div id="meet">
		
	</div>
	<div id="setRoomNameDlg" style="display: none;">
		<label><spring:message code="z_0902"/>:</label>
		<input id="roomCode" placeholder="<spring:message code='z_0903'/>" required></input>
	</div>
	<form></form>
</body>
<script type="text/javascript">
	$(function() {
		let api={};
		const pushGeneral=new Vue({
				el:"#ScreenShare",
				data:function(){
					return {
						isPush:false,
						isMainPusher:true,
						currentOper:0,
						domain:"192.168.7.233",
						options:{
							roomName: getLanguage('z_0904'),
							width: 1880,
							height: 700,
							parentNode: document.querySelector('#meet'),
							lang: 'zhCN',
							userInfo: {
								email: '',
								displayName: sGet("UserName")
							}
						}
					}
				},
				methods:{
					init:function(){//提交 
						// 输入房间号创建房间
						//const domain = '192.168.7.233';
						let url="/mainFrame/Remote/createRoom";
						if(this.currentOper===1){
							url="/mainFrame/Remote/getRoomState";
						}
						formatAjaxToPromise({
							url: url,
							data: {name:this.options.roomName},
							processData: true
						}).then((data)=>{
							if(data.error){
								const res=data.error==="exist"?getLanguage('z_0905'):getLanguage('z_0906')
								if(data.error==='exist'){
									OpenConfirmDlg(getLanguage('z_0907'),function(){
										jQuery.getScript("https://"+data.severAddress+"/external_api.js",function(){
											pushGeneral.domain=data.severAddress;
											pushGeneral.initJitsi();
										});
									});
								}else{
									OpenMsgDlg(res);
								}
								return;
							}
							if(data.severAddress){
								jQuery.getScript("https://"+data.severAddress+"/external_api.js",function(){
									pushGeneral.domain=data.severAddress;
									pushGeneral.initJitsi();
								});
							}
						})
					},
					initJitsi:function(){
						try {
							api = new JitsiMeetExternalAPI(pushGeneral.domain, pushGeneral.options);
							this.isPush=true;
							api.addListener("readyToClose",function(){
								window.location.reload();
							});
							api.addListener("participantJoined",function(data){
								//判断是否为主持人
								if(pushGeneral.isMainPusher){
									api.executeCommand("grantModerator",data.id);
								}
							});
						} catch (error) {
							OpenMsgDlg(getLanguage('z_0908'));
						}
						
					},
					pushBegin:function(){
						this.currentOper=0;
						$("#setRoomNameDlg").dialog("open");
					},
					clear:function(){
						
					},
					openPushList:function(){
						//后台查询是否存在该培训
						this.currentOper=1;
						$("#setRoomNameDlg").dialog("open");
					},
					getCERT:function(){
						window.open("https://"+pushGeneral.domain);
					}
				},/* method */
				mounted:function(e){
					// 后台查询
					formatAjaxToPromise({
						url: "/mainFrame/Remote/getPushAuth",
						data: {},
						processData: true
					}).then((data)=>{
						if(data&&data.isMainPusher){
							pushGeneral.isMainPusher=true;
						}
					})
				},
				created:function(){
					$("#setRoomNameDlg").dialog({
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
						width : 300,
						modal : true,
						appendTo : "body",
						resizable : true,
						title : "",
						buttons : [
								{
									text : ""+getLanguage("0000_ok")+"",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										if(!$("#roomCode").val()||$("#roomCode").val().length===0){
											alert(getLanguage('z_0909'));
											return;
										}
										pushGeneral.options.roomName=$("#roomCode").val();
										pushGeneral.init();
										$(this).dialog("close");
									}
								},
								{
									text : ""+getLanguage("0000_cancle")+"",
									"class" : "btn btn-default btn-minier",
									click : function() {
										$(this).dialog("close");
									}
								}
						],
						close : function() {
							
						}
					});
				}
			});
	});
</script>
</html>