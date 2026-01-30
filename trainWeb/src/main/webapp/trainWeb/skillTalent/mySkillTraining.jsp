<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="utf-8">
	<title>Insert title here</title>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
    <link rel="stylesheet" href="./index.css" type="text/css" />
    <style>
        .col-item{
            width: calc(100% / 7); /* 每个元素占据父元素的 1/7 宽度 */
        }
    </style>
</head>

<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp" %>
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
		<div class="active-content" id="mySkillTraining">

            <el-form :model="form" ref="form" inline style="padding-left: 20px;">
                <el-form-item label="<spring:message code='y_0038'/>：">
                    <el-input v-model="form.name"></el-input>
                  </el-form-item>
                  <el-form-item label="<spring:message code='auto_638'/>：">
                    <el-input v-model="form.code"></el-input>
                  </el-form-item>
                  <el-form-item label="<spring:message code='y_0016'/>：">
                    <el-select v-model="form.completeState"placeholder="<spring:message code='auto_626'/>" style="min-width:0">
                        <el-option label="<spring:message code='4000_08'/>"  value="-1"></el-option>
                        <el-option label="<spring:message code='4000_38'/>"  value="1"></el-option>
                        <el-option label="<spring:message code='4000_39'/>"  value="0"></el-option>
                    </el-select>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" size="mini" @click="onSearch"><spring:message code='0000_query'/></el-button>
                    <el-button size="mini"  @click="onClear"><spring:message code='0000_clear'/></el-button>
                  </el-form-item>
            </el-form>
            <div v-if="info.length">
                <el-row :gutter="20">
                    <el-col v-for="(task,index) in info" :key="task.id" :span="7" class="col-item">
                        <div class="card" @click="intoTask(task)">
                            <img class="card_img" :src="task.imgUrl ? task.imgUrl :'/mainFrame/trainWeb/img/default.jpg'" alt="" width="100%" height="115">
                            <h2 class="card_name lineone">{{task.name}}</h2>
                            <div class="card_type lineone studyprocess"><spring:message code='x_0500'/>：
                                <el-progress :percentage="Number(task.studyProcess)" :stroke-width="strokeWidth" :status="progressStatus(task.studyProcess)" style="width: 75%;"></el-progress>
                            </div>
                            <div class="card_type lineone studyprocess"><spring:message code='x_0501'/>：
                                <el-progress :percentage="Number(task.completeProcess)" :stroke-width="strokeWidth" :status="progressStatus(task.completeProcess)" style="width: 75%;"></el-progress>
                            </div>
                            <div class="card_type lineone"><spring:message code='auto_638'/>：{{task.code}}</div>
                            <div class="card_type lineone"><spring:message code='auto_2285'/>{{task.type}}</div>
                            <div class="card_time lineone">{{task.startTime.slice(0,10)}} {{(task.startTime &&task.endTime)? '~' :''}} {{task.endTime.slice(0,10)}}</div>
        
                        </div>
                    </el-col>
                </el-row>
            </div>
            <div  v-else style="display: flex;justify-content: center;">
                <div>
                    <img src="/mainFrame/commonResource/images/kong.svg" alt="" width="100" style="opacity: 0.3;">
                    <div style="text-align: center; font-size: 14px;color:#b1adad"><spring:message code='x_0438'/></div>
                </div>
            </div>
            
        </div>


        <script type="text/javascript" language="javascript">
            Initpagenav();
        </script>

        <div id="nav" style="margin-top: -20px;">
            <pagenav :data="data" :reloadcallback="reloadcallback" :id="navid" :total="total"> </pagenav>
        </div>
	</form>


<script type="text/javascript">

	var vueDom = null;
    var parentId = null
    var nav = null;
    
	$(function () {
        parentId = GetRequest()["id"];
		vueDom = new Vue({
			el: "#mySkillTraining",
			data() {
				return { 
                    form:{
                        name:'',
                        code:'',
                        completeState:'-1',
                    },
                    info:[],
                    strokeWidth:6,
                };
            },

			methods: {
                progressStatus(num){
                    if(num ==100){
                        return 'success'
                    }else{
                        return ''
                    }

                },
                onSearch(){
                    nav.reloadcallback(1)
                },
                onClear(){
                    this.form ={
                        name:'',
                        code:'',
                        completeState:'-1'
                    }
                },
                intoTask(task){
                    parent.AddItem("trainWeb/skillTalent/mySkillTrainDetail.jsp?id=" + task.id + "&back=skillTalent/mySkillTraining",
                        task.name, false
					);

                }
            }
				
			
		});


        nav = new Vue({
			el: "#nav",
			data() {
				return { "data": nav, 'index': 1, 'total': 0, 'navid': '1' };
            },
            mounted() {
                this.reloadcallback(1)
            },
			methods: {
				reloadcallback: function (pageIndex,sord) {
					ShowLoading();
					PostRequest( "/mainFrame/trainWeb/cert/queryMyTalentTrainList",
						function (res) {
							HidenLoading();
							vueDom.info = res["data"];
							var navdata = [];
							for (var i = 1; i <= parseInt(res["total"]); ++i) {
								navdata.push(i);
							}

							nav.data = navdata;
							nav.total = parseInt(res.total);

						}, { 
                            "page": pageIndex,
                            "rows": 14,
                            name:vueDom.form.name,
                            code:vueDom.form.code,
                            completeState:vueDom.form.completeState,
							sidx: 'createtime',
							sord: sord || 'desc',
                            type: "forTalentTrain"
						});
				}
			}

		});

	});
</script>
</body>

</html>