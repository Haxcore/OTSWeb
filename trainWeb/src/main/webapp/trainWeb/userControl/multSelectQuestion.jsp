<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<script type="text/javascript" language="javascript">	 
	InitmultSelectquestion();
</script>

<div id="multSingleQuestionDlg" style="display: none">
	<div id="multSingleQuestionCompent">
		<multselectquestion :data=data :pagetag=pageTag> </multselectquestion>
	</div>
</div>

<script type="text/javascript" language="javascript">
	var multSingleQuestionDlgCallBack = null;
	var g_multSingleQuestionDlg = false;
	var	 g_OpenmultSingleQuestionDlgInner_vue= null;	

	var SelectQuestionDlg_content_framewindow = null;
	var g_initSelectQuestionDlgcontentInterval = null;
	var g_OpenMulSelectQuestionDlgInner_param = null;
	function initMulSelectQuestionDlgcontent(){
		
		if(!( !IsNull(mulselectquestionexam?.contentWindow ) ||  !IsNull(mulselectquestionexam?.window ))){
			return;
		}
		SelectQuestionDlg_content_framewindow = mulselectquestionexam?.contentWindow != null ? mulselectquestionexam?.contentWindow : mulselectquestionexam?.window;
		if(IsNull(SelectQuestionDlg_content_framewindow.init)  ){
			return;
		}
		SelectQuestionDlg_content_framewindow.init(getClientHeight()-500);

		SelectQuestionDlg_content_framewindow.setHtml(g_OpenSelectQuestionDlgInner_param.title);

		clearInterval(g_OpenMulSelectQuestionDlgInner_param);	
	}

	function OpenmultSingleQuestionDlgInner(callBack, param) {
		multSingleQuestionDlgCallBack = callBack;

		g_OpenMulSelectQuestionDlgInner_param = setInterval(initMulSelectQuestionDlgcontent,50);

		g_OpenSelectQuestionDlgInner_param=param;
		if (!g_multSingleQuestionDlg) {
			g_OpenmultSingleQuestionDlgInner_vue = new Vue({
				el : '#multSingleQuestionCompent',
				data(){  
					return	{
						"data": {  
							tag:{}
						},
						"pageTag": "question"
					};
				},
				mounted: function () {
					var obj=this;
					PostRequest("/mainFrame/trainWeb/queryTrainTags",
						function(data) {
							if(IsNull(obj.data.tag.options)){
								obj.$set(obj.data,'tag',data);
							}
					});
				}
			});	
			g_multSingleQuestionDlg = true;	 
			
	}
		var multiDlg = $("#multSingleQuestionDlg").dialog({
			autoOpen : false,
			width : 900,
			title : ""+getLanguage("4000_23")+"",
			height:getClientHeight()-125,
			modal : true,
			appendTo : "form",
			draggable : true,
			resizeable : true,
			//show: 'fade',
			////hide: 'fade',
			buttons : [
				{
					text : ''+getLanguage('0000_ok'),
					"class" : "btn btn-primary btn-minier",
					click : function() {
						
						var content=mulselectquestionexam?.contentWindow.getContent();
						if(!content){
							OpenMsgDlg(""+getLanguage("auto_2566")+"");
							return;
						}
						g_OpenmultSingleQuestionDlgInner_vue.data.title=content;
						//非调查类型的题目
						if( IsNull(g_OpenmultSingleQuestionDlgInner_vue.data["fortype"]) || g_OpenmultSingleQuestionDlgInner_vue.data["fortype"] !="forQuestionnaire"){
							if(IsNull(g_OpenmultSingleQuestionDlgInner_vue.data["score"])){
								OpenMsgDlg(""+getLanguage("auto_1000")+"");
								return;
							}else{
								if(!checkFloat(g_OpenmultSingleQuestionDlgInner_vue.data["score"])){
									OpenMsgDlg(""+getLanguage("auto_1001")+"");
									return;
								}
								if(g_OpenmultSingleQuestionDlgInner_vue.data["score"] <= 0){
									OpenMsgDlg(""+getLanguage("y_0021")+"");
									return;
								}
							}				
						}
						if(param.fortype!=='forPanoType' && !g_OpenmultSingleQuestionDlgInner_vue.data.qtypeid && g_OpenmultSingleQuestionDlgInner_vue.pageTag === "question"){
							OpenMsgDlg(""+getLanguage("auto_2788")+"");
							return;
						}
						//判断选项内容是否为空
						var itemArray=g_OpenmultSingleQuestionDlgInner_vue.data.items;
						var error="";
						$.each(itemArray, function(i,v){
							if(IsNull(v.title)){
								error +=""+getLanguage("4000_20")+" "+v.no+""+getLanguage("auto_1880")+";";
							}			 
						});
						if(!IsNull(error)){
							OpenMsgDlg(error);
							return;
						}
						
						if(g_OpenmultSingleQuestionDlgInner_vue.data.answertype=="0") { 
							if(g_OpenmultSingleQuestionDlgInner_vue.data.needpicked=="1"){

								if(g_OpenSelectQuestionDlgInner_param.fortype !== 'forQuestionnaire'){
									var bret = (g_OpenmultSingleQuestionDlgInner_vue.data.pickedAnswers.length == 0); 
									if( bret || IsNull(g_OpenmultSingleQuestionDlgInner_vue.data.pickedAnswers)){
										OpenMsgDlg(""+getLanguage("auto_2577")+"");
										return;
									}
								}
								
								if (g_OpenmultSingleQuestionDlgInner_vue.data.strategy === '1') {

									if (IsNull(g_OpenmultSingleQuestionDlgInner_vue.data.strategyScore) || g_OpenmultSingleQuestionDlgInner_vue.data.strategyScore <= 0) {
										OpenMsgDlg(getLanguage('x_0699'));
										return;
									}
									if (g_OpenmultSingleQuestionDlgInner_vue.data.score < g_OpenmultSingleQuestionDlgInner_vue.data.strategyScore * g_OpenmultSingleQuestionDlgInner_vue.data.pickedAnswers.length) {
										OpenMsgDlg(getLanguage('x_0452'));
										return;
									}
								}
							}
						}else{
							if(IsNull(g_OpenmultSingleQuestionDlgInner_vue.data.complexAnswer))
							{
							OpenMsgDlg(""+getLanguage("auto_2575")+"");
							return;
							}
						if(!isJSON(g_OpenmultSingleQuestionDlgInner_vue.data.complexAnswer))
							{
							OpenMsgDlg(""+getLanguage("auto_2574")+"");
							return;
							}
					}
						
						if(param.fortype!=='forPanoType' && g_OpenmultSingleQuestionDlgInner_vue.data.tag.values.length <= 0) 
						{
						OpenMsgDlg(getLanguage('x_0688'));
						return;
						}
						
					if(g_OpenmultSingleQuestionDlgInner_vue.data.strategy==="1"){
						if(g_OpenmultSingleQuestionDlgInner_vue.data.score<g_OpenmultSingleQuestionDlgInner_vue.data.strategyScore*g_OpenmultSingleQuestionDlgInner_vue.data.pickedAnswers.length){
							OpenMsgDlg(getLanguage('x_0452'));
							return;
						}else if(IsNull(g_OpenmultSingleQuestionDlgInner_vue.data.strategyScore)||g_OpenmultSingleQuestionDlgInner_vue.data.strategyScore <=0){
							OpenMsgDlg(getLanguage('x_0699'));
							return;
						}
					}
					multSingleQuestionDlgCallBack(g_OpenmultSingleQuestionDlgInner_vue.data);

					// multiDlg.dialog('destroy').remove();
					multiDlg.dialog("close");
				}
			}, {
				text :''+getLanguage('0000_cancle'),
				"class" : "btn btn-default btn-minier",
				click : function() {
					// multiDlg.dialog('destroy').remove();

					multiDlg.dialog("close");
					// $(this).dialog("close");
				}
			}

		],
		close : function() {
			// multiDlg.dialog('destroy').remove();
		}
	});

		multiDlg.dialog("open");
		// $("#multSingleQuestionDlg").dialog("open");

			if(IsNull(param)){
				//无效代码
				g_OpenmultSingleQuestionDlgInner_vue.data={'title':'', 
		 				'pickAnswers':[],
		 				"items":[
		 					{"no":"A","title":"","id":guidGenerator()},
		 					{"no":"B","title":"","id":guidGenerator()}
		 					,
		 					{"no":"C","title":"","id":guidGenerator()}
		 					,
		 					{"no":"D","title":"","id":guidGenerator()}
		 					],
		 					"minitems":"1",
		 					"maxitems":"4"
		 		};
				g_OpenmultSingleQuestionDlgInner_vue.pageTag = "question";
			}else{
				
					var _this=g_OpenmultSingleQuestionDlgInner_vue;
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
					_this.pageTag = param.pageTag || "question"
			}
	 		
			if( IsNull(_this.data.complexAnswer)){
				 _this.$set( _this.data,'complexAnswer',"");
			}
			if( IsNull(_this.data.answertype)){
				 _this.$set( _this.data,'answertype',"0");
			}
			
			PostRequest("/mainFrame/trainWeb/queryTrainTags",
					function(data) {
					g_OpenmultSingleQuestionDlgInner_vue.data.tag.options=data.options;

					});
			
			return false;
		}
	</script>
