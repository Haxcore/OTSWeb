<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<script type="text/javascript"
	src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"></script>
<form enctype="multipart/form-data">
	<div id="ApplyLECTable" title="<spring:message code='auto_2510'/>" style="display: none">

		<div>
			<fieldset
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
				<legend>
					<span id="ApplyLECTable_title"></span><span class="TableNo"></span>
					<span class="hasBalance"></span>
				</legend>
				<table cellspacing="5px"
					style="width: 100%; border-collapse: separate !important; border-spacing: 5px;">
					<tr>
						<td style="width: 75px"><span><spring:message code="auto_1517"/>:</span></td>
						<td><input id="ApplyLEC_EmployeeName" type="text"
							class="TextBoxStyle tagWidth" readonly="readonly" /> <input
							id="ApplyLEC_EmployeeNameid" type="hidden" class="TextBoxStyle" />
						</td>
						<td style="width: 75px"><span><spring:message code="auto_1521"/>:</span></td>
						<td><input id="ApplyLEC_DepName" type="text"
							class="TextBoxStyle tagWidth" readonly="readonly" /></td>
						<td style="width: 75px"><span><spring:message code="auto_1522"/>:</span></td>
						<td><input id="ApplyLEC_InitData" type="text"
							class="TextBoxStyle tagWidth" readonly="readonly" /></td>
					</tr>

					<tr>
						<td style="width: 75px"><span><spring:message code="auto_1658"/>:</span></td>
						<td><select id="selectAddOrChoose" 
							class="form-control tagWidth">
								<option value="addCourse"><spring:message code="auto_2511"/></option>
								<option value="chooseCourse"><spring:message code="auto_2512"/></option>
						</select></td>
						<td style="width: 75px"><span><spring:message code="auto_1659"/><span class="red1">*</span>:
						</span></td>
						<td><input
							class=" required editQuestionnaireDlg_cell  editLECDlg_needcheck tagWidth" 
							id="editLecturer" name="editLecturer" placeholder="<spring:message code='0000_clickselect'/>"
							type="text" readonly /> <input type='hidden'
							class="editQuestionnaireDlg_cell" id="editLecturerid" /></td>
						<td style="width: 75px"><span><spring:message code="4000_30"/><span class="red1">*</span>:
						</span></td>
						<td><div class="addC" style="display: flex;">
								<input type="text" id="courseCnane"
									name="courseCnane" maxlength="255"
									class="editQuestionnaireDlg_cell  addC required editLECDlg_needcheck tagWidth"
									placeholder="<spring:message code='0000_required'/>" /> <input type='hidden'
									class="editQuestionnaireDlg_cell"
									id="courseCnaneid" /> <span id="courseCnaneBtn"
									class="input-group-addon editQuestionnaireDlg_cell chooseC"
									style="width: auto; height: 33px; line-height: 22px; padding-left: 0px; padding-right: 0px;">
									<spring:message code="0000_clickselect"/> </span>
							</div></td>
					</tr>

					<tr>
						<td style="width: 75px"><span><spring:message code="auto_1661"/>:</span></td>
						<td><input type="text" maxlength="255"
							id="editQuestionnaireDlg_remark"
							name="editQuestionnaireDlg_remark"
							class="editQuestionnaireDlg_cell  noedit tagWidth" /></td>
						<td style="width: 75px"><span><spring:message code="0000_5"/>:</span></td>
						<td><input type="text" maxlength="255"
							id="editQuestionnaireDlg_goal" name="editQuestionnaireDlg_goal"
							class="editQuestionnaireDlg_cell  noedit tagWidth" /></td>
						<td style="width: 75px" rowspan="3"><span><spring:message code="auto_2029"/>:</span></td>
						<td rowspan="3">
							<div
								style="width: 231px; height: 130px; background-color: #dddddd; float: left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;">
								<img src="#" style="width: 231px; height: 130px; display: none;"
									id="pic-img">
							</div>
							<div class="" style="width: 192px;">
								<input type="hidden" id="editEmployeeDlg_photoid" class=" editQuestionnaireDlg_cell" />
								<label for="editEmployeeDlg_photo" style="cursor: pointer;"><spring:message code="y_0164"/></label>
								<input type="file" id="editEmployeeDlg_photo"
									accept=".jpg,.png,.gif,.bmp"
									style="opacity: 0;"
									class="editQuestionnaireDlg_cell  noedit"
									onchange="showPic(this.value,'editEmployeeDlg_photo','file_path','pic-img')" />
								<input type="hidden" id="file_path"
									class=" editQuestionnaireDlg_cell" /><!--记录复制图片的路径  -->
							</div>
						</td>
					</tr>

					<tr>
						<td style="width: 75px"><span><spring:message code="4000_02"/><span class="red1">*</span>:
						</span></td>
						<td><input
							class=" required editQuestionnaireDlg_cell required editLECDlg_needcheck noedit tagWidth"
							id="editQuestionnaireDlg_type" name="editQuestionnaireDlg_type"
							type="text" placeholder='<spring:message code="0000_required" />'
							readonly /> <input type='hidden'
							class="editQuestionnaireDlg_cell"
							id="editQuestionnaireDlg_typeid" /></td>

						<td style="width: 75px"><span><spring:message
									code="4000_31" />:</span></td>
						<td><input class=" editQuestionnaireDlg_cell  noedit tagWidth"
							id="editQuestionnaireDlg_score" name="editQuestionnaireDlg_score"
							type="text" /></td>

					</tr>

					<tr>
						<td style="width: 75px"><span><spring:message code="auto_1663"/>:</span></td>
						<td><select class="    editQuestionnaireDlg_cell  noedit tagWidth"
							id="editQuestionnaireDlg_isOpen"
							name="editQuestionnaireDlg_isOpen" >
							    <option value="0" selected="selected"><spring:message code="auto_677"/></option>
								<option value="1" ><spring:message code="auto_676"/></option>
								
						</select></td>

						<td class="editQuestionnaireDlg_wf" style="width: 75px"><span><spring:message code="auto_1664"/><span
								class="red1">*</span>:
						</span></td>
						<td class="editQuestionnaireDlg_wf"><input
							class="editLECDlg_needcheck noedit editQuestionnaireDlg_cell tagWidth"
							type="text" id="editQuestionnaireDlg_wf" placeholder="<spring:message code='0000_clickselect'/>"
							readonly="readonly" name="editQuestionnaireDlg_wf" /> <input
							type="hidden" class="editQuestionnaireDlg_cell"
							id="editQuestionnaireDlg_wfid" /></td>


					</tr>

					<tr>
						<td style="width: 75px"><span><spring:message code="auto_652"/>:</span></td>
						<td><input class=" editQuestionnaireDlg_cell noedit tagWidth" 
							type="text" readonly="readonly" id="editQuestionnaireDlg_plan"
							placeholder="<spring:message code='0000_clickselect'/>" name="editQuestionnaireDlg_plan" /> <input
							class="editQuestionnaireDlg_cell" type="hidden"
							id="editQuestionnaireDlg_planid" /></td>

						<td style="width: 75px"><span><spring:message
									code="0000_starttime" />:</span></td>
						<td><input
							class="editQuestionnaireDlg_cell date-picker    noedit tagWidth"
							id="editQuestionnaireDlg_starttime_course"
							name="editQuestionnaireDlg_starttime_course" type="text"
							placeholder="yyyy-MM-dd"  data-date-format="yyyy-mm-dd"  /></td>

						<td style="width: 75px"><span><spring:message
									code="0000_endtime" />:</span></td>
						<td><input
							class="editQuestionnaireDlg_cell  date-picker  noedit tagWidth"
							id="editQuestionnaireDlg_endtime_course"
							name="editQuestionnaireDlg_endtime_course" type="text"
							placeholder="yyyy-MM-dd" data-date-format="yyyy-mm-dd" /></td>
					</tr>
					<tr>
						<td style="width: 75px"><span><spring:message code="z_0072"/>:</span></td>
						<td><select class="    editQuestionnaireDlg_cell  noedit tagWidth"
							id="editQuestionnaireDlg_isCommon"
							name="editQuestionnaireDlg_isCommon" >
							    <option value="0" selected="selected"><spring:message code="auto_677"/></option>
								<option value="1" ><spring:message code="auto_676"/></option>
								
						</select></td>
					</tr>

				</table>
				</td>

				</tr>


				<tr>
					<td style="width: 75px"><spring:message code="auto_1600"/></td>
					<td colspan="7"><textarea id="ApplyLEC_TextBox_Reason"
							rows="2" cols="76" class="  tablecell"
							style="width: 100%; margin-top: 5px 0;"></textarea></td>
				</tr>
				</table>
				<!-- 	<p class="hightlight" style="margin-bottom: 5px"><spring:message code="auto_2513"/>:</p>
				<table id="ApplyLEC_listtable">
				</table>
				<div id="ApplyLEC_listtable_nav"></div> -->
				<div style="display: block; height: 10px;"></div>

			</fieldset>
		</div>
		<div style="padding-top: 5px">
			<fieldset class="hislogarea" id="ApplyLEC_hislogarea"
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">


				<button type='button' id="toggle_ApplyLEC__hislog"
					class="btn btn-primary btn-sm"><spring:message code="auto_1601"/></button>
				<div style="width: 100%; height: 100%; display: none"
					id="assess_ApplyLEC_content">
					<table class="hislogtable" border="0" cellspacing="0"
						cellpadding="0" width="100%"></table>
				</div>


			</fieldset>
		</div>

	</div>
</form>

<script type="text/javascript">
	var ApplyLEC_tableoper = null;

	function ApplyLECInit() {
		
	  /*  $("#editQuestionnaireDlg_type").click(function() {
			OpenselectCommonTree(function(data) {

				$("#editQuestionnaireDlg_typeid").val(data["id"]);
				$("#editQuestionnaireDlg_type").val(data["name"]);
			}, {
				"url" : "/mainFrame/trainWeb/queryTypeTree",
				"rootid" : 2
			});
			return false;
		}); */
		
	/* 	$("#editQuestionnaireDlg_wf").click(function(){
			OpenselectWorkFlowDlg(function(data){
			 			
					 $("#editQuestionnaireDlg_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
					 $("#editQuestionnaireDlg_wfid").val(data["id"]);				
	 
		});
		});
		
		$("#editQuestionnaireDlg_plan").click(function(){
			OpenselecteTrainPaln(function(data){
					 $("#editQuestionnaireDlg_plan").val(data["name"]);
					 $("#editQuestionnaireDlg_planid").val(data["id"]);

		});
		}); */

		editQuestionnaireDlg_isOpenChange(false);
		//$("#editQuestionnaireDlg_isOpen").change(editQuestionnaireDlg_isOpenChange);
		
		selectAddOrChoose_function();
		//$("#selectAddOrChoose").change(selectAddOrChoose_change);
		
		/* $("#editLecturer").click(function() {			
			openMulSelecteTeacher(function(data) { //打开多选讲师选择对话框窗口
				$("#editLecturerid").val('');
				$("#editLecturer").val('');					
				var param = {
					"data" : JSON.stringify(data)
				};
				var jsonObj='';
			var teachername='';
				$.each(data, function(i,v){		
					teachername +=v.name+",";
					jsonObj  += v.id+"##";
				});									
				$("#editLecturerid").val(jsonObj);
				$("#editLecturer").val(teachername);
			});
	});	 */		
		
		
	/* $('#editQuestionnaireDlg_starttime_course').datepicker({
		autoclose : true,
		todayHighlight : true
	})

	$('#editQuestionnaireDlg_endtime_course').datepicker({
		autoclose : true,
		todayHighlight : true
	}) */
	
	 //$("#courseCnaneBtn").click(openCourse);
	
	$.validator.addMethod(
			            "QuestionnaireDlg_score_judge",
			            function (value, element) {
			            	 
			            var score= $('#editQuestionnaireDlg_score').val();
			        	//var regnum="^[1-9]//d*.//d*[0.d*[1-9]//d*$]";
			        	var regnum="^\\d+(\\.\\d+)?$";
			             return new RegExp(regnum).test(score);
			            },
			            "<spring:message code='4000_editQuestionnaireDlg_score_invalid'/>"
			    );
			  $('#editQuestionnaireDlg_score').rules("add",{
				  QuestionnaireDlg_score_judge:true
			  });		
			  
			  $.validator.addMethod(
			            "editQuestionnaireDlg_compareDate",
			            function (value, element) {
			            	 
			            	var startDate = $('#editQuestionnaireDlg_starttime_course').val();
							var endDate = $('#editQuestionnaireDlg_endtime_course').val();
							
						 
							
							if(IsNull(startDate) || IsNull(endDate))
								{
								return true;
								}
							return new Date(Date.parse(startDate.replace("-", "/"))) <= new Date(Date
									.parse(endDate.replace("-", "/")));
			            },""+getLanguage("auto_2033")+""
			    );
			  
			  $('#editQuestionnaireDlg_starttime_course').rules("add",{
				  editQuestionnaireDlg_compareDate:true
			  });		
			  $('#editQuestionnaireDlg_endtime_course').rules("add",{
				  editQuestionnaireDlg_compareDate:true
			  }); 
		
		initOperArea("ApplyLEC_hislogarea");

		$("#toggle_ApplyLEC__hislog").click(
				function(e) {
					$("#assess_ApplyLEC_content").toggle();

					if ($("#toggle_ApplyLEC__hislog").hasClass(
							"ui-icon-triangle-1-s")) {

						$("#toggle_ApplyLEC__hislog").removeClass(
								"ui-icon-triangle-1-s");
						$("#toggle_ApplyLEC__hislog").addClass(
								"ui-icon-triangle-1-n")
					} else if ($("#toggle_ApplyLEC__hislog").hasClass(
							"ui-icon-triangle-1-n")) {
						$("#toggle_ApplyLEC__hislog").removeClass(
								"ui-icon-triangle-1-n");
						$("#toggle_ApplyLEC__hislog").addClass(
								"ui-icon-triangle-1-s")
					}
					return false;
				});
		ApplyLEC_tableoper = new ApplyLECTableOper("ApplyLECTable");
		ApplyLEC_tableoper.TableHisLog.InitHislogTable("ApplyLEC_hislogarea",
				"ApplyLEChislogtable");
		ApplyLEC_tableoper.TableHisLog.resizeHislogTable("ApplyLEC_hislogarea",
				"ApplyLEChislogtable", getClientWidth() - 130);
	 

		ApplyLEC_tableoper.init();

	};
	var lastsel = null;
	var g_ApplyLECInit_IsInit = false;
	function openApplyLECDlgInner(option) {
 
		
		if (!g_ApplyLECInit_IsInit) {
			g_ApplyLECInit_IsInit = true;
			ApplyLECInit();
		}

		option["tabletype"] = "ApplyLECTable";

		$(".editQuestionnaireDlg_cell").val("");
		$("#editQuestionnaireDlg_isOpen").val("0");
		$("#editQuestionnaireDlg_isCommon").val("0");
		editQuestionnaireDlg_isOpenChange(false);
		$("#pic-img").hide();
		$("#selectAddOrChoose").val("addCourse");
		selectAddOrChoose_function();
		
		ApplyLEC_tableoper.open(option);

	}

	function ApplyLECTableOper(tableoperdlgid) {
		this.baseTaleconstruct = SimpleTableOper;

		this.baseTaleconstruct(tableoperdlgid);
		delete this.baseTaleconstruct;
		this.preViewCallback = null;
		var tableoper = this;
		var that = this;
		this.fieldvaludchange = function(id) {
			
           if(id == 'selectAddOrChoose'){//课程来源列表的改变时间
        	   /* $("#selectAddOrChoose").change(selectAddOrChoose_change); */
        	   selectAddOrChoose_change();
           }
           if(id == 'courseCnane'){//选择课程
        	   openCourse();
           }
           if(id == "editEmployeeDlg_photo"){//上传课程图像
        	   $("#editEmployeeDlg_photo").trigger("click");
           }
           //是否开放
           if(id == 'editQuestionnaireDlg_isOpen'){//课程来源列表的改变时间
        	   /* $("#editQuestionnaireDlg_isOpen").off("change").on("change",function (){//解决change连续重复调用的问题
        		   editQuestionnaireDlg_isOpenChange(true); 
        	   }); */
        	   editQuestionnaireDlg_isOpenChange(true); 
           }
		}

		
		this.initctrlstateinner = function (data) {
    		var that = this;
    		ApplyLEC_tableoper.canedit = false;

    	}
		
		
		this.getApplyEmployeeCtrlID = function() {
			return "ApplyLEC_ApplyEmployeeName";
		}
		//申请部门ID

		this.getApplyDepCtrlID = function() {
			return "ApplyLEC_ApplyDepName";
		}

		this.dataIsVaild = function() {//数据合法性验证
			
		
			/* if (!$(".editLECDlg_needcheck").valid()) {			
				return false;//验证失败标识
			} */
			if(	!IsNull($('#editQuestionnaireDlg_score').val())  && !$('#editQuestionnaireDlg_score').valid()){//验证学分
				return false;//验证失败标识

			}			
			if(	!IsNull($('#editQuestionnaireDlg_starttime_course').val() && !IsNull($('#editQuestionnaireDlg_endtime_course').val())) && !$('#editQuestionnaireDlg_starttime_course').valid() && !$('#editQuestionnaireDlg_endtime_course').valid()){//验证开始时间和结束时间
				return false;//验证失败标识
			}
			
			return true;
		}

		this.getInitTimeID = function() {
			return "ApplyLEC_InitData";
		}

		this.otherresize = function() {

		}

		this.canCloseDlg = function() {

			return false;
		}
		this.gethislogparentid = function() {
			return "ApplyLEC_hislogarea";
		}
		this.gethislogtableid = function() {
			return "ApplyLEChislogtable";
		}

		this.checkotherdata = function() {
		}

		this.getTabledata = function() {		
			debugger;
		    //上传课程图像
			var file = document.querySelector('#editEmployeeDlg_photo');
			var formData = new FormData();
			formData.append("token", sGet("token"));
			formData.append("fromFile",file.files[0]);
			 var Data = null;
			if(!IsNull(file.files[0])){
				var postParm={
						src:"/mainFrame/trainWeb/uploadCousreImgFile",
						data:formData,
						callback:function(data) {
							debugger;
							if (data["result"] == "success") { 
           		
							
							//debugger;		
							var imgUrl=data["param"];//图片的相对路径				
							//讲师ID,课程名称，课程ID,备注，简介，图像url，分类id,学分，是否开放，审核流程id,培训计划id,开始时间，结束时间
							var param = {
									"lecturerids" : $("#editLecturerid").val(),
									"coursename" : $("#courseCnane").val(),
									"courseid" : $("#courseCnaneid").val(),
									"remark" : $("#editQuestionnaireDlg_remark").val(),
									"goal" : $("#editQuestionnaireDlg_goal").val(),
									"imgurl" : imgUrl,
									"filePath" : $("#file_path").val(),
									"typeid" : $("#editQuestionnaireDlg_typeid").val(),
									"score" :  $("#editQuestionnaireDlg_score").val(),
									"isopen" : $("#editQuestionnaireDlg_isOpen").val(),
									"isCommon" : $("#editQuestionnaireDlg_isCommon").val(),
									"wfid" : $("#editQuestionnaireDlg_wfid").val(),
									"planid" : $("#editQuestionnaireDlg_planid").val(),
									"starttime" : $("#editQuestionnaireDlg_starttime_course").val(),
									"endtime" : $("#editQuestionnaireDlg_endtime_course").val(),
									"source":$("#selectAddOrChoose").val()
								};
							    Data = {
									"items" : JSON.stringify(param),
									"remark" : $("#ApplyLEC_TextBox_Reason").val()
								};		
							    } else {
							    	OpenMsgDlg(data["param"]);
									return 'CheckFalseTag';
								}				
						},
						processData : false, // jQuery不要去处理发送的数据
						contentType : false, // jQuery不要去设置Content-Type请求头
						async : false,//同步
						
				};
				PostRequestPlugin(postParm);	

			} else{
				//讲师ID,课程名称，课程ID,备注，简介，图像url，分类id,学分，是否开放，审核流程id,培训计划id,开始时间，结束时间
				var param = {
						"lecturerids" : $("#editLecturerid").val(),
						"coursename" : $("#courseCnane").val(),
						"courseid" : $("#courseCnaneid").val(),
						"remark" : $("#editQuestionnaireDlg_remark").val(),
						"goal" : $("#editQuestionnaireDlg_goal").val(),
						"imgurl" : '',
						"filePath" : $("#file_path").val(),
						"typeid" : $("#editQuestionnaireDlg_typeid").val(),
						"score" :  $("#editQuestionnaireDlg_score").val(),
						"isopen" : $("#editQuestionnaireDlg_isOpen").val(),
						"isCommon" : $("#editQuestionnaireDlg_isCommon").val(),
						"wfid" : $("#editQuestionnaireDlg_wfid").val(),
						"planid" : $("#editQuestionnaireDlg_planid").val(),
						"starttime" : $("#editQuestionnaireDlg_starttime_course").val(),
						"endtime" : $("#editQuestionnaireDlg_endtime_course").val(),	
						"source":$("#selectAddOrChoose").val()
					};
				    Data = {
						"items" : JSON.stringify(param),
						"remark" : $("#ApplyLEC_TextBox_Reason").val()
					};			
			}	
			return Data;				
		}

		this.getEmployeeID = function() {

			return "ApplyLEC_EmployeeName";
		}

		this.getDepNameID = function() {

			return "ApplyLEC_DepName";
		}

		this.clearTable = function() {

			/* $("#ApplyLEC_ApplyEmployee").val(getEmployeeName());
			$("#ApplyLEC_ApplyEmployeeid").val(getEmployeeId()); */

			$("#ApplyLEC_TextBox_Reason").val("");
			//$('#ApplyLEC_listtable').jqGrid("clearGridData");
			//TryAddNewRow("ApplyLEC_listtable", "code");

			this.clearoperbutton();
			this.setEditState(true);
		}

		this.setEditState = function(canedit) {
			if (!canedit) {
				ApplyLEC_tableoper.canedit = false;

				$("#ApplyLEC_TextBox_Reason").attr("readonly", "readonly");

			} else {
				//$("#ApplyLEC_listtable_nav_left .navtable").show();	   
				$("#ApplyLEC_TextBox_Reason").removeAttr("readonly");
				ApplyLEC_tableoper.canedit = true;
			}

		}

		this.resizeDlg = function() {
			$("#" + this.ID).dialog("option", "width", getClientWidth() - 100);

			//$('#ApplyLEC_listtable').setGridWidth(getClientWidth() - 140);

			ApplyLEC_tableoper.TableHisLog.resizeHislogTable(
					"ApplyLEChislogarea", "ApplyLEChislogtable",
					getClientWidth() - 140);

		}
		this.getVaildGroupName = function() {
			return "ApplyLEC_needcheck";
		}
		//设置表单数据

		this.getCreateEmployeeID = function() {

			return "ApplyLEC_EmployeeName";
		}

		this.getCreateEmployeeDepID = function() {
			return "ApplyLEC_DepName";
		}
		this.getEmployeeHiddenID = function() {

			return "ApplyLEC_EmployeeNameid";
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
			$(".editQuestionnaireDlg_cell").val("");
			$("#editQuestionnaireDlg_isOpen").val("0");
			$("#editQuestionnaireDlg_isCommon").val("0");
			editQuestionnaireDlg_isOpenChange(false);
			$("#pic-img").hide();
			$("#selectAddOrChoose").val("addCourse");
			selectAddOrChoose_function();
			

			$("#" + this.getCreateEmployeeID()).val(data["creater"]);
			$("#" + this.getCreateEmployeeDepID()).val(data["createdep"]);
			$("#" + this.getInitTimeID()).val(data["inittimie"]);

			$("#ApplyLEC_TextBox_Reason").val(data["remark"]);
							
			var d=data["items"];
			if(!IsNull(d)){	
			$("#selectAddOrChoose").val(d.source);
			selectAddOrChoose_function();
			$("#editLecturer").val(d.lecturers);
			$("#editLecturerid").val(d.lecturerids);
			$("#courseCnane").val(d.coursename);
			if( !IsNull(d.courseid)){
			$("#courseCnaneid").val(d.courseid);
			}
			$("#editQuestionnaireDlg_remark").val(d.remark);
			$("#editQuestionnaireDlg_goal").val(d.goal);	
			if( !IsNull(d.imgurl)){
				$("#pic-img").attr("src",(d.imgurl));
				$("#pic-img").show();
				$("#file_path").val(d.filePath);//复制文件路径
			}else{
				$("#pic-img").hide();
			}
			if(!IsNull(d.typeid)){
			$("#editQuestionnaireDlg_type").val(d.type);
			$("#editQuestionnaireDlg_typeid").val(d.typeid);
			}
			$("#editQuestionnaireDlg_score").val(d.score == 0 ? "" :d.score);
			$("#editQuestionnaireDlg_isOpen").val(d.isopen);
			$("#editQuestionnaireDlg_isCommon").val(d.isCommon);
			editQuestionnaireDlg_isOpenChange(false);
			
			if(!IsNull(d.wfid)){
				$("#editQuestionnaireDlg_wf").val(d.wf);
				$("#editQuestionnaireDlg_wfid").val(d.wfid);
			}
			if(!IsNull(d.planid)){
				$("#editQuestionnaireDlg_plan").val(d.plan);
				$("#editQuestionnaireDlg_planid").val(d.planid);
			}
			if(!IsNull(d.starttime)){
				$("#editQuestionnaireDlg_starttime_course").val(d.starttime);
			}
			if(!IsNull(d.endtime)){
				$("#editQuestionnaireDlg_endtime_course").val(d.endtime);
			}

			this.InitTableInner(data);
			this.setEditState(data["state"] != "OK");
			}
		}

	}


	function editQuestionnaireDlg_isOpenChange(autoUpdate) {
		if ($("#editQuestionnaireDlg_isOpen").val() == "0") {
			$(".editQuestionnaireDlg_wf").hide();
			//$('#editQuestionnaireDlg_wf').attr("disabled",true);
			$("#editQuestionnaireDlg_wf").rules("add", {
				required : false

			})
		} else {
			$(".editQuestionnaireDlg_wf").show();
	        //$('#editQuestionnaireDlg_wf').attr("disabled",false);
			$("#editQuestionnaireDlg_wf").rules("add", {
				required : true

			})
			if(autoUpdate == true){//true时自动填充流程
				//自动添加最新版本的课程申请单流程
				 SendRequest("/mainFrame/workflow/queryWfByType",
							function(data) { 
								 $("#editQuestionnaireDlg_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
								 $("#editQuestionnaireDlg_wfid").val(data["id"]);
								 
							}, {"type":"ApplyAddCourseTable" });
						 
			}
		}
	}

	function selectAddOrChoose_change() {//select改变事件
		var optionValue = $("#selectAddOrChoose").val();
		$(".editQuestionnaireDlg_cell").val("");
		$("#editQuestionnaireDlg_isOpen").val("0");
		$("#editQuestionnaireDlg_isCommon").val("0");
		editQuestionnaireDlg_isOpenChange(false);
		$("#pic-img").hide();
	
		if (optionValue == "chooseCourse") {		
			   $('.chooseC').show();
			/*  $('#chooseC').trigger("click"); */
			   openCourse();
		} else {
			   $('.chooseC').hide();   
		}
	}
	
	function selectAddOrChoose_function() {//select改变事件
		var optionValue = $("#selectAddOrChoose").val();
	
		$(".editQuestionnaireDlg_cell").val("");
		$("#editQuestionnaireDlg_isOpen").val("0");
		$("#editQuestionnaireDlg_isCommon").val("0");
		editQuestionnaireDlg_isOpenChange(false);
		$("#pic-img").hide();
	
		if (optionValue == "chooseCourse") {		
			   $('.chooseC').show();
			   
		} else {
			   $('.chooseC').hide();			   
		}
	}
	
	function openCourse(){
		 openSelecteCourse(function(data){
			 
			$(".editQuestionnaireDlg_cell").val("");
			$("#editQuestionnaireDlg_isOpen").val("0");
			$("#editQuestionnaireDlg_isCommon").val("0");
			editQuestionnaireDlg_isOpenChange(false);
			$("#pic-img").hide();
			 
			//课程名，课程ID,课程图像，备注，简介，分类名，是否开放，流程名，学分，培训计划，开始时间，结束时间
			$("#courseCnane").val(data['name']);
			$("#courseCnaneid").val(data['id']);
			//$("#editQuestionnaireDlg_lecids").val(data['lecturerids']);
			if( !IsNull(data['fileUrl'])){
				$("#pic-img").attr("src",(data['fileUrl']));
				$("#pic-img").show();
				$("#file_path").val(data['filePath']);//复制文件路径
				
			}else{
				$("#pic-img").hide();
			}
			
			$("#editQuestionnaireDlg_remark").val(data['remark']);
			$("#editQuestionnaireDlg_goal").val(data['goal']);
			$("#editQuestionnaireDlg_type").val(data['type']);
			$("#editQuestionnaireDlg_typeid").val(data['typeid']);
			$("#editQuestionnaireDlg_isOpen").val(data['isopen'] );
			$("#editQuestionnaireDlg_isCommon").val(data['isCommon']);
		    editQuestionnaireDlg_isOpenChange(false);
			if( !IsNull(data['isopen']) && data['isopen'] == '1'){
			    $("#editQuestionnaireDlg_wf").val(data['wf'] );
			    $("#editQuestionnaireDlg_wfid").val(data['wfid'] );
			    
			}
			$("#editQuestionnaireDlg_score").val(data['score'] );
			$("#editQuestionnaireDlg_plan").val(data['planName'] );
			$("#editQuestionnaireDlg_planid").val(data['planId'] );

			$("#editQuestionnaireDlg_starttime_course").val(data['start'] );
			$("#editQuestionnaireDlg_endtime_course").val(data['end'] );
				
			$("#editLecturer").val(data['lecturer'] );	//讲师
			$("#editLecturerid").val(data['lecturerids'] );
			                                                   
		});
	 }
</script>
<style type="text/css">
.form-div {
	margin: 15px 0;
	width: max-content;
}

.tagWidth {
	width: 280px;
}

.red1 {
	color: #F00;
	font-size: 15px;
	font-family: tahoma, arial, "Hiragino Sans GB", "Hiragino Sans GB W3",
		"Microsoft Yahei";
	margin-left: 2px;
}
</style>
