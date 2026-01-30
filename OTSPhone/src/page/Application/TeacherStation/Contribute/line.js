import F2 from '@antv/f2';
import _ from 'lodash';
import {memo, useEffect,useState} from "react"
import { FormattedMessage,useIntl  } from 'react-intl';

const Line=({dataSource})=>{
  const intl = useIntl();

  let comparisonData = []

  const chartInit=()=>{
    if(dataSource.labels){
   const {scoreList}={...dataSource};
   let _data=[];
   for (let i = 0; i < scoreList.length; i++) {
      
      const scoreListItem=scoreList[i];
       let average={
         date:scoreListItem.time,
         type:intl.formatMessage({ id: 'teacher.aveGrade' }),
         value:parseInt(scoreListItem.average),
       }
       let min={
        date:scoreListItem.time,
        type:intl.formatMessage({ id: 'teacher.minGrade' }),
        value:parseInt(scoreListItem.min),
      }
      let max={
        date:scoreListItem.time,
        type:intl.formatMessage({ id: 'teacher.maxGrade' }),
        value:parseInt(scoreListItem.max) ,
      }
       _data.push(min);
       _data.push(max);
       _data.push(average);
    }
    comparisonData=_data;
  }
    const chart = new F2.Chart({
      id: 'container',
      pixelRatio: window.devicePixelRatio
    });
    chart.source(comparisonData);
    chart.scale('date', {
      type: 'timeCat',
      tickCount: 3
    });
    chart.scale('value', {
      tickCount: 5,
      min:0,
    });
    chart.axis('date', {
      label: function label(text, index, total) {
        // 只显示每一年的第一天
        const textCfg = {};
        if (index === 0) {
          textCfg.textAlign = 'left';
        } else if (index === total - 1) {
          textCfg.textAlign = 'right';
        }
        return textCfg;
      }
    });
    chart.tooltip({
      custom: true, // 自定义 tooltip 内容框
      onChange: function onChange(obj) {
        const legend = chart.get('legendController').legends.top[0];
        const tooltipItems = obj.items;
        const legendItems = legend.items;
        const map = {};
        legendItems.forEach(function(item) {
          map[item.name] = _.clone(item);
        });
        tooltipItems.forEach(function(item) {
          const name = item.name;
          const value = item.value;
          if (map[name]) {
            map[name].value = value;
          }
        });
        legend.setItems(_.values(map));
      },
      onHide: function onHide() {
        const legend = chart.get('legendController').legends.top[0];
        legend.setItems(chart.getLegendItems().country);
      }
    });
    chart.line().position('date*value').color('type');
    chart.render();
  }

 //表格初始化
 useEffect(() => {
  chartInit();
}, [comparisonData]);

  return <div>
              <canvas id="container" height="280"></canvas>
      </div>
}

export default memo(Line);