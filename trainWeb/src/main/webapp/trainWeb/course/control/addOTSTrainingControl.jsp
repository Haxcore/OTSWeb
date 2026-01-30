<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<script type="text/javascript">

	InitFileform();

</script>
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

<div id="OTSTrainDlg" style="display: none">
	<file-form :data="data" addtype="OTS<spring:message code='auto_1987'/>" type="otstraintask" ref="addOTStask"></file-form>
</div>

<script type="text/javascript" language="javascript">
	var langStr = getLangCode();
	if(langStr === "EN"){
		ELEMENT.locale(ELEMENT.lang.en);
	}
	var OTSTrainCallBack = null;
	var g_OTSTrainDlg = false;
	var titleDlg = null
	var paramData;
	
	var OTSTrainVue;//vue实例对象
	var OTSTrainDlg=null;
	
	function OpenOTSTrainDlgInner(callBack, _param) {
			let param = {
				..._param,
				startTime: _param.startTime ? new Date(_param.startTime) :'',
				endTime : _param.endTime ? new Date(_param.endTime) :'',
				// templateId: '',
				selectProType: _param.templateId?'template':'custom',
				// templateVal: ''
			}
            console.log('OpenOTSTrainDlgInner==>',param);
            OTSTrainCallBack = callBack;
            
            if(IsNull(param) || IsNull(param["update"])){
				param={
					courseId:param["courseId"],//require
					endTime:'',
					maxSpeed:'',
					minviewTime  :'',//require
					finishtype:'1',//时间类型
					canFix:false,//表示是否补考(true/false),
					fixTime:'',//整数，前端需要最大值10000) 
					passRate:60,//合格率
					reviewShow:false,//考试过程中允许查看评分
                    canLoadSnapshot: true,    // 加载工况
                    canChangeKM: true,    // 切换科目
                    canReplay: true,    // 重演
					subProcess: '',    // 3D工程配置
					dataConmmu: '',    // 对点组态文件
					km:'',//require
					mustDone:true,
					needsign:'0',
					profile:'',
					project:'',//require
					remindertime:'',//require
					scene:'',//场次
					startTime:'',
					taskId:'',
					name:'',//require
					trainRequirements:'',//培训要求
					weight:'',
					fromTaskType:param["fromTaskType"],//练习时 
					hmi:'',//require
					type:param["fromTaskType"] === "otsTrainPractice" ? "otstraintaskpractice" :"otstraintask",
					templateId: '',
					selectProType: 'custom',
					templateVal: ''
                };
			}
			
			
			if(g_OTSTrainDlg){
				OTSTrainVue.data=param;
			}
			
			paramData=param;

			if (!g_OTSTrainDlg) {
				
				OTSTrainVue=new Vue({
					el:"#OTSTrainDlg",
					methods:{
							
						},
					data(){
						return{
							data:param
						}

					}
				 });
				
				g_OTSTrainDlg = true;
 
				OTSTrainDlg = $("#OTSTrainDlg").dialog(
					{
						autoOpen : false,
						width : 900,
						title : ""+getLanguage("otstraintask")+"",
						modal : true,
						appendTo : "form",
						draggable : true,
						resizeable : true,
						buttons : [

								{
									text : "<spring:message code='0000_ok'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										const {name,minviewTime,km,type,project,hmi,passRate,remindertime,finishtype,startTime,endTime,weight,scene,fixTime} = OTSTrainVue.data
										const regx = /^0+(?=[0-9])/;//不能以0开头
										console.log('提交',passRate,type =='otstraintask' && passRate=='');

										if(IsNull(name.trim()) || IsNull(minviewTime) ||(type =='otstraintask' && passRate==='') ||IsNull(project)||IsNull(km) ){
											OpenMsgDlg(""+getLanguage("auto_1453"));
											return ;
										}
										if(checkLength(name,getLanguage("auto_964"),50,1,'noNum')) return
										if(checkLength(minviewTime,getLanguage("auto_2042"),1440,1)) return
										if(checkLength(fixTime,getLanguage("auto_2051"),10000,1)) return
										if(checkLength(weight,getLanguage("z_0268"),100,0)) return
										if(checkLength(scene,getLanguage("2001_22"),50,1,'noNum')) return
										if(type =='otstraintask'){
											if(checkLength(passRate,getLanguage('auto_2046'),100,0)) return
										} else if(regx.test(minviewTime) || regx.test(remindertime)){
											OpenMsgDlg(getLanguage('x_0320'));
											return ;
										}else if(remindertime && (Number(remindertime) > Number(minviewTime))){
											OpenMsgDlg(getLanguage('x_0321'));
											return ;
										}

										if(finishtype == "2") {

											if(startTime == "" || typeof(startTime) == "undefined"){
												OpenMsgDlg(""+getLanguage("auto_2035")+"");
												return ;
											}else{
												OTSTrainVue.data.startTime = timeNumberToDate(startTime,true)
											}
											if(endTime == "" || typeof(endTime) == "undefined"){
												OpenMsgDlg(""+getLanguage("auto_2036")+"");
												return ;
											}else{
												OTSTrainVue.data.endTime = timeNumberToDate(endTime,true)

											}
											if(startTime > endTime){
												OpenMsgDlg(""+getLanguage("auto_2037")+"");
												return ;
											}

										}
										if(OTSTrainVue.data.selectProType != 'template'){
											OTSTrainVue.data.templateId = ''
										}else{
											if(!OTSTrainVue.data.templateId || OTSTrainVue.data.templateId == ''){
												OpenMsgDlg(getLanguage('auto_1453'));
												return;
											}
										}
										OTSTrainCallBack(OTSTrainVue.data);
										OTSTrainDlg.dialog("close");
									}
								},
								{
									text : "<spring:message code='0000_cancle'/>",
									"class" : "btn btn-default btn-minier",
									click : function() {
										OTSTrainDlg.dialog("close");
									}
								}

						],
						close : function() {

						}
					});
			}
			titleDlg = param["fromTaskType"] === "otsTrainPractice" 
				? getLanguage("otstraintaskpractice") 
				: getLanguage("otstraintask")+"",

			OTSTrainDlg.dialog("option","title",titleDlg).dialog("open");

			return false;
		}
		
	function checkLength(params,tip,max,min,type) {
		
		if(IsNull(params)) return false;

		if(type ==='noNum' && params.length > max){
			OpenMsgDlg(tip + getLanguage('x_0322') + max + getLanguage('x_0323'));
			return true;
		}else if(type !=='noNum' && (params > max || params < min)){
			OpenMsgDlg(tip + getLanguage('x_0324') + min + "~" + max);
			return true;
		}
	}
</script>
