<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<style>
	.file {
    position: relative;
    display: inline-block;
    border-radius: 4px;
    padding: 4px 12px;
    overflow: hidden;
    text-decoration: none;
    text-indent: 0;
    line-height: 20px;
/*     color: #1E88C7;
    border: 1px solid #99D3F5;
    background: #D0EEFF; */
	}
	.file input {
	    position: absolute;
	    font-size: 100px;
	    right: 0;
	    top: 0;
	    opacity: 0;
	}
	.file:hover {
	 /*    background: #AADFFD;
	    border-color: #78C3F3;
	    color: #004974; */
	    text-decoration: none;
	}
</style>
<script type="text/javascript">

	InitFileform();

</script>
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
<div id="TaskDocDlg" style="display: none">
	<file-form :data="data" addtype="<spring:message code='auto_1681'/>" type="scorm"></file-form>
</div>
	<script type="text/javascript" language="javascript">
	var langStr = getLangCode();
	if(langStr === "EN"){
		ELEMENT.locale(ELEMENT.lang.en);
	}
		var TaskDocDlgCallBack = null;
		var g_TaskDocDlg = false;
		
		var paramData;
		
		var docVue;//vue实例对象
		var TaskDocDlg=null;
		function OpenTaskDocDlgInner(callBack, _param) {
			let param = {
				..._param,
				startTime: _param.startTime ? new Date(_param.startTime) :'',
				endTime : _param.endTime ? new Date(_param.endTime) :''
			}
			TaskDocDlgCallBack = callBack;
			
			if(IsNull(param)||IsNull(param["update"])){
				param={
					tTime:0,
					weight:0,
					"mustDone":true,
					"otherId":"",
					"otherName":"",
					"type":"scromtask",
					"name":"",
					"fileName":"",
					"finishtype":"1",
					"fromtype":"1",
					"startTime":"",
					"endTime":"",
					"minviewTime":0,
					"add":true,
					"file":"",
					"profile":"",
					"needsign":"0",
					"trainRequirements":"",
					"courseId":param["courseId"]
				};
			}
			if(g_TaskDocDlg){
				docVue.data=param;
			}
			
			paramData=param;

			if (!g_TaskDocDlg) {
				
				docVue=new Vue({
					el:"#TaskDocDlg",
					methods:{
							
						},
					data:function(e){
						return{
							data:param,
						}

					}
				 });
				
				g_TaskDocDlg = true;
 
				TaskDocDlg = $("#TaskDocDlg").dialog(
								{

									autoOpen : false,
									width : 900,
									title : ""+getLanguage("auto_1681")+"",
									//height : getClientHeight() - 130,
									modal : true,
									appendTo : "form",
									draggable : true,
									resizeable : true,
									//show: 'fade',
									////hide: 'fade',
									buttons : [

											{
												text : "<spring:message code='0000_ok'/>",
												"class" : "btn btn-primary btn-minier",
												click : function() {
													console.error("文档任务");
													var formData = new FormData();
													
													formData.append("docfile",docVue.data.file);
													
													formData.append("startTime",IsNull(docVue.data.startTime)?'':timeNumberToDate(docVue.data.startTime,true) );
													
													formData.append("endTime",IsNull(docVue.data.endTime)?'':timeNumberToDate(docVue.data.endTime,true));
													
													formData.append("finishtype",docVue.data.finishtype);
													
													formData.append("minviewTime",docVue.data.minviewTime);

													formData.append("name", docVue.data.name);
													
													formData.append("title", docVue.data.name);
													
													formData.append("fromtype", docVue.data.fromtype);
													
													formData.append("mustDone", docVue.data.mustDone);

													formData.append("profile", docVue.data.profile);

													formData.append("needsign", docVue.data.needsign);

													formData.append("trainRequirements", docVue.data.trainRequirements);													

													formData.append("weight", docVue.data.weight);

													formData.append("tTime", docVue.data.tTime);

													formData.append("token", sGet("token"));
													
													if(docVue.data.name == "")
													{
														OpenMsgDlg(""+getLanguage("auto_2034")+"");
														return ;
													}
													
													
													if(docVue.data.finishtype == 2) {

														if(docVue.data.startTime == ""){
															OpenMsgDlg(""+getLanguage("auto_2035")+"");
															return ;
														}
														if(docVue.data.endTime == ""){
															OpenMsgDlg(""+getLanguage("auto_2036")+"");
															return ;
														}
														if(docVue.data.startTime > docVue.data.endTime){
															OpenMsgDlg(""+getLanguage("auto_2037")+"");
															return ;
														}
													}
													debugger;
													if(docVue.data.fromtype == "2"){
														if(!IsNull(docVue.data.otherId)){
															
															formData.append("otherId",docVue.data.otherId);
														}else{
															if(IsNull(docVue.data.otherName)){
																OpenMsgDlg(""+getLanguage("auto_2038")+"");
																return;
															}
														}
													}else{

														if(docVue.data.file == "")
														{
															OpenMsgDlg(""+getLanguage("auto_2039")+"");
															return;
														}
														
													}

													TaskDocDlgCallBack(formData);
													
													// $(this).dialog("close");
													TaskDocDlg.dialog("close");
												}
											},
											{
												text : "<spring:message code='0000_cancle'/>",
												"class" : "btn btn-default btn-minier",
												click : function() {
													// $(this).dialog("close");
													TaskDocDlg.dialog("close");
												}
											}

									],
									close : function() {

									}
								});

			}
			// $("#TaskDocDlg").dialog("open");
			TaskDocDlg.dialog("open");
			return false;
		}
		
	</script>
