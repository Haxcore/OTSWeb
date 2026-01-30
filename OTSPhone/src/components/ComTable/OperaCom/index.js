/*
 * @Date: 2022-10-08 16:48:21
 * @LastEditTime: 2024-06-07 13:53:21
 * @FilePath: \OTSPhone\src\components\ComTable\OperaCom\index.js
 * @Description: 
 */
import { Component } from "react";
import classnames from "classnames";
import {Button} from "antd-mobile";
import "./index.less"
import { FormattedMessage,useIntl  } from 'react-intl';


const btnConfig = [
    {
        params:'init',
        value: <FormattedMessage id="btn.sumbit" />, 
        type: "sub",
        state:"oper_sub"
    },
    {
        params:'agree',
        value: <FormattedMessage id="btn.agree" />,
        type: "agree",
        state:"oper_argee"
    },
    {
        params:'disagree',
        value: <FormattedMessage id="btn.disagree" />, 
        type: "disagree",
        state:"oper_disagree"
    },
    {
        params:'check',
        value: <FormattedMessage id="btn.signin" />,
        type: "check",
        state:"oper_check"
    },
    {
        params:'delete',
        value: <FormattedMessage id="todo.void" />,
        type: "delete",
        state:"oper_delete"
    },
    {
        params:'save',
        value: <FormattedMessage id="btn.saveThis" />, 
        type: "save",
        state:"oper_save"
    },
    {
        params:'regree',
        value: <FormattedMessage id="btn.unCom" />,
        type: "regree",
        state:"oper_reagree"
    }
]
//表单操作组件
class OperAreaCom extends Component {


    constructor(props){
        super(props);
        console.log("OperAreaCom");

        this.operFunc=this.operFunc.bind(this);
        
    }
    operFunc = (params) => {
        const { onClickBtn } = this.props;
        console.log("params",params);
        onClickBtn && onClickBtn(params)
    }
    


    render() {
        const { getOperState } = this.props;
        const opersState=getOperState();

        return (<div className="div_tableroot">
            <div className="div_tablereason">
            </div>
            <div className="div_tableopr" style={{  }} >
                {

                    btnConfig.map((_e, _i) => {
                        return opersState[_e.state] === "block" ? <Button
                            key={_e.type}
                            className={classnames(`oper_${_e.type}`, {
                                "init": _e.type === "sub" || _e.type === "delete" || _e.type === "save" || _e.type === "reagree",
                                "apply": _e.type === "argee" || _e.type === "disargee" || _e.type === "check"
                            },'operBtn')}
                            onClick={() => { this.operFunc(_e.params) }} style={{ }}
                        >{_e.value} </Button> : null
                    })
                }
            </div>
 
        </div >);
    }

}
export default OperAreaCom;