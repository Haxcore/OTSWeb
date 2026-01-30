import { withRouter } from "react-router-dom";
import { useState } from "react";
import { tabConfig } from "./config.js";
import "./tabControl.less"

// ! 测试环境配置tabBar，模拟真实设备的跳转. 打包时无此Tab
const TabControl = (props) => {
    const [ env ] = useState(process.env.REACT_APP_ENV);
    //const [activeTab, setActiveTab] = useState("learn");
     
    /*const goRouter = function(type) {
        setActiveTab(type);
        // 路由的跳转
        switch (type) {
            case "newClass":
                props.history.push("/newClass");
                return;
            case "newCourse":
                props.history.push("/newCourse");
                return;
            case "newExercise":
                props.history.push("/newExercise");
                return;
            default:
                props.history.push("/newClass");
                return;
        }
        
    }*/
    return env === "dev" ?   <div>
    {/**动态生成tab导航 */}
    <div className="Tab_title_wrap">
        {
            tabConfig.map((element) => {
                return (
                    /*箭头函数没有自己的this，这里的this继承自外围作用域，即组件本身*/
                    <div  className="tabHeadItem">{element.title}</div>
                );
            })
        }
    </div>
    {/*Tab 内容区域*/}
    {/*<div className="Tab_item_wrap">
        {
            React.Children.map(this.props.Children, (element, index) => {
                return (<div className={this.check_item_index(index)}>{element}</div>);
            })
        }
    </div>*/}
</div> : null;
}
 
export default withRouter(TabControl);