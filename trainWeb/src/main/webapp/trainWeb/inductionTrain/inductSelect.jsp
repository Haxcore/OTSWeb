<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selecteInductDlg" style="display:none">
    <div id="select_InductTreeView">
    </div>
</div>
<script type="text/javascript" language="javascript">

    var inductview_hasloadtree = false;
    var SelectedNodeCfg;
    function GetSelectedInduct() {
        var SelectedNode = $("#select_InductTreeView").jstree("get_selected");
        if (SelectedNode.length == 0) {
            return null;
        }
        var text =  $("#select_InductTreeView").jstree("get_text", SelectedNode) ;
        var t= text.split(":");
        return { "ID": SelectedNode.data("id"), "Name":t[1], "Code":t[0]};
    }
    var selectInductCallBack = null;

    function OpenSelecteInductInner(callBack) {
    	
        selectInductCallBack = callBack;
        if (!inductview_hasloadtree) {
            inductview_hasloadtree = true;
            var rootId = "804";
            $("#select_InductTreeView").jstree({
                  "json_data":
              {
                  "ajax": { "type": "post",
                      "url":  "/mainFrame/trainWeb/queryTypeTree",
                      "dataType": "json",
                      "data": { "filter": "all", "needcode": true,"rootid": rootId,"token":sGet("token")}
                  }
              },
                  "themes":
              {
                  "theme": "apple"
              },
                  "plugins": ["themes", "json_data", "ui"]
              }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); }).bind("dblclick.jstree", function (event) { selectInductartmentOK(); });

            $("#selecteInductDlg").dialog({
                autoOpen: false,
                width: getClientWidth()-500,
                title: getLanguage('x_0488'),
                height: getClientHeight()-180,
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                loadonce:true,
                buttons: [
       	                {
       	                    text:"<spring:message code='0000_ok'/>",
       	                    "class": "btn btn-primary btn-minier",
       	                    click: function () {
       	                    	  selectInductartmentOK();    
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
                	 $(this).dialog("close");
                }
            });
        }else{
        	 $("#select_InductTreeView").jstree("refresh");
        }
        $("#selecteInductDlg").dialog("open");
        return false;
    }
    function selectInductartmentOK() {
        CurInductInfo = GetSelectedInduct();
        if (CurInductInfo == null) {
            return;
        }
        selectInductCallBack(CurInductInfo);
        $("#selecteInductDlg").dialog("close");
    }
</script>
