<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selecteCourseDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="filter_name_repo_course_dlg" class="col-md-12 filter_cell" />
				</div>
			</div>
			<div  class="col-md-4 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_courseRepository">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_courseRepository">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		<div class="row-fluid">
		   	<table id="selectCourseTable"></table>
    		<div id="selectCoursePager"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var selectCourseCallBack = null;
	var g_OpenselecteCourseInner = false;

    function openCourseTaskDlgInner(callBack,param) {
 
        selectCourseCallBack = callBack;
        debugger;
        if (!g_OpenselecteCourseInner) {
        	g_OpenselecteCourseInner = true;
 
        	$("#selectCourseTable").jqGrid({
        		  url:"/mainFrame/trainWeb/Course/selectWare_OtherCourse",
        	      datatype: 'local',
        	      mtype: 'post',		 
        	      height: getContentHeight()/1.5,
        		  width: getClientWidth()/2.05,
        		  postData : {
						"querycolumn" : JSON.stringify([ 'id', "name","from","createTime","operation"]),
						"idcolumn" : "id",
					},
					colNames : [ 'ID',""+getLanguage("4000_42")+"",""+getLanguage("auto_2537")+"",""+getLanguage("4000_05")+"",""+getLanguage("4000_07")+""],
					colModel : [ {
							name : 'id',
							index : "id",
							hidden : true,
							sortType : "int",
							width : 0
							}, {
								name : 'name',  editable: true,
								formatter : trim
							},{
								name : 'from',
							},{
								name : 'createTime',
							},{
								name : 'operation',
								formatter : function(cellvalue,
										options, rowObject) {

									var operation = "<div class='btn-group'> "
											+ "<button type='button' class='btn btn-primary btn-sm'>"+getLanguage("auto_803")+"</button>"+ "</div>"

									return operation;
								}
							}],/* colModel */

					viewrecords : true,
					rowNum:30,
					rowList:[30,50,100],
					sortname:"name",
					sortorder:'asc',
					pager : $("#selectCoursePager"),
					multiselect: false,
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
						updatePagerIcons(table); 
						}, 0); 
					},
					onSelectRow:function(id)
				    {
						var isDumplicate=$("#selectCourseTable").jqGrid("getRowData",id)["dumplicate"];
		                //验证是否重复
						if(isDumplicate=="true"){
		               		//设置某一行不可用
		               		$( "#selectCourseTable" ).jqGrid("setSelection", id,false);
		               	}
					}
				});
        	$("#selectCourseTable").jqGrid('navGrid',"#selectCoursePager",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            $("#selecteCourseDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()/2,
                title: ""+getLanguage("auto_2538")+"",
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
                                selectCourseOK();  
                            }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                $(this).dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {

                }
            });
        } 
    	$('#selectCourseTable').jqGrid("clearGridData");
        $("#selectCourseTable").jqGrid('appendPostData',{"type":param["type"],"courseId":param["courseId"]});
        $("#selectCourseTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
        $("#selecteCourseDlg").dialog("open");
        return false;
    }
	$("#query_courseRepository").click(function(){
		reload_Select_course_sourse();
	})
	$("#clear_courseRepository").click(function(){
		
		$(".filter_cell_repo").val("");
	})
    function selectCourseOK() {  //将选择的行打包json数组输出
    var $jqgrid = $("#selectCourseTable");
    	var ids = $jqgrid.jqGrid('getGridParam', 'selarrrow');
    	var select=[];
    	$.each(ids, function(i,v){
    		select.push($jqgrid.jqGrid('getRowData', v));
    	});
    	if(select.length> 0)
    		{
    		selectCourseCallBack(select);
    		}
        $("#selecteCourseDlg").dialog("close");
    }
    function reload_Select_course_sourse()
    {
    	var param = {
    			"name" : $("#filter_name_repo_course_dlg").val()
    		};
    		$('#selectCourseTable').jqGrid("clearGridData");
    		$("#selectCourseTable").jqGrid('appendPostData', param);
    		$("#selectCourseTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
</script>
