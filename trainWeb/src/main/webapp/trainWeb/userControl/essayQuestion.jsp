<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<script type="text/javascript"   src="/mainFrame/commonResource/js/kindeditor/kindeditor-all.js"  ></script>
<script type="text/javascript" 	charset="utf-8" src="/mainFrame/commonResource/js/kindeditor/lang/zh-CN.js"></script>
<script type="text/javascript"   src="/mainFrame/commonResource/js/vueComponent/InputWrap.js"  ></script>
<%@ include file="./selectTags.jsp"%>
 
<div id="easyQuestionDlg" style="display: none">
	<div id="easyQuestionCompent">
		<template>

			<div class="inputWrapCom2 inputWrapCom">
				<div class="inputLabel">
					<span class="labelName">
						<spring:message code='auto_964' />:
					</span>
				</div>
				<div class="inputCont">
					<input type="text" class="col-md-12 filter_cell" id="easyQuestion_desc">
				</div>
			</div>

			<input-wrap label="<spring:message code='auto_2539'/>:" required>
				<template v-slot:input-info>
					<div lass="form-group" style="height: 460px">
						<iframe frameborder="0" id="easyQuestion_content" style="height:100% ;margin:0px;padding:0px"
							src="/mainFrame/commonResource/jsp/poorEdit.jsp" width="100%"></iframe>
					</div>
				</template>
			</input-wrap>

			<input-wrap label="<spring:message code='auto_992'/>:" :required="true"
				v-if="data.fortype!='forQuestionnaire'">
				<template v-slot:input-info>
					<input placeholder="<spring:message code='0000_required'/>" type="text"
						class="col-md-12 filter_cell dlg_check required" id="essayQuestionnaireDlg_score"
						name="essayQuestionnaireDlg_score" v-model='data.score' />
				</template>
			</input-wrap>
			<input-wrap label="<spring:message code='auto_1852'/>:" v-if="data.fortype!='forQuestionnaire'">
				<template v-slot:input-info>
					<select class="form-control filter_cell dlg_check required" v-model="data.difficult">
						<option value="0">
							<spring:message code="4000_easy" />
						</option>
						<option value="1">
							<spring:message code="4000_general" />
						</option>
						<option value="2">
							<spring:message code="4000_difficult" />
						</option>
					</select>
				</template>
			</input-wrap>
			<div class="diF">
				<input-wrap label="<spring:message code='auto_1667'/>:" :required="true" v-if="pageTag === 'question'">
					<template v-slot:input-info>
						<input type="text" v-on:click='selectquestiontype' style="min-width: 300px"
							placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly"
							class="col-md-12  filter_cell" v-model='data.qtype'></input>
						<input type="hidden" class="col-md-12 filter_cell" v-model='data.qtypeid'></input>
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='1000_TrainTag'/>:" :required="true">
					<template v-slot:input-info>
						<input type="text" id="essayQuestion_TagsName" v-on:click='selectTag'
							placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly"
							class="col-md-12  filter_cell" v-model='data.tag.labels' style="min-width: 300px"></input>
						<input type="hidden" id="essayQuestion_Tagsid" class="col-md-12 filter_cell"
							v-model='data.tag.values'></input>
						<!-- <tags :data="data.tag" v-model="data.tag"></tags> -->
					</template>
				</input-wrap>
			</div>
			<input-wrap label="<spring:message code='4000_44'/>:">
				<template v-slot:input-info>
					<input type="text" class="col-md-12 filter_cell" v-model='data.topic' />
				</template>
			</input-wrap>
			<input-wrap label="<spring:message code='auto_1391'/>:" v-if="data.fortype != 'forQuestionnaire'">
				<template v-slot:input-info>
					<textarea v-model='data.analyze' class="form-group " style="width: 100%; height: 150px"></textarea>
				</template>
			</input-wrap>
		</template>
	</div>
</div>

<script type="text/javascript" language="javascript">
	
	debugger
	var g_SelectionBookmark = null;
	var easyQuestionDlgCallBack = null;
	var g_easyQuestionDlg = false;
	var	 g_OpeneasyQuestionDlgInner_vue= null;
	var g_OpeneasyQuestionDlgInner_editor = null;

	var EasyQuestionDlg_content_framewindow = null;
	var g_initEasyQuestionDlgcontentInterval = null;
	var g_OpenEasyQuestionDlgInner_param = null;
	function initEasyQuestionDlgcontent(){
		if(!( !IsNull(easyQuestion_content.contentWindow ) ||  !IsNull(easyQuestion_content.window ))){
			return;
		}
		EasyQuestionDlg_content_framewindow = easyQuestion_content.contentWindow != null ? easyQuestion_content.contentWindow : easyQuestion_content.window;
		if(IsNull(EasyQuestionDlg_content_framewindow.init)  ){
			return;
		}
		EasyQuestionDlg_content_framewindow.init(getClientHeight()-500);

		EasyQuestionDlg_content_framewindow.setHtml(g_OpenEasyQuestionDlgInner_param.title?g_OpenEasyQuestionDlgInner_param.title:"");

		clearInterval(g_initEasyQuestionDlgcontentInterval);	
	}

	function OpeneasyQuestionDlgInner(callBack, param) { 
		console.error(""+getLanguage("auto_2787")+"")
		easyQuestionDlgCallBack = callBack;
		g_OpenEasyQuestionDlgInner_param=param;
		g_initEasyQuestionDlgcontentInterval = setInterval(initEasyQuestionDlgcontent,50);
		if (!g_easyQuestionDlg) {
			g_OpeneasyQuestionDlgInner_vue = new Vue({
				el : '#easyQuestionCompent',
				data(){  
					return	{
						"data": {  
							"content":"",
							"answer":[],
							"difficult":0,
							"tag":{
								values:[],
								labels:[]
							}, 
							"title":""
						},
						"pageTag": "question",
					};
				},
				methods : {
					selectTag(){

						let _this = this
						const ids = $("#essayQuestion_Tagsid").val().split(",")
						const names = $("#essayQuestion_TagsName").val().split(",")

						openSelecteQuestionTitle(function (data) {

							if(!data){
								let arr = {}
								ids.map((val,index)=>{
									names.map((_e,indey)=>{
										if(val!='' && _e!='' && index==indey){
											arr[val]={
												id:val,
												name:_e
											}
										}
									})
								})
								return arr
							}
							_this.data.tag.values =[]
							_this.data.tag.labels =[]

							$.each(data, function(i, v) {
								_this.data.tag.values.push(v["id"])
								_this.data.tag.labels.push(v["name"])
							});
						});


					},
					selectquestiontype: function(e){
						var  typeid = "";
						if(this.data.fortype =='forlevel'){
							typeid = 'levelBankTree';
						}else if(this.data.fortype!='forQuestionnaire'){
							typeid = 800;
						}else{
							typeid = 801;
						}
						var that = this;
						OpenselectCommonTree(function(data) {
							Vue.set(that.data , "qtypeid", data["id"]);
							Vue.set(that.data , "qtype", data["name"]);
						}, {
							"url" : "/mainFrame/trainWeb/queryTypeTree",
							"rootid" : typeid
						});
					}
				},
				mounted: function () {
					var obj=this;
					PostRequest("/mainFrame/trainWeb/queryTrainTags", function(data) {
						if(IsNull(obj.data.tag.options)){
							obj.$set(obj.data,'tag',data);
						}
					});
				}
			});
			g_easyQuestionDlg = true;		 
			
		}
		var easyDlg = $("#easyQuestionDlg").dialog({
				autoOpen : false,
				width : getContentWidth()/1.5 > 1200 ? 1200 : getContentWidth()/1.5, 
				title : ""+getLanguage("4000_essayquestion")+"",
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				maxHeight: getClientHeight()-100, 
				buttons : [{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						if ($(".dlg_check").length > 0 && !$(".dlg_check").valid()) {
						    console.log("dlg_check");
					        return;
				        }
						// var  content = (tinymce.get('easyQuestionDlg_content').getContent());
						// if(content==""){ //textare无法做校验
						// 	OpenMsgDlg(""+getLanguage("auto_2541")+"");
						// 	return;
						// }
						var content = easyQuestion_content.contentWindow.getContent();
						if (!content) {
							OpenMsgDlg("" + getLanguage("auto_2566") + "");
							return;
						}
						if(g_OpeneasyQuestionDlgInner_vue.data.fortype!='forQuestionnaire' && !checkFloat(g_OpeneasyQuestionDlgInner_vue.data.score)) {
							OpenMsgDlg(""+getLanguage("auto_2540")+"");
							return;
						}else if(g_OpeneasyQuestionDlgInner_vue.data.fortype!='forQuestionnaire' &&g_OpeneasyQuestionDlgInner_vue.data.score <=0){
							OpenMsgDlg(""+getLanguage("y_0021")+"");
							return;
						}
						if(!g_OpeneasyQuestionDlgInner_vue.data.qtypeid && g_OpeneasyQuestionDlgInner_vue.pageTag === "question"){
							OpenMsgDlg(""+getLanguage("auto_2788")+"");
							return;
						}

						var  $content =$(content);
						var answer = [];
						$content.find(".fillQuestion_answer").each(function(i,v){
						  	var $value = $(v);
							var items = $value.attr("placeholder").split("@@@");
							var score = items[items.length-1];  
						    items.splice(items.length - 1);
							var value =  items.join("@@@");
							answer.push({
								"id":$value.attr("id"),
								"value":value,//$value.attr("placeholder"),
								"score":score//items[items.length-1]
								
							})
						});
						g_OpeneasyQuestionDlgInner_vue.data.questiondesc =  $("#easyQuestion_desc").val();
						g_OpeneasyQuestionDlgInner_vue.data.title =  content;
						g_OpeneasyQuestionDlgInner_vue.data.answer = answer;
						g_OpeneasyQuestionDlgInner_vue.data.filterTagText = filterHtmlTag(content);
						
						if(g_OpeneasyQuestionDlgInner_vue.data.tag.values.length <= 0)  {
							OpenMsgDlg(getLanguage('x_0688'));
							return;
						}
						
						
						easyQuestionDlgCallBack(g_OpeneasyQuestionDlgInner_vue.data);
					
						easyDlg.dialog("close");
						resetValidator()

						resetValidator()
						// $(this).dialog("close");
							//alert(JSON.stringify(answer));
							//alert($content.html());
							return;	
						}
					},
					{
						text : "<spring:message code='0000_cancle'/>",
						"class" : "btn btn-default btn-minier",
						click : function() {
							easyDlg.dialog("close");
							resetValidator()

							// $(this).dialog("close");
						}
					}
				],
				close : function() {
					$('.filter_cell').val('');
					resetValidator()

				}
			});

		// easyDlg.dialog("open");
		$("#easyQuestionDlg").dialog("open");

		if(IsNull(param)){
			 g_OpeneasyQuestionDlgInner_vue.data = {"difficult":"0"};
			 g_OpeneasyQuestionDlgInner_vue.pageTag = "question";
			 $("#easyQuestion_desc").val('');
		}else{
			 $("#easyQuestion_desc").val(IsNull(param.questiondesc)? "":param.questiondesc);
		 	var _this=g_OpeneasyQuestionDlgInner_vue;
			var tag=_this.data.tag;
			var paramTag=param.tag;
			//param.tag={'values':[],'options':[]};
			 _this.data = param;//没有tag对象，组件tag没有初始值，内部data.value报错

			 let labelarr = []
			if(paramTag?.values?.length>0){
				paramTag.options.forEach(_e => {
					param.tags.forEach(_v=>{
						if(_e.value == _v){
							labelarr.push(_e.label)
						}
					})
				});
				_this.data.tag.labels = labelarr
			}

			//第一次打开，编辑时
			if(!IsNull(tag)&&IsNull(paramTag)){
				tag.values=[];
				tag.labels=[];
			    _this.$set( _this.data,'tag',tag);
			}
			_this.pageTag = param.pageTag || "question";
			
		}
		
		return false;
	}
</script>
<style>
	#easyQuestionCompent .el-select .el-input input{
		padding-top: 2px;
	    padding-bottom: 2px;
	    height: 32px;
	}
	#easyQuestionCompent .el-select .el-input__icon{
		line-height: 32px;
	}
	#easyQuestionCompent .btn-delete{
		margin-top: 12px;
    	margin-left: 20px;
	}
	#easyQuestionCompent .inputWrapCom{
		padding-bottom: 20px;
	}
</style>
