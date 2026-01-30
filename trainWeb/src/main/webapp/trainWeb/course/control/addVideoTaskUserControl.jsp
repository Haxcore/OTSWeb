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
<div id="CourseTaskVideoDlg" style="display: none">

		<file-form :data="data" addtype="<spring:message code='videotask'/>" type="video"></file-form>

</div>
<div></div>
	<script type="text/javascript" language="javascript">
	var langStr = getLangCode();
	if(langStr === "EN"){
		ELEMENT.locale(ELEMENT.lang.en);
	}
		
		var TaskVideoDlgCallBack = null;//回调函数
		var g_TaskVideoDlg = false;//重复初始化标识符
		
		var videoVue;//vue实例对象

		var CourseTaskVideoDlg=null;
		
		function OpenTaskVideoDlgInner(callBack, _param) {
			let param = {
				..._param,
				startTime: _param.startTime ? new Date(_param.startTime) :'',
				endTime : _param.endTime ? new Date(_param.endTime) :''
			}

			PostRequest("/mainFrame/trainWeb/Course/selectLectures", function(data){
				var tilist=data["data"];

				var optionsArray=[];
				for(var i=0; i<tilist.length;i++){
					var ti=tilist[i];
					optionsArray.push({"key":ti.id,"value":ti.name});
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
						"type":"videotask",
						"name":"",
						"fileName":"",
						"finishtype":"1",
						"fromtype":"1",
						"startTime":"",
						"endTime":"",
						"minviewTime":0,
						"add":true,
						"file":"",
						'needsign':"0",
						"trainRequirements":"",
						"profile":"",
						"fileList":[{"id":guidGenerator()}],
						"courseId":param["courseId"]
					};
				}

				param={...param,"options":optionsArray};

				if(g_TaskVideoDlg){
					videoVue.data=param;
				}
				TaskVideoDlgCallBack = callBack;
				if (!g_TaskVideoDlg) {
					 
					videoVue=new Vue({
						el:"#CourseTaskVideoDlg",
						methods:{
								
							},
						data:function(e){
							return{
								data:param,
							}

						}
					});
					
					$('.datapicker').datepicker({
						language: getDatepickerLanguageType(),
						autoclose : true,
						todayHighlight : true,
						format: "yyyy-mm-dd"
					})
					
					g_TaskVideoDlg = true;
	
					CourseTaskVideoDlg=$("#CourseTaskVideoDlg").dialog(
									{

										autoOpen : false,
										width : 900,
										height : getClientHeight() - 350,
										title : ""+getLanguage("videotask")+"",
										modal : true,
										appendTo : "form",
										draggable : true,
										resizeable : true,
										buttons : [

												{
													text : "<spring:message code='0000_ok'/>",
													"class" : "btn btn-primary btn-minier",
													click : function() {
														
														console.log("addVideoTaskUserControl");
														var formData = new FormData();
														
														formData.append("docfile",videoVue.data.file);
														formData.append("token",sGet("token"));
														formData.append("startTime",IsNull(videoVue.data.startTime)?null: timeNumberToDate(videoVue.data.startTime,true));
														
														formData.append("endTime",IsNull(videoVue.data.endTime)?null:timeNumberToDate(videoVue.data.endTime,true));
														
														formData.append("finishtype",videoVue.data.finishtype);
														
														
														formData.append("minviewTime",videoVue.data.minviewTime);

														formData.append("name", videoVue.data.name);
														
														formData.append("title", videoVue.data.name);
														
														formData.append("fromtype", videoVue.data.fromtype);
														
														formData.append("mustDone", videoVue.data.mustDone);

														formData.append("needsign", videoVue.data.needsign);

														formData.append("trainRequirements", videoVue.data.trainRequirements);													
														
														formData.append("profile", videoVue.data.profile);

														formData.append("weight", videoVue.data.weight);

														formData.append("tTime", videoVue.data.tTime);

														formData.append("checkOnlinePermission", videoVue.data.checkOnlinePermission);
														formData.append("checkOnlineTime", videoVue.data.checkOnlineTime);

														
														
														if(videoVue.data.name == ""){
															OpenMsgDlg(""+getLanguage("auto_2034")+"");
															return;
														}
														
														if (videoVue.data.finishtype == "2") {
															if (IsNull(videoVue.data.startTime)) {
																OpenMsgDlg("" + getLanguage("auto_2035") + "");
																return;
															}
															if (IsNull(videoVue.data.endTime)) {
																OpenMsgDlg("" + getLanguage("auto_2036") + "");
																return;
															}

															if (videoVue.data.startTime > videoVue.data.endTime) {
																OpenMsgDlg("" + getLanguage("auto_2037") + "");
																return;
															}
														}
														if(videoVue.data.fromtype == "2"){
															// if(!IsNull(videoVue.data.otherId)){
																
															// 	formData.append("otherId",videoVue.data.otherId);
															// }else{
															// 	if(IsNull(videoVue.data.otherName)){
															// 		OpenMsgDlg(""+getLanguage("auto_2066")+"");
															// 		return;
															// 	}
															// }

															var itemLength = videoVue.data.fileList.length;
															if (itemLength > 0) {

																var error="";
																for (var i = 0; i < itemLength; i++) {
																	var item = videoVue.data.fileList[i];

																	if (IsNull(item.otherName) &&IsNull(item.otherId)) {
																		error+=getLanguage("z_0279")+(i+1)+getLanguage("z_0280")+getLanguage("z_0281")+"<br>";
																	}
																}


																if(error != ""){
																	OpenMsgDlg(error);
																	return;
																}


															} else {
																OpenMsgDlg(""+getLanguage("auto_2066")+"");
																return;
															}

														}else{

															if(videoVue.data.type == "videotask")
															{
														
																// if(videoVue.data.file == "")
																// {
																// OpenMsgDlg(""+getLanguage("auto_2067")+"");
																// return;
																// }

															var itemLength = videoVue.data.fileList.length;
															if (itemLength > 0) {
																
																var error="";
																for (var i = 0; i < itemLength; i++) {
																	var item = videoVue.data.fileList[i];

																	if (IsNull(item.file) && IsNull(item.fileName)) {
																		error+=getLanguage("z_0279")+(i+1)+getLanguage("z_0280")+getLanguage("z_0282")+"<br>";
																	}
																}


																if(error != ""){
																	OpenMsgDlg(error);
																	return;
																}


															} else {
																OpenMsgDlg(""+getLanguage("auto_2067")+"");
																return;
															}
															
															}
														}
														let num = Number(videoVue.data.minviewTime) / Number(videoVue.data.checkOnlineTime)
														if(videoVue.data.checkOnlinePermission && num <=2 ){
															videoVue.$message.warning(getLanguage('x_0317'))
															return
														}
														formData.append("fileList",JSON.stringify(videoVue.data.fileList));



														//
														var _this = videoVue;
														var canAddList = [];
														// 执行校验
														$.each(_this.data.fileList, function(i, item) {
															
															_this.$set(_this.data.fileList[i], "status", "loading");
															_this.$set(_this.data.fileList[i], "process", void 0);
															canAddList.push({
																index: i,
																data: item
															})
														})
														
														var that = this;
														// 开始执行上传数据
														if(canAddList && canAddList.length > 0){
															ShowLoading();
															function next(n) {
																if(n >= canAddList.length){
																	 
																	HidenLoading();

																	//执行成功
																	//判断每个项的状态是否为sucess

																	var hasError=false;
																	$.each(canAddList, function (i, item) {

																		if(item.data.status !== "success"){
																			hasError=true;
																			return false;
																		}
																		
																	})
																	if (!hasError) {
																		console.error("success")

																		TaskVideoDlgCallBack(formData);
																		$(that).dialog("close");
																	}else{
																		console.error("fail");

																	}

																	return;
																}
																// 如果是上传文件
																if(videoVue.data.fromtype == "1"){

																	if (canAddList[n].data.file == null) {//不需上传文件
																		var formDataItem = new FormData();
																		formDataItem.append("token", sGet("token"));
																		formDataItem.append("itemid", canAddList[n].data.id);
																		formDataItem.append("lectureid", canAddList[n].data.lectureid);
																		formDataItem.append("fromtype", "NoUpdateFile");
																		formDataItem.append("fileName",  canAddList[n].data.fileName);
																		formDataItem.append("filePath", canAddList[n].data.filePath);

																		formDataItem.append("token", sGet("token"));

	
																		formatToPromise({ url: "/mainFrame/trainWeb/Course/noticeTaskUploadDone", "type": "post", data: formDataItem }).then(function (res) {
																			var status = res.status;
																			var data = res.data;
																			if (status === "success") {
																				_this.$set(_this.data.fileList[canAddList[n].index], "status", "success");
																			} else {
																				_this.$set(_this.data.fileList[canAddList[n].index], "status", "error");
																			}
																			n++;
																			next(n);
																		});
																	} else {


																		var notiParams = {
																			"itemid": canAddList[n].data.id,
																			"fileName": canAddList[n].data.fileName,
																			"lectureid": canAddList[n].data.lectureid,
																			"filePath": canAddList[n].data.filePath,

																			"fromtype": "1",
																			"token": sGet("token")
																		};
																		

	
																		var uploadFile = SliceUpload({
																			//mode: "sync",//同步上传
																			file: canAddList[n].data.file,
																			autoUpload: false,
																			noticeParams: notiParams,
																			url: "/mainFrame/trainWeb/uploadMutipartFile?token=" + sGet("token"),
																			noticeUrl: "/mainFrame/trainWeb/Course/noticeTaskUploadDone",
																			progressFunc: function (progress) {
																				progress = progress || 0;
																				_this.$set(_this.data.fileList[canAddList[n].index], "progress", progress + '%');
																			},
																			upLoadFunc: function (status, info) {
																				if (status === "success") {
																					_this.$set(_this.data.fileList[canAddList[n].index], "status", "success");
																				} else {
																					_this.$set(_this.data.fileList[canAddList[n].index], "status", "error");
																				}
																				next(n + 1);
																			}
																		})
																		uploadFile.begin();
																	}
																}else if(videoVue.data.fromtype == "2"){
																	var formDataItem = new FormData();
																	formDataItem.append("token", sGet("token"));
																	formDataItem.append("itemid", canAddList[n].data.id);
																	formDataItem.append("lectureid", canAddList[n].data.lectureid);
																	formDataItem.append("otherId", !IsNull(canAddList[n].data.otherId) ? canAddList[n].data.otherId : "");
																	formDataItem.append("filePath", canAddList[n].data.filePath);
																	formDataItem.append("fileName", canAddList[n].data.filename);
																	formDataItem.append("fromtype", "2");
																	formDataItem.append("token", sGet("token"));

																	formatToPromise({ url: "/mainFrame/trainWeb/Course/noticeTaskUploadDone", "type": "post", data: formDataItem }).then(function (res) {
																		var status = res.status;
																		var data = res.data;
																		if (status === "success") {
																			_this.$set(_this.data.fileList[canAddList[n].index], "status", "success");
																		} else {
																			_this.$set(_this.data.fileList[canAddList[n].index], "status", "error");
																		}
																		n++;
																		next(n);
																	});

																}
																
															}
															next(0);											
													

														}else{
														// 没有可上传的资源信息， 需要给予提示
															OpenConfirmDlg(""+getLanguage("auto_2533")+" "+getLanguage("auto_2534")+"", function() {
																$("#batchAddDlg").dialog("close");
															}, {}, true)
														}

														///

														
													}
												},
												{
													text : "<spring:message code='0000_cancle'/>",
													"class" : "btn btn-default btn-minier",
													click : function() {
														CourseTaskVideoDlg.dialog("close");
													}
												}

										],
										close : function() {
                                          videoVue.data={type:"videotask"};//watch事件会检测type,限制文件的上传类型
										}
									});


				

				}
							
				CourseTaskVideoDlg.dialog("open");
				return false;
			},{"courseId":param["courseId"]});

		}
		
	</script>
