<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<script type="text/javascript"
	src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"></script>
<form enctype="multipart/form-data">
	<div id="ApplyVideoTable" title="<spring:message code='ApplyVideoTable'/>" style="display: none">

		<div>
			<fieldset
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
				<legend>
					<span id="ApplyVideoTable_title"></span><span class="TableNo"></span>
					<span class="hasBalance"></span>
				</legend>
				<table cellspacing="5px"
					style="width: 100%; border-collapse: separate !important; border-spacing: 5px;">
					<tr>
						<td style="width: 75px"><span><spring:message code="auto_1517"/>:</span></td>
						<td><input id="ApplyVideo_EmployeeName" type="text"
							class="TextBoxStyle" readonly="readonly" /> <input
							id="ApplyVideo_EmployeeNameid" type="hidden" class="TextBoxStyle" />
						</td>
						<td style="width: 75px"><span><spring:message code="auto_1521"/>:</span></td>
						<td><input id="ApplyVideo_DepName" type="text"
							class="TextBoxStyle" readonly="readonly" /></td>
						<td style="width: 75px"><span><spring:message code="auto_1522"/>:</span></td>
						<td><input id="ApplyVideo_InitData" type="text"
							class="TextBoxStyle" readonly="readonly" /></td>
					</tr>

					<tr>
					    <td style="width: 75px"><span><spring:message code="auto_1518"/><span class="red1">*</span>:
						</span></td>
						<td><input style="width: 159px;"
							class=" required editQuestionnaireDlg_cell  editVideoDlg_needcheck"
							id="editApplyName" name="editApplyName" placeholder="<spring:message code='0000_clickselect'/>" type="text"
							readonly /> <input type='hidden' id="editApplyNameid"   class="editQuestionnaireDlg_cell"/></td>
					
						<td style="width: 75px"><span><spring:message code="auto_1667"/><span class="red1">*</span>:
						</span></td>
						<td><input style="width: 159px;"
							class=" required editQuestionnaireDlg_cell  editVideoDlg_needcheck"
							id="editStyle" name="editStyle" placeholder="<spring:message code='0000_clickselect'/>" type="text"
							readonly /> <input type='hidden' id="editStyleid"  class="editQuestionnaireDlg_cell"/></td>

						<td style="width: 75px"><span><spring:message code="auto_638"/>:</span></td>
						<td><input type="text" id="editCode" name="editCode"
							class="editQuestionnaireDlg_cell" placeholder="<spring:message code='auto_1546'/>" /></td>
	             </tr>

					<tr>
						<td style="width: 75px"><span><spring:message code="4000_42"/><span class="red1">*</span>:</span>
						</td>
						<td><input type="text" maxlength="255" id="editName"
							name="editName" style="width: 159px;"
							class=" required editQuestionnaireDlg_cell  editVideoDlg_needcheck" /></td>
				

						<td style="width: 75px"><span><spring:message code="0000_root"/><span class="red1">*</span>:</span>
						</td>
						<td><select id="editType" style="width: 159px">
								<option value="5" selected="selected"><spring:message code="videotask"/></option>
						</select></td>
						<td style="width: 75px"><span><spring:message code="auto_1668"/><span class="red1">*</span>:</span></td>
						<td ><div style="float: left;"><a style="font-size: 12px; color: #333"
							href="javascript:void(0)" id="p_fileuploadBtn"><span
								class="glyphicon glyphicon-paperclip"></span><spring:message code="auto_914"/></a> 
							<input type='hidden' id="p_fileuploadid"  class="editQuestionnaireDlg_cell"/>
								<input type="file" id="p_fileupload" name="p_fileupload"
							readonly="readonly" class=" required editQuestionnaireDlg_cell  editVideoDlg_needcheck"
							style="display: none" /></div>
							<div style="float: left; margin-left: 20px;" class="file-item" id="p_file" fileID="" fileName=""
								class="editQuestionnaireDlg_cell"></div><input type='hidden' id="editUploadFileName"  class="editQuestionnaireDlg_cell"/>
								<input type='hidden' id="editUploadFileUrl"  class="editQuestionnaireDlg_cell"/></td>
				
					</tr>
                     <tr>
                     
                     <tr>
					<td style="width: 75px"><spring:message code="auto_1669"/>:</td>

					<td colspan="5"><textarea rows="3" id="editQuerydesc" name="editQuerydesc" class="editQuestionnaireDlg_cell" style="width: 100%">
                    </textarea></td>
           
                     </tr>

				</table>
				</td>

				</tr>

				<tr>
					<td style="width: 75px"><spring:message code="auto_1600"/></td>
					<td></td>
					<td colspan="4"><textarea rows="3" id="ApplyVideo_TextBox_Reason" class="tablecell" style="width: 100%">
                    </textarea></td> 
				</tr>
				</table>
				<div style="display: block; height: 10px;"></div>

			</fieldset>
		</div>
		<div style="padding-top: 5px">
			<fieldset class="hislogarea" id="ApplyVideo_hislogarea"
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">


				<button type='button' id="toggle_ApplyVideo__hislog"
					class="btn btn-primary btn-sm"><spring:message code="auto_1601"/></button>
				<div style="width: 100%; height: 100%; display: none"
					id="assess_ApplyVideo_content">
					<table class="hislogtable" border="0" cellspacing="0"
						cellpadding="0" width="100%"></table>
				</div>


			</fieldset>
		</div>

	</div>
</form>

<script type="text/javascript">
	var ApplyVideo_tableoper = null;

	function ApplyVideoInit() {
		
		$("#editApplyName").click(function(){
    		if(!ApplyVideo_tableoper.canedit )
			{
			return;
			}
		OpenselecteEmployee(function(data){
			
			if(data.length > 0)
				{ 
			$("#editApplyName").val(data[0]["name"]);
			$("#editApplyNameid").val(data[0]["id"]);
				}
			
		});
	});
		
		/* $("#editStyle").click(function() {
			OpenSelecteVideo(function(data) {
				$("#editStyleid").val(data["ID"]);
				$("#editStyle").val(data["Name"]);
			});
		}); */
		
		
	 

      $("#p_fileupload").change(
		function(e) {
			if (e.target.value.lastIndexOf("\\") > 0) {
				$("#p_file").val(
						e.target.value.substring(e.target.value
								.lastIndexOf("\\") + 1));
			}
			var fileName = e.target.value.substring(e.target.value
					.lastIndexOf("\\") + 1);
         
			$("#editUploadFileName").val('');
			$("#editUploadFileUrl").val('');
			setFile(fileName);
			$("#editUploadFileName").val(fileName);
            

		});
		
		
		 
		
		initOperArea("ApplyVideo_hislogarea");

		$("#toggle_ApplyVideo__hislog").click(
				function(e) {
					$("#assess_ApplyVideo_content").toggle();

					if ($("#toggle_ApplyVideo__hislog").hasClass(
							"ui-icon-triangle-1-s")) {

						$("#toggle_ApplyVideo__hislog").removeClass(
								"ui-icon-triangle-1-s");
						$("#toggle_ApplyVideo__hislog").addClass(
								"ui-icon-triangle-1-n")
					} else if ($("#toggle_ApplyVideo__hislog").hasClass(
							"ui-icon-triangle-1-n")) {
						$("#toggle_ApplyVideo__hislog").removeClass(
								"ui-icon-triangle-1-n");
						$("#toggle_ApplyVideo__hislog").addClass(
								"ui-icon-triangle-1-s")
					}
					return false;
				});
		ApplyVideo_tableoper = new ApplyVideoTableOper("ApplyVideoTable");
		ApplyVideo_tableoper.TableHisLog.InitHislogTable("ApplyVideo_hislogarea",
				"ApplyVideohislogtable");
		ApplyVideo_tableoper.TableHisLog.resizeHislogTable("ApplyVideo_hislogarea",
				"ApplyVideohislogtable", getClientWidth() - 130);
	 

		ApplyVideo_tableoper.init();

	};
	var lastsel = null;
	var g_ApplyVideoInit_IsInit = false;
	function openApplyVideoDlgInner(option) {
 
		if (!g_ApplyVideoInit_IsInit) {
			g_ApplyVideoInit_IsInit = true;
			ApplyVideoInit();
		}

		option["tabletype"] = "ApplyVideoTable";

		$("#p_file" ).empty();//置空原来的信息
		$(".editQuestionnaireDlg_cell").val("");
		
		ApplyVideo_tableoper.open(option);

	}

	function ApplyVideoTableOper(tableoperdlgid) {
		this.baseTaleconstruct = SimpleTableOper;

		this.baseTaleconstruct(tableoperdlgid);
		delete this.baseTaleconstruct;
		this.preViewCallback = null;
		var tableoper = this;
		var that = this;
		this.fieldvaludchange = function(id) {
            /* if(id == "p_fileupload"){//上传文件
            	uploadVideoFile();
            } */
	
		}

		this.initctrlstateinner = function (data) {
    		var that = this;
    		ApplyVideo_tableoper.canedit = false;

    	}
		
		this.getApplyEmployeeCtrlID = function() {
			return "editApplyName";
		}
		//申请部门ID

		this.getApplyDepCtrlID = function() {
			return "ApplyVideo_ApplyDepName";
		}

		this.dataIsVaild = function() {//数据合法性验证
		
			/* if (!$(".editVideoDlg_needcheck").valid()) {			
				return false;//验证失败标识
			} */
	       //判断文件是否为空
			if(IsNull($("#p_fileupload").attr("candelfile")) ||  $("#p_fileupload").attr("candelfile") != 'true'){//不可编辑文件上传项时，不做判断是否为空
				return true;
			}
	       
		   var file = document.querySelector('#p_fileupload');
			 var Data = null;
			 if(IsNull(file.files[0]) && IsNull($("#editUploadFileUrl").val())){
				OpenMsgDlg(""+getLanguage("auto_2528")+"");
				return false;//验证失败标识
			} 
			return true;
		}

		this.getInitTimeID = function() {
			return "ApplyVideo_InitData";
		}

		this.otherresize = function() {

		}

		this.canCloseDlg = function() {

			return false;
		}
		this.gethislogparentid = function() {
			return "ApplyVideo_hislogarea";
		}
		this.gethislogtableid = function() {
			return "ApplyVideohislogtable";
		}

		this.checkotherdata = function() {
		}

		this.getTabledata = function() {		
			 //debugger;
		    //上传文件
			var file = document.querySelector('#p_fileupload');
			var formData = new FormData();
			formData.append("fromFile",file.files[0]);
			formData.append("type","9");
			formData.append("token", sGet("token"));
			 var Data = null;
			 var fileURL=null;
			 var fileName=null;
			if(!IsNull(file.files[0])){
				
				var postParm={
						src:"/mainFrame/trainWeb/uploadVideoFile",
						data:formData,
						
	                    callback : function(data) {
						//debugger;		
	                    	if (data["result"] == 'Failed') {
	                    		OpenMsgDlg(data["param"]);
	    						return 'CheckFalseTag';
							}else if(data["result"] == 'success'){
								fileURL = data["param"];//文件相对路径
								$("#editUploadFileUrl").val(fileURL);
							}

					   },
					processData : false, // jQuery不要去处理发送的数据
					contentType : false, // jQuery不要去设置Content-Type请求头
					async : false,//同步

				};
				PostRequestPlugin(postParm);
			} else if (!IsNull($("#editUploadFileUrl").val())) {//编辑已存在的申请单，文件已上传
				fileURL = $("#editUploadFileUrl").val();//文件相对路径		

			}/* else {//未上传文件
										return 'CheckFalseTag';
									} */

			var param = {
				"styleName" : $("#editStyle").val(),
				"styleId" : $("#editStyleid").val(),
				"code" : $("#editCode").val(),
				"name" : $("#editName").val(),
				"type" : $("#editType").val(),
				"fileUrl" : fileURL,
				"fileName" : $("#editUploadFileName").val(),
				"remark" : $("#editQuerydesc").val(),
				"applyId" : $("#editApplyNameid").val(),
				"applyName" : $("#editApplyName").val()
			};
			Data = {
				"applyId" : $("#editApplyNameid").val(),
				"items" : JSON.stringify(param),
				"remark" : $("#ApplyVideo_TextBox_Reason").val()
			};
			return Data;
		}

		this.getEmployeeID = function() {

			return "ApplyVideo_EmployeeName";
		}

		this.getDepNameID = function() {

			return "ApplyVideo_DepName";
		}

		this.clearTable = function() {
			$("#p_file").empty();//置空原来的信息
			$(".editQuestionnaireDlg_cell").val("");
			$("#ApplyVideo_TextBox_Reason").val("");
			this.InitTableInner(this.initdata);
			this.clearoperbutton();
			//this.setEditState(true);
		}

		/* this.setEditState = function(canedit) {
			if (!canedit) {
				ApplyVideo_tableoper.canedit = false;

				$("#ApplyVideo_TextBox_Reason").attr("readonly", "readonly");

			} else {
				$("#ApplyVideo_TextBox_Reason").removeAttr("readonly");
				ApplyVideo_tableoper.canedit = true;
			}

		} */

		this.resizeDlg = function() {
			$("#" + this.ID).dialog("option", "width", getClientWidth() - 100);

			//$('#ApplyVideo_listtable').setGridWidth(getClientWidth() - 140);

			ApplyVideo_tableoper.TableHisLog.resizeHislogTable(
					"ApplyVideohislogarea", "ApplyVideohislogtable",
					getClientWidth() - 140);

		}
		this.getVaildGroupName = function() {
			return "ApplyVideo_needcheck";
		}
		//设置表单数据

		this.getCreateEmployeeID = function() {

			return "ApplyVideo_EmployeeName";
		}

		this.getCreateEmployeeDepID = function() {
			return "ApplyVideo_DepName";
		}
		this.getEmployeeHiddenID = function() {

			return "ApplyVideo_EmployeeNameid";
		}

		this.InitTableInner = function(data) {

		}
		this.InitMenuState = function(data) {
		};
		this.getMenuItem = function() {

		}
		this.MenuSelectCallback = function(selectmenuid) {
		}

		this.InitTable = function(data) {

			$("#p_file").empty();//置空原来的信息
			$(".editQuestionnaireDlg_cell").val("");

			/* 	$("#" + this.getCreateEmployeeID()).val(data["creater"]);
				$("#" + this.getCreateEmployeeDepID()).val(data["createdep"]);
				$("#" + this.getInitTimeID()).val(data["inittimie"]); */

			$("#ApplyVideo_TextBox_Reason").val(data["remark"]);
			this.InitTableInner(data);
			var d = data["items"];
			if (!IsNull(d)) {

				$("#editApplyName").val(d.applyName);
				$("#editApplyNameid").val(d.applyId);
				$("#editStyle").val(d.styleName);
				$("#editStyleid").val(d.styleId);
				$("#editCode").val(d.code);
				$("#editName").val(d.name);
				$("#editType").val(d.type);
				$("#editUploadFileName").val(d.fileName);
				$("#editUploadFileUrl").val(d.fileUrl);
				setFileContainDownBtn(d.fileName);//提供文件下载按钮
				$("#editQuerydesc").val(d.remark);

				//this.setEditState(data["state"] != "OK");
			}

		}

	}

	function setFile(fileName) {

		$("#p_file").empty();//置空原来的信息

		var del = "onclick=delCefFile()";
		var fileID = "";
		$(
				"<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"
						+ fileName
						+ "'>"
						+ fileName
						+ "</a>"
						+ "<i class='glyphicon glyphicon-remove file-delete' id='delUploadFile' style='cursor: pointer' title='"
						+ getLanguage("0000_title_del") + "'   fileID='"
						+ fileID + "'    " + del + "></i>").appendTo(
				$("#p_file")); //添加标签			

		$("#editUploadFileName").val(fileName);
		$("#p_file").attr("fileName", fileName);
	}

	//下载文件包含下载按钮，用于已经上传的文件
	function setFileContainDownBtn(fileName) {

		$("#p_file").empty();//置空原来的信息

		var down = "onclick=downCefFile()";
		var del = "onclick=delCefFile()";
		var fileID = "";
		$(
				"<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"
						+ fileName
						+ "'>"
						+ fileName
						+ "</a>"
						+ "<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"
						+ getLanguage("auto_1540")
						+ "'  fileID='"
						+ fileID
						+ "'  "
						+ down
						+ "></i> "
						+ "<i class='glyphicon glyphicon-remove file-delete' id='delUploadFile' style='cursor: pointer' title='"
						+ getLanguage("0000_title_del") + "'   fileID='"
						+ fileID + "'    " + del + "></i>").appendTo(
				$("#p_file")); //添加标签			

		$("#editUploadFileName").val(fileName);
		$("#p_file").attr("fileName", fileName);
	}

	function delCefFile() {

		if (IsNull($("#p_fileupload").attr("candelfile"))
				|| $("#p_fileupload").attr("candelfile") != 'true') {
			return;
		}

		$("#editUploadFileName").val('');
		$("#editUploadFileUrl").val('');
		var file = document.getElementById('p_fileupload');
		file.value = '';
		$("#p_file").empty();
	}

	function downCefFile() {
		//console.log("down FileID"+getLanguage("auto_1603")+"" + $(target).attr("FileID"));

		//下载已上传的文件不设置权限控制
		/* if(IsNull($("#p_fileupload").attr("candelfile")) ||  $("#p_fileupload").attr("candelfile") != 'true'){
			return;
		} */

		var fileUrl = $("#editUploadFileUrl").val();
		var fileName = $("#editUploadFileName").val();

		if (IsNull(fileUrl)) {
			OpenMsgDlg("" + getLanguage("auto_2529") + "");
			return;
		}

		var alink = document.createElement('a');
		alink.href = "/mainFrame/CommonResource/downloadVideoFile?fileUrl="
				+ fileUrl + "&&fileName=" + fileName;
		document.body.appendChild(alink);
		alink.click();
		document.body.removeChild(alink);
	}

	function uploadVideoFile() {

		if ($("#editType").val() == "5") {
			$("#p_fileupload").attr("accept",
					"video/mp4,video/x-msvideo,video/x-m4v,video/quicktime");
		}

		$("#p_fileupload").click();
	}
</script>
<style type="text/css">
.form-div {
	margin: 15px 0;
	width: max-content;
}

.sec-td {
	min-width: 211px;
}

.red1 {
	color: #F00;
	font-size: 15px;
	font-family: tahoma, arial, "Hiragino Sans GB", "Hiragino Sans GB W3",
		"Microsoft Yahei";
	margin-left: 2px;
}
</style>
