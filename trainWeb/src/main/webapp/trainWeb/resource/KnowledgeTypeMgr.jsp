<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
    .filter_cell{
        margin-right: 15px;
    }
</style>

</head>

<body>
<form>
<template id="knowledge_type">
	<div>
        <div style="display: flex;align-items: center; margin: 10px auto;padding-left: 4px;">
            <div><spring:message code='4000_18'/>：</div>
            <el-select v-model="typeKey" placeholder="<spring:message code='auto_626'/>" @change="changeType">
                <el-option 
                    v-for="(item,index) in optionList"
                    v-if="item.hasRight"
                    :key="item.key"
                    :label="item.name"
                    :value="item.key"
                ></el-option>
            </el-select>
        </div>
        
        <div 
            id="PositionTree"
            style="margin-top: 10px;margin-bottom: 30px;">
        </div>

	</div>
</template>

    <!-- 设置管理员 -->
    <div id="admindlg" style="display: none">

        <span><spring:message code="auto_2441"/></span>
        <ul>
            <li><spring:message code="auto_2442"/></li>
            <li><spring:message code="auto_2443"/></li>
        </ul>
        <div style="display: flex; justify-content: space-between;margin: 15px 0;">
            <div style="display: flex; align-items: center;">
                <div class="filter_cell">
                    <label class="">
                        <spring:message code="auto_638" />:
                    </label>
                    <input type="text" id="codeFilter" class="admin_filter_cell" />
                </div>
                <div class="filter_cell">
                    <label class="">
                        <spring:message code="4000_16" />:
                    </label>
                    <input type="text" id="adminFilter" class="admin_filter_cell" />
                </div>
                <div class="filter_cell">
                    <label class="">
                        <spring:message code="2001_10" />:
                    </label>
                    <input type="text" id="depFilter" class=" admin_filter_cell" />
                </div>
            </div>

            <div>
                <div class="btn-group pull-right">
                    <button class="btn btn-primary " type='button' id="admin_knowlge_query">
                        <spring:message code="0000_query" />
                    </button>
                    <button class="btn btn-default " type='button' id="admin_knowlge_clear">
                        <spring:message code="0000_clear" />
                    </button>
                </div>
            </div>
        </div>

        <table id="adminTable"></table>
        <div id="adminTable_nav"></div>
    </div>
    
    <!-- 用户列表 -->
    <div id="userdlg" style="display: none">

        <div style="margin: 10px 0;display: flex;justify-content: space-between;">
            <div style="display: flex; align-items: center;">
                <label style="display: inline-block;min-width:65px">
                    <spring:message code="4000_42" />:
                </label>
                <input type="text" id="userTable_filter_name" class="col-md-12   userTable_filter_cell" />
            
            </div>
            <div class="btn-group pull-right">
                <button type='button' class="btn btn-primary " id="userTable_query">
                    <spring:message code="0000_query" />
                </button>
                <button type='button' class="btn btn-default " id="userTable_clear">
                    <spring:message code="0000_clear" />
                </button>
            </div>

     
        </div>

        <div class="btn-group" id="operarea" style="margin-left: 10px">
        
            <button type='button' class="btn btn-primary btn-sm" id="addUser">
                <spring:message code="auto_2445" />
            </button>
            <button type='button' class="btn btn-primary btn-sm" id="editUser">
                <spring:message code="auto_2446" />
            </button>
            <button type='button' class="btn btn-primary btn-sm" id="removeUser">
                <spring:message code="auto_2447" />
            </button>
        </div>
        <table id="userTable"></table>
        <div id="userTable_nav"></div>
    </div>

    <!-- 左侧树的增加和编辑 -->
    <div id="TypeModify" style="display: none">
        <table style="margin: 20px 0;">
            <tr>
                <td style="padding-right: 10px;">
                    <span><spring:message code="4000_42"/>: </span>
                    <span class="required_prompt" style="color: red">*</span>
                </td>
                <td>
                    <input type="text" id="TypeName" name="TypeName" style="width: 450px" class="required TypeModify_needcheck TextBoxStyle" />
                </td>
            </tr>
        </table>
    </div>
    
    <!--左侧 用户列表--添加用户  -->
    <div id="userMemberdlg" style="display: none" name="">
        <input type="hidden" id="userMemberdlg_editId" readonly="readonly" class="userMemberdlg_cell" /></td>
        <table style="width: 100%">
            <tr class="user_type">

                <td><spring:message code="0000_root"/></td>
                <td><select id="userMemberdlg_type" style="width: 140px">
                        <option value="1"><spring:message code="2001_11"/></option>
                        <option value="2"><spring:message code="2001_10"/></option>
                </select></td>
            </tr>

            <tr class="userMemberdlg_user">
                <td><spring:message code="2001_11"/></td>
                <td><textarea type="text" style="width: 100%"
                        id="userMemberdlg_employee" class="userMemberdlg_cell"></textarea>
                    <input type="hidden" id="userMemberdlg_employeeid" readonly="readonly"
                    class="userMemberdlg_cell" /></td>
            </tr>
            <tr class="userMemberdlg_dep">
                <td><spring:message code="2001_10"/></td>
                <td><textarea type="text" style="width: 100%"  readonly="readonly"
                        id="userMemberdlg_dep" class="userMemberdlg_cell"></textarea> <input
                    type="hidden" id="userMemberdlg_depid" class="userMemberdlg_cell" />
                </td>
            </tr>
            <tr  >
                <td><spring:message code="4000_44"/></td>
                <td>
                    <textarea type="text" style="width: 100%;position: relative;"   
                    id="userMemberdlg_remark" class="userMemberdlg_cell" maxlength="50"></textarea> 
                    <p style="position: absolute;right: 22px;bottom: 40px;"><span id="text_count">0</span>/50</p>
                </td>
            </tr>
            <tr>
                <td><spring:message code="auto_2444"/></td>

                <td><select id="userMemberdlg_right" style="width: 140px">
                    <option value="0"><spring:message code="4000_08"/></option>
                    <option value="1"><spring:message code="auto_1697"/></option>
                    <option value="2"><spring:message code="auto_1540"/></option>
                </select></td>
                </td>
            </tr>
        </table>
    </div>
</form>

<script type="text/javascript">

    var currentKey = ''
    var urlparam2 = GetRequest()["type"];

	Vue.component('knowledgetypemgr'/*名字不能有大寫*/, {
		template : $('#knowledge_type').html(),
		props : [],
		data() {
			return {
                typeKey:'8',
                optionList:[
                    {name:getLanguage('4000_46_page'),key:'8',hasRight:false},
                    {name:getLanguage('4000_47_page'),key:'9',hasRight:false},
                    {name:getLanguage('4000_45_page'),key:'7',hasRight:false},
                    {name:getLanguage('4000_48_page'),key:'10',hasRight:false},
                ],
			}
		},
		mounted() {
            currentKey = '8'
            let rightList = urlparam2.split('_')
            this.optionList.map(el=>{
                el.hasRight = rightList.indexOf(el.key) != -1 ? true : false
            })
            
            InitTree()
		},
		methods: {
            changeType(key){
                
                currentKey = this.typeKey
                InitTree()
            }
			
		},

    });

    let userIds=[];
    let uptype={};
    var Title_AddType = ""+getLanguage("3000_127")+"";
    var Title_ModifyType = ""+getLanguage("auto_1593")+"";
    var Title_AddNode = ""+getLanguage("3000_127")+"";
    var Title_ModifyNode = ""+getLanguage("auto_1593")+"";
    var bedit;  //编辑权限
    var bdel;   //册除权限
    var badd;   //添加权限

    
    const textarea = document.getElementById('userMemberdlg_remark');
    const countSpan = document.getElementById('text_count');

    textarea.addEventListener('input', function() {
        const text = this.value;
        const count = text.length;
        countSpan.textContent = count;
    });


    function changeUserMemberdlg(){
        $(".user_type").show();
        if($("#userMemberdlg_type").val() == "1"){
            $(".userMemberdlg_user").show();
            $(".userMemberdlg_dep").hide();
        }else{	
            $(".userMemberdlg_user").hide();
            $(".userMemberdlg_dep").show();
        }
    }
    
    function getMenu(node){
        var menuitems = {};
        menuitems["create"] = null;

        var hasSetUserRight = false;
        
        SendRequest( "/mainFrame/trainWeb/queryResourceAdminRight", function (data) {
            hasSetUserRight = (data["right"] == "true");
        },{"id":$("#PositionTree").jstree("get_selected").data("id")});
        
        if (hasEditRight()) {
            menuitems["rename"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("3000_45")+"",
                "icon": "images/jstreeicon/page_white_edit.png",
                "action": function (obj) {
                    var oSelectNode = $("#PositionTree").jstree("get_selected");                     
                    OnModifyType();
                }

            };
        } else{
            menuitems["rename"] = null;
        }

        if (hasDelRight()) {
            menuitems["remove"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("0000_title_del")+"",
                "icon": "images/jstreeicon/cut.png",
                "action": function (obj) {
                    var oSelectNode = $("#PositionTree").jstree("get_selected");

                    if ($(oSelectNode).attr("notetype") == "type") {
                        DelNodeType();
                    }
                    else {
                        DelNodeNode();
                    }
                }
            };
        }else{
            menuitems["remove"] = null;
        }  

        if (hasAddRight()) {
            menuitems["create"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("auto_1552")+"",
                "icon": "images/jstreeicon/page_white_add.png",
                "action": function (obj) {
                    var oSelectNode = $("#PositionTree").jstree("get_selected");
                    AddNodeType();
                }
            };
            
        } else {
            menuitems["create"] = null;
        }
            

        if (hasSetRight()) {
            menuitems["createAdmin"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("auto_2451")+"",
                "icon": "images/jstreeicon/page_white_add.png",
                "action": function (obj) {

                    var oSelectNode = $("#PositionTree").jstree("get_selected");
                                        
                    reloadAminTablejqgrid();
                    
                    $("#admindlg").dialog("open");
                    
                }
            };
        }
        
        if(hasSetUserRight) {
            menuitems["createUser"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("auto_2452")+"",
                "icon": "images/jstreeicon/page_white_add.png",
                "action": function (obj) {

                    reloadResourceItemRight(); 
                    $("#userdlg").dialog("open");
                    
                }
            };
        }
        
        
        {
            menuitems["ccp"] = null;
        }

        
        menuitems["reflashtree"] = {
            "separator_before": false,
            "separator_after": true,
            "label": ""+getLanguage("3000_47")+"",
            "icon": "images/jstreeicon/door.png",
            "action": function (obj) { reflashtree(); }

        };
        
        return menuitems;
    }

    $("#admindlg").dialog({closeText:""+getLanguage("0000_close")+"",
        autoOpen: false,
        title: ""+getLanguage("auto_2451")+"",
        width: getClientWidth()*0.7,
        modal: true,
        appendTo: "form",
        buttons:[{
                text: ""+getLanguage("0000_ok")+"",
                "class": "btn btn-primary btn-minier",
                click: function () { 
                    $(this).dialog("close");
                }
        }],
        close: function () {
            $(".admin_filter_cell").val("");
        }
    });

    $("#admin_knowlge_clear").click(function () {
        $(".admin_filter_cell").val("");
    });

    $("#admin_knowlge_query").click(function(){
        reloadAminTablejqgrid();
    });

    $("#adminTable" ).jqGrid({ 
        datatype: "local",
        url:   '/mainFrame/trainWeb/queryResourceAdmin',
        width: getClientWidth()*0.68,
        height: getClientHeight()-400,
        pager: '#adminTable_nav',
        mtype: 'post',
        rownumbers: true,
        postData: { "querycolumn": JSON.stringify(['id', 'code', 'name', 'dep' ]), "idcolumn": "id" },
        colNames: [ 'id', ''+getLanguage('auto_638')+'', ''+getLanguage('4000_42')+'', ''+getLanguage('2001_10')+''],
        colModel: [
            {name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
            { name: 'code',  width : 100, sorttype: "text", editable: true, editrules: { required: true},sortable:false,},
            { name: 'name',   width : 200, sorttype: "text",   editable: true, editrules: { required: true } ,sortable:false,},
            { name: 'dep',   width : 250,sorttype: "text",  editable: true ,sortable:false,} 
        ],
        multiselect: true,
        caption: null,
        viewrecords: true,
        rowNum: 30,
        rowList: [30, 50, 80],
        sortname: "quartersname",
        sortorder: "asc",
        gridComplete: function (pgButton) {
        
        }
    });

    $("#adminTable" ).jqGrid('navGrid', "#adminTable_nav"  , {
        edit: false,
        add:  true,
        del:  true,
        addtitle: ""+getLanguage("3000_8")+"", deltitle: ""+getLanguage("3000_7")+"",  addfunc: function () {
            var oSelectNode = $("#PositionTree").jstree("get_selected");
            var typeid = $(oSelectNode).data("id");
            OpenselecteEmployee(function(data){
                var g_data = data;
                ShowLoading();
                PostRequest( "/mainFrame/trainWeb/addAdmin", function (data) {
                    HidenLoading();
                    if (data["result"] == "Failed") {
                        OpenMsgDlg(  data["param"]);
                    }else { 
                        reloadAminTablejqgrid();                       		
                    }
                }, { 
                    "id": typeid,
                    "employeeids" : JSON.stringify( data)   
                });
                        
            });
            
        
        }, 
        search: false,
        delfunc: function () {

            OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
                
                var oSelectNode = $("#PositionTree").jstree("get_selected");
                var typeid = $(oSelectNode).data("id");
                var ids = $("#adminTable"  ).jqGrid('getGridParam', 'selarrrow');
                
                ShowLoading();
            
                PostRequest( "/mainFrame/trainWeb/delAdmin", function (data) {
                    HidenLoading();
                    if (data["result"] == "Failed") {
                        OpenMsgDlg(  data["param"]);
                    }else { 
                        reloadAminTablejqgrid();                                
                    }
                }, {   
                    "id": typeid,
                    "employeeids": JSON.stringify( ids) 
                });

            });
        }
    });


    $("#userdlg").dialog({closeText:""+getLanguage("0000_close")+"",
        autoOpen: false,
        title: ""+getLanguage("auto_2462")+"",
        width: getClientWidth()*0.7,
        modal: true,
        appendTo: "form",
        buttons:[{
            text: ""+getLanguage("0000_ok")+"",
            "class": "btn btn-primary btn-minier",
            click: function () { 
                $(this).dialog("close");
            }
        }],
        close: function () {
            $(this).dialog("close");
        }
    });
    $("#userTable" ).jqGrid({ 
        datatype: "local",
        url:'/mainFrame/trainWeb/queryResourceUser',
        width: getClientWidth()*0.68,
        height: getClientHeight()-400,
        pager: '#userTable_nav',
        mtype: 'post',
        rownumbers: true,
        postData: { "querycolumn": JSON.stringify(['id', 'type', 'name','eId', 'right', 'remark' ]), "idcolumn": "id" },
        colNames: [ 'id', ''+getLanguage('0000_root')+'', ''+getLanguage('4000_42')+'',''+getLanguage('auto_2461')+'id', ''+getLanguage('auto_2444')+'',''+getLanguage('4000_44')+''],
        colModel: [
            {name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
            { name: 'type',  width : 100, sorttype: "text", editable: true, editrules: { required: true} },
            { name: 'name',   width : 200, sorttype: "text",   editable: true, editrules: { required: true } },
            {name:  'eId',  width:60,hidden:true, sorttype:"int", editable: true},
            { name: 'right',   width : 250,sorttype: "text",  editable: true } ,
            { name: 'remark',   width : 250,sorttype: "text",  editable: true }
        ],
        multiselect: true,
        caption: null,
        viewrecords: true,
        rowNum: 30,
        rowList: [30, 50, 80],
        sortname: "type",
        sortorder: "asc",

        gridComplete: function (pgButton) {
        
        }
    });
    $("#userTable" ).jqGrid('navGrid', "#userTable_nav"  , {
        edit: false,
        add:  false,
        del:  false,
        search: false,

        addtitle: ""+getLanguage("3000_8")+"", deltitle: ""+getLanguage("3000_7")+"",  addfunc: function () {
            
            var oSelectNode = $("#PositionTree").jstree("get_selected");
            var typeid = $(oSelectNode).data("id");

            OpenselecteEmployee(function(data){

                var g_data = data;
                ShowLoading() ;

                PostRequest( "/mainFrame/trainWeb/addAdmin", function (data) {
                    HidenLoading();
                    if (data["result"] == "Failed") {
                        OpenMsgDlg(  data["param"]);
                    }else {
                        $.each(g_data, function(i,v){
                            $("#userTable").jqGrid('addRowData', v["id"], v);
                            
                        });
                    }
                }, {    
                    "id": typeid,
                    "employeeids" : JSON.stringify( data)   
                });
                    
            });

        }, 
        
        delfunc: function () {

            OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
                
                var oSelectNode = $("#PositionTree").jstree("get_selected");
                var typeid = $(oSelectNode).data("id");
                var ids = $("#userTable"  ).jqGrid('getGridParam', 'selarrrow');
                ShowLoading() ;

                PostRequest( "/mainFrame/trainWeb/delAdmin", function (data) {
                    HidenLoading();
                    if (data["result"] == "Failed") {
                        OpenMsgDlg(  data["param"]);
                    }else {
                        
                        for(var i=ids.length-1; i>=0; i--){
                            $("#userTable" ).jqGrid("delRowData", ids[i]);		
                        }
                        $("#userTable").jqGrid('setGridParam', {
                            datatype : 'json'
                        }).trigger('reloadGrid'); 
                    }
                }, {   
                    "id": typeid,
                    "employeeids": JSON.stringify( ids) 
                });

            });
        }
    });

    $("#userTable_query").click(function() {
        reloadResourceItemRight();
    });
    $("#userTable_clear").click(function() {

        $(".userTable_filter_cell").val("");
    });
    
    function OnModifyType() {
        
        var SelectedNode = $("#PositionTree").jstree("get_selected");
        var path = $("#PositionTree").jstree("get_path", SelectedNode, false);
        var ary = [];
        ary = path;
        if (ary.length == 1) {
            OpenMsgDlg(  ""+getLanguage("auto_1595")+"");
            return;
        }

        var text = $("#PositionTree").jstree("get_text", SelectedNode);

        $("#TypeName").val(text.substring(text.indexOf(":") + 1));
        $("#TypeCode").val(text.substring(0,text.indexOf(":")));
        $("#TypeModify").dialog("option", { title: Title_ModifyType });
        $("#TypeModify").dialog("open");
    }

    function ModifyNodeTypeCallback(data) {

        if (data["result"] == "success") {
            var selectedNode = ($("#PositionTree").jstree("get_selected"));
            var jsondata = $("#PositionTree").jstree("rename_node", selectedNode,  $("#TypeName").val());
            $("#TypeModify").dialog("close");
        }else {
            OpenMsgDlg(  data["param"])
        }
    }

    function reflashtree() {
        $("#PositionTree").jstree("refresh", -1);
    }

    function AddNodeTypeCallback(data) {

        if (data["result"] == "success") {
            reflashtree();
        
            $("#TypeModify").dialog("close");//关闭对话框

        }else {
            OpenMsgDlg(  data["param"])
        }
    }

    function DelNodeType() {
        var selectedNode = ($("#PositionTree").jstree("get_selected"));

        var path = $("#PositionTree").jstree("get_path", selectedNode, false);
        var ary = [];
        ary = path;
        if (ary.length == 1) {

            OpenMsgDlg(  ""+getLanguage("auto_1596")+"");
            return;
        }
        OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function (param) {

            ShowLoading();
            PostRequest(  "/mainFrame/trainWeb/delCommtree", function (data) {
                    HidenLoading();
                
                if (data["result"] == "success") {
                    var jsondata = $("#PositionTree").jstree("delete_node", param);
                }else {
                    OpenMsgDlg(  data["param"])
                }
            }, {  "id": $(param).data("id") });
        }, selectedNode);

    }

    function DelNodeNode() {
        var selectedNode = ($("#PositionTree").jstree("get_selected"));
        
        OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function (param) {
            ShowLoading();
            PostRequest(  "/mainFrame/trainWeb/delCommtree", function (data) {
                    HidenLoading();
                if (data["result"] == "success") {
                    
                    var jsondata = $("#PositionTree").jstree("delete_node", param);
                }else {

                    OpenMsgDlg(  data["param"])
                }
            }, {  "id": $(param).data("id") });
        }, selectedNode);

    }

    function hasEditRight(){
        if(currentKey == "7"){
            return	hasRight("_Train_Knowledge_Resource_EDIT_TYPE");
            
        }else if(currentKey == "8"){
            return	hasRight("_Train_Knowledge_Courseware_EDIT_TYPE");
        
        }else if(currentKey == "9"){
            return	hasRight("_Train_Knowledge_Video_EDIT_TYPE");
            
        }else if(currentKey == "10"){
            return	hasRight("_Train_Knowledge_LIB_EDIT_TYPE");
        
        }
    }

    function hasSetRight(){
        if(currentKey == "7"){
            return	hasRight("_Train_Knowledge_Resource_SET_ADMINISTRATOR");
        
        }else if(currentKey == "8"){ 		
            return	hasRight("_Train_Knowledge_Courseware_SET_ADMINISTRATOR");
            
        }else if(currentKey == "9"){
            return	hasRight("_Train_Knowledge_Video_SET_ADMINISTRATOR");

        }else if(currentKey == "10"){
            return	hasRight("_Train_Knowledge_LIB_SET_ADMINISTRATOR");
            
        }
    }
    
    function hasAddRight(){      	
        
        if(currentKey == "7"){
            return hasRight("_Train_Knowledge_Resource_ADD_TYPE");
                
        }else if(currentKey == "8"){
            return	hasRight("_Train_Knowledge_Courseware_ADD_TYPE");
            
        }else if(currentKey == "9"){
            return	hasRight("_Train_Knowledge_Video_ADD_TYPE");
                
        }else if(currentKey == "10"){
            return	hasRight("_Train_Knowledge_LIB_ADD_TYPE");
        }
        
    }   
        
    function hasDelRight(){
        if(currentKey == "7"){
            return	hasRight("_Train_Knowledge_Resource_DEL_TYPE");
                    
        }else if(currentKey == "8"){
            return	hasRight("_Train_Knowledge_Courseware_DEL_TYPE");

        }else if(currentKey == "9"){
            return	hasRight("_Train_Knowledge_Video_DEL_TYPE");

        }else if(currentKey == "10"){
            return	hasRight("_Train_Knowledge_LIB_DEL_TYPE");
        }
    }
    

    function ImportNode() {
        OpenImportDepDlg(
        function () {
            $("#PositionTree").jstree("refresh", -1);
        });

    }

    function AddNodeType() {
        $("#TypeName,#TypeCode").val("");
        $("#TypeModify").dialog("option", { title: Title_AddType });
        $("#TypeModify").dialog("open");

    }

    function AddNode() {
        $("#NodeName,#NodeCode").val("");
        $("#NodeModify").dialog("option", { title: Title_AddNode });
        $("#NodeModify").dialog("open");

    }

    function reflashtree() {
        $("#PositionTree").jstree("refresh", -1);
    }

    function DeleteNodeCallback(data) {
        if (data["result"] == "success") {
            var selectedNode = ($("#PositionTree").jstree("get_selected"));
            var jsondata = $("#PositionTree").jstree("delete_node", selectedNode);
        } else {

            OpenMsgDlg(  data["param"])
        }
    }

    function InitTree() {

        $("#PositionTree") .jstree({ "json_data":
                {
                    "ajax": {
                            "type": "post",
                        "url":  "/mainFrame/trainWeb/queryTypeTree",
                        "dataType": "json"  ,
                        "data": {   "rootid": currentKey,"token":sGet("token") }
                    }
                },
                "contextmenu":{
                    select_node: true,
                    items: getMenu
                },
                "themes":{
                    "theme": "apple"
                },
                "plugins": ["themes", "json_data", "ui", "contextmenu" ]
            }) .bind("select_node.jstree", function () {
            
        }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); });

    }

    $("#TypeModify").dialog({closeText:""+getLanguage("0000_close")+"",
        autoOpen: false,
        width: 600,
        height:250,
        modal: true,
        appendTo: "form",
        buttons: [{
            text: ""+getLanguage("0000_ok")+"",
            "class": "btn btn-primary btn-minier",
            click: function () {
                
                    if ($(".TypeModify_needcheck").valid()) {
                    var Title = $("#TypeModify").dialog("option", "title");
                    if (Title == Title_AddType) {
                        var selectedNode = ($("#PositionTree").jstree("get_selected"));

                        PostRequest(  "/mainFrame/trainWeb/addCommtree", AddNodeTypeCallback, {   "rootid":currentKey, "parentid": $(selectedNode).data("id"), "Name": $("#TypeName").val(),"Code":$("#TypeCode").val() });
                    }
                    else if (Title == Title_ModifyType) {
                        var selectedNode = ($("#PositionTree").jstree("get_selected"));

                        PostRequest(  "/mainFrame/trainWeb/editCommtree", ModifyNodeTypeCallback, {  "rootid":currentKey, "id": $(selectedNode).data("id"), "Name": $("#TypeName").val(), "Code": $("#TypeCode").val() });

                    }
                    
                }
                
            }
        },{
            text: ""+getLanguage("0000_cancle")+"",
            "class": "btn btn-default btn-minier",
            click: function () {
                $(this).dialog("close");

            }
        }
    ],
        close: function () {

        }
    });

    $("#NodeModify").dialog({closeText:""+getLanguage("0000_close")+"",
        autoOpen: false,
        width: 500,
        modal: true,
        appendTo: "form",
        buttons:[{
            text: ""+getLanguage("0000_ok")+"",
            "class": "btn btn-primary btn-minier",
            click: function () {
                
                
                if ($(".NodeModify_needcheck").valid()) {
                    var Title = $("#NodeModify").dialog("option", "title");
                    if (Title == Title_AddNode) {
                        var selectedNode = ($("#PositionTree").jstree("get_selected"));

                        ShowLoading() ;
                        PostRequest( "/mainFrame/Organize/addPositionItem", function (data) {
                            HidenLoading();
                            if (data["result"] == "success") {
                                var selectedNode = ($("#PositionTree").jstree("get_selected"));
                                var js = {
                                    data: { "title": $("#NodeCode").val() + ":" + $("#NodeName").val(), "icon": "images/adims.ico" }
                                };
                                var NewNode = $("#PositionTree").jstree("create_node", selectedNode, "last", js, null, true);

                                $(NewNode).data("id", data["param"]);
                                $("#PositionTree").jstree("open_node", selectedNode);

                                $("#NodeName,#NodeCode").val("");
                                $("#NodeModify").dialog("close");//关闭对话框
                            }
                            else {

                                OpenMsgDlg(  data["param"])
                            }
                        }, {   "parentNode": $(selectedNode).data("id"),
                            "NodeContent": $("#NodeName").val(), "Code": $("#NodeCode").val() });
                    }
                    else if (Title == Title_ModifyNode) {
                        var selectedNode = ($("#PositionTree").jstree("get_selected"));
                        ShowLoading() ;
                        
                        PostRequest(  "/mainFrame/Organize/editPositionItem",   function (data) {
                            HidenLoading();
                            if (data["result"] == "success") {
                                
                                var selectedNode = ($("#PositionTree").jstree("get_selected"));
                                var jsondata = $("#PositionTree").jstree("rename_node", selectedNode,$("#NodeCode").val()+":"+  $("#NodeName").val());
                                $("#NodeModify").dialog("close");

                            }
                            else {
                                OpenMsgDlg(  data["param"])
                            }
                        },{   "id": $(selectedNode).data("id"), "NodeContent": $("#NodeName").val(), "Code": $("#NodeCode").val() } );

                    }

                }

                
            }
        },{
            text: ""+getLanguage("0000_cancle")+"",
            "class": "btn btn-default btn-minier",
            click: function () {
                $(this).dialog("close");

                
            }
        }

    ],
        close: function () {

        }
    });


    // $("#TypeName").rules("add", { required: true });

    $("#userMemberdlg_type").change(changeUserMemberdlg);

    $("#userMemberdlg").dialog({closeText:""+getLanguage("0000_close")+"",
            autoOpen: false,
            width: 600,
            title: ""+getLanguage("auto_2458")+"",
            modal: true,
            appendTo: "form",
            buttons:[

            {
                text: ""+getLanguage("0000_ok")+"",
                "class": "btn btn-primary btn-minier",
                click: function () { 
                    const userData=[];
                    if($("#userMemberdlg_type").val() == "1"){
                        if($("#userMemberdlg_employeeid").val() == ""){
                            OpenMsgDlg(""+getLanguage("auto_2459")+"");
                            return;
                        }
                        const ids=$("#userMemberdlg_employeeid").val().split(",");
                        ids.forEach(e => {
                            const item={id:e,type:"1"};
                            userData.push(item);
                        });
                        userIds=userData;
                    }else if($("#userMemberdlg_type").val() == "2"){
                        if($("#userMemberdlg_depid").val() == ""){
                            OpenMsgDlg(""+getLanguage("auto_2460")+"");
                            return;
                        }
                        const ids=$("#userMemberdlg_depid").val().split(",");
                        ids.forEach(e => {
                            const item={id:e,type:"2"};
                            userData.push(item);
                        });
                        userIds=userData;
                    }
                        var param = {
                                "ids":JSON.stringify(userIds),
                                "remark":$("#userMemberdlg_remark").val(),
                                "right":$("#userMemberdlg_right").val(),
                                "id": $("#PositionTree").jstree("get_selected").data("id"),
                        }
                        
                        ShowLoading();
                        PostRequest( "/mainFrame/trainWeb/addResourceUserRight", function (data) {
                            HidenLoading();
                            if (data["result"] == "Failed") {
                                OpenMsgDlg(  data["param"]);
                            }else {
                                reloadResourceItemRight() ;

                                $("#userMemberdlg").dialog("close");
                            }
                        },param);	
                }
            },
            {
                text: ""+getLanguage("0000_cancle")+"",
                "class": "btn btn-default btn-minier",
                click: function () {
                    $(this).dialog("close");
                }
            }
        ]  ,
            close: function () {
                
            }
        });
    
    $("#addUser").click(function() {
        $(".userMemberdlg_cell").val("");
        $("#userMemberdlg_type").val("1");
        $("#userMemberdlg_right").val("0");
        $("#userMemberdlg").dialog("open");

        changeUserMemberdlg();

    });
    
    $("#editUser").click(function() {
        var ids = $("#userTable").jqGrid('getGridParam', 'selarrrow');
        if(IsNull(ids)){
                OpenMsgDlg(""+getLanguage("auto_2466")+"");
                return;
            }
        //区分部门与员工
        $("#userMemberdlg_type").val(0)
        const userData=[];
        ids.forEach(e => {
            var rowdata = $("#userTable").jqGrid('getRowData', e);
            var type;
            var memberId=rowdata["eId"];
            if(rowdata["type"]===""+getLanguage("2001_11")+""){
                type="1";
            }else{
                type="2";
            }
            const item={id:memberId,type:type,updateId:e};
            userData.push(item);
        });
        userIds=userData;
        
        $(".user_type").hide();
        $(".userMemberdlg_dep").hide();
        $(".userMemberdlg_user").hide();
        $("#userMemberdlg").dialog("open");
    });

    $("#removeUser").click(function(){

        var ids = $("#userTable").jqGrid('getGridParam', 'selarrrow');
        if(IsNull(ids)){
            OpenMsgDlg(""+getLanguage("auto_2466")+"");
            return;
        }

        OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
            
            var oSelectNode = $("#PositionTree").jstree("get_selected");
            var typeid = $(oSelectNode).data("id");
            var ids = $("#userTable"  ).jqGrid('getGridParam', 'selarrrow');
            ShowLoading();
        
            PostRequest( "/mainFrame/trainWeb/deleteResourceUserRight", function (data) {
                HidenLoading();
                if (data["result"] == "Failed") {
                    OpenMsgDlg(  data["param"]);
                }else {
                    
                    for(var i=ids.length-1; i>=0; i--){
                        $("#userTable" ).jqGrid("delRowData", ids[i]);		
                    }
                    
                    $("#userTable").jqGrid('setGridParam', {
                        datatype : 'json'
                    }).trigger('reloadGrid');
                }
            }, {   
                "id": typeid,
                "ids": JSON.stringify( ids) 
            });
        });
    });

    $("#userMemberdlg_employee") .click(
        function() {

            OpenselecteEmployee(function(data) {
                if (data.length == 0) {
                    return;
                }

                $("#userMemberdlg_employee").val("");
                $("#userMemberdlg_employeeid").val("");
                $.each(data,function(i, v) {

                    if ($("#userMemberdlg_employee").val() == "") {
                        $("#userMemberdlg_employee").val(v["name"]);
                        $("#userMemberdlg_employeeid").val(v["id"]);
                    } else {
                        $("#userMemberdlg_employee").val( 
                            $("#userMemberdlg_employee").val()+ ","+ v["name"] );
                        $("#userMemberdlg_employeeid").val(
                            $("#userMemberdlg_employeeid").val()+ ","+ v["id"]);
                    }

                });

            });
        });

    $("#userMemberdlg_dep").click(
        function() {

            OpenSelecteMulDep(function(data) {
                if (data.length == 0) {
                    return;
                }

                $("#userMemberdlg_dep").val("");
                $("#userMemberdlg_depid").val("");
                $.each(data, function(i, v) {

                    if ($("#userMemberdlg_dep").val() == "") {
                        $("#userMemberdlg_dep").val(v["value"]);
                        $("#userMemberdlg_depid").val(v["id"]);
                    } else {
                        $("#userMemberdlg_dep").val(
                                $("#userMemberdlg_dep").val() + ","
                                        + v["value"]);
                        $("#userMemberdlg_depid").val(
                                $("#userMemberdlg_depid").val()
                                        + "," + v["id"]);
                    }

                });

            });
        });


    function reloadResourceItemRight() {

        var oSelectNode = $("#PositionTree").jstree("get_selected");

        $('#userTable').jqGrid("clearGridData");
        $("#userTable").jqGrid('appendPostData', {
            "id" : $(oSelectNode).data("id"),
            "name" : $("#userTable_filter_name").val()
        });
        $("#userTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }
        
    function reloadAminTablejqgrid() {
        var oSelectNode= $("#PositionTree").jstree("get_selected")
        $('#adminTable').jqGrid("clearGridData");
        $("#adminTable").jqGrid('appendPostData', {
            "id" : $(oSelectNode).data("id"),
            "code":$("#codeFilter").val(),
            "name":$("#adminFilter").val(),
            "depname":$("#depFilter").val(),
        });
        $("#adminTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
            
    }
        


</script>
</body>
</html>
