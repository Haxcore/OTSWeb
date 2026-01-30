import { useContext, useEffect } from "react";
import { BaseContext } from "./reducer.js";
import { SafeArea } from "antd-mobile-v5";
import { useState } from "react";
import { searchQuestionBase } from "../../../../../util/request.js";
import { useRequestPageData } from "../../../../../util/hooks.js";
import JRollCom from "../../../../../components/Jroll/index.js";
import StatusBox from "../../../../../components/StatusBox/index.js";
import Question from "./../../../../../components/Question"
import { Icon, List, Modal, NavBar } from "antd-mobile";
import { Prompt } from "react-router-dom";
import { FormattedMessage } from 'react-intl';

const QuestionDetail = ({ history, config , params,rid}) => {

    // 接收一个 context 对象（React.createContext 的返回值）并返回该 context 的当前值。
    // 当前的 context 值由上层组件中距离当前组件最近的 <MyContext.Provider> 的 value prop 决定。
    // 当组件上层最近的 <MyContext.Provider> 更新时，该 Hook 会触发重渲染，并使用最新传递给 MyContext provider 的 context value 值。
    // 即使祖先使用 React.memo 或 shouldComponentUpdate，也会在组件本身使用 useContext 时重新渲染。
    // 别忘记 useContext 的参数必须是 context 对象本身：
    const [state, dispatch] = useContext(BaseContext);
    const type = config.type;
    const data = state[type];

    const [height, setHeight] = useState(document.documentElement.clientHeigh);
    const [showQuestionDetail,setShowQuestionDetail] = useState(false);
    const [needPrompt,setNeedPrompt]=useState(true);

    useEffect(() => {
        // ! 正式环境和本地环境不同。本地环境需要减去底部tab的高度
        let diffHeight = 0;
        if (document.querySelector(".am-tab-bar")) {
            diffHeight = document.querySelector(".am-tab-bar").offsetHeight;
        }
        const height = document.querySelector(".am-tabs-content-wrap").offsetHeight - diffHeight;
        setHeight(height)
    }, [setHeight])

    let [status, pageCallback,refreshData] = useRequestPageData(searchQuestionBase, config.type, dispatch,{...params,id:rid,type: config.type}); 

    let [questionData,setQuestionData]=useState([]);

    const openQuestionDetail= (data)=>{
        setQuestionData(data);

        setShowQuestionDetail(true);

    };
    

    return (<div className="detailItem">
        <div className="cont">
            {
                data ? data.status === "success" ? data.data.length > 0 ?
                    <JRollCom scrollY={true} id={`jroll_${config.type}`} height={height} className="JrollCenter" status={status} callback={() => { pageCallback() }} >
                        {
                        //['id','type','name','code']
                            data.data.map((_e, _i) => {
                                return  <List key={`${_e.id}knowledge_div`} className="kw-div">
                                    <div className="kw-content-div c-omit3" onClick={()=>{
                                        console.error(_e.cell[4])
                                        openQuestionDetail(_e.cell[4]);
                                    }}>
                                   
                                    <span className="kw-content" >
                                    {/* <span className={`kw-content-title`}>[{_e.cell[1]}]</span> */}
                                    {<div dangerouslySetInnerHTML={{ __html:  `<p style='color:#1a8cff'>[`+_e.cell[1]+`]</p>`+_e.cell[2] }} />}
                                    {/* {_e.cell[2] } */}
                                    </span>
                                    </div>
                                </List>

                            })
                        }
                    </JRollCom>
                    : <StatusBox status={"null"} size={"sm"} /> : <StatusBox status={data.status} size={"sm"} onReload={()=>{refreshData(params)}} />:""
            }
           
        </div>
         {/* 编辑题目标题对话框 */}
         <Modal className="modal-questionDetail-dlg"
                        popup
                        visible={showQuestionDetail}
                        closable={false}
                        onClose={() => { }}
                        animationType="slide-up"
                        afterClose={() => { }}
                    >
                        <div className="baseManagePage" >
                            <div style={{backgroundColor:"#fff"}}>
                                <SafeArea position='top' />
                            </div>
                            <div className="myclassHeader">

                                <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { setShowQuestionDetail(false) }}>
                                <FormattedMessage id="practice.queFind" />
                            </NavBar>

                            </div>

                            <List className="down">

                                <div className="cont-title-content" >

                                    <Question key={questionData.id} data={questionData} mode={1} onlyShowAnswer={true} />
                                </div>

                            </List>
                        </div>
                    </Modal>
        <Prompt
            when={needPrompt}
            message={() => {
                if (showQuestionDetail) {//对话框在显示，则先关闭对话框
                    setTimeout(() => {
                        setShowQuestionDetail(false);
                    }, 50);
                    return false;
                } else {
                    return true;
                }
            }}
        />
            
    </div>);
}
export default QuestionDetail;