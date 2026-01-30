<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 <style>
 .td-content-sign{
	 text-align: left;
	 margin-left: 15px;
 }
 .form-group{
	margin: 7.5px 0;
 }
 .red1{
	color: #F00;
    font-size: 15px;
    margin-left: 2px;
 }
</style>
<div id="selectSignDlg" class="row-fluid" style="display: none">
	<form enctype="multipart/form-data">
	<table class=""
		style="border-collapse: separate; border-spacing: 0px 0px; width: 100%;border-color: rgba(255, 255, 255, 0.15);text-align: center;"
		border="1" cellspacing="5">
		<tr>
			<td><span class="showCouseTaskMode"><spring:message code='z_0244'/>:</span><span class="showExamMode"><spring:message code='auto_1808'/>:</span></td>
			<td class="td-content-sign">
				<div class="form-group">
					<input type="text" id="selectSignDlg_name" 	name="selectSignDlg_name"  class="selectSignDlg_cell" readonly />
				</div>
			</td>
		</tr>
		<tr>
			<td><spring:message code='z_0245'/><span class="red1">*</span>:</td>
			<td class="td-content-sign">
				<div style="display: flex;flex-direction: row;" class="form-group" >
					<div style="width: 100px;height: 100px;background-color: #dddddd;float:left;">
						<img src="#" style="width: 100px;height: 100px; display: none;" id="sign-pic-img" name="sign-pic-img" class="selectSignDlg_cell ">
					</div>
					<div style="float:left;padding-top: 37.5px;padding-left:15px">
						<input type="file" id="selectSignDlg_photo" name="selectSignDlg_photo"  accept=".jpg,.png,.gif,.bmp" class="input_cell selectSignDlg_cell" 
							onchange="showSignPic(this.value)">
					</div>
				</div>
			</td>
		</tr>
		<tr>
			<td><spring:message code='z_0246'/><span class="red1">*</span>:</td>
			<td class="td-content-sign">
				<div class="form-group">
					<input type="text" style="-webkit-text-security:disc" id="selectSignDlg_pwd" 	name="selectSignDlg_pwd" class="selectSignDlg_cell required selectSignDlg_needcheck" />
				</div>
			</td>
		</tr>
	</table>
	</form>
 
</div>

<script type="text/javascript" language="javascript">

    var selectSignDlgCallBack = null;
	var g_openSelecteSignInner = false;

	var selectSignDlgParam = null;

    function openSelecteSignInner(callBack,closeCallBack,param) {
 
		selectSignDlgCallBack = callBack;
		selectSignDlgCloseCallBack= closeCallBack;
		selectSignDlgParam=param;
		
		var showMode =selectSignDlgParam.showMode === "examMode";//判断是否为考试签名模式
        
        if (!g_openSelecteSignInner) {
			g_openSelecteSignInner = true;        	
			
			$("#selectSignDlg").dialog({
                autoOpen: false,
                title: "<spring:message code='z_0242'/>",
                modal: true,
                appendTo: "form",
                draggable: true,
				resizeable: true,
				width:500,
				closeOnEscape:false,
				// open: function() { // open event handler
				// 	$(this).parent().find(".ui-dialog-titlebar-close").hide(); // hide it
				// },
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[
         				{
							"text" : "<spring:message code='0000_ok'/>",
						    "class" : "btn btn-primary btn-minier",
                            click: function () {
								debugger

								if (!$(".selectSignDlg_needcheck").valid()) {
									return;
								}	 
								var val = $('#sign-pic-img').attr("src");	
								if(IsNull(val) || val == "#"){
									OpenMsgDlg(getLanguage("z_0243")); 
									return;
								} 
		
								var file = document.querySelector('#selectSignDlg_photo');
								var formData = new FormData();
								formData.append("fromFile",file.files[0]);
								formData.append("pwd",$("#selectSignDlg_pwd").val());
								formData.append("token", sGet("token"));	

								var that=$("#selectSignDlg");


								PostRequestPlugin({
									src: "/mainFrame/Organize/uploadEmployeeSignature",
									processData: false,
									contentType: false,
									needshowloading: true,
									data: formData,
									callback: function(data){

										if (data["result"] == 'Failed') {
											OpenMsgDlg(data["param"]); 
											return;
										}else if(data["result"] == 'success'){

                                            debugger
											if(selectSignDlgCallBack){
											//获取签章图片地址
											if(data.param && !IsNull(data.param.signUrl)){
											 
												selectSignDlgCallBack(data.param.signUrl)
											}
											selectSignDlgCloseCallBack=null;//在selectSignDlgCallBack中回调函数中处理管理窗口后的逻辑
                                            that.dialog("close");
                                            $("#examinationMarking-table").jqGrid('setGridParam', { datatype: 'json' }).trigger("reloadGrid");
												
											}

										}			
				
									}
								});
                            }
                        }
                    ],/* 按钮 */
                close: function () {

					if(selectSignDlgCloseCallBack){
						selectSignDlgCloseCallBack();
					}

                }
			});
			
			// $.validator.addMethod(
			// "signDlg_judgeImg",
			// function (value, element) {
					
			// 	var val = $('#sign-pic-img').attr("src");	
			// 	debugger;			
 
			// 	if(IsNull(val) || val == "#"){
			// 		return false;
			// 	}else{
			// 		return true;
			// 	}
			// },"请上传签章图片" );
				
			// $('#selectSignDlg_photo').rules("add",{
			// 	signDlg_judgeImg:true
			// });
		}

		$("#selectSignDlg .selectSignDlg_cell").val("");
		$("#sign-pic-img").hide();
		$("#selectSignDlg #sign-pic-img").attr("src","");
		

		//查询当前人员的签章图片
		PostRequestPlugin({
			src: "/mainFrame/Organize/queryEmployeSignatrue",
			needshowloading: true,
			data: {},
			callback: function(data){
					
				if(data["result"] == 'success'){
					if(data.param && !IsNull(data.param.signUrl)){
						$("#sign-pic-img").show();
						$("#sign-pic-img").attr("src", data.param.signUrl);
					}
				}	
			}
		});

		$("#selectSignDlg #selectSignDlg_name").val(selectSignDlgParam.title);

		if(showMode){
			$("#selectSignDlg").dialog("option","title", getLanguage("z_0450"));
			$("#selectSignDlg .showExamMode").show();
			$("#selectSignDlg .showCouseTaskMode").hide();
		}else{
			$("#selectSignDlg").dialog("option","title", getLanguage("z_0242"));
			$("#selectSignDlg .showExamMode").hide();
			$("#selectSignDlg .showCouseTaskMode").show();
		}




        $("#selectSignDlg").dialog("open");
        return false;
    }
	
	function showSignPic(filename) {
			var file = document.getElementById("selectSignDlg_photo").files[0];
			if (IsNull(file)) {
				//$("#sign-pic-img").hide();
				return;
			}
			var flag = false; //状态
			var arr = [ "jpg", "png", "gif" ,"bmp"];
			//取出上传文件的扩展名
			var index = filename.lastIndexOf(".");
			var ext = filename.substr(index + 1);
			console.log("ext:" + ext + ",filename:" + filename);
			//循环比较
			for (var i = 0; i < arr.length; i++) {
				if (ext.toLowerCase() == arr[i].toLowerCase()) {
					flag = true; //一旦找到合适的，立即退出循环
					break;
				}
			}
			//条件判断
			if (!flag) {//文件名不合法，不做显示处理
				$("#sign-pic-img").hide();
			    return;
			}
			var re = new FileReader();
			re.readAsDataURL(file);
			re.onload = function(re) {
				$("#sign-pic-img").show();
				$("#sign-pic-img").attr("src", re.target.result);
			}
		}
 
   
</script>
