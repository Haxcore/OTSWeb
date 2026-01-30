 <%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <div id="exportleveldlgcontrol" style="display:none">
 <table border="0" cellspacing="0" cellpadding="0" width="100%">
    <tr>
		<td style="padding-top: 12px;">
            <spring:message code="z_0758"/><select id="export_tableLayer" style="width:140px"></select>

			<span class="exportType" style="padding-left:20px"><spring:message code="z_0759"/></span>
            <select  class="exportType" id="export_type" style="width:140px">
                    <option value="1" >word</option>
                    <option value="2">excel</option>
                
            </select>
		</td>
	</tr>
	<tr >
        <td style="padding-top: 12px;">
            <input name="exportlevelradio" id="exportlevel_selectradio" type="radio" />
            <span><spring:message code="z_0757"/></span>
        </td>
    </tr>
     <tr >
         <td style="padding-top: 12px;">
             <input name="exportlevelradio" id="exportlevel_allradio" type="radio" />
             <span><spring:message code="4000_08"/></span>
        </td>
     </tr>
    <tr>
    	<td style="display: flex;align-items: center;">
	    	<input name="exportlevelradio"  id="exportlevel_rangeradio"  checked="checked" type="radio" />
	    	<span><spring:message code="auto_1351"/></span> 
	    	<div style="display: inline-block; padding:10px 0 0 10px;">
	    		<div>
	    			<input id="exportlevel_start" name="start" class="exportlevelcheck required" type="text"/><span>-</span> 
        			<input id="exportlevel_end" class="exportlevelcheck required" name="exportlevel_end" type="text"/>
	    		</div>
	    		<div class="inputTips" ><spring:message code="auto_1352"/>:1-3<spring:message code="auto_1353"/></div>
	    	</div>
        </td>
    </tr>
 
			
 </table>
 </div>

 <script type="text/javascript"  >
 var exportlevelcallback = null;
 var exportlevelparam = null;
 function OpenexportlevelDlgInner(callback, param) {
     exportlevelcallback = callback;

     $("#export_type").html("");
     
     if(typeof(param['exportword']) == 'undefined' || param['exportword'])
    	  {
    	 $(' <option value="1" >word</option>').appendTo($("#export_type"))  
    	  }
     if(typeof(param['exportexcel']) == 'undefined' || param['exportexcel'])
	  {
	 $(' <option value="2" >excel</option>').appendTo($("#export_type"))  
	  }
    	 
     exportlevelparam = param;
     document.getElementById("exportlevel_rangeradio").checked = true;
     ClearRuangRule();
     InitRangeRule();
     
     $("#export_tableLayer").html("");
     
     $("#exportlevel_start, #exportlevel_end").val("");
   
    	 $.each(param["level"], function(i,v){
    		 var selected = "";
    		 if(i == 0)
    			 {
    			 selected = "selected";
    			 }
    		 $('<option '+selected+' value="'+v["value"]+'" >' + v["name"] +"</value>").appendTo($("#export_tableLayer"));
    		 
    	 });
    		 
    		 
    		 
    	 
    	 
    	 initExportType();
     $("#exportleveldlgcontrol").dialog("open");
 }
 function ClearRuangRule() {
     $("#exportlevel_start").rules("remove", "required");
      
     $("#exportlevel_end").rules("remove", "required");
   
 }
 function InitRangeRule() {

     $("#exportlevel_start").rules("add", { required: true  });
     $("#exportlevel_end").rules("add", { required: true  });
 }
 function initExportType()
 {
    $("#export_type").removeAttr("disabled");
	$(".exportType").hide();
	if(typeof(exportlevelparam["needShowExportType"]) != 'undefined')
		 { 
	 	$.each(exportlevelparam["needShowExportType"], function(i,v){
	 		
	 		if($("#export_tableLayer").val() == v)
	 			{
                 $(".exportType").show();
 
                 if($("#export_tableLayer").val() == "train_plan_check_level2"){//培训计划二级审核版，则导出类型设置为excel
                    $("#export_type").val("2");
                    $("#export_type").attr("disabled",true);
                 }else{
                    $("#export_type").removeAttr("disabled");
                 }

	 			}
	 		
	 	} )
		 }
 }
 $(function () {
	 
	 $("#export_tableLayer").change(initExportType);
     
      
     if (document.getElementById("exportlevel_rangeradio").checked) {

         InitRangeRule();
     }
     else {
         ClearRuangRule();
     }

     $("#exportlevel_rangeradio, #exportlevel_allradio, #exportlevel_selectradio").click(function () {
         if (document.getElementById("exportlevel_rangeradio").checked) {

             InitRangeRule();
         }
         else {
             ClearRuangRule();
         }



     });

     $("#exportleveldlgcontrol").dialog({ closeText: ""+getLanguage("0000_close")+"",
         autoOpen: false,
         title: ""+getLanguage("auto_990")+"",
         width: 600,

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

                	   if (document.getElementById("exportlevel_selectradio").checked) {

                           result["type"] = "select";
                       }
                	   
                       if (document.getElementById("exportlevel_allradio").checked) {

                           result["type"] = "all";
                       }
                       if (document.getElementById("exportlevel_rangeradio").checked) {
                           result["type"] = "range";
                           
                           if (isNaN(parseInt( $("#exportlevel_start").val()))) {

                        	   OpenMsgDlg(""+getLanguage("auto_1354")+"");
                               return;
                           }
                           
                           if (isNaN(parseInt( $("#exportlevel_end").val()))) {

                        	   OpenMsgDlg(""+getLanguage("auto_1355")+"");
                               return;
                           }
                           
                           if (parseInt( $("#exportlevel_end").val()) < parseInt($("#exportlevel_start").val())) {

                        	   OpenMsgDlg(""+getLanguage("auto_1356")+"");
                               return;
                           }         

                           result["start"] = $("#exportlevel_start").val();
                           result["end"] = $("#exportlevel_end").val();

                       }
                       result["level"] = $("#export_tableLayer").val();
                       result["exportfiletype"] = $("#export_type").val();
                       exportlevelcallback(result);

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
 #exportleveldlgcontrol	.inputTips{
    color: #909399;
    font-size: 12px;
    line-height: 20px;
    /* background: #fffbe6; */
    /* background: #f4f4f5; */
    padding-top: 2px;
}
 </style>
