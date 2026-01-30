import "./index.less";
import { useState, memo, useCallback, Fragment } from "react";
import { NavBar, Icon, SearchBar, Tabs, Drawer } from "antd-mobile";
import { bases, newList } from "./config.js";
import QuestionDetail from "./QuestionDetail";
import { BaseContext, stateData, todoReducer } from "./reducer";
import { useReducer } from "react";
import { Prompt } from "react-router-dom";
import { SafeArea } from "antd-mobile-v5";
import { FormattedMessage,useIntl  } from 'react-intl';


//搜索题库题目
const SearchBase = (props) => {
    const id=props.match.params.id;
    const [slideropen, setSlideropen] = useState(false);
    const [drawershow, setDrawershow] = useState("");
    const [chooseParams,setChooseParames]=useState({});//记录筛选的数据

    const [resourceName,setResourceName]=useState("");//题目名称
    let store = useReducer(todoReducer, stateData);
    const [needPrompt,setNeedPrompt]=useState(true);
    const intl = useIntl();

    const headerRender =() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.history.goBack() }}
             ><FormattedMessage id="practice.searchQue" /></NavBar>,
            <SearchBar key="search_bar" placeholder={intl.formatMessage({ id: 'train.search' })} maxLength={30}
                value={resourceName}
                onChange={(v) => { setResourceName(v) }}
                onSubmit={(v) => {

                    let params = {
                        name: v ? v : ""
                    }
                    setChooseParames(params);
                }} 
                onCancel={(v) => { setResourceName("");setChooseParames({}) }}
                />
        ]
    }


    //设置预览文件的显示与关闭
    const setShowBar=(options,listable,showPage)=>{
         setSlideropen(listable);
        setDrawershow(showPage);
    }

    const showMainBar=()=>{
        setSlideropen(false);
    }

    const sider = () => {
        return (<div className="choose-view"></div>);
    }

 
    const mainBar = () => {

        return (<div className="searchBase">
            <div style={{backgroundColor:"#fff"}}>
                <SafeArea position='top' />
            </div>
            <div className="mycourseHeader">{headerRender()} </div>

            <Tabs tabs={bases} renderTabBar={props => <Tabs.DefaultTabBar {...props} page={3} />} initialPage={0} animated={false} useOnPan={true} swipeable={false}>
                {
                    newList.map((val) => {
                        return <div key={`item_${val.key}`} style={{ display: 'block', alignItems: 'center', justifyContent: 'left', height: '100%', backgroundColor: '#fff' }}>
                            <QuestionDetail config={val} history={props.history} params={chooseParams} rid={id}  />
                        </div>
                    })
                }
            </Tabs>
        </div>);
    } 

    return (
        <BaseContext.Provider value={store}>
            <Fragment>
                <Drawer
                    className="searchBase-Drawer"
                    enableDragHandle
                    contentStyle={{ color: "#A6A6A6", textAlign: "center" }}
                    position={"right"}
                    transitions={false}
                    open={slideropen}
                    sidebar={sider()}
                    sidebarStyle={{ backgroundColor: "white" ,width:`${drawershow === 'ChooseView' ? '75%' : '100%'}`}}
                    onOpenChange={showMainBar}
                >
                   {mainBar()}
                </Drawer>

                <Prompt
                    when={needPrompt}
                    message={() => {
                        if (slideropen) {//对话框在显示，则先关闭对话框
                            setTimeout(() => {
                                setShowBar({}, false, '');
                            }, 50);
                            return false;
                        } else {
                            return true;
                        }
                    }}
                />

               
            </Fragment>
        </BaseContext.Provider>);
}

export default memo(SearchBase);