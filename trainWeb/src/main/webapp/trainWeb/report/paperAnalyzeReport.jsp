<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<script type="text/javascript" src="../css/eui.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
<link rel="stylesheet" href="../css/eui.css" />
</head>
<body>
	<form>
		<div id="comparaReport">
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px; margin-bottom: 10px;">
				<div class="row-fluid">
					<div class="col-md-3" style="margin-bottom: -5px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_1769"/>
							</label>
							<div class="col-md-8">
								<input class="col-md-12 filter_cell" type="text" id="filter_name" v-model="projectName" placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" v-on:click="addExam" />
							</div>
						</div>
					</div>
					<div class="col-md-3" style="margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="4000_28"/>
							</label>
							<div class="col-md-8">
								<select style="width: 100%" v-model="state">
									<option value="-1"><spring:message code="auto_1263"/></option>
									<option value="0" ><spring:message code="1000_incumbency"/></option>
									<option value="1"><spring:message code="1000_dimission"/></option>
								</select>
							</div>
						</div>
					</div>
					<div class="col-md-3" style="margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="2001_10"/>
							</label>
							<div class="col-md-8">
								<input class="col-md-12 filter_cell" v-on:click="selectDepartment" v-model="departmentNames" type="text" readonly="readonly"  placeholder="<spring:message code='0000_clickselect'/>">
							</div>
						</div>
					</div>
					<div class="col-md-3" style="margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2163"/>
							</label>
							<div class="col-md-8">
								<input class="col-md-12 filter_cell" v-on:click="selectCompany" v-model="companyNames" type="text" readonly="readonly"  for="Input_Company" placeholder="<spring:message code='0000_clickselect'/>">
							</div>
						</div>
					</div>
					<div class="col-md-3" style="margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2398"/>
							</label>
							<div class="col-md-8">
								<select style="width: 100%" v-model="analyzeType" >
									<option value="0"><spring:message code="auto_1913"/>(<spring:message code='x_0555'/>)</option>
									<option value="1"><spring:message code="auto_1914"/></option>
									<option value="2"><spring:message code="auto_2399"/></option>
									<option value="3"><spring:message code='x_0556'/>%</option>
									<option value="4"><spring:message code='auto_2754'/>(<spring:message code='x_0555'/>)</option>
									<option value="5"><spring:message code='auto_2755'/>(<spring:message code='x_0555'/>)</option>
									<option value="6"><spring:message code='x_0557'/></option>
									<option value="7"><spring:message code='x_0558'/></option>
									<option value="8"><spring:message code='x_0559'/>%</option>
									<!-- <option value="9">成绩分布</option> -->
								  </select>
							</div>
						</div>
					</div>
					<div v-if="analyzeType==='3'" class="col-md-3" style="margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code='x_0560'/>（%）
							</label>
							<div class="col-md-8">
								<input type="number" min="0" max="100" v-model="wrongRate" placeholder="<spring:message code='x_0561'/>" class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3" style="margin-top: 5px; float: right;">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button'  v-on:click="query"><spring:message code="0000_query"/></button>
							<button class="btn btn-default " type='button'  v-on:click="clear"><spring:message code="0000_clear"/></button>
							<button class="btn btn-primary"  type='button'  v-on:click="exportData"><spring:message code="z_0026"/></button>
						</div>
					</div>
				</div>
			</div>
		</div>
		<div id="paperAnalyzeGrid">
			<div id="canvas-holder" style="width: 60%; margin: auto">
				<canvas id="chart-area" style="margin: auto"></canvas>
			</div>
		</div>
	</form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>

	<script type="text/javascript">
		$(function() {
			var app=new Vue({
				el:"#comparaReport",
				data:function(){
					return {
						rows:0,
						order:"",
						sortname:"",
						type:0,
						projectName:"",
						departments:"",
						departmentNames:"",
						companys:"",
						companyNames:"",
						analyzeType:"0",
						state:"-1",
						projects:[],
						wrongRate:'',
						config:{
							type:"bar",
							data:{
					            labels: [],
					            datasets: [

					            ]
						   }},
						chartType:"histogram",
						pieConfig:{
								type : 'pie',
								data : {
									datasets : [ {
										data : [ 100, 0, 0, 0, 0, ],
										backgroundColor : [ "rgb(54, 162, 235)",
												"rgb(75, 192, 192)", "rgb(201, 203, 207)",
												"rgb(255, 159, 64)", "rgb(255, 99, 132)", ],
										label : ''+getLanguage('auto_2403')+''
									} ],
									labels : [ '0~59', '60~69', '70~79', '80~89', '90~100' ]
								},
								options : {
									responsive : true
								}
							},
						barConfig:{
							type:"bar",
							options:{
								scales : {
									yAxes : [ {//纵坐标从0开始
										ticks:{
											min:0,
										},
									} ],
								},
							},
							
							data:{
					            labels: [""+getLanguage("2001_10")+"1", ""+getLanguage("2001_10")+"2", ""+getLanguage("2001_10")+"3", ""+getLanguage("2001_10")+"4", ""+getLanguage("2001_10")+"5", ""+getLanguage("2001_10")+"6", ""+getLanguage("2001_10")+"7"],
					            datasets: [
					            {
						            label: ""+getLanguage("auto_1913")+"(" + getLanguage('x_0555') + ")",
						            backgroundColor : "rgba(75,192,192,1)",
						            data: [0, 0, 0, 0,0, 0, 0]
					            },
					            {
						            label: ""+getLanguage("auto_1914")+"",
						            backgroundColor : "rgba(75,255,192,1)",
						            data: [0, 0, 0, 0, 0, 0, 0]
					            }
					            ]
						   }
				        },
						lineConfig:{
					        type: 'line', // line 表示是 曲线图，当然也可以设置其他的图表类型 如柱形图 : bar  或者其他
					        data: {
					            labels : ["January","February","March","April","May","June","July"], //按时间段 可以按星期，按月，按年
					            datasets : [
					                {
					                    label: "123",  //当前数据的说明
					                    fill: true,  //是否要显示数据部分阴影面积块  false:不显示
					                    borderColor: "rgba(200,187,205,1)",//数据曲线颜色
					                    pointBackgroundColor: "#fff", //数据点的颜色
					                    data: [80, 90, 100, 30, 67, 59, 88],  //填充的数据
					                },
					                {
					                    label: "456",  //当前数据的说明
					                    fill: true,  //是否要显示数据部分阴影面积块  false:不显示
					                    borderColor: "rgba(75,192,192,1)",//数据曲线颜色
					                    pointBackgroundColor: "#fff", //数据点的颜色
					                    data: [21, 34, 35, 50, 45, 21, 70],  //填充的数据
					                }
					            ]
					        }
					    }
					}
				},
				methods:{
					selectDepartment:function(e){
							var _this=this;
							OpenSelecteMulDep(function(data) {

								_this.departments=JSON.stringify(data);
								_this.departmentNames="";
								for(var i=0;i<data.length;i++){
									_this.departments=data;
									_this.departmentNames+=data[i]["value"]+";";
									
								}
							});
					},
					selectCompany:function(e){
						var _this=this;
						OpenSelecteMulVisitorCompany(function(data) {

							_this.companys=JSON.stringify(data);
							_this.companyNames="";
							for(var i=0;i<data.length;i++){
								_this.companys=data;
								_this.companyNames+=data[i]["value"]+";";
								
							}
						});
				},
					query:function(e){
						var _this=this;
						if(!(this.projects && this.projects.length > 0)){
							OpenMsgDlg(""+getLanguage("auto_2384")+"");
							return;
						}
						if(_this.analyzeType=="9"){

							OpenMsgDlg(getLanguage('x_0562'));
							return;
						}
						PostRequest('/mainFrame/trainWeb/queryDistributeScore_Analyze', function(ret) {

							_this.config.data.labels=ret["labels"];
							var clabel="";
							var cdata="";
							if(_this.analyzeType=="0"){
								clabel=""+getLanguage("auto_1913")+"(" + getLanguage('x_0555') + ")";
								cdata=ret.avgs;
							}else if(_this.analyzeType=="1"){
								clabel=""+getLanguage("auto_1914")+"";
								cdata=ret.passRate;
							}else if(_this.analyzeType=="2"){
								clabel=""+getLanguage("auto_2399")+"";
								cdata=ret.examedRate;
							}else if(_this.analyzeType=="3"){
								clabel=getLanguage('x_0556') + "（%）";
								cdata=ret.wrongRate;
							}else if(_this.analyzeType=="4"){
								clabel=getLanguage('auto_2754') + "(" + getLanguage('x_0555') + ")";
								cdata=ret.highSore;
							}else if(_this.analyzeType=="5"){
								clabel=getLanguage('auto_2755') + "(" + getLanguage('x_0555') + ")";
								cdata=ret.lowScore;
							}else if(_this.analyzeType=="6"){
								clabel=getLanguage('x_0557');
								cdata=ret.diffRate;
							}else if(_this.analyzeType=="7"){
								clabel=getLanguage('x_0558') + "(" + getLanguage('auto_757') + '25%' + getLanguage('auto_714') + getLanguage('x_0563') + '25%' + ")";
								cdata=ret.partRate;
							}else if(_this.analyzeType=="8"){
								clabel=getLanguage('x_0559');
								cdata=ret.standardX;
							}else if(_this.analyzeType=="9"){
								clabel=getLanguage('2001_7');
								cdata=ret.scoretribute;
							}
							var dataSet=[];
							dataSet.push({
					            label:clabel,
								backgroundColor : "rgba(75,192,192,1)",
					            data: cdata
							});
/* 							dataSet.push({
								label: ""+getLanguage("auto_1914")+"",
					            fillColor: "rgba(75,192,192,1)",
					            strokeColor: "rgba(220,220,220,0.8)",
					            highlightFill: "rgba(220,220,220,0.75)",
					            highlightStroke: "rgba(220,220,220,1)",
					            data: ret.passRate
							}) */
							_this.config.data.datasets=dataSet;
							
							window.myChart.config.data=_this.config.data;
							window.myChart.update();
							
						}, {"papers":JSON.stringify(_this.projects),"departments":JSON.stringify(_this.departments),"companys":JSON.stringify(_this.companys),"analyzeType":_this.analyzeType,"state":_this.state,'wrongRate':_this.wrongRate});
					},
					clear:function(e){
						this.projects=[];
						this.projectName="";
						this.departments="";
						this.departmentNames="";
						this.companys="";
						this.companyNames="";
						this.wrongRate=0;
						
					},
					exportData:function(e){
						//导出试卷分析--去除base64文件类型前缀
						var _this=this;
			            turnpage('/mainFrame/trainWeb/exportPaperAnalyze', 
							{charts:window.myChart.toBase64Image().replace(/^data:image\/\w+;base64,/,""),"papers":JSON.stringify(_this.projects),"departments":JSON.stringify(_this.departments),"companys":JSON.stringify(_this.companys),"analyzeType":_this.analyzeType,"state":_this.state,'wrongRate':_this.wrongRate});

					},
					reload:function(){
						
					},
					addExam:function(e){
						var _this=this;
						window.top.openSelecteExamAnalyze(function(data){
							//多选
							_this.projects=data;
							_this.projectName="";
							for(var i=0;i<data.length;i++){
								_this.projects=data;
								_this.projectName+=data[i]["name"]+";";
								break;
							}
							
						},{authcode:"_Train_ExamAnalyze_REPORT_MGR"});
						
					},
				},
				mounted:function(){
					
					var ctx = document.getElementById('chart-area').getContext('2d');
					window.myChart = new Chart(ctx, this.barConfig);
				}
			});
		});
	</script>
</body>
</html>
