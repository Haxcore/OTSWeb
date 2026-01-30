<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<script type="text/javascript" src="/mainFrame/commonResource/js/shepherd/js/shepherd.js"></script>
<link rel="stylesheet" href="/mainFrame/commonResource/js/shepherd/css/shepherd.css">
<style>
	#TrainListDom{
		padding: 20px;
	}
	.searchItem{
		display: flex;
		align-items: center;
		padding: 3px 8px;
		margin-right: 20px;
		cursor: pointer;
	}
	.searchItem:hover{
		border-radius: 4px;
		background: rgba(0, 0, 0,0.08);
	}
	.node_code{
		text-align: left;
		color: #fff;
		font-size: 20px;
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
		width: 90%;
		padding: 10px 13px;
		margin: 0 0 35px 7px;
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
		background: rgba(0, 0, 0, 0.51);
		opacity: 0 !important;
	}
	.detail_nav:hover .tooltip {
      opacity: 1 !important;
    }
</style>
</head>
<body class="TranListBodyDom">
<form>
	<%@ include file="../commonResource/jsp/head.jsp"%>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>

	<div id="TrainListDom">
		<div style="display: flex;justify-content: flex-end;">
			<div class="searchItem" @click="changeShow">
				<i class="el-icon-search"></i>
				<span style="padding-left:4px ">{{language.search}}</span>
			</div>
		</div>
		<el-form :model="formData"  ref="myForm" label-width="45px" inline v-if="showSearch">
			<el-form-item :label="language.name" >
			  <el-input v-model="formData.name"></el-input>
			</el-form-item>
			<el-form-item :label="language.code" >
			  <el-input v-model="formData.code"></el-input>
			</el-form-item>
			<el-form-item>
			  <el-button type="primary" @click="fetchData" size="mini">{{language.query}}</el-button>
			  <el-button @click="resetForm" size="mini">{{language.clear}}</el-button>
			</el-form-item>
		</el-form>
		<div v-if="hasReserve">
			<el-button type="primary" @click="openReserDetail">
				{{language.appoint}}
			</el-button>
		</div>
		<el-row class="remoteListsDom" :gutter="20" style="margin-top: 22px;">
		
			<el-col :span="3" v-for="(item,index) in list" :key="item.id" style="position: relative;">
				<div class="detail_nav ignore-me"
					:class="[item.cell[5] ? 'card_ocupyed': 'card_unocupy']"
					@click="inToNode(item)"
					@mouseenter="()=>{item.showTooltip = true}" 
					@mouseleave="()=>{item.showTooltip = false}"
					>

					<div class="tooltip">
						<div>{{language.code}}：{{ item.cell[2] }}</div>
						<div style="margin-top: 8px;word-break: break-all;">{{language.name}}：{{ item.cell[1] }}</div>
						<div style="margin-top: 8px;word-break: break-all;">{{language.remark}}：{{ item.cell[4] }}</div>
					</div>
					<div v-if="!item.showTooltip" class="maincontainer">
						<div :class="[item.cell[5] ? 'node_using': 'node_unUsed']">{{item.cell[2]}}</div>
						<!-- <div class="node_code ignore-me lineone">{{item.cell[2]}}</div> -->
						<div class="node_name ignore-me lineone">{{item.cell[1]}}</div>
						<div class="node_remark ignore-me">
							<span>{{item.cell[4]}}</span>
						</div>
					</div>
				</div>
			</el-col>

		</el-row>

		<el-dialog :visible.sync="dialogVisible" width="50%" :title="language.appoint">
			<iframe :src="similarURL" style="width:100%; height:60vh"></iframe>
		</el-dialog>
	</div>
	
</form>


<script type="text/javascript">
	
	var vueDom = null

	$(function() {

		vueDom = new Vue({
			el: "#TrainListDom",
			data(){
				return{
					language:{
						search:getLanguage('auto_961'),
						name:getLanguage('4000_16'),
						code:getLanguage('4000_43'),
						query:getLanguage('0000_query'),
						clear:getLanguage('0000_clear'),
						remark:getLanguage('auto_1600'),
						appoint: getLanguage('appointDetail')
					},
					showSearch:false,
					list:[],
					formData:{
						name:'',
						code:''
					},
					dialogVisible: false,
					similarURL: window.location.origin + "/mainFrame/trainPractice/index.html#/resourceReser?isAdmin",
					hasReserve: false,
				}
			},
			mounted() {
				this.fetchData()
				this.hasReserve = localStorage.getItem("openReserve") === 'true'?true:false
			},
			methods: {
				fetchData(){
					let _this = this
					let param ={
						querycolumn : JSON.stringify([ 'id', 'name', 'code', 'url', 'remark','oper']),
						idcolumn : "id",
						rows : 1000,
						page : 1,
						sidx : '',
						sord : 'asc',
						name : this.formData.name,
						code : this.formData.code,
					}
					PostRequest("/mainFrame/Remote/queryRemoteNode?type=1&aType=forRemote&needChange=true", function (res) {

						res.rows?.map(el=>{
							el.showTooltip = false
						})
						_this.list =res.rows
					}, param);
				},
				openReserDetail(){
					this.dialogVisible = true
				},
				inToNode(target){
					let _this = this
					PostRequest("/mainFrame/Remote/checkActivityState",function(data) {
						if (data["result"] == "success") { 

							if(hasCloudRight("Remote_200015",target.cell[0])){

								var targetUrl = target.cell[3] || "";
								var targetCode = target.cell[2] || "";
								
								PostRequest("/mainFrame/Remote/enterRemoteStation",function(data) {

									if (data["result"] == "success") { 
										sessionStorage.setItem('remoteIp',targetUrl); 
										sessionStorage.setItem('remoteCode',targetCode);


										// PostRequest( "/mainFrame/Remote/selRemoteAdvSetting", function(data) {
										// 	if (data["result"] !== 'Failed' ) {
										// 		const res = JSON.parse(data.param)
										// 		let iframeSrc = '';
										// 		if(res){
										// 			const {openOnlineCheck,maxReminderTime,maxNoResponseTime} = res
										// 			let _param = '&openOnlineCheck='+openOnlineCheck+'&maxReminderTime='+maxReminderTime+'&maxNoResponseTime='+maxNoResponseTime
										// 			iframeSrc = targetUrl +_param;
										// 		}else{
										// 			iframeSrc = targetUrl +'&openOnlineCheck=false';
										// 		}
										// 		window.open(iframeSrc, '_blank');
										// 	}
										// },{},false);

										window.open(location.origin+'/mainFrame/remoteLoginWeb/userControl/remoteIp.jsp?id='+target.cell[2],'_blank')

                                        PostRequest1("http://10.10.77.119:12581/openProject", function(res){
                                            console.log(res);
                                            debugger
                                        }, {
                                            factory: 'PE',
                                            project: '海南炼化HDPE',
                                            hmiProject: ''
                                        }, false)

										//海南现场https嵌入跨域的问题（https1-> https2,https1->http2都存在跨域问题，需要手动证书验证），目前考虑直接弹出对话框// window.open(targetUrl,'_blank')
									
									}
								},{code:targetCode});

								
							}else{
								OpenMsgDlg(""+getLanguage("0000_permission")+"");
							}
						} else {
							
							OpenMsgDlg(data["param"]);
						}
							
					}, {id:target.id});
				},
				resetForm(){
					this.formData ={
						name:'',
						code:''
					}
				},
				changeShow(){
					this.showSearch = !this.showSearch
				},
				// showTooltip(card) {
				// 	card.showTooltip = true;
				// },
				// hideTooltip(card) {
				// 	card.showTooltip = false;
				// }
			},
			
		})

		initTimer();

	});


	var gtrainList_interval = null; 

	function initTimer() {

		//一分钟自动刷新一次
		gtrainList_interval=setInterval(function () {
		

			$iframe = $("#TranList");

			var isShow= $("#TranList",window.parent.document).is(":visible"); //IsNull($iframe.css("display")) || $iframe.css("display") != 'none';//$iframe ? $iframe.eq(1).css('display') !== "none" : false;     	 

			if(isShow){
				vueDom.fetchData()
			}else{
				clearInterval(gtrainList_interval);
			}

		}, 60 * 1000)
	}

    function PostRequest1(url, callback, data) {
        var xhr = new XMLHttpRequest();
        xhr.open("POST", url);
        
        // 关键：设置请求头，声明内容类型和字符集
        xhr.setRequestHeader("Content-Type", "application/json;charset=UTF-8");
        xhr.onreadystatechange = function () {
            if (xhr.readyState === 4 && xhr.status === 200) {
                try {
                    var res = JSON.parse(xhr.responseText);
                    callback(res);
                } catch (e) {
                    callback({ error: "Invalid JSON response" });
                }
            }
        };
        
        // 将 JS 对象转换为 JSON 字符串并发送
        // 注意：JSON.stringify 会自动处理 Unicode
        xhr.send(JSON.stringify(data));
    }

	

	
</script>

<script type="text/javascript" language="javascript">
	$(function () {
		let domNode = $(".TranListBodyDom")[0]

		window.frameTour = new Shepherd.Tour({
			defaultStepOptions: {
				cancelIcon: {
					enabled: true
				},
				scrollTo: { behavior: 'smooth', block: 'center' },
				popperOptions: { modifiers: [{ name: 'offset', options: { offset: [26, 20] } }] },
			},
			useModalOverlay: true,
			classes: 'shadow-md bg-purple-dark',
			modalContainer: domNode,
			stepsContainer: domNode
		})
	})
</script>
</body>
</html>
