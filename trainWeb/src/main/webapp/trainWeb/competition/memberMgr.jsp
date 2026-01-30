<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
<style>
	::-webkit-scrollbar {
        display: none;
    }
</style>
</head>
<body>
	<form>
		<div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div class="row-fluid form-group">


				<div class="col-md-9">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="4000_42"/> </label>
							<div class="col-md-8">
								<input type="text" id="filter_MemberName"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>


				</div>
				<div class="col-md-3">
					<div class="btn-group pull-right">
						<button class="btn btn-primary " type='button' id="meber_query">
							<spring:message code="0000_query" />
						</button>
						<button class="btn btn-default " type='button' id="meber_clear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
		</div>
		<div class="btn-group" id="operarea" style="margin-left: 10px">

			<button class="btn btn-primary btn-sm" type='button' id="importMember_course">
				<spring:message code="auto_1525" />
			</button>	

			<button class="btn btn-primary btn-sm" type='button' id="addMember">
				<spring:message code="4000_24" />
			</button>
		</div>

		<table id="MemberTable"></table>
		<div id="MemberTablenav"></div>


		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form>



<script type="text/javascript">
	var parentType = '';
    var competitionId = null;
    
	function deleteMember(target) {
		
		
		var param = {

			"ids" : "[" + JSON.stringify($(target).attr("rowid")) + "]",
			"ownerid" : competitionId
		};

		window.top.OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param) {

			PostRequest("/mainFrame/trainWeb/competition/deleteMember",
					function(data) {

						if (data["result"] == "success") {
							reloadmemberjqgrid();

						} else if(data.result == 'Failed') {
							let txt = data.param || ''+getLanguage('auto_682')
							window.top.OpenMsgDlg(txt);
						}
					}, param);

		}, param);

		//return;
	};
	
	//打开任务进度窗口
	function openCourseMemberTaskFunc(target) {
		let userid=$(target).attr("rowid");
        let user=encodeURIComponent($(target).attr("user"));
        let type=$(target).attr("rowtype") == getLanguage('2001_11') ? 0 : $(target).attr("rowtype") == getLanguage('2001_10') ? 1 : 2;
        let taskid=$(target).attr("taskid");

        parent.configData["#page8"].render('member',taskid,userid,user,type);
		parent.$('#myTab a[href="#page8"]',parent.document).tab("show");
        parent.trigger = true
        
		let iframe = parent.document.getElementById("page8Page"); // 获取 iframe 元素
		let childWindow = iframe.contentWindow; // 获取子页面的 window 对象
		if(childWindow.LayoutQuestion){
            childWindow.fromPage = 'member'
            childWindow.fromRound = taskid
            childWindow.fromUserId = userid
            childWindow.fromUser = $(target).attr("user")
            childWindow.fromType = type

			childWindow.LayoutQuestion.getInfoDate(function(params) {
				
				childWindow.LayoutQuestion.changeTab('secondLine','main')
			})
		}
		

	}

	
	g_docReady = (function() {
		parentType = GetRequest()["fromtype"];
		$("#meber_clear").click(function () {
			$(".filter_cell").val("");
			
		});

		$.contextMenu({
			trigger : 'left', 
			selector : '#addMember',
			build : function($trigger, e) {

				var itemsAry = {};
				itemsAry["_1"] = {
					name : "<spring:message code='4000_25'/>",

				};
				itemsAry["_2"] = {
					name : "<spring:message code='4000_26'/>",
					icon : "sendemail"
				};
				itemsAry["_3"] = {
						name : ""+getLanguage("3000_38")+"",
						icon : "sendemail"
					};
				return {
					callback : function(key, options) {
						
                        if (key == "_1") {

                            window.top.OpenselecteEmployee(function(data) {
                                var param = {
                                    "datas" : JSON.stringify(data),
                                    "id" : competitionId
                                };
                                PostRequest( "/mainFrame/trainWeb/competition/addMember",function(data) {
                                    if (data["result"] == 'Failed' && data.param) {
                                        OpenMsgDlg(data["param"]);

                                    } else {
                                        reloadmemberjqgrid();
                                    }
                                }, param);
                            });
                        }
                        if (key == "_2") {
							window.top.OpenSelecteMulDep(function(data) {

								var param = {
									"datas" : JSON.stringify(data),//多选添加，数组后台解析
									"id" : competitionId
								};
								PostRequest("/mainFrame/trainWeb/competition/addMember_Department",function(data) {
                                    if (data["result"] == 'Failed' && data.param) {
                                        OpenMsgDlg(data["param"]);
                                    } else {

                                        reloadmemberjqgrid();
                                    }
                                }, param);
							});

						}
						if (key == "_3") {

							window.top.OpenselecteQuarters(function(data) {
									
								if(data.length == 0) {
									return;
								} 
								var param = {
									"datas" : JSON.stringify(data),
									"id" : competitionId
								};
								
                                PostRequest( "/mainFrame/trainWeb/competition/addMember_Quarters",function(data) {
                                        if (data["result"] == 'Failed' && data.param) {
                                            OpenMsgDlg(data["param"]);
                                        } else {
                                            reloadmemberjqgrid();
                                        }
                                }, param);
								
							}, {"isMult":"1" });
							
						}
					},
					items : itemsAry

				};
			}
		});

		$("#MemberTable").jqGrid({
			url : '/mainFrame/trainWeb/competition/queryMember',
			datatype : 'local',
			mtype : 'post',
			height : 250,
			width : getContentWidth() - 30,
			postData : {
				"querycolumn" : JSON .stringify([ 'id','eid','ownerid', 'type', 'name', 'createTime','oper']),
				"idcolumn" : "id"
			},
			shrinkToFit : false,
			colNames : [ 'id','eid','ownerid',getLanguage('4000_18'),getLanguage('4000_16'),getLanguage('4000_27'),getLanguage('4000_07')],
			colModel : [
					{
						name : 'id',
						width : 60,
						editable : true,
						hidden : true
					},{
						name : 'eid',
						width : 60,
						editable : true,
						hidden : true
					},{
						name : 'ownerid',
						width : 60,
						editable : true,
						hidden : true
					},
					{
						name : 'type',
						width : 100 
					},
					{
						name : 'name',
						width : 200
					},
					{
						name : 'createTime',
						width : 200
					},
					{
						name : 'oper',
                        width : 300,
                        sortable: false,
						title:false,
						formatter : function(cellvalue,
								options, rowObject) {

							var delFunc = "onclick=deleteMember(this)";
							var lookFunc = "onclick=openCourseMemberTaskFunc(this)";
							return '<div class="btn-group" >'
                                	+"<button   type='button' class='btn btn-primary btn-sm'  " + lookFunc +" rowid= '" + rowObject[1]+" 'user= '" + rowObject[4]+" 'rowtype= '" + rowObject[3] + "' taskid= '" + rowObject[2] + "'>"+getLanguage("auto_2008")+"</button>"
									+ "<button   type='button' class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button>"
									+ "</div>";
						}
					}],
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 60, 100 ],
			pager : $("#MemberTablenav"),
			multiselect : true,
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			}
		});
		$("#MemberTable") .jqGrid( 'navGrid', "#MemberTablenav",{
			edit : false,
			editicon : 'ace-icon fa fa-pencil blue',
			add : false,
			addicon : 'ace-icon fa fa-plus-circle purple',
			search : false,

			del : true,
			delfunc : function() {
				var $jqgried = $("#MemberTable");
				var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
				if (selectid.length == 0) {
					return;
				}
				var param = {
					"ids" : JSON.stringify(selectid),
					"ownerid" : competitionId
				};
				formatJqGridPage($jqgried);
				window.top.OpenConfirmDlg( ""+getLanguage("auto_1630")+"", function(param) {

                    PostRequest( "/mainFrame/trainWeb/competition/deleteMember", function(data) {
						if (data["result"] == "success") {
							reloadmemberjqgrid();

						} else if(data.result == 'Failed') {
							let txt = data.param || ''+getLanguage('auto_682')
							window.top.OpenMsgDlg(txt);
						}
                    }, param);

                }, param);
			},
			delicon : 'ace-icon fa fa-trash-o red',
			refresh : true,
			refreshicon : 'ace-icon fa fa-refresh green'
		});
	
        setJqgridWidthAutoAttr("MemberTable", "MemberTablenav");
        resizeGirdHeight("MemberTable");
		reloadmemberjqgrid();

		$(window).resize(function() {
			$(window).unbind("onresize");
			$(window).bind("onresize", this);
		});
		$("#meber_query").click(function() {
			reloadmemberjqgrid();
		});

		$("#importMember_course").click(function () {

			window.top.openImportModuleDlg(function (file,moduleCallBack) {

				var formData = new FormData();
				formData.append("fromFile", file);
				formData.append("token", sGet("token"));
				formData.append("importType", "fromCompetition");
				formData.append("id", competitionId);
				console.log(formData);
				PostRequestPlugin({
					src: "/mainFrame/trainWeb/importStudentsDataFile",
					processData: false,
					contentType: false,
					needshowloading: true,
					data: formData,
					callback: function (data = {}) {

						if (data["result"] == 'Failed') {
							OpenBigMsgDlg(data["param"]);

						} else if (data["result"] == 'success') {
							reloadmemberjqgrid();//刷新表格
							OpenMsgDlg(getLanguage("auto_1474"));
						}
					
						if(moduleCallBack){
							moduleCallBack();
						}
						
					}
				})  

			}, {
				"downloadModuleDesc": getLanguage("z_0291"),
				"downloadModuleLink": "/mainFrame/trainWeb/downloadStuModule",
				"chooseFileModuleDesc": getLanguage("z_0292"),
			})
		});

	});
	function reloadmemberjqgrid() {

		competitionId = GetRequest()["id"];
		$("#MemberTable").jqGrid('appendPostData', {
			"id" : competitionId,
			"filter_name" : $("#filter_MemberName").val()
		});
		$("#MemberTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
</script>
</body>
</html>
