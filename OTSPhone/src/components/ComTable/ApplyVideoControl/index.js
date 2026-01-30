
import { List, InputItem, ActionSheet, TextareaItem, NavBar, Icon, Drawer ,Tabs} from "antd-mobile";
import { sGet, IsNull,getLanguage, PostUploadFile } from "../../../util/request";
import FileInputItem from "../../FileInputItem";
import OperAreaCom from "../OperaCom";
import SimpleTableOper from "../TableOper";
import cloneDeep from "lodash/cloneDeep";

import "./index.less"
import OperaResultCom from "../OperaResultCom";
import SelectEmployee from "../../AccordionDialog/SelectEmployees";
import TableHistory from "../OperaHistory";
import { ToastFunc } from "../../../util";
import Jroll from "../../../components/Jroll";
import SelectVideoTree from "../../AccordionDialog/SelectTree";
import { FormattedMessage,injectIntl  } from 'react-intl';

//视频申请表
class ApplyVideoControl extends SimpleTableOper {

    ApplyVideoInit = () => {
        this.init();

    }

    fieldvaludchange = (id) => {
    }

    initctrlstateinner = (data) => {
        // this.ApplyVideo_tableoper.canedit = false;
    }

    getApplyEmployeeCtrlID = () => {
        return "editApplyName";
    }

    //申请部门IDW
    getApplyDepCtrlID = () => {
        return "ApplyVideo_ApplyDepName";
    }


    dataIsVaild = () => {//数据合法性验证
        const { p_fileupload } = this.state;


        //判断文件是否为空
        if (IsNull(p_fileupload.editable) || p_fileupload.editable !== true) {//不可编辑文件上传项时，不做判断是否为空
            return true;
        }

        if (IsNull(p_fileupload.data) && IsNull(p_fileupload.fileURL)) {
             ToastFunc({type:"info",content:getLanguage("auto_2528")});
            return false;//验证失败标识
        }
        return true;
    }

    getInitTimeID = () => {
        return "ApplyVideo_InitData";
    }

    otherresize = () => {
    }

    canCloseDlg = () => {
        return false;
    }

    gethislogparentid = () => {
        return "ApplyVideo_hislogarea";
    }
    gethislogtableid = () => {
        return "ApplyVideohislogtable";
    }

    checkotherdata = () => {
    }

    getTabledata = async () => {
        //上传文件
        const { p_fileupload, editStyle, editCode, editName, editType, editQuerydesc, editApplyName, ApplyVideo_TextBox_Reason } = this.state;

        let formData = new FormData();
        formData.append("fromFile", p_fileupload.data);
        formData.append("type", "9");
        let Data = null;
        let fileURL = null;

        if (!IsNull(p_fileupload.fileURL)) {//编辑已存在的申请单，文件已上传
            fileURL = p_fileupload.fileURL;//文件相对路径

        } else if (!IsNull(p_fileupload.data)) {//是否需本地上传文件

            let fileData = await PostUploadFile("trainWeb/uploadVideoFile", formData);
            if (fileData.data.result === 'Failed') {
                ToastFunc({type:"info",content: fileData.data.param});

                return 'CheckFalseTag';
            } else if (fileData.data.result === 'success') {
                fileURL = fileData.data.param;//文件相对路径
                let newFileUpload = cloneDeep(p_fileupload);
                newFileUpload.fileURL = fileURL;
                this.setState({ p_fileupload: newFileUpload });
            }
        }

        //test   传入部门假数据
        let param = {
            "styleName": editStyle.value,
            "styleId": editStyle.editStyleid,
            "code": editCode.value,
            "name": editName.value,
            "type": editType.optionsValue,
            "fileUrl": fileURL,
            "fileName": p_fileupload.fileName,
            "remark": editQuerydesc.value,
            "applyId": sGet("_employeenameid"),//editApplyName.editApplyNameid,
            "applyName": sGet("_employeename")//editApplyName.value
        };
        Data = {
            "applyId": sGet("_employeenameid"),//editApplyName.editApplyNameid,
            "items": JSON.stringify(param),
            "remark": ApplyVideo_TextBox_Reason.value
        };

        return Data;
    }

    getEmployeeID = () => {
        return "ApplyVideo_EmployeeName";
    }

    getDepNameID = () => {
        return "ApplyVideo_DepName";
    }

    clearTable = () => {

        this.InitTableInner(this.initdata);
    }

    resizeDlg = () => {
        // document.querySelector("#" + this.ID).dialog("option", "width", getClientWidth() - 100);

        // //$('#ApplyVideo_listtable').setGridWidth(getClientWidth() - 140);
        // this.TableHisLog.resizeHislogTable(
        //     "ApplyVideohislogarea", "ApplyVideohislogtable",
        //     getClientWidth() - 140);
    }

    getVaildGroupName = () => {
        return "ApplyVideo_needcheck";
    }

    //设置表单数据
    getCreateEmployeeID = () => {
        return "ApplyVideo_EmployeeName";
    }

    getCreateEmployeeDepID = () => {
        return "ApplyVideo_DepName";
    }

    getEmployeeHiddenID = () => {
        return "ApplyVideo_EmployeeNameid";
    }

    InitTableInner = (data) => {
    }

    InitMenuState = (data) => {
    }

    getMenuItem = () => {
    }

    MenuSelectCallback = (selectmenuid) => {
    }

    InitTable = (data) => {
        const { intl } = this.props;

        this.InitTableInner(data);
        let d = data["items"];

        if (!IsNull(d)) {

            const { editApplyName, editStyle, editCode, editName, editType, p_fileupload, editQuerydesc,ApplyVideo_TextBox_Reason } = this.state;

            let neditApplyName = cloneDeep(editApplyName);
            neditApplyName.value = d.applyName;
            neditApplyName.editApplyNameid = d.applyId;
            this.setState({ editApplyName: neditApplyName });

            let neditStyle = cloneDeep(editStyle);
            neditStyle.value = d.styleName;
            neditStyle.editStyleid = d.styleId;
            this.setState({ editStyle: neditStyle });

            let neditCode = cloneDeep(editCode);
            neditCode.value = d.code;
            this.setState({ editCode: neditCode });

            let neditName = cloneDeep(editName);
            neditName.value = d.name;
            this.setState({ editName: neditName });

            let neditType = cloneDeep(editType);
            neditType.optionsValue = d.type;
            neditType.value = intl.formatMessage({ id: 'course.video' });
            this.setState({ editType: neditType });//需要设置optionsValue

            let np_fileupload = cloneDeep(p_fileupload);
            np_fileupload.fileName = d.fileName;
            np_fileupload.fileURL = d.fileUrl;
            this.setState({ p_fileupload: np_fileupload });

            let neditQuerydesc = cloneDeep(editQuerydesc);
            neditQuerydesc.value = d.remark;
            this.setState({ editQuerydesc: neditQuerydesc });

            let nApplyVideo_TextBox_Reason = cloneDeep(ApplyVideo_TextBox_Reason);
            nApplyVideo_TextBox_Reason.value = data.remark;
            this.setState({ ApplyVideo_TextBox_Reason: nApplyVideo_TextBox_Reason });

        }

    }

    openApplyVideoDlgInner = (option) => {
        if (!this.g_ApplyVideoInit_IsInit) {
            this.g_ApplyVideoInit_IsInit = true;
            this.ApplyVideoInit();
        }

        option["tabletype"] = "ApplyVideoTable";

        this.open(option);

    }

    setFile = (fileName) => {

    }

    //下载文件包含下载按钮，用于已经上传的文件
    setFileContainDownBtn = (fileName) => {

    }

    delCefFile = () => {

    }

    downCefFile = () => {

    }

    uploadVideoFile = () => {

    }

    constructor(props) {
        super(props, props.options.tableid);

        this.options = props.options;
        //this.SimpleTableOper = new SimpleTableOper();
        this.ApplyVideo_tableoper = null;
        this.lastsel = null;
        this.g_ApplyVideoInit_IsInit = false;

        //重写父类中的方法
        this.preViewCallback = null;

        this.state = {
            ...this.state,

            editApplyName: {//申请人
                value: "",
                editApplyNameid: "",//申请人id
                editable: false,
                placeholder: sGet("0000_clickselect"),
                onClick: () => { this.clicker("editApplyName") },
                title: sGet("auto_1518"),
            },
            editStyle: {
                value: "",
                editStyleid: "",
                editable: true,
                placeholder: sGet("0000_clickselect"),
                onClick: () => { this.clicker("editStyle") },
                title: sGet("auto_1667"),
            },
            editCode: {
                value: "",
                editable: false,
                placeholder: sGet("auto_1546"),
                onChange: (v) => {
                    let neditcode = cloneDeep(this.state.editCode);
                    neditcode.value = v;
                    this.setState({ editCode: neditcode });
                },
                title: sGet("auto_638"),
            },
            editName: {
                value: "",
                editable: true,
                placeholder: props.intl.formatMessage({ id: 'tip.plzEnter' }),
                onChange: (v) => {
                    let neditName = cloneDeep(this.state.editName);
                    neditName.value = v;
                    this.setState({ editName: neditName });
                },
                title: sGet("4000_42"),
            },
            editType: {
                value: "",
                optionsValue: "",
                editTypeid: "",
                editable: false,
                placeholder: sGet("auto_626"),
                onClick: () => {

                    const btnOptions = [sGet("videotask"), props.intl.formatMessage({ id: 'btn.delete' }), props.intl.formatMessage({ id: 'btn.cancle' })];
                    const btnOptionsValue = [5];
                    ActionSheet.showActionSheetWithOptions({
                        options: btnOptions,
                        cancelButtonIndex: btnOptions.length - 1,
                        destructiveButtonIndex: btnOptions.length - 2,
                        maskClosable: true,
                        "data-seed": 'videoTypeId',

                    },

                        (index) => {
                            let neditType = cloneDeep(this.state.editType);
                            if (index < btnOptions.length - 2) {//选择数据
                                neditType.value = btnOptions[index];
                                neditType.optionsValue = btnOptionsValue[index];
                            } else if (index === btnOptions.length - 2) {//删除
                                neditType.value = '';
                                neditType.optionsValue = '';
                            }
                            this.setState({ editType: neditType });

                        });
                },
                title: sGet("0000_root"),
            },
            p_fileupload: {
                data: "",
                fileName: "",
                fileURL: "",//表示文件在服务中存储的相对路径
                placeholder: sGet("auto_1531"),
                editable: false,
                onChange: (file, fileName) => {
                    let nep_fileupload = cloneDeep(this.state.p_fileupload);
                    nep_fileupload.fileName = fileName;
                    nep_fileupload.data = file;
                    nep_fileupload.fileURL = "";//修改文件，则原先文件的url需要清空
                    this.setState({ p_fileupload: nep_fileupload });
                },
                title: sGet("auto_1668"),
            },
            editQuerydesc: {
                value: "",
                editable: false,
                onChange: (v) => {
                    let neditQuerydesc = cloneDeep(this.state.editQuerydesc);
                    neditQuerydesc.value = v;
                    this.setState({ editQuerydesc: neditQuerydesc });
                },
                title: sGet("auto_1669"),
            },
            ApplyVideo_TextBox_Reason: {
                value: "",
                editable: false,
                onChange: (v) => {
                    let nApplyVideo_TextBox_Reason = cloneDeep(this.state.ApplyVideo_TextBox_Reason);
                    nApplyVideo_TextBox_Reason.value = v;
                    this.setState({ ApplyVideo_TextBox_Reason: nApplyVideo_TextBox_Reason });
                },
                title: sGet("auto_1600"),
            },
            openDraw: true,//抽屉结构
            height: null,
            scrollRef:"",
            scrollY:"",
        };

        //所有组件的配置
        this.comConfigs = {
            "ApplyVideo_EmployeeName": {
                editable: false,
                title: sGet("auto_1517")
            },
            "ApplyVideo_DepName": {
                editable: false,
                title: sGet("auto_1521")
            },
            "ApplyVideo_InitData": {
                editable: false,
                title: sGet("auto_1522")
            },

        }

        this.pagerConfigs = [
            {
                type: "List",
                key: "list_h1",
                data:
                    [
                        {
                            type: "InputItem",
                            key: "ApplyVideo_EmployeeName",
                            from: "comConfigs",
                            value: "createemployeename"
                        },
                        {
                            type: "InputItem",
                            key: "ApplyVideo_DepName",
                            from: "comConfigs",
                            value: "createemployeedepname",
                        },
                        {
                            type: "InputItem",
                            key: "ApplyVideo_InitData",
                            from: "comConfigs",
                            value: "tableinittime",
                        }
                    ]
            },
            {
                type: "List",
                key: "list_h2",
                data:
                    [
                        {
                            type: "InputItem",
                            key: "editApplyName",
                            need: true,//是否必填
                            clickable: true,//是否绑定click事件
                            onChangeable: false,//是否绑定onchange事件
                            editable: false,
                        },
                        {
                            type: "InputItem",
                            key: "editStyle",
                            need: true,//是否必填
                            clickable: true,
                            onChangeable: false,
                            editable: false,
                        },
                        {
                            type: "InputItem",
                            key: "editCode",
                            need: false,//是否必填
                            clickable: false,
                            onChangeable: true,
                            editable: false,
                        },
                        {
                            type: "InputItem",
                            key: "editName",
                            need: true,//是否必填
                            clickable: false,
                            onChangeable: true,
                            editable: false,
                        },
                        {
                            type: "InputItem",
                            key: "editType",
                            need: true,//是否必填
                            clickable: true,
                            onChangeable: false,
                            editable: false,
                        },
                        {
                            type: "FileInputItem",
                            key: "p_fileupload",
                            clickText: "点击选择",
                            need: true,//是否必填
                            editable: false,
                        },
                        {
                            type: "TextareaItem",
                            key: "editQuerydesc",
                            rows: "3",
                            count: "200",
                            need: true,//是否必填
                            editable: false,
                        },
                        {
                            type: "TextareaItem",
                            key: "ApplyVideo_TextBox_Reason",
                            rows: "3",
                            count: "200",
                            need: true,//是否必填
                            editable: false,
                        },

                    ]
            },
        ];

    }

    selectFile = () => {
        debugger
    }


    clicker = (obj) => {
        // const that = this;
        // if (obj === 'editApplyName') {
        //     const { editApplyName } = that.state.editApplyName;
        //     let neditApplyName = cloneDeep(editApplyName);
        //     neditApplyName.value = "申请人";
        //     this.setState({ editApplyName: neditApplyName });
        //     console.log(this.state.editApplyName.value);

        // } else if (obj === 'editStyle') {
        //     const { editStyle } = that.state.editStyle;
        //     let neditStyle = cloneDeep(editStyle);
        //     neditStyle.value = "类别";
        //     this.setState({ editStyle: neditStyle });
        //     console.log(this.state.editStyle.value);

        // }

    }

    //改变抽屉结构的状态
    changeDraw = (bobj) => {
        this.setState({ openDraw: bobj });

    }

    //获取组件中操作的相关状态
    getOperState = () => {
        return {
            oper_sub: this.state.oper_sub,
            oper_argee: this.state.oper_argee,
            oper_disagree: this.state.oper_disagree,
            oper_check: this.state.oper_check,
            oper_delete: this.state.oper_delete,
            oper_save: this.state.oper_save,
            oper_reagree: this.state.oper_reagree,
        };
    }

    componentDidMount() {
        console.log("componentDidUpdate");
        this.openApplyVideoDlgInner(this.options);

        const { mode }=this.props.options;
        if( mode !== 0){
            const height = document.documentElement.clientHeight
            - document.querySelector(".header").offsetHeight
            - document.querySelector(".am-tabs-tab-bar-wrap").offsetHeight
            -document.querySelector(".footer").offsetHeight;
            this.setState({ height: height });
        } 

    }

    getFromPage = () => {
        const height=document.documentElement.clientHeight - 92;
         
        return (<Jroll  scrollY={true} height={`${height}px`} onRef={(e)=>{ this.setState({ scrollRef:e})}}
           >
            {/* <div className="coursNoteDetail" style={{ width: "100%", margin: "0px", padding: "0px", borderWidth: "0px !important" }}></div> */}
            <legend>
                <span id="ApplyVideoTable_title"></span><span className="TableNo"></span>
                <span className="hasBalance"></span>
            </legend>
            {
                this.pagerConfigs.map((_e, _i) => {

                    let item = _e.data.map((s, index) => {

                        if (s.from === "comConfigs") {
                            return <InputItem key={s.key} editable={this.comConfigs[s.key].editable} value={this.state[s.value]}>{this.comConfigs[s.key].title}</InputItem>;

                        } else if (s.type === 'InputItem') {
                            return <InputItem key={s.key} editable={this.state[s.key].editable} placeholder={this.state[s.key].placeholder} onClick={(v) => { if (this.state[s.key].editable) { if(this.state[s.key].onClick) this.state[s.key].onClick(v) } }} onChange={(v) => { if (this.state[s.key].editable) { if(this.state[s.key].onChange)this.state[s.key].onChange(v) } }} value={this.state[s.key].value}>
                                {this.state[s.key].title}{s.need ? <span className="red1">*</span> : ""}</InputItem>
                        } else if (s.type === 'FileInputItem') {
                             
                            return <FileInputItem key={`video_${s.key}`} innerKey={s.key} title={this.state[s.key].title} clickText={s.clickText} mustDo={s.need} changeCallback={this.state[s.key].onChange} fname={this.state[s.key].fileName} clickable={this.state[s.key].editable} />
                        } else if (s.type === 'TextareaItem') {
                            return <TextareaItem key={s.key} title={this.state[s.key].title}
                                rows={s.rows}
                                count={s.count}
                                maxLength={s.count}
                                editable={this.state[s.key].editable}
                                onChange={(v) => this.state[s.key].onChange(v)}
                                value={this.state[s.key].value}
                                className={`textareaItem-${s.key}`}

                                onFocus={()=>{
                                    const {scrollRef}=this.state;
                                    if(scrollRef){
                                        this.setState({scrollY:scrollRef.y});
                                        scrollRef.scrollToElement(".textareaItem-"+s.key);
                                    }
                               }}
                               onBlur={()=>{
                                const {scrollRef,scrollY}=this.state;
                                  if(scrollRef){
                                     scrollRef.scrollTo(0, scrollY);
                                 }
                               }}

                            />
                        } else {
                            return ""
                        }
                    })
                    return <List key={_e.key}> {item}</List>

                })
            }
            <div style={{"height": "500px"}}></div>
        </Jroll>);
    }

    render() {
        const {getOperState}=this;
        const {height}=this.state;
        const {mode,tableid,tabletype,callback}=this.props.options;
        const sider = (
            <div className="ApplyVideoControlForm">

                <div className="header">
                    <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {
                        if (callback) {
                            callback()
                        }
                        else {
                            this.props.history.push(`/application/workFlow/newForm`)
                        }
                    }
                    } >
                        {this.props.intl.formatMessage({ id: 'train.vedioEG' })}{tableid}
                    </NavBar>
                </div>
                <div className="content" key="ApplyVideoTable" title={sGet("ApplyVideoTable")}>
                <div className="table-cotent" style={{height:"100%"}}>
                       
                        {
                            mode === 0 ?
                                <div>
                                    {this.getFromPage()}
                                </div> :

                                <Tabs tabs={this.bases} initialPage={0} animated={false} useOnPan={false} swipeable={false}>
                                    {
                                        this.getFromPage()
                                    }

                                    <div className="rateDetailList" key={`trainVideoControl_rateDetailList`}>
                                        {
                                            height && tableid && tabletype ?
                                                <TableHistory {...this.props} tableid={tableid} height={height} tableType={tabletype} />
                                                : ""
                                        }
                                    </div>
                                </Tabs>
                        }
                   
                    </div>


                </div>
                <div className="footer">
                    <OperAreaCom
                        getOperState={getOperState}
                        key="ApplyVideoControlOper"
                        onClickBtn={this.radioClickOper} />

                </div>


            </div>
        );


        const { openDraw, oper_clicked,dialogTyle,callBackFun,videoDlgCallBackFun,dialogTitle} = this.state;
        const { okClickOper, changeDraw} = this;   

        return (
            <Drawer
                className="myDrawer"
                enableDragHandle
                contentStyle={{ color: "#A6A6A6", textAlign: "center" }}
                position="bottom"
                transitions={false}
                open={openDraw}
                sidebar={sider}
                sidebarStyle={{ backgroundColor: "white" }}
            >
                <OperaResultCom type={oper_clicked} changeDraw={changeDraw} okClickOper={okClickOper} showable={dialogTyle === 'OperaResultCom'}></OperaResultCom>
               {dialogTyle === 'SelectEmployee' ? <SelectEmployee dialogCallback={callBackFun.okfunction} dialogBack={callBackFun.cancelfunction} dialogTitle={dialogTitle} showable={dialogTyle === 'SelectEmployee'}/>:""}

               {dialogTyle === 'SelectVideoTree' ? <SelectVideoTree dialogCallback={videoDlgCallBackFun.okfunction} dialogBack={videoDlgCallBackFun.cancelfunction} dialogTitle={dialogTitle} showable={dialogTyle === 'SelectVideoTree'}/>:""}

            </Drawer>
        );
    }

}

export default injectIntl(ApplyVideoControl);