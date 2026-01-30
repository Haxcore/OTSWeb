<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="editSpacesScoreDlg" title="<spring:message code='auto_1169'/>" style="display:none;z-index:100;">
	 <div id="editSpacesScoreVue">
		<div class="inputWrapCom" >
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="auto_1170"/>: </div>
			</div>
			<div class="inputCont" style="padding-top: 5px">
				{{editAnswer.fullscore}}
			</div>
		</div>
		<div class="inputWrapCom" >
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="auto_1171"/>: </div>
			</div>
			<div class="inputCont" style="padding-top: 5px">
				{{editAnswer.curscore}}
			</div>
		</div>
  		<div class="inputWrapCom" >
			<div  class="inputLabel" > 
				<div class="labelName" ><spring:message code="auto_1169"/>: </div>
			</div>
			<div class="inputCont">
				<input type="number" v-model= "editAnswer.editScore" class="number" min="0" :max="editAnswer.fullscore" placeholder="<spring:message code='auto_1172'/>"/>
			</div>
		</div>
		<div class="inputWrapCom" >
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="4000_44"/>: </div>
			</div>
			<div class="inputCont">
				<textarea v-model= "editAnswer.remark"   placeholder="<spring:message code='auto_1173'/>" />
			</div>
		</div>
	</div>
</div>

<script type="text/javascript" language="javascript">
var g_editSpacesIsInit = false;
var g_editSpacesCallBack; 
var editSpacesScoreVue;
function OpenEditSpacesScoreInner(params, callback) {
	console.error("OpenEditSpacesInner", params);
	g_editSpacesCallBack = callback;
	editSpacesScoreVue.editAnswer = Object.assign({}, params)
    $("#editSpacesScoreDlg").dialog("open"); 
}
$(function () {
	 editSpacesScoreVue = new Vue({
		 el: "#editSpacesScoreVue",
		 data() {
			 return {
				 editAnswer: {},
			 }
		 }
	 })
	 $("#editSpacesScoreDlg").dialog({
         closeText: "<spring:message code='0000_close'/>",
         modal: true,
         appendTo: "body",
         title: ""+getLanguage("auto_1169")+"",
         draggable: true,
         resizable: true,
         modal: true,
         autoOpen: false,
         width: 600,
         buttons:[
			{
                 text: "<spring:message code='0000_ok'/>",
                 "class": "btn btn-primary btn-minier",
                 click: function () { 
                 	 var setScore = editSpacesScoreVue.editAnswer;
                 	 if(!setScore.editScore && setScore.editScore !== 0){
                 		OpenMsgDlg(""+getLanguage("auto_1174")+"");
                 		return;
                 	 }
                 	 if(!checkFloat(setScore.editScore)){
                 		OpenMsgDlg(""+getLanguage("auto_1175")+"");
                 		return;
                 	 }
                 	 if(setScore.editScore && setScore.editScore >  setScore.fullscore){
                 		OpenMsgDlg(""+getLanguage("auto_1176")+"");
                 		 return;
                 	 }
                 	 g_editSpacesCallBack(setScore);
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

         ]
         
         
     });

});




</script>