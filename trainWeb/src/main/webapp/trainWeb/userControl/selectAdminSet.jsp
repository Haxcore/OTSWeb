<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="admindlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="adminTable_filter_name" class="col-md-12 filter_cell" />
				</div>
			</div>
		 
			<div  class="col-md-8 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selectAdmin">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selectAdmin">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		<span><spring:message code="auto_2441"/></span>
		<ul>

			<li><spring:message code="auto_2594"/></li>

			<li><spring:message code="auto_2595"/></li>
		</ul>
		<table id="adminTable">
		</table>
		<div id="adminTable_nav"></div>
 
</div>

<script type="text/javascript" language="javascript">

    var admindlgCallBack = null;
	var g_OpenselecteAdminInner = false;
	var params;
    function openAdminSetDlgInner(callBack,param) {
 		debugger;
        admindlgCallBack = callBack;
        this.params=param;
        if (!g_OpenselecteAdminInner) {
        	g_OpenselecteAdminInner = true;
        	
        	//权限管理####################################################################################
            $("#adminTable" ).jqGrid({ 
                datatype: "local",
                url:   '/mainFrame/trainWeb/queryTrainAdmin',
                width: getClientWidth()-130,
                height: getClientHeight()-400,
                pager: '#adminTable_nav',
                mtype: 'post',
                rownumbers: true,
                postData: { "querycolumn": JSON.stringify(['id', 'code', 'name', 'dep' ]), "idcolumn": "id" },
                colNames: [ 'id', ''+getLanguage('auto_638')+'', ''+getLanguage('4000_42')+'', ''+getLanguage('2001_10')+''],
                colModel: [
                	
                	{name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
                 { name: 'code',  width : 100, sorttype: "text", editable: true, editrules: { required: true} },

                            { name: 'name',   width : 200, sorttype: "text",   editable: true, editrules: { required: true } },
                            { name: 'dep',   width : 250,sorttype: "text",  editable: true } 

                ],
                
                multiselect: true,
                caption: null,
                viewrecords: true,
               
                rowNum: 30,
                rowList: [30, 50, 100,500],
                sortname: "quartersname",
                sortorder: "asc",

                gridComplete: function (pgButton) {
              
                }
            });
			//下方菜单栏
            $("#adminTable" ).jqGrid('navGrid', "#adminTable_nav"  , {
                edit: false,
                add:  true,
                del:  true,
                addtitle: ""+getLanguage("3000_8")+"", 
                deltitle: ""+getLanguage("3000_7")+"",  
                addfunc: function () {
                   	OpenselecteEmployee(function(data, dataArr){  
	               		 var g_data = dataArr;
	               		 console.error(""+getLanguage("auto_2596")+"", data, dataArr)
		                PostRequest( "/mainFrame/trainWeb/addTrainAdmin", function (data) {
                           if (data["result"] == "Failed") {
                               OpenMsgDlg( data["param"]);
                           } else {           	   
                        	   $.each(g_data, function(i,v){
                        		   $("#adminTable").jqGrid('addRowData', v["id"], v);
                        	   });
                        		$("#adminTable").jqGrid('setGridParam', {
                        			datatype : 'json'
                        		}).trigger('reloadGrid');
                           }
                        }, {"id": params["id"],"employeeids" :JSON.stringify(data),"type":params["type"]});   
                   });
                },
                search: false,
                delfunc: function () {

                    OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
                    	  
                    	var ids = $("#adminTable"  ).jqGrid('getGridParam', 'selarrrow');
                    	
                        PostRequest( "/mainFrame/trainWeb/delTrainAdmin", function (data) {

                            if (data["result"] == "Failed") {
                                OpenMsgDlg(  data["param"]);
                            }
                            else {
	                            for(var i=ids.length-1; i>=0; i--){
	                            	$("#adminTable" ).jqGrid("delRowData", ids[i]);		
	                           }
	                        	$("#adminTable").jqGrid('setGridParam', {
                                    datatype : 'json',
                                    page:1
	                    		}).trigger('reloadGrid');
	                        	
                            }
                        	},  {"id": params["id"],"employeeids" :JSON.stringify(ids),"type":params["type"]});

                    }
                    );
                }
            });
            $("#admindlg").dialog({
            	closeText:""+getLanguage("0000_close")+"",
                autoOpen: false,
                title: ""+getLanguage("auto_2451")+"",
                width: getClientWidth()-100,
                modal: true,
                appendTo: "form",
                buttons:[
	                {
	                    text: ""+getLanguage("0000_ok")+"",
	                    "class": "btn btn-primary btn-minier",
	                    click: function () { 
	                    	  $(this).dialog("close");
	                    }
	                },
					{
	                    text: ""+getLanguage("0000_cancle")+"",
	                    "class": "btn btn-default btn-minier",
	                    click: function () {
	                        $(this).dialog("close");

	                    }
	                }
            	] ,
                close: function () {

                }
            });

            $("#gbox_adminTable").css("width", "100%");
            $("#gview_adminTable").css("width", "100%");
            $(".ui-jqgrid-hdiv", "#gview_adminTable").css("width", "100%");
            $(".ui-jqgrid-bdiv", "#gview_adminTable").css("width", "100%");
            $("#adminTable_nav").css("width", "100%");
          //权限管理####################################################################################
        }
        $("#admindlg .filter_cell").val("");
        adminReload();
        $("#admindlg").dialog("open");
        return false;
    }
	$("#query_selectAdmin").click(function(){ 
		adminReload();
	})
	 
	$("#clear_selectAdmin").click(function(){  	 
       $("#admindlg .filter_cell").val("");
    })
        	
	/*  function selectAdminOK() {  //将选择的行打包json数组输出
    var $jqgrid = $("#adminTable");
    	var id  = $jqgrid.jqGrid('getGridParam', 'selrow');
    	 
    if(id != null)
    	{
    		  
    	 
    		admindlgCallBack($jqgrid.jqGrid('getRowData', id));
    	}	 
        $("#admindlg").dialog("close");
    } */
    function adminReload()
    {
    	var param = {
    		 	"id":params["id"],
    		 	"type":params["type"],
    		 	"name":$("#adminTable_filter_name").val()
    		};
    		$('#adminTable').jqGrid("clearGridData");
    		$("#adminTable").jqGrid('appendPostData', param);
    		$("#adminTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
</script>
