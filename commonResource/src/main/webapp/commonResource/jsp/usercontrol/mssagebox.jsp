<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 <style>
    #msgdlgcontent{
        white-space: pre-line;
    }
    .newBtn{
        border-radius: 3px;
        margin: 0 5px;
    }
    .newBtn:hover{
        box-shadow:0 2px 6px 0 rgba(0, 0, 0, 0.25);
        cursor: pointer;
    }
    .btn-search{
        background: #fff;
        color: #2a54d1;
        padding: 4px 20px;
        border: 1px solid #2a54d1;
    }
 </style>
<div id="msgdlg" title="<spring:message code='auto_1185'/>" style="display:none;z-index:100">
    <p id="msgdlgcontent">

    </p>
    
</div>

<div id="confirmDlg" style="display:none">
    <p id="confirmDlgcontent">

    </p>

</div>

<div id="bigmsgdlg" title="<spring:message code='auto_1185'/>" style="display:none;z-index:100;">
    <div id="bigmsgdlgcontent">

    </div>
    
</div>

<script type="text/javascript" language="javascript">
var g_MsgDlg_isInit=false;
var g_confirmDlgIsInit = false;
var g_OpenConfirmDlgParam;
var g_OpenConfirmDlgCallback;
var g_msgDlg_callback;
var g_BigmsgDlg_callback;

var initMsgDlg = null
var initConfirmDlg = null
var initBigMsgDlg = null

function OpenMsgDlgInner( msg, callback, param) {

	g_msgDlg_callback = callback || function() {}
    initMsgDlg.dialog("option", "title", ""+getLanguage('0000_msg')); 
    $("#msgdlgcontent").html(msg);

    initMsgDlg.dialog("open");
    if(param && param.autoClose && param.seconds && g_msgDlg_callback){
        setTimeout(() => {
            initMsgDlg.dialog("close");
            g_msgDlg_callback
        }, param.seconds*1000);
    }
    
}

function OpenConfirmDlgInner( msg, callback, param) {

    g_OpenConfirmDlgParam = param;
    g_OpenConfirmDlgCallback = callback;
    if (!g_confirmDlgIsInit) {
        g_confirmDlgIsInit = true;
    }
     

    $("#confirmDlgcontent").html(msg);
    initConfirmDlg.dialog("open");

}

function OpenBigMsgDlgInner( msg, callback, option) {
    g_BigmsgDlg_callback = callback || function() {}
 	if(option && Object.prototype.toString.call(option).slice(8, -1).toLowerCase() === "object"){
 		for(var key in option){
            initBigMsgDlg.dialog("option", key, option[key]);

 			// $("#bigmsgdlg").dialog("option", key, option[key]); 
 		}
 	}else{
         
        initBigMsgDlg.dialog("option", "title", getLanguage('0000_msg'));
 	}
    $("#bigmsgdlgcontent").html(msg);
    initBigMsgDlg.dialog("open");
}

var g_cancle = 'cancle';

$(function () {
    initConfirmDlg = $("#confirmDlg").dialog({
         modal: true,
         title:getLanguage('0000_msg'),
         maxHeight:getClientHeight()-130,
         appendTo: "body",
         draggable: true,
         resizeable: true,
         autoOpen: false,
         buttons: [

             {
                 text: ""+getLanguage("0000_ok"),
                 "class": "newBtn btn-search",
                 click: function () { 
                  
                    initConfirmDlg.dialog("close");
                    if (typeof (g_OpenConfirmDlgCallback) != 'undefined') {
                        g_OpenConfirmDlgCallback(g_OpenConfirmDlgParam);
                    }   
                 }
             },{
                 text: ""+getLanguage("0000_cancle")+"",
                 "class": "newBtn btn-search",
                 click: function () {

                    initConfirmDlg.dialog("close");

                    if(g_OpenConfirmDlgParam != null && !IsNull(g_OpenConfirmDlgParam["needCancleBack"])){ 
                         g_OpenConfirmDlgCallback(g_cancle);
                    }
                 }
             }

         ]
         
     });
     initMsgDlg = $("#msgdlg").dialog({
        closeText: "<spring:message code='0000_close'/>",
        title_html: true,
        appendTo: "form",
        draggable: true,
        maxHeight: 600,
        resizeable: true,
        modal: true,
        autoOpen: false,
        buttons:
        [

            {
                text: "<spring:message code='0000_ok'/>",
                "class": "newBtn btn-search",
                click: function () {
                    initMsgDlg.dialog("close");            
                }
            }
        ],
        close: function () {

            if (typeof (g_msgDlg_callback) != 'undefined') {
                g_msgDlg_callback();
            }
            initMsgDlg.dialog("close");
        }
    });
    
    initBigMsgDlg = $("#bigmsgdlg").dialog({

           width:800,
           maxHeight:getClientHeight()-130,
           height:"auto", //bug 192721 【Web】问卷导入调查题成功的提示框过大，需要调整 (提示框高度改为自适应)
           title_html: true,
           appendTo: "form",
           draggable: true,
           resizeable: true,
           modal: true,
           autoOpen: false, 
           buttons: [
                {
                   text: "<spring:message code='0000_ok'/>",
                   "class": "newBtn btn-search",
                   click: function () {
                    g_BigmsgDlg_callback()
                    initBigMsgDlg.dialog("close");
                   }
               },{
                   text: "<spring:message code='0000_cancle'/>",
                   "class": "newBtn btn-search",
                   click: function () {
                    initBigMsgDlg.dialog("close");
                   }
               },
           ],
           close: function () {

            if (typeof (callback) != 'undefined') {
                callback();
            }
            initBigMsgDlg.dialog("close");

        }
    });
});




</script>
