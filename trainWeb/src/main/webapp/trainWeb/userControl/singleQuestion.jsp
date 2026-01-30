<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<script type="text/javascript" language="javascript">
	 
	InitSelectquestion();
	
	</script>

<div id="SingleQuestionDlg" style="display: none">

	<div id="SingleQuestionCompent">
		<selectquestion :data=data :pagetag=pageTag> </selectquestion>
	</div>
</div>
<script type="text/javascript" language="javascript">
		var SingleQuestionDlgCallBack = null;

		var g_SingleQuestionDlg = false;

		var	 g_OpenSingleQuestionDlgInner_vue= null;

		var g_OpenSingleQuestionDlgInner_param = null;
		
		var SelectQuestionDlg_content_framewindow = null;

		var g_initSelectQuestionDlgcontentInterval = null;

 
		function initSelectQuestionDlgcontent(){

			if( !( !IsNull(selectquestionexam?.contentWindow ) ||  !IsNull(selectquestionexam?.window ))){
				return;
			}
			SelectQuestionDlg_content_framewindow = selectquestionexam?.contentWindow != null ? selectquestionexam?.contentWindow : selectquestionexam?.window;
			if(IsNull(SelectQuestionDlg_content_framewindow.init)  ){
				return;
			}
			SelectQuestionDlg_content_framewindow.init(getClientHeight()-500);

			SelectQuestionDlg_content_framewindow.setHtml(g_OpenSingleQuestionDlgInner_param.title);
			clearInterval(g_initSelectQuestionDlgcontentInterval);	
		}

		function OpenSingleQuestionDlgInner(callBack, param) {
			console.error("打开单选题:", param, )

			g_OpenSingleQuestionDlgInner_param = param;
			SingleQuestionDlgCallBack = callBack;

			g_initSelectQuestionDlgcontentInterval = setInterval(initSelectQuestionDlgcontent,50);

			if (!g_SingleQuestionDlg) {
				g_OpenSingleQuestionDlgInner_vue = new Vue({
					el : '#SingleQuestionCompent',
					data: function(){  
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
					},
				});
				
				g_SingleQuestionDlg = true;
				
			}
			var singleDlg = $("#SingleQuestionDlg").dialog({

				autoOpen : false,
				width : 900,
				title : ""+getLanguage("4000_22")+"",
				height:getClientHeight()-125,
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				//show: 'fade',
				////hide: 'fade',
				buttons : [

				{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						
						debugger
						var content=selectquestionexam?.contentWindow.getContent();
						if(!content){
							OpenMsgDlg(""+getLanguage("auto_2566")+"");
							return;
						}
						g_OpenSingleQuestionDlgInner_vue.data.title=content;

						if(param.fortype!=='forPanoType' && !g_OpenSingleQuestionDlgInner_vue.data.qtypeid && g_OpenSingleQuestionDlgInner_vue.pageTag === "question"){
							OpenMsgDlg(""+getLanguage("auto_2788")+"");
							return;
						}
						if( IsNull(g_OpenSingleQuestionDlgInner_vue.data["fortype"]) || g_OpenSingleQuestionDlgInner_vue.data["fortype"] !="forQuestionnaire")//非调查类型的题目
						{
							if(IsNull(g_OpenSingleQuestionDlgInner_vue.data["score"])){
								OpenMsgDlg(""+getLanguage("auto_1000")+"");
								return;
							}else{
								if(!checkFloat(g_OpenSingleQuestionDlgInner_vue.data["score"])){
									OpenMsgDlg(""+getLanguage("auto_1001")+"");
									return;
								}
								if(g_OpenSingleQuestionDlgInner_vue.data["score"] <= 0){
									OpenMsgDlg(""+getLanguage("y_0021")+"");
									return;
								}
							}
						
						}
						
						//判断选项内容是否为空
						var itemArray=g_OpenSingleQuestionDlgInner_vue.data.items;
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
							
					
						
						
							g_OpenSingleQuestionDlgInner_vue.data["type"] = "selectquestionexam";
							
							if(g_OpenSingleQuestionDlgInner_vue.data.answertype == "0"){ 
								if(!IsNull(g_OpenSingleQuestionDlgInner_param)&&!IsNull(g_OpenSingleQuestionDlgInner_param["needpicked"])){
									
									if(g_OpenSingleQuestionDlgInner_vue.data.picked?.length == 0){
										OpenMsgDlg(""+getLanguage("auto_2577")+"");
										return;
									}
								}
							} else {
								if(IsNull(g_OpenSingleQuestionDlgInner_vue.data.complexAnswer)){
									OpenMsgDlg(""+getLanguage("auto_2575")+"");
									return;
								}
								
								if(!isJSON(g_OpenSingleQuestionDlgInner_vue.data.complexAnswer)){
									OpenMsgDlg(""+getLanguage("auto_2574")+"");
									return;
								}
							}
							
							if(param.fortype!=='forPanoType' && g_OpenSingleQuestionDlgInner_vue.data.tag.values.length <= 0){
								OpenMsgDlg(getLanguage('x_0688'));
								return;
							}
							
							
						SingleQuestionDlgCallBack(g_OpenSingleQuestionDlgInner_vue.data);
						// singleDlg.dialog('destroy').remove();
						singleDlg.dialog("close");
					}
				}, {
					text : "<spring:message code='0000_cancle'/>",
					"class" : "btn btn-default btn-minier",
					click : function() {
						// singleDlg.dialog('destroy').remove();
						singleDlg.dialog("close");
					}
				}

				],
				close : function() {
					
				}
				});
			
			singleDlg.dialog("open");
			// $("#SingleQuestionDlg").dialog("open");
			 
			if(IsNull(param)){
		 		 
				g_OpenSingleQuestionDlgInner_vue.data={'title':'', 'difficult':"0",
						"tag":{
							options: [],
					        values: []
					     }, 
					     "complexAnswer":"",
					     "answertype":"0",
		 				"items":[
		 					{"no":"A","title":"","id":guidGenerator()},
		 					{"no":"B","title":"","id":guidGenerator()}
		 					,
		 					{"no":"C","title":"","id":guidGenerator()}
		 					,
		 					{"no":"D","title":"","id":guidGenerator()}
					  ]
		 		};
				g_OpenSingleQuestionDlgInner_vue.pageTag = "question";
			}else{
				
				var _this=g_OpenSingleQuestionDlgInner_vue;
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
				if( IsNull(_this.data.complexAnswer)){
					 _this.$set( _this.data,'complexAnswer',"");
				}
				if( IsNull(_this.data.answertype)){
					 _this.$set( _this.data,'answertype',"0");
				}
				if( IsNull(_this.data.difficult)){
					 _this.$set( _this.data,'difficult',"0");
				}
				_this.pageTag = param.pageTag || "question";	
				
			}
			PostRequest("/mainFrame/trainWeb/queryTrainTags",
					function(data) {
					g_OpenSingleQuestionDlgInner_vue.data.tag.options=data.options;

					});
			
			return false;
		}
	</script>
