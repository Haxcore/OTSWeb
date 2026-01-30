import { Component} from "react";
import "./time.less"
import { getCurrentUserId, updateTaskTempCurrentTime } from "../../util/request.js";
import ImageCode from '../ImageCode'
import { FormattedMessage,useIntl  } from 'react-intl';

//倒计时组件
class CountTime extends Component{
    constructor(props){
        super(props)
        this.state={
           msg:"",
           timeList:[],
           verifyState:false,
           timeNum:'',
           tid:null,//记录当前的计时器对应的任务id
        }
        this.timer=null;
    }
    timeTransition = (ms) => {
        let _this = this;
        const { id,consumTime,checkOnlineTime,checkOnlinePermission} = this.props;

        let maxtime = ms*60; //按秒计算
        let time = consumTime
        function f() {
            const { verifyState,timeList } = _this.state

            if(verifyState){
                if(_this.props.taskType == 'videotask'){
                    let v = document.getElementById("videoo");
                    v.pause();
                }
                return
            }
            
            if (maxtime >= 0) {
                let minutes = Math.floor(maxtime / 60);
                let seconds = Math.floor(maxtime % 60);
                minutes = minutes < 10 ? minutes = '0' + minutes : minutes;
                seconds = seconds < 10 ? seconds = '0' + seconds : seconds;
                let msg = minutes + "分" + seconds + "秒";
                _this.setState({
                    msg: msg,
                    timeNum:maxtime/60
                });
                --maxtime;
            } else {
                clearInterval(_this.timer);
                if (_this.props.completeView) {
                    _this.props.completeView();
                }
                return;
            }
           
            time++
          
            _this.updateTaskRemainTime(time)

            if(checkOnlinePermission && checkOnlineTime >0){
                let flag = timeList.findIndex(el=>{return el == time })
                if( flag >=0 ){
                    _this.setState({ verifyState: true});
                }
            }
        }
         
        this.timer=setInterval(f,1000);
    }

    componentDidMount(){
        const {minViewTime,lastTime}=this.props
        const time = lastTime && lastTime!==minViewTime ? lastTime: minViewTime

        this.timeTransition(time);//根据接口返回的时间
      
        
    }
    successCallback=()=>{ 
        console.error("successCallback");
    }
    componentDidUpdate(prevProps, prevState){
        const {tid} = this.state;
        const { id,minViewTime,lastTime,checkOnlineTime,checkOnlinePermission} = this.props;

        if (lastTime !== prevProps.lastTime) {
            const time = lastTime && lastTime!==minViewTime ? lastTime: minViewTime
            if (tid !== id) {//任务id不同，需要修改tid
                clearInterval(this.timer);
                            
                this.setState({ tid: id,msg:"",timeNum:''});
                this.timeTransition(time);//根据接口或缓存返回的时间
    
                if(checkOnlinePermission && checkOnlineTime>0){
                    let list = []
                    let restTime = minViewTime*60
                    let totalTime = restTime - 30
                    let gap = Math.floor(totalTime / checkOnlineTime)
        
                    for (let i = 0; i < checkOnlineTime; i++) {
                        let time =''
                        time = gap*(i+1)
                        list.push(time)
                    } 
                    console.log('timeList',list);
                    this.setState({ timeList: list});
                }
                
            }
        }
        
    }
    setIsShow=()=>{
        this.setState({ verifyState: false});
        if(this.props.taskType == 'videotask'){
            let v = document.getElementById("videoo");
            v.play();
        }
    }
    componentWillUnmount(){        
        clearInterval(this.timer);
    }

    updateTaskRemainTime = (time) => {
        let v = document.getElementById("videoo");
        let currenttime = this.props.taskType == 'videotask' ? v.currentTime : this.props.finishTime

        updateTaskTempCurrentTime({
            "itemid": this.props.itemId ||this.props.id,
            "remainTime": time,
            "currentTime":currenttime,
            "verifyCount":0,
        })
      }
    
    render (){
        const { msg,verifyState } = this.state;        
        return (<>
            <div className="conTime"><FormattedMessage id="train.needLearn" />：{msg}</div>
            {
                verifyState  ?  <ImageCode isshow={verifyState} setIsShow={this.setIsShow}  successCallback={this.successCallback}/> : ''
            }
        </>
        )
    } 

}

export default CountTime;


 