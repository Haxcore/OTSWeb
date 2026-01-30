<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selecteVideoDlg" style="display:none" >

    <div id="select_VideoTreeView">

    </div>



</div>

<script type="text/javascript" language="javascript">

    var Videoview_hasloadtree = false;

    var SelectedNodeCfg;

    function GetSelectedVideo() {
        var SelectedNode = $("#select_VideoTreeView").jstree("get_selected");

        if (SelectedNode.length == 0) {
            return null;
        }

        var text =  $("#select_VideoTreeView").jstree("get_text", SelectedNode) ;


        return { "ID": SelectedNode.data("id"), "Name":text};
    }

    var selectVideoCallBack = null;

    function OpenSelecteVideoInner(callBack) {
 
        selectVideoCallBack = callBack;


        if (!Videoview_hasloadtree) {
            Videoview_hasloadtree = true;
            $("#select_VideoTreeView")

              .jstree({
                  "json_data":
              {

                  "ajax": { "type": "post",
                      "url": "/mainFrame/trainWeb/queryTypeTree",
                      "dataType": "json",
                      "data": {   "rootid": 9 ,"token":sGet("token")}
                  }
              },
                  "themes":
              {
                  "theme": "apple"
              },
                  "plugins": ["themes", "json_data", "ui"]
              }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); }).bind("dblclick.jstree", function (event) { selectVideoOK(); });

            $("#selecteVideoDlg").dialog({
               
                autoOpen: false,
                width: getClientWidth()-500,
                title: ""+getLanguage("auto_2608")+"",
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
                	                        
                	                    	  selectVideoOK();
                	                          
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
        	 $("#select_VideoTreeView").jstree("refresh");
        }
        $("#selecteVideoDlg").dialog("open");
        return false;
    }


    function selectVideoOK() {
        CurVideoInfo = GetSelectedVideo();

        if (CurVideoInfo == null) {
            
            return;
        }

        selectVideoCallBack(CurVideoInfo);


        $("#selecteVideoDlg").dialog("close");

    }





</script>
