<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div id="trainClassMsgDlg" class="row-fluid">
	<iframe scrolling="auto" frameborder="0" id="trainclassContentPage"
		class="contentframe" width="100%"></iframe>
</div>

<script type="text/javascript" language="javascript">

    var trainClassDlgCallBack = null;
    var g_OpenTrainClassMgrDlgInner = false;
    var g_tid="";
    var g_tstate="";

    function openTrainClassMgrDlgInner(params,callBack) {
        g_tid=params.id;
        g_tstate=params.pstate;
    	
        trainClassDlgCallBack = callBack;
        
        if (!g_OpenTrainClassMgrDlgInner) {
        	g_OpenTrainClassMgrDlgInner = true;
        	  	
        
            $("#trainClassMsgDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()-200,
            	height:getClientHeight()-200,
                title: ""+getLanguage("3000_95")+"",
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
                	trainClassDlgCallBack();
                }
            });
        	$("#trainclassContentPage").css("height", (getClientHeight()- 331 )+"px");
        } 
        sessionStorage.setItem("classPubState","0");
    	$("#trainclassContentPage").attr("src","/mainFrame/trainWeb/TrainClass/TrainClass.jsp?id="+g_tid+"&from=ApplyTrainPlanActive");

         $("#trainclassContentPage").show();//解决对话框中iframe在不同页面打开后，打开时display=none的问题
    	
        $("#trainClassMsgDlg").dialog("open");
        return false;
    }
	 
    
   
</script>
