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
    width: 22%;
    margin-right: 30px;
}
.filterInput{
    flex: 1;
}
.filterNav{
    display: flex;
    align-items: center;
}
</style>
<body>
<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
    <script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
    

    <div class="filterNav" style="padding: 20px;">
        <div style="display: flex;width: 80%;">
            <div class="filterItem">
                <div class="filterLabel"><spring:message code="4000_16" />：</div>
                <div class="filterInput">
                    <input type="text" id="filter_name" class="col-md-12 filter_cell"/>
                </div>
            </div>
            <div class="filterItem">
                <div class="filterLabel"><spring:message code="4000_02" />：</div>
                <div class="filterInput">
                    <input type="text" id="filter_type" class="col-md-12 filter_cell" readonly/>
                    <input type="hidden" id="filter_typeid" class="col-md-12 filter_cell"/>
                </div>
            </div>
            <div class="filterItem">
                <div class="filterLabel"><spring:message code="4000_06" />：</div>
                <div class="filterInput">
                    <select name="filter_state" id="filter_state" class="col-md-12 filter_cell">
                        <option value="-1"><spring:message code="4000_08" /></option>
                        <option value="0"><spring:message code="4000_10" /></option>
                        <option value="1"><spring:message code="4000_09" /></option>
                    </select>
                </div>
            </div>
            <div class="filterItem">
                <div class="filterLabel"><spring:message code="x_0108" />：</div>
                <div class="filterInput">
                    <input type="text" id="filter_code" class="col-md-12 filter_cell"/>
                </div>
            </div>
        </div>
 
        <div class="btn-group pull-right">
            <button  type='button' class="btn btn-primary " id="add">
                <spring:message code="3000_43" />
            </button>
            <button  type='button' class="btn btn-primary " id="query">
                <spring:message code="0000_query" />
            </button>
            <button  type='button' class="newBtn btn-reset " id="clear">
                <spring:message code="0000_clear" />
            </button>
        </div>
        
        
    </div>
    <table id="pointStoreTable"></table>
    <div id="pointStoreTable_page"></div>
	
</form>

    
    
<script type="text/javascript">

    let tableDta = []
	$(function(){
        $("#pointStoreTable").jqGrid({
            url : '/mainFrame/trainWeb/creditMall/queryCreditGoods',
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
            colNames : [ 'ID',getLanguage('h_code'),getLanguage('y_0118'),getLanguage('4000_02'),getLanguage('y_0119'),getLanguage('y_0120'),getLanguage('4000_04'),getLanguage('4000_05'),getLanguage('y_0136'),getLanguage('auto_1989'),getLanguage('y_0121'),getLanguage('4000_06'),getLanguage('4000_07')],
            colModel : [ {
                name : 'id',
                width : 60,
                hidden : true,
                sorttype : "int",
                editable : true
            },{
                name : 'code',
                width : 90
            },{
                name : 'name',
                width : 100,
                sortable: false
            },{
                name : 'type',
                width : 100, 
                sortable: false
            },{
                name : 'creditPointNum',
                width : 60
            },{
                name : 'stock',
                width : 60
            },{
                name : 'createBy',
                width : 70
            },{
                name : 'createTime',
                width : 70,
                formatter: function(cellVall) {
                    return timeNumberToDate(cellVall);
                }
            },{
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
            },{
                name : 'isPublic',
                width : 100,
                formatter: function(cellVall) {
                    return cellVall== true ? ''+getLanguage('auto_676') :''+getLanguage('auto_677')
                }
            },{
                name : 'pubState',
                width : 90,
                formatter: function(cellVall) {
                    return cellVall == true ? ''+getLanguage('4000_09') : getLanguage('4000_10')
                }
            },{
                name : 'oper',
                search:false,
                width : 120,
                sortable: false,
                title:false,
                classes: "toolTipCell",
                formatter : function(cellvalue,options, rowObject) {
                    var Fun = "onclick=openMgrPage(this)";
                    var publishOrStop = "onclick=publishOrStop(this)";
                    var copy = "onclick=hanlderCopy(this)";
                    var id= rowObject.id

                    return		'<div class="btn-group table-btns" >' 
                    + "<Button type='button' class='iconBtn btn-manage'  " + Fun +  " rowid= '" + id +"' ><span class='toolTip-top'>"+getLanguage("auto_2086")+"</span></Button>"
                                        
                    +(rowObject.pubState == false ?"<Button type='button'  class='iconBtn btn-publish'' " + publishOrStop +" rowid= '" +id + "' ><span class='toolTip-top'>"+getLanguage("z_0054")  +"</span></button>"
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
            sortname: "createTime",
			sortorder: "desc",
            pager : $("#pointStoreTable_page"),
            multiselect : true,
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $("#pointStoreTable").jqGrid('navGrid',"#pointStoreTable_page",{ 
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            searchicon : 'ace-icon fa fa-plus-circle purple',
            del : hasRight("_OTSmgr_CreditGoods_Delete_MGR"),
            delfunc : function() {
                var $jqgried = $("#pointStoreTable");
                var selectid = $jqgried.jqGrid('getGridParam','selarrrow');
                if (selectid.length == 0) {
                    OpenMsgDlg(""+getLanguage("auto_2671")+"");
                    return;
                }
											
                OpenConfirmDlg( ""+getLanguage("auto_1994")+"", function() {
                    var param = { "ids" : JSON .stringify(selectid) };
                    PostRequest( "/mainFrame/trainWeb/creditMall/deleteCreditGoods", function(data) {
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

        setJqgridWidthAutoAttr("pointStoreTable", "pointStoreTable_page");
		resizeGirdHeight("pointStoreTable");

        reloadjqgrid();

    })
    $('#add').click(function() {

        if (!hasRight("_OTSmgr_CreditGoods_Create_MGR")) {
            OpenMsgDlg("<spring:message code='0000_permission'/>");
            return;
        }
        let param = {
            url:'/mainFrame/trainWeb/creditMall/addOrEditCreditGoods',
            dialogParam:{ typeDlg:'add'}
        }
        handlerSubmit(param)

    })

    $('#clear').click(function(params) {
        $('#filter_name').val('')
        $('#filter_code').val('')
        $('#filter_state').val('-1')
        $('#filter_type').val('')
        $('#filter_typeid').val('')
    })
    $('#query').click(function(params) {
        reloadjqgrid()
    })

    function publishOrStop(target) {

        if (!hasRight("_OTSmgr_CreditGoods_MGR")) {
            OpenMsgDlg("<spring:message code='0000_permission'/>");
            return;
        }
        
        SendRequest("/mainFrame/trainWeb/creditMall/publishOrStop",function(data) {
                        
            if (data["result"] == "success") {
                if(data["param"]=="publish"){
                    
                    $("#pointStoreTable").jqGrid("setCell",$(target).attr("rowid"),"pubState",false);
                    $("#pointStoreTable").jqGrid("setCell",$(target).attr("rowid"),"pubState",true).trigger('reloadGrid');
                }else{
                    $("#pointStoreTable").jqGrid("setCell",$(target).attr("rowid"),"pubState",false);
                    $("#pointStoreTable").jqGrid("setCell",$(target).attr("rowid"),"pubState",true).trigger('reloadGrid');
                }
                
            } else {
                OpenMsgDlg(data["param"]);
            }
                
        }, {"id": $(target).attr("rowid")  });
    }

    function openMgrPage(target) {
        if (!hasRight("_OTSmgr_CreditGoods_MGR")) {
            OpenMsgDlg("<spring:message code='0000_permission'/>");
            return;
        }
        
        var row=$("#pointStoreTable").jqGrid("getRowData",$(target).attr("rowid"));
        let name = row.name.length >= 20 ? row.name.slice(0,16)+'...' : row.name
    	parent.AddItem("trainWeb/points/store/index.jsp?id=" + $(target).attr("rowid"),  name ,false);
    }

    function hanlderCopy(target,type){

        if (!hasRight("_OTSmgr_CreditGoods_MGR")) {
            OpenMsgDlg("<spring:message code='0000_permission'/>");
            return;
        }

        let id = $(target).attr('rowid')
        let url  = '/mainFrame/trainWeb/creditMall/copyCreditGoods'

        PostRequest("/mainFrame/trainWeb/creditMall/queryCreditGoodsBasicInfo",function(data) {
            
            if (data["result"] !== "Failed") {
                let param = {
                    url,
                    dialogParam:{typeDlg:'copy',form:data}
                }
                handlerSubmit(param)
               
            } else {
                OpenMsgDlg(data["param"]);
            }		
        }, {id})
    }


    function handlerSubmit(param){
        const {url,dialogParam} = param
        if (!hasRight("2001_OTSmgr_37")) {//是否被设为管理员
            OpenMsgDlg("<spring:message code='0000_permission'/>");
            return false;
        }
        openAddGoodsControl(function(obj) {
            
            const formData = new FormData();
            formData.append("token", sGet('token'));

            Object.keys(obj).forEach(key=>{
                if(key === 'fromFile' && obj.fromFile.length>0){
                    obj.fromFile.map(el=>{
                        formData.append('fromFile', el);
                    })

                }else{
                    formData.append(key, obj[key]);
                }
            })

            PostRequestPlugin({
                src: url,
                processData: false,
                contentType: false,
                needshowloading: true,
                data: formData,
                callback: function(data){

                    if (data["result"] !== "Failed") {
                        reloadjqgrid();
                    } else {
                        OpenMsgDlg(data["param"]);
                        return;
                    }														 
                }
            });

        },dialogParam)
    }
    

    $('#filter_type').click(function(params) {
        OpenselectCommonTree(function(data) {
            $('#filter_type').val(data.name)
            $('#filter_typeid').val(data.id)
        }, { 
            url:'/mainFrame/trainWeb/queryTypeTree',
            rootid:'creditGoodsTree'
        });
       
    })
    
    function reloadjqgrid(params) {
        let param  = {
            code:$('#filter_code').val(),
            name:$('#filter_name').val(),
            typeid:$('#filter_typeid').val(),
            state:$('#filter_state').val(),
        }
        $('#pointStoreTable').jqGrid("clearGridData");
        $("#pointStoreTable").jqGrid('appendPostData', param);
        $("#pointStoreTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }

</script>

</body>
</html>
