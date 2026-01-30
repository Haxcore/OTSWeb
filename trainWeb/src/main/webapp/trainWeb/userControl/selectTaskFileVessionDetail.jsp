<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectTaskDetailDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectTaskDetailTable_filter_name" class="col-md-12 selectTask_task_detail_cell" />
				</div>
			</div>

			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="auto_1659"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectTaskDetailTable_filter_lecname" class="col-md-12 selectTask_task_detail_cell" />
				</div>
			</div>
		 
			<div  class="col-md-4 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selectTaskDetail">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selectTaskDetail">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		
		<div class="row-fluid">
		   	<table id="selectTaskDetailTable"></table>
    		<div id="selectTaskDetailTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var selectTaskDetailDlgCallBack = null;
	var g_OpenselecteTaskDetailInner = false;
	var this_param;
    function OpenSelectTaskFileVessionDetailInner(callBack,param) {
		
		console.error("OpenSelectTaskFileVessionDetailInner",param)
    	this_param=param;
        selectTaskDetailDlgCallBack = callBack;
        
        if (!g_OpenselecteTaskDetailInner) {
        	
        	$("#clear_selectTaskDetail").click(function(){
        		$("#selectTaskDetailDlg .selectTask_task_detail_cell").val("");
        	});
        	
        	g_OpenselecteTaskDetailInner = true;
        	
        	$("#selectTaskDetailTable").jqGrid({
				  url : "/mainFrame/trainWeb/Course/selectTaskVessionDetail",
        	      datatype: 'local',
        	      mtype: 'post',		 
        	      height: getContentHeight()/1.5,
        		  width: 750,
        		  postData : {
						"querycolumn" : JSON.stringify([ 'id','name','lecture','lectureid',"operation"]),
						"idcolumn" : "id",
					},
				    sortname: "createtime",
		            sortorder: "desc",
		                
					colNames : [ 'ID',getLanguage("auto_1993"),getLanguage("auto_1659"),'lectureid',getLanguage("4000_07")],
					colModel : [
							{
								name : 'id',
								 
								hidden : true,
							},
							{
								name : 'name',
								width: 400,
							},
							{
								name : 'lecture',
								width: 100,
							},
							{
								name : 'lectureid',
								hidden: true,
							},
							{
								name : 'operation',sortable:false,
								formatter : function(cellvalue,options, rowObject) {
									
									 var download = "onclick=downloadTaskDetailFunc(this)";
									 var viewFun = "onclick=videwTaskDetailFunc(this)";
  									
									return 	" <div class='btn-group'>"

										+ "<button  type='button'  class='btn btn-primary btn-sm'" + viewFun + " rowid= '" + options.rowId + "' >" + getLanguage("auto_1697") + "</button>"
										+ "<button  type='button'  class='btn btn-primary btn-sm'" + download + " rowid= '" + options.rowId + "' >" + getLanguage("auto_1540") + "</button>"
										+ "</div>";
								}
							} ],
							
					viewrecords : true,
					rowNum:30,
					rowList:[30,50,100],			            
					pager : $("#selectTaskDetailTable_nav"),
					multiselect: false,
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
						updatePagerIcons(table); 
						}, 0); 
					} 
				});
        	$("#selectTaskDetailTable").jqGrid('navGrid',"#selectTaskDetailTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            $("#selectTaskDetailDlg").dialog({
                autoOpen: false,
            	width: 800,
                title: ""+getLanguage("auto_655")+"",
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
                                selectTaskDetailDlgCallBack();  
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
		$(".selectTask_task_detail_cell").val("");
        selectTaskDetailDlg_select();
        $("#selectTaskDetailDlg").dialog("open");
        return false;
    }
	$("#query_selectTaskDetail").click(function(){
		selectTaskDetailDlg_select();
	})
	$("#clear_selectTaskDetail").click(function(){
		
		$(".selectTask_task_detail_cell").val("");
	 
	})
    function selectTaskDetailDlg_select()
    {
    	var param = {
    		 
				"name" : $("#selectTaskDetailTable_filter_name").val(),
				"lecName" : $("#selectTaskDetailTable_filter_lecname").val(),				
    		 	"id":this_param["taskid"]
    		};
    		$('#selectTaskDetailTable').jqGrid("clearGridData");
    		$("#selectTaskDetailTable").jqGrid('appendPostData', param);
    		$("#selectTaskDetailTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}

	function downloadTaskDetailFunc(target){
		
		PostRequest("/mainFrame/trainWeb/videoProcessComplete", function(data) {
                    if (data.completed) {
						window.location.href="/mainFrame/trainWeb/Course/downloadFile?taskId="+this_param["taskid"]+"&itemid="+$(target).attr("rowid");
                    } else {
                        OpenMsgDlg(getLanguage("x_0010"));
                    }
		}, {"id": $(target).attr("rowid"),"fromType":"fromCourse"});
	}

	
	function videwTaskDetailFunc(target){
		PostRequest("/mainFrame/trainWeb/videoProcessComplete", function(data) {
                    if (data.completed) {
					   
						var alink = document.createElement('a');
						alink.setAttribute("type","button");
						alink.setAttribute("class",'btn btn-primary btn-sm');
						alink.setAttribute("target","_blank");
						alink.setAttribute("href","/mainFrame/trainWeb/userControl/taskPreview.jsp?courseId="+this_param['courseId']+"&taskId="+this_param['taskid']+"&itemId="+$(target).attr("rowid"));
						document.body.appendChild(alink);
						alink.click();
						document.body.removeChild(alink);
						
                    } else {
                        OpenMsgDlg(getLanguage("x_0011"));
                    }
		}, {"id": $(target).attr("rowid"),"fromType":"fromCourse"});
	}

</script>
