
import { List, InputItem,  TextareaItem, NavBar, Icon, Drawer,Tabs } from "antd-mobile";
import { Popover } from "antd-mobile-v5";
import { sGet, IsNull, getLanguage } from "../../../util/request";
import FileInputItem from "../../FileInputItem";
import OperAreaCom from "../OperaCom";
import SimpleTableOper from "../TableOper";
import cloneDeep from "lodash/cloneDeep";
import { SafeArea} from "antd-mobile-v5";

import "./index.less"
import OperaResultCom from "../OperaResultCom";
import SelectEmployee from "../../AccordionDialog/SelectEmployees";
import { Fragment } from "react";
import TableHistory from "../OperaHistory";
import SelectApplyCourse from "../../AccordionDialog/SelectApplyCourse";
import { ToastFunc } from "../../../util";
import { FormattedMessage,injectIntl  } from 'react-intl';

//视频申请表
class ApplyAddCourseTableUserControl extends SimpleTableOper {


    ApplyAddCourseInit = () => {
        this.init();
    }
    
    fieldvaludchange = (id)=> {
    }
    
    initctrlstateinner = (data) => {
        // this.ApplyVideo_tableoper.canedit = false;
    }

    getApplyEmployeeCtrlID = () => {
        return "ApplyAddCourse_ApplyEmployeeName";
    }

    //申请部门ID
    getApplyDepCtrlID = () => {
        return "ApplyAddCourse_ApplyDepName";
    }


    dataIsVaild = () => {//数据合法性验证

        const { ApplyAddCourse_ApplyCourseEmployee, ApplyAddCourse_ApplyCourse} = this.state;


        if( ApplyAddCourse_ApplyCourseEmployee.editable === true  && IsNull(ApplyAddCourse_ApplyCourseEmployee.ApplyAddCourse_ApplyCourseEmployeeid)){
             ToastFunc({type:"info",content:getLanguage("auto_2528")});
            return false;//验证失败标识
        }

        if( ApplyAddCourse_ApplyCourse.editable === true  && IsNull(ApplyAddCourse_ApplyCourse.ApplyAddCourse_ApplyCourseid)){
            ToastFunc({type:"info",content:getLanguage("auto_2528")});
            return false;//验证失败标识
        }

        return true;
    }

    getInitTimeID = () => {
        return "ApplyAddCourse_InitData";
    }

    otherresize = () => {
    }

    canCloseDlg = () => {
        return false;
    }

    gethislogparentid = () => {
        return "ApplyAddCourse_hislogarea";
    }
    gethislogtableid = () => {
        return "ApplyAddCoursehislogtable";
    }

    checkotherdata = () => {
    }

    getTabledata = async () => {
        //上传文件
        const { ApplyAddCourse_ApplyCourseEmployee, ApplyAddCourse_ApplyCourse,ApplyAddCourse_TextBox_Reason } = this.state;      

        //test   传入部门假数据
        let param = {
            "ApplyCourseEmployee":ApplyAddCourse_ApplyCourseEmployee.value,//'4028804975bfa98a0175c0137ffd0033',
            "ApplyCourseEmployeeid":ApplyAddCourse_ApplyCourseEmployee.ApplyAddCourse_ApplyCourseEmployeeid,//ApplyAddTrainClass_ApplyTrainClass.ApplyAddTrainClass_ApplyTrainClassid,
            "ApplyCourse":ApplyAddCourse_ApplyCourse.value,
            "ApplyCourseid":ApplyAddCourse_ApplyCourse.ApplyAddCourse_ApplyCourseid,
            "remark": ApplyAddCourse_TextBox_Reason.value 
        };
        return param;
    }

    getEmployeeID = () => {
        return "ApplyAddCourse_EmployeeName";
    }

    getDepNameID = () => {
        return "ApplyAddCourse_DepName";
    }

    clearTable = () => {
        this.InitTableInner(this.initdata);
    }

    resizeDlg = () => {
    }

    getVaildGroupName = () => {
        return "ApplyAddCourse_needcheck";
    }

    //设置表单数据
    getCreateEmployeeID = () => {
        return "ApplyAddCourse_EmployeeName";
    }

    getCreateEmployeeDepID = () => {
        return "ApplyAddCourse_DepName";
    }

    getEmployeeHiddenID = () => {
        return "ApplyAddCourse_EmployeeNameid";
    }

    InitTableInner = (data) => {
        
        if (!IsNull(data)) {
            const { ApplyAddCourse_ApplyCourseEmployee, ApplyAddCourse_TextBox_Reason, ApplyAddCourse_ApplyCourse } = this.state;

            let nApplyAddCourse_TextBox_Reason = cloneDeep(ApplyAddCourse_TextBox_Reason);
            nApplyAddCourse_TextBox_Reason.value = data.remark;
            this.setState({ ApplyAddCourse_TextBox_Reason: nApplyAddCourse_TextBox_Reason });

            let nApplyAddCourse_ApplyCourseEmployee = cloneDeep(ApplyAddCourse_ApplyCourseEmployee);
            nApplyAddCourse_ApplyCourseEmployee.value = data.ApplyCourseEmployee;
            nApplyAddCourse_ApplyCourseEmployee.ApplyAddCourse_ApplyCourseEmployeeid = data.ApplyCourseEmployeeid;
            this.setState({ ApplyAddCourse_ApplyCourseEmployee: nApplyAddCourse_ApplyCourseEmployee });

            let nApplyAddCourse_ApplyCourse = cloneDeep(ApplyAddCourse_ApplyCourse);
            nApplyAddCourse_ApplyCourse.value = data.ApplyCourse;
            nApplyAddCourse_ApplyCourse.ApplyAddCourse_ApplyCourseid = data.ApplyCourseid;
            this.setState({ ApplyAddCourse_ApplyCourse: nApplyAddCourse_ApplyCourse });
        }

    }

    InitMenuState = (data) => {
    }

    getMenuItem = () => {
    }

    MenuSelectCallback = (selectmenuid) => {
    }

    InitTable = (data) => {

        const { ApplyAddCourse_EmployeeName, ApplyAddCourse_DepName, ApplyAddCourse_InitData } = this.state;

        let nApplyAddCourse_EmployeeName = cloneDeep(ApplyAddCourse_EmployeeName);
        nApplyAddCourse_EmployeeName.value = data.creater;
        this.setState({ ApplyAddCourse_EmployeeName: nApplyAddCourse_EmployeeName });

        let nApplyAddCourse_DepName = cloneDeep(ApplyAddCourse_DepName);
        nApplyAddCourse_DepName.value = data.createdep;
        this.setState({ ApplyAddCourse_DepName: nApplyAddCourse_DepName });

        let nApplyAddCourse_InitData = cloneDeep(ApplyAddCourse_InitData);
        nApplyAddCourse_InitData.value = data.inittimie;
        this.setState({ ApplyAddCourse_InitData: nApplyAddCourse_InitData });

        this.InitTableInner(data);

    }

    openApplyAddTrainCourseDlgInner = (option) => {
        if (!this.g_ApplyAddCourseInit_IsInit) {
            this.g_ApplyAddCourseInit_IsInit = true;
            this.ApplyAddCourseInit();
        }

        option["tabletype"] = "ApplyAddCourseTable";

        this.open(option);

    }


    constructor(props) {
        super(props,props.options.tableid);

        this.options = props.options;
        this.lastsel = null;
        this.g_ApplyAddCourseInit_IsInit = false;

        //重写父类中的方法
        this.preViewCallback = null;

        this.state = {
            ...this.state,

            ApplyAddCourse_EmployeeName: {//制单人
                value: "",
                ApplyAddCourse_EmployeeNameid: "",//制单人id
                editable: false,
                placeholder: "",
                title: sGet("auto_1517"),
            },
            ApplyAddCourse_DepName: {//制单部门
                value: "",
                ApplyAddCourse_DepNameid: "",
                editable: false,
                placeholder:"",
                title: sGet("auto_1521"),
            },
            ApplyAddCourse_InitData: {//制单时间
                value: "",
                editable: false,
                placeholder: "",
                title: sGet("auto_1522"),
            },
            ApplyAddCourse_ApplyCourseEmployee: {//申请人
                value: "",
                ApplyAddCourse_ApplyCourseEmployeeid:"",
                editable: false,
                placeholder: sGet("0000_clickselect"),
                onClick: () => { this.clicker("ApplyAddCourse_ApplyCourseEmployee") },
                title: sGet("auto_1518"),
            },
            ApplyAddCourse_ApplyCourse: {//申请课程
                value: "",
                ApplyAddCourse_ApplyCourseid:"",
                editable: false,
                placeholder: sGet("0000_clickselect"),
                onClick: () => { this.clicker("ApplyAddCourse_ApplyCourseid") },
                title: sGet("4000_30"),
            },
            ApplyAddCourse_TextBox_Reason: {//备注
                value: "",
                editable: false,
                placeholder: props.intl.formatMessage({ id: 'tip.plzEnter' }),
                onChange: (v) => {
                    let neditName = cloneDeep(this.state.ApplyAddCourse_TextBox_Reason);
                    neditName.value = v;
                    this.setState({ ApplyAddCourse_TextBox_Reason: neditName });
                },
                title: sGet("auto_1600"),
            },
            openDraw: true,//抽屉结构
            height:null

        };

        //所有组件的配置
        this.comConfigs = {
            "ApplyAddCourse_EmployeeName": {
                editable: false,
                title: sGet("auto_1517")
            },
            "ApplyAddCourse_DepName": {
                editable: false,
                title: sGet("auto_1521")
            },
            "ApplyAddCourse_InitData": {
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
                            key: "ApplyAddCourse_EmployeeName",
                            from: "comConfigs",
                            value: "createemployeename"
                        },
                        {
                            type: "InputItem",
                            key: "ApplyAddCourse_DepName",
                            from: "comConfigs",
                            value: "createemployeedepname",
                        },
                        {
                            type: "InputItem",
                            key: "ApplyAddCourse_InitData",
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
                            key: "ApplyAddCourse_ApplyCourseEmployee",
                            need: true,//是否必填
                            clickable: true,//是否绑定click事件
                            onChangeable: false,//是否绑定onchange事件
                            editable:false,
                        },
                        {
                            type: "InputItem",
                            key: "ApplyAddCourse_ApplyCourse",
                            need: true,//是否必填
                            clickable: true,
                            onChangeable: false,
                            editable:false,
                        },
                        
                        {
                            type: "TextareaItem",
                            key: "ApplyAddCourse_TextBox_Reason",
                            rows: "3",
                            count: "200",
                            need: true,//是否必填
                        },

                    ]
            },
        ];

    }



    clicker = (obj) => {
       console.log("clicker",obj)
    }

    //改变抽屉结构的状态
    changeDraw = (bobj) => {
        this.setState({ openDraw: bobj });

    }

    componentDidMount() {
        console.log("componentDidUpdate");
        this.openApplyAddTrainCourseDlgInner(this.options);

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
        return (<div className="formInputDiv"
            style={{ width: "100%", margin: "0px", padding: "0px", borderWidth: "0px !important" }}>
            <legend>
                <span key="ApplyAddCourseTable_title"></span><span className="TableNo"></span>
                <span className="hasBalance"></span>
            </legend>
            {

                this.pagerConfigs.map((_e, _i) => {

                    let item = _e.data.map((s, index) => {

                        if (s.from === "comConfigs") {
                            return <Popover content={this.comConfigs[s.key].title} placement="top-start" trigger="click"><InputItem key={s.key} editable={this.comConfigs[s.key].editable} value={this.state[s.value]}>
                            {this.comConfigs[s.key].title}
                                </InputItem></Popover>
                        } else if (s.type === 'InputItem') {
                            return <InputItem key={s.key} editable={s.editable} placeholder={this.state[s.key].placeholder} onClick={(v) => { if (this.state[s.key].editable) {if(this.state[s.key].onClick) this.state[s.key].onClick(v) } }} onChange={(v) => { if (this.state[s.key].editable) { if(this.state[s.key].onChange)this.state[s.key].onChange(v) } }} value={this.state[s.key].value}>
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

    render() {
        const {callBack,history}=this.props;
        const {getOperState}=this;
        const {height}=this.state;
        const {mode,tableid,tabletype,callback}=this.props.options;
 
        const sider = (
            <div className="ApplyAddCourseControlForm">
                <div style={{backgroundColor:"#fff"}}>
                    <SafeArea position='top' />
                </div>
                <div className="header">
                    <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {
                        callBack ? callBack() : callback ? callback() : history.push(`/application/workFlow/newForm`)}}>
                        <FormattedMessage id="todo.courseApply" />{tableid}
                    </NavBar>
                </div>
                <div className="content" key="ApplyAddCourseTable" title={sGet("ApplyAddCourseTable")}>
                   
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

                                    <div className="rateDetailList" key={`trainCourseTable_rateDetailList`}>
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
                        key="AppllyCourseControlOper"
                        onClickBtn={this.radioClickOper} />
                    <div style={{backgroundColor:"#fff"}}>
                        <SafeArea position='bottom' />
                    </div>
                </div>


            </div>
        );

        const { openDraw, oper_clicked,dialogTyle,callBackFun,dialogTitle,courseDlgCallBackFun,ApplyAddCourse_ApplyCourseEmployee} = this.state;
        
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
                    {dialogTyle === 'SelectApplyCourse' ? <SelectApplyCourse dialogCallback={courseDlgCallBackFun.okfunction} dialogBack={courseDlgCallBackFun.cancelfunction} dialogTitle={dialogTitle} empid={ApplyAddCourse_ApplyCourseEmployee.ApplyAddCourse_ApplyCourseEmployeeid}  showable={dialogTyle === 'SelectApplyCourse'}/> :""}
                </Drawer>
            </Fragment>
        );
    }

}
export default injectIntl(ApplyAddCourseTableUserControl);