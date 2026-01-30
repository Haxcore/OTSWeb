<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<script type="text/javascript" src="/mainFrame/commonResource/js/shepherd/js/shepherd.js"></script>
<link rel="stylesheet" href="/mainFrame/commonResource/js/shepherd/css/shepherd.css">
<style>
	#editQuestionnaireDlg_type-error, #editQuestionnaireDlg_starttime-error, #editQuestionnaireDlg_endtime-error{
	    position: absolute;
	    left: 0;
	    z-index: 2;
	    bottom: -16px;
	    width: 100%;
	}
	.container-fluid .ui-jqgrid .ui-jqgrid-bdiv{
		/* overflow: auto !important; */
	}

	.search-btn-group-right {
		display: flex;
		justify-content: end;
	}

	.search-btn-group-right>button {
		margin-right: 10px;
	}
	.get-height {
		height: auto;
	}
	.header-search-open {
		/* max-height: 350px; 放出动画 */
		height: auto;
		transition: max-height .2s ease-out;
	}
	.header-search-close {
		max-height: 0 !important;
		overflow: hidden;
		transition: max-height .2s ease-out;
	}
	/* .ui-jqgrid .ui-jqgrid-bdiv { //放出动画
		transition: 0.2s ease;
	} */
	.courseMgr-header-search {
		display: flex;
		justify-content: space-between;
		flex-wrap: wrap;
		height: auto;
		overflow: hidden;
	}
	.courseMgr-header-top{
		display: flex;
		flex-wrap: nowrap;
		justify-content: space-between;
		align-items: center;
		padding: 10px 10px 0px 10px;
	} 
	.courseMgr-header-top-left{
		display: flex;
		flex-wrap: wrap;
	}
	.search-formItem {
		padding: 10px 10px 0px 10px;
		min-width: 280px;
	}
	.search-formItem-top {
		display: flex;
		align-items: flex-start;
		margin-right: 20px;
	}
	.search-sonItem-top {
		display: flex;
		margin-left: 10px;
		align-items: center;
	}
	.search-sonItem-top>.lbl {
		margin: 1px 5px 0 5px;
	}
	.courseMgr-header-btn {
		display: flex;
		justify-content: space-between;
		flex-wrap: nowrap;
		align-items: end;
		margin: 10px 0px 10px 0px;
	}

	.no-showAllSearch-btn {
		display: none !important;
	}

	.glyphicon-menu-down ,.glyphicon-menu-up, .glyphicon-search {
		color: white;
		font-size: 18px;
	}

	.search-menu-btn-box {
		align-self:center;
		width: 28px;
		height: 28px;
		text-align: center;
		line-height: 32px;
		background-color: #00aa55;
		border-radius: 5px;
	}

	.search-menu-btn-box:hover {
		cursor: pointer;
	}

	.search-menu-btn-box-test>button {
		background-color: #3cb377;
		width: 50px;
		height: 50px
	}

	.divider-box {
		margin-right: 20px;
	}
	input[type="radio"]{
		margin: 0 !important;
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
<body class="courseMgrBodyDom" style="overflow: hidden;">
	<form>
		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div class="container-flex  form-horizontal "  id="filter" style="margin-top: 5px; display:none;">
			<div>
				<!-- 头部筛选及操作栏start -->
				<div class="courseMgr-header-top">
					<div class="courseMgr-header-top-left">
						<div class="search-formItem-top">
							<label> <spring:message
								code="4000_06" />
							</label>
							<div class="search-sonItem-top"> 
								<input type="radio" name="ifSend_range" id="allSend" value="-1" checked="checked"/><span class="lbl"> <spring:message code="4000_08" /></span>
								<input type="radio" name="ifSend_range" id="alreadySend" value="1"/><span class="lbl"> <spring:message code="4000_09" /></span>
								<input type="radio" name="ifSend_range" id="notSend" value="0"/><span class="lbl"> <spring:message code="4000_10" /></span>
							</div>
						</div>
						<div class="divider-box">|</div>
						<div class="search-formItem-top">
							<label> <spring:message code="auto_2165"/>
							</label>
							<div class="search-sonItem-top">
								<input type="radio" name="ifEnd_range" value="-1" checked="checked"/><span class="lbl"> <spring:message code="4000_08" /></span>
								<input type="radio" name="ifEnd_range" value="1" /><span class="lbl"> <spring:message code="auto_676" /></span>
								<input type="radio" name="ifEnd_range" value="0" /><span class="lbl"> <spring:message code="auto_677" /></span>
							</div>
						</div>
						<div class="divider-box">|</div>
						<div class="search-formItem-top">
							<label> <spring:message code="auto_2166"/>
							</label>
							<div class="search-sonItem-top">
								<input type="radio" name="ifOpen_range" value="-1" checked="checked"/><span class="lbl"> <spring:message code="4000_08" /></span>
								<input type="radio" name="ifOpen_range" value="1"/><span class="lbl"> <spring:message code="auto_676" /></span>
								<input type="radio" name="ifOpen_range" value="0"/><span class="lbl"> <spring:message code="auto_677" /></span>
							</div>
						</div>
					</div>
					<div>
						<div class="search-menu-btn-box">
							<span class="glyphicon glyphicon-menu-down" id="showAllSearch" ></span>
							<span class="glyphicon glyphicon-menu-up no-showAllSearch-btn" id="hideAllSearch" ></span>
						</div> 
					</div>
				</div>
				<div class="courseMgr-header-search header-search-close" id="courseMgr-header-search">
					<div class="search-formItem">
						<label> <spring:message
							code="4000_30" />
						</label>
						<div class="search-sonItem">
							<input type="text" id="filter_name" class="col-md-12 filter_course_cell" />
						</div>
					</div>
					<div class="search-formItem">
						<label> <spring:message code="auto_652"/></label>
						<div  class="search-sonItem">
							<input  class="form-control  filter_course_cell" type="text"  readonly="readonly" id="filter_plan"
							placeholder="<spring:message code='0000_clickselect'/>" name="filter_plan" /> 
							<input
							class="filter_course_cell" type="hidden"
							id="filter_planId" />
						</div>
					</div>

					<div class="search-formItem">
						<label> <spring:message code="4000_02"/>
						</label>
						<div class="search-sonItem">
							<input class="form-control  filter_course_cell "
								id="filter_type" name="editQuestionnaireDlg_type"
								type="text"   />
						</div>
					</div>

					<div class="search-formItem">
						<label> <spring:message code="auto_2416"/></label>
						<div class="search-sonItem">
							<input class="form-control  filter_course_cell "
								id="filter_applytTable" name="filter_applytTable"
								type="text"   />
						</div>
					</div>

					<div class="search-formItem">
						<label><spring:message code="2001_12"/>
						</label>
						<div class="search-sonItem">
							<input type="text" id="filter_startTime" placeholder="yyyy-MM-dd" class="col-md-12 filter_course_cell needtime" />
						</div>
					</div>

					<div class="search-formItem">
						<label> <spring:message code="2001_13"/>
						</label>
						<div class="search-sonItem">
							<input type="text" id="filter_endTime"  placeholder="yyyy-MM-dd" class="col-md-12 filter_course_cell needtime" />
						</div>
					</div>
					
					<div class="search-formItem">
						<label> <spring:message code="4000_04"/>
						</label>
						<div class="search-sonItem">
						<input type="text" id="filter_creater" class="col-md-12 filter_course_cell" />
						</div>
					</div>
					<div class="search-formItem">
						<label><spring:message code='x_0404'/></label>
						<div class="search-sonItem">
						<input type="text" id="filter_code" class="col-md-12 filter_course_cell" />
						</div>
					</div>

					<div class="search-formItem"></div>
					<div class="search-formItem"></div>
					<div class="search-formItem"></div>
					<div class="search-formItem"></div>
					<div class="search-formItem"></div>
					<div class="search-formItem"></div>
				</div>

				<div class="courseMgr-header-btn">
					<div class="btn-group" id="operarea" style="margin-left: 10px">
						<button  type='button'  class="btn btn-primary btn-sm" id="createCompleteCourseBtn">
							<spring:message code="y_0101" />
						</button>
						<button  type='button'  class="btn btn-primary btn-sm" id="createSimpleCourseBtn">
							<spring:message code="y_0102" />
						</button>
						<button  type='button'  class="btn btn-primary btn-sm" id="openTrain">
							<spring:message code="auto_2167"/>
						</button>
							<button  type='button'  class="btn btn-primary btn-sm" id="closeTrain">
							<spring:message code="auto_2168"/>
						</button>
						<button  type='button'  class="btn btn-primary btn-sm" id="copyfortemplete">
							<spring:message code="auto_2169"/>
						</button>
						<button  type='button'  class="btn btn-primary btn-sm" id="copyfromtemplete">
							<spring:message code="auto_2170"/>
						</button>
						
						<button  type='button'  class="btn btn-primary btn-sm" id="back">
							<spring:message code="auto_2099"/>
						</button>
			
					</div>

					<div class="search-btn-group-right">
						<button  type='button' class="btn btn-primary "  type='button'  id="query">
							<spring:message code="0000_query" />
						</button>
						<button  type='button' class="btn btn-primary "  type='button'  id="advancedquery">
							<spring:message code="0000_AdvancedQuery" />
						</button>
						
						<button  type='button' class="btn btn-default "  type='button'  id="clear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
				<!-- 头部筛选及操作栏end -->
			</div>

		<div>
			<table id="grid-table"></table>
			<div id="grid-pager"></div>
			<div id="addCompleteCourseDlg"
				title="<spring:message code='4000_00' />" style="display: none">
				<table
					style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
					cellspacing="10">
					<tr>

						<td><spring:message code="4000_30" /></td>
						<td class="form-group">
							<input type="text"
								id="editQuestionnaireDlg_name" name="editQuestionnaireDlg_name" maxlength="255"
								style="width: 100%"
								class="editQuestionnaireDlg_cell  required editQuestionnaireDlg_needchck required"
								placeholder='<spring:message code="0000_required"/>' />
								<input type='hidden' id="editQuestionnaireDlg_id" class="editQuestionnaireDlg_cell" />
						</td>
					</tr>
					
					<tr>

						<td><spring:message code="auto_2029"/></td>
						<td class="form-group">
							<div style="width: 231px;height: 130px;background-color: #dddddd;float:left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;"><img src="#" style="width: 231px;height: 130px; display: none;" id="pic-img"></div>
							<div class="form-group" style="float:left; margin-top:52.5px;margin-left:5px;width: 192px;position: relative">
								<div>
									<button class="file-place-btn"><spring:message code="auto_1531"/></button>
									<div id="file-place-name-baseInfo"  class="tomit" style="padding-left: 5px"></div>
								</div>
								<input type="file" id="editEmployeeDlg_photo"  accept=".jpg,.png,.gif,.bmp"  class="editQuestionnaireDlg_cell editEmployeeDlg_cell file-select-input"  />
								<input type="hidden" id="file_path" class=" editQuestionnaireDlg_cell" />
							</div>
						</td>
					</tr>
					
					<tr>

						<td><spring:message code="4000_44"/></td>
						<td class="form-group"><input type="text" maxlength="255"
							id="editQuestionnaireDlg_remark"
							name="editQuestionnaireDlg_remark" style="width: 100%"
							class="editQuestionnaireDlg_cell  editQuestionnaireDlg_needchck" /></td>
					</tr>

					<tr>

						<td><spring:message code="0000_5"/></td>
						<td class="form-group"><input type="text" maxlength="255"
							id="editQuestionnaireDlg_goal" name="editQuestionnaireDlg_goal"
							style="width: 100%" class="editQuestionnaireDlg_cell editQuestionnaireDlg_needchck " /></td>
					</tr>


					<tr>
						<td><spring:message code="4000_02" /></td>

						<td class="form-group">
							<div class="input-group" id="addCompleteCourseDlg_typeInput">
								<input
									class="form-control required editQuestionnaireDlg_cell required editQuestionnaireDlg_needchck"
									id="editQuestionnaireDlg_type" name="editQuestionnaireDlg_type"
									type="text"
									placeholder='<spring:message code="0000_required" />' readonly />
								<input type='hidden' id="editQuestionnaireDlg_typeid"  class="editQuestionnaireDlg_cell" /> <span
									class="input-group-addon"> <i
									class="fa fa-binoculars bigger-110"></i>
								</span>
							</div>



						</td>
					</tr>

					<tr>
						<td><spring:message code="auto_1659"/></td>

						<td class="form-group">

							<div class=" input-group" id="editLecturerInput">
								<input
									class="form-control required editQuestionnaireDlg_cell "
									id="editLecturer" name="editLecturer" placeholder="<spring:message code='0000_clickselect'/>"
									type="text"
									readonly />
								<input type='hidden' id="editLecturer_id" class="editQuestionnaireDlg_cell" /> <span
									class="input-group-addon editQuestionnaireDlg_cell"> <i
									class="fa fa-binoculars bigger-110"></i>
								</span>
								<span
									id="clearLecturer"
									class="input-group-addon editQuestionnaireDlg_cell"> 
									<i class="glyphicon glyphicon-trash" style="vertical-align: middle;"></i>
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
						<input class="form-control editQuestionnaireDlg_needchck editQuestionnaireDlg_cell" type="text"
							id="editQuestionnaireDlg_wf" placeholder="<spring:message code='0000_clickselect'/>" name="editQuestionnaireDlg_wf"/> <input
							type="hidden" id="editQuestionnaireDlg_wfid" class="editQuestionnaireDlg_cell" /></td>
					</tr>
					<tr>
						<td><spring:message code="4000_31" /></td>

						<td class="form-group"><input
							class="form-control   editQuestionnaireDlg_cell  editQuestionnaireDlg_needchck "
							id="editQuestionnaireDlg_score" name="editQuestionnaireDlg_score"
							style="width: 100%" type="text" /></td>
					</tr>
					<tr>
						<td><spring:message code="auto_652"/></td>

						<td class="form-group">
							<div class=" input-group">
							<input
								class="form-control editQuestionnaireDlg_cell" type="text"
								readonly="readonly" id="editQuestionnaireDlg_plan"
								placeholder="<spring:message code='0000_clickselect'/>" name="editQuestionnaireDlg_plan" /> <input
								class="editQuestionnaireDlg_cell" type="hidden"
								id="editQuestionnaireDlg_planId" />
								<span
									id="clearPlanId"
									class="input-group-addon editQuestionnaireDlg_cell"> 
									<i class="glyphicon glyphicon-trash" style="vertical-align: middle;"></i>
								</span>
							</div>
						</td>
					</tr>
					<tr>
						<td><spring:message code="z_0072"/></td>

						<td class="form-group"><select
							class="    editQuestionnaireDlg_cell  "
							id="editQuestionnaireDlg_isCommon"
							name="editQuestionnaireDlg_isCommon" style="width: 100%">
								<option value="1" selected="selected"><spring:message code="auto_676"/></option>
								<option value="0"><spring:message code="auto_677"/></option>
						</select></td>
					</tr>
					<tr>
						<td><spring:message code="0000_starttime" /></td>
						<td class="form-group">
							<div class="input-group" >
								<input
									class="editQuestionnaireDlg_cell form-control date-picker editQuestionnaireDlg_needchck"
									id="editQuestionnaireDlg_starttime"
									name="editQuestionnaireDlg_starttime" type="text"
									placeholder="yyyy-MM-dd HH:mm" data-date-format="YYYY-MM-DD HH:mm" 
								/> 
								<span class="input-group-addon" id="editQuestionnaireDlg_starttimeIcon"> <i class="fa fa-calendar bigger-110"></i>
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
									placeholder="yyyy-MM-dd HH:mm" data-date-format="YYYY-MM-DD HH:mm" /> 
								<span
									id="editQuestionnaireDlg_endtimeIcon"
									class="input-group-addon"> <i
									class="fa fa-calendar bigger-110"></i>
								</span>
							</div>

						</td>
					</tr>
				</table>
				<div id="copyMember" style="display:none">
					<label class="pull-right inline">
								<small class="muted smaller-90"><spring:message code="auto_2171"/>:</small>
		
								<input id="readCheck" type="checkbox" class="ace ace-switch ace-switch-5">
								
								<span class="lbl middle"></span>
					</label>
				</div>
				<div id="vessionDiv" style="display:none">
					<label class="pull-right inline">
								<small class="muted smaller-90"><spring:message code="auto_2172"/>:</small>
		
								<input id="vessionCheck" type="checkbox"  name="vessionCheck"  class="ace ace-switch ace-switch-5">
								
								<span class="lbl middle"></span>
					</label>
				</div>
			</div>
		</div>
	</form>
	<script type="text/javascript">

		function openQuestionnarie(target) {
             console.error("skskskskks", target)
			 if ( !hasRight("2001_OTSmgr_37")       ) {
				 //是否被设为管理员
				 PostRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
	               		
	               		if(data["right"] != "true"){
	          					 OpenMsgDlg("<spring:message code='0000_permission'/>");
	          					 return false;
	               		}else{
	               			var row=$("#grid-table").jqGrid("getRowData",$(target).attr("rowid"));
	            			parent.AddItem("trainWeb/course/course.jsp?id="
	            					+ $(target).attr("rowid") + "",  row.name,false);
	            			return false;
	               		}
	               	},{"id":$(target).attr("rowid"),"type":"forCourse"});
			 }else{
				 var row=$("#grid-table").jqGrid("getRowData",$(target).attr("rowid"));
    			parent.AddItem("trainWeb/course/course.jsp?id="
    					+ $(target).attr("rowid") + "",  row.name ,false);
    			return false;
			 }
		}
		
		function openQuestionnarieViewFunc(target){
			 //是否被设为管理员
			 PostRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
	             		
	             		if(data["right"] != "true"){
	        					 OpenMsgDlg("<spring:message code='0000_permission'/>");
	        					 return false;
	             		}else{
	             			//$("#del_grid-table").hide();
	             		}
	             	},{"id":$(target).attr("rowid"),"type":"forCourse"});
			openQuestionnarieView({"id": $(target).attr("rowid")  });
			return false;
		}
		function openOrCloseTrainInner(param)
		{

			var msg = "";
			
			if(param == 1)
				{
				msg = ""+getLanguage("auto_2173")+"?";
				}
			else
				{
					//"<input type='checkBox' name='course_canReview' id='course_canReview' style='width: 20px; height: 20px;'>"+

 				msg="<div>"+getLanguage("auto_2174")+"?"+				
					"<div style='display: flex;flex-direction: column;padding-top: 5px;border-top: 1px solid #ddd;margin-top: 10px;'>"+
						"<div class='inputLabel' style='height: 30px;line-height: 30px;'>"+
							getLanguage('x_0405') + ":" +
						"</div>"+
						"<div class='inputCont'>"+
							"<select id='course_canReview'>"+
								"<option value='-1' selected='selected'>" + getLanguage('x_0289') + "</option>"+
								"<option value='0'>" + getLanguage('x_0406') + "</option>"+
								"<option value='1'>" + getLanguage('x_0407') + "</option>"+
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

								}, {"ids": JSON.stringify(selectid)  , "state":param,"canReview": $("#confirmDlgcontent #course_canReview").val()});
					},param);
			
		}
		function openOrCloseTrain(param){
			var ids = $("#grid-table").jqGrid('getGridParam', 'selarrrow');
			if(ids.length == 0){
				OpenMsgDlg(""+getLanguage("auto_2175")+"");
				return ;
			}
			if ( ( param == 0 &&  !hasRight("Course_closed") ) || ( param == 1 && !hasRight("Course_open") )  ) {			 
				 
				 var error = "";
				 $.each(ids, function(i, id){
					 SendRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
							if(data["right"] != "true"){
								error +=  "<p>"+ $("#grid-table").jqGrid('getRowData', id)["name"]+"</p>"; 
							}
						 
					 },{"id":id ,"type":"forCourse"}); 
				 });
				 
				if(error != ""){
					OpenMsgDlg("<p>"+getLanguage("auto_2176")+":</p>" + error);
					return;
				}else{
				 	openOrCloseTrainInner(param);
				}
			 }else{
				 
				openOrCloseTrainInner(param);
			 }
		}
		
		function publishOrStop(target){
			
			 if (!hasRight("2001_OTSmgr_37") ) {
				 //是否被设为管理员
				 SendRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
		             		
		             		if(data["right"] != "true"){
		        					 OpenMsgDlg("<spring:message code='0000_permission'/>");
		        					 return false;
		             		}else{
		            			PostRequest("/mainFrame/trainWeb/Course/publishOrStop",
		            					function(data) {
											
					            				if (data["result"] == "success") {
													
				        							if(data["param"]=="publish"){
				        								target.textContent=""+getLanguage("auto_2100")+"";
				        								//修改列表值
				        								 $("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state","1");
				        								 
				        							}else{
				        								target.textContent=""+getLanguage("z_0054")+""
														$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state","0");
													}
												
				        						} else {
													if(data.param==="weightError"){
														//提示任务权重分配不正确是否自动归一
														OpenConfirmDlg(
															getLanguage("weightError"),
															function(param) {
																if(param.needCancleBack){
																	PostRequest("/mainFrame/trainWeb/autoNormalization",
																		function(data) {
																			if(data.result&&data.result==="success"){
																				publishOrStop(target);
																			}

																	}, {"id":$(target).attr("rowid")});
																}
															},
															{"needCancleBack":true}, true
														);
														return;
													}
				        							OpenMsgDlg(data["param"]);
				        						}

		            					}, {"id": $(target).attr("rowid")  });
		            			return false;
		             		}
		             	},{"id":$(target).attr("rowid"),"type":"forCourse"});
			 }else{
				 
				 SendRequest("/mainFrame/trainWeb/Course/publishOrStop",
        					function(data) {
								
        						if (data["result"] == "success") {
        							if(data["param"]=="publish"){
        								// target.textContent=""+getLanguage("auto_2100")+"";
        								//修改列表值
										 $("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state","1");
										 $("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state","1").trigger('reloadGrid');
        							}else{
        								// target.textContent=""+getLanguage("z_0054")+""
										$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state","0");
										$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state","1").trigger('reloadGrid');
									}
									

        						} else {
									if(data.param==="weightError"){
										//提示任务权重分配不正确是否自动归一
										OpenConfirmDlg(
											getLanguage("weightError"),
											function(param) {
												if(param.needCancleBack){
													PostRequest("/mainFrame/trainWeb/autoNormalization",
														function(data) {

															if(data.result&&data.result==="success"){
																publishOrStop(target);
															}

													}, {"id":$(target).attr("rowid")});
												}
											},
											{"needCancleBack":true}, true
										);
										return;
									}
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
								 
							}, {"type":"ApplyAddCourseTable" });
				}
				
				}
		}
		
		function vessionOpen(target){
			//跳转到版本管理界面
			AddItem("trainWeb/course/courseMgr.jsp?verssionId="+$(target).attr("rowid"),""+getLanguage("auto_2177")+"",false);
		}
		g_docReady =(function() {
			
			let _param ={
				"type" : '',
				"name" : '',
				"code":'',
				"state" : '-1',
				"planId" : '',
				"applyTrainPlanActivefilter": '',
				"closestate":'-1',
				"openstate": '-1',
				"startTime":'',
				"endTime":'',
				'creater':  '',
				'auth_range':'',
				"filters":""
			}
			sessionStorage.setItem('courseMgr',JSON.stringify(_param));
			
			$("#copyfromtemplete").click(function(){
				
				 if (!hasRight("2001_OTSmgr_36")  ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				 
				 OpenselecteCourseTemplate(function(ret){
					 
					 if(ret.length == 0)
						 {
						 return;
						 }
						 
					 var param = {
								"id" :  ret ["id"]
							};
					 debugger;
					 PostRequest(
								"/mainFrame/trainWeb/Course/basicinfo",
								function(data) {
									
									debugger;
									$(".editQuestionnaireDlg_cell").val("");
									$("#pic-img").hide();
									$("#editQuestionnaireDlg_id").val(ret["id"]);
									
									$("#editQuestionnaireDlg_name").val(data["name"]);
									
									$("#editQuestionnaireDlg_score").val(data["score"]);
									
									
									$("#editLecturer").val(data["lecturerNames"]);
									$("#editLecturer_id").val(data["lecturerIds"]);
									
									$("#editQuestionnaireDlg_type").val(data["type"]);
									
									$("#editQuestionnaireDlg_typeid").val(data["typeid"]);
									
									$("#editQuestionnaireDlg_wf").val(data["wf"]);
									$("#editQuestionnaireDlg_wfid").val(data["wfid"]);
									
									$("#editQuestionnaireDlg_remark").val(data["remark"]);
									
									$("#editQuestionnaireDlg_goal").val(data["goal"]);
									
									$("#editQuestionnaireDlg_isOpen").val(data["isOpen"] );
									
									$("#editQuestionnaireDlg_isCommon").val(data["isCommon"] );
									
									$("#editQuestionnaireDlg_starttime").val(data["starttime"] );
									$("#editQuestionnaireDlg_endtime").val(data["endtime"] );
									
									if(!IsNull(data["fileUrl"])){
										$("#pic-img").attr("src",(data["fileUrl"]));
										$("#pic-img").show();
										$("#file_path").val((data["filePath"]));
									}else{
										$("#pic-img").hide();
										$("#file_path").val('');
									}
									
									$("#editQuestionnaireDlg_plan").val(data["planname"] );
									$("#editQuestionnaireDlg_planId").val(data["planid"] );
									
									
									editQuestionnaireDlg_isOpenChange(false);
									$("#addCompleteCourseDlg").dialog("option","title", g_copy);
									$("#copyMember").show();
									
									//$("#vessionDiv").show();
									/*图像存在则设置文件名并显示文件，否则$("#pic-img").hide();*/
									$("#file-place-name-baseInfo").text("");
									resetValidator();
									$("#addCompleteCourseDlg").dialog("open");
								}
								,param);
					 
				 },{"isMult":"0"});
			})
			$("#copyfortemplete").click(function(){
				
				 if (hasRight("3001_001_add")  ) {
					 
					 
						var $jqgried = $("#grid-table");
						var selectid = $jqgried.jqGrid(
								'getGridParam',
								'selarrrow');
						if (selectid.length == 0) {
							OpenMsgDlg(""+getLanguage("auto_2175")+"");
							return;
						}
						
						
						var param = {
								"ids" : JSON
										.stringify(selectid)
							};
						
						OpenConfirmDlg(
								""+getLanguage("auto_2178")+"",
								function(param) {
									
									PostRequest(
											"/mainFrame/trainWeb/changeCourseToTemplte",
											function(data) {
												if (data["result"] == 'Failed') {
													OpenMsgDlg(data["param"]);
												}
												else
													{
													OpenMsgDlg(""+getLanguage("auto_1218")+"");
													}
											}, param);
								},
								param
								);
						
							
							
							
						
				 }
				 else
					 {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 }
				
			});
			$("#forceDelete").click(function(){
				
				var $jqgried = $("#grid-table");
				var selectid = $jqgried.jqGrid('getGridParam','selarrrow');
						if (selectid.length == 0) {
							OpenMsgDlg(""+getLanguage("auto_2671")+"");
							return;
						}
						var param = {"ids" : JSON.stringify(selectid)};
						////////////////////////
						OpenConfirmDlg(getLanguage("auto_1994"),
									function() {

										var $jqgried = $("#grid-table");
										var selectid = $jqgried.jqGrid('getGridParam','selarrrow');
										if (selectid.length == 0) {
											OpenMsgDlg( getLanguage("auto_2671")  );
											return;
										}
										//判断是否存在发布课程
										 
										var param = {
											"ids" : JSON.stringify(selectid)
										};
										PostRequest("/mainFrame/trainWeb/forceDelete",
												function(data) {
													if (data["result"] == 'Failed') {
														OpenMsgDlg(data["param"]);
													}
													reloadjqgrid();
												}, param);
									});
			   
		   });
			$('.needtime').datepicker({
				language : getDatepickerLanguageType(),
				autoclose : true,
				todayHighlight : true,
				format : "yyyy-mm-dd"
			})
			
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
				},{id:'ApplyAddCourseTable'});
			});
			
					
			$("#addCompleteCourseDlg_typeInput").click(function(e) {
				var nodeId = e.target.id || '';
				if(nodeId && nodeId === "editQuestionnaireDlg_type-error"){
					return false;
				}
				OpenselectCommonTree(function(data) {

					$("#editQuestionnaireDlg_typeid").val(data["id"]);
					$("#editQuestionnaireDlg_type").val(data["name"]);
				}, {
					"url" : "/mainFrame/trainWeb/queryTypeTree",
					"rootid" : 2
				});
			});
			
			
			$("#editLecturerInput").click(function() {
					const ids = $("#editLecturer_id").val().split("##")
					const names = $("#editLecturer").val().split(",")
					openMulSelecteTeacher(function(data) { //打开多选讲师选择对话框窗口
						if(!data){
							$("#editLecturer_id").val('');
							$("#editLecturer").val('');	
							let arr = {}
							ids.map((val,index)=>{
								names.map((_e,indey)=>{
									if(val!='' && _e!='' && index==indey){
										arr[val]={
											id:val,
											name:_e
										}
									}
								})
							})
							console.log('arr',arr);
							return arr
						}
						$("#editLecturer_id").val('');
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
						$("#editLecturer_id").val(jsonObj);
						$("#editLecturer").val(teachername);
					});
			});	
			
			$("#clearLecturer").click(function(e) {
				e.stopPropagation()
				$("#editLecturer_id").val('');
				$("#editLecturer").val('');	
			})
			
			$('#editQuestionnaireDlg_starttime').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: getDatepickerLanguageType()
			});
			$("#editQuestionnaireDlg_starttimeIcon").click(function() {
				$('#editQuestionnaireDlg_starttime').trigger("focus");
			})
			$('#editQuestionnaireDlg_endtime').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: getDatepickerLanguageType()
			});
			$("#editQuestionnaireDlg_endtimeIcon").click(function(){
				$('#editQuestionnaireDlg_endtime').trigger("focus");
			})

			$("#createCompleteCourseBtn").click(function(){
				if (!hasRight("2001_OTSmgr_36")   ) {
					OpenMsgDlg("<spring:message code='0000_permission'/>");
					return;
				}
				$(".editQuestionnaireDlg_cell").val("");
				$("#editQuestionnaireDlg_isOpen").val("0");
				editQuestionnaireDlg_isOpenChange(true);
				$("#editQuestionnaireDlg_isCommon").val("0");
				$("#addCompleteCourseDlg").dialog("option", "title", g_add);
				$("#copyMember").hide();
				$("#readCheck").prop("checked",false);
				$("#vessionDiv").hide();
				$("#pic-img").hide();
				$("#file-place-name-baseInfo").text("");
				$("#editQuestionnaireDlg_score").val("1");//默认学分1
				resetValidator();
				$("#addCompleteCourseDlg").dialog("open");
			})

			$("#createSimpleCourseBtn").click(function(){
				if (!hasRight("2001_OTSmgr_36")   ) {
					OpenMsgDlg("<spring:message code='0000_permission'/>");
					return;
				}
				if(sessionStorage.getItem('courseSimpleStep')){
					sessionStorage.removeItem('courseSimpleStep')
				}
				if(sessionStorage.getItem('courseIdSimple')){
					sessionStorage.removeItem('courseIdSimple')
				}
				parent.AddItem("trainWeb/course/courseSimple.jsp",''+getLanguage('y_0102'),false);
			})
	
			$("#back").click(function() {
				backRoutePath(1);
				return false;
			});
			$("#query").click(function() {
				reloadjqgrid();
				 
			});
			$("#clear").click(function() {
				$(".filter_course_cell").val("");
				$("#filter_state").val("-1");
				$("#filter_closestate").val("-1");
				$("#filter_openstate").val("-1");
				$("input[type=radio]").prop("checked", false)
				
				return false;
			});
			
			$("#editQuestionnaireDlg_plan").click(function(){
				OpenselecteTrainPaln(function(data){
						 $("#editQuestionnaireDlg_plan").val(data["name"]);
						 $("#editQuestionnaireDlg_planId").val(data["id"]);
						 
						 if(IsNull($("#editLecturer_id").val()) && !IsNull(data["teacherIds"])){
							 $("#editLecturer").val(data["trainTearcher"]);
							 $("#editLecturer_id").val(data["teacherIds"]);
						 }
 
			});
			});

			$("#clearPlanId").click(function(e) {
				e.stopPropagation()
				$("#editQuestionnaireDlg_plan").val('');
				$("#editQuestionnaireDlg_planId").val('');
			});
			
			
			$("#advancedquery").click(function(){$("#search_grid-table").trigger("click")});

			$("#showAllSearch").click(function(){
				$(".courseMgr-header-search").addClass("header-search-open")
				$(".courseMgr-header-search").removeClass("header-search-close")
				$(this).addClass("no-showAllSearch-btn")
				$("#hideAllSearch").removeClass("no-showAllSearch-btn")
				setTimeout(() => {
					setJqgridWidthAutoAttr("grid-table", "grid-pager");
					resizeGirdHeight("grid-table");
				},100)
			});
			$("#hideAllSearch").click(function(){
				$(".courseMgr-header-search").addClass("header-search-close")
				$(".courseMgr-header-search").removeClass("header-search-open")
				$(this).addClass("no-showAllSearch-btn")
				$("#showAllSearch").removeClass("no-showAllSearch-btn")
				setTimeout(() => {
					setJqgridWidthAutoAttr("grid-table", "grid-pager");
					resizeGirdHeight("grid-table");
				},100)
			});

			$("#filter_plan").click(function () {
				 	OpenselecteTrainPaln(function(data){
				 			 $("#filter_plan").val(data["name"]);
				 			 $("#filter_planId").val(data["id"]);

 
				 });

			});

			
			// 图片上传
			$("#editEmployeeDlg_photo").change(function() {
				if(this.files && this.files.length > 0){
	        		$("#file-place-name-baseInfo").text(this.files[0].name)
	        	}
				showPic(this.value,'editEmployeeDlg_photo','file_path','pic-img')
			})
			
			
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
			
			$("#addCompleteCourseDlg").dialog({

				closeText : ""+getLanguage("0000_close")+"",
				autoOpen : false,
				width : 620,
				modal : true,
				appendTo : "form",
				resizable : true,
				height: getClientHeight() - 10,
				title : "",
				buttons : [
						{
							text : "<spring:message code='0000_ok'/>",
							class: "btn btn-primary btn-minier",
							id:"subbutton",
							click : debounce(
								function() {

								if (!$(".editQuestionnaireDlg_needchck").valid()) {
									console.log("editQuestionnaireDlg_needchck");
									return;
								}
								
								var file = document.querySelector('#editEmployeeDlg_photo');
								var formData = new FormData();
								formData.append("fromFile",file.files[0]);
								formData.append("token", sGet("token"));						        
								formData.append("isopen",$("#editQuestionnaireDlg_isOpen").val());
								formData.append("wfid",$("#editQuestionnaireDlg_wfid").val());
								formData.append("name",$("#editQuestionnaireDlg_name").val());
								formData.append("goal",$("#editQuestionnaireDlg_goal").val());
								formData.append("remark",$("#editQuestionnaireDlg_remark").val());
								formData.append("typeid",$("#editQuestionnaireDlg_typeid").val());
								formData.append("starttime",$("#editQuestionnaireDlg_starttime").val());
								formData.append("endtime",$("#editQuestionnaireDlg_endtime").val());
								formData.append("score",$("#editQuestionnaireDlg_score").val());
								formData.append("lecturerids",$("#editLecturer_id").val());
								formData.append("planid",$("#editQuestionnaireDlg_planId").val());
									formData.append("isCommon",$("#editQuestionnaireDlg_isCommon").val());
								
								var editType=$("#addCompleteCourseDlg").dialog("option","title");
								var url="/mainFrame/trainWeb/addOrEditCourse";
								if (editType == g_edit) {
									//param["id"] = $("#grid-table").jqGrid('getGridParam','selrow');
									formData.append("id",$("#grid-table").jqGrid('getGridParam','selrow'));
								}else if(editType == g_copy){
									
									//param["id"] = $("#editQuestionnaireDlg_id").val();
									formData.append("id",$("#editQuestionnaireDlg_id").val());
									if(document.getElementById("readCheck").checked){
										//param["copyMember"]="checked";
										formData.append("copyMember","checked");
									}
									if(document.getElementById("vessionCheck").checked){
										
										formData.append("vessionCheck","checked");
									}
									url="/mainFrame/trainWeb/Course/copyCourse";
								}

								/* PostRequest(url,
										function(data) {

											if (data["result"] == "success") {
												reloadjqgrid();
												$("#addCompleteCourseDlg").dialog("close");
											} else {
												OpenMsgDlg(data["param"]);
											}
										}, param); */
								//$(".ui-dialog-buttonpane button").hide(); //隐藏dialog中所有button
								
							var postParm={
								src:url,
								data : formData,
								callback:function(data) {
								if (data["result"] == "success") {
									reloadjqgrid();
									$("#addCompleteCourseDlg").dialog("close");
								} else {
									OpenMsgDlg(data["param"]);
								}
								//$(".ui-dialog-buttonpane button").show(); //隐藏dialog中所有button
								
							},
							processData: false,                // jQuery不要去处理发送的数据
							contentType: false,  
			
							};
							PostRequestPlugin(postParm);	
							
						}
							,300)},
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
			reloadTable()
			$("#grid-table")
					.jqGrid(
							
							'navGrid',
							"#grid-pager",
							{ //navbar options
								edit : false,
								editicon : 'ace-icon fa fa-pencil blue',
								add : false,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : true,
								
								editfunc : function() {
									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selrow');
									if (selectid.length == 0) {
										return;
									}
									var rowData = $jqgried.jqGrid('getRowData',
											selectid[0]);
									
									$("#editLecturer").val(rowData["lecturer"]);
									$("#editLecturer_id").val(rowData["lecturerids"]);
									
									$("#editQuestionnaireDlg_isOpen").val(rowData["isopen"] );
									$("#editQuestionnaireDlg_code").val(
											rowData["code"]);
									$("#editQuestionnaireDlg_name").val(
											rowData["name"]);
									$("#editQuestionnaireDlg_userName").val(
											rowData["userName"]);
									$("#editQuestionnaireDlg_password").val(
											"********");
									$("#editQuestionnaireDlg_department").val(
											rowData["dep"]);
									$("#editQuestionnaireDlg_departmentid")
											.val(rowData["depid"]);
									$("#addCompleteCourseDlg").dialog("option",
											"title", g_edit);
									$("#file-place-name-baseInfo").text("");
									resetValidator();
									$("#addCompleteCourseDlg").dialog("open");
								},
								addfunc : function() {
									$(".editQuestionnaireDlg_cell").val("");
									$("#addCompleteCourseDlg").dialog("option",
											"title", g_add);
									$("#file-place-name-baseInfo").text("");
									resetValidator();
									$("#addCompleteCourseDlg").dialog("open");
								},
								del :hasRight("2001_OTSmgr_39")  ,
								delfunc : function() {
									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid('getGridParam','selarrrow');
											if (selectid.length == 0) {
												OpenMsgDlg(""+getLanguage("auto_2671")+"");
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
													return;
												}
												//判断是否存在发布课程
												for (var i = 0; i < selectid.length; i++) {
													var e_Done = $(
															"#grid-table")
															.jqGrid(
																	"getRowData",
																	selectid[i]);
													if (e_Done['state'] == ""+getLanguage("auto_1670")+"") {
														OpenMsgDlg(""+getLanguage("auto_1995")+"");
														return;
													}
												}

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
							},{},{},{},{multipleSearch:true, multipleGroup:false, showQuery: false,modal:true , left:getClientWidth()/2-200,top:200});
			
			$("#grid-table").jqGrid('navButtonAdd','#grid-pager',{
				caption: getLanguage('x_0408'),
				title: getLanguage('x_0408'),
				onClickButton : function (){
					let allcol= [
							{ label: getLanguage('auto_638'),key:'code',disabled:true },
							{ label: getLanguage('auto_2028'),key:'name',disabled:true },
							{ label: getLanguage('4000_02'),key:'type' },
							{ label: getLanguage('4000_31'),key:'score' },
							{ label: getLanguage('auto_1659'),key:'lecturer' },
							{ label: getLanguage('auto_2082'),key:'isopentext' },
							{ label: getLanguage('auto_1664'),key:'wf' },
							{ label: getLanguage('4000_04'),key:'creater' },
							{ label: getLanguage('4000_05'),key:'creatertime' },
							{ label: getLanguage('4000_06'),key:'state',disabled:true },
							{ label: getLanguage('auto_2083'),key:'isClose'},
							{ label: getLanguage('3000_181'),key:'trainPlanActiveId' },
							{ label: getLanguage('4000_44'),key:'remark' },
							{ label: getLanguage('0000_5'),key:'goal' },
							{ label: getLanguage('0000_starttime'),key:'start' },
							{ label: getLanguage('0000_endtime'),key:'end' },
							{ label: getLanguage('auto_652'),key:'planName' },
							{ label: getLanguage('z_0072'),key:'isCommontext' },
						]
						
					OpenselecteTableColumn(function (params) {

						if(params.length<=0) return
						
						let hideCol=[]
						allcol.filter(itemA => {
							if(params.every(itemB => itemB !== itemA.key)){
								hideCol.push(itemA.key)
							}
						})
						localStorage.setItem('courseTableHideColumn',hideCol)
						localStorage.setItem('courseTableShowColumn',params)
						reloadTable()
						
					},allcol,'courseMgr')
					
				}
			});

			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			$("#filter").show();
			resizeGirdHeight("grid-table");
			
			reloadjqgrid(true);
		});
        function openAdminSet(target){
        	
        	if (!hasRight("2001_OTSmgr_37")    ) {
				 //是否被设为管理员
				 PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
	               		
	               		if(data["right"] != "true"){
	          					 OpenMsgDlg("<spring:message code='0000_permission'/>");
	          					 return false;
	               		}else{
	               			openAdminSetDlg(function(data){
	               				
	               			},{"id":$(target).attr("rowid"),"type":"forCourse"})
	            			return false;
	               		}
	               	},{"id":$(target).attr("rowid"),"type":"forCourse"});
			 }else{
				 openAdminSetDlg(function(data){
        				
        			},{"id":$(target).attr("rowid"),"type":"forCourse"})
			 }
        	
        	
       
      }
		function copyCourse(rowArray){
			var strs=JSON.parse(rowArray.replace(/\\/g,'/'));//将其中的反斜杠\修改为正斜杠/,否则转换的时候会出错
			
			if (!hasRight("2001_OTSmgr_37")   ) {
				 //是否被设为管理员
				 PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
	               		
	               		if(data["right"] != "true"){
	          					 OpenMsgDlg("<spring:message code='0000_permission'/>");
	          					 return false;
	               		}else{
	               			copyOpen(strs);
	            			return false;
	               		}
	               	},{"id":strs[0],"type":"forCourse"});
			 }else{
				 copyOpen(strs);
			 }
		}
		function copyOpen(strs){
			
			$(".editQuestionnaireDlg_cell").val("");
			
			$("#pic-img").hide();
			$("#editQuestionnaireDlg_id").val(strs[0]);
			
			$("#editQuestionnaireDlg_name").val(strs[2]);
			
			$("#editQuestionnaireDlg_score").val(strs[4]);
			
			$("#editLecturer").val(strs[5]);
			$("#editLecturer_id").val(strs[6]);
				
			
			$("#editQuestionnaireDlg_type").val(strs[3]);
			
			$("#editQuestionnaireDlg_typeid").val(strs[17]);
			
			$("#editQuestionnaireDlg_wf").val(strs[9]);
			$("#editQuestionnaireDlg_wfid").val(strs[18]);
			
			$("#editQuestionnaireDlg_remark").val(strs[15]);
			
			$("#editQuestionnaireDlg_goal").val(strs[16]);
			
			$("#editQuestionnaireDlg_isOpen").val(strs[7] );
			
			
			$("#editQuestionnaireDlg_starttime").val(strs[19]);
			$("#editQuestionnaireDlg_endtime").val(strs[20]);
			
			if( !IsNull(strs[21]) && !IsNull(strs[22])){
				$("#pic-img").attr("src",(strs[22]));
				$("#pic-img").show();
				$("#file_path").val((strs[21]));
			}else{
				$("#pic-img").hide();
				$("#file_path").val('');
			}
			
			$("#editQuestionnaireDlg_plan").val(strs[23]);
			$("#editQuestionnaireDlg_planId").val(strs[24]);
			
			$("#editQuestionnaireDlg_isCommon").val(strs[26] );
			
			editQuestionnaireDlg_isOpenChange(false);
			$("#addCompleteCourseDlg").dialog("option","title", g_copy);
			$("#copyMember").show();
			$("#readCheck").prop("checked",false);
			//$("#vessionDiv").show();
			/*图像存在则设置文件名并显示文件，否则$("#pic-img").hide();*/
			$("#file-place-name-baseInfo").text("");
			resetValidator();
			$("#addCompleteCourseDlg").dialog("open");
		}
		
		function filterRadio()
		{
			$("#needtodo").prop({ checked: true });
			$("#tablefilter_needtype_0").prop({ checked: true }); $("#tablefilter_tablestate0").prop({ checked: true });
			$(".tablefilter_querytable").hide();
			$(".tablefilter_needtodo").show();
		}
		function reloadTable() {
			$("#grid-table").cacheGrid(
				{
					url : '/mainFrame/trainWeb/selectCourse',
					datatype : 'local',
					mtype : 'post',
					height : 250,
					width : getContentWidth() - 30,
					postData :{
						"querycolumn" : JSON.stringify([ 'id','code',
								'name', 'type','score', 'lecturer','lecturerids', 'isopen','isopentext','wf',
								'creater', 'creatertime', 'state','isClose','trainPlanActiveId','remark','goal',"typeid","wfid",'start','end','filePath','fileUrl',"planName","planId","verssion",'isCommon','isCommontext',
								'oper' ]),
						"idcolumn" : "id"
					},
					colNames : [ 'ID',
						getLanguage('auto_638'),
						''+getLanguage('auto_2028')+'',
						'<spring:message code="4000_02"/>',
						''+getLanguage('4000_31')+'',
						''+getLanguage('auto_1659')+'',
						''+getLanguage('auto_1659')+'',
						''+getLanguage('auto_2082')+'',
						''+getLanguage('auto_2082')+'',
						''+getLanguage('auto_1664')+'',
						'<spring:message code="4000_04"/>',
						'<spring:message code="4000_05"/>',
						'<spring:message code="4000_06"/>',
						''+getLanguage('auto_2083')+'',
						""+getLanguage("3000_181")+"",
						''+getLanguage('4000_44')+'',
						//''+getLanguage('auto_2084')+'',
						''+getLanguage('0000_5')+'',
						'typeid',	'wfid',
						''+getLanguage('0000_starttime')+'',
						''+getLanguage('0000_endtime')+'',
						'filePath',
						'fileUrl',
						""+getLanguage("auto_652")+"",
						"planId",
						""+getLanguage("auto_2085")+"",
						'isCommon',
						'<spring:message code="z_0072"/>',
						'<spring:message code="4000_07"/>',
					],
					colModel : [
							{
								name : 'id',
								width : 60,
								hidden : true,
								editable : true
							},{
								name : 'code',
								width : 80,
								editable : true,
								searchoptions:{sopt:['eq', 'cn' ]},
							
							},
							{
								name : 'name',
								width : 160,
								classes: "tomit",
								searchoptions:{sopt:['eq', 'cn']}
							
							
							},
							{
								name : 'type',
								width : 80,
								searchoptions:{sopt:['eq', 'cn']}
								
							},
							
							{
								name : 'score',
								width : 60,
								searchoptions:{sopt:['eq','ne','le','lt','gt','ge']}
							},
							{
								name : 'lecturer',
								width : 80, 
								search:false,
								searchoptions:{sopt:[  'cn']}
							},
							{
								name : 'lecturerids',
								hidden:true,
								width : 100
							},
							{
								name:'isopen',
								width:100,
								hidden:true
							} 
							, 
							{
								name:'isopentext',
								width:60,
								classes: "tomit",
									
								searchoptions:{sopt:['eq' ]}
							},
							{
								name:'wf',
								width:100,
								search:false,
								classes: "tomit"
							},
							{
								name : 'creater',
								width : 80,
								classes: "tomit",
								searchoptions:{sopt:['eq','cn' ]}
							},
							{
								name : 'creatertime',
								width : 150,
								classes: "tomit",
								searchoptions:{sopt:[ 'le','lt','le','gt','ge']},
								formatter: function(cellVall) {
									return timeNumberToDate(cellVall,true);
								}
							},
							{
								name : 'state',
								width : 70,
								formatter:'select',
								searchoptions:{sopt:['eq'  ]},
								editoptions:{value:"0:"+getLanguage("4000_10")+";1:"+getLanguage("auto_1670")+""},
							},
							
							{
								name : 'isClose',
								formatter:'select', 
								searchoptions:{sopt:['eq'  ]},
								editoptions:{value:"0:"+getLanguage("auto_676")+";1:"+getLanguage("auto_677")+""},
								width : 70
							},
							
							{
								name : 'trainPlanActiveId',
								width : 150, searchoptions:{sopt:['eq','cn' ]},
									formatter : function(cellvalue,
											options, rowObject) {
										if(IsNull(cellvalue) || cellvalue == "---"){
											return "---";
										}    	
										var Fun = "onclick=openTable(this)";
										return "<span class='linktext' " + Fun + "   type='ApplyTrainPlanActiveTable' tableid= " +cellvalue + " >"
												+ cellvalue + "</span>";
								},
							},{
								name : 'remark',
								width : 100,search:false,
								classes: "tomit",
								hidden: true,
							},{
								name : 'goal',
								width : 100,
								classes: "tomit",
								searchoptions:{sopt:['eq','cn' ]}
							},{
								name : 'typeid',
								hidden : true,
							},{
								name : 'wfid',
								hidden : true,
							},
							{
								name : 'start',	searchoptions:{sopt:[ 'le','lt','gt','ge']},
								width : 100
							},
							{
								name : 'end',
								width : 100	,searchoptions:{sopt:[ 'le','lt','gt','ge']},
							},
							{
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
								width : 200
							},{
								name : 'planId',
								width : 150,	
								hidden : true
							},
							{
								name : 'verssion',
								width : 50,
								hidden:true
							},
							{
								name:'isCommon',
								width:100,
								hidden:true
							} 
							, 
							{
								name:'isCommontext',
								width:100,search:false,
								classes: "tomit"
							},
							{
								name : 'oper',search:false,
								width : 190,title:false,
								classes: "toolTipCell",
								formatter : function(cellvalue,options, rowObject) {
									var Fun = "onclick=openQuestionnarie(this)";
									var ViewFun = "onclick=openQuestionnarieViewFunc(this)";
									var publishOrStop = "onclick=publishOrStop(this)";
									var adminFunc="onclick=openAdminSet(this)";
									var vessionUp="onclick=vessionOpen(this)";
									var paramObject={};
									for(var i=0;i<rowObject.length-1;i++){
										paramObject[i]=rowObject[i];
									}
									var paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');
									
									var cellParam=cellvalue ?JSON.parse(cellvalue) :null;
									
									return		'<div class="btn-group table-btns" >' 
									+ "<Button type='button' class='iconBtn btn-manage'  " + Fun + " public= '" + cellParam["public"] + "' rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2086")+"</span></Button>"
									
									
									+(rowObject[12] == "0"?"<Button type='button'  class='iconBtn btn-publish'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("z_0054")  +"</span></button>"
										:"<Button type='button'  class='iconBtn btn-pause'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2100")  +"</span></button>")
									
									+ "<Button type='button' class='iconBtn btn-copy' onclick=\"copyCourse('"+paramObject+"')\" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_699")+"</span></Button>"
														
									+ "<Button type='button' class='iconBtn btn-settings'" + adminFunc + " rowid= '" + options.rowId + "'><span class='toolTip-top'>"+getLanguage("auto_2179")+"</span></Button>"
									+"</div>"
									;
								}
							}, ],
					viewrecords : true,
					rowNum : 30,
					rowList : [ 30, 50, 100 ],
					pager : $("#grid-pager"),
					sortname: "creatertime",
					sortorder: "desc",
					rownumbers: true,
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
					}
				}, "course_mgr_management");
			$("#grid-table").jqGrid("hideCol",localStorage.getItem('courseTableHideColumn')?.split(','));
			$("#grid-table").jqGrid("showCol",localStorage.getItem('courseTableShowColumn')?.split(','));
			setJqgridWidthAutoAttr("grid-table", "grid-pager");

		}
		
		function reloadjqgrid(initful) {
			var param = {}
			param = {
				"type" : $("#filter_type").val(),
				"name" : $("#filter_name").val(),
				"code":$("#filter_code").val(),
				"state" : $("input[name='ifSend_range']:checked").val() || '-1',
				"planId" : $("#filter_planId").val(),
				"applyTrainPlanActivefilter": $("#filter_applytTable").val(),
				"closestate":$("input[name='ifEnd_range']:checked").val() || '-1',
				"openstate":$("input[name='ifOpen_range']:checked").val() || '-1',
				"startTime":$("#filter_startTime").val(),
				"endTime":$("#filter_endTime").val(),
				'creater':  $("#filter_creater").val(),
				'auth_range':'2001_OTSmgr_35',
				"filters":""
			};
			console.log('reloadjqgrid',param);

			if(initful&&sessionStorage.getItem("courseMgr")){
				param=JSON.parse(sessionStorage.getItem("courseMgr"));
			}
			
			if(!IsNull(GetRequest()["verssionId"])){
				$("#create").hide();
				$("#back").show();
				param["verssionId"]=GetRequest()["verssionId"];
			}else{
				$("#create").show();
				$("#back").hide();
			}
			$('#grid-table').jqGrid("clearGridData");
			$("#grid-table").jqGrid('appendPostData', param);
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');

			sessionStorage.setItem('courseMgr',JSON.stringify(param));
		}
		 // 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}

		function debounce(fn, wait, indexList) {
			let timeout;
			return function() {
				clearTimeout(timeout);
				timeout = setTimeout(function() {
					fn.call(this, indexList);
				}, (wait || 150));
			};
		}
	</script>

<script type="text/javascript" language="javascript">
	$(function () {
		let domNode = $(".courseMgrBodyDom")[0]

		window.frameTour = new Shepherd.Tour({
			defaultStepOptions: {
				cancelIcon: {
					enabled: true
				},
				scrollTo: { behavior: 'smooth', block: 'center' },
				popperOptions: { modifiers: [{ name: 'offset', options: { offset: [26, 20] } }] },
			},
			useModalOverlay: true,
			classes: 'shadow-md bg-purple-dark',
			modalContainer: domNode,
			stepsContainer: domNode
		})
	})
</script>

</body>
</html>
