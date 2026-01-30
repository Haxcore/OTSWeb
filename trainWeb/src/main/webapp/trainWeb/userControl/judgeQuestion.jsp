<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
	<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
	<script type="text/javascript"   src="/mainFrame/commonResource/js/kindeditor/kindeditor-all.js"  ></script>
	<script type="text/javascript" 	charset="utf-8" src="/mainFrame/commonResource/js/kindeditor/lang/zh-CN.js"></script>
	<script type="text/javascript"   src="/mainFrame/commonResource/js/vueComponent/InputWrap.js"  ></script>
	<%@ include file="./selectTags.jsp" %>
	<div id="judgeQuestionDlg" style="display: none">
		<!-- div继承上方display：none 导致iframe onload事件无效 -->
		<div id="judgeQuestionCompent" >
			<template >
				<input-wrap label="<spring:message code='auto_964'/>:" :required= "false">
					<template  v-slot:input-info >
						<input type="text"  class="col-md-12 filter_cell" v-model='data.questiondesc'/>
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='auto_2539'/>:" required>
					<template v-slot:input-info >
						<div lass="form-group" style="height: 460px">
							<iframe frameborder="0" id="JudgeQuestionDlg_content" style="height:100% ;margin:0px;padding:0px" src="/mainFrame/commonResource/jsp/poorEdit.jsp" width="100%"></iframe>
						</div>
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='auto_1852'/>:" :required= "true"  v-if="data.fortype != 'forQuestionnaire'">
					<template  v-slot:input-info >
						<select id="filter_diff" class="form-control filter_cell" v-model="data.difficult">
							<option value="0"><spring:message code="4000_easy"/></option>
							<option value="1"><spring:message code="4000_general"/></option>
							<option value="2"><spring:message code="4000_difficult"/></option>
						</select>
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='auto_992'/>:" :required= "true" v-if="data.fortype != 'forQuestionnaire'">
					<template  v-slot:input-info >
						<input type="text" class="col-md-12 filter_cell" v-model='data.score'/>
					</template>
				</input-wrap>
				<div class="diF">
					<input-wrap label="<spring:message code='auto_1667'/>:" :required= "true"  v-if="pageTag === 'question' && data.fortype !== 'forPanoType'" >
						<template  v-slot:input-info >
							<input type="text" v-on:click='selectquestiontype' placeholder="<spring:message code='0000_clickselect'/>"  readonly="readonly"  class="col-md-12  filter_cell"   v-model='data.qtype' style="min-width: 300px"></input>
							<input type="hidden"   class="col-md-12 filter_cell" v-model='data.qtypeid'></input>
						</template>
					</input-wrap>
					<input-wrap label="<spring:message code='1000_TrainTag'/>:" :required= "true"  v-if="data.fortype !== 'forPanoType'" >

						<template  v-slot:input-info >
							<input type="text" id="judgeQuestion_TagsName" v-on:click='selectTag' placeholder="<spring:message code='0000_clickselect'/>"  readonly="readonly"  class="col-md-12  filter_cell"   v-model='data.tag.labels' style="min-width: 300px"></input>
							<input type="hidden"  id="judgeQuestion_Tagsid" class="col-md-12 filter_cell" v-model='data.tag.values'></input>
							<!-- <tags :data="data.tag" v-model="data.tag"></tags> -->
						</template>


<!-- 
						<template  v-slot:input-info >
							<input type="text" id="judgeQuestion_TagsName" v-on:click='selectTag' placeholder="<spring:message code='0000_clickselect'/>"  readonly="readonly"  class="col-md-12  filter_cell"   v-model='data.tag.labels' style="min-width: 300px"></input>
							<input type="hidden"  id="judgeQuestion_Tagsid" class="col-md-12 filter_cell" v-model='data.tag.values'></input> -->
							<!-- <tags :data="data.tag" v-model="data.tag"></tags> -->
						<!-- </template> -->
					</input-wrap>
				</div>
				<input-wrap label="<spring:message code='auto_1827'/>:" v-if="data.fortype!='forQuestionnaire' && data.fortype !=='forPanoType' ">
					<template  v-slot:input-info >
						<input  type="text" style="width:400px" v-model='data.perAnswer'  class="TextBoxStyle"/> 
						<div class="inputTips"><spring:message code="auto_985"/>+"." +<spring:message code="auto_986"/>,<spring:message code="auto_988"/>;<spring:message code="auto_989"/></div>
					</template>
				</input-wrap>
				<div class="diF" v-if="data.fortype!='forQuestionnaire'">
					<input-wrap label="<spring:message code='auto_1187'/> :" :required= "true">
						<template  v-slot:input-info >
								<select v-model="data.answertype"  style="min-width: 300px"  :disabled="data.fortype==='forPanoType'">
									<option value="0"><spring:message code="4000_answer_simple_type"/></option>
									<option value="1"><spring:message code="4000_answer_complex_type"/></option>
								</select>
						</template>
					</input-wrap>
					<input-wrap label="<spring:message code='auto_1837'/> :" :required= "true" v-if="data.answertype=='0'">
						<template  v-slot:input-info >
							<el-select v-model="data.isright" collapse-tags  placeholder="<spring:message code='auto_626'/>">
								<el-option label="<spring:message code='auto_1692'/>" value="1"></el-option>
								<el-option label="<spring:message code='auto_1693'/>" value="0"></el-option>
							</el-select>
						</template>
					</input-wrap>
				</div>
				<input-wrap label="<spring:message code='auto_1837'/> :" :required= "true" v-if="data.answertype=='1' && data.fortype!='forQuestionnaire'">
					<template  v-slot:input-info >
							<div class="diF"> 
								<textarea 
								type="text"
								height="50px" 
								v-model='data.complexAnswer'
								class="TextBoxStyle"> 
							</textarea>
							<div>
								<button type="button" class="btn btn-primary btn-sm" v-on:click='setcomplexAnswer' style="margin-left: 12px;margin-top: 12px;"> <spring:message code="auto_990"/></button>
							</div>	
						</div>
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='4000_44'/>:">
					<template v-slot:input-info>
						<input type="text" class="col-md-12 filter_cell" v-model='data.topic' />
					</template>
				</input-wrap>
				<input-wrap label="<spring:message code='auto_1391'/>:"   v-if="data.fortype != 'forQuestionnaire'" >
					<template  v-slot:input-info >
						<textarea type="text" id="filter_analyze" class="col-md-12 filter_cell" v-model='data.analyze'/>
					</template>
				</input-wrap>		
			</template>
		</div>
	</div>
			<script type="text/javascript" language="javascript">

				var g_SelectionBookmark = null;
				var judgeQuestionDlgCallBack = null;
				var g_judgeQuestionDlg = false;
				var g_OpenjudgeQuestionDlgInner_vue = null;
				var g_OpenjudgeQuestionDlgInner_editor = null;

				var JudgeQuestionDlg_content_framewindow = null;
				var g_initJudgeQuestionDlgcontentInterval = null;
				var g_OpenJudgeQuestionDlgInner_param = null;
				function initJudgeQuestionDlgcontent(){
					if(!( !IsNull(JudgeQuestionDlg_content.contentWindow ) ||  !IsNull(JudgeQuestionDlg_content.window ))){
						return;
					}
					JudgeQuestionDlg_content_framewindow = JudgeQuestionDlg_content.contentWindow != null ? JudgeQuestionDlg_content.contentWindow : JudgeQuestionDlg_content.window;
					if(IsNull(JudgeQuestionDlg_content_framewindow.init)  ){
						return;
					}
					JudgeQuestionDlg_content_framewindow.init(getClientHeight()-500);

					JudgeQuestionDlg_content_framewindow.setHtml(g_OpenJudgeQuestionDlgInner_param.title?g_OpenJudgeQuestionDlgInner_param.title:"");

					clearInterval(g_initJudgeQuestionDlgcontentInterval);	
				}

				function OpenjudgeQuestionDlgInner(callBack, param) {

					judgeQuestionDlgCallBack = callBack;
					g_OpenJudgeQuestionDlgInner_param = param;
					g_initJudgeQuestionDlgcontentInterval = setInterval(initJudgeQuestionDlgcontent,50);

					if (!g_judgeQuestionDlg) {

						g_OpenjudgeQuestionDlgInner_vue = new Vue({
							el: '#judgeQuestionCompent',
							data() {
								return {
									data: {
										content: "",
										answer: [],
										difficult: 0,
										isright: "1",
										tag: {
											values:[],
											labels:[]
										}
									},
									pageTag: "question"
								}
							},

							methods: {
								selectTag: function (e){
									let _this = this
									const ids = $("#judgeQuestion_Tagsid").val().split(",")
									const names = $("#judgeQuestion_TagsName").val().split(",")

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
					
								selectquestiontype: function (e) {
									var typeid = "";
									if(this.data.fortype =='forlevel'){
										typeid = 'levelBankTree';
									}else if (this.data.fortype != 'forQuestionnaire') {
										typeid = 800;
									} else {
										typeid = 801;
									}

									var that = this;
									OpenselectCommonTree(function (data) {

										Vue.set(that.data, "qtypeid", data["id"]);
										Vue.set(that.data, "qtype", data["name"]);


									}, {
										"url": "/mainFrame/trainWeb/queryTypeTree",
										"rootid": typeid
									});

								},
								setcomplexAnswer: function (e) {
									var that = this;
									if (this.data.complexAnswer != "") {
										if (!isJSON(this.data.complexAnswer)) {
											if (confirm("" + getLanguage("auto_1004") + "")) {
												this.data.complexAnswer = "";
											}
											else {
												return;
											}
										}
									}
									let param = {
										complexAnswer:this.data.complexAnswer,
										questiontype:'judgequestionexam'
									}
									openrefAnswer(
										function (data) {
											var bOk = true;
											if (!data) {
												that.data.complexAnswer = "";
												return true;
											}
											$.each(data, function (i, v) {
												if (!(v["value"] == "1" || v["value"] == "0")) {
													OpenMsgDlg("" + getLanguage("auto_1451") + "" + (i + 1) + "" + getLanguage("auto_2569") + " " + getLanguage("auto_2570") + " 1 " + getLanguage("auto_2571") + "0  1" + getLanguage("auto_2572") + " 0" + getLanguage("auto_2573") + "");
													bOk = false;
													return false;
												}
											});
											if (bOk) {
												that.data.complexAnswer = JSON.stringify(data);
											}
											return bOk;

										}, param);

								}

							},
							mounted: function () {
								var obj = this;
								//iframe加载完毕后调用
								PostRequest("/mainFrame/trainWeb/queryTrainTags",
									function (data) {
										if (IsNull(obj.data.tag.options)
										) {
											obj.$set(obj.data, 'tag', data);
										}
									});
							}
						});

						g_judgeQuestionDlg = true;

						
					}
					var judgeDlg= $("#judgeQuestionDlg").dialog({

						autoOpen: false,
						width: 900,
						height: getClientHeight()-125,
						title: "" + getLanguage("4000_judgeQuetion") + "",

						modal: true,
						appendTo: "form",
						draggable: true,
						resizeable: true,
						//show: 'fade',
						////hide: 'fade',
						buttons: [

							{
								text: "<spring:message code='0000_ok'/>",
								"class": "btn btn-primary btn-minier",
								click: function () {

									if (!$(".filter_cell").valid()) {
										return;
									}
									var content = JudgeQuestionDlg_content.contentWindow.getContent();
									if (!content) {
										OpenMsgDlg("" + getLanguage("auto_2566") + "");
										return;
									}
									g_OpenjudgeQuestionDlgInner_vue.data.title = content;

									const {answertype,complexAnswer,isright,tag,qtypeid,score} = g_OpenjudgeQuestionDlgInner_vue.data

									if (answertype == "1") {
										if (!isJSON(complexAnswer)) {
											OpenMsgDlg("" + getLanguage("auto_2574") + "");
											return;
										}
									} else {
										if (IsNull(isright)) {
											OpenMsgDlg("" + getLanguage("auto_2575") + "");
											return;
										}

									}
									if ( param.fortype != 'forQuestionnaire') {
										if(IsNull(score)){
											OpenMsgDlg(""+getLanguage('auto_1000'));
											return;
										}else{
											if(!checkFloat(score)){
												OpenMsgDlg(""+getLanguage("auto_1001")+"");
												return;
											}
											if(score <= 0){
												OpenMsgDlg(""+getLanguage("y_0021")+"");
												return;
											}
										}
										
									}
									

									if (param.fortype!=='forPanoType' && !qtypeid && g_OpenjudgeQuestionDlgInner_vue.pageTag === "question") {
										OpenMsgDlg("" + getLanguage("auto_2788") + "");
										return;
									}

									if (param.fortype!=='forPanoType' && tag.values.length <= 0) {
										OpenMsgDlg(getLanguage('x_0688'));
										return;
									}


									judgeQuestionDlgCallBack(g_OpenjudgeQuestionDlgInner_vue.data);

									judgeDlg.dialog("close");
									// $(this).dialog("close");
									//alert(JSON.stringify(answer));
									//alert($content.html());
									return;


								}
							},
							{
								text: "<spring:message code='0000_cancle'/>",
								"class": "btn btn-default btn-minier",
								click: function () {
									judgeDlg.dialog("close");
									// $(this).dialog("close");
								}
							}

						],
						close: function () {

						}
						});


					if (IsNull(param)) {
						
						$(".filter_cell").val("");
						$("#filter_state").val("0");
						$("#filter_control").val("1");

						g_OpenjudgeQuestionDlgInner_vue.data = {
							"isright": "1",
							"difficult": "0",
							"complexAnswer": "",
							"answertype": "0",
						}
						g_OpenjudgeQuestionDlgInner_vue.pageTag = "question";
					} else {
						var _this = g_OpenjudgeQuestionDlgInner_vue;
						var tag = _this.data.tag;
						var paramTag = param.tag;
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
						if (!IsNull(tag) && IsNull(paramTag)) {
							tag.values = [];
							tag.labels=[];
							_this.$set(_this.data, 'tag', tag);
						}


						if (IsNull(_this.data.complexAnswer)) {
							_this.$set(_this.data, 'complexAnswer', "");
						}
						if (IsNull(_this.data.answertype)) {
							_this.$set(_this.data, 'answertype', "0");
						}
						g_OpenjudgeQuestionDlgInner_vue.pageTag = param.pageTag || "question";
					}
					PostRequest("/mainFrame/trainWeb/queryTrainTags",
						function (data) {
							g_OpenjudgeQuestionDlgInner_vue.data.tag.options = data.options;

						});
					// judgeDlg.dialog("open");
					$("#judgeQuestionDlg").dialog("open");

					return false;
				}
			</script>