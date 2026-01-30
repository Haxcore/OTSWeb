
import { List, InputItem, TextareaItem, NavBar, Icon, Drawer,Tabs } from "antd-mobile";
import { Popover } from "antd-mobile-v5";
import { sGet, IsNull, getLanguage } from "../../../util/request";
import FileInputItem from "../../FileInputItem";
import OperAreaCom from "../OperaCom";
import SimpleTableOper from "../TableOper";
import cloneDeep from "lodash/cloneDeep";
import "./index.less"
import OperaResultCom from "../OperaResultCom";
import SelectEmployee from "../../AccordionDialog/SelectEmployees";
import { Fragment } from "react";
import TableHistory from "../OperaHistory";
import SelectApplyClass from "../../AccordionDialog/SelectApplyClass";
import { ToastFunc } from "../../../util";
import { SafeArea} from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';
 
//视频申请表
class ApplyAddTrainClassTableUserControl extends SimpleTableOper {


    ApplyAddTrainClassInit = () => {
        this.init();
    }
    
    fieldvaludchange = (id)=> {
    }
    
    initctrlstateinner = (data) => {
        // this.ApplyVideo_tableoper.canedit = false;
    }

    getApplyEmployeeCtrlID = () => {
        return "ApplyAddTrainClass_ApplyEmployeeName";
    }

    //申请部门IDW
    getApplyDepCtrlID = () => {
        return "ApplyAddTrainClass_ApplyDepName";
    }


    dataIsVaild = () => {//数据合法性验证

        const { ApplyAddTrainClass_ApplyTrainClassEmployee, ApplyAddTrainClass_ApplyTrainClass} = this.state;


        if( ApplyAddTrainClass_ApplyTrainClassEmployee.editable === true  && IsNull(ApplyAddTrainClass_ApplyTrainClassEmployee.ApplyAddTrainClass_ApplyTrainClassEmployeeid)){
            ToastFunc({type:"info",content:getLanguage("auto_2528")});
            return false;//验证失败标识
        }

        if( ApplyAddTrainClass_ApplyTrainClass.editable === true  && IsNull(ApplyAddTrainClass_ApplyTrainClass.ApplyAddTrainClass_ApplyTrainClassid)){
            ToastFunc({type:"info",content:getLanguage("auto_2528")});
            return false;//验证失败标识
        }
        return true;
    }

    getInitTimeID = () => {
        return "ApplyAddTrainClass_InitData";
    }

    otherresize = () => {
    }

    canCloseDlg = () => {
        return false;
    }

    gethislogparentid = () => {
        return "ApplyAddTrainClass_hislogarea";
    }
    gethislogtableid = () => {
        return "ApplyAddTrainClasshislogtable";
    }

    checkotherdata = () => {
    }

    getTabledata = async () => {
        //上传文件
        const { ApplyAddTrainClass_ApplyTrainClassEmployee, ApplyAddTrainClass_ApplyTrainClass,ApplyAddTrainClass_TextBox_Reason } = this.state;      

        //test   传入部门假数据
        let param = {
            "ApplyClassEmployeeid":ApplyAddTrainClass_ApplyTrainClassEmployee.ApplyAddTrainClass_ApplyTrainClassEmployeeid,
            "ApplyClassid":ApplyAddTrainClass_ApplyTrainClass.ApplyAddTrainClass_ApplyTrainClassid,
			"remark": ApplyAddTrainClass_TextBox_Reason.value 
        };
        return param;
    }

    getEmployeeID = () => {
        return "ApplyAddTrainClass_EmployeeName";
    }

    getDepNameID = () => {
        return "ApplyAddTrainClass_DepName";
    }

    clearTable = () => {
        this.InitTableInner(this.initdata);
    }

    resizeDlg = () => {
    }

    getVaildGroupName = () => {
        return "ApplyAddTrainClass_needcheck";
    }

    //设置表单数据
    getCreateEmployeeID = () => {
        return "ApplyAddTrainClass_EmployeeName";
    }

    getCreateEmployeeDepID = () => {
        return "ApplyAddTrainClass_DepName";
    }

    getEmployeeHiddenID = () => {
        return "ApplyAddTrainClass_EmployeeNameid";
    }

    InitTableInner = (data) => {
         
        if (!IsNull(data)) {
            const { ApplyAddTrainClass_ApplyTrainClass, ApplyAddTrainClass_TextBox_Reason, ApplyAddTrainClass_ApplyTrainClassEmployee } = this.state;

            let nApplyAddTrainClass_TextBox_Reason = cloneDeep(ApplyAddTrainClass_TextBox_Reason);
            nApplyAddTrainClass_TextBox_Reason.value = data.remark;
            this.setState({ ApplyAddTrainClass_TextBox_Reason: nApplyAddTrainClass_TextBox_Reason });

            let nApplyAddTrainClass_ApplyTrainClassEmployee = cloneDeep(ApplyAddTrainClass_ApplyTrainClassEmployee);
            nApplyAddTrainClass_ApplyTrainClassEmployee.value = data.ApplyClassEmployee;
            nApplyAddTrainClass_ApplyTrainClassEmployee.ApplyAddTrainClass_ApplyTrainClassEmployeeid = data.ApplyClassEmployeeid;
            this.setState({ ApplyAddTrainClass_ApplyTrainClassEmployee: nApplyAddTrainClass_ApplyTrainClassEmployee });

            let nApplyAddTrainClass_ApplyTrainClass = cloneDeep(ApplyAddTrainClass_ApplyTrainClass);
            nApplyAddTrainClass_ApplyTrainClass.value = data.ApplyClass;
            nApplyAddTrainClass_ApplyTrainClass.ApplyAddTrainClass_ApplyTrainClassid = data.ApplyClassid;
            this.setState({ ApplyAddTrainClass_ApplyTrainClass: nApplyAddTrainClass_ApplyTrainClass });
        }

    }

    InitMenuState = (data) => {
    }

    getMenuItem = () => {
    }

    MenuSelectCallback = (selectmenuid) => {
    }

    InitTable = (data) => {

        const { ApplyAddTrainClass_EmployeeName, ApplyAddTrainClass_DepName, ApplyAddTrainClass_InitData } = this.state;

        let nApplyAddTrainClass_EmployeeName = cloneDeep(ApplyAddTrainClass_EmployeeName);
        nApplyAddTrainClass_EmployeeName.value = data.creater;
        this.setState({ ApplyAddTrainClass_EmployeeName: nApplyAddTrainClass_EmployeeName });

        let nApplyAddTrainClass_DepName = cloneDeep(ApplyAddTrainClass_DepName);
        nApplyAddTrainClass_DepName.value = data.createdep;
        this.setState({ ApplyAddTrainClass_DepName: nApplyAddTrainClass_DepName });

        let nApplyAddTrainClass_InitData = cloneDeep(ApplyAddTrainClass_InitData);
        nApplyAddTrainClass_InitData.value = data.inittimie;
        this.setState({ ApplyAddTrainClass_InitData: nApplyAddTrainClass_InitData });

        this.InitTableInner(data);

    }

    openApplyAddTrainClassDlgInner = (option) => {
        if (!this.g_ApplyAddTrainClassInit_IsInit) {
            this.g_ApplyAddTrainClassInit_IsInit = true;
            this.ApplyAddTrainClassInit();
        }

        option["tabletype"] = "ApplyAddTrainClass";

        this.open(option);

    }


    constructor(props) {
        super(props,props.options.tableid);

        this.options = props.options;
        this.ApplyVideo_tableoper = null;
        this.lastsel = null;
        this.g_ApplyAddTrainClassInit_IsInit = false;

        //重写父类中的方法
        this.preViewCallback = null;

        this.state = {
            ...this.state,

            ApplyAddTrainClass_EmployeeName: {//制单人
                value: "",
                ApplyAddTrainClass_EmployeeNameid: "",//制单人id
                editable: false,
                placeholder: "",
                title: sGet("auto_1517"),
            },
            ApplyAddTrainClass_DepName: {//制单部门
                value: "",
                ApplyAddTrainClass_DepNameid: "",
                editable: false,
                placeholder:"",
                title: sGet("auto_1521"),
            },
            ApplyAddTrainClass_InitData: {//制单时间
                value: "",
                editable: false,
                placeholder: "",
                title: sGet("auto_1522"),
            },
            ApplyAddTrainClass_ApplyTrainClassEmployee: {//申请人
                value: "",
                ApplyAddTrainClass_ApplyTrainClassEmployeeid:"",
                editable: false,
                placeholder: sGet("0000_clickselect"),
                onClick: () => { this.clicker("ApplyAddTrainClass_ApplyTrainClassEmployee") },
                title: sGet("auto_1518"),
            },
            ApplyAddTrainClass_ApplyTrainClass: {//申请班级
                value: "",
                ApplyAddTrainClass_ApplyTrainClassid:"",
                editable: false,
                placeholder: sGet("0000_clickselect"),
                onClick: () => { this.clicker("ApplyAddTrainClass_ApplyTrainClass") },
                title: sGet("3000_78"),
            },
            ApplyAddTrainClass_TextBox_Reason: {//备注
                value: "",
                editable: false,
                placeholder: <FormattedMessage id="tip.plzEnter" />,
                onChange: (v) => {
                    let neditName = cloneDeep(this.state.ApplyAddTrainClass_TextBox_Reason);
                    neditName.value = v;
                    this.setState({ ApplyAddTrainClass_TextBox_Reason: neditName });
                },
                title: sGet("auto_1600"),
            },
            openDraw: true,//抽屉结构
            height:null
        };

        //所有组件的配置
        this.comConfigs = {
            "ApplyAddTrainClass_EmployeeName": {
                editable: false,
                title: sGet("auto_1517")
            },
            "ApplyAddTrainClass_DepName": {
                editable: false,
                title: sGet("auto_1521")
            },
            "ApplyAddTrainClass_InitData": {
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
                            key: "ApplyAddTrainClass_EmployeeName",
                            from: "comConfigs",
                            value: "createemployeename"
                        },
                        {
                            type: "InputItem",
                            key: "ApplyAddTrainClass_DepName",
                            from: "comConfigs",
                            value: "createemployeedepname",
                        },
                        {
                            type: "InputItem",
                            key: "ApplyAddTrainClass_InitData",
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
                            key: "ApplyAddTrainClass_ApplyTrainClassEmployee",
                            need: true,//是否必填
                            clickable: false,//是否绑定click事件
                            onChangeable: false,//是否绑定onchange事件
                            editable:false
                        },
                        {
                            type: "InputItem",
                            key: "ApplyAddTrainClass_ApplyTrainClass",
                            need: true,//是否必填
                            clickable: false,
                            onChangeable: false,
                            editable:false
                        },
                        
                        {
                            type: "TextareaItem",
                            key: "ApplyAddTrainClass_TextBox_Reason",
                            rows: "3",
                            count: "200",
                            need: true,//是否必填
                        },

                    ]
            },
        ];

        

    }



    clicker = (obj) => {
        // const that = this;
        // console.log("2256");
        // if (obj === 'ApplyAddTrainClass_ApplyTrainClassEmployee') {
        //     debugger
        //     const { editApplyName } = that.state.ApplyAddTrainClass_ApplyTrainClassEmployee;
        //     let neditApplyName = cloneDeep(editApplyName);
        //     neditApplyName.value = "申请人";
        //     this.setState({ ApplyAddTrainClass_ApplyTrainClassEmployee: neditApplyName });
        //     console.log(this.state.ApplyAddTrainClass_ApplyTrainClassEmployee.value);
        // }

    }


    getFromPage = () => {
        return (<div style={{ width: "100%", margin: "0px", padding: "0px", borderWidth: "0px !important" }} className="formInputDiv">
            <legend>
                <span id="ApplyAddTrainClassTable_title"></span><span className="TableNo"></span>
                <span className="hasBalance"></span>
            </legend>
            {
                this.pagerConfigs.map((_e, _i) => {
                    let item = _e.data.map((s, index) => {

                        if (s.from === "comConfigs") {
                            return <Popover content={this.comConfigs[s.key].title} placement="top-start" trigger="click">
                                <InputItem key={s.key} editable={this.comConfigs[s.key].editable} value={this.state[s.value]}>{this.comConfigs[s.key].title}</InputItem></Popover>
                        } else if (s.type === 'InputItem') {
                            return <InputItem key={s.key} editable={s.editable} placeholder={this.state[s.key].placeholder} onClick={(v) => { if (this.state[s.key].editable) { if(this.state[s.key].onClick)this.state[s.key].onClick(v) } }} onChange={(v) => { if (this.state[s.key].editable) { if(this.state[s.key].onChange)this.state[s.key].onChange(v) } }} value={this.state[s.key].value}>
                                {this.state[s.key].title}{s.need ? <span className="red1">*</span> : ""}</InputItem>
                        } else if (s.type === 'FileInputItem') {
                            return <FileInputItem key={`video_${s.key}`} innerKey={s.key} title={this.state[s.key].title} clickText={s.clickText} mustDo={s.need} changeCallback={this.state[s.key].onChange} clickable={this.state[s.key].editable} />
                        } else if (s.type === 'TextareaItem') {
                            return <TextareaItem key={s.key} title={this.state[s.key].title}
                                rows={s.rows}
                                count={s.count}
                                maxLength={s.count}
                                editable={this.state[s.key].editable}
                                onChange={(v) => this.state[s.key].onChange(v)}
                                value={this.state[s.key].value}
                            />
                        } else {
                            return ""
                        }
                    })
                    return <List key={_e.key}> {item}</List>

                })
            }
        </div>);
    }

    //改变抽屉结构的状态
    changeDraw = (bobj) => {
        this.setState({ openDraw: bobj });

    }

    componentDidMount() {
        console.log("componentDidUpdate");
        this.openApplyAddTrainClassDlgInner(this.options);

        const { mode }=this.props.options;
        if( mode !== 0){
            const height = document.documentElement.clientHeight
            - document.querySelector(".header").offsetHeight
            - document.querySelector(".am-tabs-tab-bar-wrap").offsetHeight
            -document.querySelector(".footer").offsetHeight;
            this.setState({ height: height });
        }  
      
    }

    render() {
        const {callBack,history}=this.props;
        const {getOperState}=this;
        const {height}=this.state;
        
        const {mode,tableid,tabletype,callback}=this.props.options;
        const sider = (
            <div className="ApplyAddTrainClassControlForm">
                <div style={{backgroundColor:"#fff"}}>
                    <SafeArea position='top' />
                </div>
                <div className="header">
                    <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { 
                        callBack ? callBack() : callback ? callback() : history.push(`/application/workFlow/newForm`)}}>
                        <FormattedMessage id="todo.classApply" />{tableid}
                    </NavBar>
                </div>
                <div className="content" key="ApplyAddTrainClass" title={sGet("ApplyAddTrainClass")}>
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

                                    <div className="rateDetailList" key={`trainClassTable_rateDetailList`}>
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
                        key="ApplyTrainClassontrolOper"
                         onClickBtn={this.radioClickOper} />
                    <div style={{backgroundColor:"#fff"}}>
                        <SafeArea position='bottom' />
                    </div>
                </div>
                

            </div>
        );

        const { openDraw, oper_clicked,dialogTyle,callBackFun,dialogTitle,ApplyAddTrainClass_ApplyTrainClassEmployee,classDlgCallBackFun} = this.state;
        const { okClickOper, changeDraw} = this;    

        return (
            <Fragment>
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
                    <SelectEmployee dialogCallback={callBackFun.okfunction} dialogBack={callBackFun.cancelfunction} dialogTitle={dialogTitle} showable={dialogTyle === 'SelectEmployee'}/>
                    {dialogTyle === 'SelectApplyClass' ? <SelectApplyClass dialogCallback={classDlgCallBackFun.okfunction} dialogBack={classDlgCallBackFun.cancelfunction} dialogTitle={dialogTitle} empid={ApplyAddTrainClass_ApplyTrainClassEmployee.ApplyAddTrainClass_ApplyTrainClassEmployeeid} showable={dialogTyle === 'SelectApplyClass'}/> : ""}

                </Drawer>
            </Fragment>
        );
    }

}
export default ApplyAddTrainClassTableUserControl;