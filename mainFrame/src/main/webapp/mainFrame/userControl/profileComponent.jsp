<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<style>
.el-input__icon{
    line-height: 32px !important;
}
</style>
<body>

<form>
    <!-- 表格模板 -->
    <template id="tabletemplete"> 
        <ul class="content">
            <el-table :data="commonList" style="width: 100%" 
                :header-cell-style="{backgroundColor:'#f2f2f2'}"
                @selection-change="handleSelectionChange" >
                <el-table-column v-if="type === 'job'|| type ==='professional'" type="selection"></el-table-column>
                <el-table-column v-for="(item,_index) in labellist" :key="_index" :label="item.label" show-overflow-tooltip v-if="item.type !=='hidden'">
                    <template slot-scope="scope">
                        <span class="pointer"
                            v-if="type==='degree' && _index ===12"
                            @click="createFileElements( scope.row.cell[12], scope.row.cell[19]);"
                        >{{scope.row.cell[_index+1]}}</span>

                        <span class="pointer"
                            v-else-if="type==='degree' && _index ===13"
                            @click="createFileElements( scope.row.cell[14], scope.row.cell[21]);"
                        >{{scope.row.cell[_index+1]}}</span>

                        <span class="pointer"
                            v-else-if="type==='honor' && _index ===6"
                            @click="createFileElements( scope.row.cell[7], scope.row.cell[8]);"
                        >{{scope.row.cell[_index+1]}}</span>

                        <span class="pointer"
                            v-else-if="type==='job' && _index ===12"
                            @click="createFileElements( scope.row.cell[16], scope.row.cell[13]);"
                        >{{scope.row.cell[16]}}</span>

                        <span class="pointer"
                            v-else-if="type==='professional' && _index ===12"
                            @click="createFileElements( scope.row.cell[16], scope.row.cell[13]);"
                        >{{scope.row.cell[16]}}</span>

                        <button  class="btn btn-primary btn-sm"  type='button' 
                            v-else-if="type==='certificate' && _index ===6"
                            @click="openPessonalCerts( scope.row.cell[0]);">{{lang.text1}}</button>
                        
                        <span v-else>{{scope.row.cell[_index+1]}}</span>

                    </template>
                </el-table-column>
            </el-table>
            <el-pagination style="margin-top: 15px;display: flex;justify-content: flex-end;" 
                @size-change="handleSizeChange" 
                @current-change="handleCurrentChange"
                :current-page="pageIndex"
                :page-sizes="[10,20,30,40]"
                :page-size="pageSize"
                layout="total, sizes, prev, pager, next, jumper"
                :total="total">
            </el-pagination>
        </ul>
    </template>


     <!-- 技能图谱 -->
    <template id="skillMatrix"> 
        <div>
            <el-form ref="myForm" :model="formData" :rules="formRules" label-width="120px" inline style="margin: -50px 0 20px 185px;">
                <el-form-item :label="lang.text1" prop="id">
                    <div @click="openTable()">
                        <el-input v-model="formData.name" readonly :placeholder="lang.text2" >
                            <template #append>
                               <img src="/mainFrame/trainWeb/img/select_icon.svg" alt="" width="18">
                            </template>
                        </el-input>
                    </div>

                </el-form-item>
            </el-form>
            <el-tabs v-model="activeNames">
                <el-tab-pane :label="item.name" :name="item.id" v-for="(item,index) in skillList" :key="item.id">
                    <div v-if="item.roundArray.length" v-cloak>
                        <div class="single_round" v-for="(round,indey) in item.roundArray" :key="round.id">
                            <div class="single_round_top">
                                <span class="round_name">{{round.name}}</span>
                                <span v-for="(image,i) in round.taskArray" :key="i">
                                    <img v-if="image.has" src="/mainFrame/commonResource/images/badge.svg" :alt="lang.text3" width="24" >
                                    <img v-else src="/mainFrame/commonResource/images/undobadge.svg" :alt="lang.text3" width="24" >
                                </span>
                                <!-- <img v-if="round.finished" src="/mainFrame/commonResource/images/getCert.svg" alt="" width="24">
                                <img v-if="!round.finished" src="/mainFrame/commonResource/images/undoCert.svg" alt="" width="24"> -->
                            </div>
                            <div class="single_round_nav">
                                <div class="round_randam">
                                   <canvas v-if="round.taskArray.length >2" class="canvasDom" :id="'radarChart'+round.id"></canvas>
                                   <div v-else class="progressLower" style="width: 100%;">
                                       <div v-for="(per,y) in round.taskArray" :key="y" style="width: 40%;">
                                            <el-progress 
                                                type="circle"
                                                :color="per.type == lang.text4 ?'#3a63f3':per.type == lang.text5 ?'#1dc88c':'#f5d591'"
                                                :stroke-width="strokec"
                                                :percentage="per.process"
                                            ></el-progress>
                                            <div class="task_name" style="text-align:center;width:65% !important">{{per.name}}</div>
                                       </div>
                                       
                                   </div>
                                </div>
                                <div class="round_right">
                                    <div v-if="round.taskArray.length" class="round_right">
                                        <div v-for="(card,indez) in round.taskArray" :key="card.id" :class="['single_card', { 'type0': card.type == lang.text4 },{ 'type1': card.type == lang.text5 },{ 'type2': card.type == lang.text6 }]">
                                            <div class="task_name">{{card.name}}</div>
                                            <div class="round_rate">
                                                <span>{{lang.text7}}</span>
                                                <el-progress :percentage="card.process" :stroke-width="stroke" ></el-progress>
                                            </div>
                                        </div>
                                    </div>
                                    <div  v-else style="display: flex;justify-content: center;">
                                        <div>
                                            <img src="/mainFrame/commonResource/images/kong.svg" alt="" width="100" style="opacity: 0.3;">
                                            <div style="text-align: center; font-size: 14px;color:#b1adad">{{lang.text8}}</div>
                                        </div>
                                    </div>
                                    
                                </div>
                            </div>
                       </div> 

                    </div>
                    <div v-else style="display: flex;justify-content: center;">
                        <div>
                            <img src="/mainFrame/commonResource/images/kong.svg" alt="" width="150" style="opacity: 0.3;">
                            <div style="text-align: center; font-size: 14px;color:#b1adad">{{lang.text9}}</div>
                        </div>
                    </div>
                   
                </el-tab-pane>

            </el-tabs>
            <div  v-if="!skillList.length" style="display: flex;justify-content: center;">
                <div>
                    <img src="/mainFrame/commonResource/images/kong.svg" alt="" width="150" style="opacity: 0.3;">
                    <div style="text-align: center; font-size: 14px;color:#b1adad">{{lang.text10}}</div>
                </div>
                
            </div>
        </div>
      

    </template>

</form>
    

<script type="text/javascript">

    Vue.component('rendertable'/*名字不能有大寫*/, {
        template : $('#tabletemplete').html(),
        props : ['labellist','param','type'],
        data() {
            return {
                pageIndex:1,
                pageSize:10,
                total:0,
                commonList:[],
                selectedItems: [], // 存储选中的项
                lang:{
                    text1:getLanguage("auto_1697")
                }
            }
        },
        mounted() {
            this.fetchData()
        },
        methods: {
            fetchData(){
                let _this = this
                const {url,postData} = this.param
                let _p ={...postData,rows:this.pageSize,page:this.pageIndex}
                $.ajax({
                    url : url,
                    type : "post",
                    data : _p,
                    dataType : "json",
                    traditional:true,
                    success : function(data) {
                        if(data && data.rows?.length){
                            let list = data.rows
                            _this.total = data.records
                            if(_this.type === 'degree'){
                                
                                list.map((el,index)=>{
                                    let cell = el.cell
                                    cell[7] = cell[7]==1?getLanguage('auto_676'):getLanguage('auto_677')
                                    cell[10] = cell[10]==1?getLanguage('auto_676'):getLanguage('auto_677')
                                    if(cell[12] ==0) cell[12] = getLanguage('auto_1480')
                                    if(cell[12] ==1) cell[12] = getLanguage('auto_1481')
                                    if(cell[12] ==2) cell[12] = getLanguage('auto_1482')
                                    if(cell[12] ==3) cell[12] = getLanguage('auto_1483')
                                    if(cell[12] ==4) cell[12] = getLanguage('auto_1484')
                                    if(cell[12] ==5) cell[12] = getLanguage('education_10')
                                })
                                _this.commonList = list
                            }else if(_this.type === 'train'){
                                list.map((el,index)=>{
                                    el.cell[3] = el.cell[3] ? getLanguage('z_1029') : getLanguage('z_1030')
                                })
                                _this.commonList = list
                            }else if(_this.type === 'job'){
                                list.map((el,index)=>{
                                    el.cell[7] = timeNumberToDate(el.cell[7])
                                    el.cell[9] = timeNumberToDate(el.cell[9])
                                    el.cell[10] = timeNumberToDate(el.cell[10])
                                    
                                })
                                _this.commonList = list
                            }else if(_this.type === 'professional'){
                                list.map((el,index)=>{
                                    el.cell[8] = timeNumberToDate(el.cell[8])
                                    el.cell[12] = timeNumberToDate(el.cell[12])
                                    
                                })
                                _this.commonList = list
                            }else{
                                _this.commonList = data.rows
                            }
                        }else{
                            _this.commonList = []
                        }
                    },
                    cache : false,
                    async : true,
                    error : function(e) {
                        console.error(e);
                    }
                });
            },
            handleSelectionChange(val) {
                this.selectedItems = val; // 获取选中的项
                console.log(this.selectedItems);
            },
            createFileElements(fileName, fileID) {
                if(!IsNull(fileID)){
                    window.open('/mainFrame/Organize/downloadCefFile?fileID='+fileID)
                }else{
                    return;
                }		
            },
            openPessonalCerts(){
                checkPessonalCertsFunc(id)
            },
            handleSizeChange(val){
                this.pageSize = val
                this.fetchData()
            },
            handleCurrentChange(val){
                this.pageIndex =val
                this.fetchData()
            },
            handleOper(){}
        },
    
    });


    Vue.component('skillmatrix'/*名字不能有大寫*/, {
        template : $('#skillMatrix').html(),
        props : [],
        data() {
            return {
                strokec:12,
                stroke:5,
                formData: {
                    id: '',
                    name: ''
                },
                formRules: {
                    id: [ { required: true, message: getLanguage('z_1028'), trigger: 'change' }],
                },
                activeNames:'',
                selectOptions:[],
                skillList:[],
                lang:{
                    text1:getLanguage("z_1031"),
                    text2:getLanguage("auto_626"),
                    text3:getLanguage("z_1032"),
                    text4:getLanguage("4000_30"),
                    text5:getLanguage("z_0009"),
                    text6:getLanguage("4000_00"),
                    text7:getLanguage("auto_2079"),
                    text8:getLanguage("z_1033"),
                    text9:getLanguage("z_1034"),
                    text10:getLanguage("z_1035"),
                }
            }
        },
        mounted() {
            let _this = this
            this.getOptions()
            
        },
        methods: {
            getOptions(){
                let _this = this
                PostRequest( "/mainFrame/trainWeb/cert/queryOvercomeTalentTraining", function (res) {
                    if(res.rows.length){
                        res.rows.map(el=>{
                            _this.selectOptions.push({
                                label:el.name,
                                value:el.id
                            })
                        })
                        _this.formData.id=res.rows[0].id
                        _this.formData.name=res.rows[0].cell[1]
                        _this.submitForm()
                    }
                }, {
                    querycolumn: JSON.stringify(['id','name','code','type','hasCert','startTime','endTime','creator','createtime']),
                    idcolumn: "id",
                    sidx: "createtime",
                    sord: 'desc',
                    code: '',
                    name : '',
                    rows:15,
                    page:1
                });
            },
            submitForm() {
                this.$refs.myForm.validate((valid) => {
                    if (valid) {
                        let _this = this 
                                  
                        PostRequest("/mainFrame/trainWeb/cert/queryUserTalentInfo", function (res) {
                            _this.skillList = res.studyGroupArray
                            _this.activeNames = res.studyGroupArray[0]?.id

                            _this.skillList.map((el,index)=>{
                                el.name = getLanguage('auto_1671')+(Number(index)+1)+'：'+el.name
                                el.roundArray.map(val=>{
                                    if(val.taskArray.length <=2){
                                        return
                                    }else{
                                        let id = 'radarChart'+val.id
                                        let labels=val.taskArray.map(el=>{
                                            return{
                                                text: el.name.length >7 ?( el.name.slice(0,7)+'..' ): el.name,
                                                value: el.process,
                                            }
                                            
                                        })
                                        let datas=val.taskArray.map(el=>{
                                            return el.process
                                        })
                                        setTimeout(()=>{
                                            _this.renderChart(id,labels,datas)

                                        },100)
                                    }

                                    
                                })
                            })
            


                        }, {
                            id:_this.formData.id,
                            sidx:'overTime',
                            sord:'desc',
                            token:sGet('token')
                        });
                    } else {
                        console.log('表单验证失败');
                        return false;
                    }
                });
            },
            renderChart(id,_labels,_datas){
                let radar = document.getElementById(id).getContext('2d');
                new Chart(radar,{
                        type: 'radar',
                        data: {
                            labels: _labels,
                            datasets: [
                                {
                                    label: '',
                                    borderWidth: 0,
                                    backgroundColor: 'rgba(35, 130, 255,0.34)',
                                    pointRadius: 0,
                                    data: _datas
                                }
                            ]
                        },
                        options: {
    
                            responsive: true,
                            maintainAspectRatio: false,
                            aspectRatio: 1,
                            legend: {
                                display: false
                            },
                            scale: {
                                gridLines: {
                                    circular: true,
                                },
                                angleLines: {
                                    display: true
                                },
                                pointLabels: {
                                    fontSize: 13,
                                    callback: function(context, index) {
                                        const text = context.text+'('+context.value+')'
                                        return text
                                    }
                                },
                                ticks: {
                                    display: false,//内部刻度线的值
                                    beginAtZero: true,
                                    max: 100,
                                    min: 0,
                                    stepSize: 25,
                                }
                            },
                        }
                    });

            },
            openTable(){
                let _this = this
                let url = '/mainFrame/trainWeb/cert/queryOvercomeTalentTraining'
                let	type = 'type_saftyPersonalMgr'
                let	postData = {
                    querycolumn: JSON.stringify(['id','name','code','type','hasCert','startTime','endTime','creator','createtime']),
                    idcolumn: "id",
                    sidx: "createtime",
                    sord: 'desc',
                    code: '',
                    name : '',
                }
                let	labelList=[
                    {label:'<spring:message code="y_0038" />',width:150}, 
                    {label:'<spring:message code="auto_638" />',width:100}, 
                    {label:'<spring:message code="y_0033" />',width:150}, 
                    {label:'<spring:message code="x_0079" />',width:150}, // 是否获取到证书
                    {label:'<spring:message code="0000_starttime" />',width:170}, 
                    {label:'<spring:message code="0000_endtime" />',width:170}, 
                    {label:'<spring:message code="4000_04" />',width:100}, 
                    {label:'<spring:message code="4000_05" />',width:170}, 
                                    
                ]
                let filterLbale = [
                    {label:'<spring:message code="y_0038" />',key:'name'},
                    {label:'<spring:message code="h_code" />',key:'code'},
                ]
                
                InitselectTableControl( (data)=> {
                    console.log('InitselectTableControl',data);
                    if(data.length) {
                        _this.formData.id=data[0].id
                        _this.formData.name=data[0].cell[1]
                        _this.submitForm()
                    }

                },url, type, {...postData,token:sGet('token')},labelList,filterLbale,'<spring:message code="y_0030" />','single',{})
            }
            
        },
    
    });

</script>
</body>
</html>
