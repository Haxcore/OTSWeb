<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<form >
<div id="selCourseLecCommentsDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="auto_2102"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selCourseLecCommentsTable_filter_name" class="col-md-12 filter_cell selCourseLecComments_filter_cell" />
				</div>
			</div>
		 
			<div  class="col-md-8 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selCourseLecComments">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selCourseLecComments">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		<div class="row-fluid">
		   	<table id="selCourseLecCommentsTable"></table>
    		<div id="selCourseLecCommentsTable_nav"></div>
		</div>

		<div id="lecCommentDlg" style="display: none">
			<label class="col-md-4 control-label no-padding-right">  <spring:message code="z_0274"/>:</label>

			<textarea type="text" id="lec_commentsDlg_content" style="width: 100%; height: 140px" placeholder=""
				name="lec_commentsDlg_content" class="from-group  lec_content_cell required editlecDlg_needcheck"></textarea>
		
		</div>
 
</div>
</form>



<script type="text/javascript" language="javascript">

	var selCourseLecCommentsDlgCallBack = null;
	var selCourseLecCommentsDlgParam = null;
	var g_OpenselecteCourseInner = false;

    function OpenLectDetailsInner(callBack,param) {
 
		selCourseLecCommentsDlgCallBack = callBack;
		selCourseLecCommentsDlgParam=param;
        
        if (!g_OpenselecteCourseInner) {
        	g_OpenselecteCourseInner = true;
        	
        	
        	$("#selCourseLecCommentsTable").jqGrid({
        		url: '/mainFrame/trainWeb/Course/queryLectureCommentsDetail',
				datatype: 'local',
				mtype: 'post',
				height: getContentHeight() / 1.5,
				width: getClientWidth() - 220,
				postData: {
					"querycolumn": JSON.stringify([
						'id', 'creator', 'creatorid', 'content', 'createTime'
					]),
					"idcolumn": "id"
				},
				colNames: ['ID',
					'<spring:message code="auto_2102" />',
					'creatorid',
					'<spring:message code="auto_2107" />',
					'<spring:message code="auto_2108" />',
				],
				colModel: [
					{
						name: 'id',
						width: 60,
						hidden: true,
						editable: true
					},
					{
						name: 'creator',
						width: 100
					},
					{
						name: 'creatorid',
						width: 100,
						hidden: true,

					},

					{
						name: 'content',
						width: 100
					},
					{
						name: 'createTime',
						width: 100
					},

				],
				viewrecords: true,
				rowNum: 30,
				rowList: [30, 50, 100],
				sortname: "createTime",
				sortorder: 'desc',
				ondblClickRow: function (rowid, irow, iCol, e) {

					{
						selCourseLecCommentsOK();
					}
				},

				pager: $("#selCourseLecCommentsTable_nav"),
				multiselect: true,
				loadComplete: function () {
					var table = this;
					setTimeout(function () {
						updatePagerIcons(table);
					}, 0);
				}
			});
			var lec_coment_editId="";
        	$("#selCourseLecCommentsTable").jqGrid('navGrid',"#selCourseLecCommentsTable_nav",{
				add : true,
        		edit : true,
				del : true,
				addfunc : function() {
						 
					   $('.lec_content_cell').val('');
			 
					   $("#lecCommentDlg").dialog("option", "title",
							   g_add);
					   $("#lecCommentDlg").dialog("open");
			   
				},
				editfunc: function(){
					         var $jqgried = $("#selCourseLecCommentsTable");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								return;
							}
							 
							var rowData = $jqgried.jqGrid('getRowData',
									selectid[0]);
									
							$("#lec_commentsDlg_content").val(rowData["content"]);

							lec_coment_editId= rowData["id"];

							$("#lecCommentDlg").dialog("option", "title",
							   g_edit);
							$("#lecCommentDlg").dialog("open");

				},
				delfunc : function() {
							var $jqgried = $("#selCourseLecCommentsTable");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								return;
							}							
							
							var param = {
								"ids" : JSON.stringify(selectid)
							};
	                        OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
							PostRequest("/mainFrame/trainWeb/Course/deleteLectureComments",
									function(data) {
										if (data["result"] == 'Failed') {
											OpenMsgDlg(data["param"]);
										}
										selCourseLecCommentsDlg_select();
									}, param);
	                        });
				},
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            $("#selCourseLecCommentsDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()-200,
                title: ""+getLanguage("z_0269")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                selCourseLecCommentsOK();  
                            }
                        },/*button确定  */
         				 
                    ],/* 按钮 */
                close: function () {

                }
			});
			
			$("#lecCommentDlg").dialog(
					{
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
					 
						width : 800,
						modal : true,
						appendTo : "form",
						resizable : true,
						title : "",
						buttons : [
								{
									text : "<spring:message code='0000_ok'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {

										if (!$(".editlecDlg_needcheck").valid()) {
											return;
										}

										var param={
											"taskid":selCourseLecCommentsDlgParam.taskid,
										    "content":$("#lec_commentsDlg_content").val(),
										};

										if ($("#lecCommentDlg").dialog("option","title") == g_edit) {
													
 										    param.ctid =lec_coment_editId;	
										}
										PostRequest("/mainFrame/trainWeb/Course/addOrEditLecComment",
											function (data) {
												if (data["result"] == 'Failed') {
													OpenMsgDlg(data["param"]);
													return;
												} else if (data["result"] == 'success') {
													selCourseLecCommentsDlg_select();
													$("#lecCommentDlg").dialog("close");
												}
												selCourseLecCommentsDlg_select();
											}, param);
										

									}
								},
								{
									text: "<spring:message code='0000_cancle'/>",
											"class": "btn btn-default btn-minier",
											click: function () {
												$("#lecCommentDlg").dialog("close");
											}
                        }
							 ],
						close : function() {
						}
					});
		} 
		

		$(".selCourseLecComments_filter_cell").val("");
		$("#selCourseLecCommentsTable").jqGrid("clearGridData");
 
        selCourseLecCommentsDlg_select();
        $("#selCourseLecCommentsDlg").dialog("open");
        return false;
    }
	$("#query_selCourseLecComments").click(function(){
		selCourseLecCommentsDlg_select();
	})
	$("#clear_selCourseLecComments").click(function(){
		
		$(".selCourseLecComments_filter_cell").val("");
	 
	})
    function selCourseLecCommentsOK() {  //将选择的行打包json数组输出
		var $jqgrid = $("#selCourseLecCommentsTable");

		if (selCourseLecCommentsDlgCallBack) {


			selCourseLecCommentsDlgCallBack();
		}
		$("#selCourseLecCommentsDlg").dialog("close");
	}
    function selCourseLecCommentsDlg_select() {
		
		var param = {
			...selCourseLecCommentsDlgParam,
			"name": $("#selCourseLecCommentsTable_filter_name").val()

		};
		$('#selCourseLecCommentsTable').jqGrid("clearGridData");
		$("#selCourseLecCommentsTable").jqGrid('appendPostData', param);
		$("#selCourseLecCommentsTable").jqGrid('setGridParam', {
			datatype: 'json'
		}).trigger('reloadGrid');
	}
</script>
