<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectCommonTreeDlg" style="display:none" title=<spring:message code="1000_editEmployeeDlg_password"/> >

    <div id="select_CommonTreeView">

    </div>



</div>

<script type="text/javascript" language="javascript">

    var CommonTreeView_hasloadtree = false;

    var SelectedCommonTreeCfg;

    var paths="";

    function GetSelectedCommonTree() {
        var SelectedNode = selectCommonTreeParams.isMulti ==1 ? $("#select_CommonTreeView").jstree("get_checked") : $("#select_CommonTreeView").jstree("get_selected");

        if (SelectedNode.length == 0) {
            return null;
        }

        var text =  $("#select_CommonTreeView").jstree("get_text", SelectedNode) ;
        var backName="";
        var selectcfg = [];

        if(selectCommonTreeParams && selectCommonTreeParams.onlyGetName){
            backName=text.substr(text.indexOf(":")+1);
        }else{
            backName = paths ? paths : text;
        }

        if(selectCommonTreeParams.isMulti ==1){

            $.each(SelectedNode, function(index, value) {
                let temp = {}
                temp["id"] = $(value).attr("id");
                let name = $('#select_CommonTreeView').jstree('get_text', this);
                temp["name"] = name;
                selectcfg.push(temp);
            });
        }
        let result = selectCommonTreeParams.isMulti ==1 ? selectcfg : { "id": SelectedNode.data("id"), "name":backName}
        return result;
    }

    var selectCommonTreeCallBack = null;
    var selectCommonTreeParams = null;

    function OpenselectCommonTreeInner(callBack,param) {
 
        selectCommonTreeCallBack = callBack;

        selectCommonTreeParams=param;

        $("#select_CommonTreeView").jstree("destroy");

        $("#select_CommonTreeView").jstree({

            "json_data":{
                "ajax": { 
                    "type": "post",
                    "url":  param["url"],// "/mainFrame/Organize/queryDepartment",
                    "dataType": "json",
                    "data": { "filter": "all", "needcode": true, "rootid":param["rootid"],"token":sGet("token")}
                }
            },
            "checkbox" : {
                "two_state" : true
            },
            "themes":{
                "theme": "apple"
            },
            "plugins": selectCommonTreeParams.isMulti ==1 ? ["themes", "json_data", "ui","checkbox"] : ["themes", "json_data", "ui"]
        })
            .bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); })
            .bind("dblclick.jstree", function (event) { selectCommonTreeOK(); })
            .bind("select_node.jstree",function(e,data){
                //全路径
                const pathsArray=data.inst.get_path();
                let path="";
                pathsArray.forEach(element => {
                    if(path){
                    path+="/"+element
                    }else{
                    path+=element
                    }
                });
                paths=path;
            });


        $("#selectCommonTreeDlg").dialog({
            autoOpen: false,
            width: getClientWidth()*0.5,
            title: ""+getLanguage("auto_1186")+"",
            height: getClientHeight()-180,
            modal: true,
            appendTo: "form",
            draggable: true,
            resizeable: true,
            buttons: [{
                        text:"<spring:message code='0000_ok'/>",
                        "class": "btn btn-primary btn-minier",
                        click: function () {
                            selectCommonTreeOK();
                        }
                    },{
                        text:"<spring:message code='0000_cancle'/>",
                        "class": "btn btn-default btn-minier",
                        click: function () {
                            $(this).dialog("close");                           
                        }
            }],
            close: function() {}
        });
        
        if(param.dialogTitle){
            $("#selectCommonTreeDlg").dialog("option",'title',param.dialogTitle);

        }
        $("#selectCommonTreeDlg").dialog("open");
        return false;
    }


    function selectCommonTreeOK() {
               
        var CurDepInfo = GetSelectedCommonTree();

        if (CurDepInfo == null) {
            OpenMsgDlg(''+getLanguage('auto_2791'))
            return;
        }

        selectCommonTreeCallBack(CurDepInfo);


        $("#selectCommonTreeDlg").dialog("close");

    }





</script>
