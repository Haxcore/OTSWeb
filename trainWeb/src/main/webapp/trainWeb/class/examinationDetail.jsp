<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="auto_1996"/></title>

<link rel="stylesheet" href="../css/train_mini.css" />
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
            background: rgba(180, 179, 179, 0.835);
        }
	[v-cloak]{	
		display: none;
	}
	.exam-info-exam{
		min-height: 180px;
	}
	.exam-item{
		margin-left: 15px;
		padding-right: 15px;
		border-bottom: 1px solid #DCDFE6;
    	padding-bottom: 8px;
    	padding-top: 4px;
	}
	.exam-item:last-child{
		 border:none;
	}
	.exam-item>p{
		margin-bottom: 4px;
	}
	.exam-item .cannotLookScore .btn{
		padding-left: 0px !important;
	}
	.ranking-item .info-exam{
	    flex: 1;
    	padding: 10px 5px;
	}
	body .ranking-box .ranking-item{
	    border-bottom: 1px solid #DCDFE6;
   		 margin-left: 15px;
  		     padding-top: 0px;
	}
	body .ranking-box{
	    padding-bottom: 8px;
	}
	body .ranking-box .ranking-item:last-child{
		border:none
	}
	.ranking-item .info-exam .name{
	    font-size: 16px;
	    line-height: 19px;
	    color: #222;
	    margin-bottom: 4px;
	}
	.ranking-item .info-exam .info{
	    font-size: 14px;
	    color: #666;
	    margin: 0px;
	}
	.ranking-item .item-no{
	    width: 20px;
	    height: 20px;
	    text-align: center;
	    border-radius: 50%;
	    color: #fff;
	    background: #00a2ca;
	    margin: 0 10px;
	    font-size: 12px;
	    line-height: 20px;
        font-style: oblique; 
	}
	.button-close{
		opacity: 0.5;
	}
</style>
</head>
<body>
	<div>
		<section id="examinationDetail" v-cloak class="el-container-exam">
			<section class="lrn-main-exam">
				<div class="class-wrapper-exam">
					<section>
						<div class="header-container-exam">
							<div class="header-main-exam"
								style="background-image: url(../img/bg_type3.png); background-repeat: no-repeat; background-size: 100% 100%">
								<div class="content-wap-exam">
									<div class="header-main-nav">
									</div>
									<h1 v-bind:title="title">{{title}}<span class="closeStatus" v-if="isclose"><spring:message code="auto_1997"/></span></h1>
									<div class="info-exam">
										<section
											class="exam-info-exam progress-info-exam box-container-exam">
											<p :style="{color:(examState == preExamScore|| isPass?'#008B45':'#FF0000')}"
												class="pi-head-exam el-text--blue">{{examState}}</p>
											<span class="el-tooltip-exam item-exam"
												aria-describedby="el-tooltip-8678" tabindex="0">
												<button v-if="isclose" type='button' class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium button-close"><spring:message code="auto_1998"/></button>
												<button v-else-if="hasin" type='button' class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium"
													v-bind:disabled="canExaminate == false ||  examState == preExamScore || examState == examMarking "
													v-on:click='intoExam'><spring:message code="4000_41"/></button>
												<button v-else type='button' class="btn btn-primary el-button-exam pi-btn-exam el-button--primary el-button--medium"
													v-bind:disabled="canExaminate == false"
													v-on:click='applyExam'><spring:message code="auto_2245"/></button>
											</span>
											<p class="pi-time-exam">
												<span><spring:message code="0000_endtime"/>:{{endTime || examinationTime}}<span>
														<button style="margin-left: 5px; margin-bottom: 3px"
															class="btn-link btn-sm" v-on:click='intoPreExam' v-if="preExam && !isclose && hasin"><spring:message code="auto_1999"/></button>
											</p>
										</section>
									</div>
								</div>
							</div>
						</div>
					</section>
					<div class="content-wap-exam el-row--flex-exam">
						<div class="el-main-exam list-container-exam">
							<!-- mainContent -->
							<div>
								<div>
									<div class="description-exam box-container-exam">
										<spring:message code="auto_2000"/>{{profile}}</div>
								</div>
								<section class="item-exam box-container-exam exam-detail-exam">
									<div class="box-container-exam">
										<h3 class="title-exam"><spring:message code="auto_1996"/></h3>
										<div class="content-exam">
											<p>
												<span class="plabel"><spring:message code="auto_2001"/></span> <span>
													{{questionNumber}}</span>
											</p>
											<p>
												<span class="plabel"><spring:message code="auto_2002"/></span> <span>
													{{examinationTime}}</span>
											</p>
											<p>
												<span class="plabel"><spring:message code="auto_1989"/></span> <span> {{deadline}}</span>
											</p>
											<p>
												<span class="plabel"><spring:message code="auto_2003"/></span> <span>
													{{isMakeUp?"<spring:message code='allowed'/>":"<spring:message code='auto_2004'/>"}}</span>
											</p>
											<p style="display: none;">
												<span class="plabel"><spring:message code="z_0436"/></span> <span>
													{{canSnap?"<spring:message code='allowed'/>":"<spring:message code='auto_2004'/>"}}</span>
											</p>

											<p>
												<span class="plabel"><spring:message code='y_0105'/></span> <span>
													{{canCheckOnline?"<spring:message code='allowed'/>":"<spring:message code='auto_2004'/>"}}</span>
											</p>

											<p>
												<span class="plabel"><spring:message code="z_0492"/></span> <span>
													{{canSwitch?"<spring:message code='allowed'/>":"<spring:message code='auto_2004'/>"}}</span>
											</p>
											<p>
												<span class="plabel"><spring:message code="auto_2005"/></span> <span><spring:message code='2001_25'/> 
													{{allScore ==  '--' ? allScore : (parseFloat(allScore) > 0 ? parseFloat(allScore).toFixed(1):0)}}<spring:message code="auto_1790"/>,<spring:message code="auto_1773"/> {{passScore ==  '--' ? passScore : (parseFloat(passScore) > 0 ? parseFloat(passScore).toFixed(1):0)}}<spring:message code="auto_1790"/></span>
											</p>
										</div>

									</div>
								</section>
							</div>
						</div>
						<aside class="el-aside-exam aside-right-exam mt-123"
							style="width: 320px;">
							<section class="box-container-exam">
								<h3 class="title-exam">
									<span class="title-name-exam"><spring:message code="auto_2006"/></span> <span
										class="more-exam el-text--info-exam"><spring:message code="auto_1241"/> {{record ? record.length : 0}} <spring:message code="auto_1242"/></span>
								</h3>
								<ul class="content-exam" style="max-height: 300px;overflow-y: scroll;">
									<div v-for="(item,i) in record" class="exam-item">
										<p v-if="!canlookscore || canlookscore === '1'">
											<label v-if="item.isMarked">{{parseFloat(item.getScore) > 0 ? parseFloat(item.getScore).toFixed(1):0}}<spring:message code="auto_1790"/></label> <label
												:style="{color:(item.isPass?'#008B45':'#FF0000')}"
												v-if="item.isMarked">({{item.isPass?"<spring:message code='auto_1773'/>":"<spring:message code='auto_1774'/>"}})</label>
											<button v-bind:disabled="!item.isMarked?'disabled':null"
												class="btn-link btn-sm" v-on:click="function(e) {queryReport(e, item)}" :id="item.id"><spring:message code="auto_2007"/></button>
											<span :style="{color:(item.isMarked?'#008B45':'#FF0000')}"
												v-if="!item.isMarked">{{"<spring:message code='auto_1803'/>"}}</span>
										</p>
										<p v-if="canlookscore && canlookscore === '0'" class="cannotLookScore">
											<button v-bind:disabled="!item.isMarked?'disabled':null"
												class="btn-link btn-sm" v-on:click="function(e) {queryReport(e, item)}" :id="item.id"><spring:message code="auto_2008"/></button>
											<span :style="{color:(item.isMarked?'#008B45':'#FF0000')}"
												v-if="!item.isMarked">{{"<spring:message code='auto_1803'/>"}}</span>
										</p>
										
										<label style="margin-right: 3px">{{item.endTime}}</label>
									</div>
								</ul>
							</section>
							<section class="box-container-exam" v-if="!canlookscore || canlookscore === '1'">
								<h3 class="title-exam">
									<span class="title-name-exam"><spring:message code='auto_2009'/></span> 
									<span class="more-exam el-text--info-exam" v-on:click="moreScoreRank"><a><spring:message code="auto_2010"/></a></span>
								</h3>
								<ul class="ranking-box" style="max-height: 300px;overflow-y: scroll;">
									<li v-for="(item,i) in theCharts" class="ranking-item">
									    <div class="index.first item-no">{{item.no}}</div> 
										<div class="info-exam">
											<p class="name">{{item.name}}</p>
											<p class="info">{{item.departmentName}}</p>
										</div> 
										<div class="score"> <i> {{parseFloat(item.score) > 0 ? parseFloat(item.score).toFixed(1):0}} </i>%</div>
									</li>
								</ul>
							</section>
						</aside>
					</div>
				</div>
			</section>
		</section>
	</div>
	<form></form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>

	<%@ include file="../userControl/routeCompent.jsp"%>
	<script type="text/javascript">
	InitrouterTemplate() ;
	
	</script>

	<script type="text/javascript">
	 var vue=null;
	 var parentId= GetRequest()["parentId"];
	 var paperId=GetRequest()["paperId"];
	 
	 var examinationMemberID= GetRequest()["memid"];
		$(function() {
			ShowLoading();
			formatAjaxToPromise({
				url: "/mainFrame/trainWeb/ExaminationPageFolder/queryExaminationDetail",
				data: {"id":parentId},
				processData: true
			}).then((data)=>{
				HidenLoading();
				console.error('data详情',data);
				if(!IsNull(data.result__code)){
					if(data.result__code=="701"){
						tologin();
					}else{
						var message = data.message || getLanguage("s_error_0001");
						OpenMsgDlg(message, function() {
							backRoutePath(1)
						});
					}
					return;
				}
				vue= new Vue({
					el:"#examinationDetail",
					methods:{
						reloadcallback:function()
						{
							var that =this;
							PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/queryExaminationDetail", 
							function(data) { 

								if(!IsNull(data.result__code)){
									if(data.result__code=="701"){
										tologin();
									}else{
										var message = data.message || getLanguage("s_error_0001");
										OpenMsgDlg(message, function() {
											backRoutePath(1)
										});
									}
									return;
								}else if(data != null){
									var ndata = {...data,"preExam":true,"preExamScore":getLanguage("z_0507"),"examMarking":getLanguage("auto_1803")};
									Object.assign(that.$data,ndata);//更新data
								}
							}, {"id":parentId});
												
						},
						applyExam:function(e)
						{
							var param = {"id":parentId,"type":"apply"};
							var that =this;
							PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/addEmployeeExaminationMember",function(data) {			
								if(data["result"] == "success")	
								{		
									OpenMsgDlg(getLanguage('x_0280'));
									that.reloadcallback();

								}
									
							},param);/* PostRequest  */

							//parent.AddItem("trainWeb/class/examinationExam.jsp?id="+examinationID +"&memid="+examinationMemberID+"&back=examinationDetail"+"&ifameUUID="+parent.generateUUID());
						},
						intoExam:function(e)
						{
							let switchParam = {"switchTime":data.switchTime,"canSwitch":data.canSwitch,"canCheckOnline":data.canCheckOnline,"checkOnlineTime":data.checkOnlineTime}
							//打开考试报告
							var param={"paperId":paperId,"memberId":examinationMemberID,"type":"forexam","parentId":parentId,"rootId":parentId,"type":"forexam","title":""+getLanguage("examinationtask")+""};
							//进入考试，发送标志位给后台
							PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/startupBeforExamination",function(data) {			
								if(data["result"] == "success")	
								{		
									window.top.openExamination({...param,...switchParam});
								}else{
									OpenMsgDlg(data["param"]);
								}
									
							},param);/* PostRequest  */

							//parent.AddItem("trainWeb/class/examinationExam.jsp?id="+examinationID +"&memid="+examinationMemberID+"&back=examinationDetail"+"&ifameUUID="+parent.generateUUID());
						},
						intoPreExam:function(e)
						{	//考前练习相当于随机考试
							//打开考试报告
							var param={"paperId":paperId,"memberId":examinationMemberID,"type":"forexam","parentId":parentId,"rootId":parentId,"type":"forexam","title":""+getLanguage("execisetask")+"","back":"examinationDetail","isExercise":true};
							window.top.openExamination(param);
							//parent.AddItem("trainWeb/class/examinationExam.jsp?parentId="+parentId+"&type="+"forexam"+"&rootId="+parentId +"&memid="+examinationMemberID+"&back=examinationDetail"+"&isExercise="+true+"&ifameUUID="+parent.generateUUID());
						
						},
						queryReport:function(e, item){	//打开考试报告
							console.error(""+getLanguage("auto_2011")+"",item)
							var param={
								"id":e.target.id,
								"memberId":examinationMemberID,
								"canlookanswer": this.checkPermission || "1",
								"canlookscore": this.canlookscore || "1", 
							};
							window.top.openExaminationReport(param);
						},
						moreScoreRank:function(e){
							//打开成绩排行列表
							top.openMoreScoreRank(function(data){},{"id":parentId,"type":"forExam"})
						}
					},
					data:function(){
						data.preExam = true;
						data.preExamScore = getLanguage('z_0507');//考试待公布
						data.examMarking = getLanguage('auto_1803');//考试待批阅
						return data;
					},
					created:function(){
						var that = this;
						var execiseUrl="/mainFrame/trainWeb/ExaminationPageFolder/getExaminationhasPreExercise";
						var execiseParam={"memid": examinationMemberID,"id":paperId,"type":"forexam","parentId":parentId,"rootId":parentId};
						PostRequest(execiseUrl,function(data) {
							console.error("data"+getLanguage("3000_29")+"", data);
							if(data.result === "Failed"){
								that.preExam = false;
							}
						},execiseParam)
					},
					computed: {
						 routepath:function(){
								var copyArr = $.extend(true, [], getRoutePath());
								
								 	copyArr.push({"url":"" , "title":">"});
								 	copyArr.push({"url":"" , "title":""+getLanguage("auto_1996")+""});
							 
								 	
					          return   copyArr;
					        }
					 } 
				});
				vue.data=data;
			}).catch(()=>{
				OpenMsgDlg(getLanguage("s_error_0001"), function() {
					backRoutePath(1)
				});
			})
			$("#back").click(function(){
				parent.AddItem("/mainFrame/trainWeb/class/myExamination.jsp");
			});
		});
		
	</script>
</body>
</html>
