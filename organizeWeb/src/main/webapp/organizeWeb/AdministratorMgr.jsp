<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
.filter_nav{
    display: flex;
    align-items: center;
}
.filter_label{
    display: flex;
    align-items: center;
}
</style>
</head>
<body>
	<form>
        <div class="container-fluid  form-horizontal" style="margin: 15px 0;">
            <div class="filter_nav">
                <div class="filter_label">
                    <div><spring:message code="4000_42"/>：</div>
                    <div style="width: 300px;">
                        <input type="text" id="filter_MemberName" class="col-md-12 filter_cell" />
                    </div>
                </div>
                <div class="btn-group" >
                    <button class="newBtn btn-search " type='button' id="meber_query">
                        <spring:message code="0000_query" />
                    </button>
                    <button class="newBtn btn-reset " type='button' id="meber_clear">
                        <spring:message code="0000_clear" />
                    </button>
                    <button class="newBtn btn-add" type='button' id="addMember">
                        <spring:message code="x_0737" />
                    </button>
                </div>
            </div>
		</div>
		

		<table id="administratorTable"></table>
		<div id="administratorTable_nav"></div>

		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form>



<script type="text/javascript">
    
	function deleteMember(target) {
		if(!hasRight("_Delete_Administrator")){
			OpenMsgDlg("<spring:message code='0000_permission'/>");
			return;
		}
		var param = {
			"ids" : "[" + JSON.stringify($(target).attr("rowid")) + "]",
		};
		window.top.OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param) {

			PostRequest("/mainFrame/trainWeb/deleteAuthorityMember",
					function(data) {

						if (data["result"] == "success") {
							reloadmemberjqgrid();

						} else if(data.result == 'Failed') {
							let txt = data.param || ''+getLanguage('auto_682')
							window.top.OpenMsgDlg(txt);
						}
					}, param);

		}, param);
	};
	
	g_docReady = (function() {
		$("#meber_clear").click(function () {
			$(".filter_cell").val("");
			
		});
		if (!hasRight("_Add_Administrator")) {
			$('#addMember').hide()
		}else{
			$('#addMember').show()
		}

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
                                };
                                PostRequest( "/mainFrame/trainWeb/addAuthorityMember",function(data) {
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
								};
								PostRequest("/mainFrame/trainWeb/addAuthorityMember_Department",function(data) {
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
								};
								
                                PostRequest( "/mainFrame/trainWeb/addAuthorityMember_Quarters",function(data) {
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

		$("#administratorTable").jqGrid({
			url : '/mainFrame/trainWeb/queryAuthorityMember',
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
                    width : 100,
                    editable : true,
                    hidden : true
                },{
                    name : 'eid',
                    width : 100,
                    editable : true,
                    hidden : true
                },{
                    name : 'ownerid',
                    width : 100,
                    editable : true,
                    hidden : true
                },
                {
                    name : 'type',
                    width : 100,
                    sortable: false,
                },
                {
                    name : 'name',
                    width : 100,
                    sortable: false,
                },
                {
                    name : 'createTime',
                    width : 100,
                },
                {
                    name : 'oper',
                    width : 100,
                    sortable: false,
                    title:false,
                    formatter : function(cellvalue,options, rowObject) {
                        var delFunc = "onclick=deleteMember(this)";
                        return '<div class="btn-group" >'
                                + "<button   type='button' class='newBtn btn-search'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button>"
                                + "</div>";
                    }
                }],
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 60, 100 ],
			pager : $("#administratorTable_nav"),
            multiselect : true,
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			}
		});
		$("#administratorTable") .jqGrid( 'navGrid', "#administratorTable_nav",{
			edit : false,
			editicon : 'ace-icon fa fa-pencil blue',
			add : false,
			addicon : 'ace-icon fa fa-plus-circle purple',
			search : false,
			del : hasRight("_Delete_Administrator"),
			delfunc : function() {
				var $jqgried = $("#administratorTable");
				var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
				if (selectid.length == 0) {
					return;
				}
				var param = {
					"ids" : JSON.stringify(selectid),
				};
				formatJqGridPage($jqgried);
				window.top.OpenConfirmDlg( ""+getLanguage("auto_1630")+"", function(param) {

                    PostRequest( "/mainFrame/trainWeb/deleteAuthorityMember", function(data) {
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
    
        $('#jqgh_administratorTable_cb').css('text-align','center')
        setJqgridWidthAutoAttr("administratorTable", "administratorTable_nav");
        resizeGirdHeight("administratorTable");
		reloadmemberjqgrid();

		$(window).resize(function() {
			$(window).unbind("onresize");
			$(window).bind("onresize", this);
		});
		$("#meber_query").click(function() {
			reloadmemberjqgrid();
		});

	});
	function reloadmemberjqgrid() {

		$("#administratorTable").jqGrid('appendPostData', {
			"filter_name" : $("#filter_MemberName").val()
		});
		$("#administratorTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
</script>
</body>
</html>
