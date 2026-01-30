import { useState, useEffect, useRef } from "react";
import { NavBar, Icon, TextareaItem, Button } from "antd-mobile";
import { Rate, SafeArea} from "antd-mobile-v5";
import { DeleteOutline } from 'antd-mobile-icons'
import { ToastFunc } from "../../util";
import userImg from "../../images/people.png";
import { postCourseOverallComment } from "../../util/request";
import { FormattedMessage,useIntl  } from 'react-intl';


//任务的评论组件
const Comment = (props) => {
    const intl = useIntl();

    const { callBack, courseId, data, canEdit, deleteComment } = props;
    

    const [comments, setComments] = useState()
    const [arrangeRate, setArrangeRate] = useState(0);//第三题
    const [serviceRate, setServiceRate] = useState(0);
    const [materialsRate, setMaterialsRate] = useState(0);
    const [siteFacilityRate, setSiteFacilityRate] = useState(0);
    const [teachOrganizationRate, setTeachOrganizationRate] = useState(0);
    const [helpfulnessRate, setHelpfulnessRate] = useState(0);
    const [strictRate, setStrictRate] = useState(0);
    const [recommendabilityRate, setRecommendabilityRate] = useState(0);
    const [impressionContent, setImpressionContent] = useState('');//第四题
    const [suggestionsContent, setSuggestionsContent] = useState('');//第五题

    let contentObj = { taskid: '', necessityRate: 0, pertinenceRate: 0, processRate: 0, }
    let [cList, setCList] = useState([contentObj])//第一题
    let teacherObj = { knowledgeRate: 0, attitudeRate: 0, interactionRate: 0, flexibleRate: 0, explainRate: 0, }
    let [teacherList, setTeacherList] = useState([teacherObj])//第二题

    const [taskList, setTaskList] = useState(data.tasks)  //name是任务的名字--所有的
    const [lecturers, setLecturers] = useState(data.lecturers) //teacherName老师名字 id老师id--所有的

    //初始化状态--可编辑状态
    useEffect(() => {
        if (taskList && lecturers) {
            let taskArr = [...taskList]
            taskArr.unshift({ name: intl.formatMessage({ id: 'train.plzSel' }), id: '' })
            setTaskList(taskArr)

            let courseArr = []
            taskList.forEach(el => {
                courseArr.push({ ...contentObj, taskName: el.name, taskid: el.id })
            });
            setCList(courseArr)


            let teachArr = [...lecturers]
            teachArr.unshift({ teacherName: intl.formatMessage({ id: 'train.plzSel' }), id: '' })
            setLecturers(teachArr)

            let teacherArr = []
            lecturers.forEach(val => {
                teacherArr.push({ ...teacherObj, teacherName: val.teacherName, tid: val.id })
            });
            setTeacherList(teacherArr)

        }
    }, [])

    // 初始化--不可编辑
    useEffect(() => {
        setComments(data.comments)
    }, [data])
    const changeState = (id) => {
        let arr = []
        comments.map(val => {
            if (val.id === id) {
                val.isShow = !val.isShow
            }
            arr.push(val)
        })
        setComments(arr)
    }

    // 添加课程内容
    const addContent = () => {
        if (!taskList.length) {
            ToastFunc({ content:intl.formatMessage({ id: 'tip.noCourseToadd' }) })
            return
        }
        let obj = { ...contentObj, taskName: null, taskid: null }
        setCList([...cList, obj])

    }
    const deleteContent = (taskid) => {
        let arr = []
        cList.map(val => {
            if (val.taskid !== taskid) {
                arr.push(val)
            }
        })
        setCList(arr)
    }
    const changeCourse = (value, item, index) => {
        console.log(value, item, index, cList);

        let newArr = [...cList]
        newArr.map((el, i) => {
            if (index === i && item === 'taskName') {
                taskList.forEach((_y, _indey) => {
                    if (value === _y.id) {
                        el['taskName'] = _y.name
                        el['taskid'] = _y.id
                    }
                })
            } else if (index === i) {
                el[item] = value
            }

        })
        setCList(newArr)

    }

    const disabledTaskChoose = (item) => {
        for (var i = 0; i < taskList.length; i++) {
            if (cList[i]?.taskid && cList[i]?.taskid == item.id) {
                return true;
            }
        }
        return false;
    }


    // 添加任课教师评估
    const addTeacher = () => {
        if (teacherList.length === lecturers.length-1) {
            ToastFunc({ content: intl.formatMessage({ id: 'tip.noTeacherToadd' }) })
            return
        }
        setTeacherList([...teacherList, teacherObj])
    }
    const deleteTeacher = (tid) => {
        let arr = []
        teacherList.map(val => {
            if (val.tid !== tid) {
                arr.push(val)
            }
        })
        setTeacherList(arr)
    }
    const changeTeacher = (value, item, index) => {
        let newAr = [...teacherList]
        newAr.map((el, i) => {
            if (index === i && item === 'teacherName') {
                lecturers.forEach((_y, _indey) => {
                    if (value === _y.id) {
                        el['teacherName'] = _y.teacherName
                        el['tid'] = _y.id
                    }
                })
            } else if (index === i) {
                el[item] = value
            }
        })
        setTeacherList(newAr)
    }


    const disabledTeacherChoose = (item) => {
        for (var i = 0; i < lecturers.length; i++) {
            if (teacherList[i]?.tid && teacherList[i]?.tid == item.id) {
                return true;
            }
        }
        return false;
    }

    // 提交评论
    const submitComment = () => {
        let queryData = {
            ...data,
            taskConentItems: cList,//课程-第一题
            teachConentItems: teacherList,//教师-第二题
            arrangeRate,//第三题
            serviceRate,
            materialsRate,
            siteFacilityRate,
            teachOrganizationRate,
            helpfulnessRate,
            strictRate,
            recommendabilityRate,
            impressionContent,//第四题
            suggestionsContent,//第四题
        }
        let params = {
            courseid: courseId,
            userOverallComment: JSON.stringify(queryData)
        }
        postCourseOverallComment(params).then((data) => {
            if (data.data.result === 'success') {//提交成功后返回
                callBack();
            }
        })

    }
    //   {intl.formatMessage({ id: 'btn.delete' })}评论
    const hanleDelete = (id) => {
        deleteComment(id)
    }









    const headerRender = () => {
        return (<NavBar mode="light" key="nav_bar" icon={<Icon type="left" color="#323232" />} onLeftClick={() => { callBack(); }} rightContent={<span onClick={() => { submitComment() }}>提交</span>}  >
            {intl.formatMessage({ id: 'train.toCommment' })}
        </NavBar>)
    }

    //总体评价 
    const sumCourse = (avg) => {
        return (
            <div className="c-container" style={{ marginBottom: `${!avg.isShow ? '60px' : ''}` }}>
                <div className="user">
                    <span className="userinfo">
                        <img src={userImg} alt="" />
                        <span style={{ fontSize: '19px' }}>{avg.creater}</span>
                    </span>
                    <span className="createtime"> {intl.formatMessage({ id: 'train.commitTime' })}:{avg.createtime}</span>
                    <span className="delete-btn" onClick={e => { hanleDelete(avg.id) }} style={{ display: `${avg.editable ? 'inline' : 'none'}` }}>
                        <DeleteOutline color="#fff" />
                    </span>

                </div>
                <div className="c-card">
                    <div className="c-title">
                        <div className="c-rate">
                            <div className="rate-title">{intl.formatMessage({ id: 'course.comment16' })}</div>
                            <div>
                                <Rate value={avg.avgOverRate} key="rate_all" allowHalf />
                                <span>{avg.avgOverRate}</span>
                            </div>

                        </div>
                        <div className="c-rate">
                            <div className="rate-title">{intl.formatMessage({ id: 'course.comment17' })}</div>
                            <div>
                                <Rate value={avg.avgTaskConentItems} key="rate_content" allowHalf />
                                <span>{avg.avgTaskConentItems}</span>
                            </div>

                        </div>
                        {data.hasLecturers ?
                        <div className="c-rate">
                            <div className="rate-title">{intl.formatMessage({ id: 'course.comment19' })}</div>
                            <div>
                                <Rate value={avg.avgTeachConentItems} key="rate_teacher" allowHalf />
                                <span>{avg.avgTeachConentItems}</span>
                            </div>

                        </div>:""}
                        <div className="c-rate">
                            <div className="rate-title">{intl.formatMessage({ id: 'course.comment20' })}</div>
                            <div>
                                <Rate value={avg.avgManageRate} key="rate_train" allowHalf />
                                <span>{avg.avgManageRate}</span>
                            </div>

                        </div>
                    </div>
                </div>

            </div>
        )
    }

    // 课程内容评估
    const courseContent = (val) => {
        const list = canEdit ? cList : val.taskConentItems
        return (
            <div className="c-container">
                <div className="subtitle">
                    <span style={{ paddingRight: '10px' }}>{intl.formatMessage({ id: 'num.one' })}、{intl.formatMessage({ id: 'course.comment1' })}</span>
                    {canEdit ? <Button className="add-btn" onClick={e => { addContent() }}>+{intl.formatMessage({ id: 'train.add' })}</Button>
                        : <span>
                            <span>{intl.formatMessage({ id: 'course.overallRate' })}：</span>
                            <span className="orange-rate">{val.avgTaskConentItems}</span>
                        </span>}

                </div>

                {list && list.length ? list.map((item, index) => {
                    return (
                        <div className="c-card" key={index}>
                            <div className="c-title">
                                <div className="select">
                                    <span>{intl.formatMessage({ id: 'course.missionName' })}：</span>
                                    {
                                        canEdit ? <select className="c-select" onChange={val => { changeCourse(val.target.value, 'taskName', index) }}>
                                            {taskList && taskList.length ? taskList.map((task) => {
                                                return (<option value={task.id} disabled={disabledTaskChoose(task)} key={task.id} selected={item.taskName === task.name ? true : false} >{task.name}</option>)
                                            }) : ''}
                                        </select>
                                            : `${item.taskName}`
                                    }
                                </div>

                                <div className="c-rate">
                                    <div className="rate-title">{intl.formatMessage({ id: 'course.comment2' })}</div>
                                    <div>
                                        <Rate value={item.necessityRate} onChange={(v) => { changeCourse(v, 'necessityRate', index) }} key="rate_kcbyx" allowHalf editable={true} />
                                        {!canEdit ? <span>{item.necessityRate}</span> : ''}
                                    </div>

                                </div>
                                <div className="c-rate">
                                    <div className="rate-title">{intl.formatMessage({ id: 'course.comment3' })}</div>
                                    <div>
                                        <Rate value={item.pertinenceRate} onChange={v => { changeCourse(v, 'pertinenceRate', index) }} key="rate_yzdx" allowHalf editable={true} />
                                        {!canEdit ? <span>{item.pertinenceRate}</span> : ''}

                                    </div>
                                </div>
                                <div className="c-rate">
                                    <div className="rate-title">{intl.formatMessage({ id: 'course.comment4' })}</div>
                                    <div>
                                        <Rate value={item.processRate} onChange={v => { changeCourse(v, 'processRate', index) }} key="rate_tgcd" allowHalf editable={true} />
                                        {!canEdit ? <span>{item.processRate}</span> : ''}

                                    </div>
                                </div>
                            </div>
                            <div className="delete-btn">
                                {
                                    canEdit ? <Button className="add-btn" onClick={e => { deleteContent(item.taskid) }}>-{intl.formatMessage({ id: 'btn.delete' })}</Button>
                                        : <span>{intl.formatMessage({ id: 'train.commentScore' })}：<span className="orange-rate">3.7</span></span>
                                }
                            </div>
                        </div>
                    )
                }) : ''}

            </div>
        )
    }

    // 任课教师评估
    const teacherComment = (teacher) => {
        const list = canEdit ? teacherList : teacher.teachConentItems
        console.log('tearcher',teacher,list);
        return (
            <div className="c-container">
                <div className="subtitle">
                    <span style={{ paddingRight: '10px' }}>{intl.formatMessage({ id: 'num.two' })}、{intl.formatMessage({ id: 'course.comment21' })}</span>
                    {
                    canEdit ? <Button className="add-btn" onClick={e => { addTeacher() }}>+{intl.formatMessage({ id: 'train.add' })}</Button>
                        : <span>
                            <span>{intl.formatMessage({ id: 'course.overallRate' })}：</span>
                            <span className="orange-rate">{teacher?.avgTeachConentItems}</span>
                        </span>
                    }
                </div>
                {
                    list && list.length ? list.map((val, index) => {
                        return (<div className="c-card" key={index}>
                            <div className="c-title">
                                <div className="select">
                                    <span>{intl.formatMessage({ id: 'course.teacher' })}：</span>

                                    {
                                        canEdit ? <select name={intl.formatMessage({ id: 'course.teacher' })} className="t-select" key={val.teacherName} onChange={e => { changeTeacher(e.target.value, 'teacherName', index) }}>
                                            {lecturers && lecturers.length ? lecturers.map(lect => {
                                                return (<option value={lect.id} disabled={disabledTeacherChoose(lect)} key={lect.id} selected={val.teacherName === lect.teacherName ? true : false}>{lect.teacherName}</option>)
                                            }) : ''}
                                        </select>
                                            : `${val.lecturer}`
                                    }
                                </div>
                                <div className="c-rate">
                                    <div className="rate-title">{intl.formatMessage({ id: 'course.teacher' })}</div>
                                    <div>
                                        <Rate value={val.knowledgeRate} onChange={(v) => { changeTeacher(v, 'knowledgeRate', index) }} key="rate_major" allowHalf editable={true} />
                                        {!canEdit ? <span>{val.knowledgeRate}</span> : ''}
                                    </div>
                                </div>
                                <div className="c-rate">
                                    <div className="rate-title">{intl.formatMessage({ id: 'train.teachAtti' })}</div>
                                    <div>
                                        <Rate value={val.attitudeRate} onChange={(v) => { changeTeacher(v, 'attitudeRate', index) }} key="rate_attidute" allowHalf editable={true} />
                                        {!canEdit ? <span>{val.attitudeRate}</span> : ''}

                                    </div>
                                </div>
                                <div className="c-rate">
                                    <div className="rate-title">{intl.formatMessage({ id: 'train.courseInter' })}</div>
                                    <div>
                                        <Rate value={val.interactionRate} onChange={(v) => { changeTeacher(v, 'interactionRate', index) }} key="rate_active" allowHalf editable={true} />
                                        {!canEdit ? <span>{val.interactionRate}</span> : ''}

                                    </div>
                                </div>
                                <div className="c-rate">
                                    <div className="rate-title">{intl.formatMessage({ id: 'train.teachFlex' })}</div>
                                    <div>
                                        <Rate value={val.flexibleRate} onChange={(v) => { changeTeacher(v, 'flexibleRate', index) }} key="rate_classStyle" allowHalf editable={true} />
                                        {!canEdit ? <span>{val.flexibleRate}</span> : ''}

                                    </div>
                                </div>
                                <div className="c-rate">
                                    <div className="rate-title">{intl.formatMessage({ id: 'train.teachClear' })}</div>
                                    <div>
                                        <Rate value={val.explainRate} onChange={(v) => { changeTeacher(v, 'explainRate', index) }} key="rate_tech" allowHalf editable={true} />
                                        {!canEdit ? <span>{val.explainRate}</span> : ''}

                                    </div>
                                </div>
                            </div>

                            <div className="delete-btn">
                                {
                                    canEdit ? <Button className="add-btn" onClick={e => { deleteTeacher(val.tid) }}>-{intl.formatMessage({ id: 'btn.delete' })}</Button>
                                        : <span>{intl.formatMessage({ id: 'train.commentScore' })}：<span className="orange-rate">3.7</span></span>
                                }
                            </div>
                        </div>
                        )
                    }) : ''
                }

            </div>
        )
    }


    const getContent = (val) => {
        return (
            <div className="trainManage" style={{marginBottom:'10px'}}>
                <div className="subtitle">
                    {data.hasLecturers ?<span>{intl.formatMessage({ id: 'num.three' })}、{intl.formatMessage({ id: 'course.comment5Copy' })}</span>:<span>{intl.formatMessage({ id: 'num.two' })}、{intl.formatMessage({ id: 'course.comment5' })}</span>}
                    {
                        !canEdit ? <span>
                            <span style={{ paddingLeft: '5px' }}>{intl.formatMessage({ id: 'course.overallRate' })}：</span>
                            <span className="orange-rate">{val.avgManageRate}</span>
                        </span> : ''
                    }
                </div>
                                          
                <div className="rcontent">
                    <div className="rcontent_title">{intl.formatMessage({ id: 'train.comment3_1' })}</div>
                    <div className="rcontent_rate">
                        <Rate value={canEdit ?arrangeRate: val.arrangeRate} onChange={canEdit ? v => { setArrangeRate(v) } : v => { return }} key="arrangeRate" allowHalf editable={canEdit} />
                        {!canEdit ? <span>{val.arrangeRate}</span> : ''}
                    </div>
                </div>
                <div className="rcontent">
                    <div className="rcontent_title">{intl.formatMessage({ id: 'train.comment3_2' })}</div>
                    <div className="rcontent_rate">
                        <Rate value={canEdit ?serviceRate: val.serviceRate} onChange={canEdit ? v => { setServiceRate(v) } : v => { return }} key="serviceRate" allowHalf editable={canEdit} />
                        {!canEdit ? <span>{val.serviceRate}</span> : ''}
                    </div>
                </div>
                <div className="rcontent">
                    <div className="rcontent_title">{intl.formatMessage({ id: 'train.comment3_3' })}</div>
                    <div className="rcontent_rate">
                        <Rate value={canEdit ?materialsRate:val.materialsRate} onChange={canEdit ? v => { setMaterialsRate(v) } : v => { return }} key="materialsRate" allowHalf editable={canEdit} />
                        {!canEdit ? <span>{val.materialsRate}</span> : ''}
                    </div>
                </div>
                <div className="rcontent">
                    <div className="rcontent_title">{intl.formatMessage({ id: 'train.comment3_4' })}</div>
                    <div className="rcontent_rate">
                        <Rate value={canEdit ?siteFacilityRate:val.siteFacilityRate} onChange={canEdit ? v => { setSiteFacilityRate(v) } : v => { return }} key="siteFacilityRate" allowHalf editable={canEdit} />
                        {!canEdit ? <span>{val.siteFacilityRate}</span> : ''}
                    </div>
                </div>
                <div className="rcontent">
                    <div className="rcontent_title">{intl.formatMessage({ id: 'train.comment3_5' })}</div>
                    <div className="rcontent_rate">
                        <Rate value={canEdit ?teachOrganizationRate:val.teachOrganizationRate} onChange={canEdit ? v => { setTeachOrganizationRate(v) } : v => { return }} key="teachOrganizationRate" allowHalf editable={canEdit} />
                        {!canEdit ? <span>{val.teachOrganizationRate}</span> : ''}
                    </div>
                </div>
                <div className="rcontent">
                    <div className="rcontent_title">{intl.formatMessage({ id: 'train.comment3_6' })}</div>
                    <div className="rcontent_rate">
                        <Rate value={canEdit ?helpfulnessRate:val.helpfulnessRate} onChange={canEdit ? v => { setHelpfulnessRate(v) } : v => { return }} key="helpfulnessRate" allowHalf editable={canEdit} />
                        {!canEdit ? <span>{val.helpfulnessRate}</span> : ''}
                    </div>
                </div>
                <div className="rcontent">
                    <div className="rcontent_title">{intl.formatMessage({ id: 'train.comment3_7' })}</div>
                    <div className="rcontent_rate">
                        <Rate value={canEdit ?strictRate:val.strictRate} onChange={canEdit ? v => { setStrictRate(v) } : v => { return }} key="strictRate" allowHalf editable={canEdit} />
                        {!canEdit ? <span>{val.strictRate}</span> : ''}
                    </div>
                </div>
                <div className="rcontent">
                    <div className="rcontent_title">{intl.formatMessage({ id: 'train.comment3_8' })}</div>
                    <div className="rcontent_rate">
                        <Rate value={canEdit ?recommendabilityRate:val.recommendabilityRate} onChange={canEdit ? v => { setRecommendabilityRate(v) } : v => { return }} key="recommendabilityRate" allowHalf editable={canEdit} />
                        {!canEdit ? <span>{val.recommendabilityRate}</span> : ''}
                    </div>
                </div>
                {data.hasLecturers ?<div className="subtitle">{intl.formatMessage({ id: 'num.four' })}、{intl.formatMessage({ id: 'train.comment4' })}?</div> :<div className="subtitle">{intl.formatMessage({ id: 'num.three' })}、{intl.formatMessage({ id: 'train.comment4' })}?</div>}
                {
                    canEdit ? <TextareaItem key="usr_cpntent" placeholder={intl.formatMessage({ id: 'train.comment4_1' })}
                        rows={5}
                        count={200}
                        maxLength={200}
                        editable={true}
                        onChange={(v) => { setImpressionContent(v) }}
                        value={impressionContent}
                    />
                        : <div className="showAllContain" key="usr_cpntent">{val.impressionContent}</div>
                }

               {data.hasLecturers ? <div className="subtitle">{intl.formatMessage({ id: 'num.five' })}、{intl.formatMessage({ id: 'train.comment4_2' })}</div> : <div className="subtitle">{intl.formatMessage({ id: 'num.four' })}、{intl.formatMessage({ id: 'train.comment4_2' })}</div>}
                {
                    canEdit ? <TextareaItem key="user_opinion" placeholder={intl.formatMessage({ id: 'train.comment4_3' })}
                        rows={5}
                        count={200}
                        maxLength={200}
                        editable={true}
                        onChange={(v) => { setSuggestionsContent(v) }}
                        value={suggestionsContent}
                    />
                        : <div className="showAllContain" key="user_opinion" style={{ marginBottom: '20px' }}>{val.suggestionsContent}</div>
                }

            </div>
        )
    }

    // 不可编辑
    const getComment = (item) => {
        return <div key={item.id} className={!item.isShow ? 'open-comment' : 'close-comment'}>
            {sumCourse(item)}
            {courseContent(item)}
            {data.hasLecturers ? teacherComment(item) : ""}
            {getContent(item)}
            <div className="state-btn" onClick={e => { changeState(item.id) }}>
                <Icon type={item.isShow ? "up" : 'down'} color="#2F5496" size="sm" />
                <span style={{paddingLeft:'5px'}}>{item.isShow ? intl.formatMessage({ id: 'label.Collapse' }): intl.formatMessage({ id: 'label.Expand' })}</span>
            </div>
        </div>
    }
    //可编辑评论列表 
    const getEditComment = () => {
        return (
            <div className="courseComment" >
                <div style={{backgroundColor:"#fff"}}>
                    <SafeArea position='top' />
                </div>
                <div className="mycourseCommentHeader">{headerRender()} </div>

                <div className="mycourseCommontCont">
                    {courseContent()}
                    { data.hasLecturers ?  teacherComment() : ""}
                    {getContent()}
                </div>
                <div className="mycourseCommontBtn" onClick={() => { submitComment() }}>
                    <Button type="primary" className="submitComment-btn">{intl.formatMessage({ id: 'btn.sumbit' })}</Button>
                </div>
            </div>
        )
    }

    const renderGetComment = () => {
        return (
            <div>
                { comments && comments.length ? comments.map((val, index) => {
                    return getComment(val)
                }) : ''
                }
            </div>
        )
    }
console.error('canEdit',canEdit);

    return (
        <div className="rataContentDetail">
            {canEdit ? getEditComment()
                : renderGetComment()
            }
        </div>
    )
}

export default Comment;