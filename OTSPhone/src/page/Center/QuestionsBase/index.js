/*
 * @Date: 2022-10-08 16:48:22
 * @LastEditTime: 2024-06-05 10:47:39
 * @FilePath: \OTSPhone\src\page\Center\QuestionsBase\index.js
 * @Description: 
 */
import "./index.less";
import { useState, memo } from "react";
import SelectQuestionBaseType from "../../../components/AccordionDialog/SelectQuestionBaseType";
import { FormattedMessage } from 'react-intl';

// todo 需要做上拉加载更多。确定接口数据之后再新增此功能
const QuestionsBase = (props) => {

    const [height, setHeight] = useState(document.documentElement.clientHeight);
    const clickQuestionBase = (p={}) => {
        props.history.push({
            pathname: `/questionsBaseDetail/${p.id}`,
            params: {
               title:p.title || p.name,
               backUrl:`/questionsbase`
            }
        })

    }

    

    return ( 
        <div className="myTaskCont">
            <div style={{ height: "100%", overflow: "hidden" }}>
                <SelectQuestionBaseType height={height} clickDetail={clickQuestionBase} title={<FormattedMessage id="menu.questions" />} onLeftClick={()=>{props.history.push("/center")}} pullRefresh={false} showBar={true} />  
            </div>

        </div>
    );
}

export default memo(QuestionsBase);