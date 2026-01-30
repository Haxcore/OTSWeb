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

</style>
<body>

<form>

    <!-- 人才库鉴定结果证书数量 -->
    <div id="g_cerNumControlDom" style="display: none;">
        
        <table id="cerNumTable"></table>
        <div id="cerNumTable_nav"></div>
    </div>


    <!-- 详情中的证书数量 -->
    <div id="d_cerNumControlInnerDom" style="display: none;">
        
        <table id="d_cerNumInnerTable"></table>
        <div id="d_cerNumInnerTable_nav"></div>
        
    </div>
</form>
    

<script type="text/javascript">

var g_cerNumControlDlg = null
var g_cerNumCallBack = null
var g_cerNumParam = null
var g_cerNumControlInner = false
var queryParam={}
var colNamesParam=[]

function openCerNumControlInner (param) {
    
    g_cerNumParam=param;
    let column = []
    let title = ''

    if(param.type=='talentCert'){//人才库证书
        column=['id','name','planArry','typeName','acquireTime']
        colNamesParam=['ID',getLanguage('x_0054'),getLanguage('y_0030'),getLanguage('z_0812'),getLanguage('z_0813')]
        title = getLanguage('z_0817')
    }else if(param.type == 'trainingCert'){//技能证书
        column=['id','name','sgArry','typeName','acquireTime',]
        colNamesParam=['ID',getLanguage('x_0054'),getLanguage('z_0820'),getLanguage('z_0812'),getLanguage('z_0813'),]
        title = getLanguage('z_0818')

    }else if(param.type == 'medal'){//勋章
        column=['id','name','typeName','trainBasic','acquireTime']
        colNamesParam=['ID',getLanguage('z_0821'),getLanguage('0000_root'),getLanguage('z_0816'),getLanguage('z_0813')]
        title = getLanguage('z_0819')
    }else if(param.type == 'allCert'){//全部类型（个人中心）
        column=['id','name','details','typeName','acquireTime']
        colNamesParam=['ID',getLanguage('x_0054'),getLanguage('z_0822'),getLanguage('z_0812'),getLanguage('z_0813')]
        title = getLanguage('z_0823')
    }
    
    queryParam ={
        "idcolumn" : "id",
        id:'',
        type:param.type,
        employeeId:param.id,
        "querycolumn":JSON.stringify(column),
    }

    if(!g_cerNumControlInner){

        g_cerNumControlInner =true
    
        g_cerNumControlDlg = $("#g_cerNumControlDom").dialog({
            autoOpen : false,
            width : getContentWidth()*0.7,
            height:getClientHeight()*0.71,
            modal : true,
            appendTo : "form",
            draggable : true,
            resizeable : false,
            buttons : [{
                    text : "<spring:message code='0000_ok'/>",
                    "class" : "btn btn-primary btn-minier",
                    click : function() {
                        g_cerNumControlDlg.dialog("close");
                    }
                },
                {
                    text : "<spring:message code='0000_cancle'/>",
                    "class" : "btn btn-default btn-minier",
                    click : function() {
                        g_cerNumControlDlg.dialog("close");
                    }
                }
            ],
            close : function() {
                g_cerNumControlDlg.dialog("close");
            },
        });
        
        $("#cerNumTable").jqGrid({
            url : '/mainFrame/trainWeb/cert/getCertOrMedalDetail',
            datatype : 'local',
            mtype : 'post',
            height:getClientHeight()*0.47,
            width : getContentWidth()*0.68,
            postData : queryParam,
            colModel : [
                {
                    name : 'id',
                    hidden : true,
                },
                {
                    name : 'name',
                    width : 100,
                },
                {
                    name : '',
                    width : 180,
                    formatter : function(cellvalue, options, rowObject) {

                        let type = g_cerNumParam.type
                        if(type == 'medal'){
                            return cellvalue
                        }

                        let list = !IsNull(cellvalue) ? JSON.parse(cellvalue) : []
                        let result = ''
                        if(list?.length){
                            list.map(el=>{
                                if(type == 'talentCert' || (type == 'allCert' && rowObject[3] == getLanguage('x_0081'))){
                                    result = '<div style="margin:5px 0">'+el.talentPool+'</div>' + result
                                }else if(type == 'trainingCert'|| (type == 'allCert' && rowObject[3] == getLanguage('x_0082'))){
                                    result = '<div style="margin:5px 0">'+
                                        '<span>'+el.title+'</span>'+
                                        '<span style="color:#ff5133;padding-left:3px">('+el.parent+')</span>'+
                                        '</div>' + result
                                }
                            })
                        }

                        return result 
                    }
                },{
                    name : 'typeName',
                    width : 110,
                },
                {
                    name : 'cquireTime',
                    width : 110,
                }
            ], 
            viewrecords : true,
            sortname:"acquireTime",
			sortorder:'desc',
            rowNum : 30,
            multiselect: false,
            rowList : [ 30, 50, 100 ],			
            pager : $("#cerNumTable_nav"),
            loadComplete : function() {
                var table = this;
                
                // 重新设置列名
                for (let col in colNamesParam) {
                    if (colNamesParam.hasOwnProperty(col)) {
                        if(colNamesParam[col] !=='ID'){
                            $(this).jqGrid('setLabel', Number(col)+1, colNamesParam[col]);
                        }
                    }
                }
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);

            }
        });

        $("#cerNumTable").jqGrid('navGrid', "#cerNumTable_nav", { //navbar options
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            del : false,
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });

    }
   
    reloadGrid(queryParam)

    g_cerNumControlDlg.dialog("option","title",title);
    g_cerNumControlDlg.dialog("open");

	return false;
}

function reloadGrid(params) {

    $('#cerNumTable').jqGrid("clearGridData");
    $("#cerNumTable").jqGrid('appendPostData', params);
    $("#cerNumTable").jqGrid('setGridParam', {
        datatype : 'json',
    }).trigger('reloadGrid');
}


var d_cerNumControlInner = null
var d_cerNumParam = null
var d_cerNumControlDlg = null
var d_queryParam = null
let columnName=[]

function openCerNumControlDialogInner (param) {
        
        d_cerNumParam = param;
        let title = ''
        let column = []

        if(param.type == 'trainingCert'){//技能证书
            title = getLanguage('z_0818')
            column = ['id', 'name', 'typeName','sgArry', 'isComplete', 'acquireTime']
            columnName=['ID',getLanguage('x_0054'),getLanguage('z_0812'),getLanguage('z_0815'),getLanguage('z_0814'),getLanguage('z_0813')]

        }else if(param.type == 'medal'){//勋章
            title = getLanguage('z_0819')
            column = ['id', 'name', 'typeName','trainBasic', 'isComplete', 'acquireTime']
            columnName=['ID',getLanguage('z_0821'),getLanguage('0000_root'),getLanguage('z_0816'),getLanguage('z_0814'),getLanguage('z_0813')]

        }
       
        d_queryParam ={
            idcolumn : "id",
            id:param.id,
            type:param.type,
            employeeId: param.employeeId,
            querycolumn:JSON.stringify(column),
        }
    
        if(!d_cerNumControlInner){
    
            d_cerNumControlInner =true
        
            d_cerNumControlDlg = $("#d_cerNumControlInnerDom").dialog({
                autoOpen : false,
                width : getContentWidth()*0.7,
                height:getClientHeight()*0.71,
                modal : true,
                appendTo : "form",
                draggable : true,
                resizeable : false,
                buttons : [{
                        text : "<spring:message code='0000_ok'/>",
                        "class" : "btn btn-primary btn-minier",
                        click : function() {
                            d_cerNumControlDlg.dialog("close");
                        }
                    },
                    {
                        text : "<spring:message code='0000_cancle'/>",
                        "class" : "btn btn-default btn-minier",
                        click : function() {
                            d_cerNumControlDlg.dialog("close");
                        }
                    }
                ],
                close : function() {
                    d_cerNumControlDlg.dialog("close");
                },
            });
            
            $("#d_cerNumInnerTable").jqGrid({
                url : '/mainFrame/trainWeb/cert/getCertOrMedalDetail',
                datatype : 'local',
                mtype : 'post',
                height:getClientHeight()*0.47,
                width : getContentWidth()*0.68,
                postData : d_queryParam,
                colModel : [
                    {
                        name : 'id',
                        hidden : true,
                    },{
                        name : 'name',
                        width : 100,
                    },{
                        name : 'typeName',
                        width : 130,
                    },{
                        name : '',
                        width : 130,
                        formatter : function(cellvalue, options, rowObject) {
                            console.log('options',d_cerNumParam.type,options,cellvalue);
                            let list = JSON.parse(cellvalue)
                            let result = ''

                            list.map(el=>{
                                result = '<div style="margin:5px 0">'+el.title+'</div>' + result
                            })

                            return d_cerNumParam.type == 'trainingCert' ? result : cellvalue;
                        }
                    },{
                        name : 'isComplete',
                        width : 130,
                    },{
                        name : 'acquireTime',
                        width : 130,
                    },
                ], 
                viewrecords : true,
                sortname:"name",
                sortorder:'desc',
                rowNum : 30,
                multiselect: false,
                rowList : [ 30, 50, 100 ],			
                pager : $("#d_cerNumInnerTable_nav"),
                loadComplete : function() {
                    var table = this;
 
                    for (let col in columnName) {
                        if (columnName.hasOwnProperty(col)) {
                            if(columnName[col] !=='ID'){
                                $(this).jqGrid('setLabel', Number(col)+1, columnName[col]);
                            }
                        }
                    }

                    setTimeout(function() {
                        updatePagerIcons(table);
                    }, 0);
    
                }
            });
    
            $("#d_cerNumInnerTable").jqGrid('navGrid', "#d_cerNumInnerTable_nav", { //navbar options
                edit : false,
                editicon : 'ace-icon fa fa-pencil blue',
                add : false,
                addicon : 'ace-icon fa fa-plus-circle purple',
                search : false,
                del : false,
                delicon : 'ace-icon fa fa-trash-o red',
                refresh : true,
                refreshicon : 'ace-icon fa fa-refresh green'
            });
    
        }
       
        reloadGridInner(d_queryParam)
    
        d_cerNumControlDlg.dialog("option","title",title);
        d_cerNumControlDlg.dialog("open");
    
        return false;
    }
    
function reloadGridInner(params) {

    $('#d_cerNumInnerTable').jqGrid("clearGridData");
    $("#d_cerNumInnerTable").jqGrid('appendPostData', params);
    $("#d_cerNumInnerTable").jqGrid('setGridParam', {
        datatype : 'json',
    }).trigger('reloadGrid');
}

</script>
</body>
</html>
