/*
 * @Date: 2022-10-08 16:48:23
 * @LastEditTime: 2024-06-05 19:58:51
 * @FilePath: \OTSPhone\src\page\Center\QuestionsBase\QuestionsBaseDetail\collectedPractice\index.js
 * @Description: 
 */
/* eslint-disable jsx-a11y/anchor-is-valid */
import {post,all} from '../../../../../util/request';
import {useEffect,useState} from "react";
import "./index.less";
import Practice from "../../QuestionAnswer"
import StatusBox from '../../../../../components/StatusBox';
import { FormattedMessage } from 'react-intl';

const CollectedPractice=(props)=>{

    const id=props.match.params.id;
    const [loading,setLoading]=useState(true);
    const [pagination,setPagination]=useState({page: 1, pageSize: 10,total:0,id:id,type:"forCollectExam"});
    const [sideSource,setSideSource]=useState([]);
    const [answerData,setAnswerData]=useState([]);
    const [questionInfo,setQuestionInfo]=useState([]);
    const [setting,setSetting]=useState({});
    //!初始化并行请求
    const fetch = (params = {}) => {

        setLoading(true);

        const pre=post('/practice/isPracticeExist',params);//练习信息
        pre.then((res) => {
            if (res.status === 200 && res.data.data === 'success') {
                const v1 = post('/practice/collectedInfo', params);//练习信息
                const v2 = post('/practice/records', params);//练习信息
                all([v1, v2]).then((res) => {
                    //res为接收的数组
                    const res1 = res[0].data.data;
                    const res2 = res[1].data;
                    const _questionInfo = res[0].data.questionInfo;
                    setSideSource(res1);
                    setAnswerData(res2);
                    setQuestionInfo(_questionInfo);
                    setLoading(false);
                });
            }
        });
    };
    //!初始化请求题目集合
    useEffect(() => {
        fetch({...pagination})
    }, []);
    const refresh=(setting={})=>{
        setSetting(setting);
        fetch({...pagination});
    }
    return (
        <div className="practiceContainer">
            {
                loading? <StatusBox status={"loading"} />:
                <Practice {...setting} rid={id} sourceAnswer={answerData} sourceSide={sideSource} sourceQuestionInfo={questionInfo} refresh={()=>refresh()} type="forCollectExam" title={<FormattedMessage id="practice.colPrac" />} stype="forCollectExam" {...props}></Practice>
            }
        </div>
    );
}
export default CollectedPractice;