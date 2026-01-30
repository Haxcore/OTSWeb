/*
 * @Date: 2023-01-05 10:42:24
 * @LastEditTime: 2024-06-04 17:17:43
 * @FilePath: \OTSPhone\src\page\CourseDetail\TaskListDetail\index.js
 * @Description: 
 */
import "./index.less";
import { NavBar, Icon, List, Card } from "antd-mobile";
import { FormattedMessage } from 'react-intl';
 
 
//任务列表详情组件
const TaskListDetail = (props) => {

    
    const {callBack,showBar=false,items={},itemId="",url}=props;
 
    const choose = (item) => {
        const {id,filePath}=item;
        if (callBack) {
            callBack({itemId:id,url:url+filePath});
        }
    }

    
    const headerRender = () => {
        return (<NavBar mode="light" key="nav_bar">
            <FormattedMessage id="course.videoList" />
        </NavBar>
        )
    }

    const getListContent = (data) => {

        return data ? data.map((item, i) => {
            return <Card className="down" key={`${item.id}_Card`} >
                <Card.Body key={`${item.id}_CardBody`}>

                    <List className="Cataloaglist-item"  key={`${item.id}_List`} onClick={() => { choose(item) }} >
                        <div className="Cataloagtask-title li-tema"  >
                            <div className={`bgImage_videotask`}></div>
                            <div className="count" ><FormattedMessage id="course.videoName" />:&nbsp;&nbsp;{item.fileName || item.otherName}</div>
                        </div>
                        <div className="Cataloagtask-notes li-tema need-flex" >
                            <div className="Cataloagtask-notes-date need-flex-1 c-omit" ><FormattedMessage id="course.teacher" />:&nbsp;&nbsp;{item.lectureName}</div>

                            { itemId ===  item.id ?   <div className="Cataloagtask-notes-date video-task-state" ><FormattedMessage id="course.alreadyLearn" /></div> : ""}
                        </div>
                    </List>



                </Card.Body>
            </Card>
        }) : "";


    }

    return (<div className="signDetail" >
        <div className="mysignDetailHeader">{headerRender()} </div>
        <div className="mysignDetailCont">
            {getListContent(items)}
        </div>
    </div>
    )

}

export default TaskListDetail;