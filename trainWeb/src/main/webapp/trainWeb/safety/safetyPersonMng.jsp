<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><spring:message code="x_0017" /></title>
    <style>
        .safetyPerson_container{
            padding: 20px;
        }
        .filter_nav{
            display: flex;
            justify-content: space-between;
            margin-bottom: 15px;
        }
        .editCol{
            margin: 20px;
        }
        .editCol>label{
            width: 90px;
            text-align: right;
        }
    </style>
</head>
<body>
<form class="safetyPerson_container">
    <%@ include file="../../commonResource/jsp/head.jsp"%>
    <div class="filter_nav">

        <div class="search-formItem-top">
            <label> <spring:message code="x_0015" /> </label>
            <div class="search-sonItem-top"> 
                <input type="radio" name="ifSend_range"  value="0" checked="checked"/><span class="lbl"> <spring:message code="x_0016" /></span>
                <input type="radio" name="ifSend_range"  value="1"/><span class="lbl"> <spring:message code="x_0017" /></span>
                <input type="radio" name="ifSend_range"  value="2"/><span class="lbl"> <spring:message code="x_0018" /></span>
            </div>
        </div>
    </div>
    <div style="display: flex;justify-content: space-between;align-items: center;margin-bottom: 10px;">
        <button type='button' class="newBtn btn-search btn-sm" id="safetyMember_add">
            <spring:message code="4000_24" />
        </button>
        <div style="display: flex;align-items: center;">
            <div>
                <label> <spring:message code="x_0019" />：</label>
                <select name="perType" id="perType" style="width: 150px;" placeholder="<spring:message code='auto_626' />">
                    <option value="0" selected><spring:message code='auto_1763' /></option>
                    <option value="1"><spring:message code='z_0555' /></option>
                    <option value="2"><spring:message code='auto_1694' /></option>
                </select>
            </div>
            <div style="margin-left: 20px;">
                <div id="employeeDom" >
                    <label> <spring:message code="auto_1763" />：</label>
                    <input type="text" readonly id="employee" placeholder="<spring:message code='auto_626' />">
                </div>
                <div id="departmentDom" style="display: none;">
                    <label> <spring:message code="z_0555" />：</label>
                    <input type="text" readonly id="department" placeholder="<spring:message code='auto_626' />">
                </div>
                <div id="quartersDom" style="display: none;">
                    <label> <spring:message code="auto_1694" />：</label>
                    <input type="text" readonly id="quarters" placeholder="<spring:message code='auto_626' />">
                </div>
            </div>
            
            <div style="margin-left: 20px;">
                <button type='button' class="newBtn btn-search btn-sm" id="safty_query">
                    <spring:message code="0000_query" />
                </button>
                <button type='button' class="newBtn btn-reset btn-sm" id="safty_clear">
                    <spring:message code="0000_clear" />
                </button>
            </div>
        </div>
    </div>
   
   

    <table id="safetyPersonTable"></table>
    <div id="safetyPersonTable_nav"></div>
    

    <div id="editDialog" style="display: none;padding: 30px;">
        <div class="editCol">
            <label><spring:message code="x_0019" />：</label>
            <input type="text" readonly id="edit_type" style="width:80% ;">
        </div>
        <div class="editCol">
            <label><spring:message code="4000_16" />：</label>
            <input type="text" readonly id="edit_name" style="width:80% ;">
        </div>
        <div class="editCol">
            <label><spring:message code="0000_root" />：</label>
            <select id="edit_personalType" style="width:80% ;">
                <option value="0"><spring:message code="x_0016" /></option>
                <option value="1"><spring:message code="x_0017" /></option>
                <option value="2"><spring:message code="x_0018" /></option>
            </select>
        </div>
    </div>
</form>


<script type="text/javascript">

    var editDialogDom = null
    var rowId = null
    let employeeId = []
    let depId = []
    let quartersId = []
    let selectsType = null
    let isLocked = null

    $(function () {
        $("#safetyPersonTable").jqGrid({
            url : '/mainFrame/safetyQuality/querySecurityMember',
            datatype : 'local',
            mtype : 'post',
            height : 250,
            width : getContentWidth() - 30,
            postData : {
                "querycolumn" : JSON.stringify([ 'id', 'type', 'name', 'memberType', 'createtime','oper']),
                "idcolumn" : "id",
                "type":$("input[name='ifSend_range']:checked").val()
            },
            colNames : [ 'ID', ''+getLanguage('x_0019')+'', ''+getLanguage('4000_16')+'', ''+getLanguage('0000_root')+'',''+getLanguage('4000_05')+'',''+getLanguage('4000_07')+''],
            colModel : [
                    {
                        name : 'id',
                        width : 60,
                        hidden : true,
                    },
                    {
                        name : 'type',
                        width : 100, 
                    },
                    {
                        name : 'name',
                        width : 100
                    },
                    {
                        name : 'memberType',
                        width : 100,
                        sortable:false,
                    },{
                        name : 'createtime',
                        width : 100
                    },{
                        name : 'oper',
                        width : 100,
                        sortable:false,
                        formatter : function(cellvalue, options, rowObject) {
                            var Fun = "onclick=handleEdit(this)"; 
                            var view = "onclick=handleViewEmploy(this)"; 
                            var cellParam=JSON.stringify(rowObject); 

                            return'<div class="btn-group table-btns" >' 

                                + "<button type='button' class='btn btn-primary btn-sm' row='"+cellParam+"'" + Fun + " rowid= '" + options.rowId + "' >" + getLanguage('0000_title_edit') + "</button>"
                                +( rowObject[1] !==''+getLanguage('2001_11') ? 
                                "<button type='button' class='btn btn-primary btn-sm' rowtype='"+rowObject[1]+"'" + view + " rowid= '" + options.rowId + "' >" + getLanguage('auto_1697') + getLanguage('auto_1763') + "</button>"
                                :'')
                            
                            +"</div>"
                            ;
  						}
                    }], 
            viewrecords : true,
            sortname: "createtime",
			sortorder: "desc",
            rowNum : 30,
            rowList : [ 30, 50, 100 ],			
            pager : $("#safetyPersonTable_nav"),
            multiselect : true,
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });

        $("#safetyPersonTable").jqGrid('navGrid', "#safetyPersonTable_nav", {
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            del : true,
            delfunc : function() {
                let $jqgried = $("#safetyPersonTable");
                let selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
                let _param ={"ids":JSON.stringify(selectid)}
                console.log('selectid',selectid);
                if (selectid.length == 0) {
                    return;
                }
                OpenConfirmDlg(""+getLanguage("auto_1285")+"?", function(data) {
                    if(data != 'cancle'){
                        PostRequest("/mainFrame/safetyQuality/deleteSecurityMember", function(res) {
                                reloadjqgrid();
                            }, _param);
                    }
                    
                    
                }, {"needCancleBack":true});

            },
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        setJqgridWidthAutoAttr("safetyPersonTable", "safetyPersonTable_nav");
        resizeGirdHeight("safetyPersonTable");
        reloadjqgrid();

        $.contextMenu({
            trigger : 'left', 
            selector : '#safetyMember_add',
            build : function($trigger, e) {

                var itemsAry = {};
                itemsAry["_1"] = {
                    name : "<spring:message code='4000_25'/>",

                };
                itemsAry["_2"] = {
                    name : "<spring:message code='4000_26'/>",
                    icon : "sendemail"
                };
                itemsAry["_3"] = {
                        name : ""+getLanguage("3000_38")+"",
                        icon : "sendemail"
                    };
                
                return {
                    callback : function(key, options) {
                        if (key == "_1") {
                            window.top.OpenselecteEmployee(function(data) {
                                if(data.length == 0) {
                                    return;
                                } 
                                let param = {
                                    "datas" : JSON.stringify(getIdList(data)),
                                    "type" : $("input[name='ifSend_range']:checked").val()
                                };
                                PostRequest(  "/mainFrame/safetyQuality/addSecurityMember", function(res) {
                                        if (res["result"] == 'Failed') {
                                            let _p ={
                                                url:"/mainFrame/safetyQuality/addSecurityMember",
                                                res:res.param,
                                                param
                                            }
                                            comfirm(_p)
                                        } else {
                                            reloadjqgrid();
                                        }
                                }, param);
                            });
                        }
                        if (key == "_2") {
                            window.top.OpenSelecteMulDep(function(data) {
                                if(data.length == 0) {
                                    return;
                                } 
                                var param = {
                                    datas : JSON .stringify(getIdList(data)),
                                    type : $("input[name='ifSend_range']:checked").val(), 
                                };
                                PostRequest( "/mainFrame/safetyQuality/addSecurityMember_department",
                                        function(res) {
                                            if (res["result"] == 'Failed') {
                                                let _p ={
                                                    url:"/mainFrame/safetyQuality/addSecurityMember_department",
                                                    res:res.param,
                                                    param
                                                }
                                                comfirm(_p)
                                            } else {
                                                reloadjqgrid();
                                            }
                                        }, param);
                            });

                        }
                        if (key == "_3") {

                            window.top.OpenselecteQuarters(function(data) {
                                    
                                if(data.length == 0) {
                                    return;
                                } 
                                let param = {
                                    "datas" : JSON.stringify(getIdList(data)),
                                    "type" : $("input[name='ifSend_range']:checked").val()
                                };
                                
                                PostRequest( "/mainFrame/safetyQuality/addSecurityMember_quarters",
                                    function(res) {
                                        if (res["result"] == 'Failed') {
                                            let _p ={
                                                url:"/mainFrame/safetyQuality/addSecurityMember_quarters",
                                                res:res.param,
                                                param
                                            }
                                            comfirm(_p)

                                        } else {
                                            reloadjqgrid();
                                        }
                                }, param);
                                
                            }, {"isMult":"1" });

                        }
                    },
                    items : itemsAry

                };
            }
        });
    
        editDialogDom = $("#editDialog").dialog({
            autoOpen: false,
            width: getClientWidth()*0.4,
            height: getClientHeight()*0.6,
            title:''+getLanguage('0000_title_edit')+'',
            modal: true,
            appendTo: "form",
            resizable: false,
            buttons: [ {
                    text: ""+getLanguage("0000_ok")+"",
                    "class": "btn btn-primary btn-minier",
                    click: function () { 

                        handleEditOK()
                      
                    }
                },{
                    text: ""+getLanguage("0000_cancle")+"",
                    "class": "btn btn-default btn-minier",
                    click: function () {
                        editDialogDom.dialog("close");
                        rowId = ''

                    }
                }
            ],
            close: function () {
                editDialogDom.dialog("close");
                rowId = ''

            }
        });
        
    })

    function getIdList(list) {
        let _list = []
        list.map(el=>{
            _list.push({id:el.id})
        })
        return _list
    }

    function handleEdit(target) {
        rowId = $(target).attr('rowid')
        let row =JSON.parse($(target).attr('row'))
        let num = null 
        console.log('handleEdit',rowId,row);
        if(row[3] == getLanguage('x_0016') ){
            num = 0
        }else if(row[3] == getLanguage('x_0017')){
            num = 1
        }else if(row[3] == getLanguage('x_0018')){
            num = 2
        }
        $('#edit_type').val(row[1])
        $('#edit_name').val(row[2])
        $('#edit_personalType').val(num)
        editDialogDom.dialog('open')
    }
    function handleViewEmploy(target) {

        let employId = $(target).attr('rowid')
        let employType = $(target).attr('rowtype')

        let url = '/mainFrame/safetyQuality/getEmployeeList'
        let	type = 'type_saftyPersonalMgr'
        let	postData = {
            querycolumn: JSON.stringify(['id','name','organizeName','type',]),
            idcolumn: "id",
            sidx: "name",
            sord: 'desc',
            id:employId
        }
        let	labelList=[
            {label:'<spring:message code="auto_1457" />',width:200}, 
            {label:employType,width:200}, 
            {label:'<spring:message code="4000_18" />'}, 
                            
        ]
        let filterLbale = [{label:'<spring:message code="auto_1457" />',key:'name'}]
        
        InitselectTableControl(function (data) {
            console.log('data',data);
           

        },url, type, postData, labelList,filterLbale,'<spring:message code="auto_2008" />',false,{})
        
    }


    function handleEditOK(params) {

        console.log('11.21修改加isLocked',isLocked);
        if(isLocked){
            return
        }
        isLocked = true

        let param = {
            "id" : rowId,
            "type" : $('#edit_personalType').val()
        };
        PostRequest("/mainFrame/safetyQuality/updateSecurityMember",
            function(res) {

                if (res["result"] == 'Failed') {
                    let _p ={
                        url:"/mainFrame/safetyQuality/updateSecurityMember",
                        res:res.param,
                        param
                    }
                    comfirm(_p)
                    
                } else {
                    reloadjqgrid();
                }
                rowId = ''
                editDialogDom.dialog("close");

            }, param);
    }

    function comfirm(_p) {
        console.log('_p',_p);
        const {url,res,param} = _p
        if(res.error){
            OpenMsgDlg(res.error)
            isLocked = false
        }else if(res.warn){
            let html = '<div>'+res.warn+
                            '<div style="color:red">' + getLanguage('x_0599') + '</div>'+
                        '</div>'
            OpenBigMsgDlg(html,function(recive) {
                let _p = {...param,ignore:true}
                PostRequest(url, function(res2) {
                        if (res2["result"] == 'Failed') {
                            OpenMsgDlg(res2["param"])
                            isLocked = false
                        } else {
                            reloadjqgrid();
                        }
                }, _p);


            });
        }
    }

    $('input[type="radio"]').on('change', function() {
        handleClear()
        reloadjqgrid()

    });

    $('#perType').on('change', function(e) {
        let value = e.target.value
        selectsType = value
        if(value ==0){
            $('#departmentDom').hide()
            $('#quartersDom').hide()
            $('#employeeDom').show()
        }else if(value ==1){
            $('#employeeDom').hide()
            $('#quartersDom').hide()
            $('#departmentDom').show()
        }else if(value ==2){
            $('#departmentDom').hide()
            $('#employeeDom').hide()
            $('#quartersDom').show()
        }
    });

    $('#employee').click(function () {

        OpenselecteEmployee(function(data){
            console.log('data',data);
            
            let names = []
            employeeId = []
            for(var i=0;i<data.length;i++){
                names.push(data[i].name)
                employeeId.push(data[i].id)
            }
            $('#employee').val(names.join(';'))
            
        }, null, true,[],[],[],"_safty_personal_mgr")
    })
    $('#department').click(function () {

        OpenSelecteMulDep(function(data){
            console.log('data',data);
            
            let names = []
            depId = []
            for(var i=0;i<data.length;i++){
                names.push(data[i].value)
                depId.push(data[i].id)
            }
            $('#department').val(names.join(';'))
            
        })
    })
    $('#quarters').click(function () {

        OpenselecteQuarters(function(data){
            console.log('data',data);
            
            let names = []
            quartersId = []
            for(var i=0;i<data.length;i++){
                names.push(data[i].name)
                quartersId.push(data[i].id)
            }
            $('#quarters').val(names.join(';'))

            
        },{"isMult":"1" })
    })
    $('#safty_query').click(function() {
        reloadjqgrid()
    })
    $('#safty_clear').click(function() {
        handleClear()
    })
    function handleClear(params) {
        $('#employee').val('')
        $('#department').val('')
        $('#quarters').val('')
        $('#perType').val('0')
        selectsType = null
        employeeId =[]
        depId =[]
        quartersId =[]
        $('#departmentDom').hide()
        $('#quartersDom').hide()
        $('#employeeDom').show()
        $("#safetyPersonTable").jqGrid('appendPostData', { 
            employeeIds: '',
            depIds: '',
            quartersIds: '',
        });
    }
    function reloadjqgrid(params) {
        
        let P ={}
        P.employeeIds = employeeId.length ? JSON.stringify(employeeId) : ""
        P.depIds = depId.length ? JSON.stringify(depId) : ""
        P.quartersIds = quartersId.length ? JSON.stringify(quartersId) : ""

        let param = { 
            type:$("input[name='ifSend_range']:checked").val(),
           ...P
        };
        $('#safetyPersonTable').jqGrid("clearGridData");
        $("#safetyPersonTable").jqGrid('appendPostData', param);
        $("#safetyPersonTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
        isLocked = false
                                
    }
</script>
</body>
</html>
