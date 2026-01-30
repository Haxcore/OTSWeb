/*
 * @Date: 2023-01-05 10:42:19
 * @LastEditTime: 2024-05-21 09:27:54
 * @FilePath: \OTSPhone\src\components\TabBar\index.js
 * @Description: 
 */
import { withRouter } from "react-router-dom";
import { useState ,useEffect} from "react";
import { tabConfig, showRouter,showShopRouter,tabShopConfig } from "./config.js";
import { TabBar } from "antd-mobile";
import "./tabBar.less";

// ! 测试环境配置tabBar，模拟真实设备的跳转. 打包时无此Tab
const App = (props) => {
    const [ env ] = useState(process.env.REACT_APP_ENV);
    const [activeTab, setActiveTab] = useState("learn");


     useEffect(() => {

        if(showShopRouter.indexOf(props.location.pathname) > -1) {
            const parts = props.location.pathname.split('/'); // 将路由按照 '/' 分割成数组
            const lastPart = parts.pop(); // 取出数组中最后一个元素
        console.log('lastPart',lastPart)
            setActiveTab(lastPart)
        }
     },[props.location.pathname])

    const goRouter = function(type) {
        setActiveTab(type);
        // 路由的跳转
        switch (type) {
            case "learn":
                props.history.push("/learn");
                return;
            case "center":
                props.history.push("/center");
                return;
            case "me":
                props.history.push("/me");
                return;
            case "application":
                props.history.push("/application");
                return;
            case "shop":
                props.history.push("/shop");
                return;
            case "myOrders":
                props.history.push("/shop/myOrders");
                return;
            case "myCredit":
                props.history.push("/shop/myCredit");
                return;
            default:
                props.history.push("/learn");
                return;
        }
        
    }

    const isIos=()=> {

        const u = navigator.userAgent;
 
        if (u.indexOf('Android') > -1 || u.indexOf('Linux') > -1) {
          return 'AndroidBottom';
        }
        return 'safeAreaBottom';
    }
    return  showRouter.indexOf(props.location.pathname) > -1?
    <div className={`nomralArea ${isIos()}`}>
        <TabBar
        unselectedTintColor="#646464"
        tintColor="#2F5496"
        barTintColor="white"
        tabBarPosition="bottom"
        am-tab-bar={true}
        prerenderingSiblingsNumber={0}
    >
        {
            tabConfig.map((_e) => {
                return  <TabBar.Item
                    title={_e.title}
                    key={_e.type}
                    icon={
                    <div className={`tabIcon ${_e.type}`}></div>
                    }
                    selectedIcon={
                    <div className={`tabIcon active ${_e.type}`}></div>
                    }
                    selected={activeTab === _e.type}
                    onPress={()=>{goRouter(_e.type)}}
                >
                </TabBar.Item>
            })
        }
    </TabBar>
    </div>  : 
    // 商城
    showShopRouter.indexOf(props.location.pathname) > -1?
        <div className={`nomralArea ${isIos()}`}>
        <TabBar
        unselectedTintColor="#646464"
        tintColor="#2F5496"
        barTintColor="white"
        tabBarPosition="bottom"
        am-tab-bar={true}
        prerenderingSiblingsNumber={0}
    >
        {
            tabShopConfig.map((_e) => {
                return  <TabBar.Item
                    title={_e.title}
                    key={_e.type}
                    icon={
                    <div className={`tabIcon ${_e.type}`}></div>
                    }
                    selectedIcon={
                    <div className={`tabIcon active ${_e.type}`}></div>
                    }
                    selected={activeTab === _e.type}
                    onPress={()=>{goRouter(_e.type)}}
                >
                </TabBar.Item>
            })
        }
    </TabBar>
    </div> :null
}
 
export default withRouter(App);