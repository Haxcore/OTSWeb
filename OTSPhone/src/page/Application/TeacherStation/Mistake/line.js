/*
 * @Date: 2022-10-08 16:48:23
 * @LastEditTime: 2024-06-06 14:35:30
 * @FilePath: \OTSPhone\src\page\Application\TeacherStation\Mistake\line.js
 * @Description: 
 */
import F2 from '@antv/f2';
import { InputItem, List } from 'antd-mobile';
import _ from 'lodash';
import {memo, useEffect} from "react"
import { FormattedMessage,useIntl  } from 'react-intl';

const MistakeBar=({dataSource})=>{
  const intl = useIntl();

  let data = [{
    Name: intl.formatMessage({ id: 'num.ten' }),
    ErrorNumber: 0
  }, {
    Name: intl.formatMessage({ id: 'num.nine' }),
    ErrorNumber: 0
  }, {
    Name: intl.formatMessage({ id: 'num.eight' }),
    ErrorNumber: 0
  }, {
    Name: intl.formatMessage({ id: 'num.seven' }),
    ErrorNumber: 0
  }, {
    Name: intl.formatMessage({ id: 'num.six' }),
    ErrorNumber: 0
  }, {
    Name: intl.formatMessage({ id: 'num.five' }),
    ErrorNumber: 0
  }, {
    Name:intl.formatMessage({ id: 'num.four' }),
    ErrorNumber: 0
  }, {
    Name: intl.formatMessage({ id: 'num.three' }),
    ErrorNumber: 0
  }, {
    Name: intl.formatMessage({ id: 'num.two' }),
    ErrorNumber: 0
  }, {
    Name: intl.formatMessage({ id: 'num.one' }),
    ErrorNumber: 0
  }];
  if(dataSource.errorQuestionList){
    let mistake = dataSource.errorQuestionList.slice(0,10)
    data=mistake.reverse();
  }
  const chartInit=()=>{
    //需要挂载到id名为container的dom元素
    const chart = new F2.Chart({
      id: 'container',
      pixelRatio: window.devicePixelRatio
    });
    
    chart.source(data, {
      value: {
        tickCount: 5
      }
    });
    chart.coord({
      transposed: true
    });
    chart.tooltip({
      showItemMarker: false,
      onShow: function onShow(ev) {
        const items = ev.items;
        items[0].name = null;
        items[0].name = items[0].title;
        //items[0].value = '¥ ' + items[0].value;
      }
    });
    chart.interval().position('Name*ErrorNumber');
    chart.render();
  }
  //表格初始化
  useEffect(() => {
    chartInit();
  }, [dataSource]);
  return <div className="mistakeShow">
              <canvas id="container" height="280"></canvas>
              {/* {
                data.map((e)=>{
                  return <InputItem ley={`${e.Name}_input`} style={{fontSize:"12px"}} placeholder="错题描述" value={e.Name} readOnly>{e.ErrorNumber}</InputItem>
                })
              } */}
      </div>
}

export default memo(MistakeBar);