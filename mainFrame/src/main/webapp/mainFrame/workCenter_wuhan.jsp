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
	body{
		background: #ecf0f5 !important;
	}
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
		font-size: 40px;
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
		padding:16px 10px  3px 10px;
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
	.el-select{
		min-width: 100px !important;
		max-width: 400px !important;
	}
	
	input[readonly]{
		background: 0 !important;
	}
	.worknav,.otstrainnav{
		background: #fff;
		border-radius:10px ;
		box-shadow: 2px 2px 10px rgba(0,0,0,0.09);
		overflow: hidden;
	}
	.nav_header{
		height: 40px;
		display: flex;
		justify-content: space-between;
		align-items: center;
		background: #e2e2e2;
		padding: 10px 20px 10px 30px;
		border-top-left-radius: 10px;
    	border-top-right-radius: 10px;
	}
	.flex_nav{
		display: flex;
		align-items: center;
		color: #919191;
		
	}
	.header_title{
		font-size: 22px;
		font-weight: bolder;
		padding-right: 10px;
	}
	.work_body{
		padding: 30px;
		display: grid;
		grid-template-columns: repeat(auto-fill, minmax(186px, 1fr));
		grid-gap: 25px;
		height: calc(100% - 40px);
		overflow: auto;
	}
	.work_body::-webkit-scrollbar,.otsTrainStatics_body::-webkit-scrollbar {
		width: 6px;
		height: 6px;
		background-color: #d6d5d5;
	}

	#nodeWrap{
		position: fixed;
		border: 1px solid #d6d5d5;
		padding: 10px;
		border-radius: 8px;
		background: rgba(255, 255, 255, 0.71);
	}
	.nodeModal_header{
		padding-bottom: 7px;
		border-bottom: 1px solid #d6d5d5;
	}
	li:hover{
		color: #2a54d1;
	}
	.node_code{
		text-align: center;
		color: #fff;
		/* font-size: 22px; */
		margin-top: 5px;
		font-family: '微软雅黑';
		padding: 0 8px;
		font-weight: 500;
		position: relative;
	}
	.node_name{
		font-size: 19px;
		color: #fff;
		margin-top: 15px;
		text-align: left;
		font-weight: 600;
		height: 55px;
		font-family: '微软雅黑';
	}
	.node_remark{
		text-align: left;
		color: #fff;
		font-size: 13px;
		font-family: '微软雅黑';
		margin-top: 18px;
	}
	.node_remark span{
		overflow: hidden; 
		display: -webkit-box;
		-webkit-line-clamp: 3;
		-webkit-box-orient: vertical; 
		text-overflow: ellipsis;
	}
	.lineone{
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
		word-break: break-all;
		text-overflow: ellipsis;
	}
	.detail_nav{
		height: 186px;
		width: 186px;
		padding: 10px 13px;
		margin: 0 30px 30px 7px;
		cursor: pointer;
		border-radius: 20px;
		position: relative;
		box-shadow: 0 3px 6px 0 rgba(0, 0, 0,0.12);
		
	}
	.card_ocupyed{
		background: url('/mainFrame/commonResource/images/node_occupy.svg') no-repeat;
		background-size: cover;
	}
	.card_unocupy{
		background: url('/mainFrame/commonResource/images/nodebg.svg') no-repeat;
		background-size: cover;
	}
	.detail_nav:hover{
		box-shadow: 0px 0px 16px 6px rgba(112, 186, 255, 0.4);
	}
	.node_using{
		color: #fff;	
		font-size: 13px;

	}
	.node_using::before {
		content: "";
		display: inline-block;
		height: 9px;
		width: 9px;
		border-radius: 50%;
		background: #ff2323;
		margin-right:6px;
	}
	.node_unUsed{
		color: #fff;
		font-size: 13px;

	}
	.node_unUsed::before {
		content: "";
		display: inline-block;
		height: 9px;
		width: 9px;
		border-radius: 50%;
		background: #89ff72;
		margin-right: 6px;
	}
	.tooltip{
		position: absolute;
		left: 0;
		top: 0;
		color: #fff;
		padding: 10px;
		width: 100%;
		height: 100%;
		line-height: 1.8 !important;
		border-radius: 6px;
		border: 1px solid #d6d5d5;
    	border-radius: 20px;
		background: rgba(0, 0, 0, 0.31);
		opacity: 0 !important;
	}
	.detail_nav:hover .tooltip {
      opacity: 1 !important;
	}
	.usehelp{
		color: #fff;
    	padding: 3px 13px;
    	border-radius: 13px;
    	margin-right: 25px;
    	background: #728ad4;
	}
	[v-cloak] {
		display: none;
	}
	.otstrainnav_header{
		height: 40px;
		display: flex;
		justify-content: space-between;
		align-items: center;
		background: #e2e2e2;
		padding: 10px 0 10px 20px;
		color: #919191;
		font-size: 20px;
		font-weight: bolder;
		border-top-left-radius: 10px;
    	border-top-right-radius: 10px;
	}
	.otsTrainStatics .otsTrainStatics_body{
		padding: 30px;
		background: #fff;
		height: calc(100% - 40px);
		border-bottom-left-radius: 10px;
    	border-bottom-right-radius: 10px;
		overflow: auto;
	}
	.otsTrainStatics_body_top,.otsTrainStatics_body_bottom{
		display: flex;
		justify-content: space-around;
		align-items: center;
		margin-top: 40px;
	}
	.otsTrainStatics_num{
		color: #2a54d1;
		font-size: 24px;
		line-height: 72px;
		font-weight: 600;
		font-family: Oswald, Oswald-Regular;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		width: 100%;
		text-align: center;
	}
	.otsTrainStatics_label{
		font-size: 16px;
	}
	.otsTrainStatics_item{
		border-radius: 10px;
		background: #ecf0f5;
		width: 150px;
		height: 150px;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		box-shadow: 0 3px 6px 0 rgb(0 0 0 / 10%);
		cursor: pointer;
	}
	.workandotsnav{
		display: flex;
		justify-content: space-between;
		width: 100%;
		height: calc(100vh - 290px);
	}
</style>
<body class="no-skin">
	<form>

		<div class="main-container" id="pageWrap">

			<div class="main-content" >
				<div class="main-content-inner">

					<div class="page-content">
	
						<div class="scorll" style="width: 100%;margin-bottom: 20px;">
							<el-carousel height="270px">
								<el-carousel-item v-for="item in logoShowUrlArr" :key="item.key">
									<img :src="item.url"  alt="" width="100%" height="100%" style="border-radius: 10px;">
								</el-carousel-item>
							</el-carousel>
						</div>

						<div class="workandotsnav" v-cloak >

							<div style="width:75%;height: 100%;">
								<div class="otstrainnav" style="height: 100%;">
									<div class="nav_header">
										<div class="flex_nav">
											<div class="header_title">云培训</div>
											<div class="node_status">
												<span style="display: inline-flex;align-items: center;">
													<span>未使用：</span>
													<span class="node_unUsed" style="display: inline-block;"></span>
												</span>
												<span style="padding-left: 12px;display: inline-flex;align-items: center;">
													<span>使用中：</span>
													<span class="node_using"  style="display: inline-block;"></span>
												</span>
											</div>
											
										</div>
										<div class="flex_nav" style="cursor: pointer;" >
											<div class="usehelp" @click="openHelp">
												云培训使用帮助
											</div>
											<div @click="gotoTrainPage">
												<span>更多</span>
												<span style="padding-left: 8px;">>></span>
											</div>
										</div>
									</div>
									<div class="work_body" >
										<div class="detail_nav ignore-me"
											style="position: relative;"
											v-for="(item,index) in tableData" :key="item.id" 
											:class="[item.cell[5] ? 'card_ocupyed': 'card_unocupy']"
											@click="inToNode(item)"
											@mouseenter="()=>{item.showTooltip = true}" 
											@mouseleave="()=>{item.showTooltip = false}"
											>

											<div class="tooltip">
												<p>编码：{{ item.cell[2] }}</p>
												<p style="word-break: break-all;">名称：{{ item.cell[1] }}</p>
												<p style="word-break: break-all;">备注：{{ item.cell[4] }}</p>
											</div>
											<div v-if="!item.showTooltip" class="maincontainer">
												<div :class="[item.cell[5] ? 'node_using': 'node_unUsed']">{{item.cell[2]}}</div>
												<div class="node_name ignore-me lineone">{{item.cell[1]}}</div>
												<div class="node_remark ignore-me lineone">
													<span>{{item.cell[4]}}</span>
												</div>
											</div>
											
										</div>
									</div>
								</div>
							</div>
							<div style="flex: 1;margin-left: 20px;">
								<div class="otsTrainStatics" style="height: 100%;">
									<div class="otstrainnav_header">
										仿真培训
									</div>
									<div class="otsTrainStatics_body">
										<div class="otsTrainStatics_body_top">
											<div class="otsTrainStatics_item" @click="goOTSPage">
												<div class="otsTrainStatics_num">{{otsData.studyTimes}}</div>
												<div class="otsTrainStatics_label">培训次数</div>
											</div>
											<div class="otsTrainStatics_item" @click="goOTSPage">
												<div class="otsTrainStatics_num">{{otsData.totalUseTime}}</div>
												<div class="otsTrainStatics_label">学习时长(时:分:秒)</div>
											</div>
										</div>
										<div class="otsTrainStatics_body_bottom" @click="goOTSPage">
											<div class="otsTrainStatics_item">
												<div class="otsTrainStatics_num">{{otsData.avgScore}}</div>
												<div class="otsTrainStatics_label">平均成绩</div>
											</div>
											<div class="otsTrainStatics_item" @click="goOTSPage">
												<div class="otsTrainStatics_num">{{otsData.avgPecent}}</div>
												<div class="otsTrainStatics_label">百分比平均成绩</div>
											</div>
										</div>
										
										
										
									</div>
								</div>
							</div>
						</div>
					</div>
					<!-- /.page-content -->
				</div>
			</div>


		</div>
		<!-- /.main-container -->
		<%@ include file="../commonResource/jsp/asynhead.jsp"%>

	</form>
</body>
<script type="text/javascript">

// 待办模块的配置项（支持哪些模块） 
var  UpcomingConfig = [["forWork"], ["forStudy"],["forPublicCourse"]];
var forStudyConfig = {
	"type": "forStudy",
	"name": ""+getLanguage("auto_1164")+"",
	"list": {
		"course": {
			num:  0,
			name: ""+getLanguage("auto_1165")+"",
			id: "courseUpcoming" 
		}, // 课程
	}
}

var homeVue = new Vue({
	el: "#pageWrap",
	data() {
		return {
			logoShowUrlArr:[
				{"key":"p1","url":"/mainFrame/mainFrame/images/scorll-bg0.png"},
				{"key":"p2","url":"/mainFrame/mainFrame/images/scorll-bg1.png"},
				{"key":"p3","url":"/mainFrame/mainFrame/images/scorll-bg3.png"},
			],//轮播图地址
			tableData:[],
			optionLists:[],
			selectedIndex:'',
			showNodeModal:false,
			menuX:0,
			menuY:0,
			selectIp:{},
			currentIp:'',
			typeH:'',
			otsData:{
				studyTimes:0,
				totalUseTime:0,
				totalBrowseTime: 0,
				totalTrainTime: 0,
				avgScore:0,
				avgPecent:0,
			}
		}
	},
	created: function() {
		console.log('created');
		this.getCloudTrainData()
		this.getOptionLists()
		this.getLogoDetails();
		this.getOTSStatic()
	},
	mounted: function() {
		console.log('mounted');
		
	},
	methods: {
		getOTSStatic(){
			let me=this;
			let param  = {
				"querycolumn": JSON.stringify(['id',"oper", 'name', 'code', 'studyTimes', 'totalUseTime', 'totalBrowseTime', 'totalTrainTime', 'avgScore' , 'avgPecent']),
				"idcolumn": "id",
				"employeeids":sGet('UserId'),
				"sidx":"name", 
				"sord":"desc", 
			}
			PostRequest('/mainFrame/OtsWeb/queryOTSTrainStatics',function (res) {
				let cell = res.rows[0]?.cell
				if(res.rows.length){
					me.otsData={
						studyTimes:Number(cell[4]) >= 999 ? '999+' :cell[4],
						totalUseTime:formatSeconds(cell[5]),
						totalBrowseTime: cell[6] === 0 ? "00:00:00" : formatSeconds(cell[6]),
						totalTrainTime: formatSeconds(cell[7]),
						avgScore:cell[6],
						avgPecent:cell[7],
					}
				}

			},param);
		},
		getLogoDetails: function () {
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
		},
		goOTSPage(){
			let userid = sGet('UserId')
			let username = sGet('UserName')
			parent.AddItem("otsWeb/ScoreQuery.jsp?userid=" + userid +"&username="+username+"&self=1", getLanguage('2001_5'), true,{code:'2001_5'});
		},
		inToNode(target){
			let _this = this
			PostRequest("/mainFrame/Remote/checkActivityState",function(data) {
				if (data["result"] == "success") { 

					if(hasRight("Remote_200015")){

						var targetUrl = target.cell[3] || "";
						console.log('111');
						sessionStorage.setItem('remoteIp',targetUrl) 
						window.open(location.origin+'/mainFrame/remoteLoginWeb/userControl/remoteIp.jsp','_blank')
					}else{
						OpenMsgDlg(""+getLanguage("0000_permission")+"");
					}
				} else {
					
					OpenMsgDlg(data["param"]);
				}
					
			}, {id:target.id});
		},

		intoExam:function(id,title,memid,paperId){
 			parent.AddItem("trainWeb/class/examinationDetail.jsp?parentId="+id 
							+"&memid="+memid
							+"&paperId="+paperId
							+"&rootId="+id,
							title,true,'','',true);
						
		},

		getCloudTrainData(){
			let _this = this
			const param ={
				querycolumn:JSON.stringify([ 'id', 'name', 'code', 'url', 'remark', 'oper' ]),
				idcolumn : "id",
				rows:8,
				page:1,
				sord:'asc',
				sidx:'',
			}
			PostRequest('/mainFrame/Remote/queryRemoteNode?type=1&&aType=forRemote', function (res) { 
				if(res.rows.length){
					res.rows.map(el=>{
						el.showTooltip = false
					})
				}
				
				_this.tableData = res.rows.slice(0,8)

			},param);
		},
		getOptionLists(){
			let _this = this
			const param ={
				querycolumn:JSON.stringify(["id","name","code","rip","rport","remark","rtype"]),
				idcolumn : "id",
				sord:'desc',
				sidx:'code'
			}
			PostRequest('/mainFrame/Remote/queryJumpServerNode', function (res) { 
				let list = [...res.rows]
				let type = ''
				list.map((val)=>{
					type = val.cell[6] == 0 ? 'http' : 'https'
					_this.optionLists.push({
						id:val.id,
						label:val.cell[1]+'('+val.cell[3]+':'+val.cell[4]+') '+type+'协议',
						ip:type+':'+val.cell[3]+':'+val.cell[4]
					})
				})
			},param);
		},

		gotoTrainPage(){
			AddItem("remoteLoginWeb/TranList.jsp", getLanguage("2000_1"), true);
		},
		openHelp(){
			openWuHanHelp()

		}
	}
})


g_docReady=(function( ) {
	console.log('g_docReady');
	//! 山东明化新材料有限公司 跟武汉石化公用同一个工作中心，但不需要首次打开展示使用帮助
	// if(!sessionStorage.getItem('helpNum')){
	// 	openWuHanHelp()
	// }
	sessionStorage.setItem('helpNum',0)

	$(document).on('click', function(event) {
		var $target = $(event.target);
		if (!$target.closest('.ignore-me').length) {
			homeVue.showNodeModal = false
			homeVue.selectedIndex = ''
		}
	});
	
});

</script>

</html>
