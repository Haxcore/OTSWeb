<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectVisitorComDlg" style="display:none" title=<spring:message code="1000_editEmployeeDlg_password"/> >

    <div id="selectVisitorComTreeView">

    </div>



</div>

<script type="text/javascript" language="javascript">

    var depview_hasloadtree = false;

    var SelectedNodeCfg;

    function GetSelectedDep() {
        var SelectedNode = $("#selectVisitorComTreeView").jstree("get_selected");

        if (SelectedNode.length == 0) {
            return null;
        }

        var text =  $("#selectVisitorComTreeView").jstree("get_text", SelectedNode) ;

       var t= text.split(":");

        return { "ID": SelectedNode.data("id"), "Name":t[1], "Code":t[0]};
    }

    var selectDepCallBack = null;

    function OpenSelecteVisitorCompanyInner(callBack) {
 
        selectDepCallBack = callBack;


        if (!depview_hasloadtree) {
            depview_hasloadtree = true;
            $("#selectVisitorComTreeView")

              .jstree({
                  "json_data":
              {

                  "ajax": { "type": "post",
                      "url": "/mainFrame/Organize/queryDepartment",
                      "dataType": "json",
                      "data": { "filter": "all", "needcode": true,"fromVisitor" : 'isVisitor',"token":sGet("token") }
                  }
              },
                  "themes":
              {
                  "theme": "apple"
              },
                  "plugins": ["themes", "json_data", "ui"]
              }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); }).bind("dblclick.jstree", function (event) { selectVisitorComOK(); });

            $("#selectVisitorComDlg").dialog({
               
                autoOpen: false,
                width: getClientWidth()-500,
                title: ""+getLanguage("auto_1614")+"",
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
                	                        
                	                    	  selectVisitorComOK();
                	                          
                	                    }
                	                },
                	 {
                	                    text:"<spring:message code='0000_cancle'/>",
                	                    "class": "btn btn-default btn-minier",
                	                    click: function () {
                	                    	
                	                        $(this).dialog("close");

                	                        
                	                    }
                	                }



                	            ]
                ,
                close: function () {
                	 $(this).dialog("close");
                }
            });
        }else{
        	 $("#selectVisitorComTreeView").jstree("refresh");
        }
        $("#selectVisitorComDlg").dialog("open");
        return false;
    }


    function selectVisitorComOK() {
        CurDepInfo = GetSelectedDep();

        if (CurDepInfo == null) {
            
            return;
        }

        selectDepCallBack(CurDepInfo);


        $("#selectVisitorComDlg").dialog("close");

    }





</script>
