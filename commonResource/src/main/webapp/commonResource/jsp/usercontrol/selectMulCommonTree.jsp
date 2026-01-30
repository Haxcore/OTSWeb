<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectMulCommonTreeDlg" style="display:none" title=<spring:message code="1000_editEmployeeDlg_password"/> >

    <div id="select_MulCommonTreeView">

    </div>



</div>

<script type="text/javascript" language="javascript">

    var CommonTreeView_hasloadtree = false;

    var SelectedCommonTreeCfg;

    var paths="";
 
    var selectMulCommonTreeCallBack = null;
    var selectMulCommonTreeParams = null;

    function OpenselectMulCommonTreeInner (callBack,param) {
 
        selectMulCommonTreeCallBack = callBack;

        selectMulCommonTreeParams=param;

        	$("#select_MulCommonTreeView").jstree("destroy");

            $("#select_MulCommonTreeView").jstree({

              "json_data":{

                  "ajax": { 
                      "type": "post",
                      "url":  param["url"],// "/mainFrame/Organize/queryDepartment",
                      "dataType": "json",
                      "data": { "filter": "all", "needcode": true, "rootid":param["rootid"] ,
                    	  "token":sGet("token")}
                  }
              },
                  "themes":
              {
                  "theme": "apple"
              },"checkbox" : {
                  "two_state" : true
              },
                "contextmenu" : {
                    select_node : true,
                    items : {

                        "create" : null,
                        "rename" : null,
                        "remove" : null,
                        "ccp" : null,
                        "all" : {

                            "label" : ""+getLanguage("auto_810")+"",
                            "action" : function(obj) {

                                $("#select_MulCommonTreeView").jstree(
                                        "check_all");

                            }
                        },

                        "notall" : {

                            "label" : ""+getLanguage("auto_1609")+"",
                            "action" : function(obj) {

                                $("#select_MulCommonTreeView").jstree(
                                        "uncheck_all");

                            }

                        },
                        "reverse" : {
                            "separator_before" : false,
                            "separator_after" : true,
                            "label" : ""+getLanguage("auto_1610")+"",
                            "action" : function(obj) {

                                var checkednodes = $(
                                        "#select_MulCommonTreeView")
                                        .jstree("get_checked");
                                var uncheckednodes = $(
                                        "#select_MulCommonTreeView")
                                        .jstree("get_unchecked");

                                $.each(checkednodes, function(i, n) {

                                    $("#select_MulCommonTreeView").jstree(
                                            "uncheck_node", $(n));

                                });
                                $.each(uncheckednodes, function(i, n) {

                                    $("#select_MulCommonTreeView").jstree(
                                            "check_node", n);

                                });

                            }

                        },
                        "allchild" : {

                            "label" : ""+getLanguage("auto_1611")+"",
                            "action" : function(obj) {
                                $("#select_MulCommonTreeView").jstree(
                                        "check_node", obj);
                                
                                var nodes = obj.find("li");

                                $.each(nodes, function(index, value) {

                                    $("#select_MulCommonTreeView").jstree(
                                            "check_node", value);
                                });

                            }

                        },
                        "notallchild" : {

                            "label" : ""+getLanguage("auto_1612")+"",
                            "action" : function(obj) {
                                $("#select_MulCommonTreeView").jstree(
                                        "uncheck_node", obj);
                                
                                var nodes = obj.find("li");

                                $.each(nodes, function(index, value) {

                                    $("#select_MulCommonTreeView").jstree(
                                            "uncheck_node", value);
                                });

                            }

                        }

                    }
                },
                "plugins": ["themes", "json_data", "ui", "checkbox", "contextmenu"]
              })
              .bind("load_node.jstree", function (e, data) { 
                  data.inst.open_all(-1); 
                  if(selectMulCommonTreeParams != null && selectMulCommonTreeParams.selectedids != null){
                        var temp = selectMulCommonTreeParams.selectedids.split(",");
                        $.each(temp, function(i,v){
                            $("#select_MulCommonTreeView").jstree("check_node", $("#select_MulCommonTreeView").find("#"+v) );
                        })
                    }
               })
              .bind("dblclick.jstree", function (event) { selectMulCommonTreeOK(); })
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



            $("#selectMulCommonTreeDlg").dialog({
               
                autoOpen: false,
                width: getClientWidth()-500,
                title: ""+getLanguage("auto_1186")+"",
                height: getClientHeight()-180,
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
                buttons: 
                [

                    {
                        text:"<spring:message code='0000_ok'/>",
                        "class": "btn btn-primary btn-minier",
                        click: function () {
                            
                                selectMulCommonTreeOK();
                            
                        }
                    },
                    {
                        text:"<spring:message code='0000_cancle'/>",
                        "class": "btn btn-default btn-minier",
                        click: function () {
                            $(this).dialog("close");

                            
                        }
                    }
                ],
                close: function () {

                }
            });
         
        $("#selectMulCommonTreeDlg").dialog("open");
        return false;
    }


    function selectMulCommonTreeOK() {
        var SelectedNode = null;

        SelectedNode = $("#select_MulCommonTreeView").jstree("get_checked"); //使用get_checked方法

        var selectcfg = {};
        var selectids="";
        var selectName="";
 
		$.each(SelectedNode, function(index, value) {
 
            if(selectids != ""){
                selectids +=","+$(value).attr("id");
            }else{
                selectids +=$(value).attr("id");
            }

            
            var text = $("#select_MulCommonTreeView").jstree("get_text", value);
            var backName="";
            if(selectMulCommonTreeParams && selectMulCommonTreeParams.onlyGetName){
                backName=text.substr(text.indexOf(":")+1);
            }else{
                backName=paths?paths:text;
            }
 
            if(selectName != ""){
                selectName +=","+ backName;
            }else{
                selectName += backName;
            }



        });
        
        selectcfg={
            "ids":selectids,
            "names":selectName,
        }


        if(selectMulCommonTreeCallBack){
            selectMulCommonTreeCallBack(selectcfg);
        }


        $("#selectMulCommonTreeDlg").dialog("close");
    }





</script>
