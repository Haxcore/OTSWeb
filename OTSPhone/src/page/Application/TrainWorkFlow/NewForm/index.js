/*
 * @Date: 2022-10-08 16:48:23
 * @LastEditTime: 2024-06-06 16:01:49
 * @FilePath: \OTSPhone\src\page\Application\TrainWorkFlow\NewForm\index.js
 * @Description: 
 */
import "./index.less";
import { memo, useCallback } from "react";
import { NavBar, Icon } from "antd-mobile";
import PageWrap from "./../../../../components/PageWrap";
import JRoll from "./../../../../components/Jroll";
import { FormObject } from "./config.js";
import { WhiteSpace } from 'antd-mobile';
import { List } from 'antd-mobile';
import { ToastFunc } from "../../../../util";
import { FormattedMessage,useIntl  } from 'react-intl';

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const NewForm = (props) => {
    const intl = useIntl();

    const headerRender = useCallback(() => {
        return [
            <NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232"  />} onLeftClick={() => { props.history.push("/application") }}>
                {intl.formatMessage({ id: 'todo.newProcess' })}
            </NavBar>,
        ]
    }, [props])

    //进入具体的审阅表单页面
    function goDetail(_e) {

        if(!_e.active){
            ToastFunc({type:"info",content: intl.formatMessage({ id: 'tip.curVersionNotSupApply' })});

            return;
        }

        props.history.push({
            
            pathname: `/application/workFlow/addForm/${_e.key}`,
            params: {
                data: _e,
                callBack:()=>{
                    window.history.back(-1)
                }
            }
           
        })
    }

    return (
        <PageWrap  headerRender={headerRender} pullRefresh={false}>
            <div>
                <WhiteSpace />
                <div >
                    <JRoll scrollY={true} >
                        <List renderHeader={() => intl.formatMessage({ id: 'todo.newApply' })} className="my-list">
                            {
                                FormObject.map((_e, _i) => {
                                    return <List.Item key={_e.key}
                                        onClick={() => { goDetail(_e) }}>
                                            <div className="row">
                                                <div className="row_formtitle">{_e.title}</div>
                                                <Icon type="right" color="#646464" size="sm"/>
                                            </div>
                                        
                                    </List.Item>
                                })
                            }
                        </List>
                    </JRoll>

                </div>
                <WhiteSpace />
            </div>
        </PageWrap>

    );
}
//解决函数组件无用渲染的问题，类组件中可以继承pureComponent和重写shouldComponentUpdate生命周期方法
// React.memo会返回一个纯化(purified)的组件MemoFuncComponent，这个组件将会在JSX标记中渲染出来。
// 当组件的参数props和状态state发生改变时，React将会检查前一个状态和参数是否和下一个状态和参数是否相同，
// 如果相同，组件将不会被渲染，如果不同，组件将会被重新渲染。
export default memo(NewForm);