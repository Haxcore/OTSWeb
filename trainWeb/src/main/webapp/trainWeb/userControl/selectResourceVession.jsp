<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectResourceDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectResourceTable_filter_name" class="col-md-12 filter_cell" />
				</div>
			</div>
		 
			<div  class="col-md-8 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selectResource">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selectResource">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		
		<div class="row-fluid">
		   	<table id="selectResourceTable"></table>
    		<div id="selectResourceTable_nav"></div>
		</div>

	<div id="sourcefiledlg" style="display: none">
		<table id="scormFileTable">
		</table>
		<div id="scormFileTable_nav"></div>
	</div>

</div>

<script type="text/javascript" language="javascript">

    var selectResourceDlgCallBack = null;
	var g_OpenselecteResourceInner = false;
	var this_param;
    function openSelecteResourceVessionInner(callBack,param) {
    	this_param=param;
        selectResourceDlgCallBack = callBack;
        var canDown= this_param.canDown;
		var canView = this_param.canView;
		var sourceid= this_param.id;
		
        if (!g_OpenselecteResourceInner) {
        	
        	$("#clear_selectResource").click(function(){
        		$("#selectResourceDlg .filter_cell").val("");
        	});
        	
        	g_OpenselecteResourceInner = true;
        	
        	$("#selectResourceTable").jqGrid({
        		url : param['url'],
        	      datatype: 'local',
        	      mtype: 'post',		 
        	      height: getContentHeight()/1.5,
        		  width: getClientWidth()/2 + 230,
        		  postData : {
						"querycolumn" : JSON.stringify([ 'id','vessionNumber',"name","resourcetype","resourcetypeText","updater","updatetime","viewcount","collectcount","previewUrl",'viewRight','downLoadRight','adminRight',"operation"]),
						"idcolumn" : "id",
					},
				    sortname: "updatetime",
		            sortorder: "desc",
		                
					colNames : [ 'ID',
					             getLanguage("auto_1219"),/*版本号*/
					             getLanguage("4000_42"),/*名称*/
					             getLanguage("4000_18"),/*类型*/
					             getLanguage('4000_18'),/*类型*/
					             getLanguage('auto_2453'),/*更新人*/
					             getLanguage("auto_2352"),/*更新时间*/
					             getLanguage("auto_2454"),/*点击次数*/
					             getLanguage("auto_2455"),/*收藏次数*/
					             "previewUrl","viewRight","downLoadRight","adminRight",					             
					             getLanguage("4000_07")],
					colModel : [
							{
								name : 'id',
								hidden : true,
								width : 0
							},
							{
								name : 'vessionNumber',
								width:80,
								sortable:false
							},
							{
								name : 'name',
								width:150,
								sortable:false
							},
							{
								name : 'resourcetype',
								hidden:true,
							},
							{
								name : 'resourcetypeText',
								sortable:false,
								width:80,
							},
							{
								name : 'updater',
								width:100,
								sortable:false
							},
							{
								name : 'updatetime',
								width :130,
								sortable:false
							},
							{
								name : 'viewcount',
								width:80,
								sortable:false
							},
							{
								name : 'collectcount',
								width:80,
								sortable:false
							},
							{
								name:'previewUrl',
								hidden:true
							},
							{
								name:'viewRight',
								hidden:true
							},
							{
								name:'downLoadRight',
								hidden:true
							},
							{
								name:'adminRight',
								hidden:true
							},
							{
								name : 'operation',sortable:false,width :300,
								formatter : function(cellvalue,options, rowObject) {
									
									var view = "onclick=openResourceView(this)";
									var download = "onclick=downloadResourceFunc(this)";
									var changePostion = "onclick=changePositionFunc(this)";
									return " <div class='btn-group'>"
											+ ( rowObject[10] == "1"  ? "<button  type='button'  class='btn btn-primary btn-sm'  " + view + " rowid= '" + options.rowId + "' >"+getLanguage("auto_803")+"</button>":"")
											+ ( rowObject[11] == "1"  ? "<button  type='button'  class='btn btn-primary btn-sm'" + download + " rowid= '" + options.rowId + "' >"+getLanguage("auto_1540")+"</button>":"")
											+ ( this_param.id != rowObject[0] && rowObject[12] == "1"  ? "<button  type='button'  class='btn btn-primary btn-sm'" + changePostion + " rowid= '" + options.rowId + "' >" + getLanguage('x_0716') + "</button>" : "")
 											+"</div>";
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
			            
					pager : $("#selectResourceTable_nav"),
					multiselect: false,
					loadComplete : function() {
						var table = this;
						setTimeout(function(){	 
						updatePagerIcons(table); 
						}, 0); 
					} 
				});
        	$("#selectResourceTable").jqGrid('navGrid',"#selectResourceTable_nav",{
        		edit : false,
				del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            $("#selectResourceDlg").dialog({
                autoOpen: false,
				width:getClientWidth()/2 +250,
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
                                selectResourceDlgCallBack();  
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
					if(selectResourceDlgCallBack){
						selectResourceDlgCallBack();
					}

                }
            });
            
            $("#scormFileTable" ).jqGrid({ 
                datatype: "local",
                
                width: getClientWidth()/2 +80,
                height: 500,
                pager: '#scormFileTable_nav',
                mtype: 'post',
                rownumbers: true,
    
                colNames: [ ''+getLanguage('4000_07')+'', ''+getLanguage('auto_698')+'', ''+getLanguage('auto_698')+'','srcid'],
                colModel: [ 
                    {
							name : 'oper', width:100,
							formatter : function(cellvalue,
									options, rowObject) {
								 
								var ViewFun = "onclick=openResourceViewEx(this)";
								
								return  "<div class='btn-group' > <button     type='button' class='btn btn-primary btn-sm'  " + ViewFun + " rowid= '" + options.rowId + "' >"+getLanguage("auto_1697")+"</button> </div>"; 
							}
						}
                	, 
              	  { name: 'name',  width : 100, sorttype: "text", editable: true, editrules: { required: true} },

                	  { name: 'file', hidden:true, width : 100, sorttype: "text", editable: true, editrules: { required: true} },

                	  { name: 'srcid', hidden:true, width : 100, sorttype: "text", editable: true, editrules: { required: true} } 



                ],
               
                multiselect: false,
                caption: null,
                viewrecords: true,
                shrinkToFit: false,
                rownumbers: true,
                rowList: [],
                pgbuttons: false,
                pginput: false,
                

                gridComplete: function (pgButton) {
                    
                }
            });


            $("#scormFileTable"  ).jqGrid('navGrid', "#scormFileTable_nav" , {
                edit: false,
                add:  false,
                del:  false,
                search: false 
            });
            
            $("#sourcefiledlg").dialog({closeText:""+getLanguage("0000_close")+"",
                autoOpen: false,
                
                width: getClientWidth()/2 +100,
                title: ""+getLanguage("auto_803")+"",
                modal: true,
                appendTo: "form",
                buttons:[

              
 {
                    text: ""+getLanguage("0000_close")+"",
                    "class": "btn btn-default btn-minier",
                    click: function () {
                        $(this).dialog("close");

                        
                    }
                }



            ]  ,
                close: function () {

                }
            });
            
            
            
        } 
        selectResourceDlg_select();
        $("#selectResourceDlg").dialog("open");
        return false;
    }
	$("#query_selectResource").click(function(){
		selectResourceDlg_select();
	})
	$("#clear_selectResource").click(function(){
		
		$(".selectTask_filter_cell").val("");
	 
	})
    function selectResourceDlg_select()
    {
    	var param = {
    		 
    			"name" : $("#selectResourceTable_filter_name").val(),
    		 	"id":this_param["id"]
    		};
    		$('#selectResourceTable').jqGrid("clearGridData");
    		$("#selectResourceTable").jqGrid('appendPostData', param);
    		$("#selectResourceTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
 
	
	 function openResourceViewEx(target)
     {
     	var rowdata = $("#scormFileTable").jqGrid('getRowData', $(target).attr("rowid"));
     	
     	window.open("/mainFrame//trainWeb/userControl/preViewCommonFile.jsp?type=1&file=" +rowdata["file"]  , "_blank"); 
      	UpResourceViewCount(rowdata["srcid"]);
     }
	 
	 
	function openResourceView(target) {
		var rowdata = $("#selectResourceTable").jqGrid('getRowData',
				$(target).attr("rowid"));

		if (rowdata["resourcetype"] == "1") {
			var files = rowdata["previewUrl"].split(",")

			$('#scormFileTable').jqGrid("clearGridData");

			for (var i = 0; i < files.length; ++i) {

				var tempList = files[i].split("/");

				var name = tempList[tempList.length - 1];

				$("#scormFileTable").jqGrid("addRowData", i, {
					"file" : files[i],
					"name" : name,
					"srcid" : $(target).attr("rowid")
				});

			}

			$("#sourcefiledlg").dialog("open");
		} else if (rowdata["resourcetype"] == "8") {
			window.open(rowdata["preVewUrl"], "_blank");
			UpResourceViewCount($(target).attr("rowid"));
        } else if (rowdata["resourcetype"] == "5") {
            PostRequest("/mainFrame/trainWeb/videoProcessComplete", function(data) {
                if (data.completed) {
                    UpResourceViewCount($(target).attr("rowid"));
			        window.open("/mainFrame//trainWeb/userControl/preViewCommonFile.jsp?type=" + rowdata["resourcetype"] + "&file=" + rowdata["previewUrl"], "_blank");
                } else {
                    OpenMsgDlg("" + getLanguage("x_0011") + "");
                }
            }, {"id": $(target).attr("rowid")});
        } else {
			UpResourceViewCount($(target).attr("rowid"));
			window.open(
					"/mainFrame//trainWeb/userControl/preViewCommonFile.jsp?type="
							+ rowdata["resourcetype"] + "&file="
							+ rowdata["previewUrl"], "_blank");
		}
	}

	function UpResourceViewCount(id) {
		PostRequest("/mainFrame/trainWeb/addViewCount", function(data) {
			HidenLoading();
			var tds = $("#selectResourceTable #" + id).find("td");
			$(tds[tds.length - 7]).html(data["param"]);
		}, {
			"id" : id
		});
	}
	function downloadResourceFunc(target) {
        let resourcetype = $("#selectResourceTable").jqGrid('getRowData', $(target).attr("rowid")).resourcetype;
        if (resourcetype == "5") {
            PostRequest("/mainFrame/trainWeb/videoProcessComplete", function(data) {
                if (data.completed) {
                    UpResourceViewCount($(target).attr("rowid"));
		            downloadfileFunc("/mainFrame/trainWeb/downloadFile?id="	+ $(target).attr("rowid") + "&token=" + sGet("token"));
                } else {
                    OpenMsgDlg("" + getLanguage("x_0010") + "");
                }
            }, {"id": $(target).attr("rowid")})
        } else {
            UpResourceViewCount($(target).attr("rowid"));
		    downloadfileFunc("/mainFrame/trainWeb/downloadFile?id="	+ $(target).attr("rowid") + "&token=" + sGet("token"));
        }
	}

	function reloadTable(){
		$("#selectResourceTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
	}

	function changePositionFunc(target) {
		PostRequest("/mainFrame/trainWeb/changeResourceVerPostion", function(data) {

			if (data["result"] == "success") {
				OpenMsgDlg(getLanguage('x_0717'));
				reloadTable();
			}
			
			}, {
				"id" : $(target).attr("rowid"),
				"sourceid":this_param.id,
			});
	}
</script>
