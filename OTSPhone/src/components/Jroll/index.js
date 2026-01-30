/*
 * @Date: 2024-03-18 14:17:10
 * @LastEditTime: 2024-06-12 13:49:52
 * @FilePath: \OTSPhone\src\components\Jroll\index.js
 * @Description: 
 */
import { Component } from "react";
import PropTypes from 'prop-types';
import JRoll from "./jroll"; 
import "./index.less"
import { FormattedMessage,useIntl  } from 'react-intl';

//对应状态的文字说明
const pullStateTextArr={
    'noAction':'',
    'refresh':<FormattedMessage id="tip.refreshing" />,
    'noData':<FormattedMessage id="tip.noRaminData" />,
    'loadFail':<FormattedMessage id="tip.loadFail" />,
    'loadSuccess':<FormattedMessage id="tip.loadSuc" />
};

class JRollCom extends Component {
    constructor(props) {
        super(props);
        this.jroll = null;
        this.state={
            disabled:false
        }
    }
    componentDidMount() {
        const { id, scrollX, scrollY, options, enable } = this.props;
        const option = {
            scrollX: scrollX,
            scrollY: scrollY,
            ...options
        }
        this.jroll = new JRoll(`#${id}`, option);
        this.jroll.on("scrollEnd", () => {
            
            //console.log("scollEnd:"+this.jroll.x+","+this.jroll.y+","+this.jroll.maxScrollY);
            if(this.jroll.y <= this.jroll.maxScrollY + 100){//滑动到底部
                //调用传递过来的方法
                const callback=this.props.callback;
                if(callback){//定义了回调函数则执行回调
                    callback();
                }
            }  
        });
        if(!enable) {
            this.jroll.disable();
        }
        this.props.onRef && this.props.onRef(this.jroll)
    }
    componentDidUpdate(preProps, preState) {      
        const jstatus = this.props.status;
        if(jstatus === 'refresh'){ //刷新时，组件锁定竖向滚定
            this.jroll.options.scrollY=false;

        }else{//其他状态下组件解锁竖向滚定
            this.jroll.options.scrollY=true;
        }
        this.jroll.refresh();
        if(preProps.enable !== this.props.enable) {
            if(this.props.enable) {
                this.jroll.enable();
            }else {
                this.jroll.disable();
            }
        }
    }
    render() { 
        const { id, className, children, height,status }  = this.props;
        return (<div  id={id} className={`${className} jrollCOM`} style={{height: height,overflow:'auto'}}  >
            <ul className="itemUl">
                {
                    children
                }
                <div style={{color:'#888888',fontSize:14}} className={`jroll_${status} am-title`}>{pullStateTextArr[status]}</div>
            </ul>
            
        </div>);
    }
}
JRollCom.propsTypes = {
    id: PropTypes.string,
    className: PropTypes.string,
    scrollX: PropTypes.bool,
    scrollY: PropTypes.bool,
    options: PropTypes.object,
    height: PropTypes.oneOfType([PropTypes.string, PropTypes.number])
}
JRollCom.defaultProps = {
    id: "jrollWrap",
    className: "",
    scrollX: true,
    scrollY: true,
    options: {},
    height: "100%",
    enable: true,
    onRef: ()=>{}

}
export default JRollCom;