<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="utf-8">
    <title>Insert title here</title>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
	<link rel="stylesheet" href="./index.css" type="text/css" />
</head>

<body>
	<form>

		<%@ include file="../../commonResource/jsp/head.jsp" %>
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
        <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

		<div id="projectDetailDom">
            <div class="detail_top" style="margin-bottom: 20px;">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <div class="info_item">
                            <span class="label_item"><spring:message code="0000_starttime"/>:</span>
                            <span>{{info.startTime}}</span>
                            
                        </div>
                    </el-col>
                    <el-col :span="12">
                        <div  class="info_item">
                            <span class="label_item2"><spring:message code="y_0008"/>:</span>
                            <span>{{info.totalNum}}</span>
                        </div>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <div  class="info_item">
                            <span class="label_item"><spring:message code="0000_endtime"/>:</span>
                            <span>{{info.endTime}}</span>
                        </div>
                    </el-col>
                    <el-col :span="12">
                        <div  class="info_item">
                            <span class="label_item2"><spring:message code="y_0009"/>:</span>
                            <span>{{info.participateNum}}（{{info.participateRate}}%）</span>
                            
                        </div>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <div  class="info_item">
                            <span class="label_item"><spring:message code="y_0033"/>:</span>
                            <span>{{info.type}}</span>
                            
                        </div>
                    </el-col>
                    <el-col :span="12">
                        <div  class="info_item">
                            <span class="label_item2"><spring:message code="y_0010"/>:</span>
                            <span>{{info.completeNum}}（{{info.completeRate}}%）</span>
                        </div>
                      
                    </el-col>
                </el-row>
            </div>
            <el-table :data="info.taskArray" :row-class-name="getRowClassName" :header-cell-style="{backgroundColor:'#999999',color:'#fff'}" border>
                <el-table-column prop="name" label="<spring:message code='z_0573'/>" min-width="180">
                    <template slot-scope="scope">
                        <div class="indexLabel">
                            <img :src="scope.row.imgUrl" alt="" width="100">
                            <span>{{scope.row.name}}</span>
                        </div>
                    </template>
                </el-table-column>
                <el-table-column prop="type" label="<spring:message code='auto_1667'/>" align="center" min-width="110"></el-table-column>
                <el-table-column label="<spring:message code='z_0826'/>" align="center" min-width="110">
                    <template slot-scope="scope">
                        <div>
                            {{scope.row.participateNum}}（{{scope.row.participateRate}}%）
                        </div>
                    </template>
                </el-table-column>
                <el-table-column label="<spring:message code='y_0010'/>" align="center" min-width="110">
                    <template slot-scope="scope">
                        <div>
                            {{scope.row.completeNum}}（{{scope.row.completeRate}}%）
                        </div>
                    </template>
                </el-table-column>
                <el-table-column label="<spring:message code='4000_07'/>" align="center">
                    <template slot-scope="scope">
                        <div>
                            <el-button size="mini" round type="danger" @click="openDetail(scope.row.id)"><spring:message code="auto_655"/></el-button>
                        </div>
                    </template>
                </el-table-column>
            </el-table>
		</div>

	</form>


<script type="text/javascript">

	var detailVue = null;
    var parentId = null

	$(function () {
        parentId = GetRequest()["id"];
        var langStr = getLangCode();
        if (langStr === "EN") {
            ELEMENT.locale(ELEMENT.lang.en);
        }
		detailVue = new Vue({
			el: "#projectDetailDom",
			data() {
				return { 
					info:{}
				};
            },
            mounted() {
                this.getInfo()
            },
			methods: {
				getInfo(){
                    let _this = this 
                    PostRequest( "/mainFrame/trainWeb/cert/getTalentTrainStatistic", function (res) {
                        _this.info = res
					}, { id:parentId});
                },
                getRowClassName(row, index) {
                    console.log('row',row, index);
                    // 判断当前行索引是否为偶数
                    if (row.rowIndex % 2 === 0) {
                        return 'even-row';
                    } else {
                        return 'odd-row';
                    }
                },
                openDetail(id){
                    console.log('id',id);
                    openStudyPctProcess(function () {
                        
                    },{id})
                }

			},
			
		});


	

	});
</script>
</body>

</html>