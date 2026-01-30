import { Button, Icon,  Modal,  NavBar } from "antd-mobile"
import { useEffect,useCallback } from "react"
 import {Account} from 'sm-js-native'
import { appLogOut,getCurrentToken,updateUserInfoByToken,clearToken} from "../../../util/request"
 import "./index.less"
import { useState } from "react"
import { useContext } from "react"
import { QuestionCircleOutline} from 'antd-mobile-icons'
import { Empty,ProgressBar,Divider } from "antd-mobile-v5";
// import F2 from '@antv/f2';
import F2 from '@antv/f2/lib/index'
import { jsx, Canvas, Chart, Interval, Axis } from '@antv/f2';
import '@antv/f2/lib/interaction/interval-select'; // 必须单独引入

const MyTickits = (props) => {
    const { data,getCurrentDayData } = props

    //表格初始化
    useEffect(() => {
        chartInit();
        return () => {
        // 清除定时器，解绑时间，更新网络状态
        // 以及 componentWillUnmount 执行的内容       
        // 当函数中 Cleanup 函数会按照在代码中定义的顺序先后执行，与函数本身的特性无关
        };
    }, [data]);

    const chartInit=()=>{
        //需要挂载到id名为container的dom元素
        const chart = new F2.Chart({
          id: 'test',
          pixelRatio: window.devicePixelRatio
        });
        chart.source(data, {
            key: {
              tickCount: 5
            }
          });
        // chart.tooltip({
        //   showItemMarker:true,
        //   onShow:(ev)=>{
        //     console.log('ev',ev)
        //   }
        // });
        chart.interval().position('key*value');
        chart.render();
          chart?.interaction('interval-select',{
            onStart:(ev)=>{
              const selected = ev.data;
              if(selected?.key) {
                getCurrentDayData(selected.key)
              }
            }
          })
        
        
    }
    return (
        <div className="MyTickits" >
            <div className="nomal-card">
                <canvas id="test"></canvas>
            </div>
        </div>
    );
}
export default MyTickits;