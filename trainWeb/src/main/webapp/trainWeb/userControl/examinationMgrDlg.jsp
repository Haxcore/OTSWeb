<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div id="examMsgDlg" class="row-fluid">
	<iframe scrolling="auto" frameborder="0" id="examContentpage"
		class="contentframe" width="100%"></iframe>
</div>

<script type="text/javascript" language="javascript">

    var examDlgCallBack = null;
    var g_openExaminationMgrDlgInner = false;
    var g_eid="";
    var g_estate="";
    var g_backid="";
    var g_iclass=false;
    var g_type="";

    function openExaminationMgrDlgInner(params,callBack) {
        g_eid=params.id;
        g_estate=params.state;
        g_backid=params.backid;
        g_iclass=params.iclass;
        g_type=params.type;
    	
        examDlgCallBack = callBack;
        
        if (!g_openExaminationMgrDlgInner) {
        	g_openExaminationMgrDlgInner = true;
        	  	
        
            $("#examMsgDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()-200,
            	height:getClientHeight()-200,
                title: ""+getLanguage("3000_85")+"",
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
                            	$(this).dialog("close");
                            }
                        },/*button确定  */
         				 
                    ],/* 按钮 */
                close: function () {
                	examDlgCallBack();
                }
            });
        	$("#examContentpage").css("height", (getClientHeight()- 331 )+"px");
        } 
        sessionStorage.setItem("examPubState","0");
        $("#examContentpage").attr("src","/mainFrame/trainWeb/ExaminationPageFolder/exminationManagementPage.jsp?id="+g_eid+"&pState="+g_estate+""+"&from=ApplyTrainPlanActive&iclass=" + g_iclass + "&backid=" + g_backid +  "&type="+g_type+"&time="+new Date().getTime());
        $("#examContentpage").show();//解决对话框中iframe在不同页面打开后，打开时display=none的问题
    	
        $("#examMsgDlg").dialog("open");
        return false;
    }
	 
    
   
</script>
