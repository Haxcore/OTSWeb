<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!-- 培训计划实施申请单 -->
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
 <script src="/mainFrame/commonResource/js/contextMenu/src/jquery.contextMenu.js"></script>
 <style type="text/css">
.red1 {
	color: #F00;
	font-size: 15px;
	font-family: tahoma, arial, "Hiragino Sans GB", "Hiragino Sans GB W3",
		"Microsoft Yahei";
	margin-left: 2px;
}
</style>

<form enctype="multipart/form-data">
	<div id="ApplyTrainPlanActiveTable" title="<spring:message code='ApplyTrainPlanActiveTable'/>"
		style="display: none">
		<div id="courseDlg" style="display: none">
			<fieldset
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
				<legend>
					<span id="ApplyLECTable_title"></span><span class="TableNo"></span>
					<span class="hasBalance"></span>
				</legend>
				<table cellspacing="5px"
					style="width: 100%; border-collapse: separate !important; border-spacing: 5px;">

					<tr>

						<td style="width: 75px"><span><spring:message code="auto_2779"/><span class="red1">*</span>:
						</span></td>
						<td><div class="addC" style="display: flex;align-items: baseline;">
								<input type="text" id="courseCname" name="courseCname"
									maxlength="255" style="width: 159px;"
									class="applyTrainPlanDlg_course_cell  addC required editLECDlg_needcheck"
									placeholder="<spring:message code='0000_required'/>" /> <input type='hidden'
									class="applyTrainPlanDlg_course_cell" id="courseCnameid" />
							</div></td>

						<td style="width: 75px"><span><spring:message code="auto_1659"/>:</span></td>
						<td><input style="width: 159px;"
							class=" applyTrainPlanDlg_course_cell "
							id="editLec" name="editLec" placeholder="<spring:message code='0000_clickselect'/>"
							type="text" readonly /> <input type='hidden'
							class="applyTrainPlanDlg_course_cell" id="editLecturerid" /></td>

						<td style="width: 75px" rowspan="3"><span><spring:message code="auto_2029"/>:</span></td>
						<td rowspan="3">
							<div
								style="width: 231px; height: 130px; background-color: #dddddd; float: left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;">
								<img src="#" style="width: 231px; height: 130px; display: none;"
									id="pic-img">
							</div>
							<div class="" style="width: 192px;">
								<input type="hidden" id="editEmployeeDlg_photoid"
									class=" applyTrainPlanDlg_course_cell" /> <input type="file"
									id="editEmployeeDlg_photo" accept=".jpg,.png,.gif,.bmp"
									class="applyTrainPlanDlg_course_cell  noedit"
									onchange="showPic(this.value,'editEmployeeDlg_photo','file_path','pic-img')" />
								<input type="hidden" id="file_path"
									class=" applyTrainPlanDlg_course_cell" />
								<!--记录复制图片的路径  -->
							</div>
						</td>

					</tr>

					<tr>
						<td style="width: 75px"><span><spring:message code="auto_1661"/>:</span></td>
						<td><input type="text" maxlength="255"
							id="applyTrainPlanDlg_course_remark"
							name="applyTrainPlanDlg_course_remark" style="width: 159px;"
							class="applyTrainPlanDlg_course_cell  noedit" /></td>
						<td style="width: 75px"><span><spring:message code="0000_5"/>:</span></td>
						<td><input type="text" maxlength="255"
							id="applyTrainPlanDlg_course_goal" name="applyTrainPlanDlg_course_goal"
							style="width: 159px;" class="applyTrainPlanDlg_course_cell  noedit" /></td>

					</tr>

					<tr>
						<td style="width: 75px"><span><spring:message code="4000_02"/><span class="red1">*</span>:
						</span></td>
						<td><div class="addC" style="display: flex;align-items: baseline;">
							<input
							class=" required applyTrainPlanDlg_course_cell  editLECDlg_needcheck noedit"
							id="applyTrainPlanDlg_course_type" name="applyTrainPlanDlg_course_type"
							type="text" placeholder='<spring:message code="0000_required" />'
							readonly /> <input type='hidden'
							class="applyTrainPlanDlg_course_cell"
							id="applyTrainPlanDlg_course_typeid" />
						</div></td>

						<td style="width: 75px"><span><spring:message
									code="4000_31" />:</span></td>
						<td><input class=" applyTrainPlanDlg_course_cell  noedit editLECDlg_needcheck"
							id="applyTrainPlanDlg_course_score" name="applyTrainPlanDlg_course_score"
							style="width: 159px;" type="text" /></td>

					</tr>

					<tr>
						<td style="width: 75px"><span><spring:message code="auto_1663"/>:</span></td>
						<td><select class="    applyTrainPlanDlg_course_cell  noedit"
							id="applyTrainPlanDlg_course_isOpen"
							name="applyTrainPlanDlg_course_isOpen" style="width: 159px;">
								<option value="0" selected="selected"><spring:message code="auto_677"/></option>
								<option value="1"><spring:message code="auto_676"/></option>

						</select></td>

						<td class="applyTrainPlanDlg_course_wf" style="width: 75px"><span><spring:message code="auto_1664"/><span
								class="red1">*</span>:
						</span></td>
						<td class="applyTrainPlanDlg_course_wf"><input
							class="editLECDlg_needcheck noedit applyTrainPlanDlg_course_cell"
							type="text" id="applyTrainPlanDlg_course_wf" placeholder="<spring:message code='0000_clickselect'/>"
							readonly="readonly" name="applyTrainPlanDlg_course_wf" /> <input
							type="hidden" class="applyTrainPlanDlg_course_cell"
							id="applyTrainPlanDlg_course_wfid" /></td>


					</tr>

					<tr>
						<!-- 	<td style="width: 75px"><span><spring:message code="auto_652"/>:</span></td>
					<td><input class=" applyTrainPlanDlg_course_cell noedit"
						type="text" readonly="readonly" id="applyTrainPlanDlg_course_plan"
						placeholder="<spring:message code='0000_clickselect'/>" name="applyTrainPlanDlg_course_plan" /> <input
						class="applyTrainPlanDlg_course_cell" type="hidden"
						id="applyTrainPlanDlg_course_planid" /></td> -->

						<td style="width: 75px"><span><spring:message
									code="0000_starttime" />:</span></td>
						<td><input
							class="applyTrainPlanDlg_course_cell date-picker    noedit editLECDlg_needcheck"
							id="applyTrainPlanDlg_course_starttime_course"
							name="applyTrainPlanDlg_course_starttime_course" type="text"
							placeholder="yyyy-MM-dd HH:mm" /></td>

						<td style="width: 75px"><span><spring:message
									code="0000_endtime" />:</span></td>
						<td><input
							class="applyTrainPlanDlg_course_cell  date-picker  noedit editLECDlg_needcheck"
							id="applyTrainPlanDlg_course_endtime_course"
							name="applyTrainPlanDlg_course_endtime_course" type="text"
							placeholder="yyyy-MM-dd HH:mm" /></td>
							
						<td style="width: 90px"><span><spring:message code="z_0072"/>:</span></td>
						<td><select class=" applyTrainPlanDlg_course_cell  noedit"
							id="applyTrainPlanDlg_course_isCommon"
							name="applyTrainPlanDlg_course_isCommon" style="width: 159px;">
								<option value="0" selected="selected"><spring:message code="auto_677"/></option>
								<option value="1"><spring:message code="auto_676"/></option>

						</select></td>
					</tr>

				</table>


			</fieldset>
		</div>

		<div id="trainClassDlg" style="display: none">
			<fieldset
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
				<legend>
					<span ></span><span class="TableNo"></span>
					<span class="hasBalance"></span>
				</legend>

				<table cellspacing="5px"
					style="width: 100%; border-collapse: separate !important; border-spacing: 5px;">

					<tr>

						<td style="width: 75px"><span><spring:message code="auto_2779"/><span class="red1">*</span>:
						</span></td>
						<td ><div class="addC" style="display: flex;align-items: baseline;">
								<input type="text" id="trainClassName" name="trainClassName"
									maxlength="255" style="width: 159px;"
									class="applyTrainPlanDlg_course_cell  addC required editTrainClassDlg_needcheck"
									placeholder="<spring:message code='0000_required'/>" /> <input type='hidden'
									class="applyTrainPlanDlg_course_cell" id="trainClassNameid" />
						</div></td>

						<td style="width: 75px"><span>
								<spring:message code="4000_02" /><span class="red1">*</span>:
							</span></td>
						<td><div class="addC" style="display: flex;align-items: baseline;">
							<input class=" required applyTrainPlanDlg_course_cell  editTrainClassDlg_needcheck noedit"
								id="applyTrainPlanDlg_trainClass_type" name="applyTrainPlanDlg_trainClass_type" type="text"
								placeholder='<spring:message code="0000_required" />' readonly /> <input type='hidden'
								class="applyTrainPlanDlg_course_cell" id="applyTrainPlanDlg_trainClass_typeid" />
							</div></td>
	

	 

						<td style="width: 75px" rowspan="3"><span><spring:message code="auto_2029"/>:</span></td>
						<td rowspan="3">
							<div
								style="width: 231px; height: 130px; background-color: #dddddd; float: left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;">
								<img src="#" style="width: 231px; height: 130px; display: none;"
									id="trainClass-pic-img">
							</div>
							<div class="" style="width: 192px;">
								<input type="hidden" id="trainClass_editEmployeeDlg_photoid"
									class=" applyTrainPlanDlg_course_cell" /> <input type="file"
									id="trainClass_editEmployeeDlg_photo" accept=".jpg,.png,.gif,.bmp"
									class="applyTrainPlanDlg_course_cell  noedit"
									onchange="showPic(this.value,'trainClass_editEmployeeDlg_photo','trainClass_file_path','trainClass-pic-img')" />
								<input type="hidden" id="trainClass_file_path"
									class=" applyTrainPlanDlg_course_cell" />
								<!--记录复制图片的路径  -->
							</div>
						</td>

					</tr>

					<tr>
						<td style="width: 75px"><span><spring:message code="4000_44"/>:</span></td>
						<td><input type="text" maxlength="255"
							id="applyTrainPlanDlg_trainClass_remark"
							name="applyTrainPlanDlg_trainClass_remark" style="width: 159px;"
							class="applyTrainPlanDlg_course_cell  noedit" /></td>
						<td style="width: 75px"><span><spring:message code="0000_5"/>:</span></td>
						<td><input type="text" maxlength="255"
							id="applyTrainPlanDlg_trainClass_goal" name="applyTrainPlanDlg_trainClass_goal"
							style="width: 159px;" class="applyTrainPlanDlg_course_cell  noedit" /></td>

					</tr>

				 

					<tr>
						<td style="width: 75px"><span><spring:message code="auto_1663"/>:</span></td>
						<td><select class="    applyTrainPlanDlg_course_cell  noedit"
							id="applyTrainPlanDlg_trainClass_isOpen"
							name="applyTrainPlanDlg_trainClass_isOpen" style="width: 159px;">
								<option value="0" selected="selected"><spring:message code="auto_677"/></option>
								<option value="1"><spring:message code="auto_676"/></option>

						</select></td>

						<td class="applyTrainPlanDlg_trainClass_wf" style="width: 75px"><span><spring:message code="auto_1664"/><span
								class="red1">*</span>:
						</span></td>
						<td class="applyTrainPlanDlg_trainClass_wf"><input
							class="editTrainClassDlg_needcheck noedit applyTrainPlanDlg_course_cell"
							type="text" id="applyTrainPlanDlg_trainClass_wf" placeholder="<spring:message code='0000_clickselect'/>"
							readonly="readonly" name="applyTrainPlanDlg_trainClass_wf" /> <input
							type="hidden" class="applyTrainPlanDlg_course_cell"
							id="applyTrainPlanDlg_trainClass_wfid" /></td>


					</tr>

					<tr>
					 
						<td style="width: 75px"><span><spring:message
									code="0000_starttime" />:</span></td>
						<td><input
							class="applyTrainPlanDlg_course_cell date-picker    noedit editTrainClassDlg_needcheck"
							id="applyTrainPlanDlg_starttime_trainClass"
							name="applyTrainPlanDlg_starttime_trainClass" type="text"
							placeholder="yyyy-MM-dd HH:mm" /></td>

						<td style="width: 75px"><span><spring:message
									code="0000_endtime" />:</span></td>
						<td><input
							class="applyTrainPlanDlg_course_cell  date-picker  noedit editTrainClassDlg_needcheck"
							id="applyTrainPlanDlg_endtime_trainClass"
							name="applyTrainPlanDlg_endtime_trainClass" type="text"
							placeholder="yyyy-MM-dd HH:mm" /></td>
							
					</tr>

				</table>


			</fieldset>
		</div>

		<div>
			<fieldset
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
				<legend>
					<span id="ApplyTrainPlanActiveTable_title"></span><span
						class="TableNo"></span> <span class="hasBalance"></span>
				</legend>
				<table cellspacing="5px"
					style="width: 100%; border-collapse: separate !important; border-spacing: 5px;">
					<tr>
						<td style="width: 60px"><span><spring:message code="auto_1517"/>:</span></td>
						<td><input id="ApplyTrainPlanActive_EmployeeName" type="text"
							class="TextBoxStyle" readonly="readonly" /> <input
							id="ApplyTrainPlanActive_EmployeeNameid" type="hidden"
							class="TextBoxStyle" /></td>
						<td style="width: 70px"><span><spring:message code="auto_1521"/>:</span></td>
						<td><input id="ApplyTrainPlanActive_DepName" type="text"
							class="TextBoxStyle" readonly="readonly" /></td>
						<td style="width: 60px"><span><spring:message code="auto_1522"/>:</span></td>
						<td><input id="ApplyTrainPlanActive_InitData" type="text"
							class="TextBoxStyle" readonly="readonly" /></td>
					</tr>


					<tr>
						<td><spring:message code="auto_1518"/></td>
						<td><input id="ApplyTrainPlanActive_ApplyEmployee" name="ApplyTrainPlanActive_ApplyEmployee"
							type="text" class="TextBoxStyle" placeholder="<spring:message code='0000_clickselect'/>"
							readonly="readonly" /> <input
							id="ApplyTrainPlanActive_ApplyEmployeeid" type="text"
							class="TextBoxStyle" style="display: none" /></td>

						<td><spring:message code="z_0183"/></td>
						<td>
							<select id="ApplyTrainPlanActive_planStyle" style="width: 159px" readonly>
								<option value="0" selected="selected"><spring:message code="auto_652" /></option>
								<option value="1" ><spring:message code="z_0180" /></option>
							</select>
						</td>
					   


						<td class="ApplyTrainPlan_show"><spring:message code="auto_652"/></td>
						<td class="ApplyTrainPlan_show"><input id="ApplyTrainPlanActive_trainPlan" name="ApplyTrainPlanActive_trainPlan"  type="text"
							class="TextBoxStyle" placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" /> <input
							id="ApplyTrainPlanActive_trainPlanid" type="text"
							class="TextBoxStyle" style="display: none" /></td>

						<td class="ApplyTrainImpPlan_show" style="word-break: keep-all;" ><spring:message code="z_0180"/></td>
						<td class="ApplyTrainImpPlan_show" ><input id="ApplyTrainPlanActive_trainImpPlan" name="ApplyTrainPlanActive_trainImpPlan"  type="text"
							class="TextBoxStyle" placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" /> <input
							id="ApplyTrainPlanActive_trainImpPlanid" type="text"
							class="TextBoxStyle" style="display: none" /></td>

					</tr>



					<tr>
						<td style="width: 60px"><spring:message code="auto_1600"/></td>
						<td colspan="7"><textarea
								id="ApplyTrainPlanActive_TextBox_Reason" rows="2" cols="76"
								class="  tablecell" style="width: 95%"></textarea></td>
					</tr>


				</table>
				<p class="hightlight" style="margin-bottom: 5px"><spring:message code="auto_1665"/>:</p>
				<button type="button"
					class="btn btn-primary btn-sm btnMSG" id="ApplyTrainPlanActive_create"><spring:message code="0000_title_add"/></button>
				<table id="ApplyTrainPlanActive_listtable">
				</table>
				<div id="ApplyTrainPlanActive_listtable_nav"></div>
				<div style="display: block; height: 10px;"></div>

			</fieldset>
		</div>
		<div style="padding-top: 5px">
			<fieldset class="hislogarea" id="ApplyTrainPlanActive_hislogarea"
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">


				<button type='button' id="toggle_ApplyTrainPlanActive__hislog"
					class="btn btn-primary btn-sm"><spring:message code="auto_1601"/></button>
				<div style="width: 100%; height: 100%; display: none"
					id="assess_ApplyTrainPlanActive_content">
					<table class="hislogtable" border="0" cellspacing="0"
						cellpadding="0" width="100%"></table>
				</div>
			</fieldset>
		</div>
	</div>
</form>




<script type="text/javascript">


var ApplyTrainPlanActive_tableoper = null;

var g_add_new_course=""+getLanguage("auto_2511")+"";
var g_add_copy_course=""+getLanguage("auto_2514")+"";
var g_edit_course=""+getLanguage("auto_2515")+"";

var g_add_new_trainClass= getLanguage("z_0400");
var g_add_copy_trainClass=getLanguage("z_0401");
var g_edit_trainClass=getLanguage("z_0402");

// 清空校验
function resetValidator() {
	validateInit.resetForm();
	var errorDomArr = $(".has-error");
	errorDomArr.each(function() {
		$(this).removeClass("has-error");
	})
}

function ApplyTrainPlanActiveInit() {
	
	$.validator.addMethod(
            "QuestionnaireDlg_score_judge",
            function (value, element) {
            	 
            var score= $('#applyTrainPlanDlg_course_score').val();
        	//var regnum="^[1-9]//d*.//d*[0.d*[1-9]//d*$]";
        	var regnum="^\\d+(\\.\\d+)?$";
             return IsNull(score)? true: new RegExp(regnum).test(score);//学分为空时不做判断
            },
            "<spring:message code='4000_editQuestionnaireDlg_score_invalid'/>"
    );
  $('#applyTrainPlanDlg_course_score').rules("add",{
	  QuestionnaireDlg_score_judge:true
  });		
  
  $.validator.addMethod(
            "applyTrainPlanDlg_course_compareDate",
            function (value, element) {
            	 
            	var startDate = $('#applyTrainPlanDlg_course_starttime_course').val();
				var endDate = $('#applyTrainPlanDlg_course_endtime_course').val();
				
			 
				
				if(IsNull(startDate) || IsNull(endDate))
					{
					return true;
					}
				return new Date(Date.parse(startDate.replace("-", "/"))) <= new Date(Date
						.parse(endDate.replace("-", "/")));
            },""+getLanguage("auto_2033")+""
    );
  
  $('#applyTrainPlanDlg_course_starttime_course').rules("add",{
	  applyTrainPlanDlg_course_compareDate:true
  });		
  $('#applyTrainPlanDlg_course_endtime_course').rules("add",{
	  applyTrainPlanDlg_course_compareDate:true
  }); 


  $.validator.addMethod(
            "applyTrainPlanDlg_trainClass_compareDate",
            function (value, element) {
            	 
            	var startDate = $('#applyTrainPlanDlg_starttime_trainClass').val();
				var endDate = $('#applyTrainPlanDlg_endtime_trainClass').val();
				
			 
				
				if(IsNull(startDate) || IsNull(endDate))
					{
					return true;
					}
				return new Date(Date.parse(startDate.replace("-", "/"))) <= new Date(Date
						.parse(endDate.replace("-", "/")));
            },""+getLanguage("auto_2033")+""
    );
  
  $('#applyTrainPlanDlg_starttime_trainClass').rules("add",{
	applyTrainPlanDlg_trainClass_compareDate:true
  });		
  $('#applyTrainPlanDlg_endtime_trainClass').rules("add",{
	applyTrainPlanDlg_trainClass_compareDate:true
  });
	
	applyTrainPlanDlg_course_isOpenChange(false);//是否开放下拉框时间
	applyTrainPlanDlg_trainClass_isOpenChange(false);//是否开放下拉框时间
	
	$.contextMenu({
		trigger : 'left',
		selector : '#ApplyTrainPlanActive_create',
		build : function($trigger, e) {
			
			var itemsAry = {};
			itemsAry["_1"] = {
				name : ""+getLanguage("auto_2511")+"",
				icon : "sendemail"
			};
			itemsAry["_2"] = {
				name : ""+getLanguage("auto_2514")+"",
				icon : "sendemail"
			};
			itemsAry["_3"] = {
				name : g_add_new_trainClass,
				icon : "sendemail"
			};
			itemsAry["_4"] = {
				name : g_add_copy_trainClass,
				icon : "sendemail"
			};

			return {
				callback : function(key, options) {		 
					
					
					initDlgContent();

					if (key == "_1") {
							
		    		 $("#courseDlg").dialog("option", "title", g_add_new_course);
		    		 $("#courseDlg").dialog("open"); 
		    			    			
					}
					if (key == "_2") {
						openCourse();
					}	
					
					if (key == "_3") {
							
					$("#trainClassDlg").dialog("option", "title", g_add_new_trainClass);
					$("#trainClassDlg").dialog("open"); 
										
					}
					if (key == "_4") {
						openTrainClass();
					}	
				},
				items : itemsAry

			};
		
		}
	});
	
	 $("#editLec").click(function() {			
			openMulSelecteTeacher(function(data) { //打开多选讲师选择对话框窗口
				$("#editLecturerid").val('');
				$("#editLec").val('');	
				
				var jsonObj='';
				var teachername='';

				if(!IsNull(data)){
					var param = {
						"data" : JSON.stringify(data)
					};
					
					$.each(data, function(i,v){		
						teachername +=v.name+",";
						jsonObj  += v.id+"##";
					});	
				}								
				$("#editLecturerid").val(jsonObj);
				$("#editLec").val(teachername);
			});
	});
	//课程分类
	 $("#applyTrainPlanDlg_course_type").click(function() {
			OpenselectCommonTree(function(data) {

				$("#applyTrainPlanDlg_course_typeid").val(data["id"]);
				$("#applyTrainPlanDlg_course_type").val(data["name"]);
			}, {
				"url" : "/mainFrame/trainWeb/queryTypeTree",
				"rootid" : 2
			});
			return false;
		});

	
	//班级分类
	$("#applyTrainPlanDlg_trainClass_type").click(function() {
		OpenselectCommonTree(function(data) {

			$("#applyTrainPlanDlg_trainClass_typeid").val(data["id"]);
			$("#applyTrainPlanDlg_trainClass_type").val(data["name"]);
		}, {
			"url" : "/mainFrame/trainWeb/queryTypeTree",
			"rootid" : 1
		});
		return false;
	});
	
	 $("#applyTrainPlanDlg_course_wf").click(function(){
			
		OpenselectWorkFlowDlg(function(data){
					
			$("#applyTrainPlanDlg_course_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
			$("#applyTrainPlanDlg_course_wfid").val(data["id"]);
		},{id:'ApplyAddCourseTable'});
	});
	 
	 $('#courseDlg .date-picker').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: getDatepickerLanguageType(),
				widgetPositioning: {
					horizontal: 'auto',
					vertical: 'bottom'
				}
	});
	 
	$('#trainClassDlg .date-picker').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: getDatepickerLanguageType(),
				widgetPositioning: {
					horizontal: 'auto',
					vertical: 'bottom'
				}
	});

	$("#applyTrainPlanDlg_trainClass_wf").click(function(){
		OpenselectWorkFlowDlg(function(data){
			 			
			$("#applyTrainPlanDlg_trainClass_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
			$("#applyTrainPlanDlg_trainClass_wfid").val(data["id"]);				
	 
		},{id:'ApplyAddTrainClass'});
	});
		
		$("#courseDlg").dialog(
			{
				closeText : ""+getLanguage("0000_close")+"",
				autoOpen : false,
				width : getClientWidth() - 400,
				height : 'auto',
				modal : true,
				appendTo : "form",
				resizable : true,
				//show: 'fade',
				////hide: 'fade',
				title : ""+getLanguage("auto_2516")+"",
				buttons : [
						{
							text : "<spring:message code='0000_ok'/>",
							"class" : "btn btn-primary btn-minier",
							click : function() {
								if (!$(".editLECDlg_needcheck")
										.valid()) {
									return;
								}

								  //上传课程图像
								  	var file = document.querySelector('#editEmployeeDlg_photo');
									var formData = new FormData();
									formData.append("fromFile",file.files[0]);																	        
									formData.append("isopen",$("#applyTrainPlanDlg_course_isOpen").val());//
									formData.append("isCommon",$("#applyTrainPlanDlg_course_isCommon").val());//
									formData.append("wfid",$("#applyTrainPlanDlg_course_wfid").val());//
									formData.append("name",$("#courseCname").val());//
									formData.append("goal",$("#applyTrainPlanDlg_course_goal").val());//
									formData.append("remark",$("#applyTrainPlanDlg_course_remark").val());//
									formData.append("typeid",$("#applyTrainPlanDlg_course_typeid").val());//
									formData.append("starttime",$("#applyTrainPlanDlg_course_starttime_course").val());//
									formData.append("endtime",$("#applyTrainPlanDlg_course_endtime_course").val());//
									formData.append("score",$("#applyTrainPlanDlg_course_score").val());//
									formData.append("lecturerids",$("#editLecturerid").val());
								//	formData.append("planid",$("#applyTrainPlanDlg_course_planid").val());
									formData.append("hidden","1");//不显示课程
									formData.append("token", sGet("token"));
									
									/*
										id,objtype,name,type,typeid,isopen,wf,wfid,score,starttime,endtime,goal,remark,fileUrl						
									*/		
									var param = {
											"objtype" : "0",
											"name" : $("#courseCname").val(),
											"type" :$("#applyTrainPlanDlg_course_type").val(),
											"typeid" : $("#applyTrainPlanDlg_course_typeid").val(),
											"isopen" : $("#applyTrainPlanDlg_course_isOpen").val(),
											"isCommon" : $("#applyTrainPlanDlg_course_isCommon").val(),
											"wf" : $("#applyTrainPlanDlg_course_wf").val(),
											"wfid" :$("#applyTrainPlanDlg_course_wfid").val(),
											"score" : $("#applyTrainPlanDlg_course_score").val(),
											"starttime" : $("#applyTrainPlanDlg_course_starttime_course").val(),
											"endtime" :  $("#applyTrainPlanDlg_course_endtime_course").val(),
											"goal" : $("#applyTrainPlanDlg_course_goal").val(),
											"remark" : $("#applyTrainPlanDlg_course_remark").val(),
											"lecturer" : $("#editLec").val(),	
											"lecturerids" : $("#editLecturerid").val(),
											"isCommon" : $("#applyTrainPlanDlg_course_isCommon").val(),
										};
									
									
									var url="/mainFrame/trainWeb/addOrEditCourse";
									if ($("#courseDlg").dialog("option", "title") == g_add_new_course) {//添加课程
											
									}else if ($("#courseDlg").dialog("option", "title") == g_add_copy_course) {//复制课程
										url="/mainFrame/trainWeb/Course/copyCourse";
										formData.append("id",$("#courseCnameid").val());
 									
									}else if ($("#courseDlg").dialog("option", "title") == g_edit_course) {//编辑课程
										formData.append("id",$("#courseCnameid").val());
										param["id"]=$("#courseCnameid").val();
									}							
									var postParm={
											src:url,
											data: formData,
											callback:function(data) {
												if (data["result"] == "success") {
													
													
													
													var jsonobj=JSON.parse(data.param.replace(/\\/g,'/'));
													param["fileUrl"]=jsonobj.fileUrl;
													
													
												 	if ($("#courseDlg").dialog(
															"option", "title") == g_edit_course) {//编辑								
														//获取当前表格中选中行的ID
												 		var $jqgried = $("#ApplyTrainPlanActive_listtable");
														var selectid = $jqgried.jqGrid('getGridParam','selarrrow');
														setRowData(selectid[0], param);
														
													} else {
														param["id"]=jsonobj.courseID;
														addNewRow(jsonobj.courseID,param);
													}
													
													
													
													
													
												} else {
													OpenMsgDlg(data["param"]);
												}
											 
											},
											processData: false,                // jQuery不要去处理发送的数据
											contentType: false,                // jQuery不要去设置Content-Type请求头
											
									};
									PostRequestPlugin(postParm);										
									resetValidator()
								$(this).dialog("close");

							}
						},
						{
							text : "<spring:message code='0000_cancle'/>",
							"class" : "btn btn-default btn-minier",
							click : function() {
								resetValidator()
								$(this).dialog("close");
							}
						} ],
				close : function() {
					resetValidator()
				}
			});	


		$("#trainClassDlg").dialog(
		{
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : getClientWidth() - 400,
			height : 'auto',
			modal : true,
			appendTo : "form",
			resizable : true,
			//show: 'fade',
			////hide: 'fade',
			title : ""+getLanguage("3000_78")+"",
			buttons : [
					{
						text : "<spring:message code='0000_ok'/>",
						"class" : "btn btn-primary btn-minier",
						click : function() {
							debugger;
							if (!$(".editTrainClassDlg_needcheck").valid()) {
								return;
							}

								//上传班级图像
								var file = document.querySelector('#trainClass_editEmployeeDlg_photo');
								var formData = new FormData();
								formData.append("fromFile",file.files[0]);																	        
								formData.append("isopen",$("#applyTrainPlanDlg_trainClass_isOpen").val());//
								formData.append("wfid",$("#applyTrainPlanDlg_trainClass_wfid").val());//
								formData.append("name",$("#trainClassName").val());//
								formData.append("goal",$("#applyTrainPlanDlg_trainClass_goal").val());//
								formData.append("remark",$("#applyTrainPlanDlg_trainClass_remark").val());//
								formData.append("typeid",$("#applyTrainPlanDlg_trainClass_typeid").val());//
								formData.append("starttime",$("#applyTrainPlanDlg_starttime_trainClass").val());//
								formData.append("endtime",$("#applyTrainPlanDlg_endtime_trainClass").val());//
								formData.append("token", sGet("token"));
								formData.append("hidden","1");//班级列表中不显示班级  
								/*
									id,objtype,name,type,typeid,isopen,wf,wfid,score,starttime,endtime,goal,remark,fileUrl						
								*/
								
								var param = {
										"objtype" : "1",
										"name" : $("#trainClassName").val(),
										"type" :$("#applyTrainPlanDlg_trainClass_type").val(),
										"typeid" : $("#applyTrainPlanDlg_trainClass_typeid").val(),
										"isopen" : $("#applyTrainPlanDlg_trainClass_isOpen").val(),
										"isCommon" : "",
										"wf" : $("#applyTrainPlanDlg_trainClass_wf").val(),
										"wfid" :$("#applyTrainPlanDlg_trainClass_wfid").val(),
										"score" : "",
										"starttime" : $("#applyTrainPlanDlg_starttime_trainClass").val(),
										"endtime" :  $("#applyTrainPlanDlg_endtime_trainClass").val(),
										"goal" : $("#applyTrainPlanDlg_trainClass_goal").val(),
										"remark" : $("#applyTrainPlanDlg_trainClass_remark").val(),
										"lecturer" : "",	
										"lecturerids" : "",
									};			
								
								var url="/mainFrame/trainWeb/addOrEditTrainClass";
								if ($("#trainClassDlg").dialog("option", "title") == g_add_new_trainClass) {//添加班级
										
								}else if ($("#trainClassDlg").dialog("option", "title") == g_add_copy_trainClass) {//复制班级
									url="/mainFrame/trainWeb/trainClass/copyTrainClass";
									formData.append("id",$("#trainClassNameid").val());
 								
								}else if ($("#trainClassDlg").dialog("option", "title") == g_edit_trainClass) {//编辑班级
									formData.append("id",$("#trainClassNameid").val());
									param["id"]=$("#trainClassNameid").val();
								}	
								
								formData.append("hidden","1");//不显示课程
								var postParm={
										src:url,
										data: formData,
										callback:function(data) {
											if (data["result"] == "success") {
												
												
												
												var jsonobj=JSON.parse(data.param.replace(/\\/g,'/'));
												param["fileUrl"]=jsonobj.fileUrl;
												
												
												if ($("#trainClassDlg").dialog(
														"option", "title") == g_edit_trainClass) {//编辑								
													//获取当前表格中选中行的ID
													var $jqgried = $("#ApplyTrainPlanActive_listtable");
													var selectid = $jqgried.jqGrid('getGridParam','selarrrow');
													setRowData(selectid[0], param);
													
												} else {
													param["id"]=jsonobj.trainclassId;
													addNewRow(jsonobj.trainclassId,param);
												}
						
												
											} else {
												OpenMsgDlg(data["param"]);
											}
											
										},
										processData: false,                // jQuery不要去处理发送的数据
										contentType: false,                // jQuery不要去设置Content-Type请求头
										
								};
								PostRequestPlugin(postParm);										
							resetValidator()
							$(this).dialog("close");

						}
					},
					{
						text : "<spring:message code='0000_cancle'/>",
						"class" : "btn btn-default btn-minier",
						click : function() {
							resetValidator()
							$(this).dialog("close");
						}
					} ],
			close : function() {
				resetValidator()
			}
		});	

	
	  $("#applyTrainPlanDlg_course_isOpen").change(function(){
		  applyTrainPlanDlg_course_isOpenChange(true);
	  });

	  $("#applyTrainPlanDlg_trainClass_isOpen").change(function(){
	     applyTrainPlanDlg_trainClass_isOpenChange(true);
	  });
	
    initOperArea("ApplyTrainPlanActive_hislogarea");
	
	planTypeIsChange();

    $("#toggle_ApplyTrainPlanActive__hislog").click(function (e) {
         $("#assess_ApplyTrainPlanActive_content").toggle();
         
        if ($("#toggle_ApplyTrainPlanActive__hislog").hasClass("ui-icon-triangle-1-s")) {

            $("#toggle_ApplyTrainPlanActive__hislog").removeClass("ui-icon-triangle-1-s");
            $("#toggle_ApplyTrainPlanActive__hislog").addClass("ui-icon-triangle-1-n")
        }
        else if ($("#toggle_ApplyTrainPlanActive__hislog").hasClass("ui-icon-triangle-1-n")) {
            $("#toggle_ApplyTrainPlanActive__hislog").removeClass("ui-icon-triangle-1-n");
            $("#toggle_ApplyTrainPlanActive__hislog").addClass("ui-icon-triangle-1-s")
        }
        return false;
    });
    ApplyTrainPlanActive_tableoper = new ApplyTrainPlanActiveTableOper("ApplyTrainPlanActiveTable");
    ApplyTrainPlanActive_tableoper.TableHisLog.InitHislogTable("ApplyTrainPlanActive_hislogarea", "ApplyTrainPlanActivehislogtable");
    ApplyTrainPlanActive_tableoper.TableHisLog.resizeHislogTable("ApplyTrainPlanActive_hislogarea", "ApplyTrainPlanActivehislogtable", getClientWidth() - 130);
 
	$("#ApplyTrainPlanActive_listtable")
	.jqGrid(
			{
				 
				datatype : 'local',
				mtype : 'post',
				height : 250,
				width : getContentWidth() - 130,
				colNames : [ 'id',''+getLanguage('0000_root')+'',''+getLanguage('4000_42')+'('+getLanguage('auto_700')+')',''+getLanguage('4000_02')+'('+getLanguage('0000_required')+')','typeid',''+getLanguage('auto_1663')+'',''+getLanguage('auto_1664')+'','objwfid',''+getLanguage('auto_2517')+'('+getLanguage('z_0403')+')',''+getLanguage('auto_1659')+'('+getLanguage('z_0403')+')','lecturerids',''+getLanguage('0000_starttime')+'',''+getLanguage('0000_endtime')+'',''+getLanguage('4000_44')+'',''+getLanguage('0000_5')+'','fileUrl',getLanguage('z_0072')+'('+getLanguage('z_0403')+')',''+getLanguage('4000_07')+''],									 
				colModel : [
					{		 
						name : 'id',hidden:true,
						width : 100
					},
					{		 
						name : 'objtype',editable:false,
						formatter:'select',
					    editoptions:{value:"0:"+getLanguage("4000_30")+";1:"+getLanguage("3000_78")+""},
						width : 100
					},
					{
					name : 'name',  
					width : 100
				  },{
					name : 'type', 
					width : 100
				},{		 
					name : 'typeid',hidden:true,
					width : 100
				},{
				 	name : 'isopen', 
				 	formatter:'select',
					editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
				    width : 100
				},{
					name : 'wf',
					width : 100
				},{
					name : 'wfid',hidden:true,
					width : 100
				},{
					name : 'score',
					width : 100
				},{
					name : 'lecturer',
					width : 100
				},{
					name : 'lecturerids',hidden:true,
					width : 100
				},{
				    name : 'starttime',
					width : 100
				}, {
					name : 'endtime',
					width : 100
				},{
					name :'remark',
					width : 100
				}, {
					name :'goal',
					width : 100
				},{
					name : 'fileUrl',hidden:true,
					width : 100
				},{
				 	name : 'isCommon', 
				 	formatter:'select',
					editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
				    width : 100
				},{
					name : 'option',
					width : 100,
					 formatter : function(cellvalue,
							options, rowObject) {
					
						var Fun = rowObject.objtype === "0" ? "onclick=openCourseMsgFunc(this)" : "onclick=openTrainClassMsgFunc(this)";

						var  disabled=ApplyTrainPlanActive_tableoper.canedit ? "" :  ApplyTrainPlanActive_tableoper.isActive ?  "disabled" : "";
						
						return		'<div class="btn-group" >' 
						 + "<button  type='button' class='btn btn-primary btn-sm btnMSG'  " + Fun + " rowid= '" + options.rowId + "' "+disabled+" >"+getLanguage("auto_2086")+"</button>"							
						+"</div>";   
					}
				}],
				viewrecords : true,
				rowList: [],
		        pgbuttons: false,
		        pginput: false,
				pager : $("#ApplyTrainPlanActive_listtable_nav"),
				/* sortname: "createTime",
	            sortorder: "desc",   */
				multiselect : true,
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
				}
			});
$("#ApplyTrainPlanActive_listtable")
	.jqGrid(
			
			'navGrid',
			"#ApplyTrainPlanActive_listtable_nav",
			{ //navbar options
				edit : true,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				editfunc : function() {
					
				 	var $jqgried = $("#ApplyTrainPlanActive_listtable");
					var selectid = $jqgried.jqGrid('getGridParam',
							'selarrrow');
					if (selectid.length == 0) {
						OpenMsgDlg(getLanguage("z_0229"));
						return;
					}
										
					initDlgContent();

					var rowData = $jqgried.jqGrid('getRowData',selectid[0]);
							
					if(rowData.objtype === "0"){//打开课程对话框

						$("#courseCname").val(rowData["name"]);
						$("#courseCnameid").val(selectid[0]);
						$("#applyTrainPlanDlg_course_type").val(rowData["type"]);
						$("#applyTrainPlanDlg_course_typeid").val(rowData["typeid"]);
						$("#applyTrainPlanDlg_course_isOpen").val(rowData["isopen"]);
						$("#applyTrainPlanDlg_course_isCommon").val(rowData["isCommon"]);
						$("#applyTrainPlanDlg_course_wf").val(rowData["wf"]);
						$("#applyTrainPlanDlg_course_wfid").val(rowData["wfid"]);
						$("#applyTrainPlanDlg_course_score").val(rowData["score"]);
						$("#applyTrainPlanDlg_course_starttime_course").val(rowData["starttime"]);
						$("#applyTrainPlanDlg_course_endtime_course").val(rowData["endtime"]);
						$("#applyTrainPlanDlg_course_goal").val(rowData["goal"]);
						$("#applyTrainPlanDlg_course_remark").val(	rowData["remark"]);
						$("#editLec").val(rowData["lecturer"]);
						$("#editLecturerid").val(	rowData["lecturerids"]);
						applyTrainPlanDlg_course_isOpenChange(false);
						$("#applyTrainPlanDlg_course_isCommon").val(rowData["isCommon"]);
				
						if(!IsNull(rowData["fileUrl"])){
							$("#pic-img").attr("src",rowData["fileUrl"]);
							$("#pic-img").show();
							$("#file_path").val('');
						}else{
							$("#pic-img").hide();
							$("#file_path").val('');
						}

						$("#courseDlg").dialog("option", "title",g_edit_course);
						$("#courseDlg").dialog("open");  

					}else{//打开班级对话框

						$("#trainClassName").val(rowData["name"]);
						$("#trainClassNameid").val(selectid[0]);
						$("#applyTrainPlanDlg_trainClass_type").val(rowData["type"]);
						$("#applyTrainPlanDlg_trainClass_typeid").val(rowData["typeid"]);
						$("#applyTrainPlanDlg_trainClass_isOpen").val(rowData["isopen"]);
 						$("#applyTrainPlanDlg_trainClass_wf").val(rowData["wf"]);
						$("#applyTrainPlanDlg_trainClass_wfid").val(rowData["wfid"]);
 						$("#applyTrainPlanDlg_starttime_trainClass").val(rowData["starttime"]);
						$("#applyTrainPlanDlg_endtime_trainClass").val(rowData["endtime"]);
						$("#applyTrainPlanDlg_trainClass_goal").val(rowData["goal"]);
						$("#applyTrainPlanDlg_trainClass_remark").val(	rowData["remark"]);

						applyTrainPlanDlg_trainClass_isOpenChange(false);
 				
						if(!IsNull(rowData["fileUrl"])){
							$("#trainClass-pic-img").attr("src",rowData["fileUrl"]);
							$("#trainClass-pic-img").show();
							$("#trainClass_file_path").val('');
						}else{
							$("#trainClass-pic-img").hide();
							$("#trainClass_file_path").val('');
						}

						$("#trainClassDlg").dialog("option", "title",g_edit_trainClass);
						$("#trainClassDlg").dialog("open");  

					}
					
				},
				addfunc : function() {
					TryAddNewRow("ApplyTrainPlanActive_listtable", "id");
				},
				del : true,
				delfunc : function() {
					var $jqgried = $("#ApplyTrainPlanActive_listtable");
					var selectid = $jqgried.jqGrid('getGridParam',
								'selarrrow');
					if (selectid.length == 0) {
						    OpenMsgDlg(getLanguage("z_0229"));
							return;
						} 			
						OpenConfirmDlg(""+getLanguage("auto_1538")+"?", function() {
							
							var param = {
									"ids" : JSON.stringify(selectid)
								};
								PostRequest(
										"/mainFrame/trainWeb/forceDelete",
										function(data) {
											
											if (data["result"] == 'Failed') {
												OpenMsgDlg(data["param"]);
											}else{
												for(var i=selectid.length-1;i>=0;i--){		
													var v=selectid[i];
													//var rowData = $jqgried.jqGrid('getRowData',v);
													$jqgried.jqGrid("delRowData", v);	 
												}
											}
												
										}, param);
												
						});
				},
				delicon : 'ace-icon fa fa-trash-o red',
				refresh : false,
				refreshicon : 'ace-icon fa fa-refresh green'
			});

       setJqgridWidthAutoAttr("ApplyTrainPlanActive_listtable", "ApplyTrainPlanActive_listtable_nav");

        ApplyTrainPlanActive_tableoper.init();
      
    };
   
    var g_ApplyTrainPlanActiveInit_IsInit = false;
    function openApplyTrainPlanActiveDlgInner(option) {

        if (!g_ApplyTrainPlanActiveInit_IsInit) {
            g_ApplyTrainPlanActiveInit_IsInit = true;
            ApplyTrainPlanActiveInit();
        } 
        
        option["tabletype"] = "ApplyTrainPlanActiveTable";

		planTypeIsChange();

        ApplyTrainPlanActive_tableoper.open(option);

    }


    function ApplyTrainPlanActiveTableOper(tableoperdlgid) {
    	this.baseTaleconstruct = SimpleTableOper;

    	this.baseTaleconstruct(tableoperdlgid);
    	delete this.baseTaleconstruct;
    	this.preViewCallback = null;
    	var tableoper = this;
    	var that = this;
    	this.fieldvaludchange = function (id) {
			if(id == 'ApplyTrainPlanActive_planStyle'){
				planTypeIsChange(); 	
           }
    	}

    	this.initctrlstateinner = function (data) {
    		
    		var that = this;

    		 ApplyTrainPlanActive_tableoper.canedit = false;
    	 

    		$("#edit_ApplyTrainPlanActive_listtable").hide();
    		$("#del_ApplyTrainPlanActive_listtable").hide();
			$(".btnMSG").attr("disabled",true);
			{
    			$.each(data["canedit"], function (index, value) {
    				if ("ApplyTrainPlanActive_listtable" == value["ctrlid"]) {
    					 ApplyTrainPlanActive_tableoper.canedit = true;
    					 $("#edit_ApplyTrainPlanActive_listtable").show();
    		    		 $("#del_ApplyTrainPlanActive_listtable").show();
    		    		 $(".btnMSG").attr("disabled",false);
					 
    				}


    			});

    		}

    	}
    	
    	
    	this.getApplyEmployeeCtrlID = function () {
    		return "ApplyTrainPlanActive_ApplyEmployee";
    	}
    	//申请部门ID

    	
    	this.getApplyDepCtrlID = function () {
    		return "ApplyTrainPlanActive_ApplyDepName";
    	}



    	this.dataIsVaild = function()
    	{
    	   
    	   
    	   var $jqgrid = $("#ApplyTrainPlanActive_listtable");
    	   if(IsNull($jqgrid.attr("canedit")) ||  $jqgrid.attr("canedit") != 'true'){//不可编辑，不做判断列表是否为空
				return true;
			}
    	   
    	   
 		   var ids = $jqgrid.jqGrid('getDataIDs');   		
 		   
 		   if(ids.length  == 0){
 			  OpenMsgDlg(""+getLanguage("auto_1602")+"");
 			   return false;
 		   }
 		   return true;
    		
    	}

    	this.getInitTimeID = function () {
    		return "ApplyTrainPlanActive_InitData";
    	}

    	 

    	this.otherresize = function () {

    	}


    	this.canCloseDlg = function () {
    		 
    		return false;
    	}
    	this.gethislogparentid = function () {
    		return "ApplyTrainPlanActive_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "ApplyTrainPlanActivehislogtable";
    	}

    	this.checkotherdata = function () { 
    	}
  
    	 




    	this.getTabledata = function () {
    		
    		  var $jqgrid = $("#ApplyTrainPlanActive_listtable")

    		var rows = [];
    		
    		var ids = $jqgrid.jqGrid('getDataIDs');
						
			

			debugger;

			$.each(ids, function (index, value) {
				
			 	var rowdata = $jqgrid.jqGrid('getRowData', value);
				if(!IsNull(rowdata["id"])){
					rows.push(rowdata);	
				}
				// if(!IsNull(value)){//添加每行的id到数组中
				// 	rows.push(value);	
				// }

				 
					
			});
		
    		var data = { 
            		"ApplyEmployeeid":$("#ApplyTrainPlanActive_ApplyEmployeeid").val( ), 
            		"items":JSON.stringify(rows),
					"remark": $("#ApplyTrainPlanActive_TextBox_Reason").val() ,
					'planStyle':$("#ApplyTrainPlanActive_planStyle").val(),
					"trainPlanid":$("#ApplyTrainPlanActive_trainPlanid").val() ,
					"trainImpPlanid":$("#ApplyTrainPlanActive_trainImpPlanid").val() ,
				  	 
    			 
    		};



    		return data;
    	}

    	this.getEmployeeID = function () {

    		return "ApplyTrainPlanActive_EmployeeName";
    	}

    	this.getDepNameID = function () {

    		return "ApplyTrainPlanActive_DepName";
    	}


    	this.clearTable = function () {

			$("#ApplyTrainPlanActive_planStyle").val("0"),
    	// $("#ApplyTrainPlanActive_trainPlan").val("");
 	//	$("#ApplyTrainPlanActive_trainPlanid").val("");
    		$("#ApplyTrainPlanActive_ApplyEmployee").val(getEmployeeName());
			$("#ApplyTrainPlanActive_ApplyEmployeeid").val(getEmployeeId());

		//	$("#ApplyTrainPlanActive_TextBox_Reason").val("");
		//  $('#ApplyTrainPlanActive_listtable').jqGrid("clearGridData");
         
        
    		this.clearoperbutton();
    	 
    	}

	 

    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 100); 

    		$('#ApplyTrainPlanActive_listtable').setGridWidth(getClientWidth() - 140);

    		ApplyTrainPlanActive_tableoper.TableHisLog.resizeHislogTable("ApplyTrainPlanActivehislogarea", "ApplyTrainPlanActivehislogtable", getClientWidth() - 140);
    		 

    	}
    	this.getVaildGroupName = function () {
    		return "ApplyTrainPlanActive_needcheck";
    	}
    	//设置表单数据

    	this.getCreateEmployeeID = function () {

    		return "ApplyTrainPlanActive_EmployeeName";
    	}

    	this.getCreateEmployeeDepID = function () {
    		return "ApplyTrainPlanActive_DepName";
    	}
    	this.getEmployeeHiddenID = function () {

    		return "ApplyTrainPlanActive_EmployeeNameid";
    	}

        	this.InitTableInner=function(data){ 
        		
       
            }
            this.InitMenuState = function (data) { 
    	};
         	this.getMenuItem = function () { 

    	}
        this.MenuSelectCallback = function (selectmenuid) { 
            }
    	this.InitTable = function (data) {
    		
    		ApplyTrainPlanActive_tableoper.isActive = false;//表单是否生效状态
    		if(!IsNull(data.state) && data.state == 'OK'){
    			ApplyTrainPlanActive_tableoper.isActive = true;//表单生效
    		}
    		
    		$("#" + this.getCreateEmployeeID()).val(data["creater"]);
    		$("#" + this.getCreateEmployeeDepID()).val(data["createdep"]);
			$("#" + this.getInitTimeID()).val(data["inittimie"]);
			
			$("#ApplyTrainPlanActive_planStyle").val(data["planStyle"]),


			planTypeIsChange();

    		$("#ApplyTrainPlanActive_trainPlan").val(data["trainPlan"]);
    		$("#ApplyTrainPlanActive_trainPlanid").val(data["trainPlanid"]);
			
			$("#ApplyTrainPlanActive_trainImpPlan").val(data["trainImpPlan"]);
    		$("#ApplyTrainPlanActive_trainImpPlanid").val(data["trainImpPlanid"]);
    		 
    		$("#ApplyTrainPlanActive_TextBox_Reason").val(data["remark"]);
    		
    		$("#ApplyTrainPlanActive_ApplyEmployee").val(data["ApplyEmployee"]);
			$("#ApplyTrainPlanActive_ApplyEmployeeid").val(data["ApplyEmployeeid"]);

			var $jqgrid = $('#ApplyTrainPlanActive_listtable');
			$jqgrid.jqGrid("clearGridData");
 
            $jqgrid.jqGrid("addRowData",  "id" , eval(data["items"]));

        
    		this.InitTableInner(data);

    	 	 
    	}

    }
    
	function applyTrainPlanDlg_course_isOpenChange(autoUpdate) {
		if ($("#applyTrainPlanDlg_course_isOpen").val() == "0") {
			$("#applyTrainPlanDlg_course_wf").val("");
			$("#applyTrainPlanDlg_course_wfid").val("");

			$(".applyTrainPlanDlg_course_wf").hide();
			$("#applyTrainPlanDlg_course_wf").rules("add", {
				required : false

			})
		} else {
			$(".applyTrainPlanDlg_course_wf").show();
			$("#applyTrainPlanDlg_course_wf").rules("add", {
				required : true

			})
			if(autoUpdate == true){//true时自动填充流程
				//自动添加最新版本的课程申请单流程
				 SendRequest("/mainFrame/workflow/queryWfByType",
							function(data) { 
								 $("#applyTrainPlanDlg_course_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
								 $("#applyTrainPlanDlg_course_wfid").val(data["id"]);
								 
							}, {"type":"ApplyAddCourseTable" });
			  }
		}
	}

	function applyTrainPlanDlg_trainClass_isOpenChange(autoUpdate) {
		if ($("#applyTrainPlanDlg_trainClass_isOpen").val() == "0") {

			$("#applyTrainPlanDlg_trainClass_wf").val("");
			$("#applyTrainPlanDlg_trainClass_wfid").val("");

			$(".applyTrainPlanDlg_trainClass_wf").hide();
			$("#applyTrainPlanDlg_trainClass_wf").rules("add", {
				required : false

			})
		} else {
			$(".applyTrainPlanDlg_trainClass_wf").show();
			$("#applyTrainPlanDlg_trainClass_wf").rules("add", {
				required : true

			})
			if(autoUpdate == true){//true时自动填充流程
				//自动添加最新版本的课程申请单流程
				 SendRequest("/mainFrame/workflow/queryWfByType",
							function(data) { 
								 $("#applyTrainPlanDlg_trainClass_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
								 $("#applyTrainPlanDlg_trainClass_wfid").val(data["id"]);
								 
							}, {"type":"ApplyAddTrainClass" });
			  }
		}
	}
	
	function openCourse(){
		 openSelecteCourse(function(data){
			 
			initDlgContent();

			 
			//课程名，课程ID,课程图像，备注，简介，分类名，是否开放，流程名，学分，培训计划，开始时间，结束时间
			$("#courseCname").val(data['name']);
			$("#courseCnameid").val(data['id']);
			//$("#applyTrainPlanDlg_course_lecids").val(data['lecturerids']);
			if( !IsNull(data['fileUrl'])){
				$("#pic-img").attr("src",(data['fileUrl']));
				$("#pic-img").show();
				$("#file_path").val(data['filePath']);//复制文件路径
				
			}else{
				$("#pic-img").hide();
			}
			
			$("#applyTrainPlanDlg_course_remark").val(data['remark']);
			$("#applyTrainPlanDlg_course_goal").val(data['goal']);
			$("#applyTrainPlanDlg_course_type").val(data['type']);
			$("#applyTrainPlanDlg_course_typeid").val(data['typeid']);
			$("#applyTrainPlanDlg_course_isOpen").val(data['isopen'] );
		    applyTrainPlanDlg_course_isOpenChange(false);
		    $("#applyTrainPlanDlg_course_isCommon").val(data['isCommon'] );
			if( !IsNull(data['isopen']) && data['isopen'] == '1'){
			    $("#applyTrainPlanDlg_course_wf").val(data['wf'] );
			    $("#applyTrainPlanDlg_course_wfid").val(data['wfid'] );
			    
			}
			$("#applyTrainPlanDlg_course_score").val(data['score'] );
		/* 	$("#applyTrainPlanDlg_course_plan").val(data['planName'] );
			$("#applyTrainPlanDlg_course_planid").val(data['planId'] ); */

			$("#applyTrainPlanDlg_course_starttime_course").val(data['start'] );
			$("#applyTrainPlanDlg_course_endtime_course").val(data['end'] );
				
			$("#editLec").val(data['lecturer'] );	//讲师
			$("#editLecturerid").val(data['lecturerids'] );
			
			$("#courseDlg").dialog("option", "title", g_add_copy_course);
			$("#courseDlg").dialog("open");
			                                                   
		});
	}

	function addNewRow(rowid,parm) {
		var table = $('#ApplyTrainPlanActive_listtable');
		//var rowid = table.getGridParam("reccount");//获取行数
		table.addRowData(rowid, parm, "last");
	}

	function setRowData(rowid, parm) {
		var table = $('#ApplyTrainPlanActive_listtable');
		table.setRowData(rowid, parm);
	}
	function openCourseMsgFunc(target)
	{
		
		 if (!hasRight("2001_OTSmgr_37")  ) {
			 //是否被设为管理员
			 PostRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
               		
               		if(data["right"] != "true"){
          					 OpenMsgDlg("<spring:message code='0000_permission'/>");
          					 return false;
               		}else{
               		/* 	var row=$("#grid-table").jqGrid("getRowData",$(target).attr("rowid"));
            	        var publishState=(row.state == ""+getLanguage("auto_1670")+"" ? 1: 0);
            			sessionStorage.setItem("cPubState",publishState);
            			parent.AddItem("trainWeb/course/course.jsp?id="
            					+ $(target).attr("rowid") + "",   $(target).attr("title"),false); */
            					courseMsgDlgFunc(target);
            		
               		}
               	},{"id":$(target).attr("rowid"),"type":"forCourse"});
		 }else{
			 /* var row=$("#grid-table").jqGrid("getRowData",$(target).attr("rowid"));
 	        var publishState=(row.state == ""+getLanguage("auto_1670")+"" ? 1: 0);
 			sessionStorage.setItem("cPubState",publishState);
		    parent.AddItem("trainWeb/course/course.jsp?id="
					+ $(target).attr("rowid") + "",   $(target).attr("title"),false); */
			
					courseMsgDlgFunc(target);
				 
		}
			return false;
			
		
	 }
	
	function courseMsgDlgFunc(target){
		
		var row=$("#ApplyTrainPlanActive_listtable").jqGrid("getRowData",$(target).attr("rowid"));
		
		 //查询课程的发布状态
		PostRequest(
				"/mainFrame/trainWeb/Course/basicinfo",
				function(data) {	
					var state =data["state"];	
					if(!IsNull(state) && state == ''+getLanguage('auto_1670')+''){						 
			     		sessionStorage.setItem("cPubState",1);
					}else{
						sessionStorage.setItem("cPubState",0);
					}	
				},{"id":$(target).attr("rowid")});
		
		
		openCourseMgrDlg({"id":$(target).attr("rowid")},	function() {
			 
			////根据ID查询一行的数据data构建一行的数据
				var param="";
				PostRequest(
						"/mainFrame/trainWeb/Course/basicinfo",
						function(data) {
							
							var param = {
									"objtype" : "0",
									"name" : data["name"],
									"type" :data["type"],
									"typeid" : data["typeid"],
									"isopen" : data["isOpen"],
									"wf" : data["wf"],
									"wfid" : data["wfid"],
									"score" : data["score"],
									"starttime" : data["starttime"],
									"endtime" :  data["endtime"],
									"goal" : data["goal"],
									"remark" :data["remark"],
									"lecturer" :data["lecturerNames"],	
									"lecturerids" : data["lecturerIds"],
									"fileUrl": data["fileUrl"],
									"id":$(target).attr("rowid")
								};								
							setRowData($(target).attr("rowid"), param);
						},  {
							"id" : $(target).attr("rowid") });	
	});
	}


	function openTrainClassMsgFunc(target)
	{

		 if (!hasRight("2001_OTSmgr_42")  ) {
			 //是否被设为管理员
			 PostRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
               		
               		if(data["right"] != "true"){
          					 OpenMsgDlg("<spring:message code='0000_permission'/>");
          					 return false;
               		}else{
            			   trainClassMsgDlgFunc(target);
            		
               		}
               	},{"id":$(target).attr("rowid"),"type":"forClass"});
		 }else{
		 
			
			trainClassMsgDlgFunc(target);
				 
		}
		return false;	
		
	 }

	 function trainClassMsgDlgFunc(target){
		
		var row=$("#ApplyTrainPlanActive_listtable").jqGrid("getRowData",$(target).attr("rowid"));
		
		 //查询课程的发布状态
		PostRequest(
				"/mainFrame/trainWeb/trainClass/basicinfo",
				function(data) {	
					var state =data["state"];	
					if(!IsNull(state) && state == getLanguage('auto_1670')){						 
			     		sessionStorage.setItem("classPubState",1);
					}else{
						sessionStorage.setItem("classPubState",0);
					}	
				},{"id":$(target).attr("rowid")});
		
				var params={"id":$(target).attr("rowid")};
				openTrainClassMgrDlg(params,	function() {
					
					////根据ID查询一行的数据data构建一行的数据
						var param="";
						PostRequest(
								"/mainFrame/trainWeb/trainClass/basicinfo",
								function(data) {
									
									var param = {
											"objtype" : "1",
											"name" : data["name"],
											"type" :data["type"],
											"typeid" : data["typeid"],
											"isopen" : data["isOpen"] == "true" ? "1": "0",
											"wf" : data["wf"],
											"wfid" : data["wfid"],
											"score" : "",
											"starttime" : data["starttime"],
											"endtime" :  data["endtime"],
											"goal" : data["goal"],
											"remark" :data["remark"],
											"lecturer" :"",	
											"lecturerids" : "",
											"fileUrl": data["fileUrl"],
											"id":$(target).attr("rowid")
										};
																
									setRowData($(target).attr("rowid"), param);
								},  {
									"id" : $(target).attr("rowid") });	
				});
	}


	function openTrainClass(){
		openSelecteTrainClass(function(rowData){
			 
			 initDlgContent();

			 

			$("#trainClassName").val(rowData["name"]);
			$("#trainClassNameid").val(rowData["id"]);
			$("#applyTrainPlanDlg_trainClass_type").val(rowData["type"]);
			$("#applyTrainPlanDlg_trainClass_typeid").val(rowData["typeid"]);
			$("#applyTrainPlanDlg_trainClass_isOpen").val(rowData["isopen"]);
			$("#applyTrainPlanDlg_trainClass_wf").val(rowData["wf"]);
			$("#applyTrainPlanDlg_trainClass_wfid").val(rowData["wfid"]);
			$("#applyTrainPlanDlg_starttime_trainClass").val(rowData["start"]);
			$("#applyTrainPlanDlg_endtime_trainClass").val(rowData["end"]);
			$("#applyTrainPlanDlg_trainClass_goal").val(rowData["goal"]);
			$("#applyTrainPlanDlg_trainClass_remark").val(	rowData["remark"]);

			applyTrainPlanDlg_trainClass_isOpenChange(false);
	
			if(!IsNull(rowData["fileUrl"])){
				$("#trainClass-pic-img").attr("src",rowData["fileUrl"]);
				$("#trainClass-pic-img").show();
				$("#trainClass_file_path").val('');
			}else{
				$("#trainClass-pic-img").hide();
				$("#trainClass_file_path").val('');
			}

			$("#trainClassDlg").dialog("option", "title",g_add_copy_trainClass);
			$("#trainClassDlg").dialog("open");	
                
		});
	}




	//计划类型类型改变
	function planTypeIsChange() {

		$("#ApplyTrainPlanActive_trainPlan").val("");
		$("#ApplyTrainPlanActive_trainPlanid").val("");
		$("#ApplyTrainPlanActive_trainImpPlan").val("");
		$("#ApplyTrainPlanActive_trainImpPlanid").val("");

		if ($("#ApplyTrainPlanActive_planStyle").val() == "1") {
			$(".ApplyTrainImpPlan_show").show();
			$(".ApplyTrainPlan_show").hide();
		} else {
			$(".ApplyTrainImpPlan_show").hide();
			$(".ApplyTrainPlan_show").show();
		}
	}

	function initDlgContent(){
		$(".applyTrainPlanDlg_course_cell").val("");
		$("#applyTrainPlanDlg_course_isOpen").val("0");
		applyTrainPlanDlg_course_isOpenChange(false);
		$("#applyTrainPlanDlg_course_isCommon").val("0");
		$("#pic-img").hide();

		$("#applyTrainPlanDlg_trainClass_isOpen").val("0");
		applyTrainPlanDlg_trainClass_isOpenChange(false);
		$("#trainClass-pic-img").hide();
	}

</script>
