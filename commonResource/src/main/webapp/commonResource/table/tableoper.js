
var role_trainGoal = "trainGoal";
var role_trainClass = "trainClass";
var role_applyCourse = "applyCourse";
var role_videoStyle = "videoStyle";
var role_videoFile = "videoFile";
var role_applyTeacher = "applyTeacher";
var role_applyLecCourse = "applyLecCourse";
var role_applyLecCourseImg = "applyLecCourseImg";
var role_applyLecCourseType = "applyLecCourseType";
var role_applyLecCourseWf = "applyLecCourseWf";
var role_applyLecCoursePlan = "applyLecCoursePlan";
var role_applyImplePlan = "role_applyImplePlan";
var role_applyProjectPlan = "role_applyProjectPlan";
var role_applyQuestionnaireType = "role_applyQuestionnaireType";//培训问卷需求类型选择
var role_applyPersonalSuggestionType = "role_applyPersonalSuggestionType";    // 个人需求申请类型选择
var role_mulinput = "mulinput";
var role_quarters = "quarters";
var role_radio = "radio";
var role_checkbox = "checkbox";
var role_listbutton = "listbutton";
var role_employee = "employee";
var role_employee_autocomplete = "employee_autocomplete";
var role_inouttype_autocomplete = "inouttype_autocomplete";
var role_applyDeparment = "role_applyDeparment";
var role_applyOnlyTrainPlan = "role_applyOnlyTrainPlan";

var role_WorkCenter_autocomplete = "WorkCenter_autocomplete";
var role_productpath_autocomplete = "productpath_autocomplete";
var role_BOM_autocomplete = "BOM_autocomplete";
var role_product_autocomplete = "product_autocomplete";
var role_applyLecturerProfessionalType = "role_applyLecturerProfessionalType";
var role_applyLecturerLevelType = "role_applyLecturerLevelType";
var role_applyCompetition = 'applyCompetition'

var role_Dep = "Dep";
var role_singleinput = "singleinput";
var role_datetime = "datetime";
var role_fulldatetime = "fulldatetime";
var role_jqgrid = "jqgrid";
var role_selectjqgrid = "selectjqgrid";
var role_other = "other";
var role_attachment = "attachment";
var role_provide = "provide";
var role_othercontract = "othercontract";
var role_workclass = "workclass";
var role_fulledit = "fulledit";

var role_gz = "gz"; //印章字段
var role_FileType = "FileType";
var role_AccountSolution = "AccountSolution";
var role_AccountSolution_autocomplete = "AccountSolution_autocomplete";
var role_accountItem = "accountItem";

var role_accountItem_autocomplete = "accountItem_autocomplete";
var role_aim = "aim";
var role_checktool = "checktool";
var role_checkrank = "checkrank";
var role_initpopedom = "initpopedom";
var role_workresult = "workresult";
var role_mypoint = "mypoint";
var role_workresltcheck = "workresltcheck";
var role_checkpopedom = "checkpopedom";
var role_checkpoint = "checkpoint";
var role_resultpoint = "resultpoint";
var role_aim_Temp = "aim_Temp";
var role_checktool_Temp = "checktool_Temp";
var role_checkrank_Temp = "checkrank_Temp";
var role_initpopedom_Temp = "initpopedom_Temp";
var role_workresult_Temp = "workresult_Temp";
var role_mypoint_Temp = "mypoint_Temp";

var role_workresltcheck_Temp = "workresltcheck_Temp";
var role_checkpopedom_Temp = "checkpopedom_Temp";
var role_checkpoint_Temp = "checkpoint_Temp";
var role_resultpoint_Temp = "resultpoint_Temp";
var role_provide_autocomplete = "provide_autocomplete";
var role_chprovide_autocomplete = "chprovide_autocomplete";
var g_runInCs = "cs";

var g_runInPhone = "phone";
var g_runmode = g_runInCs; //运行环境，可选值有"cs":桌面"phone":手机

var role_FileProperty = "FileProperty";
var role_FileDocument = "FileDocument";
var role_accountin = "accountin"; //收入类型
var role_accountout = "accountout"; //收入类型
var role_account = "account"; //单位账号

var role_initemployee = "initemployee";
var role_inittime = "inittime";
var role_initdep = "initdep";
function openNextDealEmployeeDetail(target) {

	PostRequest("/mainFrame/workflow/getnextdealemployeedetail",
		function (data) {

			openNextSetDlg(eval(data["data"]));
		},
		{ "tableid": $(target).attr("rowid") });

}



function OpenArea(parentid, opertable) {
	this.parentid = parentid;
	this.orgparengid = parentid.substring(1);

	var operAreaControlWorkMode;
	var operAreaControlIsShow = false;
	var filtertype; // 选择员工的过滤条件
	this.opertable = opertable;
	// ////////forphone/////////////
	this.bshow = true;
	this.type;
	this.tableid;
	// //////////end

	this.inittype = function (optinary) {

		var $type = $("#OpenAreaPagetype");
		$type.html("");

		$.each(optinary, function (index, value) {

			$(value).appendTo($type);
		});

		$type.selectmenu("refresh");

		// $type.unbind("change");
		$type.bind("change", function () {

			{
				$(".oper_change_value_group").hide();
			}

		});

	}

	this.showOperAreaControl = function (beShow, type, tableid) {

		var that = this;
		var $jqxMenu = null;

		if ($(this.parentid + "_menu").length == 1) {

			$jqxMenu = $(this.parentid + "_menu");
			$jqxMenu.jqxMenu('disable', that.orgparengid + '_oper', true);
			$jqxMenu.jqxMenu('disable', that.orgparengid + '_init', true);
			$jqxMenu.jqxMenu('disable', that.orgparengid + '_agree', true);
			$jqxMenu.jqxMenu('disable', that.orgparengid + '_disagree', true);
			$jqxMenu.jqxMenu('disable', that.orgparengid + '_delete', true);


		}
		this.bshow = beShow;
		this.type = type;
		this.tableid = tableid;

		{

			if (beShow) {
				$jqxMenu.jqxMenu('disable', that.orgparengid + '_oper', false);

				$(parentid + " .operarea").removeClass("hidectrl");



				$(parentid + " .operarea").show();
				$(parentid + " .reason").val("");
				this.operAreaControlIsShow = true;
				$(parentid + " input[name='opertype']").each(
					function (index, value) {
						value.checked = false;
					});
				$(parentid + " .reagree").hide();

				if (type == 1) { // 制单
					$(parentid + " .apply").hide();
					$(parentid + " .init").show();
					$jqxMenu.jqxMenu('disable', that.orgparengid + '_init', false);

					$(parentid + " .oper_delete").hide();

				} else if (type == 3) {// 重新制单
					$(parentid + " .apply").hide();
					$(parentid + " .init").show();
					$jqxMenu.jqxMenu('disable', that.orgparengid + '_init', false);
					$jqxMenu.jqxMenu('disable', that.orgparengid + '_delete', false);
				} else if (type == 4) {// 反审核

				} else if (type == 2) {// 审核

					$(parentid + " .init").hide();
					$(parentid + " .apply").hide();

					PostRequest(
						"/mainFrame/workflow/queryoperlist",
						function (data) {

							$(parentid + " .oper_reason").show();
							if (data["oper_argee"]) {
								$(parentid + " .oper_argee").show();
								$jqxMenu.jqxMenu('disable',
									that.orgparengid + '_agree', false);



							}



							if (data["oper_disagree"]) {
								$(parentid + " .oper_disagree").show();
								$jqxMenu.jqxMenu('disable',
									that.orgparengid + '_disagree', false);
							}


							if (data["oper_reagree"]) {
								$(parentid + " .reagree").show();
								$jqxMenu.jqxMenu('disable',
									that.orgparengid + '_reagree', false);
							}

							if (data["oper_sub"]) {
								$(parentid + " .oper_sub").show();
								$jqxMenu.jqxMenu('disable',
									that.orgparengid + '_init', false);
							}
							if (data["oper_delete"]) {
								$(parentid + " .oper_delete").show();
								$jqxMenu.jqxMenu('disable',
									that.orgparengid + '_delete', false);
							}
							if (data["oper_change"]) {

								$(parentid + " .oper_change").show();
								$(parentid + " .oper_change").unbind(
									"change");

								$(parentid + " .oper_change_value").show();

								$(parentid + " .oper_change_value").unbind(
									"click");

								$(parentid + " .oper_change_value").val("");
								$(parentid + " .oper_change_valueid").val(
									"");
								$(parentid + " .oper_change_value")
									.click(
										function () {

											OpenselecteEmployee(
												function (
													selected) {

													$(
														parentid
														+ " .oper_change_value")
														.val(
															selected["name"]);
													$(
														parentid
														+ " .oper_change_valueid")
														.val(
															selected["id"]);

												},
												null,
												true,
												$(
													parentid
													+ " .oper_change_valueid")
													.val()
													.split(
														","),
												$(
													parentid
													+ " .oper_change_value")
													.val()
													.split(
														","));

										});

							}

							$(".oper_change_group").hide();
							$(parentid + " .operarea input[type='radio']")
								.unbind("click");

							$(parentid + " .operarea input[type='radio']")
								.click(
									function () {

										if ($(this).hasClass(
											"oper_change")) {
											$(".oper_change_group")
												.show();
										} else {
											$(".oper_change_group")
												.hide();
										}
									});

						}, {
						"tableid": tableid
					});
				} else {

					//$jqxMenu.jqxMenu('disable', that.orgparengid + ''+getLanguage('4000_07')+'', true);
				}
			} else {

				$(parentid + " .operarea").hide();
				this.operAreaControlIsShow = false;
			}
		}

	}

	/*
	 * 设置工作模式 mode:0 --- 制单 1 --- 审批 2 --- 浏览
	 */

	var OperType;
	var NextEmployeeID;
	var candealtable = false;

	// 获取操作路由选择结果
	this.operAreaControl_getOperResult = function () {

		var data = null;
		$(parentid + " input[name='opertype']").each(function (index, value) {

			if (value.checked) {

				data = $(value).val();
			}

		});

		if (data == null) {
			return null;
		}
		var ret = {
			"oper": data,
			"desc": $(parentid + " .reason").val()
		};

		return ret;

	}

}

function TableHisLog(parentid) {

	this.histableid = null;

	this.clearhislogdata = function (parentid, id) {

		$('#' + parentid + " #" + id).jqGrid("clearGridData");

	}

	this.setTableid = function (parentid, id, tableid, tabletype) {

		$('#' + parentid + ' #' + id).jqGrid('appendPostData', {
			"tableid": tableid,
			"TableType": tabletype
		});
		$('#' + parentid + ' #' + id).jqGrid('setGridParam', {
			datatype: 'json'
		}).trigger('reloadGrid');

	}

	this.resizeHislogTable = function (parentid, id, width) {

		{
			$("#" + parentid + ' #' + id).setGridWidth(
					/* size.width - 45 */width);
		}
	}
	this.InitHislogTable = function (parentid, id) {
		this.histableid = id;

		$("#" + parentid + " .hislogtable").attr("id", id);
		$("#" + parentid + ' #' + id).jqGrid(
			{
				width: 500,
				url: '/mainFrame/workflow/tablehislog',
				datatype: 'local',
				mtype: 'post',
				postData: {
					"querycolumn": JSON.stringify(['name', 'dealtime',
						'OperName', 'dealresoult', 'Des']),
					"idcolumn": "dealtime"
				},

				colNames: ['' + getLanguage('auto_1205') + '', '' + getLanguage('auto_1206') + '', '' + getLanguage('auto_1207') + '', '' + getLanguage('auto_1208') + '', '' + getLanguage('auto_1209') + ''],
				colModel: [{
					name: 'name',
					index: 'name',
					editable: true,
					sortable: false,
					width:130,
				}, {
					name: 'dealtime',
					index: 'dealtime',
					editable: true,
					sortable: false,
					width:150,
				}, {
					name: 'OperName',
					index: 'OperName',
					editable: true,
					sortable: false,
					width:120,
				}, {
					name: 'dealresoult',
					index: 'beforeKeeperDep',
					editable: true,
					sortable: false,
					width:120,
				}, {
					name: 'Des',
					index: 'Des',
					editable: true,
					sortable: false,
					width:300,
					formatter : function(cellvalue,options, rowObject) {

						var Func = "onclick=openDetailDes(this)";
						var txt = cellvalue || ''
						return "<span style='color:#337ab7;cursor: pointer' " + Func + " text= '" + cellvalue + "' >"+txt+"</span>";
					}
				}],
				pager: '#' + parentid + ' #' + id + '_nav',
				onSelectAll: function (aRowids, status) {
				},
				loadComplete: function () {
				},
				sortname: "dealtime",
				sortorder: "desc"
			});

	}

}

function openDetailDes(target) {
	let txt = $(target).attr('text')
	OpenBigMsgDlg(txt,function () {
		
	},{title:''+getLanguage('auto_1209')})
}

function initOperArea(id) {

	var content =

		'<fieldset class="operarea" style="width:100%;margin:0px;padding:0px; border-width:0px !important">'
		+ '    <legend style="font-size:16px">' + getLanguage('auto_1210') + '</legend>'
		+

		'  <table>'
		+

		'    <tr>'
		+ '     <td>'
		+ '     <span> ' + getLanguage('4000_07') + ': &nbsp &nbsp</span>'
		+

		'   <span class="init oper_sub">' + getLanguage('submit') + '</span> <input type="radio" name="opertype" class="init oper_sub" value="init" />'
		+ '<span class="apply oper_argee">' + getLanguage('agree') + '</span> <input type="radio" name="opertype" class="apply oper_argee" value="agree" />'
		+ '  <span class="apply oper_disagree">' + getLanguage('disagree') + '</span> <input type="radio" name="opertype" class="apply oper_disagree" value="disagree" />'
		+ '   <span class="apply oper_check"> ' + getLanguage('auto_1211') + '</span> <input type="radio" name="opertype" class="apply oper_check" value="check" />'
		+ '  <span class="apply oper_save">' + getLanguage('auto_1212') + '</span>    <input type="radio" name="opertype" class="apply oper_save" value=""+getLanguage("auto_1212")+"" />'
		+

		'   <span class="init oper_delete">' + getLanguage('delete') + '</span>   <input type="radio" name="opertype" class="init oper_delete" value="delete" />'
		+ '   <span class="apply oper_change">'
		+

		'   <input name="oper_change_value" class="oper_change_group TextBoxStyle oper_change_value required needbrow" type="text" readonly="readonly" />'
		+ '  <span style="color:red" class="oper_change_group">*</span> <input class="oper_change_group oper_change_valueid TextBoxStyle required needbrow" type="hidden" />'
		+ '    </span>'
		+

		'  <span class="reagree oper_reagree">' + getLanguage('auto_1213') + '</span> <input type="radio" name="opertype" class="reagree oper_reagree" value=""+getLanguage("auto_1213")+"" />'
		+

		'   </td>'
		+ '  </tr>'
		+ '  </table>'
		+ '<table border="0" cellspacing="0" cellpadding="0" width="100%" class="apply oper_reason reagree">'
		+

		' <tr>'
		+ '  <td style="width: 5%">'
		+ '    <span>' + getLanguage('auto_1214') + ':</span>'
		+ '  <td>'
		+ '    <textarea class="reason" rows="4" cols="75" style="width:100%"></textarea>'
		+ '  </td>' + '  </tr>' +

		'</table>' + '</fieldset>';

	$("#" + id).after($(content));

}

function SimpleTableOper(tableoperdlgid) {
	this.option;
	this.opermode;

	this.needsign = "0";
	this.caneditcfg; // 本次审批活动中，可编译字段

	// 申请人ID

	this.getApplyEmployeeCtrlID = function () {
		return "";
	}
	// 申请部门ID

	this.getApplyDepCtrlID = function () {
		return "";
	}

	// 单据日期
	this.getTableDateCtrlID = function () {
		return "";
	}

	if (typeof (tableoperdlgid) != 'undefined') {

		this.TableHisLog = new TableHisLog(tableoperdlgid);
		this.OperAreaOperArea = new OpenArea("#" + tableoperdlgid, this);
	}
	// 自定义模版的容器div id
	this.getcustompartid = function () {
		return null;
	}

	// 返回自定义模版配置
	this.getcustompartcfgdata = function () {
		return "";
	}
	this.clearTable = function () {
	}

	this.resetcustompartvalue = function (data) {
	}
	// 获取自定义模版值
	this.getcustompartdata = function (parentid) {
	}

	this.MenuSelect = function (menuid) {

		if (menuid == this.ID + "" + getLanguage("auto_622") + "") {

			this.tableid = null;
			this.mode = 0;
			this.OpenDlg(this.tableid);
			return;
		}
		if (menuid == this.ID + "_init" || menuid == this.ID + "_agree"
			|| menuid == this.ID + "_disagree" || menuid == this.ID + "_delete" ||

			menuid == this.ID + "_save") {
			var that = this;
			ShowLoading();
			setTimeout(function () {
				that.OkCallback($(that), that, {
					"oper": $("#" + menuid).attr("id").split("_")[1],
					"desc": $("#" + that.ID + " .operarea .reason").val(),
					"employeeidlist": $("#oper_change_valueid").val()
				});
				HidenLoading();
			}, 10)
			return;
		}

		this.MenuSelectCallback(menuid);

	}

	this.open = function (operation) {

		this.option = operation;
		this.mode = operation["mode"]; // 0表示制定, 1表示审批,
		this.tableid = operation["tableid"]; // 表单编号
		this.tabletype = operation["tabletype"];
		this.content = operation["content"];
		this.actionStartId = operation["actionStartId"];
		/*
		 * if(typeof(operation["callback"]) == 'string') { this.OkCallbackForOut =
		 * eval(operation["callback"]); } else
		 */
		{
			this.OkCallbackForOut = operation["callback"]; // 通知外部表单已被正确提交
		}

		this.initdata = operation["initdata"];

		if (!this.isinitmenu) {
			this.isinitmenu = true;

			var menuItem = this.getOperMenuItem();

			menuItem = menuItem.concat(this.getMenuItem());

			if (menuItem != null) {

				$("#" + this.ID).before(
					"<div   id='" + this.ID + "_menu" + "'></div>");


				$("#" + this.ID + "_menu").jqxMenu({
					width: "99%",
					height: 35,
					source: menuItem,
					theme: "light"
				}).on('itemclick', function (event) {

					{

						tableoper.MenuSelect($(event.args).attr("id"));
					}
				});
			}

		}

		this.OpenDlg(operation["tableid"]);

	}

	this.clearoperbutton = function () {

		var that = this;
		$("#" + this.ID).dialog("option", "buttons", [

			{

				text: "" + getLanguage("0000_ok") + "",//课程申请单的确认
				"class": "btn btn-primary btn-minier",
				click: function () {
					var _this = this;
					ShowLoading();
					setTimeout(function () {
						if (that.OkCallback($(_this), that)) {

							$(_this).dialog("close");
						}
						HidenLoading();
					}, 10)

				}

			},

			{
				"class": "btn btn-defalut btn-minier",
				text: "" + getLanguage("0000_close") + "",
				click: function () {
					$(this).dialog("close");
				}
			}]);

	}
	// 设置打印数据
	this.SetPrintData = function () {
	};
	this.initoperbutton = function (that) {
		// let _that = this
		$("#" + this.ID).dialog("option", "buttons", [
			{

				text: "" + getLanguage("0000_ok") + "",
				"class": "btn btn-primary btn-minier",
				click: function () {
					ShowLoading();
					var _this = this;
					setTimeout(function () {
						if (that.OkCallback($(_this), that)) {
							$(_this).dialog("close");
							// if(_that.ID === 'ApplyAddCourseTable'){
							// 	reloadjqgrid();
							// }

						}
						HidenLoading();
					}, 10)
				}

			},

			{
				"class": "btn btn-defalut btn-minier",
				text: "" + getLanguage("0000_close") + "",
				click: function () {
					$(this).dialog("close");
					// if(_that.ID === 'ApplyAddCourseTable'){
					// 	reloadjqgrid();
					// }
				}
			}]);

	}

	this.bedittable = true; // 是否可编译表内容
	this.gethislogparentid = function () {

	}
	this.gethislogtableid = function () {

	}
	this.initRules = function () {
	};

	this.init = function () {
		this.initRules();
	}
	this.wfid;
	this.ID = tableoperdlgid;
	this.mode; // 0表示制定, 1表示审批,
	this.tableid; // 表单编号
	this.tabletype;
	this.actionid = "";
	this.version = "";
	this.content; // 表单内容
	var tableid = this.tableid;
	var tabletype = this.tabletype;
	var getTabledata = this.getTabledata;

	this.getVaildGroupName = function () {
		return "";

	}
	this.checkotherdata = function () {
		return true;
	}
	this.getjqGridBussionId = function () {
		return null;
	};
	this.dataIsVaild = function () {

		if (this.getVaildGroupName() == "") {
			return true;
		}

		var bRet = true;

		$("." + this.getVaildGroupName()).each(function (index, element) {
			if (!$(element).valid()) {
				bRet = false;
			}
		});

		if (!bRet) {
			return false;
		}

		return this.checkotherdata();
	}

	this.canCloseDlg = function () {
		return false;
	}

	this.initTableOperBase = function (data) {

		this.iniTableOther(data);

	}
	// 表单生效
	this.TableIsOK = function (tableid) {
	}

	this.iniTableOther = function (data) {

	}

	this.reloadtabledata = function (ret) {

		this.tableid = ret["tableid"];
		this.mode = 1;
		this.OpenDlg(this.tableid);

		if (this.OkCallbackForOut != null
			&& typeof this.OkCallbackForOut != 'undefined') {

			this.OkCallbackForOut();
		}

	}
	this.opendialog = function () {

		if (typeof (this.isClose) != 'undefined') {

			if (tableoper.isClose) {
				$("#" + this.ID).dialog("open");
			}
		} else {
			$("#" + this.ID).dialog("open");
		}
	}
	// 返回菜单项
	this.getMenuItem = function () {
		return [];
	}
	// 设置菜单选中回调
	this.MenuSelectCallback = function (ret) {
	}
	this.getOperMenuItem = function () {

		return [{
			label: "" + getLanguage("4000_07") + "",
			id: this.ID + "_oper",
			expanded: true,
			items: [
				//{
				//label : ""+getLanguage("auto_622")+"",
				//	"id" : this.ID + "_init"
				//	},
				{
					label: "" + getLanguage("submit") + "",
					"id": this.ID + "_init"
				}, {
					label: "" + getLanguage("agree") + "",
					"id": this.ID + "_agree"
				}, {
					label: "" + getLanguage("disagree") + "",
					"id": this.ID + "_disagree"
				}, {
					label: "" + getLanguage("delete") + "",
					"id": this.ID + "_delete"
				}



			]
		}

		];

	}
	this.subtable = function (requestParam) {
		var that = this;
		PostRequest("/mainFrame/workflow/subtable", function (data) {
			HidenLoading();
			if (data["result"] == "Failed") {


				if (data["param"] == "neednext") {

					OpenSelectNextEmployeeDlg(function (next) {

						requestParam["nextdeal"] = next;

						PostRequest("/mainFrame/workflow/subtable", function (result) {
							HidenLoading();
							if (result["result"] == "Failed") {
								OpenMsgDlg(result["param"]);
							} else {
								{

									// $("#" + that.ID).dialog("close");
									that.reloadtabledata(result);

								}

								openNextSetDlg(result["pending"]);
							}
						}, requestParam);

					});
				} else {
					OpenMsgDlg(data["param"]);
				}
			} else {
				{
					// $("#" + that.ID).dialog("close");
					that.reloadtabledata(data);
				}

				if (!IsNull(data["TableIsOk"])) {
					that.TableIsOK(data["tableid"]);
				}

				if (operresult["oper"] == "" + getLanguage("auto_1217") + "") {
					OpenMsgDlg("" + getLanguage("auto_1218") + "");
				} else {
					openNextSetDlg(data["pending"]);
				}
			}
		}, requestParam);
	}
	this.OkCallback = function (dlg, that, oper) {

		var operresult = null;

		if (typeof (oper) == 'undefined') {
			operresult = this.OperAreaOperArea.operAreaControl_getOperResult();
		} else {
			operresult = oper;
		}

		if (operresult == null) {

			if (this.OperAreaOperArea.operAreaControlIsShow) {

				OpenMsgDlg("" + getLanguage("auto_1215") + "");
				return false;
			} else {
				return true;
			}

		}
		if (operresult["oper"] != "disagree" && operresult["oper"] != "delete" && operresult["oper"] != "check") {

			if (this.canCloseDlg()) {
				return false;
			}


			if ($("." + this.getVaildGroupName()).length > 0 && !$("." + this.getVaildGroupName()).valid()) {//验证失败标识	
				OpenMsgDlg(getLanguage('auto_1453'))
				return false;
			}

			if (!that.dataIsVaild()) {
				return false;
			}
		}
		var tabledata = null;
		var requestParam = null;

		tabledata = tableoper.getTabledata();

		if (!IsNull(tabledata) && tabledata == 'CheckFalseTag') {//验证失败标识
			return false;
		}

		var varcustompartdata = tableoper.getcustompartdata(tableoper
			.getcustompartid());

		if (varcustompartdata != null) {
			tabledata["custompartdata"] = (varcustompartdata["data"]);
			tabledata["custompartrole"] = (varcustompartdata["role"]);
		}

		if (tableoper.mode == 0) {

			requestParam = {
				"version": "-1",
				"actionStartId": this.actionStartId,
				"typeid": "ffff",
				"TableType": tableoper.tabletype,
				"wfid": tableoper.wfid,
				"tableno": $("[role='tableid']", $("#" + tableoper.ID)).val()
			};
			if (operresult != null) {
				requestParam["oper"] = operresult["oper"];
				requestParam["operdesc"] = operresult["desc"];
			}
			if (requestParam["oper"] == "save") {
				requestParam["oper"] = "" + getLanguage("auto_1216") + "";
			}
			$.each(tabledata, function (key, value) {

				requestParam[key] = value;
			});
		} else if (tableoper.mode == 1) {

			requestParam = {
				"version": tableoper.version,
				"typeid": tableoper.tableid,
				"TableType": tableoper.tabletype,
				"oper": operresult,
				"wfid": tableoper.wfid
			};

			if (operresult != null) {
				requestParam["oper"] = operresult["oper"];
				requestParam["operdesc"] = operresult["desc"];
				requestParam["employeeidlist"] = operresult["employeeidlist"];
			}
			$.each(tabledata, function (key, value) {
				requestParam[key] = value;
			});

		}

		requestParam["ApplyEmployeeID"] = "";
		if (!IsNull(tableoper.getApplyEmployeeCtrlID())) {
			requestParam["ApplyEmployeeID"] = $(
				"#" + tableoper.getApplyEmployeeCtrlID() + "id").val();
		}

		requestParam["ApplyDepID"] = "";
		if (!IsNull(tableoper.getApplyDepCtrlID())) {
			requestParam["ApplyDepID"] = $(
				"#" + tableoper.getApplyDepCtrlID() + "id").val();
		}

		requestParam["TableDate"] = "";
		if (!IsNull(tableoper.getTableDateCtrlID())) {
			requestParam["TableDate"] = $("#" + tableoper.getTableDateCtrlID())
				.val();
		}

		if (that.needsign == "1") {
			OpenSignDlg(function (signUrl) {
				requestParam["signUrl"] = signUrl;

				that.subtable(requestParam);

			}, null, { title: getLanguage('z_0756') });
		}
		else {
			that.subtable(requestParam);
		}




		return false;

	}
	var tableoper = this;
	if (typeof (tableoperdlgid) != 'undefined') {
		{

			$("#" + this.ID).dialog({
				autoOpen: false,
				width: getClientWidth() - 100,
				maxHeight: getClientHeight(),
				modal: false,
				appendTo: "form",
				closeText: "" + getLanguage("0000_close") + "",
				closeOnEscape: true,
				open: function () {

					tableoper.isClose = false;

					$(this).bind("keypress.ui-dialog", function (event) {

						if (event.keyCode == $.ui.keyCode.ENTER) {

							if (event.target.tagName == "TEXTAREA") {
								event.stopPropagation();
								return true;
							}

							return false;

						}
					});
				},

				buttons: [{
					text: "" + getLanguage("0000_ok") + "",
					"class": "btn btn-primary btn-minier",
					click: function () {
						ShowLoading();
						setTimeout(function () {
							if (tableoper.OkCallback($(this), tableoper)) {

								// $(this).dialog("close");
							}
							HidenLoading();
						}, 10)
					}

				}, {
					text: "" + getLanguage("0000_close") + "",
					"class": "btn btn-default btn-minier",
					click: function () {
						$(this).dialog("close");
					}

				},]

				,
				close: function () {

					tableoper.isClose = true;
				}
			});

		}
	}
	this.isinitmenu = false;
	this.isClose = true;
	this.OpenCurWFDlg = function () {
		TableCurWF_InitDraw(tableoper.tabletype, tableoper.tableid,
			this.actionid);
	}
	this.otherresize = function () {
	}
	$("#" + this.ID).on("dialogresize", function (event, ui) {

		tableoper.otherresize();

	});
	this.getInitTimeID = function () {

		return null;
	}
	this.resizeDlg = function () {

	}
	// 返回表单中附件对象
	this.getattachmentobj = function (id)// 通过附件id,返回附件对象
	{
		return null;
	}
	this.caneditforstep; // 保存每一个阶段的可编辑字段为为提交时的验证用
	this.fieldvaludchange = function (id) {
	}


	// 控件对象值变化回调
	this.initctrlstate = function (mode) {
		{
			var that = this;

			ShowLoading();

			SendRequest("/mainFrame/workflow/queryeditfieldbytableStep", function (data) {
                

				data["canedit"] = eval(data["canedit"]);
				that.needsign = data["needsign"];

				HidenLoading();

				that.caneditforstep = [];
				data["field"] = eval(data["field"]);
				$.each((data["field"]), function (index, value) {

					var $temp = $("#" + value["ctrlid"]);

					if ($temp.length == 0) {//对象不存在则跳出当前循环
						return true;
					}

					var param = null;
					if (value["param"] != "" && value["param"] != null && typeof (value["param"]) != 'undefined') {

						param = value["param"];
					}
					if (value["role"] == role_datetime) {



						{

							//$temp.attr("readonly", "readonly").datepicker("destroy");
							$temp.attr("disabled", "disabled");
						}




						if (that.mode == 0) {
							$temp.val("");

							if (param != null && typeof (param["curdate"]) != "undefined") {


								if (param["curdate"]) {
									var date = new Date();
									$temp.val(formatDataEx(date, "yyyy-MM-dd"));
								}
								if (param["bussiondate"]) {

									$temp.val(GetBussionDate());
								}
							}
						}



					}
					if (value["role"] == role_fulldatetime) {
						if (g_runInPhone == g_runmode) {
							$temp.removeAttr("data-field");
							$temp.removeAttr("data-format");

						}
						else {

							$temp.attr("readonly", "readonly").datetimepicker("destroy");
						}
						if (that.mode == 0) {
							$temp.val("");
						}

					}
					if (value["role"] == role_attachment) {


						if (that.getattachmentobj(value["ctrlid"]) != null) {
							that.getattachmentobj(value["ctrlid"]).attachmentmode(1);
							if (that.mode == 0) {
								that.getattachmentobj(value["ctrlid"]).setuplaodctrl([]);
							}
						}
						return true;
					}
					if (value["role"] == role_checkbox) {
						$temp.attr("disabled", "disabled");

						$("#" + value["ctrlid"] + "_required").hide();
						if (that.mode == 0) {

							$temp.prop({ checked: false });

						}

						return true;
					}
					if (value["role"] == role_singleinput ||

						value["role"] == role_mulinput || value["role"] == role_applyLecCourse
					) {
						$temp.attr("readonly", "readonly");

						if (value["role"] == role_applyLecCourse) {
							$('#' + value["ctrlid"] + "Btn").unbind("click");
						}

						if (that.mode == 0) {
							$temp.val("");
							if (value["role"] == role_applyLecCourse) {
								$('#' + value["ctrlid"]).val("");
								$('#' + value["ctrlid"] + "id").val("");
							}

						}

					}
					if (value["role"] == role_jqgrid) {
						$('#' + value["ctrlid"]).attr("canedit", "false");
						if (g_runmode == g_runInCs) {
							$("#add_" + value["ctrlid"]).hide();
							$("#edit_" + value["ctrlid"]).hide();
							$("#del_" + value["ctrlid"]).hide();


							if (that.mode == 0) {

								$('#' + value["ctrlid"]).jqGrid("clearGridData");

							}
						}
						else {
							$("." + value["ctrlid"] + "_add").hide();
							$("." + value["ctrlid"] + "_edit").hide();
							$("." + value["ctrlid"] + "_del").hide();
							$("#" + value["ctrlid"]).attr("mode", "readonly");
							if (that.mode == 0) {

								$('#' + value["ctrlid"] + " ul").html("");
								$('#' + value["ctrlid"] + " ul").listview("refresh");
							}

						}

						return true;

					}
					if (value["role"] == role_selectjqgrid) {
						if (g_runmode == g_runInCs) {
							if (that.mode == 0) {

								$('#' + value["ctrlid"]).jqGrid("clearGridData");
							}
						}
						else {
							$("." + value["ctrlid"] + "_add").hide();
							$("." + value["ctrlid"] + "_edit").hide();
							$("." + value["ctrlid"] + "_del").hide();
							$("#" + value["ctrlid"]).attr("mode", "readonly");

							if (that.mode == 0) {

								$('#' + value["ctrlid"] + " ul").html("");
								$('#' + value["ctrlid"] + " ul").listview("refresh");
							}

						}

						return true;
					}
					if (value["role"] == role_listbutton) {


						if (g_runmode == g_runInPhone) {
							$temp.selectmenu("disable");
						}
						else {
							$temp.attr("disabled", "disabled");
						}



						if (that.mode == 0) {

							setSelectIndexByIndex(value["ctrlid"], 0);

							that.fieldvaludchange(value["ctrlid"]);
						}


						return true;
					}
					else if (value["role"] == role_radio) {

						$("input[type=radio][name=" + value["ctrlid"] + "]").attr("disabled", "disabled");
						$("#" + value["ctrlid"] + "_required").hide();
						if (that.mode == 0) {

							//$temp.prop({ checked: false });

						}

						return true;

					}



					if (value["role"] == role_employee) {

						$temp.unbind("click");
						if (that.mode == 0) {

							$('#' + value["ctrlid"]).val("");
							$('#' + value["ctrlid"] + "id").val("");
							if (typeof (param["refdepid"]) != 'undefined') {
								$("#" + param["refdepid"]).val("");
								$("#" + param["refdepid"] + "id").val("");
							} if (typeof (param["refquarterid"]) != 'undefined') {
								$("#" + param["refquarterid"]).val("");
							}

							if (typeof (param["refcominid"]) != 'undefined') {
								$("#" + param["refcominid"]).val("");
							}



						}
					}
					//初始化输入框点击事件等
					if (value["role"] == role_trainGoal || value["role"] == role_trainClass || value["role"] == role_applyCourse || value["role"] == role_videoStyle || value["role"] == role_videoFile || value["role"] == role_applyTeacher ||
						value["role"] == role_applyLecCourseImg || value["role"] == role_applyLecCourseType || value["role"] == role_applyLecCourseWf || value["role"] == role_applyLecCoursePlan || value["role"] == role_applyDeparment ||
						value["role"] == role_applyImplePlan || value["role"] == role_applyProjectPlan || value["role"] == role_applyOnlyTrainPlan ||
						value["role"] == role_applyQuestionnaireType || value["role"] == role_applyPersonalSuggestionType ||value["role"] ==role_applyLecturerLevelType || value["role"] ==role_applyLecturerProfessionalType) {

						if (value["role"] == role_videoFile) {
							$temp.attr("candelfile", "false");
							$('#' + value["ctrlid"] + "Btn").unbind("click");
						}

						if (value["role"] == role_applyLecCourseImg) {
							$('#' + value["ctrlid"]).attr("disabled", "disabled");
						}

						$temp.unbind("click");
						if (that.mode == 0) {

							$('#' + value["ctrlid"]).val("");
							$('#' + value["ctrlid"] + "id").val("");
						}
					}

					if (value["role"] == role_employee_autocomplete) {
						$("#" + value["ctrlid"]).attr("readonly", "readonly");
						$('#' + value["ctrlid"] + "_b").unbind("click");
						if (that.mode == 0) {

							$('#' + value["ctrlid"]).val("");
							$('#' + value["ctrlid"] + "id").val("");
							if (typeof (param["refdepid"]) != 'undefined') {
								$("#" + param["refdepid"]).val("");
								$("#" + param["refdepid"] + "id").val("");
							} if (typeof (param["refquarterid"]) != 'undefined') {
								$("#" + param["refquarterid"]).val("");
							}

							if (typeof (param["refcominid"]) != 'undefined') {
								$("#" + param["refcominid"]).val("");
							}
						}
					}
					if (value["role"] == role_fulledit) {

						if (that.mode == 0) {

							KindEditor.remove("#Note_context");
							Noteeditor = KindEditor.create("#Note_context", {
								allowFileManager: true,
								filterMode: false,
								items: [

									'source', '|', 'undo', 'redo', '|', 'preview', 'print', 'template', 'code', 'cut', 'copy', 'paste',
									'plainpaste', 'wordpaste', '|', 'justifyleft', 'justifycenter', 'justifyright',
									'justifyfull', 'insertorderedlist', 'insertunorderedlist', 'indent', 'outdent', 'subscript',
									'superscript', 'clearhtml', 'quickformat', 'selectall', '|', 'fullscreen', '/',
									'formatblock', 'fontname', 'fontsize', '|', 'forecolor', 'hilitecolor', 'bold',
									'italic', 'underline', 'strikethrough', 'lineheight', 'removeformat', '|',
									'table', 'hr', 'emoticons', 'pagebreak',
									'anchor', 'link', 'unlink'
								]
							});
							Noteeditor.html("");
						}
						else {
							that.getattachmentobj(value["ctrlid"]).readonly(true);
						}
					}


					if (
						value["role"] == role_quarters ||
						value["role"] == role_Dep ||
						value["role"] == role_workclass

					) {
						$temp.unbind("click");
						if (that.mode == 0) {

							$('#' + value["ctrlid"]).val("");
							$('#' + value["ctrlid"] + "id").val("");
						}
					}
					$temp.removeClass(that.getVaildGroupName());
					$("#" + value["ctrlid"] + "_required").remove();
				});

				if (mode == 1) {
					data["canedit"] = data["field"];
				}
				else if (mode == 2) {
					that.initctrlstateinner(data);
					return;
				}
				that.caneditforstep = data["canedit"];

				$.each(data["canedit"], function (index, value) {

					var $temp = $("#" + value["ctrlid"]);

					if ($temp.length == 0) {//对象不存在则跳出当前循环
						return true;
					}


					var param = null;
					if (value["param"] != "" && value["param"] != null && typeof (value["param"]) != 'undefined') {

						param = value["param"];
					}

					if (value["role"] == role_attachment) {
						if (that.getattachmentobj(value["ctrlid"]) != null) {
							that.getattachmentobj(value["ctrlid"]).attachmentmode(0);
						}
					}




					if (value["role"] == role_fulledit) {


						that.getattachmentobj(value["ctrlid"]).readonly(false);


					}
					if (value["role"] == role_checkbox) {
						$temp.removeAttr("disabled");

						if (value["required"] == "0000_required") {
							$("#" + value["ctrlid"] + "_required").show();

						}
						return true;
					}
					else if (value["role"] == role_radio) {

						$("input[type=radio][name=" + value["ctrlid"] + "]").removeAttr("disabled");
						if (value["required"] == "0000_required") {
							$("#" + value["ctrlid"] + "_required").show();

						}
						return true;

					}


					if (value["role"] == role_listbutton) {

						{
							$temp.removeAttr("disabled");

							$temp.change(function () {
								that.fieldvaludchange(value["ctrlid"]);
							});
						}



						return true;
					}

					if (value["role"] == role_datetime) {

						{
							$temp.removeAttr("disabled");
							$temp.removeAttr("readonly").datepicker({
								changeMonth: true,
								changeYear: true,
								yearRange: "c-70:c+20", showWeek: true
							});
						}

					}

					if (value["role"] == role_fulldatetime) {
						{


							$temp.removeAttr("readonly").datetimepicker({
								onClose: function () {
									that.fieldvaludchange(value["ctrlid"]);


								}
							});
						}
					}


					if (value["role"] == role_jqgrid) {
						{
							$('#' + value["ctrlid"]).attr("canedit", "true");
							$("#add_" + value["ctrlid"]).show();
							$("#edit_" + value["ctrlid"]).show();
							$("#del_" + value["ctrlid"]).show();
						}


						return true;

					}
					if (value["role"] == role_attachment) {
						return true;
					}
					if (value["role"] == role_selectjqgrid) {



						return true;
					}

					if (value["role"] == role_employee_autocomplete) {


						$("#" + value["ctrlid"]).removeAttr("readonly");
						if (param != null && typeof (param["curemployee"]) != 'undefined') {
							if (param["curemployee"] && ($temp.val() == "" || typeof ($temp.val()) == 'undefined')) {


								$temp.val(getEmployeeName());
								$("#" + value["ctrlid"] + "id").val(getEmployeeId());

								if (typeof (param["refdepid"]) != 'undefined') {
									$("#" + param["refdepid"]).val(getdepmarent());
									$("#" + param["refdepid"] + "id").val(getdepmarentid());
								}



								if (typeof (param["refquarterid"]) != 'undefined') {
									$("#" + param["refquarterid"]).val(getquarters());
								}
								if (typeof (param["refcominid"]) != 'undefined') {
									$("#" + param["refcominid"]).val(getcomin());
								}


								that.fieldvaludchange(value["ctrlid"]);

							}
						}
						autoComplete($("#" + value["ctrlid"]),
							"/server/AjaxEmployeeServer.aspx?oper=queryEmployeeautocomplete", null,
							function (rightitem) {

								if (rightitem == null) {

									$("#" + value["ctrlid"]).val("");
									$("#" + value["ctrlid"] + "id").val("");

									if (typeof (param["refdepid"]) != 'undefined') {
										$("#" + param["refdepid"]).val("");
										$("#" + param["refdepid"] + "id").val("");
									}
									if (typeof (param["refquarterid"]) != 'undefined') {
										$("#" + param["refquarterid"]).val("");
									}
									if (typeof (param["refcominid"]) != 'undefined') {
										$("#" + param["refcominid"]).val("");
									}

									that.fieldvaludchange(value["ctrlid"]);
									return;
								}

								$("#" + value["ctrlid"]).val(rightitem["name"]);
								$("#" + value["ctrlid"] + "id").val(rightitem["id"]);

								if (typeof (param["refdepid"]) != 'undefined') {
									$("#" + param["refdepid"]).val(rightitem["dep"]);
									$("#" + param["refdepid"] + "id").val(rightitem["depid"]);
								}
								if (typeof (param["refquarterid"]) != 'undefined') {
									$("#" + param["refquarterid"]).val(rightitem["quarter"]);
								}
								if (typeof (param["refcominid"]) != 'undefined') {
									$("#" + param["refcominid"]).val(rightitem["comin"]);
								}

								that.fieldvaludchange(value["ctrlid"]);

							}

						);
						$("#" + value["ctrlid"] + "_b").click(function () {

							{
								if (param != null && !param["multiselect"]) {

									OpenselecteEmployee(function (selected) {

										if (selected.length > 0) {
											selected = selected[0];
										}


										$temp.val(selected["name"]);
										$("#" + value["ctrlid"] + "id").val(selected["id"]);

										if (typeof (param["refdepid"]) != 'undefined') {
											$("#" + param["refdepid"]).val(selected["dep"]);
											$("#" + param["refdepid"] + "id").val(selected["depid"]);
										}
										if (typeof (param["refquarterid"]) != 'undefined') {
											$("#" + param["refquarterid"]).val(selected["quarters"]);
										}



										that.fieldvaludchange(value["ctrlid"]);
										// $('#credentailunRegTable_productlisttable').jqGrid("clearGridData");

									}, null, false);
								}
								else {
									var $tempid = $("#" + value["ctrlid"] + "id");
									OpenselecteEmployee(function (selected) {

										$temp.val(selected["name"]);



										$tempid.val(selected["id"]);

										that.fieldvaludchange(value["ctrlid"]);

									}, null, true, $tempid.val().split(","), $temp.val().split(","));
								}
							}
						});
					}

					if (value["role"] == role_trainGoal) {


						$temp.click(function () {

							{
								{

									OpenselecteTrainGoal(function (selected) {



										$temp.val(selected["title"]);
										$("#" + value["ctrlid"] + "id").val(selected["id"]);




										that.fieldvaludchange(value["ctrlid"]);

									}, null, false);
								}

							}





						});
					}

					if (value["role"] == role_videoStyle) {


						$temp.click(function () {

							{

								OpenSelecteVideo(function (selected) {
									$temp.val(selected["Name"]);
									$("#" + value["ctrlid"] + "id").val(selected["ID"]);
									that.fieldvaludchange(value["ctrlid"]);
								});


							}





						});
					}

					if (value["role"] == role_videoFile) {

						/*$temp.click(function () {

							if ($("#editType").val() == "5") {
								$("#p_fileupload").attr("accept","video/mp4,video/x-ms-wmv,video/x-flv,video/x-msvideo,video/avi,video/x-m4v,video/quicktime");
							}
							$("#p_fileupload").attr("candelfile","true");
							$("#p_fileupload").click();
							$("#p_fileupload").attr("candelfile","true");
							that.fieldvaludchange(value["ctrlid"]);

						});*/
						$("#p_fileupload").attr("candelfile", "true");
						$('#' + value["ctrlid"] + "Btn").click(uploadVideoFile);
					}
					if(value["role"] == role_applyLecturerProfessionalType){//选择讲师专业类型
						
						$temp.click(function () {
							OpenselectCommonTree(function(data){

								$temp.val(data.name);
								$("#" + value["ctrlid"] + "id").val(data.id);
								that.fieldvaludchange(value["ctrlid"]);
							}, { "url" : "/mainFrame/trainWeb/queryLecturerProfessionalType", });
						})
					}

					if (value["role"] == role_applyTeacher) {//选择讲师applyTeacher
						$temp.click(function () {
                            if (value["ctrlid"] == 'ApplyLecturerLevelPromote_ApplyLecturer') {
                                window.top.openSelecteTeacher(function (data) {    // 选择讲师对话框——单选
                                    if (data) {
                                        $("#" + value["ctrlid"] + "id").val(data.id);
										$temp.val(data.name);
										that.fieldvaludchange(value["ctrlid"],data);
                                    }
                                }, {"isMul": "0"})
                            } else {
                                const ids = $("#" + value["ctrlid"] + "id").val().split("##")
                                const names = $temp.val().split(",")
                                openMulSelecteTeacher(function (data) { //打开多选讲师选择对话框窗口
                                    if (!data) {
                                        $("#" + value["ctrlid"] + "id").val('');
                                        $temp.val('');
                                        let arr = {}
                                        ids.map((val, index) => {
                                            names.map((_e, indey) => {
                                                if (val != '' && _e != '' && index == indey) {
                                                    arr[val] = {
                                                        id: val,
                                                        name: _e
                                                    }
                                                }
                                            })
                                        })
                                        return arr
                                    }
                                    $("#" + value["ctrlid"] + "id").val('');
                                    $temp.val('');
                                    var param = {
                                        "data": JSON.stringify(data)
                                    };
                                    var jsonObj = '';
                                    var teachername = '';
                                    $.each(data, function (i, v) {
                                        teachername += v.name + ",";
                                        jsonObj += v.id + "##";
                                    });
                                    $("#" + value["ctrlid"] + "id").val(jsonObj);
                                    $temp.val(teachername);
                                    that.fieldvaludchange(value["ctrlid"]);
                                });
                            }
						});
                    }

					/*if (value["role"] == role_applyLecCourse) {//选择授课课程	
						$temp.click(function () {
							that.fieldvaludchange(value["ctrlid"]);			
						});
					}*/

					if (value["role"] == role_applyLecCourseImg) {//上传课程图像
						$temp.removeAttr("disabled");
						$temp.click(function () {
							that.fieldvaludchange(value["ctrlid"]);
						});
					}

					if (value["role"] == role_applyLecCourseType) {//课程分类

						$temp.click(function () {

							{
								OpenselectCommonTree(function (data) {

									$("#" + value["ctrlid"] + "id").val(data["id"]);
									$temp.val(data["name"]);
									that.fieldvaludchange(value["ctrlid"]);
								}, {
									"url": "/mainFrame/trainWeb/queryTypeTree",
									"rootid": 2
								});

							}
						});
					}

					if (value["role"] == role_applyLecCourseWf) {//流程--讲师授课申请单
						
						$temp.click(function () {
							OpenselectWorkFlowDlg(function (data) {

								$temp.val(data["name"] + " " + getLanguage("auto_1219") + ":" + data["wfVersion"]);
								$("#" + value["ctrlid"] + "id").val(data["id"]);
								that.fieldvaludchange(value["ctrlid"]);
							},{id:'ApplyAddCourseTable'});

						});
					}

					if (value["role"] == role_applyLecCoursePlan) {//培训计划

						$temp.click(function () {

							OpenselecteTrainPaln(function (data) {
								$temp.val(data["name"]);
								$("#" + value["ctrlid"] + "id").val(data["id"]);
								that.fieldvaludchange(value["ctrlid"]);

							});



						});
					}

					if (value["role"] == role_applyOnlyTrainPlan) {//添加参数的培训计划
						$temp.click(function () {

							OpenselecteTrainPaln(function (data) {
								$temp.val(data["name"]);
								$("#" + value["ctrlid"] + "id").val(data["id"]);
								that.fieldvaludchange(value["ctrlid"]);

							}, { "tablePlanType": "plan" });
						});
					}

					if (value["role"] == role_applyImplePlan) {//培训拆解计划

						$temp.click(function () {

							OpenselecteTrainImpPaln(function (data) {

								$temp.val(data["item"]);
								$("#" + value["ctrlid"] + "id").val(data["id"]);
								that.fieldvaludchange(value["ctrlid"]);

							});



						});
					}

					if (value["role"] == role_applyProjectPlan) {//培训年度计划

						$temp.click(function () {

							openSelecteTrainPlanInTableDlg(function (data) {

								$temp.val(data["trainPlanName"]);
								$("#" + value["ctrlid"] + "id").val(data["trainPlanId"]);
								that.fieldvaludchange(value["ctrlid"]);

							});



						});
					}



					if (value["role"] == role_applyDeparment) {//部门

						$temp.click(function () {

							OpenSelecteDep(function (data) {
								$temp.val(data["Name"]);
								$("#" + value["ctrlid"] + "id").val(data["ID"]);
								that.fieldvaludchange(value["ctrlid"]);

							});



						});
					}



					if (value["role"] == role_employee) {

						if (param != null && typeof (param["curemployee"]) != 'undefined') {
							if (param["curemployee"] && ($temp.val() == "" || typeof ($temp.val()) == 'undefined')) {


								$temp.val(getEmployeeName());
								$("#" + value["ctrlid"] + "id").val(getEmployeeId());

								if (typeof (param["refdepid"]) != 'undefined') {
									$("#" + param["refdepid"]).val(getdepmarent());
									$("#" + param["refdepid"] + "id").val(getdepmarentid());
								}



								if (typeof (param["refquarterid"]) != 'undefined') {
									$("#" + param["refquarterid"]).val(getquarters());
								}
								if (typeof (param["refcominid"]) != 'undefined') {
									$("#" + param["refcominid"]).val(getcomin());
								}


								that.fieldvaludchange(value["ctrlid"]);

							}



						}

						$temp.click(function () {

							{
								if (param != null && (!param["multiselect"] || param["multiselect"] == "false")) {

									OpenselecteEmployee(function (selected) {

										if (selected.length > 0) {
											selected = selected[0];
										}

										$temp.val(selected["name"]);
										$("#" + value["ctrlid"] + "id").val(selected["id"]);

										if (typeof (param["refdepid"]) != 'undefined') {
											$("#" + param["refdepid"]).val(selected["dep"]);
										}
										if (typeof (param["refquarterid"]) != 'undefined') {
											$("#" + param["refquarterid"]).val(selected["quarters"]);
										}



										that.fieldvaludchange(value["ctrlid"]);
										// $('#credentailunRegTable_productlisttable').jqGrid("clearGridData");

									}, null, false);
								}
								else {
									var $tempid = $("#" + value["ctrlid"] + "id");
									OpenselecteEmployee(function (selected) {

										$temp.val(selected["name"]);



										$tempid.val(selected["id"]);

										that.fieldvaludchange(value["ctrlid"]);

									}, null, true, $tempid.val().split(","), $temp.val().split(","));
								}
							}





						});
					}


					if (value["role"] == role_quarters) {

						if (param != null && typeof (param["curquarters"]) != 'undefined') {
							if (param["curquarters"] && ($temp.val() == "" || typeof ($temp.val()) == 'undefined')) {
								$temp.val(getquarters());
								$("#" + value["ctrlid"] + "id").val(getquartersid());
								that.fieldvaludchange(value["ctrlid"]);
							}



						}
						$temp.click(function () {

							if (param != null && param["dependdepctrid"] != "" && typeof (param["dependdepctrid"]) != 'undefined') {

								if ($("#" + param["dependdepctrid"]).val() == "") {
									OpenMsgDlg("" + getLanguage("0000_okdlg") + "", "" + getLanguage("auto_1220") + "");
									return;
								}
							}
							if (param != null && !param["multiselect"]) {

								OpenQuarterBrowser(

									function (ret) {

										if (ret == null) {
											return;
										}

										$("#" + value["ctrlid"]).val(ret['QuarterName']);
										$("#" + value["ctrlid"] + "id").val(ret['QuarterID']);

									}, $("#" + param["dependdepctrid"]).val()
								);



							}
							else {
								var $tempid = $("#" + value["ctrlid"] + "id");
								OpenQuarterBrowser(function (tdata) {


									if (tdata.length == 0) {
										return;
									}

									$temp.val(tdata["name"]);



									$tempid.val(tdata["id"]);



									that.fieldvaludchange(value["ctrlid"]);

								}, null, true, $tempid.val().split(","), $temp.val().split(","));
							}


						});



					}


					if (value["role"] == role_Dep) {
						var $tempid = $("#" + value["ctrlid"] + "id");

						if (param != null && typeof (param["curdep"]) != 'undefined') {
							if (param["curdep"] && ($temp.val() == "" || typeof ($temp.val()) == 'undefined')) {
								$temp.val(getdepmarent());

								$("#" + value["ctrlid"] + "id").val(getdepmarentid());
								that.fieldvaludchange(value["ctrlid"]);
							}



						}


						if (param != null && !param["multiselect"]) {
							$temp.click(function () {
								{

									OpenSelecteDep(

										function (data) {

											$temp.val(data['Name']);
											$("#" + value["ctrlid"] + "id").val(data['ID']);
											that.fieldvaludchange(value["ctrlid"]);
										}
									);
								}



							});

						}
						else {

							$temp.click(function () {
								{
									OpenSelecteMutliDep(

										function (CurDepInfo) {

											$temp.val("");
											$tempid.val("");

											$.each(CurDepInfo, function (index, value) {
												if ($temp.val() == "") {
													$temp.val(value["value"]);
													$tempid.val(value["id"]);
												}
												else {
													$temp.val($temp.val() + "," + value["value"]);
													$tempid.val($tempid.val() + "," + value["id"]);
												}

											});
											that.fieldvaludchange(value["ctrlid"]);

										}
										, "/server/AjaxDepServer.aspx", { "oper": "queryDepFroMutilSelect" }, true, $tempid.val().split(","),
										$temp.val().split(",")
									);

								}

							}

							);
						}

					}
					if (value.role == role_applyQuestionnaireType) {//选择个人需求上报类型

						$temp.click(function () {
							OpenselectCommonTree(function (data) {

								$temp.val(data.name);
								$("#" + value["ctrlid"] + "id").val(data.id);
								that.fieldvaludchange(value["ctrlid"]);
							}, {
								"url": "/mainFrame/trainWeb/queryTypeTree",
								"rootid": 4
							});
						});
					}

					if (value.role == role_applyPersonalSuggestionType) {//选择个人需求上报类型

						$temp.click(function () {
							OpenselectCommonTree(function (data) {

								$temp.val(data.name);
								$("#" + value["ctrlid"] + "id").val(data.id);
								that.fieldvaludchange(value["ctrlid"]);
							}, {
								"url": "/mainFrame/trainWeb/queryTypeTree",
								"rootid": 'personalSuggestionTree'
							});
						});
					}
					
					if (value.role == role_applyLecturerLevelType) { // 选择讲师级别

						$temp.click(function () {
							let tempId = $('#ApplyLecturerLevelPromote_ApplyProfessionalTypeid').val()
							if(IsNull(tempId)){
								OpenMsgDlg(''+getLanguage('auto_2791'))
								return
							}
							let url = '/mainFrame/trainWeb/queryLecturerLevel'
							let	type = 'applyLecturerLevelType'
							let	postData = {
								querycolumn: JSON.stringify(["id","code","name","desc","typeid","typeName"]),
								idcolumn: "id",
								id:tempId,//类型的id
								sidx: "name",
								sord: 'asc',
							
							}
							let	labelList=[
								{label:getLanguage('auto_638')},//编码
								{label:getLanguage('4000_16'),width:150},//名称
								{label:getLanguage('remark'),width:150},//描述												
							]
							let filterLbale = [{label:getLanguage('4000_16'),key:'name'}]
							
							InitselectTableControl(function (data) {
								if(data.length>0){
									$temp.val(data[0].cell[2]);
									$("#" + value["ctrlid"] + "id").val(data[0].id);
									that.fieldvaludchange(value["ctrlid"]);
								}
								
							},url, type , postData, labelList,filterLbale,getLanguage('x_0090'),'single')

						})
						
					}




					if (value["role"] == role_singleinput || value["role"] == role_mulinput || value["role"] == role_applyLecCourse) {
						if (param != null && typeof (param["defalut"]) != 'undefined') {

							$("#" + value["ctrlid"]).val(JSON.stringify(param["defalut"]));
						}

						$temp.removeAttr("readonly");


						if (value["role"] == role_applyLecCourse) {

							$('#' + value["ctrlid"] + "Btn").click(openCourse);
						}


					}
					
					if (value["required"] == "0000_required" ||
						value["required"] == "required" ||
						value["required"] == "Required" ||
						value["required"] == "必填"

					) {

						if (!(value["ctrlid"] == "File_FileType" && g_runmode == g_runInCs)) {

							$temp.rules("add", { required: true });
						}

						$temp.addClass(that.getVaildGroupName());
				

						if (value["role"] == role_singleinput
							|| value["role"] == role_mulinput
							|| value["role"] == role_fulldatetime
							|| value["role"] == role_datetime
							|| value["role"] == role_applyLecCourse
						) {
							$temp.attr("placeholder", "" + getLanguage("0000_required") + "");

						}else if (
							value["role"] == role_employee ||

							value["role"] == role_trainGoal ||
							value["role"] == role_trainClass ||
							value["role"] == role_applyCourse ||
							value["role"] == role_videoStyle ||
							value["role"] == role_applyTeacher ||
							value["role"] == role_applyLecCourseType ||
							value["role"] == role_applyLecCourseWf ||
							value["role"] == role_applyLecCoursePlan ||
							value["role"] == role_videoFile ||
							value["role"] == role_applyDeparment ||
							value["role"] == role_applyOnlyTrainPlan ||
							value["role"] == role_applyImplePlan ||
							value["role"] == role_applyProjectPlan ||

							value["role"] == role_Dep ||
							value["role"] == role_applyQuestionnaireType ||
							value["role"] == role_quarters ||
							value["role"] == role_applyPersonalSuggestionType ||
							value["role"] == role_applyLecturerProfessionalType ||
							value["role"] == role_applyLecturerLevelType ||
							value["role"] == role_applyCompetition 

						) {
							$temp.attr("placeholder", "" + getLanguage("0000_required") + "," + getLanguage("z_0032") + "");

						}else if ( value["role"] == role_employee_autocomplete ) {
							$temp.attr("placeholder", "" + getLanguage("0000_required") + "," + getLanguage("auto_1221") + "");

						} else {

							$("<span style='color:red' id=" + value["ctrlid"] + "_required>*</span>").insertAfter($temp.parent());
						}
						

					}else {

						if (value["role"] == role_employee ||

							value["role"] == role_trainGoal ||
							value["role"] == role_trainClass ||
							value["role"] == role_applyCourse ||
							value["role"] == role_videoStyle ||
							value["role"] == role_applyTeacher ||
							value["role"] == role_applyLecCourseType ||
							value["role"] == role_applyLecCourseWf ||
							value["role"] == role_applyLecCoursePlan ||
							value["role"] == role_applyOnlyTrainPlan ||
							value["role"] == role_applyImplePlan ||
							value["role"] == role_applyProjectPlan ||
							value["role"] == role_videoFile ||
							value["role"] == role_applyDeparment ||
							value["role"] == role_Dep|| 
							value["role"] == role_quarters) {

							$temp.attr("placeholder", "" + getLanguage("0000_clickselect") + "");

						} else if ( value["role"] == role_employee_autocomplete ) {

							$temp.attr("placeholder", "" + getLanguage("auto_1221") + "");
						}

						$("#" + value["ctrlid"] + "_required").remove();
					}


				});


				that.initctrlstateinner(data);
			}, {
				"tabletype": this.tabletype, "wfid": this.wfid, "tableid": this.tableid
			});
		}
	}
	// 设置自定义模板中的控制状态

	// mode:未设置，按流程配置， 1::不按流程配置，全部可编译，2：不按流程配置，全不可编辑

	this.InitMenuState = function (data) {
	};
	this.initctrlstateinner = function (data) {
	}

	this.DisableMenuId = function (menuid, state) {

		var $jqxMenu = null;
		if ($("#" + this.ID + "_menu").length == 1) {
			$jqxMenu = $("#" + this.ID + "_menu");
			$jqxMenu.jqxMenu('disable', menuid, state);
		}
	}
	this.MenuSelectCallback = function (selectmenuid) {

	}
	this.afteropendlg = function () {
	}
	// 打开表单

	this.getEmployeeHiddenID = function () {
		return "";
	}
	this.getDepNameID = function () {
		return "";
	}

	this.reRloadOperAreaState = function (data) {
		let type = ''
		if (data["inpendinglist"] == "false") {

			this.OperAreaOperArea.showOperAreaControl(false);
		} else {

			if (data["pendingopr"] == "true") {
				this.OperAreaOperArea.showOperAreaControl(true, 3);

			} else {

				this.OperAreaOperArea
					.showOperAreaControl(true, 2, this.tableid);
			}
		}
		this.initoperbutton(this, type);
	}
	this.OpenDlg = function (param) {

		var tableoper = this;

		tableoper.resizeDlg();

		$(".error").remove();

		tableoper.OperAreaOperArea.showOperAreaControl(true);

		if (this.mode == 0) {

			tableoper.bedittable = true;
			$("#" + tableoper.ID + " .hislogarea").addClass("hidectrl");
			$("#" + tableoper.ID + " .hislogarea").hide();
			// 表单必有项

			$("#" + this.getCreateEmployeeID()).val(getEmployeeName());
			$("#" + this.getCreateEmployeeDepID()).val(getdepmarent());
			var data = new Date();
			var inittime = formatDataEx(data, "yyyy-MM-dd HH:mm:ss");

			$("[role='tableid']", $("#" + tableoper.ID)).removeAttr("readOnly");
			$("[role='tableid']", $("#" + tableoper.ID)).val("");

			this.wfid = "";

			if (this.getApplyEmployeeCtrlID() != "") {
				$("#" + this.getApplyEmployeeCtrlID()).val("");
				$("#" + this.getApplyEmployeeCtrlID() + "id").val("");
			}
			if (this.getApplyDepCtrlID() != "") {
				$("#" + this.getApplyDepCtrlID()).val("");
				$("#" + this.getApplyDepCtrlID() + "id").val("");
			}
			this.initctrlstate();
			var $bwf = $("[role='BusinessWF']", $("#" + tableoper.ID));
			$bwf.removeAttr("disabled");

			$("#" + tableoper.ID + " .TableNo").html("");
			$("#" + tableoper.ID + " .hasBalance").html("");

			this.clearTable();

			$("#" + this.getInitTimeID()).val(inittime);
			tableoper.TableHisLog.clearhislogdata(this.gethislogparentid(),
				this.gethislogtableid());
			tableoper.OperAreaOperArea.showOperAreaControl(true, 1);

			{

				this.opendialog();
			}

			tableoper.InitMenuState(null);

		} else if (this.mode == 1) {

			$("[role='tableid']", $("#" + tableoper.ID)).attr("readOnly",
				"readOnly");

			tableoper.bedittable = false;
			tableoper.TableHisLog.clearhislogdata(this.gethislogparentid(),
				this.gethislogtableid());
			this.tableid = param;
			tableoper.TableHisLog.setTableid(this.gethislogparentid(), this
				.gethislogtableid(), param, tableoper.tabletype);
			$("#" + tableoper.ID + " .hislogarea").removeClass("hidectrl");
			$("#" + tableoper.ID + " .hislogarea").show();

			PostRequest("/mainFrame/workflow/querydetail", function (data) {

				{

					tableoper.actionid = data["actionid"];

					tableoper.wfid = data["wfid"];
					tableoper.version = data["version"];

					$("#" + tableoper.getCreateEmployeeID()).val(
						data["creater"]);
					$("#" + tableoper.getCreateEmployeeDepID()).val(
						data["createdep"]);
					$("#" + tableoper.getInitTimeID()).val(data["inittimie"]);

					if (!IsNull(tableoper.getApplyEmployeeCtrlID())) {
						$("#" + tableoper.getApplyEmployeeCtrlID() + "id").val(
							data["ApplyEmployeeID"]);
						$("#" + tableoper.getApplyEmployeeCtrlID()).val(
							data["ApplyEmployee"]);
					}

					if (!IsNull(tableoper.getApplyDepCtrlID())) {
						$("#" + tableoper.getApplyDepCtrlID() + "id").val(
							data["ApplyDepID"]);
						$("#" + tableoper.getApplyDepCtrlID()).val(
							data["ApplyDep"]);
					}

					if (!IsNull(tableoper.getTableDateCtrlID())) {
						$("#" + tableoper.getTableDateCtrlID()).val(
							data["TableDate"]);
					}

					tableoper.initctrlstate(); // 更新表格控件可操作状态

					tableoper.InitTable(data); // 更新基本数据

					tableoper.wfid = data["wfid"];
					tableoper.opendialog();

					tableoper.reRloadOperAreaState(data);

					$("[role='tableid']", $("#" + tableoper.ID))
						.val(data["ID"]);

					$(".TableNo", $("#" + tableoper.ID)).html(data["ID"]);

					// $("#" + tableoper.ID + " .TableNo").html($("#" +
					// tableoper.ID).val(data["ID"]));

					tableoper.initTableOperBase(data); // 更新与控件可操作状态相关的控件数据
					tableoper.InitMenuState(data);

				}

			}, {
				"tableid": param,
				"TableType": tableoper.tabletype
			});
		}

		this.afteropendlg();

		// resizeHislogTable(tableoper.gethislogparentid(),
		// tableoper.gethislogtableid(), $("#" +
		// tableoper.gethislogparentid()).width());
	}
}
