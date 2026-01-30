/*
 * @Date: 2022-10-08 16:48:23
 * @LastEditTime: 2024-06-14 09:46:12
 * @FilePath: \OTSPhone\src\page\Application\index.js
 * @Description: 
 */
import React, { useReducer } from "react";
import PageWrap  from  "../../components/PageWrap";
import { WaitTodo,ApplicationTodo,WorkFlow } from "./config.js";
import { todoReducer, initTodoNums, ApplicationContext } from "./reducer.js";
import { Accordion } from 'antd-mobile';
import "./index.less";
import { useEffect } from "react";
import { FormattedMessage,useIntl  } from 'react-intl';

//应用页面
export default function ApplicationTab(props) {
    const intl = useIntl();

    let store = useReducer(todoReducer,  initTodoNums);

    const clickEvent=(path) => (props.history.push(path));
    const clickWaitEvent=(type) => (props.history.push(`/mywait/${type}`));
    const applicationEvent=(type) => (props.history.push(`/application/${type}`));
    //待办
    const waitForm=(<ul className="c-FBH todoList">
    {
        WaitTodo.map((_e, _i) => {
        return <li key={_e.type} className="todoItem application" onClick={()=>clickEvent(_e.type)}>
                <div className={`todoIcon ${_e.type}`}></div>
                <div className="name">{_e.name}</div>
            </li>;
        })
    }
    </ul>);
    //应用
    const applications=(<ul className="c-FBH todoList">
    {
        ApplicationTodo.map((_e, _i) => {
            return <li key={_e.type} className="todoItem" onClick={()=>applicationEvent(_e.type)}>
                         <div className={`todoIcon ${_e.type}`}></div>
                         <div className="name">{_e.name}</div>
                    </li>;
        })
    }
    </ul>);
    //流程表单
    const workFlows=(<ul className="c-FBH todoList">
    {
        WorkFlow.map((_e, _i) => {
        return <li key={_e.type} className="todoItem application" onClick={()=>clickEvent(_e.path)}>
                <div className={`todoIcon ${_e.type}`}></div>
                <div className="name">{_e.name}</div>
            </li>;
        })
    }
    </ul>);
    const onChangeAccordion=(key) => {
        console.log(key);
      }

    useEffect(() => {
        window.history.pushState(null, null, document.URL);
    })
    return <ApplicationContext.Provider  value={store}>
        <PageWrap className="application">
            <p className="pageTitle"><FormattedMessage id="menu.workstation" /></p>
            {/* <ul className="c-FBH todoList">
            {
                homeTodo.map((_e, _i) => {
                return <Todo data={_e} key={_e.key} onClick={()=>clickWaitEvent(_e.type)}/>;
                })
            }
            </ul>
            <p className="pageTitle">应用</p> */}
            <div>
                <div style={{ marginTop: 10, marginBottom: 10 }}>
                    <Accordion defaultActiveKey="0" activeKey={["0","1"]} className="my-accordion" onChange={onChangeAccordion}>
                        <Accordion.Panel header={intl.formatMessage({ id: 'menu.processCenter' })}>
                            {workFlows}
                        </Accordion.Panel>
                        {/* <Accordion.Panel header="我的流程">
                            {waitForm}
                        </Accordion.Panel> */}
                        <Accordion.Panel header={intl.formatMessage({ id: 'menu.application' })} className="pad">
                            {applications}
                        </Accordion.Panel>
                    </Accordion>
                </div>
            </div>
        </PageWrap>

    </ApplicationContext.Provider>;
}