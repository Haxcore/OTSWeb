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
<div id="TaskWordDlg" style="display: none">
	<file-form :data="data" addtype="<spring:message code='wordtask'/>" type="office"></file-form>
</div>
	<script type="text/javascript" language="javascript">

	    var langStr = getLangCode();
		if(langStr === "EN"){
			ELEMENT.locale(ELEMENT.lang.en);
		}
		var TaskWordDlgCallBack = null;
		
		var g_TaskWordDlg = false;
		
		var paramData;
		
		var WordVue;//vue实例对象

		var TaskWordDlg=null;
		
		function OpenTaskWordDlgInner(callBack, _param) {

			TaskWordDlgCallBack = callBack;
			let param = {
				..._param,
				startTime: _param.startTime ? new Date(_param.startTime) :'',
				endTime : _param.endTime ? new Date(_param.endTime) :''
			}
			if(IsNull(param)||IsNull(param["update"])){
				param={
					checkOnlinePermission:false,//是否在线验证
					checkOnlineTime:0,//在线验证次数
					tTime:0,
					weight:0,
					"mustDone":true,
					"otherId":"",
					"otherName":"",
					"type":"wordtask",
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
			if(g_TaskWordDlg){
				wordVue.data=param;
			}
			
			paramData=param;

			if (!g_TaskWordDlg) {
				
				wordVue=new Vue({
					el:"#TaskWordDlg",
					methods:{
							
						},
					data:function(e){
						return{
							data:param,
						}

					}
				 });
				
				g_TaskWordDlg = true;
 
				TaskWordDlg=$("#TaskWordDlg").dialog(
								{

									autoOpen : false,
									width : 900,
									title : ""+getLanguage("wordtask")+"",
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
													
													var formData = new FormData();
													
													formData.append("docfile",wordVue.data.file);
													
													formData.append("startTime",IsNull(wordVue.data.startTime)?null:timeNumberToDate(wordVue.data.startTime,true));
													
													formData.append("endTime",IsNull(wordVue.data.endTime)?null:timeNumberToDate(wordVue.data.endTime,true));
													
													formData.append("finishtype",wordVue.data.finishtype);
													
													formData.append("minviewTime",wordVue.data.minviewTime);

													formData.append("name", wordVue.data.name);
													formData.append("title", wordVue.data.name);
													
													formData.append("fromtype", wordVue.data.fromtype);
													
													formData.append("mustDone", wordVue.data.mustDone);
													formData.append("profile", wordVue.data.profile);

													formData.append("needsign", wordVue.data.needsign);

													formData.append("trainRequirements", wordVue.data.trainRequirements);
													

													formData.append("token", sGet("token"));
													formData.append("weight", wordVue.data.weight);
													formData.append("tTime", wordVue.data.tTime);


													formData.append("checkOnlinePermission", wordVue.data.checkOnlinePermission);
													formData.append("checkOnlineTime", wordVue.data.checkOnlineTime);

													if(wordVue.data.name == ""){
														OpenMsgDlg(""+getLanguage("auto_2034")+"");
														return;
													}
												
													if(wordVue.data.finishtype == "2"){
														if(IsNull(wordVue.data.startTime)){
															OpenMsgDlg(""+getLanguage("auto_2035")+"");
															return;
														}
														if(IsNull(wordVue.data.endTime)){
															OpenMsgDlg(""+getLanguage("auto_2036")+"");
															return;
														}
														
														if(wordVue.data.startTime > wordVue.data.endTime){
															OpenMsgDlg(""+getLanguage("auto_2037")+"");
															return;
														}
													}
												
												
												
													if(wordVue.data.fromtype == "2"){
														if(!IsNull(wordVue.data.otherId)){
															
															formData.append("otherId",wordVue.data.otherId);
														}else{
															if(IsNull(wordVue.data.otherName)){
																OpenMsgDlg(""+getLanguage("auto_2068")+"");
																return;
															}
														}
													}else{

														if(wordVue.data.type == "wordtask"){
													
															if(wordVue.data.file == ""){
																OpenMsgDlg(""+getLanguage("auto_2069")+"");
																return;
															}
														}
													}
													let num = Number(wordVue.data.minviewTime) / Number(wordVue.data.checkOnlineTime)
													if(wordVue.data.checkOnlinePermission && num <=2 ){
														wordVue.$message.warning(getLanguage('x_0317'))
														return
													}
													TaskWordDlgCallBack(formData);
													
													TaskWordDlg.dialog("close");
												}
											},
											{
												text : "<spring:message code='0000_cancle'/>",
												"class" : "btn btn-default btn-minier",
												click : function() {
													TaskWordDlg.dialog("close");
												}
											}

									],
									close : function() {
										TaskWordDlg.dialog("close");

									}
								});

			}
			TaskWordDlg.dialog("open");
			return false;
		}
		
	</script>
