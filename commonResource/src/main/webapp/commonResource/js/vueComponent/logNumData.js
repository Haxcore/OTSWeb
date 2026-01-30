// 帮助说明模块
Vue.component('lognum-data', {
	props:{
		
	},
	data: function() {
		return {
            visibleOpen: true,
            allData: [{
                key:'dayUpcoming',
                name: getLanguage("y_0086"),
                num: 0,
            },
            {
                key:'weekUpcoming',
                name: getLanguage("y_0087"),
                num: 0,
            },
            {
                key:'monthUpcoming',
                name: getLanguage("y_0088"),
                num: 0,
            },
            {
                key:'allUpcoming',
                name: getLanguage("y_0212"),
                num: 0,
            },
            // {
            //     key:'courseUpcoming',
            //     name: getLanguage("y_0077"),
            //     num: 0,
            // },
            // {
            //     key:'examinationUpcoming',
            //     name: getLanguage("y_0078"),
            //     num: 0,
            // },
            // {
            //     key:'questionnaireUpcoming',
            //     name: getLanguage("y_0098"),
            //     num: 0,
            // },
            // {
            //     key:'trainClassUpcoming',
            //     name:getLanguage("y_0079"),
            //     num: 0,
            // },
            // {
            //     key:'studyGroupUpcoming',
            //     name: getLanguage("y_0080"),
            //     num: 0,
            // },
            // {
            //     key:'techTalentPlanUpcoming',
            //     name: getLanguage("y_0081"),
            //     num: 0,
            // }
        ],
			data: [],
            detail: [],
            clickLeftid: '',
            searchValue: '',
            pageSize: 10, 
            page: 1,
            total:0,
            lang:{
                keyWords:getLanguage('z_0749'),
                msgCenter:getLanguage('z_0748'),
                name:getLanguage('4000_42'),
                code:getLanguage('auto_1200'),
                creater:getLanguage('auto_1201'),
                creattime:getLanguage('4000_05'),
            }
		}
	},
	template: `<div class="logNumData">
        <el-dialog :title="lang.msgCenter"
            v-bind:visible="visibleOpen"
            width="56%"
            v-bind:before-close="handleClose"
            >
            <div class="logNum_dialogContent">
                <div class="logNum_dialog_Left">
                    
                    <div class="logNumDialogLeftTreeAll">
                        <div v-for="(item,i) in data" :key="item.id" :class="[clickLeftid == item.key?'logNumDialogLeftTreeClick':'logNumDialogLeftTree']"
                            @click="clickLeftItem(item)">
                            <img src="/mainFrame/mainFrame/images/avatar.png" width="20" height="20"/>
                            <div class="log_num_dialog_left_item_name">{{item.name}}</div>
                            <div class="log_num_dialog_left_item_num" :title="item.num">{{item.num}}</div>
                        </div>
                    </div>
                </div>
                <div class="logNum_dialog_Right">
                    <el-table height="500" :data="detail" :row-class-name="getRowClassName" :header-cell-style="{backgroundColor:'#999999',color:'#fff'}" border>
                        <el-table-column prop="pendingName" :label="lang.name" width="200" show-overflow-tooltip></el-table-column>
                        <el-table-column prop="id" :label="lang.code" width="200" show-overflow-tooltip>
                            <template slot-scope="scope">
								<span style="color: #337ab7;text-decoration: underline;cursor: pointer" :type="scope.row.calss" @click="goDetail(scope.row)">{{scope.row.id}}</span>
							</template>
                        </el-table-column>
                        <el-table-column prop="postUsername" :label="lang.creater" width="120" show-overflow-tooltip></el-table-column>
                        <el-table-column prop="createTime" :label="lang.creattime" show-overflow-tooltip></el-table-column>
                    </el-table>
                    <el-pagination style="margin-top: 10px;display: flex;justify-content: flex-end;" 
                        ref="myPagination"
						@size-change="handleSizeChange" 
						@current-change="handleCurrentChange"
						:current-page="page"
						:page-sizes="[10,20,30]"
						:page-size="pageSize"
						layout="total, sizes, prev, pager, next, jumper"
						:total="total">
					</el-pagination>
                </div>
            </div>
        </el-dialog>
	</div>`, 

	mounted() {
        this.fetchData()

	},
	destroyed() {
		console.log('销毁？')
	},
	watch: {
		visibleOpen(val){
            if(val){
                ShowLoading()
                let _this = this
                PostRequest("/mainFrame/trainWeb/getMessageCount",(response)=>{
                    let list = [..._this.allData]
                    list.forEach(item=>{
                        item.num = response[item.key]
                        return item
                    })
                    _this.allData = list
                    _this.data = list
                    if(_this.clickLeftid == '' || !response[_this.clickLeftid]){
                        _this.clickLeftItem(list[0])
                    }
                    if(response[_this.clickLeftid]){
                        _this.clickLeftItem({key: _this.clickLeftid})
                    }
                    
                    HidenLoading()
                },null,false)
            }
        }
	},
	methods: {
        fetchData(){
            let _this = this
            ShowLoading()
            PostRequest("/mainFrame/trainWeb/getMessageCount",(response)=>{
                let list = [..._this.allData]
                list.forEach(item=>{
                    item.num = response[item.key]
                    return item
                })
                _this.allData = list
                _this.data = list
                _this.clickLeftid = list[0]?.key
                HidenLoading()
            },null,false)
        },
        handleSizeChange(val){
            this.pageSize = val
            this.clickLeftItem({key: this.clickLeftid})
        },
        handleCurrentChange(val){
            this.page = val
            this.clickLeftItem({key: this.clickLeftid})
        },
        getRowClassName(row, index) {
            // 判断当前行索引是否为偶数
            if (row.rowIndex % 2 === 0) {
                return 'even-row-messagetip';
            } else {
                return 'odd-row-messagetip';
            }
        },
        goDetail(row){
            let txt ="<span type='" + row.class + "' tableid= " +row.id + " ></span>";
            let _this = this
            window.top.openTable(txt,function() {
                initLogoDataNum('update_header')
            })
            _this.visibleOpen = false
            
        },
        
        handleClose(){
            this.visibleOpen = false
        },
        clickLeftItem(item){
            this.clickLeftid = item.key
            let _this =this
            PostRequest("/mainFrame/trainWeb/getMessageList",(response)=>{
                _this.detail = response.data
                _this.total = response.total
            },{
                page: _this.page,
                rows: _this.pageSize,
                type: item.key
            })
        },
        searchLeftData(data){
            let list = []
            this.allData.forEach(item=>{
                if(item.name.indexOf(data)>-1){
                    list.push(item)
                }
            })
            this.data = list
        },
        searchInput(data){
            this.searchValue = data
        }
	},
	
})

