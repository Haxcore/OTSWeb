/*
 * @Date: 2022-10-08 16:48:23
 * @LastEditTime: 2024-06-06 10:39:21
 * @FilePath: \OTSPhone\src\page\Application\TeacherStation\index.js
 * @Description: 
 */
import "./index.less";
import { memo, useCallback } from "react";
import { NavBar, Icon } from "antd-mobile";
import PageWrap from "./../../../components/PageWrap";
import { TeachStationObject } from "./config.js";
import CardBox from "../../../components/Card";
import { FormattedMessage } from 'react-intl';

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const NewForm = (props) => {

    const headerRender = useCallback(() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { props.history.push("/application") }}>
                <FormattedMessage id="todo.teacherStation" />
            </NavBar>,
        ]
    }, [props])

    //进入具体的说审阅表单页面
    function goDetail(_e) {
        props.history.push({
            pathname: `/application/teacherStation/${_e}`,
            params: {
                data: _e
            }
        })
    }
    //应用
    const teachApplication=(<ul className="c-FBH todoList">
    {
        TeachStationObject.map((_e, _i) => {
            return <li key={_e.type} className="todoItem" onClick={()=>goDetail(_e.key)}>
                         <div className={`todoIcon t_${_e.key}`}></div>
                         <div className="name">{_e.title}</div>
                    </li>;
        })
    }    
    </ul>);
    return (
        <PageWrap className="application" headerRender={headerRender} pullRefresh={false}>
            <div>
                <div>
                    <CardBox body={teachApplication} title={<FormattedMessage id="teacher.teacherTool" />}/> 
                </div>
            </div>
        </PageWrap>

    );
}
//解决函数组件无用渲染的问题，类组件中可以继承pureComponent和重写shouldComponentUpdate生命周期方法
// React.memo会返回一个纯化(purified)的组件MemoFuncComponent，这个组件将会在JSX标记中渲染出来。
// 当组件的参数props和状态state发生改变时，React将会检查前一个状态和参数是否和下一个状态和参数是否相同，
// 如果相同，组件将不会被渲染，如果不同，组件将会被重新渲染。
export default memo(NewForm);