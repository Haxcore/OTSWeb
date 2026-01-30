<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	#editQuestionnaireDlg_starttime-error, #editQuestionnaireDlg_endtime-error, #editQuestionnaireDlg_type-error{
		position: absolute;
	    left: 0px;
	    z-index: 2;
	    bottom: -16px;
	    width: 100%;
	}
	.linktext{
		color: #337ab7;
		cursor: pointer;
	}
	.linktext:hover{
		text-decoration: underline;
	}
</style>
</head>
<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div class="container-fluid  form-horizontal "  id="filter" style="margin-top: 5px; display:none">
			<div class="row-fluid form-group">
				<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">  <spring:message code="auto_2467"/>
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>

				<div class="col-md-3">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right"> <spring:message
								code="4000_06" />
						</label>
						<div class="col-md-8">

							<select id="filter_state" style="width: 100%">

								<option value="-1"><spring:message code="4000_08" /></option>
								<option value="1"><spring:message code="4000_09" /></option>
								<option value="0"><spring:message code="4000_10" /></option>

							</select>
						</div>
					</div>
				</div>
				<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="auto_652"/> </label>
						<div class="col-md-8">
							<input class="form-control  filter_cell" type="text"
								readonly="readonly" id="filter_plan" placeholder="<spring:message code='0000_clickselect'/>"
								name="filter_plan" /> <input class="filter_cell" type="hidden"
								id="filter_planId" />
						</div>
					</div>
				</div>
	<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_02"/>
						</label>
						<div class="col-md-8">
							<input class="form-control filter_cell  filter_course_cell "
								id="filter_type" name="editQuestionnaireDlg_type"
								type="text"   />
						<!-- 	<input type='hidden' id="filter_typeid"  class="filter_course_cell" />  -->
						</div>
					</div>
				</div>
				</div>
				<div class="row-fluid form-group">
				<div class="col-md-3">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_2165"/>
						</label>
						<div class="col-md-8">

							<select id="filter_closestate" style="width: 100%">

								<option value="-1"><spring:message code="4000_08" /></option>
								<option value="1"><spring:message code="auto_676"/></option>
								<option value="0"><spring:message code="auto_677"/></option>

							</select>
						</div>
					</div>
				</div>	<div class="col-md-3">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_2166"/>
						</label>
						<div class="col-md-8">

							<select id="filter_openstate" style="width: 100%">

								<option value="-1"><spring:message code="4000_08" /></option>
								<option value="1"><spring:message code="auto_676"/></option>
								<option value="0"><spring:message code="auto_677"/></option>

							</select>
						</div>
					</div>
				</div>
					<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code='3000_78'/><spring:message code='auto_638'/>
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_code" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
				
				<div class="col-md-3">
					<div class="btn-group pull-right">
						<button  type='button' class="btn btn-primary "  type='button'  id="query">
							<spring:message code="0000_query" />
						</button>
						<button  type='button' class="btn btn-default "  type='button'  id="clear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
		</div>
	 
		<div class="btn-group" id="operarea" style="margin-left: 10px">

			<button  type='button'  class="btn btn-primary btn-sm" id="create">
				<spring:message code="4000_11" />
			</button>
			<button  type='button'  class="btn btn-primary btn-sm" id="openTrain">
				<spring:message code="auto_2167"/>
			</button>
				<button  type='button'  class="btn btn-primary btn-sm" id="closeTrain">
				<spring:message code="auto_2168"/>
			</button>

		</div>

		<table id="grid-table"></table>
		<div id="grid-pager"></div>
		<div id="editQuestionnaireDlg"
			title="<spring:message code="4000_00" />" style="display: none">
			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
				<tr>

					<td><spring:message code="auto_2467"/></td>
					<td class="form-group"><input type="text"
						id="editQuestionnaireDlg_name" name="editQuestionnaireDlg_name"
						style="width: 100%"
						class="editQuestionnaireDlg_cell  required editQuestionnaireDlg_needchck required"
						placeholder='<spring:message code="0000_required"/>' />
						<input type='hidden' id="editQuestionnaireDlg_id" class="editQuestionnaireDlg_cell" />
					</td>
				</tr>
				
				<tr>

					<td><spring:message code="auto_2029"/></td>
					<td class="form-group">
						<div style="width: 231px;height: 130px;background-color: #dddddd;float:left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;" ><img src="#" style="width: 231px;height: 130px; display: none;" id="pic-img"></div>
						<div class="form-group" style="float:left; margin-top:52.5px;margin-left:5px;width: 192px;position: relative">
							<div>
								<button class="file-place-btn"><spring:message code="auto_1531"/></button>
								<div id="file-place-name-baseInfo"  class="tomit" style="padding-left: 5px:"></div>
							</div>
							<input type="file" id="editEmployeeDlg_photo"  accept=".jpg,.png,.gif,.bmp" class="editQuestionnaireDlg_cell editEmployeeDlg_cell file-select-input"  />
							<input type="hidden" id="file_path" class=" editQuestionnaireDlg_cell" />
						</div>
					</td>
				</tr>
				<tr>

					<td><spring:message code="4000_44"/></td>
					<td class="form-group"><input type="text"
						id="editQuestionnaireDlg_remark"
						name="editQuestionnaireDlg_remark" style="width: 100%"
						class="editQuestionnaireDlg_cell editQuestionnaireDlg_needchck " /></td>
				</tr>

				<tr>

					<td><spring:message code="0000_5"/></td>
					<td class="form-group"><input type="text"
						id="editQuestionnaireDlg_goal" name="editQuestionnaireDlg_goal"
						style="width: 100%" class="editQuestionnaireDlg_cell editQuestionnaireDlg_needchck " /></td>
				</tr>


				<tr>
					<td><spring:message code="4000_02" /></td>

					<td class="form-group">


						<div class=" input-group" style="margin-bottom: 10px" id="editQuestionnaireDlg_typeInput">
							<input
								class="form-control required editQuestionnaireDlg_cell required editQuestionnaireDlg_needchck"
								id="editQuestionnaireDlg_type" name="editQuestionnaireDlg_type"
								type="text"
								placeholder='<spring:message code="0000_required" />' readonly />
							<input type='hidden' id="editQuestionnaireDlg_typeid" /> <span
								class="input-group-addon"> <i
								class="fa fa-binoculars bigger-110"></i>
							</span>
						</div>



					</td>
				</tr>
				<tr>
					<td><spring:message code="auto_1663"/></td>

					<td class="form-group"><select
						class="    editQuestionnaireDlg_cell  "
						id="editQuestionnaireDlg_isOpen"
						name="editQuestionnaireDlg_isOpen" style="width: 100%">
							<option value="1" selected="selected"><spring:message code="auto_676"/></option>
							<option value="0"><spring:message code="auto_677"/></option>
					</select></td>
				</tr>
				<tr class="editQuestionnaireDlg_wf">
					<td><spring:message code="auto_1664"/></td>

					<td class="form-group">
					
					<input class="form-control editQuestionnaireDlg_needchck editQuestionnaireDlg_cell" type="text" readonly="readonly"
						id="editQuestionnaireDlg_wf" placeholder="<spring:message code='0000_clickselect'/>" name="editQuestionnaireDlg_wf"/> <input class="editQuestionnaireDlg_cell"
						type="hidden" id="editQuestionnaireDlg_wfid" /></td>
				</tr>
				<tr>
					<td><spring:message code="auto_652"/></td>

					<td class="form-group">
						<div class="input-group">
							<input class="form-control editQuestionnaireDlg_cell" type="text" readonly="readonly"
							id="editQuestionnaireDlg_plan" placeholder="<spring:message code='0000_clickselect'/>" name="editQuestionnaireDlg_plan" />
							<input class="editQuestionnaireDlg_cell"
								type="hidden"  id="editQuestionnaireDlg_planId" />
							<span id="clearPlanId" class="input-group-addon editQuestionnaireDlg_cell"> 
								<i class="glyphicon glyphicon-trash" style="vertical-align: middle;"></i>
							</span>
						</div>
					</td>
				</tr>
			 


				<tr>
					<td><spring:message code="0000_starttime" /></td>
					<td class="form-group">


						<div class="input-group">
							<input
								class="editQuestionnaireDlg_cell form-control date-picker editQuestionnaireDlg_needchck"
								id="editQuestionnaireDlg_starttime"
								name="editQuestionnaireDlg_starttime" type="text"
								placeholder="yyyy-MM-dd HH:mm" data-date-format="YYYY-MM-DD HH:mm" /> 
								<span
								id="editQuestionnaireDlg_starttimeIcon"
								class="input-group-addon"> <i
								class="fa fa-calendar bigger-110"></i>
							</span>
						</div>


					</td>
				</tr>
				<tr>
					<td><spring:message code="0000_endtime" /></td>
					<td class="form-group">


						<div class="input-group">
							<input
								class="editQuestionnaireDlg_cell form-control date-picker editQuestionnaireDlg_needchck"
								id="editQuestionnaireDlg_endtime"
								name="editQuestionnaireDlg_endtime" type="text"
								placeholder="yyyy-MM-dd HH:mm" data-date-format="YYYY-MM-DD HH:mm" /> <span
								id="editQuestionnaireDlg_endtimeIcon"
								class="input-group-addon"> <i
								class="fa fa-calendar bigger-110"></i>
							</span>
						</div>

					</td>
				</tr>
			</table>
			<div id="copyClassMember" style="display:none">
				<label class="pull-right inline">
							<small class="muted smaller-90"><spring:message code="auto_2171"/>:</small>
	
							<input id="readCheck" type="checkbox" class="ace ace-switch ace-switch-5">
							
							<span class="lbl middle"></span>
				</label>
			</div>
		</div>
	</form>
	<script type="text/javascript">
	
	function openOrCloseTrainInner(param)
	{

		var msg = "";
		
		if(param == 1)
			{
			msg = ""+getLanguage("auto_2173")+"?";
			}
		else
			{
			msg="<div>"+getLanguage("auto_2174")+"?"+				
					"<div style='display: flex;flex-direction: column;padding-top: 5px;border-top: 1px solid #ddd;margin-top: 10px;'>"+
						"<div class='inputLabel' style='height: 30px;line-height: 30px;'>"+
							getLanguage('x_0643') + ":"+
						"</div>"+
						"<div class='inputCont'>"+
							"<select id='class_canReview'>"+
								"<option value='-1' selected='selected'>" + getLanguage('z_0835') + "</option>"+
								"<option value='0'>" + getLanguage('x_0644') + "</option>"+
								"<option value='1'>" + getLanguage('x_0645') + "</option>"+
							"</select>"+
						"</div>"+
					"</div></div>";

			}
		OpenConfirmDlg(
				msg,
				function(param) {

					var $jqgried = $("#grid-table");
					var selectid = $jqgried.jqGrid(
							'getGridParam',
							'selarrrow');
					if (selectid.length == 0) {
						OpenMsgDlg( getLanguage("auto_1288")  );
						return;
					}
					 

					PostRequest("/mainFrame/trainWeb/OpenOrClose",
							function(data) {
								
		            				if (data["result"] == "success") { 
		            					$("#grid-table").jqGrid('setGridParam', {
		            						datatype : 'json'
		            					}).trigger('reloadGrid');
		    						} else {
		    							OpenBigMsgDlg(data["param"]);
		    						}

							}, {"ids": JSON.stringify(selectid)  , "state":param ,"canReview": $("#confirmDlgcontent #class_canReview").val()});
				},param);
		
	}
	
	function openOrCloseTrain(param){
		var ids = $("#grid-table").jqGrid('getGridParam', 'selarrrow'); 
		if(ids.length == 0){
			OpenMsgDlg(""+getLanguage("auto_2175")+"");
			return ;
		}

		if ( ( param == 0 &&  !hasRight("Class_closed") ) || ( param == 1 && !hasRight("Class_open") )  ) {			 
			 //是否被设为管理员
		 var error = "";
		 $.each(ids, function(i, id){
			 SendRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
					if(data["right"] != "true"){
						error +=  "<p>"+ $("#grid-table").jqGrid('getRowData', id)["name"]+"</p>"; 
					}
				 
			 },{"id":id ,"type":"forClass"}); 
		 });
		 
		 if(error != "")
		 {
		 OpenMsgDlg("<p>"+getLanguage("auto_2176")+":</p>" + error);
		 return;
		 }
	 else
		 {
		 openOrCloseTrainInner(param);
		 }
		 
		 
		 
		 
	 
		 }else{
			 
			 openOrCloseTrainInner(param);
		 }
	}
		function openQuestionnarie(target) {
			 if (!hasRight("2001_OTSmgr_42")  ) {
				 //如果为创建人或者拥有管理员权限则可以设置管理员
				 PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
	            		
	            		if(data["right"] != "true"){
	       					 OpenMsgDlg("<spring:message code='0000_permission'/>");
	       					 return false;
	            		}else{
	            			//打开权限设置页面
	            			var row=$("#grid-table").jqGrid("getRowData",$(target).attr("rowid"));

	        				parent.AddItem("trainWeb/TrainClass/TrainClass.jsp?id="
	        						+ $(target).attr("rowid") + "",  row.name ,false );
	        				return false;
	            		}
	            	},{"id":$(target).attr("rowid"),"type":"forClass"});
			 }else{
				 var row=$("#grid-table").jqGrid("getRowData",$(target).attr("rowid"));

				parent.AddItem("trainWeb/TrainClass/TrainClass.jsp?id="
						+ $(target).attr("rowid") + "", row.name ,false );
				return false;
			 }

		}
		
		function openQuestionnarieViewFunc(target)
		{
		
			openQuestionnarieView({"id": $(target).attr("rowid")  });
			return false;
		}
		
		function	publishOrStop(target)
		{
				
			 if (!hasRight("2001_OTSmgr_42")  ) {
				 PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
	            		
	            		if(data["right"] != "true"){
	       					 OpenMsgDlg("<spring:message code='0000_permission'/>");
	       					 return false;
	            		}else{
	            			PostRequest("/mainFrame/trainWeb/trainClass/publishOrStop",function(data) {

	            				if (data["result"] == "success") {
									if(data["param"]=="publish"){
										target.textContent=""+getLanguage("auto_2100")+"";
										//修改列表值
										 $("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
										 $("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"statecode","1");
									}else{
										target.textContent=""+getLanguage("z_0054")+""
										$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
										$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"statecode","0");
									}
									
								} else {
									OpenMsgDlg(data["param"]);
								}
								
								 
							}, {"id": $(target).attr("rowid")  });
							return false;
	            		}
	            	},{"id":$(target).attr("rowid"),"type":"forClass"});
			 }else{
					PostRequest("/mainFrame/trainWeb/trainClass/publishOrStop",function(data) {

								if (data["result"] == "success") {
									if(data["param"]=="publish"){
										// target.textContent=""+getLanguage("auto_2100")+"";
										//修改列表值
										 $("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
										 $("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"statecode","1");
										 $("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"statecode","1").trigger('reloadGrid');
									}else{
										// target.textContent=""+getLanguage("z_0054")+""
										$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
										$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"statecode","0");
										$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"statecode","0").trigger('reloadGrid');
										
									}
									
								} else {
									OpenMsgDlg(data["param"]);
								}
								
								 
							}, {"id": $(target).attr("rowid")  });
					return false;
			 }

		}
		
		function editQuestionnaireDlg_isOpenChange(autoUpdate)
		{
			if($("#editQuestionnaireDlg_isOpen").val() == "0")
				{
				$(".editQuestionnaireDlg_wf").hide();

				$("#editQuestionnaireDlg_wf").rules("add",{
					required:false
					
				})
				}
			else
				{
				$(".editQuestionnaireDlg_wf").show();
				
				$("#editQuestionnaireDlg_wf").rules("add",{
					required:true
					
				})
				if(autoUpdate == true){//true时自动填充流程
					//自动添加最新版本的课程申请单流程
					 SendRequest("/mainFrame/workflow/queryWfByType",
								function(data) { 
									 $("#editQuestionnaireDlg_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
									 $("#editQuestionnaireDlg_wfid").val(data["id"]);
									 
								}, {"type":"ApplyAddTrainClass" });
				}
				
				}
		}
		
		$(function() {
			$("#openTrain").click(function( ){openOrCloseTrain(1);});
			$("#closeTrain").click(function( ){openOrCloseTrain(0);});
			editQuestionnaireDlg_isOpenChange(false);

			$("#editQuestionnaireDlg_isOpen").change(function(){
				editQuestionnaireDlg_isOpenChange(true);
			});
			
			$("#editQuestionnaireDlg_wf").click(function(){
				
				OpenselectWorkFlowDlg(function(data){
					$("#editQuestionnaireDlg_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
					$("#editQuestionnaireDlg_wfid").val(data["id"]);
						
				},{id:'ApplyAddTrainClass'});
			});
			
					
					
					
			$("#editQuestionnaireDlg_typeInput").click(function(e) {
				var nodeId = e.target.id || '';
				if(nodeId && nodeId === "editQuestionnaireDlg_type-error"){
					return false;
				}
				OpenselectCommonTree(function(data) {

					$("#editQuestionnaireDlg_typeid").val(data["id"]);
					$("#editQuestionnaireDlg_type").val(data["name"]);
				}, {
					"url" : "/mainFrame/trainWeb/queryTypeTree",
					"rootid" : 1
				});
				return false;
			});
			
			$("#editQuestionnaireDlg_plan").click(function(){
				OpenselecteTrainPaln(function(data){
						 $("#editQuestionnaireDlg_plan").val(data["name"]);
						 $("#editQuestionnaireDlg_planId").val(data["id"]);
 
			});
			});
			
			$("#filter_plan").click(function(){
				OpenselecteTrainPaln(function(data){
						 $("#filter_plan").val(data["name"]);
						 $("#filter_planId").val(data["id"]);
 
			});
			});
			
			$("#clearPlanId").click(function(e) {
				e.stopPropagation()
				$("#editQuestionnaireDlg_planId").val('');
				$("#editQuestionnaireDlg_plan").val('');
			});

			$('#editQuestionnaireDlg_starttime').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: getDatepickerLanguageType()
			});

			$('#editQuestionnaireDlg_endtime').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: getDatepickerLanguageType()
			});
			$("#editQuestionnaireDlg_starttimeIcon").click(function() {
				$('#editQuestionnaireDlg_starttime').trigger("focus");
			})
			$("#editQuestionnaireDlg_endtimeIcon").click(function(){
				$('#editQuestionnaireDlg_endtime').trigger("focus");
			})
			
			$("#create").click(function() {
			 
				 if (!hasRight("2001_OTSmgr_41")   ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				$(".editQuestionnaireDlg_cell").val("");
				$("#editQuestionnaireDlg_isOpen").val("0");
				editQuestionnaireDlg_isOpenChange(true);
				$("#editQuestionnaireDlg").dialog("option", "title", g_add);
				$("#pic-img").hide();
				$("#copyClassMember").hide();
				$("#file-place-name-baseInfo").text("")
				resetValidator();

				$("#copyClassMember").hide();
				$("#readCheck").prop("checked",false);
				$("#editQuestionnaireDlg").dialog("open");
				return false;
			});

			$("#query").click(function() {
				reloadjqgrid();
				 
			});
			// 图片上传
			$("#editEmployeeDlg_photo").change(function() {
				if(this.files && this.files.length > 0){
	        		$("#file-place-name-baseInfo").text(this.files[0].name)
	        	}
				showPic(this.value,'editEmployeeDlg_photo','file_path','pic-img')
			})
			$("#clear").click(function() {
				$(".filter_cell").val("");
				
				$("#filter_state").val("-1");
				$("#filter_closestate").val("-1");
				$("#filter_openstate").val("-1");
				
				return false;
			}); 
		 	  
			  $.validator.addMethod(
			            "editQuestionnaireDlg_compareDate",
			            function (value, element) {
			            	 
			            	var startDate = $('#editQuestionnaireDlg_starttime').val();
							var endDate = $('#editQuestionnaireDlg_endtime').val();
							
						 
							
							if(IsNull(startDate) || IsNull(endDate))
								{
								return true;
								}
							return new Date(Date.parse(startDate.replace("-", "/"))) <= new Date(Date
									.parse(endDate.replace("-", "/")));
			            },""+getLanguage("auto_2033")+""
			    );
			  
				checkTextLen(50)//校验输入长度为50
				$('#editQuestionnaireDlg_goal').rules("add", {
					checklength: true
				});
				$('#editQuestionnaireDlg_remark').rules("add", {
					checklength: true
				});

			  $('#editQuestionnaireDlg_starttime').rules("add",{
				  editQuestionnaireDlg_compareDate:true
			  });		
			  $('#editQuestionnaireDlg_endtime').rules("add",{
				  editQuestionnaireDlg_compareDate:true
			  });
			
			$("#editQuestionnaireDlg")
					.dialog(
							{
								closeText : ""+getLanguage("0000_close")+"",
								autoOpen : false,
								width : 600,
								height: getClientHeight() - 10,
								modal : true,
								appendTo : "form",
								resizable : true,
								//show: 'fade',
								////hide: 'fade',
								title : "",
								buttons : [
										{
											text : "<spring:message code='0000_ok'/>",
											"class" : "btn btn-primary btn-minier",
											click : function() {

												if (!$(
														".editQuestionnaireDlg_needchck")
														.valid()) {
													console.log("editQuestionnaireDlg_needchck");
													return;
												}								
												
												var file = document.querySelector('#editEmployeeDlg_photo');
												var formData = new FormData();
										        formData.append("fromFile",file.files[0]);
										        formData.append("token", sGet("token"));						        
										        formData.append( "isopen",$("#editQuestionnaireDlg_isOpen").val());
										        formData.append("wfid",$("#editQuestionnaireDlg_wfid").val());
										        formData.append("name",$("#editQuestionnaireDlg_name").val());
											    formData.append("goal",$("#editQuestionnaireDlg_goal").val());
												formData.append("remark",$("#editQuestionnaireDlg_remark").val());
												formData.append("typeid",$("#editQuestionnaireDlg_typeid").val());
												formData.append("planid",$("#editQuestionnaireDlg_planId").val());
											    formData.append("starttime",$("#editQuestionnaireDlg_starttime").val());
												formData.append("endtime",$("#editQuestionnaireDlg_endtime").val());
												

												var editType=$("#editQuestionnaireDlg").dialog("option","title");
												var url="/mainFrame/trainWeb/addOrEditTrainClass";

												if ( editType == g_edit) {
 													formData.append("id", $("#grid-table").jqGrid('getGridParam','selrow'));
												}else if(editType == g_copy){
									
 													formData.append("id",$("#editQuestionnaireDlg_id").val());
													if(document.getElementById("readCheck").checked){
 														formData.append("copyMember","checked");
													}
													url="/mainFrame/trainWeb/trainClass/copyTrainClass";
												}

												var postParm={
														src:url,
														data:formData,
														callback:function(data) {
															if (data["result"] == "success") {
																reloadjqgrid();
																$("#editQuestionnaireDlg").dialog("close");
															} else {
																OpenMsgDlg(data["param"]);
															}
															return;
												
														},
														processData: false,                // jQuery不要去处理发送的数据
														contentType: false,                // jQuery不要去设置Content-Type请求头
														
												};
												PostRequestPlugin(postParm);								
											}
										},
										{
											text : "<spring:message code='0000_cancle'/>",
											"class" : "btn btn-default btn-minier",
											click : function() {
												$(this).dialog("close");
											}
										} ],
								close : function() {
								}
							});
			
			initClassTable()
			$("#grid-table") .jqGrid( 'navGrid', "#grid-pager",
				{ //navbar options
					edit : false,
					editicon : 'ace-icon fa fa-pencil blue',
					add : false,
					addicon : 'ace-icon fa fa-plus-circle purple',
					search : false,

					addfunc : function() {
						$(".editQuestionnaireDlg_cell").val("");
						$("#editQuestionnaireDlg").dialog("option",
								"title", g_add);
						$("#file-place-name-baseInfo").text("");
						resetValidator();
						$("#editQuestionnaireDlg").dialog("open");
					},
					del :hasRight("2001_OTSmgr_43")  ,
					delfunc : function() {
						var $jqgried = $("#grid-table");
						var selectid = $jqgried.jqGrid(
								'getGridParam',
								'selarrrow');
						if (selectid.length == 0) {
							
							OpenMsgDlg( getLanguage("auto_2671")  );
							return;
						}
						OpenConfirmDlg(
								""+getLanguage("auto_1994")+"",
								function() {

									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam',
											'selarrrow');
									if (selectid.length == 0) {
										
										OpenMsgDlg( getLanguage("auto_2671")  );
										return;
									}
									//判断是否存在发布课程
									

									var param = {
										"ids" : JSON
												.stringify(selectid)
									};
									PostRequest(
											"/mainFrame/trainWeb/forceDelete",
											function(data) {
												if (data["result"] == 'Failed') {
													OpenMsgDlg(data["param"]);
												}
												reloadjqgrid();
											}, param);
								});
					},
					delicon : 'ace-icon fa fa-trash-o red',
					refresh : true,
					refreshicon : 'ace-icon fa fa-refresh green'
				});
			$("#grid-table").jqGrid('navButtonAdd','#grid-pager',{
				caption: getLanguage('x_0408'),
				title: getLanguage('x_0408'),
				onClickButton : function (){
					let allcol= [
							{ label: getLanguage('auto_638'),key:'code',disabled:true  },
							{ label: getLanguage('auto_2467'),key:'name',disabled:true  },
							{ label: getLanguage('4000_02'),key:'type' },
							{ label: getLanguage('auto_2082'),key:'isopentext' },
							{ label: getLanguage('auto_1664'),key:'wf' },
							{ label: getLanguage('4000_04'),key:'creater' },
							{ label: getLanguage('4000_05'),key:'creatertime' },
							{ label: getLanguage('4000_06'),key:'state',disabled:true  },
							{ label: getLanguage('auto_2083'),key:'isClose' },
							{ label: getLanguage('3000_181'),key:'trainPlanActiveId' },
							{ label: getLanguage('4000_44'),key:'remark' },
							{ label: getLanguage('0000_5'),key:'goal' },
							{ label: getLanguage('auto_652'),key:'planName' },
						]
						
					OpenselecteTableColumn(function (params) {

						if(params.length<=0) return
						
						let hideCol=[]
						allcol.filter(itemA => {
							if(params.every(itemB => itemB !== itemA.key)){
								hideCol.push(itemA.key)
							}
						})
						localStorage.setItem('classTableHideColumn',hideCol)
						localStorage.setItem('classTableShowColumn',params)
						initClassTable()
						
					},allcol,'classMgr')
					
				}
			});

			$("#filter").show();
			resizeGirdHeight("grid-table");

			reloadjqgrid();			
		});


		function initClassTable(params) {
			$("#grid-table")
					.cacheGrid(
							{
								url : '/mainFrame/trainWeb/queryTrainClass',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								shrinkToFit: false,
								postData : {
									"querycolumn" : JSON.stringify([ 'id','code',
											'name', 'type',   'isopen','isopentext','wf',
											'creater', 'creatertime', 'state',  'isClose',"trainPlanActiveId",'remark','goal','filePath','fileUrl',"planName","planId",
											'oper','statecode','typeid','wfid','start','end']),
									"idcolumn" : "id"
								},
								colNames : [ 'ID',getLanguage("auto_638"),
										''+getLanguage('auto_2467')+'',
										'<spring:message code="4000_02"/>',
								 
								 ''+getLanguage('auto_2082')+'', ''+getLanguage('auto_2082')+'',''+getLanguage('auto_1664')+'',
										'<spring:message code="4000_04"/>',
										'<spring:message code="4000_05"/>',
										'<spring:message code="4000_06"/>',''+getLanguage('auto_2083')+'',getLanguage("3000_181"),
										''+getLanguage('4000_44')+'',
										//''+getLanguage('auto_2084')+'',
										''+getLanguage('0000_5')+'','filePath','fileUrl',""+getLanguage("auto_652")+"","planId",
										'<spring:message code="4000_07"/>',
										'statecode','typeid','wfid','start','end'],
								colModel : [
										{
											name : 'id',
											width : 60,
											hidden : true,
											editable : true
										},{
											name : 'code',
											width : 60,
											classes: "tomit"
										},
										{
											name : 'name',
											width : 100,
											classes: "tomit"
										},
										{
											name : 'type',
											width : 100
										},
										{	name:'isopen',
											width:100,
											hidden:true
										} 
										, 
										{
											name:'isopentext',
											width:100	
										},
										{	
											name:'wf',
											width:100,
											classes: "tomit"
										},
										{
											name : 'creater',
											width : 100
										},
										{
											name : 'creatertime',
											width : 150,
											formatter : function(cellvalue, options, rowObject) { 
												return timeNumberToDate(cellvalue,true);
											}
										},
										{
											name : 'state',
											width : 100
										},
										{
											name : 'isClose',
											width : 80
										},{
											name : 'trainPlanActiveId',
											width : 150, searchoptions:{sopt:['eq','cn' ]},
											 formatter : function(cellvalue,
														options, rowObject) {
										    	    if(IsNull(cellvalue) || cellvalue == "---"){
										    	    	return "---";
										    	    }    	
													var Fun = "onclick=openTable(this)";
													return "<span  class='linktext'" + Fun + "   type='ApplyTrainPlanActiveTable' tableid= " +cellvalue + " >"
															+ cellvalue + "</span>";
											},
										},{
											name : 'remark',
											width : 100,
											classes: "tomit"
										},{
											name : 'goal',
											width : 100,
											classes: "tomit"
										},{
											name : 'filePath',
											width : 150,	
											hidden : true
										},
										{
											name : 'fileUrl',
											width : 150,	
											hidden : true
										},{
											name : 'planName',
											width : 150,
											classes: "tomit"
										},{
											name : 'planId',
											width : 200,	
											hidden : true
										},
										{
											name : 'oper',
											width : 150,
											title:false, 
											classes: "toolTipCell",
											formatter : function(cellvalue,
													options, rowObject) {

												var paramObject={};
												for(var i=0;i<rowObject.length;i++){
													try {
														if(JSON.parse(rowObject[i]) instanceof Object){
															paramObject[i]="";
														}else{
															paramObject[i]=rowObject[i];
														}
													} catch (error) {
														paramObject[i]=rowObject[i];
													}
												}
												var paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');


												var cellParam=JSON.parse(cellvalue);
												var Fun = "onclick=openQuestionnarie(this)";
												var ViewFun = "onclick=openQuestionnarieViewFunc(this)";
												var publishOrStop = "onclick=publishOrStop(this)";
												var adminFunc="onclick=openAdminSet(this)";
												var copyFunc="onclick=\"copyClass('"+paramObject+"')\"";


												//  return '<button ' + Fun + " rowid= '" + options.rowId + '  class="btn btn-primary btn-sm"  >'+getLanguage('auto_2086')+'</button>';
												return		'<div class="btn-group table-btns" >' 
												+ "<Button class='iconBtn btn-manage'  " + Fun + " rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2086")+"</span></Button>"
											 	
												// +"<Button  class='btn btn-primary btn-sm'" + publishOrStop + " rowid= '" + options.rowId + "' >"+       (rowObject[9] == ""+getLanguage("4000_10")+""?""+getLanguage("z_0054")+"":""+getLanguage("auto_2100")+"")   +"</Button>"
												+(rowObject[9] == ""+getLanguage("4000_10")+""?"<Button  class='iconBtn btn-publish'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("z_0054")  +"</span></button>"
													:"<Button  class='iconBtn btn-pause'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2100")  +"</span></button>")
												+ "<Button type='button' class='iconBtn btn-copy' "+copyFunc+" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_699")+"</span></Button>"
												+"<Button  class='iconBtn btn-administrain'" + adminFunc + " rowid= '" + options.rowId + "'><span class='toolTip-top'>"+getLanguage("auto_2469")+"</span></Button>"
												+"</div>"
												;
											}
										}, 
										{
											name : 'statecode',
											width : 150,
											hidden:true
											 
										},
										{
											name : 'typeid',
											hidden: true,
										},
										{
											name : 'wfid',
											hidden: true,
										},
										{
											name : 'start',
											hidden: true,
										},
										{
											name : 'end',
											hidden: true,
										}
										
										],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#grid-pager"),
								   sortname: "creatertime",
					                sortorder: "desc",
					                
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								}
							}, "class_mgr_management");
			$("#grid-table").jqGrid("hideCol",localStorage.getItem('classTableHideColumn')?.split(','));
			$("#grid-table").jqGrid("showCol",localStorage.getItem('classTableShowColumn')?.split(','));
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
		}



        function openAdminSet(target){
			 //如果为创建人或者拥有管理员权限则可以设置管理员
			 
			 
			  if (!hasRight("2001_OTSmgr_42")   ) {
				  PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
	            		
	            		if(data["right"] != "true"){
	       					OpenMsgDlg("<spring:message code='0000_permission'/>");
	       					 return false;
	            		}else{
	            			//打开权限设置页面
	            			openAdminSetDlg(function(data){
	            				
	            			},{"id":$(target).attr("rowid"),"type":"forClass"})
	         				return false;
	            		}
	            	},{"id":$(target).attr("rowid"),"type":"forClass"});
			  }
			 
			  else
				  {
				  openAdminSetDlg(function(data){
      				
      			},{"id":$(target).attr("rowid"),"type":"forClass"})
				  } 
	   }
	   

	   //复制班级
	   function copyClass(rowArray){
		   
			var strs=JSON.parse(rowArray.replace(/\\/g,'/'));//将其中的反斜杠\修改为正斜杠/,否则转换的时候会出错
			
			if (!hasRight("2001_OTSmgr_42")   ) {
				 //是否被设为管理员
				 PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
	               		
	               		if(data["right"] != "true"){
	          					 OpenMsgDlg("<spring:message code='0000_permission'/>");
	          					 return false;
	               		}else{
							copyClassOpen(strs);
	            			return false;
	               		}
	               	},{"id":strs[0],"type":"forClass"});
			 }else{
				 copyClassOpen(strs);
			 }
		}

		function copyClassOpen(strs){
						
			$(".editQuestionnaireDlg_cell").val("");
			$("#editQuestionnaireDlg_isOpen").val("0");
			$("#pic-img").hide();

			//复制班级的id
			$("#editQuestionnaireDlg_id").val(strs[0]);
			//名称
			$("#editQuestionnaireDlg_name").val(strs[2]);

			//图像
			if( !IsNull(strs[14]) && !IsNull(strs[15])){
				$("#pic-img").attr("src",(strs[15]));
				$("#pic-img").show();
				$("#file_path").val((strs[14]));
			}else{
				$("#pic-img").hide();
				$("#file_path").val('');
			}

			//备注
			$("#editQuestionnaireDlg_remark").val(strs[12]);
			//简介
			$("#editQuestionnaireDlg_goal").val(strs[13]);
			//是否开放
			$("#editQuestionnaireDlg_isOpen").val(strs[4] );

			//分类
			$("#editQuestionnaireDlg_type").val(strs[3]);
			//分类id
			$("#editQuestionnaireDlg_typeid").val(strs[20]);

			//流程
			$("#editQuestionnaireDlg_wf").val(strs[6]);
			//流程id
			$("#editQuestionnaireDlg_wfid").val(strs[21]);
			
			//培训计划
			$("#editQuestionnaireDlg_plan").val(strs[16]);
			//培训计划id
			$("#editQuestionnaireDlg_planId").val(strs[17]);
						
			//开始时间			
			$("#editQuestionnaireDlg_starttime").val(strs[22]);
			//结束时间
			$("#editQuestionnaireDlg_endtime").val(strs[23]);
					
			editQuestionnaireDlg_isOpenChange(false);
			$("#editQuestionnaireDlg").dialog("option","title", g_copy);
			$("#copyClassMember").show();
			$("#readCheck").prop("checked",false);

			$("#file-place-name-baseInfo").text("");
			resetValidator();
			$("#editQuestionnaireDlg").dialog("open");
		}



		function reloadjqgrid() {
			var param = {
				"type" : $("#filter_type").val(),
				"name" : $("#filter_name").val(),
				"code":$("#filter_code").val(),
				"state" : $("#filter_state").val(),
				"planId" : $("#filter_planId").val(),
				"closestate":$("#filter_closestate").val(),
				"openstate":$("#filter_openstate").val(),
				"type" : $("#filter_type").val(),
				'auth_range':'2001_OTSmgr_40'
			};
			$('#grid-table').jqGrid("clearGridData");
			$("#grid-table").jqGrid('appendPostData', param);
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		 // 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
	</script>
</body>
</html>
