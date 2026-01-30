<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
<style>
	.panoSelectTimeType>div{
		position: relative;
		z-index: 9999;
	}
	.panoSelectTimeType{
		position: relative;
		z-index: 9999;
	}
</style>
<div id="PanoTrainDlg" style="display: none">
    <table>
		<tbody>
			<tr>
				<td>
					<spring:message code="auto_2040" />:<span style="color: red">*</span>
				</td>
				<td>
					<input  class="panotrainDlg_needcheck required" maxlength="30" style="width:100%;margin: 5px 0;" id="panotrain_name"></input>
				</td>
			</tr>
			<tr>
				<td>
					<spring:message code="h_panoTrainSelect" />:<span style="color: red">*</span>
				</td>
				<td>
					<span  style="width:100%;margin: 5px 0;" id="panotrain_panoTrain"></span>
					<button type="button" id="selectPanoTrain" class="btn btn-primary btn-sm">
						<spring:message code="z_0032" />
					</button>
				</td>
				<!-- <td>
					<select style="width:100%;margin: 5px 0;" id="panotrain_panoTrain"></select>
				</td> -->
			</tr>
			<tr>
				<td>
					<spring:message code="auto_2047" />:
				</td>
				<td>
					<input required type="checkbox" id="panotrain_compulsory" style="margin: 8px 0;" class="panotrainDlg_needcheck"/>
				</td>
			</tr>
			<tr>
				<td>
					<spring:message code="auto_2052" />:
				</td>
				<td>
					<input class="needcheck" style="width:100%;margin: 5px 0;" id="panotrain_detail"></input>
				</td>
			</tr>
			<tr>
				<td>
					<spring:message code="z_0262"/>:
				</td>
				<td>
					<input type="number" 
					onkeydown="handleInput(event)"
					id="TaskQuestinnaireDlg_weight" min="0" max="100" style="margin: 5px 0;width: 100%;"/>
				</td>
			</tr>
			<tr>
				<td>
					<spring:message code="z_0240" />:
				</td>
				<td>
					<select  style="width:100%;margin: 5px 0;" id="panotrain_hasElectronSign">
						<option value="0">
							<spring:message code='auto_677'/>
						</option>
						<option value="1">
							<spring:message code='auto_676'/>
						</option>
					</select>
				</td>
			</tr>
			
			<tr>
				<td>
					<spring:message code="z_0257" />:
				</td>
				<td>
					<select required style="width:fit-content;margin: 5px 0;" 
						id="panotrain_training">
						<option value="1">
							<spring:message code="z_0258" />
						</option>
						<option value="2">
							<spring:message code="z_0259" />
						</option>
						<option value="3">
							<spring:message code="z_0260" />
						</option>
						<option value="4">
							<spring:message code="z_0261" />
						</option>
					</select>
				</td>
			</tr>
			<tr>
				<td>
					<spring:message code="auto_2053" />:
				</td>
				<td>
					<select required style="width:100%;margin: 5px 0;"  id="panoSelectTimeType">
						<option value="1">
							<spring:message code="auto_1731" />
						</option>
						<option value="2">
							<spring:message code="auto_2054" />
						</option>
					</select>
				</td>
			</tr>
			<tr class="panoSelectTimeType">
				<td>
					<spring:message code="0000_starttime" />:
				</td>
				<td>
					<div class="input-group" style="margin-left: -4px;">
						<input 
							class="editQuestionnaireDlg_cell form-control questionnaire-date-picker-pano panotrainDlg_needcheck"
							id="panotrain_startTime" type="text"
							name="TaskQuestinnaireDlg_startTime" placeholder="yyyy-MM-dd HH:mm" />
						<span class="input-group-addon input-group-addon-start ">
							<i class="fa fa-calendar bigger-110"></i>
						</span>
					</div>
				</td>
			</tr>
			<tr class="panoSelectTimeType">
				<td>
					<spring:message code="0000_endtime" />:
				</td>
				<td>
					<div class="input-group" style="margin-left: -4px;">
						<input 
							class="editQuestionnaireDlg_cell form-control questionnaire-date-picker-pano panotrainDlg_needcheck"
							id="panotrain_endTime" type="text" name="TaskQuestinnaireDlg_endTime"
							placeholder="yyyy-MM-dd HH:mm" />
						<span class="input-group-addon input-group-addon-end">
							<i class="fa fa-calendar bigger-110"></i>
						</span>
					</div>
					
				</td>
			</tr>
		</tbody>
	</table>
</div>
	<script type="text/javascript" language="javascript">
        var langStr = getLangCode();
        if(langStr === "EN"){
            ELEMENT.locale(ELEMENT.lang.en);
        }
		var PanoTrainCallBack = null;

		var PanoTrainDlg=null;
		var ownerid = ''
        var langStr = getLangCode();
        var datePickerLang = langStr === "en" ? "en-US" : "zh-CN";
        var TaskQueDlg = null;
        var _param = {}  // 缓存
        $('.questionnaire-date-picker-pano').datetimepicker({
            format: "YYYY-MM-DD HH:mm",
            locale: datePickerLang,
        });

        function panoSelectTimeTypeChange(){
            if($("#panoSelectTimeType").val() == "1"){
                $(".panoSelectTimeType").hide();
            }else{
                $(".panoSelectTimeType").show();
            }
        }
		
		$("#selectPanoTrain").click(function(){
			let rowId = $("#panotrain_panoTrain").attr('sourceid')
			OpenSelectByPanoDlg(function(data){
				if(data){
					$("#panotrain_panoTrain")[0].setAttribute('ownerid', data.id)
					$("#panotrain_panoTrain")[0].setAttribute('sourceid', data.id)
					$("#panotrain_panoTrain")[0].innerHTML = data.name
				}
			},{ownerid:ownerid,rowId})
		})
		
		function OpenPanoTrainDlgInner(callBack, param) {
			_param = Object.assign({}, param)

			ownerid = _param.courseId
            PanoTrainCallBack = callBack;
            $('#panoSelectTimeType').change(panoSelectTimeTypeChange)
			$(".panoSelectTimeType").hide();
			if(param.hasMember){
				$("#selectPanoTrain").attr('disabled','disabled');
			}
			
			if(!PanoTrainDlg){
				PanoTrainDlg = $("#PanoTrainDlg").dialog(
                {

                    autoOpen : false,
                    width : 600,
                    title : getLanguage("h_panoTrain")+"",
                    modal : true,
                    appendTo : "form",
                    draggable : true,
                    resizeable : true,
                    buttons : [

                            {
                                text : "<spring:message code='0000_ok'/>",
                                "class" : "btn btn-primary btn-minier",
                                click : function(e) {
									if (!$(".panotrainDlg_needcheck").valid()) {
										return;
									}
                                    var saveParam={
										id: _param.courseId,
                                        title: $("#panotrain_name").val(),
                                        panoid: $("#panotrain_panoTrain")[0].getAttribute('ownerid'),
                                        mustDone: $("#panotrain_compulsory").prop("checked"),
                                        profile: $("#panotrain_detail").val(),
                                        finishType: $("#panoSelectTimeType").val(),
                                        startTime: $("#panotrain_startTime").val(),
                                        endTime: $("#panotrain_endTime").val(),
										weight: $("#TaskQuestinnaireDlg_weight").val(),
                                        needsign: $("#panotrain_hasElectronSign").val(),
										taskid: _param.taskId?_param.taskId:null,
                                        trainRequirements: $("#panotrain_training").val(),
									};
									const {finishType,startTime,endTime,weight,panoid} = saveParam
									if(!panoid){
										OpenMsgDlg(getLanguage("h_selectPanoTip"));
										return;
									}else if(weight && weight >100 ){
										OpenMsgDlg(getLanguage('x_0325'));
										return;
									}if(finishType == "2") {

										if(startTime == "" || typeof(startTime) == "undefined"){
											OpenMsgDlg(""+getLanguage("auto_2035")+"");
											return ;
										}
										if(endTime == "" || typeof(endTime) == "undefined"){
											OpenMsgDlg(""+getLanguage("auto_2036")+"");
											return ;
										}
										if(startTime > endTime){
											OpenMsgDlg(""+getLanguage("auto_2032")+"");
											return ;
										}
									}
									PostRequest("/mainFrame/trainWeb/Course/saveOrEditTrainPanoTask", function (data) {

										if (data["result"] == "success") {
											if(saveParam.taskid){
												OpenMsgDlg(getLanguage("auto_2153"));
											}else{
												OpenMsgDlg(getLanguage("3000_34"));
											}
											PanoTrainCallBack();
											$("#PanoTrainDlg").dialog("close");
										} else {
											OpenMsgDlg(data["param"]);
										}
									}, saveParam);
									resetValidator()
									$("#TaskQuestinnaireDlg_weight").val('')
									$("#selectPanoTrain").removeAttr("disabled");
                                }
                            },
                            {
                                text : "<spring:message code='0000_cancle'/>",
                                "class" : "btn btn-default btn-minier",
                                click : function() {
									$("#PanoTrainDlg").dialog("close");
									resetValidator()
									$("#TaskQuestinnaireDlg_weight").val('')
									$("#selectPanoTrain").removeAttr("disabled");

                                }
                            }

                    ],
                    close : function() {
						$("#PanoTrainDlg").dialog("close");
						resetValidator()
						$("#TaskQuestinnaireDlg_weight").val('')
						$("#selectPanoTrain").removeAttr("disabled");

                    }
                });
			}
			$("#PanoTrainDlg").dialog("open");
			setTimeout(()=>{
                initModalData(_param)
            })
			return false;
		}
		
		function initModalData(param){

			if(param.update){
				$("#panotrain_name").val(param.name)
				$("#panotrain_panoTrain")[0].setAttribute('ownerid', param.panoramicTrainid)
				$("#panotrain_panoTrain")[0].setAttribute('sourceid', param.panoramicSourceId)
				$("#panotrain_panoTrain")[0].innerHTML = param.panoramicTrainName
                $("#panotrain_compulsory")[0].checked = param.mustDone
				$("#panotrain_detail").val(param.profile)
				$("#panoSelectTimeType").val(param.finishtype)
				if(param.finishType == 2){
					$(".panoSelectTimeType").show();
					$("#panotrain_startTime").val(param.startTime)
					$("#panotrain_endTime").val(param.endTime)
				}
				$("#TaskQuestinnaireDlg_weight").val(param.weight)
				$("#panotrain_hasElectronSign").val(param.needsign)
				$("#panotrain_training").val(param.trainRequirements)
			}else{
                //清空旧数据
				$("#panotrain_name").val('')
				$("#panotrain_panoTrain")[0].setAttribute('ownerid', '')
				$("#panotrain_panoTrain")[0].setAttribute('sourceid', '')
                $("#panotrain_panoTrain")[0].innerHTML = ''
                $("#panotrain_compulsory")[0].checked = true
				$("#panotrain_detail").val('')
				$("#panoSelectTimeType").val(1)
				$("#panotrain_startTime").val('')
				$("#panotrain_endTime").val('')
				$("#TaskQuestinnaireDlg_weight").val('')
				$("#panotrain_hasElectronSign").val(0)
				$("#panotrain_training").val(0)
			}
			
			
		}
        
		function handleInput(e) {
			let a = e.key.replace(/[+\-^e]/g, '').replace('.',''); //限制输入+-符号和小数点
			if (!a || e.shiftKey ) { e.preventDefault(); }
		}
		
	</script>
