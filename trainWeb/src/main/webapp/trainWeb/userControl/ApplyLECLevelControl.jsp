<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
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
	.ui-jqgrid tr td {
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}
</style>
<script type="text/javascript" src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"></script>

<form enctype="multipart/form-data">
	<div id="ApplyLecturerLevelPromoteTable" title="<spring:message code='ApplyLecturerLevelPromoteTable'/>" style="display: none">
		<div>
			<fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
				<legend>
					<span id="ApplyLecturerLevelPromoteTable_title"></span><span class="TableNo"></span>
					<span class="hasBalance"></span>
				</legend>
				<table cellspacing="5px" style="width: 100%; border-collapse: separate !important; border-spacing: 5px;">
					<tr>
						<td style="width: 165px;text-align: right;"><span>
							<spring:message code="auto_1517" />:
						</span></td>
						<td>
							<input id="ApplyLecturerLevelPromote_EmployeeName" type="text" class="TextBoxStyle tagWidth" readonly="readonly" /> 
							<input id="ApplyLecturerLevelPromote_EmployeeNameid" type="hidden" class="TextBoxStyle" />
						</td>
						<td style="width: 150px;text-align: right;"><span>
							<spring:message code="auto_1521" />:
						</span></td>
						<td>
							<input id="ApplyLecturerLevelPromote_DepName" type="text" class="TextBoxStyle tagWidth" readonly="readonly" />
						</td>
						<td style="width: 175px;text-align: right;"><span>
								<spring:message code="auto_1522" />:
							</span>
						</td>
						<td>
							<input id="ApplyLecturerLevelPromote_InitData" type="text" class="TextBoxStyle tagWidth" readonly="readonly" />
						</td>
					</tr>
					<tr>
						<td style="text-align: right;">
							<span>
								<spring:message code="x_0103" />
								<span class="red1">*</span>:
							</span>
						</td>
						<td>
							<input class=" required editQuestionnaireDlg_cell  editVideoDlg_needcheck tagWidth" id="ApplyLecturerLevelPromote_ApplyLecturer" name="ApplyLecturerLevelPromote_ApplyLecturer" placeholder="<spring:message code='0000_clickselect'/>" type="text" readonly /> 
							<input type='hidden' id="ApplyLecturerLevelPromote_ApplyLecturerid"   class="editQuestionnaireDlg_cell"/>
						</td>
						<td style="width: 75px;text-align: right;">
							<span>
								<spring:message code="auto_1957" />
								<span class="red1">*</span>:
							</span>
						</td>
						<td>
							<input class=" required editQuestionnaireDlg_cell  editVideoDlg_needcheck tagWidth" id="ApplyLecturerLevelPromote_ApplyProfessionalType" name="ApplyLecturerLevelPromote_ApplyProfessionalType" placeholder="<spring:message code='0000_clickselect'/>" type="text" readonly /> 
							<input type='hidden' id="ApplyLecturerLevelPromote_ApplyProfessionalTypeid"   class="editQuestionnaireDlg_cell"/>
						</td>
						<td style="width: 75px;text-align: right;">
							<span>
								<spring:message code="y_0068" />
								<span class="red1">*</span>:
							</span>
						</td>
						<td>
							<input class=" required editQuestionnaireDlg_cell  editVideoDlg_needcheck tagWidth" id="ApplyLecturerLevelPromote_ApplyLecturerLevelType" name="ApplyLecturerLevelPromote_ApplyLecturerLevelType" placeholder="<spring:message code='0000_clickselect'/>" type="text" readonly /> 
							<input type='hidden' id="ApplyLecturerLevelPromote_ApplyLecturerLevelTypeid"   class="editQuestionnaireDlg_cell"/>
						</td>
					</tr>
					<tr>
						<td style="width: 75px;text-align: right;">
							<spring:message code="auto_1600" />
						</td>
						<td colspan="7">
							<textarea id="ApplyLecturerLevelPromote_TextBox_Reason" rows="2" cols="76"
								class="tablecell" style="width: 100%; margin-top: 5px 0;"></textarea>
						</td>
					</tr>
					<tr>
						<td>
							<div style="font-weight: 600;font-size: 15px;width: 180px;"><spring:message code="y_0067" />：</div>
						</td>
					</tr>
					<tr>
						<table id="lecdetailTable"></table>
						<div id="lecdetailTable_nav"></div>
					</tr>
					
				</table>
				<div style="display: block; height: 10px;"></div>
			</fieldset>
		</div>


		<div style="padding-top: 5px">
			<fieldset class="hislogarea" id="ApplyLecturerLevelPromote_hislogarea"
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
				<button type='button' id="toggle_ApplyLecturerLevelPromote__hislog" class="btn btn-primary btn-sm">
					<spring:message code="auto_1601" />
				</button>
				<div style="width: 100%; height: 100%; display: none" id="assess_ApplyLecturerLevelPromote_content">
					<table class="hislogtable" border="0" cellspacing="0" cellpadding="0" width="100%"></table>
				</div>
			</fieldset>
		</div>
	</div>
</form>

<script type="text/javascript">
	var ApplyLECLevel_tableoper = null;

	function ApplyLECLevelInit() {

		initOperArea("ApplyLecturerLevelPromote_hislogarea");

		$("#toggle_ApplyLecturerLevelPromote__hislog").click(
			function (e) {
				$("#assess_ApplyLecturerLevelPromote_content").toggle();

				if ($("#toggle_ApplyLecturerLevelPromote__hislog").hasClass( "ui-icon-triangle-1-s")) {

					$("#toggle_ApplyLecturerLevelPromote__hislog").removeClass( "ui-icon-triangle-1-s");
					$("#toggle_ApplyLecturerLevelPromote__hislog").addClass( "ui-icon-triangle-1-n")

				} else if ($("#toggle_ApplyLecturerLevelPromote__hislog").hasClass( "ui-icon-triangle-1-n")) {
					$("#toggle_ApplyLecturerLevelPromote__hislog").removeClass( "ui-icon-triangle-1-n");
					$("#toggle_ApplyLecturerLevelPromote__hislog").addClass( "ui-icon-triangle-1-s")
				}
				return false;
			});

		ApplyLECLevel_tableoper = new ApplyLecturerLevelPromoteTableOper("ApplyLecturerLevelPromoteTable");
		ApplyLECLevel_tableoper.TableHisLog.InitHislogTable("ApplyLecturerLevelPromote_hislogarea", "ApplyLecturerLevelPromotehislogtable");
		ApplyLECLevel_tableoper.TableHisLog.resizeHislogTable("ApplyLecturerLevelPromote_hislogarea", "ApplyLecturerLevelPromotehislogtable", getClientWidth() - 200);
		ApplyLECLevel_tableoper.init();


	};

	
	var g_ApplyLECLevelInit_IsInit = false;
	function openApplyLECLevelDlgInner(option) {

		if (!g_ApplyLECLevelInit_IsInit) {
			g_ApplyLECLevelInit_IsInit = true;
			ApplyLECLevelInit();
		}
		option["tabletype"] = "ApplyLecturerLevelPromoteTable";
		ApplyLECLevel_tableoper.open(option);
	}

	$(function () {

		$("#lecdetailTable").jqGrid({
			url : '/mainFrame/trainWeb/selectLectureCourse',
			datatype : 'local',
			mtype : 'post',
			height : 250,
			width : getContentWidth() - 170,
			postData :{
				"querycolumn" : JSON.stringify([ "id","cid","lecturerids","name","type","score","isopen","isopentext","creater","creatertime","start","end","stuno","unMarked","coursePassRate","courseCompleteRate"]),
				"idcolumn" : "id"
			},
			colNames : [ 'ID','cid','lecturerids',
				''+getLanguage('auto_2028')+'',
				''+getLanguage('4000_02')+'',
				''+getLanguage('4000_31')+'',
				''+getLanguage('auto_2082')+'',
				'isopentext',
				''+getLanguage('4000_04')+'',
				''+getLanguage('4000_05')+'',
				''+getLanguage('0000_starttime')+'',
				''+getLanguage('0000_endtime')+'',
				''+getLanguage('auto_2197')+'',
				""+getLanguage("auto_2198")+"",
				''+getLanguage('x_0100')+'',
				''+getLanguage('x_0101')+'',
			],
			colModel : [
					{
						name : 'id',
						width : 60,
						hidden : true,
					},{
						name : 'cid',
						width : 80,
						hidden : true,
					},{
						name : 'lecturerids',
						width : 80,
						hidden : true,
					},{
						name : 'name',
						width : 160,
					},{
						name : 'type',
						width : 80,
					},{
						name : 'score',
						width : 60,
					},{
						name : 'isopen',
						width : 80,
					},{
						name : 'isopentext',
						hidden:true,
						width : 100
					},{
						name : 'creater',
						width : 80,
					},{
						name : 'creatertime',
						width : 150,
					},{
						name : 'start',
						width : 70,
					},{
						name : 'end',
						width : 70,
					},{
						name : 'stuno',
						width : 70,
					},{
						name : 'unMarked',
						width : 70,
					},{
						name : 'coursePassRate',
						width : 70,
					},{
						name : 'courseCompleteRate',
						width : 70,
					},],
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 50, 100 ],
			pager : $("#lecdetailTable_nav"),
			sortname: "creatertime",
			sortorder: "desc",
			rownumbers: true,
			multiselect : false,
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			}
		});
		$("#lecdetailTable").jqGrid('navGrid', "#lecdetailTable_nav", {
			edit : false,
			editicon : 'ace-icon fa fa-pencil blue',
			add : false,
			addicon : 'ace-icon fa fa-plus-circle purple',
			search : false,
			del :false,
			delicon : 'ace-icon fa fa-trash-o red',
			refresh : true,
			refreshicon : 'ace-icon fa fa-refresh green'
		});

	})
	function reloadjqgrid() {
		let lecId = $('#ApplyLecturerLevelPromote_ApplyLecturerid').val()
		if(IsNull(lecId)){
			return
		}

        $('#lecdetailTable').jqGrid("clearGridData");
        $("#lecdetailTable").jqGrid('appendPostData', {lecId});
        $("#lecdetailTable").jqGrid('setGridParam', {
            datatype : 'json'
		}).trigger('reloadGrid');
	
	}

	function ApplyLecturerLevelPromoteTableOper(tableoperdlgid) {
		this.baseTaleconstruct = SimpleTableOper;
		this.baseTaleconstruct(tableoperdlgid);
		delete this.baseTaleconstruct;
		this.preViewCallback = null;
		var tableoper = this;
		var that = this;

		this.fieldvaludchange = function (id,data) {
			
			if(id && id === 'ApplyLecturerLevelPromote_ApplyLecturer'){
				
				$("#ApplyLecturerLevelPromote_ApplyProfessionalType").val(data.professionalType);
				$("#ApplyLecturerLevelPromote_ApplyProfessionalTypeid").val(data.professionalTypeId);
				$("#ApplyLecturerLevelPromote_ApplyLecturerLevelType").val(data.lecturerLevel);
				$("#ApplyLecturerLevelPromote_ApplyLecturerLevelTypeid").val(data.lecturerLevelId);
				reloadjqgrid()
			}
			if(id && id == 'ApplyLecturerLevelPromote_ApplyProfessionalType'){
				$('#ApplyLecturerLevelPromote_ApplyLecturerLevelType').val('')
				$('#ApplyLecturerLevelPromote_ApplyLecturerLevelTypeid').val('')
			}
    	}
		this.initctrlstateinner = function (data) {
			var that = this;
			ApplyLECLevel_tableoper.canedit = false;
		}

		this.getApplyEmployeeCtrlID = function () {
			return "ApplyLecturerLevelPromote_ApplyEmployeeName";
		}
		//申请部门ID
		this.getApplyDepCtrlID = function () {
			return "ApplyLECLevel_ApplyDepName";
		}

		this.getInitTimeID = function () {
			return "ApplyLecturerLevelPromote_InitData";
		}

		this.otherresize = function () {
		}

		this.canCloseDlg = function () {
			return false;
		}
		this.gethislogparentid = function () {
			return "ApplyLecturerLevelPromote_hislogarea";
		}
		this.gethislogtableid = function () {
			return "ApplyLecturerLevelPromotehislogtable";
		}

		this.checkotherdata = function () {
		}

		this.dataIsVaild = function()
    	{
			return true;
		}

		this.getTabledata = function () {
			// 提交接口subtable会用到的参数
			var data = {
				"ApplyLecturer":$("#ApplyLecturerLevelPromote_ApplyLecturer").val(),
				"ApplyLecturerid":$("#ApplyLecturerLevelPromote_ApplyLecturerid").val(),
				"ApplyProfessionalType":$("#ApplyLecturerLevelPromote_ApplyProfessionalType").val(),
				"ApplyProfessionalTypeid":$("#ApplyLecturerLevelPromote_ApplyProfessionalTypeid").val(),
				"ApplyLecturerLevel":$("#ApplyLecturerLevelPromote_ApplyLecturerLevelType").val(),
				"ApplyLecturerLevelid":$("#ApplyLecturerLevelPromote_ApplyLecturerLevelTypeid").val(),

				"remark": $("#ApplyLecturerLevelPromote_TextBox_Reason").val() 
    		};
    		return data;
		}

		this.getEmployeeID = function () {
			return "ApplyLecturerLevelPromote_EmployeeName";
		}

		this.getDepNameID = function () {
			return "ApplyLecturerLevelPromote_DepName";
		}

		this.clearTable = function () {
			this.InitTableInner(this.initdata);
    		this.clearoperbutton();
		}

		this.resizeDlg = function () {
			$("#" + this.ID).dialog("option", "width", getClientWidth() - 140);
    		$('#ApplyLecturerLevelPromote_productlisttable').setGridWidth(getClientWidth() - 140);
			ApplyLECLevel_tableoper.TableHisLog.resizeHislogTable("ApplyLecturerLevelPromotehislogarea", "ApplyLecturerLevelPromotehislogtable",getClientWidth()- 150);
		}
		this.getVaildGroupName = function () {
			return "ApplyLecturerLevelPromote_needcheck";
		}

		//设置表单数据
		this.getCreateEmployeeID = function () {
			return "ApplyLecturerLevelPromote_EmployeeName";
		}

		this.getCreateEmployeeDepID = function () {
			return "ApplyLecturerLevelPromote_DepName";
		}
		this.getEmployeeHiddenID = function () {
			return "ApplyLecturerLevelPromote_EmployeeNameid";
		}

		this.InitTableInner = function (data) {

			$("#ApplyLecturerLevelPromote_TextBox_Reason").val(data.remark); 
       		$("#ApplyLecturerLevelPromote_ApplyLecturer").val(data.ApplyLecturer);
       		$("#ApplyLecturerLevelPromote_ApplyLecturerid").val(data.ApplyLecturerid);
       		$("#ApplyLecturerLevelPromote_ApplyProfessionalType").val(data.ApplyProfessionalType);
			$("#ApplyLecturerLevelPromote_ApplyProfessionalTypeid").val(data.ApplyProfessionalTypeid);
			$("#ApplyLecturerLevelPromote_ApplyLecturerLevelType").val(data.ApplyLecturerLevel);
			$("#ApplyLecturerLevelPromote_ApplyLecturerLevelTypeid").val(data.ApplyLecturerLevelid);

			reloadjqgrid()

		}
		this.InitMenuState = function (data) {
		};
		this.getMenuItem = function () {
		}
		this.MenuSelectCallback = function (selectmenuid) {
		}
		this.InitTable = function (data) {

			$("#" + this.getCreateEmployeeID()).val(data["creater"]);
			$("#" + this.getCreateEmployeeDepID()).val(data["createdep"]);
			$("#" + this.getInitTimeID()).val(data["inittimie"]);

			this.InitTableInner(data);			
		}

	}

</script>
		