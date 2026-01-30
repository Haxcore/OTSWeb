 <%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <div id="exportdlgcontrol" style="display:none">
 <table border="0" cellspacing="0" cellpadding="0" width="100%">

    <tr class="export_show_question_type">
        <td style="display: flex; padding: 3px 20px 3px 13px;">

            <span style="width: 56px;"><spring:message code="z_0338"/></span> 
	    	<div style="padding-left: 10px;">
	    		<div>
	    			<select id="export_question_type" name="export_question_type">
                        <option value="1" selected="selected"><spring:message code="z_0342"/></option>
                        <option value="0"><spring:message code="z_0343"/></option>
                    </select>
	    		</div>
	    		<div class="inputTips tipDisPlay">
                   <span> <spring:message code="z_0339"/></span>
                   <span class="score-type"> <spring:message code="z_0340"/></span>
                   <span class="score-type"><spring:message code="z_0341"/></span>
                </div>
            </div>

        </td>
    </tr>
    <tr class="export-select-row">
        <td style="padding-bottom: 20px;"><input name="exportradio" id="selectradio" type="radio" /><span style="padding-left: 5px"><spring:message code="z_0757"/></span></td>
    </tr>
     <tr>
         <td><input name="exportradio" id="allradio" type="radio" /><span style="padding-left: 5px"><spring:message code="4000_08"/></span></td>
     </tr>
    <tr>
    	<td style="display: flex;align-items: center;">
	    	<input name="exportradio"  id="rangeradio"  checked="checked" type="radio" />
	    	<span style="padding-left: 5px"><spring:message code="auto_1351"/></span> 
	    	<div style="display: inline-block; padding-left: 10px;">
	    		<div style="padding-top:20px">
	    			<input id="export_start" name="start" class="exportcheck required" type="number"/><span>-</span> 
        			<input id="export_end" class="exportcheck required" name="export_end" type="number"/>
	    		</div>
	    		<div class="inputTips" ><spring:message code="auto_1352"/>:1-3<spring:message code="auto_1353"/></div>
            </div>          
        </td>
    </tr>
 </table>
 </div>

 <script type="text/javascript"  >
 var exportcallback = null;

 function OpenExportDlgInner(callback, setConfig) {
     exportcallback = callback;
     document.getElementById("rangeradio").checked = true;
     ClearRuangRule();
     InitRangeRule();
     $("#export_start, #export_end").val("");
     $("#export_question_type").val("1");
     if(setConfig && $.isPlainObject(setConfig)){
    	 for(var key in setConfig){
    		 $("#exportdlgcontrol").dialog("option", key, setConfig[key]);
    	 }
     }

     if(setConfig && setConfig.showQuestionType){
    	$(".export_show_question_type").show();
     }else{
        $(".export_show_question_type").hide();
     }

     if(setConfig && setConfig.showScoreTypeDsc){
    	$(".score-type").show();
     }else{
        $(".score-type").hide();
     }

     if(setConfig && setConfig.showSelectRow){
    	$(".export-select-row").show();
     }else{
        $(".export-select-row").hide();
     }


     


     $("#exportdlgcontrol").dialog("open");
 }
 function ClearRuangRule() {
     $("#export_start").rules("remove", "required");
      
     $("#export_end").rules("remove", "required");
   
 }
 function InitRangeRule() {

     $("#export_start").rules("add", { required: true  });
     $("#export_end").rules("add", { required: true  });
 }
 $(function () {

      
     if (document.getElementById("rangeradio").checked) {

         InitRangeRule();
     }
     else {
         ClearRuangRule();
     }

     $("#rangeradio, #allradio").click(function () {
         if (document.getElementById("rangeradio").checked) {

             InitRangeRule();
         }
         else {
             ClearRuangRule();
         }



     });

    $('#export_start').on('keydown', function(e) {
        let a = e.key.replace(/[+\-^e]/g, '').replace('.',''); //限制输入+-符号和小数点
        if (!a || e.shiftKey ) { e.preventDefault(); }
    });
    $('#export_end').on('keydown', function(e) {
        let a = e.key.replace(/[+\-^e]/g, '').replace('.',''); //限制输入+-符号和小数点
        if (!a || e.shiftKey ) { e.preventDefault(); }
    });

     $("#exportdlgcontrol").dialog({ closeText: ""+getLanguage("0000_close")+"",
         autoOpen: false,
         title: ""+getLanguage("auto_990")+"",
         width: 680,

         modal: true,
         appendTo: "form",
         draggable: true,
         resizeable: true,

         buttons: [

             {
                 text: ""+getLanguage("0000_ok")+"",
                 "class": "btn btn-primary btn-minier",
                 click: function () {
                	   var result = {};

                       
                       if (document.getElementById("selectradio").checked) {

                            result["type"] = "select";
                        }

                       if (document.getElementById("allradio").checked) {

                           result["type"] = "all";
                       }
                       if (document.getElementById("rangeradio").checked) {
                           result["type"] = "range";
                           
                           if (isNaN(parseInt( $("#export_start").val()))) {

                        	   OpenMsgDlg(""+getLanguage("auto_1354")+"");
                               return;
                           }
                           
                           if (isNaN(parseInt( $("#export_end").val()))) {

                        	   OpenMsgDlg(""+getLanguage("auto_1355")+"");
                               return;
                           }
                           
                           if (parseInt( $("#export_end").val()) < parseInt($("#export_start").val())) {

                        	   OpenMsgDlg(""+getLanguage("auto_1356")+"");
                               return;
                           }         
                           if (
                               parseInt($("#export_start").val()) <= 0 ||
                               parseInt($("#export_end").val()) <= 0
                           ) {
                               OpenMsgDlg(getLanguage("x_0007"));
                               return;
                           }

                           result["start"] = $("#export_start").val();
                           result["end"] = $("#export_end").val();

                       }

                       result["expQuestionType"]=$("#export_question_type").val();

                       exportcallback(result);

                       $(this).dialog("close");

                     
                 }
             },
{
                 text: ""+getLanguage("0000_cancle")+"",
                 "class": "btn btn-default btn-minier",
                 click: function () {
                     $(this).dialog("close");

                     
                 }
             }



         ] ,
         close: function () {

         }
     });
 });
   
 </script>
 <style>
 #exportdlgcontrol	.inputTips{
    color: #909399;
    font-size: 12px;
    line-height: 20px;
    /* background: #fffbe6; */
    /* background: #f4f4f5; */
    padding-top: 2px;
}


#exportdlgcontrol .tipDisPlay{
    display: flex;
    flex-direction: column;
}
 </style>
