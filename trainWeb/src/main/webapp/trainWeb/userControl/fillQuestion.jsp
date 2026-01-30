<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<script type="text/javascript"   src="/mainFrame/commonResource/js/kindeditor/kindeditor-all.js"  ></script>
<script   type="text/javascript" charset="utf-8" src="/mainFrame/commonResource/js/kindeditor/lang/zh-CN.js"></script>
<script type="text/javascript"   src="/mainFrame/commonResource/js/vueComponent/InputWrap.js"  ></script>
<%@ include file="./selectTags.jsp"%>
<style>
	.el-input--suffix{
		min-width: 300px;
	}
</style>
<script type="text/javascript" language="javascript">
	var g_FillQuestionDlg_contentLoadFinish = false;
 	function waitLoad(){}
	var FillQuestionDlg_content_framewindow = null;
 	function initFillQuestionDlgcontent(){
		if(!( !IsNull(FillQuestionDlg_content.contentWindow ) ||  !IsNull(FillQuestionDlg_content.window ))){
			return;
		}
		FillQuestionDlg_content_framewindow = FillQuestionDlg_content.contentWindow != null ? FillQuestionDlg_content.contentWindow : FillQuestionDlg_content.window;
	  	if(IsNull(FillQuestionDlg_content_framewindow.init)  ){
		  	return;
	    }
	  	FillQuestionDlg_content_framewindow.init(getClientHeight()-500);
		if(IsNull(g_OpenFillQuestionDlgInner_param)){
			FillQuestionDlg_content_framewindow.setHtml("");
            $(".filter_cell").val("");			
			$("#filter_state").val("0");
		}else{
			FillQuestionDlg_content_framewindow.setHtml(g_OpenFillQuestionDlgInner_param.title);
		}	
		clearInterval(g_initFillQuestionDlgcontentInterval);	
	}
</script>

<div id="FillQuestionDlg"   style="display: none">
	<div id="FillQuestionCompent" class="fillQuestionAnswerDlgTemplate">
		<input type="hidden" autofocus/>
		<input-wrap label="<spring:message code='auto_964'/>:" :required= "false">
	  	<template  v-slot:input-info >
				<input type="text"  class="col-md-12 filter_cell" v-model='data.questiondesc' />
			</template>
		</input-wrap>
		<input-wrap label="<spring:message code='auto_2539'/>:" required>
			<template  v-slot:input-info >
				<div lass="form-group" id="FillQuestionDlg_contentTd" style="height: 460px">
					<iframe frameborder="0" name="FillQuestionDlg_content" id="FillQuestionDlg_content" style="height:100% ;margin:0px;padding:0px" src="/mainFrame/commonResource/jsp/richEdit.jsp"
						width="100%"></iframe>
				</div>
			</template>
		</input-wrap>
		<input-wrap label="<spring:message code='auto_1391'/>:" >
			<template  v-slot:input-info >
				<textarea v-model='data.analyze'  class=" filter_cell " id="FillQuestionDlg_analyze"  style="width: 100%; height: 80px"></textarea>
			</template>
		</input-wrap>
		<input-wrap label="<spring:message code='auto_1887'/>:" >
			<template  v-slot:input-info >
				<div class="diF">
					<div style="display: grid;place-items: center;">
						<button type="button" @click="addShowRef" class="btn btn-primary btn-minier btn-showref"><spring:message code="s_fillquestion_add"/></button>
					</div>
					<div style="padding-left: 10px;" v-if="refShowList.length > 0">
						<p class="inputTips" style="margin: 0"><spring:message code="z_0004"/></p>
						<p class="inputTips" style="margin: 0"><spring:message code="z_0007"/></p>
					</div>
				</div>
				
				<ul v-if="refShowList.length > 0">
					<li v-for="(item, i) in refShowList" style="margin-bottom: 5px;">
						<div class="form-group" style="margin: 0px">
							<span class="serialNum">{{i+1}}</span>
							<spring:message code="auto_1889"/>: <input type="text"  v-model='item.showRefCode'   />
							<spring:message code="auto_1836"/>: <input type="text"  v-model='item.showRefValue'   /> 
							<span class="deleteBtn deleteBgIcon icon" @click="deleteShowRef(i)"></span>
							<span class="errorTip" v-if="item.error" >
								{{getText(item.error)}}
							</span>
						</div>
					</li>
				</ul>
			</template>
		</input-wrap>	
		<input-wrap label="<spring:message code='auto_1852'/>:" >
			<template  v-slot:input-info >
				<select class="form-control" id="filter_state" v-model="data.difficult">
					<option value="0"><spring:message code="4000_easy"/></option>
					<option value="1"><spring:message code="4000_general"/></option>
					<option value="2"><spring:message code="4000_difficult"/></option>
				</select>
			</template>
		</input-wrap>
		<div class="diF">
			<input-wrap label="<spring:message code='auto_1667'/>:"  :required= "true" v-if="pageTag === 'question'">
				<template  v-slot:input-info >
					<input type="text" v-on:click='selectquestiontype' placeholder="<spring:message code='0000_clickselect'/>"  readonly="readonly"  class="col-md-12  filter_cell"   v-model='data.qtype' style="min-width: 300px"></input>
					<input type="hidden"   class="col-md-12 filter_cell" v-model='data.qtypeid'></input>
				</template>
			</input-wrap>
			<input-wrap label="<spring:message code='1000_TrainTag'/>:" :required= "true">
				<template  v-slot:input-info >
					<input type="text" id="fillQuestion_TagsName" v-on:click='selectTag' placeholder="<spring:message code='0000_clickselect'/>"  readonly="readonly"  class="col-md-12  filter_cell"   v-model='data.tag.labels' style="min-width: 300px"></input>
					<input type="hidden"  id="fillQuestion_Tagsid" class="col-md-12 filter_cell" v-model='data.tag.values'></input>
					<!-- <tags :data="data.tag" v-model="data.tag"></tags> -->
				</template>
			</input-wrap>
		</div>
		<input-wrap label="<spring:message code='4000_44'/>:" >
			<template  v-slot:input-info >
				<textarea class="col-md-12 filter_cell" v-model='data.topic'  style="width: 100%; height: 80px"></textarea>
			</template>
		</input-wrap>
	</div>
</div>
<script type="text/javascript" language="javascript">
	debugger;
    var g_SelectionBookmark = null;
	var FillQuestionDlgCallBack = null;
	var g_FillQuestionDlg = false;
	var	 g_OpenFillQuestionDlgInner_vue= null;
	var g_OpenFillQuestionDlgInner_editor = null;
	 
    var g_OpenFillQuestionDlgInner_param = null;
	var g_initFillQuestionDlgcontentInterval = null;
	function OpenFillQuestionDlgInner(callBack, param) {
		g_OpenFillQuestionDlgInner_param = param;
		g_initFillQuestionDlgcontentInterval = setInterval(initFillQuestionDlgcontent,50);
		FillQuestionDlgCallBack = callBack;
		console.log('param',param);
		if (!g_FillQuestionDlg) {
			g_OpenFillQuestionDlgInner_vue = new Vue({
				el : '#FillQuestionCompent',
				data(){  
					return	{
						"data": {  
							"content":"",
							"answer":[],
							"difficult":"0",
							tag:{
								values:[],
								labels:[]
							}
						},
						"showSetQuestions": {
						},
						"pageTag": "question",
						"refShowList": []
					};
				},
				methods:{
					selectTag(){
						let _this = this
						
						const ids = $("#fillQuestion_Tagsid").val().split(",")
						const names = $("#fillQuestion_TagsName").val().split(",")

						openSelecteQuestionTitle(function (data) {
							console.log('openSelecteQuestionTitle',data);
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
					
					selectOptions (option) {
						this.showSetQuestions = Object.assign({}, option);
					},
					selectOptionsTerm (option) {
						this.showSetQuestionTerm = Object.assign({}, option);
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
					},
					addShowRef: function() {
						this.refShowList.push({
							"showRefCode": "",
							"showRefValue": ""
						})
					},
					deleteShowRef: function(index) {
						this.refShowList.splice(index, 1);
					},
					checkShowRef: function() {
						var _this = this;
						var len = _this.refShowList.length;
						if(len < 1){
							return true;
						}
						var flag = true;
						for(var i = 0; i < len; i++ ) {
							var errorMsg = "";
							var item = _this.refShowList[i];
							if(!item.showRefCode && !item.showRefValue){
								errorMsg = "all"
							}else if(!item.showRefCode){
								errorMsg = "code"
							}else if(!item.showRefValue) {
								errorMsg = "value"
							}
							if(errorMsg){
								flag = false;
								_this.$set(_this.refShowList[i], "error", errorMsg);
							}
						}
						return flag;
					},
					getText: function(code){
						if(!code){
							return ''
						}
						code = 's_fillquestion_'+code;
						return getLanguage(code);
					}
				}, 
				watch: {
					data: {
						handler: function(newVal, oldVal) {
							 if(this.refShowList.length < 1 && newVal.refShowList && newVal.refShowList.length > 0) {
								this.refShowList = ([]).concat(newVal.refShowList);
							}else if(this.refShowList.length < 1 && newVal.showRefCode && newVal.showRefValue){
								var newRefShowObj = {
									"showRefCode": newVal.showRefCode,
									"showRefValue": newVal.showRefValue
								}
								this.refShowList.push(newRefShowObj)
							}
						},
						deep: true,
					}
				},
			});
			g_FillQuestionDlg = true;				
				
			}



			var fillDlig = $("#FillQuestionDlg").dialog({
				autoOpen : false,
				width : getClientWidth()-130, 
				height : getClientHeight()-100, 
				title : ""+getLanguage("4000_35")+"",
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				buttons : [	  
					{
						text : "<spring:message code='0000_ok'/>",
						"class" : "btn btn-primary btn-minier",
						click : function() {
							var  content = (FillQuestionDlg_content_framewindow.getContent());
								if (  IsNull(content) ) {//FillQuestionDlg_content文本编辑框需要单独判断是否为空值
									OpenMsgDlg(""+getLanguage("auto_2566")+"");
									return;
							}
								
								
							if(!g_OpenFillQuestionDlgInner_vue.data.qtypeid && g_OpenFillQuestionDlgInner_vue.pageTag === "question"){
								OpenMsgDlg(""+getLanguage("auto_2788")+"");
								return;
							}
							
							if(g_OpenFillQuestionDlgInner_vue.data.tag.values.length <= 0) 
							{
							OpenMsgDlg(getLanguage('x_0688'));
							return;
							}
							
							
							var  $content =$("<div>"+content+"</div>");
							var codeMap = [];
							var answer = [];
							var errorMsg="";
							$content.find(".answerlistplugin").each(function(i,v){ 
									var $value = $(v); 
									if(IsNull( codeMap[$value.attr("code") ])){
									codeMap[$value.attr("code") ] = $value.attr("code");
								}else{
									errorMsg += codeMap[$value.attr("code")]+";";
								}
								answer.push({
									"id":$value.attr("id"),
									"type":"2",
									"answer":$value.attr("answer"),
									"no":$value.attr("no"),
									"score":$value.attr("score"),
									"answerlist":$value.attr("list") ,
									"peranswer":$value.attr("peranswer") ,
									"defaultshow":$value.attr("defaultshow") 
										,"code":$value.attr("code") 
								})
							});
							$content.find(".answerCheckBoxplugin").each(function(i,v){ 
								var $value = $(v); 
								if(IsNull( codeMap[$value.attr("code") ])){
									codeMap[$value.attr("code") ] = $value.attr("code");
								}else{
									errorMsg += codeMap[$value.attr("code")]+";";
								}
								answer.push({
									"id":$value.attr("id"),
									"type":"3",
									"answer":$value.attr("answer"),
									"no":$value.attr("no"),
									"score":$value.attr("score"),
									"answerlist":$value.attr("list") ,
									"defaultshow":$value.attr("defaultshow") 
									,"code":$value.attr("code"),
									"peranswer":$value.attr("peranswer") ,
								})
							});
							$content.find(".answerplugin").each(function(i,v){ 
								var $value = $(v); 
								if(IsNull( codeMap[$value.attr("code") ])){
									codeMap[$value.attr("code") ] = $value.attr("code");
								}else{
									errorMsg += codeMap[$value.attr("code")]+";";
								}
								answer.push({
									"id":$value.attr("id"),
									"type":"1",
									"answer":$value.attr("answer"),
									"no":$value.attr("no"),
									"score":$value.attr("score")
									,"code":$value.attr("code"),
									"defaultshow":$value.attr("defaultshow") ,
									"peranswer":$value.attr("peranswer") ,
								})
							});
							g_OpenFillQuestionDlgInner_vue.data.title =  content ;
							g_OpenFillQuestionDlgInner_vue.data.answer = answer;
							if(IsNull(answer)){
								OpenMsgDlg(""+getLanguage("auto_2567")+"");
								return;
							}
							
							if(IsNull(errorMsg)){ 
								if(!g_OpenFillQuestionDlgInner_vue.checkShowRef()){
									return;
								}
								var newParamsData = Object.assign({}, g_OpenFillQuestionDlgInner_vue.data);
								// newParamsData.refShowList = JSON.stringify(g_OpenFillQuestionDlgInner_vue.refShowList);
								newParamsData.refShowList = g_OpenFillQuestionDlgInner_vue.refShowList;
								
								
								
								FillQuestionDlgCallBack(newParamsData); 
								fillDlig.dialog("close");
								// $(this).dialog("close");
							}else{
								OpenMsgDlg(""+getLanguage("auto_2568")+":" +errorMsg );
							}
							return;
						}
					},
					{
						text : "<spring:message code='0000_cancle'/>",
						"class" : "btn btn-default btn-minier",
						click : function() {
							fillDlig.dialog("close");
							// $(this).dialog("close");
						}
					}

				],
				close : function() {
					var temp=	setInterval(function(){
						FillQuestionDlg_content_framewindow.setHtml("");	
						clearInterval(temp);
					},50);
					
				}
			});
			


			$("#FillQuestionDlg").dialog("open");
			if(IsNull(param)){
	            $(".filter_cell").val("");			
				$("#filter_state").val("0");
				g_OpenFillQuestionDlgInner_vue.pageTag = "question";
			}else{ 
				var _this=g_OpenFillQuestionDlgInner_vue;
				var tag=_this.data.tag;
				var paramTag=param.tag;
				_this.refShowList = [];
				_this.data = param;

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
				g_OpenFillQuestionDlgInner_vue.pageTag = param.pageTag || "question";
			}
			// 每次打开时，自动定位到顶部
			$("#FillQuestionDlg").scrollTop(0)
			/*  
		     PostRequest("/mainFrame/trainWeb/queryTrainTags",function(data) {
				Vue.set(g_OpenFillQuestionDlgInner_vue.data.tag, "options",  data.options);
					
			});  */
			return false;
		}
		
		var g_FillQuestionDlg_content_Edit = null;
</script>

<style>
	.fillQuestionAnswerDlgTemplate .el-select .el-input input{
		padding-top: 2px;
	    padding-bottom: 2px;
	    height: 32px;
	}
	.fillQuestionAnswerDlgTemplate .el-select .el-input__icon{
		line-height: 32px;
	}
	.fillQuestionAnswerDlgTemplate .btn-delete{
		margin-top: 12px;
    	margin-left: 20px;
	}
	.fillQuestionAnswerDlgTemplate .inputWrapCom{
		padding-bottom: 12px;
	}
	.fillQuestionAnswerDlgTemplate .btn-showref {
	    padding: 6px;
	    font-size: 14px;
	    min-width: 60px;
	}
	.fillQuestionAnswerDlgTemplate .serialNum{
		display: inline-block;
	    width: 22px;
	    height: 22px;
	    color: #fff;
	    background: rgba(66, 139, 202, 0.8);
	    text-align: center;
	    line-height: 22px;
	    border-radius: 50%;
	    font-style: oblique;
	    margin-right: 10px;
	}
	.fillQuestionAnswerDlgTemplate .deleteBgIcon{
	    display: inline-block;
	    position: relative;
	    top: 6px;
	    margin-left: 5px;
	    margin-right: 5px;
	}
	.fillQuestionAnswerDlgTemplate .errorTip{
		color: red;
	}
</style>
