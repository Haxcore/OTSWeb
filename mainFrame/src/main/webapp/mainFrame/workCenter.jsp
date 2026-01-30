<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="zh">
<head>
<%@ include file="../commonResource/jsp/head.jsp"%>
<script src="/mainFrame/commonResource/theme/assets/js/jquery.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/bootstrap.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/jquery-ui.custom.js"></script>
<script src="/mainFrame/commonResource/theme/assets/js/ace/ace.js"></script>
<script	src="/mainFrame/commonResource/theme/assets/js/ace/ace.widget-box.js"></script>
<script src="/mainFrame/commonResource//js/vueComponent/UpcomingItem.js"></script>

<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 

 </head>

<style>
	html::-webkit-scrollbar{ /*滚动条优化*/
	width:6px;
	height:10px;
	}
	html::-webkit-scrollbar-track{
	background: rgb(239, 239, 239);
	border-radius:2px;
	}
	html::-webkit-scrollbar-thumb{
	background: #dad8d8;
	border-radius:10px;
	}
	html::-webkit-scrollbar-thumb:hover{
	background: rgb(158, 158, 158);
	}
	/* 待办样式 */
	.widget-box{
		background: #fff !important;
		padding: 20px 15px !important;
		border: 0 !important;
		margin-bottom: 20px !important;
		box-shadow: 0 2px 12px 0 rgb(0 0 0 / 10%) !important;
		border-radius: 8px;
	}
	.todoList-header{
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	.todoList-title{
		padding-left: 10px;
		font-size: 18px;
		font-family: SourceHanSansCN-Bold,SourceHanSansCN;
		font-weight: bold;
	}
	.workTitle{
		border-left: 4px solid #2a54d1;
	}
	.studyTitle{
		border-left: 4px solid #34bc41;
	}
	.publicTitle{
		border-left: 4px solid #edbc10;
	}
	.examTitle{
		border-left: 4px solid #FF414F;
	}
	.toolbar-more{
		padding: 0 20px;
		border-right: 2px solid #ddd;
	}
	.num{
		font-size: 36px;
		line-height: 72px;
		font-weight: 600;
		font-family: Oswald,Oswald-Regular;
	}
	.num:hover{
		cursor: pointer;
	}
	.workNum{
		color: #2a54d1;
	}
	.studyNum{
		color: #34bc41;
	}
	.OTSTrainNum{
		color: #2a54d1;
		font-size: 28px;
	}
	.el-icon-question{
		cursor: pointer;
	}
	.el-tabs__active-bar{
		background-color: #34bc41 !important;
	}
	.el-tabs__item.is-active {
		color: #34bc41 !important;
	}
	.el-tabs__item:hover{
		color: #34bc41 !important;
	}
	.texthid{
		white-space: nowrap;
		word-break: break-all;
		text-overflow: ellipsis;
		overflow: hidden;
	}
	.title-row{
		cursor: pointer;
		display: flex;
		justify-content: space-between;
		padding:8px 10px  3px 10px;
		border-bottom: 1px solid #f6f6f6;
	}
    
	body, form, .main-container{
		height: 100%;
		width: 100%;
	}
	.main-container:before{
		background-color: #ecf0f5 !important;
	}
	.page-content{
		background: none !important;
		padding: 0 !important;
	}
	.inputWrap{	
		display: flex;
	    margin: 20px 0px;
	}
	.inputWrap .inputLabel{
		width: 60px;
	    text-align: right;
	    padding-right: 12px;
	    line-height: 32px;
	}
	.inputWrap .inputInfo input{
		height: 32px;
	    line-height: 32px;
	    padding: 0 6px;
	    width: 260px;
	}
	.inputWrap .inputError{
		line-height: 32px;
	    color: red;
	    padding-left: 12px;
	}
	.myCard{
		min-height:175px ;
	}
	.myCard:hover{
		cursor: pointer;
		background: #ecf0f594;
		margin-top: -10px;
		border-radius: 8px;
		transition: margin-top .12s ease-in-out;
		box-shadow: 0 0 6px 3px rgba(0,0,0,0.12);
	}
	#forOTSTrain,#forWork{
		height: 231px;
	}
	.el-tooltip__popper{
		max-width: 300px;
		line-height: 22px;
	}
</style>
<body class="no-skin">
	<form>

		<!-- /section:basics/navbar.layout -->
		<div class="main-container" id="pageWrap">
			<!-- /section:basics/sidebar -->
			<div class="main-content">
				<div class="main-content-inner">

					<!-- /section:basics/content.breadcrumbs -->
					<div class="page-content">
						<!-- #section:settings.box -->	
						<div class="scorll" style="width: 100%;margin-bottom: 20px;">
							<el-carousel height="270px">
								<el-carousel-item v-for="item in logoShowUrlArr" :key="item.key">
									<img  :src="item.url"  alt="" width="100%" height="100%">
								</el-carousel-item>
							</el-carousel>
						
						</div>
						<div class="row"  style="margin:0 !important">
							<div class="col-xs-12">
								<upcoming-item :config="configData" v-on:detail-func="goDetail" v-on:delete-func="deleteItem" v-on:edit-name="editName" v-on:change-mask="changeMask" v-on:query-more="queryMore" v-on:refresh-worklist="queryWorkWaitingData"
								v-on:into-course="intoCourse" v-on:into-exam="intoExam"
								></upcoming-item>
							</div>
							<!-- /.col -->
						</div>
						<!-- /.row -->
					</div>
					<!-- /.page-content -->
				</div>
			</div>
			 <div id="editUpcomingName" style="display: none">
			 	 <div class="inputWrap">
			 	 	<div class="inputLabel"><spring:message code="4000_42"/>:</div>
			 	 	<div  class="inputInfo">
			 	 		<input type="text" name="upcomingName" id="editUpcoming" v-model="editUpcomingText.name" placeholder="<spring:message code='auto_1420'/>"   @input="changeInput()" />
		 	 		</div>
			 	 	<div class="inputError"v-if="editUpcomingText.error">{{editUpcomingText.error}}</div>
			 	 </div>
			 </div>
		</div>
		<!-- /.main-container -->
		<%@ include file="../commonResource/jsp/asynhead.jsp"%>

	</form>
</body>
<script type="text/javascript">

// 查询缓存得到的移动的值
var localSort = window.localStorage.getItem("home_upcoming-sort");
var firstWorkComput = true; // 首次加载工作待办的项目
var firstCourseComput = true; //首次加载学习待办-课程待办的项目
var firstExamComput = true; //首次加载学习待办-考试待办
var firstClassComput = true; // 学习待办-班级待办
var firstQuestionaireComput = true;

// 工作待办
var forWorkConfig = {
	type: "forWork",
	name: ""+getLanguage("auto_1159")+"",
	list: {
		"dayUpcoming": {
			num: 0,
			name: ""+getLanguage("auto_1160")+"",
			id: "dayUpcoming"
		},
		"weekUpcoming": {
			num: 0,
			name: getLanguage("auto_1161")+"",
			id: "weekUpcoming"
		},
		"monthUpcoming": {
			num: 0,
			name: getLanguage("auto_1162")+"",
			id: "monthUpcoming"
		},
		"allUpcoming": {
			num: 0,
			name: ""+getLanguage("auto_1163")+"",
			id: "allUpcoming"
		}
	} 
}
// 仿真实训
var forOTSTrainConfig = {
	type: "forOTSTrain",
	name: ""+getLanguage("y_0211")+"",
	list: {
		"studyTimes": {
			num: 0,
			name: ""+getLanguage("y_0196")+"",
			tip:""+getLanguage('y_0243'),
			id: "studyTimes"
		},
		"totalUseTime": {
			num: 0,
			name: getLanguage("y_0197")+"",
			tip:""+getLanguage('y_0244'),
			id: "totalUseTime"
		},
		"totalBrowseTime": {
			num: 0,
			name: getLanguage("x_0821")+"",
			tip:""+getLanguage('y_0245'),
			id: "totalBrowseTime"
		},
		"totalTrainTime": {
			num: 0,
			name: getLanguage("x_0822")+"",
			tip:""+getLanguage('y_0246'),
			id: "totalTrainTime"
		},
		"avgScore": {
			num: 0,
			name: getLanguage("y_0198")+"",
			tip:""+getLanguage('y_0247'),
			id: "avgScore"
		},
		"avgPecent": {
			num: 0,
			name: ""+getLanguage("y_0199")+"(%)",
			tip:""+getLanguage('y_0248'),
			id: "avgPecent"
		}
	} 
}

// 学习待办
var forStudyConfig = {
	"type": "forStudy",
	"name": ""+getLanguage("auto_1164")+"",
	"list": {
		"course": {
			num:  0,
			name: ""+getLanguage("auto_1165")+"",
			id: "courseUpcoming",
			data:[]
		}, // 课程
		"examination": {
			num: 0,
			name: ""+getLanguage("auto_1166")+"",
			id: "examUpcoming",
			data:[]
		}, // 考试
		"questionnaire": {
			num: 0,
			name: ""+getLanguage("auto_1167")+"",
			id: "questionaireUpcoming"
		}, //问卷
		"trainClass": {
			num: 0,
			name: ""+getLanguage("auto_1168")+"",
			id: "classUpcoming",
			data:[]
		}, //班级
	}
}

// 我的考试
var forMyExamConfig ={
	"type": "forMyExam",
	"name": getLanguage('auto_1990'),
	"list": [],
	"more":getLanguage("auto_2010"),

}
// 我的课程
var forMyCourseConfig ={
	"type": "forMyCourse",
	"name": getLanguage('y_0096'),
	"list": [],
	"more":getLanguage("auto_2010"),
}
// 我的班级
var forMyTrainClassConfig ={
	"type": "forMyTrainClass",
	"name": getLanguage('y_0097'),
	"list": [],
	"more":getLanguage("auto_2010"),
}


// 公共课程
var forPublishCourseConfig = {
	"type": "forPublishCourse",
	"name": getLanguage("z_0406"),
	"list": {
	},
	"more":getLanguage("auto_2010"),
	"coursehour":getLanguage('z_0405'),
	"score":getLanguage('4000_31'),
	"lecture":getLanguage('auto_1659'),
	"state":getLanguage('4000_28'),
	"enter":getLanguage('z_0408'),
	"noenter":getLanguage('z_0409'),
	"click":getLanguage("z_0407"),
	'nocourse':getLanguage("z_0410"),
	"apply":getLanguage('applying'),
}

// 公共考试
var forPublishExamConfig = {
	"type": "forPublishExam",
	"name": getLanguage('y_0076'),
	"list": {
	},
	"more":getLanguage("auto_2010"),
	"coursehour":getLanguage('z_0405'),
	"score":getLanguage('4000_31'),
	"lecture":getLanguage('auto_1659'),
	"state":getLanguage('4000_28'),
	"enter":getLanguage('z_0408'),
	"noenter":getLanguage('z_0409'),
	"click":getLanguage("z_0407"),
	'noexam':getLanguage('z_0410'),
	"apply":getLanguage('applying'),
	"totalscore":getLanguage("auto_1170"),
	"passscore":getLanguage("auto_1773"),
}

var homeVue = new Vue({
	el: "#pageWrap",
	data: function() {
		return {
			UpcomingConfig: [],
			configData: [],
			allWorkUpcoming: 0,
			allStudyUpComing: 0,
			editUpcomingText: {
				name: "",
				type: "",
				error: ""
			},
			
			workArray: [],
			allUpcoming: 0,
			courseUpcoming: 0,
			courseArray: [],
			examination: 0,
			examinationArray: [],
			trainClass: 0,
			trainClassArray: [],
			questionnaire: 0,
			questionnaireArray: [],
			publishCourseArray: [],
			publishExamArray: [],

			firstWorkComput: true, // 首次加载工作待办的项目
			firstCourseComput: true, //首次加载学习待办-课程待办的项目
			firstExamComput:true, //首次加载学习待办-考试待办
			firstClassComput: true, // 学习待办-班级待办
			firstQuestionaireComput: true,
			firstPublishCourseComput: true, // 首次加载公共课项目
			firstPublishExamComput: true,// 首次加载公共考试项目
			logoShowUrlArr:[{"key":"p1","url":"/mainFrame/mainFrame/images/scorll-bg2.png"},
			{"key":"p2","url":"/mainFrame/mainFrame/images/scorll-bg2.png"},
			{"key":"p3","url":"/mainFrame/mainFrame/images/scorll-bg2.png"},],//轮播图地址

		}
	},
	created: function() {

		

		var localName = window.localStorage.getItem("home_upcoming-name");
		var localSort = window.localStorage.getItem("home_upcoming-sort");

		if(localSort || localName){
			if(localName){
				localName = JSON.parse(localName);
				for(var key in localName){
					if(key === "forStudy"){
						forStudyConfig.name = localName[key];
					}else if(key === "forWork"){
						forWorkConfig.name = localName[key];
					}else if(key === "forOTSTrain"){
						forOTSTrainConfig.name= localName[key];
					}else if(key === "forPublishCourse"){
						forPublishCourseConfig.name = localName[key];
					}else if(key === "forMyExam"){
						forMyExamConfig.name = localName[key];
					}else if(key === "forPublishExam"){
						forPublishExamConfig.name = localName[key];
					}else if(key === "forMyCourse"){
						forMyCourseConfig.name = localName[key];
					}else if(key === "forMyTrainClass"){
						forMyTrainClassConfig.name = localName[key];
					}
				}
			}
			if(localSort){
				localSort = JSON.parse(localSort);
				this.UpcomingConfig = localSort;
				this.refreshData();
			}
		}
		
		
		if( localStorage.getItem('useOneAuth') == "false"){
			this.UpcomingConfig = [["forWork"], ["forOTSTrain"]]
			this.configData = [[forWorkConfig, ],[forOTSTrainConfig]]
		}else{
			this.UpcomingConfig = [["forWork"], ["forOTSTrain"],["forStudy"],["forMyExam"],["forPublishCourse"],['forPublishExam'],['forMyTrainClass'],['forMyCourse']]
			this.configData = [[forWorkConfig, ],[forOTSTrainConfig], [forStudyConfig],[forMyExamConfig],[forPublishCourseConfig],
								[forPublishExamConfig],[forMyTrainClassConfig],[forMyCourseConfig],]
		
			this.queryStudyWatiData();
			this.queryPublishCourseData();
			this.queryPublishExamData();
			studyInter && clearInterval(studyInter);
			pbCourseInter && clearInterval(pbCourseInter);
			pbExamInter && clearInterval(pbExamInter);
			var studyInter = setInterval(this.queryStudyWatiData, 600000);//定时执行一次600000
			var pbCourseInter = setInterval(this.queryPublishCourseData, 600000);//定时执行一次600000
			var pbExamInter = setInterval(this.queryPublishExamData, 600000);//定时执行一次600000
			this.getMyCourseList()
			this.getMyExamList()
			this.getMyTrainClassList()
		}
		
		this.queryWorkWaitingData();
		this.getOTSStatic()
		
		
		workInter && clearInterval(workInter);
		var workInter = setInterval(this.queryWorkWaitingData, 600000);//定时执行一次600000

		this.getLogoDetails();
		

	},
	mounted: function() {
		var me =this;
		setTimeout(function() {
			$('.widget-container-col').sortable({
				connectWith : '.widget-container-col',
				items : '> .widget-box',
				handle : ace.vars['touch'] ? '.widget-header' : false,
				cancel : '.fullscreen',
				opacity : 0.8,
				revert : true,
				forceHelperSize : true,
				placeholder : 'widget-placeholder',
				forcePlaceholderSize : true,
				tolerance : 'pointer',
				start : function(event, ui) {
					ui.item.parent().css({
						'min-height' : ui.item.height()
					})
				},
				update : function(event, ui) {
					ui.item.parent({
						'min-height' : ''
					})
				},
				stop: function() {
					var len = $('.widget-container-col').length;
					var arr = [];
					for(var i = 0; i< len;i++){
						arr.push($('.widget-container-col').eq(i).sortable('toArray'))
					}
					window.localStorage.setItem("home_upcoming-sort", JSON.stringify(arr));
				}
			}); 
			$("#editUpcomingName").dialog({
				autoOpen : false,
				width : 600,
				title : ""+getLanguage("0000_title_edit")+"", 
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : false,
				buttons : [{
						text : "<spring:message code='0000_ok'/>",
						"class" : "btn btn-primary btn-minier",
						click : function() {	
							if(me.editUpcomingText.error){
								return;
							}
							var localName = window.localStorage.getItem("home_upcoming-name") || "{}";
							localName = JSON.parse(localName);
							localName[me.editUpcomingText.type] = me.editUpcomingText.name;
							window.localStorage.setItem("home_upcoming-name", JSON.stringify(localName)) 
							if(me.editUpcomingText.type === "forStudy"){
								forStudyConfig.name = me.editUpcomingText.name;

							}else if(me.editUpcomingText.type === "forWork"){
								forWorkConfig.name = me.editUpcomingText.name;

							}else if(me.editUpcomingText.type === "forOTSTrain"){
								forOTSTrainConfig.name = me.editUpcomingText.name;

							}else if(me.editUpcomingText.type === "forPublishCourse"){
								forPublishCourseConfig.name = me.editUpcomingText.name;

							}else if(me.editUpcomingText.type === "forMyExam"){
								forMyExamConfig.name = me.editUpcomingText.name;

							}else if(me.editUpcomingText.type === "forPublishExam"){
								forPublishExamConfig.name = me.editUpcomingText.name;
							}else if(me.editUpcomingText.type === "forMyCourse"){
								forMyCourseConfig.name = me.editUpcomingText.name;
							}else if(me.editUpcomingText.type === "forMyTrainClass"){
								forMyTrainClassConfig.name = me.editUpcomingText.name;
							}
							me.refreshData();
							$(this).dialog("close");
						}
					},
					{
						text : "<spring:message code='0000_cancle'/>",
						"class" : "btn btn-default btn-minier",
						 click : function() {
							$(this).dialog("close");
						}
					}
				],
				close : function() {
				},
				loadComplete : function(e) { 
				}	
			});
		}, 1000)
		
		
	},
	methods: {
		goDetail(item) {
			console.log('调用',item);
			const me = this;
			if(item.type === "forWork"){
				OpenWorkWaitingMsgDlg({
					id: item.id
				}, me.queryWorkWaitingData);
			}else if(item.type === "forStudy"){
				OpenStudyWaitingMsgDlg({
					id: item.id
				},me.queryStudyWatiData)
			}else if(item.type === "forOTSTrain"){
				if(item.id == 'totalUseTime'){
					let userid = sGet('UserId')
					let username = sGet('UserName')
					let isBblStation = sGet('isBblStation')
					if(isBblStation == "true"){
						parent.AddItem("otsWeb/simulationScoreQuery.jsp?userid=" + userid +"&username="+username+"&self=1", getLanguage('x_0827'), true,{code:'x_0827'});
					}else{
						parent.AddItem("otsWeb/ScoreQuery.jsp?userid=" + userid +"&username="+username+"&self=1", getLanguage('y_0227'), true,{code:'y_0227'});
					}
					
				}else if(item.id == 'totalBrowseTime'){
					window.top.openOTSTrainControl(function () {

					},{userid:sGet('UserId')})
				}else{
					let userid = sGet('UserId')
					let username = sGet('UserName')
					parent.AddItem("otsWeb/otsTrainStatistics.jsp?userid=" + userid +"&username="+username+"&self=1", getLanguage('y_0226'), true,{code:'y_0226'});
				}
				
			}
		},
		deleteItem(type) {
			var me = this;
			var config = me.UpcomingConfig;
			var newConfig = [];
			for(var i = 0; i < config.length; i++){
				var a = config[i];
				var arr = [];
				if(a.length > 0){
					for(var k = 0; k < a.length; k++){
						if(a[k] !== type){
							arr.push(a[k]);
						}
					}
				}
				newConfig.push(arr)
			}
			me.UpcomingConfig = newConfig;
			window.localStorage.setItem("home_upcoming-sort", JSON.stringify(newConfig));
			me.refreshData();
		},
		changeInput(){
			var newData = Object.assign({},this.editUpcomingText);
            this.editUpcomingText.name = this.editUpcomingText.name.replace(/\s/g, "");
			if(!this.editUpcomingText.name){
				newData.error = ""+getLanguage("auto_1421")+"";
			}else if(this.editUpcomingText.name.length>20){
				newData.error = ""+getLanguage("auto_718")+"20"+getLanguage("auto_719");
			}else{
				newData.error = "";
			}
			this.editUpcomingText = Object.assign({}, newData);
			console.error("me.editUpcomingText", this.editUpcomingText);
		},
		clearSort() {
			window.localStorage.removeItem("home_upcoming-sort");
			window.location.reload()
		},
		editName(type) {
			console.error(""+getLanguage("auto_1422")+"", type);
			let tempName = ''
			if(type === "forWork"){
				tempName = forWorkConfig.name
			}else if(type === "forOTSTrain"){
				tempName = forOTSTrainConfig.name
			}else if(type === "forStudy"){
				tempName = forStudyConfig.name
			}else if(type === 'forPublishCourse'){
				tempName = forPublishCourseConfig.name
			}else if(type === 'forPublishExam'){
				tempName = forPublishExamConfig.name
			}else if(type === 'forMyExam'){
				tempName = forMyExamConfig.name
			}else if(type === 'forMyCourse'){
				tempName = forMyCourseConfig.name
			}else if(type === 'forMyTrainClass'){
				tempName = forMyTrainClassConfig.name
			}
			var editUpcmoing = {
				type: type,
				name: tempName,
				error: "",
			}
			this.editUpcomingText = Object.assign({},editUpcmoing);
			 $("#editUpcomingName").dialog("open");
		},
		queryMore(type){
			if(type == 'forPublishCourse'){
				parent.AddItem("trainWeb/courseCenterPage.jsp",getLanguage("3000_80"),true,'','',true);
			}else if(type == 'forPublishExam'){
				parent.AddItem("trainWeb/examCenterPage.jsp",getLanguage("z_0512"),true,'','',true);
			}else if(type == 'forMyExam'){
				parent.AddItem("trainWeb/class/myExamination.jsp",getLanguage("c_0007"),true,'','',true);
			}else if(type == 'forMyCourse'){
				parent.AddItem("trainWeb/course/mycourse.jsp",getLanguage("4000_30"),true,'','',true);
			}else if(type == 'forMyTrainClass'){
				parent.AddItem("trainWeb/TrainClass/myclass.jsp",getLanguage("3000_78"),true,'','',true);
			}
		},
		changeMask(index) {
			if($('.pbc #mask_'+index).is(":visible")){
				$('.pbc #mask_'+index).hide();
			}else{
				$('.pbc #mask_'+index).show();
			} 
		},
		intoCourse(id,title){
			parent.AddItem("trainWeb/course/CourseDetail.jsp?id="+id,title,true,'','',true);
			//parent.AddItem("trainWeb/course/CourseDetail.jsp?id="+id,title, false);
						
		},
		intoExam(id,title,memid,paperId){
 			parent.AddItem("trainWeb/class/examinationDetail.jsp?parentId="+id 
							+"&memid="+memid
							+"&paperId="+paperId
							+"&rootId="+id,
							title,true,'','',true);
						
		},

		getOTSStatic(){
			let me=this;
			let param  = {
				"querycolumn": JSON.stringify(['id', 'name', 'code', 'totalTimes', 'totalUseTime', 'totalBrowseTime', 'totalTrainTime', 'avgScore' , 'avgPecent']),
				"idcolumn": "id",
				"employeeids":sGet('UserId'),
				"sidx":"name", 
				"sord":"desc", 
				"isSelf": "1",
			}
			PostRequest('/mainFrame/OtsWeb/queryOTSTrainStatics',function (res) {
				let cell = res.rows[0]?.cell
				if(res.rows.length){
					forOTSTrainConfig.list.studyTimes.num = Number(cell[3]) >= 999 ? '999+' :cell[3];
					forOTSTrainConfig.list.totalUseTime.num =  cell[4] === 0 ? "00:00:00" : formatSeconds(cell[4]);
					forOTSTrainConfig.list.totalBrowseTime.num = cell[5] === 0 ? "00:00:00" : formatSeconds(cell[5]);
					forOTSTrainConfig.list.totalTrainTime.num = cell[6] === 0 ? "00:00:00" : formatSeconds(cell[6])
					forOTSTrainConfig.list.avgScore.num = cell[7] || 0;
					forOTSTrainConfig.list.avgPecent.num = cell[8] || 0;
				}

			},param);
		},
		queryWorkWaitingData(){
			console.log('工作中心调用了');
			let me = this;
			PostRequest("/mainFrame/queryWorkWaitingDatax", function (data) {

				forWorkConfig.list.dayUpcoming.num = data["dayUpcoming"] || 0;
				forWorkConfig.list.weekUpcoming.num = data["weekUpcoming"] || 0;
				forWorkConfig.list.monthUpcoming.num = data["monthUpcoming"] || 0;
				forWorkConfig.list.allUpcoming.num = data["allUpcoming"] || 0;

				for (var i in data.data) {
					var d = data.data[i];
					if (!me.firstWorkComput) {
						if (d.isAdd) {//新加课程
							window.parent.showMessagerDim("" + getLanguage("auto_1423") + "", d.content);//提交到父页面													
						}
					}
				}
				me.allUpcoming = data["allUpcoming"];
				me.firstWorkComput = false;
				me.refreshData();
				if (data.array != null) {
					var workArray = [];
					$.each(data.array, function (i, val) {
						workArray.push(val);
					});
					me.workArray = workArray;
				}

			}, { "type": "forWork", "token": sGet("token"), "firstRequest": me.firstWorkComput, "array[]": me.workArray });
		},
		
		// 学习待办中的问卷
		queryStudyWatiData() {
			var me = this;
			var parm = {
				"page" : 1,
				"rows" : 1000
			};
			// 问卷待办

			PostRequest("/mainFrame/trainWeb/queryMyQuestionnaire", function (data) {

				var num = 0;
				for (var i in data.data) {
					var d = data.data[i];
					if (d.useful == true) {
						num++;
					}
					if (!me.firstQuestionaireComput) {
						if (d.isAdd) {////新加问卷
							window.parent.showMessagerDim("" + getLanguage("auto_1431") + "", d.content);//提交到父页面										
						}
						if (d.onlyoneDay) {
							window.parent.showMessagerDim("" + getLanguage("auto_1431") + "", "" + getLanguage("auto_1432") + "<b>"
								+ d.title + "</b>" + getLanguage("auto_1426") + "");//提交到父页面
						}
					}
				}
				me.firstQuestionaireComput = false;
				var questionaireArray = [];
				if (data.array != null) {
					$.each(data.array, function (i, val) {
						questionaireArray.push(val);
					});
				}

				forStudyConfig.list.questionnaire.num = num;
				forStudyConfig.list.questionnaire.data = questionaireArray;
				me.refreshData();

			}, {
				"page": 1,
				"rows": 1000, "token": sGet("token"),
				"type": "forStudy",
				"firstRequest": me.firstQuestionaireComput,
				"array[]": forStudyConfig.list.questionnaire.data || []
			});
		},
		// 查询课程
		queryPublishCourseData() {
		var me = this;
		PostRequest("/mainFrame/trainWeb/selectCourse", function (data) {

			me.firstPublishCourseComput = false;
			me.refreshData();
			if (data && data.rows != null) {
				var publishCourseArray = [];
				let list = data.rows.slice(0, 5)
				$.each(list, function (i, val) {
					publishCourseArray.push(val);
				});
				me.publishCourseArray = publishCourseArray;
				forPublishCourseConfig.list = publishCourseArray;

			}

		}, {
			"token": sGet("token"),
			"fromType": "forPublishCourse",
			"firstRequest": me.firstPublishCourseComput,
			"array[]": me.publishCourseArray,
			"page": 1,
			"rows": 5,
			"selecttype": "forcenter",
			"querycolumn": "['id','name','type','wf','creater','creatertime','remark','goal','filePath','fileUrl','start','end','hasin','coursehour','score','lecturer','hasapply']",
			"idcolumn": "id",
			"sidx": "creatertime",
			"sord": "desc"
		});
		
		},// 查询考试
		queryPublishExamData() {
		var me = this;

		PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectExamination", function (data) {

				me.firstPublishExamComput = false;
				me.refreshData();
				if (data && data.rows != null) {
					var publishExamArray = [];
					$.each(data.rows, function (i, val) {
						publishExamArray.push(val);
					});
					me.publishExamArray = publishExamArray;
					forPublishExamConfig.list = publishExamArray.slice(0, 5);
				}

			}, {
				"token": sGet("token"),
				"firstRequest": me.firstPublishExamComput,
				"array[]": me.publishExamArray,
				"page": 1,
				"rows": 5,
				"selecttype": "forcenter",
				"fromType": "forPublishExam",
				"querycolumn": "['id','name','type','creator','createtime','remark','filePath','fileUrl','start','end','hasin','memid','paperId','passscore','totalscore']",
				"idcolumn": "id",
				"sidx": "createtime",
				"sord": "desc"
			});
	},
	
		getMyCourseList(){
			let _this = this
			PostRequest("/mainFrame/trainWeb/Course/queryMyCourse", function(res) {
				if (res?.result == 'Failed') {
					OpenMsgDlg(res["param"]);
				}else{
					
					forMyCourseConfig.list=res.forStudy.data.slice(0,5);
					
					// 课程待办
					let todoList = res.queryStudyWorking

					for ( let i in todoList.rows) {
						let d = todoList.rows[i];

						if (!_this.firstCourseComput) {
							if (d.isAdd) {//新加课程
								window.parent.showMessagerDim(""+getLanguage("auto_1424")+"", d.content);//提交到父页面										
							}
							if (d.onlyoneDay) {
								window.parent.showMessagerDim(""+getLanguage("auto_1424")+"", ""+getLanguage("auto_1425")+"<b>"+ d.title + "</b>"+getLanguage("auto_1426")+"");//提交到父页面
							}
						}
					}

					_this.firstCourseComput = false;
					forStudyConfig.list.course.num = todoList.records;
					forStudyConfig.list.course.data = todoList.rows?.slice(0,2);

					_this.refreshData();
				}
				
			}, {
				page : 1,
				rows : 1000,
				sidx: "id",
				sord: 'asc'
			});
                       
		},
		getMyExamList(){
			let _this = this
			PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/queryMyExamination", function(res) {
				if (res?.result == 'Failed') {
					OpenMsgDlg(res["param"]);
				}else{
					forMyExamConfig.list=res.forStudy.data.slice(0,5);

					// 考试待办
					let todoList = res.queryStudyWorking

					for ( let i in todoList.rows) {
						let d = todoList.rows[i];
						
						if (!_this.firstExamComput) {
							if (d.isAdd) {//新加课程
								window.parent.showMessagerDim(""+getLanguage("auto_1427")+"", d.content);//提交到父页面										
							}
							if (d.onlyoneDay) {
								window.parent.showMessagerDim(""+getLanguage("auto_1427")+"", ""+getLanguage("auto_1428")+"<b>"
										+ d.name + "</b>"+getLanguage("auto_1426")+"");//提交到父页面
							}	
						}
					}
					_this.firstExamComput = false;
					forStudyConfig.list.examination.num = todoList.records;
					forStudyConfig.list.examination.data = todoList.rows?.slice(0,2);
					_this.refreshData();
				}
				
			}, { page : 1,rows : 1000});
                       
		},
		getMyTrainClassList(){
			let _this = this
			PostRequest("/mainFrame/trainWeb/trainClass/queryMyTrainClass", function(res) {
				if (res?.result == 'Failed') {
					OpenMsgDlg(res["param"]);
				}else{
					forMyTrainClassConfig.list=res.forStudy.data.slice(0,5);

					// 班级待办
					let todoList = res.queryStudyWorking

					for ( let i in todoList.rows) {
						let d = todoList.rows[i];

						if (!_this.firstClassComput) {
							if (d.isAdd) {////新加班级
								window.parent.showMessagerDim(""+getLanguage("auto_1429")+"",  d.content);//提交到父页面										
							}
							if (d.onlyoneDay) {
								window.parent.showMessagerDim(""+getLanguage("auto_1429")+"", ""+getLanguage("auto_1430")+"<b>"
										+ d.title + "</b>"+getLanguage("auto_1426")+"");//提交到父页面
							}
						}
					}
					_this.firstClassComput = false;
					forStudyConfig.list.trainClass.num = todoList.records;
					forStudyConfig.list.trainClass.data = todoList.rows?.slice(0,2);
					_this.refreshData();
					
				}
				
			}, { page: 1, rows: 1000, });
                       
		},
		refreshData(){
			var me = this;
			var newConfigData = [];
			for(var i = 0; i < me.UpcomingConfig.length; i++ ){
				var a = me.UpcomingConfig[i];
				var arr = [];
				for(var k =0; k < a.length; k++){
					if(a[k] === 'forWork'){
						arr.push(forWorkConfig)
					}else if(a[k] === "forOTSTrain"){
						arr.push(forOTSTrainConfig)
					}else if(a[k] === "forStudy"){
						arr.push(forStudyConfig)
					}else if(a[k] === "forPublishCourse"){
						arr.push(forPublishCourseConfig)
					}else if(a[k] === "forPublishExam"){
						arr.push(forPublishExamConfig)
					}else if(a[k] === "forMyExam"){
						arr.push(forMyExamConfig)
					}else if(a[k] === "forMyCourse"){
						arr.push(forMyCourseConfig)
					}else if(a[k] === "forMyTrainClass"){
						arr.push(forMyTrainClassConfig)
					}
				}
				me.$set(me.configData, i, arr)
			}
			// 代表是否初始化完成
			var flag = !me.firstWorkComput && !me.firstCourseComput && !me.firstExamComput && !me.firstClassComput && !me.firstQuestionaireComput; 
			var num = forWorkConfig.list.allUpcoming.num 
					+ forStudyConfig.list.course.num 
					+ forStudyConfig.list.examination.num 
					+ forStudyConfig.list.questionnaire.num 
					+ forStudyConfig.list.trainClass.num; 
			window.parent.footerTools.notifyWorkUpcoming(num, flag); 
		},
		getLogoDetails () {
			var me=this;
			PostRequest('/mainFrame/CommonResource/selSystemSetting',
			function (data) {
		
				var logoShowUrlArrTemp=me.logoShowUrlArr;
				var arr = ["1", "2", "3"];
				 
				$.each(arr, (i, v) => {
					if (!IsNull(data["fileUrl" + v])) {
						logoShowUrlArrTemp[i].url = data["fileUrl" + v];
					}
				});
				me.$set(me.logoShowUrlArr, logoShowUrlArrTemp);
			});
		}
		
	}
})


function reloadjqgrid() {
	$('#grid-table').jqGrid("clearGridData");
	$("#grid-table").jqGrid('setGridParam', {
		datatype : 'json'
	}).trigger('reloadGrid');
}
function reloadstudyjqgrid() {
	$('#grid-study-table').jqGrid("clearGridData");
	$("#grid-study-table").jqGrid('setGridParam', {
		datatype : 'json'
	}).trigger('reloadGrid');
}
</script>

</html>
