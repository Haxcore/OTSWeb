import { Component,memo} from "react";
import { Button, TextareaItem, NavBar, Icon, } from "antd-mobile";
import "./index.less";
import { OperClickCfg, TypeTitle } from "./config";
import ListItem from "antd-mobile/lib/list/ListItem";
import cloneDeep from "lodash/cloneDeep";
 

const testArr=[
    {
        id:"111",
        name:'赵玉钱',
        depName:"部门1",
        imgUrl:""
    },
    {
        id:"222",
        name:'龙堂飞',
        depName:"部门2",
        imgUrl:""
    },
    {
        id:"444",
        name:'张武炎',
        depName:"部门2",
        imgUrl:""
    },
    {
        id:"66",
        name:'谢玲君',
        depName:"部门3",
        imgUrl:""
    },
    {
        id:"77",
        name:'谭非',
        depName:"部门3",
        imgUrl:""
    },
    {
        id:"78",
        name:'刘忠祥',
        depName:"部门3",
        imgUrl:""
    },
    {
        id:"88",
        name:'万里胡',
        depName:"部门3",
        imgUrl:""
    },
    {
        id:"99",
        name:'钱斩风',
        depName:"部门3",
        imgUrl:""
    }, {
        id:"11",
        name:'刘正和',
        depName:"部门3",
        imgUrl:""
    }, {
        id:"12",
        name:'吴柳天',
        depName:"部门3",
        imgUrl:""
    }];

//表单操作组件
class OperaResultCom extends Component {


    constructor(props){
        super(props);
        this.state={
            oper_reason_value:""
        }

    }


    //返回上一页面
    onReturnLastPage=(obj)=>{
        const {changeDraw}=this.props;
        changeDraw && changeDraw(obj);
    }

    //点击确定
    onOKCallBack=async()=>{
        const {okClickOper}=this.props;
        await okClickOper(this.state.oper_reason_value);
        this.setState({oper_reason_value:""});//清空编辑框的值
        this.onReturnLastPage(true);
    }

    render() {

        return this.props.showable ?(<div className="div_tableroot">

            <div key="div_tablereason" className='result_header'>

                <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => {this.onReturnLastPage(true)}}>
                    {TypeTitle[this.props.type]}
                </NavBar>
            </div>
            <div key="div_tableopr" className='result_content'>
                <div className='labelDesc'>审批意见</div>
                <TextareaItem key="textare_reason"
                    rows={4}
                    count={300}
                    maxLength={300}
                    editable={true}
                    style={{backgroundColor:'#fafafa'}}
                    onChange={(v) =>this.setState({oper_reason_value:v})}
                    value={this.state.oper_reason_value}
                />
                 <div className='labelDesc' style={{display:'none'}} >选择审批人</div>
                 {
                     testArr.map((_e, _i) => {
                        return <ListItem style={{display:'none'}} key={_e.id} imgurl={_e.imgUrl || ``} title={_e.title || _e.name} desc={_e.profile || _e.remark} start={_e.start} end={_e.end}
                            >{_e.name}
                        </ListItem>

                    })
                 }
            </div>
            <div className='result_foot'>
                <div className="div_table_final">
                    <Button className="btn-box" key="btn_tablecancel"  style={{ float: "left", width: "max-content", margin: "0 10px", padding: "0 10px" }} onClick={() => {this.onReturnLastPage(true)}} >取消</Button>
                    <Button className="btn-box" key="btn_tableok" onClick={() => { this.onOKCallBack()}} style={{ float: "left", width: "max-content", margin: "0 10px", padding: " 0 10px" }} >确定</Button>
                </div>
            </div>
        </div >) : null;
    }

}
export default OperaResultCom;