<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<style>
.filterItem{
    display: flex;
    align-items: center;
    width: 20%;
}
.filterInput{
    width: 70%;
}
.filterNav{
    
}
</style>
<body>
<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
    <script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
    


    <div style="display: flex;align-items: center;padding: 20px 20px 10px 20px;">
        <div class="filterItem">
            <div class="filterLabel"><spring:message code="y_0122" />：</div>
            <div class="filterInput">
                <input type="text" id="filter_name" class="col-md-10 filter_cell"/>
            </div>
        </div>
        <div class="filterItem">
            <div class="filterLabel"><spring:message code="0000_root" />：</div>
            <div class="filterInput">
                <select name="filter_type" id="filter_type"  class="col-md-10 filter_cell">
                    <option value=""><spring:message code="4000_08" /></option>
                    <option value="0"><spring:message code="auto_1358" /></option>
                    <option value="1"><spring:message code="y_0082" /></option>
                    <option value="2"><spring:message code="y_0083" /></option>
                    <option value="3"><spring:message code="x_0132" /></option>
                    <option value="4"><spring:message code="x_0133" /></option>
                    <!-- <option value="5"><spring:message code="x_0134" /></option> -->
                    <option value="6"><spring:message code="x_0135" /></option>
                    <!-- <option value="7"><spring:message code='x_0504'/></option>
                    <option value="8"><spring:message code='z_0646'/></option>
                    <option value="9"><spring:message code='z_0647'/></option> -->
                </select>
            </div>
        </div>
        <div class="filterItem" >
            <div class="filterLabel"><spring:message code="4000_06" />：</div>
            <div class="filterInput">
                <select name="filter_state" id="filter_state" class="col-md-10 filter_cell">
                    <option value="-1"><spring:message code="4000_08" /></option>
                    <option value="0"><spring:message code="4000_10" /></option>
                    <option value="1"><spring:message code="4000_09" /></option>
                </select>
            </div>
        </div>
        <div class="filterItem" >
            <div class="filterLabel"><spring:message code="auto_2165" />：</div>
            <div class="filterInput">
                <select name="filter_state" id="filter_close" class="col-md-10 filter_cell">
                    <option value="-1"><spring:message code="4000_08" /></option>
                    <option value="0"><spring:message code="auto_1725" /></option>
                    <option value="1"><spring:message code="auto_1998" /></option>
                </select>
            </div>
        </div>
        <div class="filterItem" >
            <div class="filterLabel"><spring:message code="h_code" />：</div>
            <div class="filterInput">
                <input type="text" id="filter_code" class="col-md-12 filter_cell"/>
            </div>
        </div>
    </div>
    <div style="display: flex;justify-content: space-between;margin: 0 20px 10px 0;">
        <div class="btn-group pull-left">
            <button  type='button' class="btn btn-primary " id="add">
                <spring:message code="x_0118" />
            </button>
            <button  type='button' class="btn btn-primary " id="close">
                <spring:message code="auto_2168" />
            </button>
            <button  type='button' class="btn btn-primary " id="cancleclose">
                <spring:message code="auto_2167" />
            </button>
        </div>
        <div class="btn-group pull-right">
            <button  type='button' class="btn btn-primary " id="query">
                <spring:message code="0000_query" />
            </button>
            <button  type='button' class="newBtn btn-reset " id="clear">
                <spring:message code="0000_clear" />
            </button>
        </div>
    </div>
    
    <table id="pointsTable"></table>
    <div id="pointsTable_page"></div>
	
</form>

    
    
<script type="text/javascript">
	
    
	$(function(){
        $("#pointsTable").jqGrid({
            url : '/mainFrame/trainWeb/creditPoint/queryCreditPoint',
            datatype : 'local',
            mtype : 'post',
            jsonReader: {
                root: function (obj) {  // 指定接口返回的数据所在的根节点
                    return obj.data;  // 假设数据在接口返回的 data 属性下
                },
                id: 'id'  // 指定数据中每项的唯一标识，这里假设每项数据有唯一的 id 字段
            },
            postData : {
                "idcolumn" : "id"
            },
            colNames : [ 'ID',getLanguage('h_code'),getLanguage('4000_18'),getLanguage('y_0122'),getLanguage('y_0121'),getLanguage('0000_starttime'),getLanguage('0000_endtime'),getLanguage('4000_04'),getLanguage('4000_05'),getLanguage('y_0123'),getLanguage('4000_06'),getLanguage('auto_2083'),getLanguage('4000_07'),],
            colModel : [ {
                name : 'id',
                width : 60,
                hidden : true,
                sorttype : "int",
                editable : true
            },{
                name : 'code',
                width : 70
            },{
                name : 'type',
                width : 100
            },{
                name : 'name',
                width : 110
            },{
                name : 'isPublic',
                width : 60,
                formatter: function(cellVall) {
                    return cellVall==true ? getLanguage('auto_676') :getLanguage('auto_677')
                }
            },
            {
                name : 'startTime',
                width : 70,
                formatter: function(cellVall) {
                    return timeNumberToDate(cellVall);
                }
            },{
                name : 'endTime',
                width : 70,
                formatter: function(cellVall) {
                    return timeNumberToDate(cellVall);
                }
            },
            {
                name : 'createBy',
                width : 70
            },{
                name : 'createTime',
                width : 70,
                formatter: function(cellVall) {
                    return timeNumberToDate(cellVall);
                }
            },{
                name : 'creditPointTaskNum',
                width : 70
            },{
                name : 'state',
                width : 80,
                formatter: function(cellVall) {
                    return cellVall==true ? getLanguage('4000_09') :getLanguage('4000_10')
                }
            },{
                name : 'close',
                width : 80,
                formatter: function(cellVall) {
                    return cellVall==true ? getLanguage('auto_676') :getLanguage('auto_677')
                }
            },{
                name : 'oper',
                search:false,
                width : 120,
                title:false,
                classes: "toolTipCell",
                formatter : function(cellvalue,options, rowObject) {
                    var Fun = "onclick=openMgrPage(this)";
                    var publishOrStop = "onclick=publishOrStop(this)";
                    var copy = "onclick=handleEditOrCopy(this)";
                    var id= rowObject.id
                    var isPublic= rowObject.isPublic == true ? 1 : 0
                    var type= rowObject.type == ""+getLanguage('x_0135') ? 1 : rowObject.type == ""+getLanguage('auto_1358') ? 2 : '-1'

                    return	'<div class="btn-group table-btns" >' 
                    + "<Button type='button' class='iconBtn btn-manage'  " + Fun +  " rowid= '" + id + "' isPublic='"+ isPublic+"' specialtype='"+type+"' typeIndexo= '"+rowObject.typeIndex+"' ><span class='toolTip-top'>"+getLanguage("auto_2086")+"</span></Button>"
                                        
                    +(rowObject.state == false ?"<Button type='button'  class='iconBtn btn-publish'' " + publishOrStop +" rowid= '" +id + "' ><span class='toolTip-top'>"+getLanguage("z_0054")  +"</span></button>"
                        :"<Button type='button'  class='iconBtn btn-pause'' " + publishOrStop +" rowid= '" + id + "' ><span class='toolTip-top'>"+getLanguage("auto_2100")  +"</span></button>")
                    
                    + "<Button type='button' class='iconBtn btn-copy' "+copy+" rowid= '" + id + "' ><span class='toolTip-top'>"+getLanguage("auto_699")+"</span></Button>"
                                        
                    +"</div>"
                    ;
                }
            }],
            toolbar : [ true, "bottom" ],
            viewrecords : true,
            rowNum : 30,
            rowList : [ 30, 50, 100 ],
            pager : $("#pointsTable_page"),
            multiselect : true,
            sortname: "createTime",
			sortorder: "desc",
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $("#pointsTable").jqGrid('navGrid',"#pointsTable_page",{ 
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            searchicon : 'ace-icon fa fa-plus-circle purple',
            del : hasRight("_OTSmgr_CreditPoint_Delete_MGR"),
            delfunc : function() {
                var $jqgried = $("#pointsTable");
                var selectid = $jqgried.jqGrid( 'getGridParam', 'selarrrow');
                if (selectid.length == 0) {
                    return;
                }
                OpenConfirmDlg( ""+getLanguage("auto_1994")+"", function() {
                    var param = { "ids" : JSON .stringify(selectid) };
                    PostRequest( "/mainFrame/trainWeb/forceDelete", function(data) {
                        if (data["result"] == 'Failed') {
                            OpenMsgDlg(data["param"]);
                        }
                        reloadjqgrid();
                    }, param);
                });
            },
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });

        setJqgridWidthAutoAttr("pointsTable", "pointsTable_page");
		resizeGirdHeight("pointsTable");

        reloadjqgrid();

    })
    $('#add').click(function(params) {
        if (!hasRight("_OTSmgr_CreditPoint_Create_MGR")) {
            OpenMsgDlg("<spring:message code='0000_permission'/>");
            return;
        }
        hanlderAddOrEdit('add')
    })

    $('#clear').click(function(params) {
        $(".filter_cell").val("");
        $("#filter_state").val("-1");
        $("#filter_close").val("-1");
      
     })

    $('#query').click(function(params) {
        reloadjqgrid()
    })

    function handleEditOrCopy(target,type){
        if (!hasRight("_OTSmgr_CreditPoint_Detail_MGR")) {
            OpenMsgDlg("<spring:message code='0000_permission'/>");
            return;
        }
        let dlgType = 'copy'
        let id = $(target).attr('rowid')
        PostRequest("/mainFrame/trainWeb/creditPoint/basicInfo",function(data) {
            if (data["result"] !== 'Failed') {
                hanlderAddOrEdit(dlgType,data)
            }else{
                OpenMsgDlg(data["param"]);
            }
        }, {id});
    }

    function hanlderAddOrEdit (type,form) {
        let url = type == 'copy' ? '/mainFrame/trainWeb/creditPoint/copyCreditPoint' : '/mainFrame/trainWeb/creditPoint/addOrEditCreditPoint'
        
        openPointsControl(function (obj) {
            let req = {
                ...obj,
                startTime:obj.startTime ? timeNumberToDate(obj.startTime,true) :'',
                endTime:obj.endTime ? timeNumberToDate(obj.endTime,true) :'',
            }
            
            PostRequest(url,function(data) {
                if (data["result"] == 'Failed') {
                    OpenMsgDlg(data["param"]);
                }
                reloadjqgrid();
            }, req);

        },{typeDlg:type,form})
    }

    $('#cancleclose').click(function(params) {
        handleClose('1')
    })
    $('#close').click(function(params) {
        handleClose('0')
    })
    function handleClose(param) {
        if ( ( param == 0 &&  !hasRight("_OTSmgr_CreditPoint_Close_MGR") ) || ( param == 1 && !hasRight("_OTSmgr_CreditPoint_Open_MGR") )  ) {
				OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			}
			var $jqgried = $("#pointsTable");
			var selectid = $jqgried.jqGrid('getGridParam','selarrrow');
			if (selectid.length == 0) {
				OpenMsgDlg( getLanguage("auto_1288")  );
				return;
			}


			var msg = "";
			
			if(param == 1){
				msg = ""+getLanguage("auto_2173")+"?";
			}else{
					msg="<div>"+getLanguage("auto_2174")+"?"+				
					"<div style='display: flex;flex-direction: column;padding-top: 5px;border-top: 1px solid #ddd;margin-top: 10px;'>"+
						"<div class='inputLabel' style='height: 30px;line-height: 30px;'>"+
							getLanguage('x_0505') + ":"+
						"</div>"+
						"<div class='inputCont'>"+
							"<select id='questionnaire_canReview'>"+
								"<option value='-1' selected='selected'>" + getLanguage('x_0289') + "</option>"+
								"<option value='0'>" + getLanguage('x_0506') + "</option>"+
								"<option value='1'>" + getLanguage('x_0507') + "</option>"+
							"</select>"+
						"</div>"+
					"</div></div>";
			}
			OpenConfirmDlg(msg,function(param) {

                PostRequest("/mainFrame/trainWeb/OpenOrClose",function(data) {
                            
                    if (data["result"] == "success") { 
                        $("#pointsTable").jqGrid('setGridParam', {datatype : 'json'}).trigger('reloadGrid');
                    } else {
                        OpenBigMsgDlg(data["param"]);
                    }

                }, {"ids": JSON.stringify(selectid)  , "state":param ,"canReview": $("#confirmDlgcontent #questionnaire_canReview").val()});
            },param);
        
    }

    function publishOrStop(target) {

        if (!hasRight("_OTSmgr_CreditPoint_Detail_MGR")) {
            OpenMsgDlg("<spring:message code='0000_permission'/>");
            return;
        }

        SendRequest("/mainFrame/trainWeb/creditPoint/publishOrStop",function(data) {
                        
            if (data["result"] == "success") {
                if(data["param"]=="publish"){
                    
                    $("#pointsTable").jqGrid("setCell",$(target).attr("rowid"),"state","false");
                    $("#pointsTable").jqGrid("setCell",$(target).attr("rowid"),"state","true").trigger('reloadGrid');
                }else{
                    $("#pointsTable").jqGrid("setCell",$(target).attr("rowid"),"state","false");
                    $("#pointsTable").jqGrid("setCell",$(target).attr("rowid"),"state","true").trigger('reloadGrid');
                }
                
            } else {
                OpenMsgDlg(data["param"]);
            }
                
        }, {"id": $(target).attr("rowid")  });
    }
    
    function openMgrPage(target) {
        if (!hasRight("_OTSmgr_CreditPoint_Detail_MGR")) {
            OpenMsgDlg("<spring:message code='0000_permission'/>");
            return;
        }
        
        var row=$("#pointsTable").jqGrid("getRowData",$(target).attr("rowid"));
        var public = $(target).attr("isPublic")
        sessionStorage.setItem('currentPointIsPublic',public)
        parent.AddItem("trainWeb/points/points/index.jsp?id=" + $(target).attr("rowid") + "&isPublic="+public
            +"&specialtype="+$(target).attr("specialtype")
            +"&typeIndex="+$(target).attr("typeIndexo"),  
            row.name ,false);
    }
    
    function handleClear(params) {
        $('#filter_name').val('')
        $('#filter_type').val('')
        $('#filter_code').val('')
        $('#filter_close').val('-1')
        $('#filter_state').val('-1')
    }
    
    function reloadjqgrid(params) {
        let param  = {
            code:$('#filter_code').val(),
            name:$('#filter_name').val(),
            state:$('#filter_state').val(),
            isClose:$('#filter_close').val(),
            type:$('#filter_type').val(),
        }
        $('#pointsTable').jqGrid("clearGridData");
        $("#pointsTable").jqGrid('appendPostData', param);
        $("#pointsTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }

</script>

</body>
</html>
