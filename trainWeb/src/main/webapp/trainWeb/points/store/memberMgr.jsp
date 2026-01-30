<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>

<style>
	::-webkit-scrollbar {
        display: none;
    }
</style>
</head>
<body>
	<form>
		<%@ include file="../../../commonResource/jsp/asynhead.jsp"%>

		<div class="container-fluid  form-horizontal " style="margin-top: 5px;">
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

			<button class="btn btn-primary btn-sm" type='button' id="addMember">
				<spring:message code="4000_24" />
			</button>
		</div>

		<table id="MemberTable"></table>
		<div id="MemberTablenav"></div>


	</form>



<script type="text/javascript">

	var parentId = null;

	g_docReady = (function() {
		parentId = GetRequest()["id"];

		$("#meber_clear").click(function () {
			$(".filter_cell").val("");
		});

		$.contextMenu({
			trigger : 'left', 
			selector : '#addMember',
			build : function($trigger, e) {
				var itemsAry = {};
				itemsAry["_1"] = {
					name : getLanguage('4000_25'),

				};
				itemsAry["_2"] = {
					name : getLanguage('4000_26'),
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
									"employee_ids" : JSON.stringify(data),
									"id" : parentId
								};
								PostRequest( "/mainFrame/trainWeb/creditMall/addMallMember", function(data) {
                                    if (data["result"] == 'Failed') {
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
									"department_ids" : JSON .stringify(data),
									"id" : parentId
								};
								PostRequest( "/mainFrame/trainWeb/creditMall/addMallDepartmentMember", function(data) {
                                    if (data["result"] == 'Failed') {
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
									"id" : parentId
								};
								PostRequest( "/mainFrame/trainWeb/creditMall/addMallQuartersMember",
									function(data) {
										if (data["result"] == 'Failed') {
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
			url : '/mainFrame/trainWeb/creditMall/selectMallMember',
			datatype : 'local',
			mtype : 'post',
			height : 250,
			width : getContentWidth() - 30,
			postData : {
				"querycolumn" : JSON .stringify([ 'id', 'type', 'name', 'addtime', 'operation',]),
				"idcolumn" : "id",
				id:parentId,
			},
			shrinkToFit : false,
			colNames : [ 'id',getLanguage('4000_18'),getLanguage('4000_16'),getLanguage('4000_27'),getLanguage('4000_07')],
			colModel : [
					{
						name : 'id',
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
						name : 'addtime',
						width : 200
					},
					{
						name : 'operation',
						width : 300,
						title:false,
						formatter : function(cellvalue,
								options, rowObject) {

							var delFunc = "onclick=deleteMember(this)";
							return '<div class="btn-group" >'
									+ "<button   type='button' class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button>"
									+ "</div>";
						}
					}],
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 60, 100 ],
			pager : $("#MemberTablenav"),
			multiselect : true,
			sortname: "addtime",
			sortorder: "desc",
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			}
		});
		$("#MemberTable").jqGrid( 'navGrid', "#MemberTablenav",{
			edit : false,
			editicon : 'ace-icon fa fa-pencil blue',
			add : false,
			addicon : 'ace-icon fa fa-plus-circle purple',
			search : false,
			del : true,
			delfunc : function() {
				var $jqgried = $("#MemberTable");
				var selectid = $jqgried.jqGrid( 'getGridParam', 'selarrrow');
				if (selectid.length == 0) {
					return;
				}
				var param = {
					"id" : JSON.stringify(selectid),
				};
				window.top.OpenConfirmDlg( ""+getLanguage("auto_1630")+"", function(param) {

                    PostRequest( "/mainFrame/trainWeb/creditMall/deleteMallMember", function(data) {

                        if (data["result"] == "success") {
                            reloadmemberjqgrid();

                        } else {
                            OpenMsgDlg(data["param"]);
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

	
	});

	function deleteMember(target) {
		
		var param = {
			"id" : "[" + JSON.stringify($(target).attr("rowid")) + "]",
		};

		window.top.OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param) {

			PostRequest("/mainFrame/trainWeb/creditMall/deleteMallMember",
				function(data) {

					if (data["result"] == "success") {
						reloadmemberjqgrid();

					} else {
						window.top.OpenMsgDlg(data["param"]);
					}
				}, param);
		}, param);
	};
	
	function reloadmemberjqgrid() {
		let param  = {
            id:parentId,
            name: $("#filter_MemberName").val()
        }
        $('#MemberTable').jqGrid("clearGridData");
        $("#MemberTable").jqGrid('appendPostData', param);
        $("#MemberTable").jqGrid('setGridParam', {
            datatype : 'json'
		}).trigger('reloadGrid');
		
	}
</script>
</body>
</html>
