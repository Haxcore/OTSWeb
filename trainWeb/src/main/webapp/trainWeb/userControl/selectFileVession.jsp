<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectTaskDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectTaskTable_filter_name" class="col-md-12 selectTask_filter_cell" />
				</div>
			</div>
		 
			<div  class="col-md-8 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selectTask">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selectTask">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		
		<div class="row-fluid">
		   	<table id="selectTaskTable"></table>
    		<div id="selectTaskTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var selectTaskDlgCallBack = null;
	var g_OpenselecteTaskInner = false;
	var this_param;
    function openSelecteTaskVessionInner(callBack,param) {
    	this_param=param;
        selectTaskDlgCallBack = callBack;
        
        if (!g_OpenselecteTaskInner) {
        	
        	$("#clear_selectTask").click(function(){
        		$("#selectTaskDlg .filter_cell").val("");
        	});
        	
        	g_OpenselecteTaskInner = true;
        	
        	$("#selectTaskTable").jqGrid({
        		url : param['url'],
        	      datatype: 'local',
        	      mtype: 'post',		 
        	      height: getContentHeight()/1.5,
        		  width: getClientWidth()/2.05,
        		  postData : {
						"querycolumn" : JSON.stringify([ 'id','vessionNumber',"name","creator","createtime","type","operation"]),
						"idcolumn" : "id",
					},
				    sortname: "createtime",
		            sortorder: "desc",
		                
					colNames : [ 'ID',""+getLanguage("auto_1219")+"",""+getLanguage("4000_42")+"", ""+getLanguage("4000_04")+"",''+getLanguage('4000_05')+'',"type",""+getLanguage("4000_07")+""],
					colModel : [
							{
								name : 'id',
								 
								hidden : true,
								 
								width : 0
							},
							{
								name : 'vessionNumber',
							},
							{
								name : 'name',
							},
							{
								name : 'creator',sortable:false,width:100
							},
							{
								name : 'createtime'
							},
							{
								name : 'type',
								hidden: true,
							},
							{
								name : 'operation',sortable:false,
								formatter : function(cellvalue,options, rowObject) {
									
									var view = "onclick=viewFunc(this)";
									var download = "onclick=downloadFunc(this)";
									var href="href='/mainFrame/trainWeb/userControl/taskPreview.jsp?courseId="+param['courseId']+"&taskId="+options.rowId+"'";
									var taskType=rowObject[5];
									var viewVideoDetail = taskType === "videotask" ? "onclick=openVideoDetailFunc(this)": "";
									
									return taskType === "videotask" ? " <div class='btn-group'>"
										+ "<button  type='button'  class='btn btn-primary btn-sm'" + viewVideoDetail + " rowid= '" + options.rowId + "' >" + getLanguage("auto_2008") + "</button>"
										+ "</div>" :
										" <div class='btn-group'>"
										+ "<a  type='button'  class='btn btn-primary btn-sm'" + href + " target='_blank' rowid= '" + options.rowId + "' >" + getLanguage("auto_1697") + "</a>"
										+ "<button  type='button'  class='btn btn-primary btn-sm'" + download + " rowid= '" + options.rowId + "' >" + getLanguage("auto_1540") + "</button>"
										+ "</div>";
								}
							} ],
							
					viewrecords : true,
					rowNum:30,
					rowList:[30,50,100],
					/* ondblClickRow: function (rowid, irow, iCol, e) {//双击输出

			               {
			            	   selectTaskOK();  
			                }
			            }, */
			            
					pager : $("#selectTaskTable_nav"),
					multiselect: false,
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
						updatePagerIcons(table); 
						}, 0); 
					} 
				});
        	$("#selectTaskTable").jqGrid('navGrid',"#selectTaskTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            $("#selectTaskDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()/2,
                title: ""+getLanguage("auto_2598")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[
                       /*  {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                            	console.error("selectTaskOK: ");
                            	$(this).dialog("close");
                                selectTaskDlgCallBack();  
                            }
                        }, */
         				{
                        	  text:"<spring:message code='0000_close'/>",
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
		$(".selectTask_filter_cell").val("");
        selectTaskDlg_select();
        $("#selectTaskDlg").dialog("open");
        return false;
    }
	$("#query_selectTask").click(function(){
		selectTaskDlg_select();
	})
	$("#clear_selectTask").click(function(){
		
		$(".selectTask_filter_cell").val("");
	 
	})
    function selectTaskDlg_select()
    {
    	var param = {
    		 
    			"name" : $("#selectTaskTable_filter_name").val(),
    		 	"id":this_param["id"]
    		};
    		$('#selectTaskTable').jqGrid("clearGridData");
    		$("#selectTaskTable").jqGrid('appendPostData', param);
    		$("#selectTaskTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
	function useVession(target){
		return false;
	}
	function downloadFunc(target){
		
		window.location.href="/mainFrame/trainWeb/Course/downloadFile?taskId="+$(target).attr("rowid")+ "&token=" + sGet("token");
	}
	function openVideoDetailFunc(target){
		OpenSelectTaskFileVessionDetail(null,{taskid:$(target).attr("rowid"),courseId:this_param['courseId']});
	}
</script>
