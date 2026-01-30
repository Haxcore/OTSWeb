<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><spring:message code="x_0017" /></title>
	
    <style>
        .skillCertificate_container{
            padding: 20px;
        }
        .filter_label{
            display: flex;
            align-items: center;
            margin-right: 25px;
            min-width: 300px;
        }
    </style>
</head>
<body>
<form class="skillCertificate_container">
    <%@ include file="../../commonResource/jsp/head.jsp"%>
	

    <div class="row-fluid" style="margin-bottom:10px;display: flex;">
        <div class="filter_label">
            <span><spring:message code="x_0054" />：</span>
            <input type="text" id="filter_name" style="flex: 1;">
        </div>
        <div class="filter_label">
            <span><spring:message code="auto_1667" />：</span>
            <input type="text" id="filter_type" readonly  style="flex: 1;">
            <input type="text" id="filter_typeId" hidden>
        </div>
        <div class="col-3 ">
            <button type='button' class="newBtn btn-search " id="btn_query">
                <spring:message code="0000_query" />
            </button>
            <button type='button' class="newBtn btn-search " id="btn_clear">
                <spring:message code="0000_clear" />
            </button>
            <button type='button' class="newBtn btn-add " id="btn_Add">
                <spring:message code="3000_43" />
            </button>
        </div>
    </div>


    <table id="certificateTable"></table>
    <div id="certificateTable_nav"></div>
    


</form>


<script type="text/javascript">

    var rowId = null
    var addForm={
        form:[{
                label:getLanguage('x_0054'),
                key:'name',
                type:'text',
                required:true,
            },{
                label:getLanguage('z_0802'),
                key:'type',
                keyid:'typeid',
                type:'openselect',
                opentype:'dicitionary',
                param:'TrainingCertTypeID',
            },{
                label:getLanguage('z_0803'),
                key:'effectType',
                type:'select',
                defaultValue:'0',
                list:[
                    { label:getLanguage('auto_1731'),value:'0'},
                    { label:getLanguage('x_0257'),value:'1'},
                ]
            },{
                label:getLanguage('z_0804'),
                key:'effectEndTime',
                type:'datetime',
                required:true,
                hidden:true,
            },{
                label:getLanguage('auto_2052'),
                key:'profile',
                type:'text',
            },
        ],
        dialogTitle:getLanguage('z_0805'),
        rowNumber:1,
        labelWidth:'140px',
        fromType:'skillCertificate'
    }
                    
    $(function () {
        $("#certificateTable").jqGrid({
            url : '/mainFrame/Organize/cert/queryTrainingCert',
            datatype : 'local',
            mtype : 'post',
            height : 250,
            width : getContentWidth() - 30,
            postData : {
                "querycolumn" : JSON.stringify(['id', 'code', 'name', 'type', 'typeid','certOrg',  'effectType', 'effectEndTime',  'profile']),
                "idcolumn" : "id",
            },
            colNames : [ 'ID', getLanguage('h_code'), getLanguage('x_0054'), getLanguage('z_0802'),'typeid', getLanguage('z_0806'),getLanguage('z_0807'),getLanguage('x_0058'),'profile'],
            colModel : [
                    {
                        name : 'id',
                        width : 60,
                        hidden : true,
                    },
                    {
                        name : 'code',
                        width : 100, 
                    },
                    {
                        name : 'name',
                        width : 100, 
                    },
                    {
                        name : 'type',
                        width : 100
                    },
                    {
                        name : 'typeid',
                        width : 100,
                        hidden : true,
                    },
                    {
                        name : 'certOrg',
                        width : 100,
                        sortable:false,
                    },{
                        name : 'effectType',
                        width : 100
                    },{
                        name : 'effectEndTime',
                        width : 100,
                        formatter:function(cellvalue){
                            return timeNumberToDate(cellvalue,true)
                        }
                    },
                    {
                        name : 'profile',
                        hidden:true
                    },
                    // {
                    //     name : 'oper',
                    //     width : 100,
                    //     sortable:false,
                    //     formatter : function(cellvalue, options, rowObject) {
                    //         var Fun = "onclick=handleEdit(this)"; 
                    //         var cellParam=JSON.stringify(rowObject); 

                    //         return'<div class="btn-group table-btns" >' 
                    //             + "<button type='button' class='btn btn-primary btn-sm' row='"+cellParam+"'" + Fun + " rowid= '" + options.rowId + "' >getLanguage('0000_title_edit')</button>"
                            
                    //         +"</div>"
                    //         ;
  					// 	}
                    // }
                ], 
            viewrecords : true,
            sortname: "createtime",
			sortorder: "desc",
            rowNum : 30,
            rowList : [ 30, 50, 100 ],			
            pager : $("#certificateTable_nav"),
            multiselect : true,
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });

        $("#certificateTable").jqGrid('navGrid', "#certificateTable_nav", {
            edit : true,
            editfunc:function(){
                let $jqgried = $("#certificateTable");
                let selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
                if (selectid.length == 0) {
                    return;
                }
                let rowData =$jqgried.jqGrid('getRowData', selectid[0]);
                console.log('rowData',rowData);
                let _param = {...JSON.parse(JSON.stringify(addForm)),dialogTitle:getLanguage('0000_title_edit'),edit:true}
                _param.form.map(el=>{
                    if(el.keyid){
                        el.valueid =rowData[el.keyid]
                    }
                    el.value = rowData[el.key] || rowData[el.keyid]
                    if(rowData.effectType !== getLanguage('auto_1731')){
                        el.hidden = false
                    }
                })
                openCreateFormControl(_param,function(params) {

                    console.log('提交过来的数据',params);
                    let _p = {
                        ...params,
                        id:selectid[0],
                        effectEndTime:params.effectType ==1|| params.effectType ==getLanguage('x_0257')? timeNumberToDate(params?.effectEndTime,true) :null
                    }
                    PostRequest('/mainFrame/Organize/cert/addOrEditTrainingCert',function(res) {
                        if(res.result !=='success'){
                            OpenMsgDlg(res.message)
                        }else{
                            reloadjqgrid()
                        }                
                    }, _p);
                })
            },
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            del : true,
            delfunc : function() {
                let $jqgried = $("#certificateTable");
                let selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
                let _param ={"ids":JSON.stringify(selectid)}
                if (selectid.length == 0) {
                    return;
                }
                OpenConfirmDlg(""+getLanguage("auto_1285")+"?", function(data) {
                    if(data != 'cancle'){
                        PostRequest("/mainFrame/trainWeb/studyGroup/delTrainingCert", function(res) {
                                if(res.result =='success'){
                                    reloadjqgrid();

                                }else if(res.result =='Failed'){
                                    OpenMsgDlg(res.param);
                                }
                            }, _param);
                    }
                    
                    
                }, {"needCancleBack":true});

            },
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        setJqgridWidthAutoAttr("certificateTable", "certificateTable_nav");
        resizeGirdHeight("certificateTable");
        reloadjqgrid();

    })


    $('#btn_Add').click(function() {
        let form = JSON.parse(JSON.stringify(addForm))
        openCreateFormControl(form,function(params) {

            console.log('提交过来的数据',params);
            let _p = {...params ,effectEndTime:timeNumberToDate(params.effectEndTime,true)}
            PostRequest('/mainFrame/Organize/cert/addOrEditTrainingCert',function(res) {
                if(res.result !=='success'){
                    OpenMsgDlg(res.message)
                }else{
                    reloadjqgrid()
                }                
            }, _p);
        })
    })
    
    $('#btn_query').click(function() {
        reloadjqgrid()
    })
    $('#btn_clear').click(function() {
        $('#filter_name').val('')
        $('#filter_type').val('')
        $('#filter_typeId').val('')
    })
    $('#filter_type').click(function() {
        OpenselecteDictionary(function (params) {
            console.log('params',params);
            $('#filter_type').val(params.nodeName)
            $('#filter_typeId').val(params.nodeId)

        },null,false,null,null,'类别',{parentId:'TrainingCertTypeID',needAll:true})
    })
    
    function reloadjqgrid(params) {
        let param = { 
            name:$('#filter_name').val(),
            typeid:$('#filter_typeId').val(),
        };
        $('#certificateTable').jqGrid("clearGridData");
        $("#certificateTable").jqGrid('appendPostData', param);
        $("#certificateTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
                                
    }
</script>
</body>
</html>
