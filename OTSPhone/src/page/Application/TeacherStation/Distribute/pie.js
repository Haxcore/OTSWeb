import F2 from '@antv/f2';
import {memo, useEffect} from "react"

const PieDistribute=({dataSource})=>{
  const map = {
    "0-79":  dataSource[0],
    "80-89": dataSource[1],
    "90-94": dataSource[2],
    "95-100":dataSource[3],
  };
  const data = [
  {
    name: '0-79',
    percent: dataSource[0]/100,
    a: '1'
  }, {
    name: '80-89',
    percent: dataSource[1]/100,
    a: '1'
  }, {
    name: '90-94',
    percent: dataSource[2]/100,
    a: '1'
  }, {
    name: '95-100',
    percent: dataSource[3]/100,
    a: '1'
  }];
  const chartInit=()=>{
    //需要挂载到id名为container的dom元素
    const chart = new F2.Chart({
      id: 'container',
      pixelRatio: window.devicePixelRatio
    });
    chart.source(data, {
      percent: {
        formatter: function formatter(val) {
          return val * 100 + '%';
        }
      }
    });
    chart.legend({
      position: 'right',
      itemFormatter: function itemFormatter(val) {
        return val + '  ' + map[val] + '%';
      }
    });
    chart.tooltip(false);
    chart.coord('polar', {
      transposed: true,
      radius: 0.95
    });
    chart.axis(false);
    chart.interval()
      .position('a*percent')
      .color('name', [ '#1890FF', '#13C2C2', '#2FC25B', '#FACC14', '#F04864'])
      .adjust('stack')
      .style({
        lineWidth: 1,
        stroke: '#fff',
        lineJoin: 'round',
        lineCap: 'round'
      })
      .animate({
        appear: {
          duration: 1200,
          easing: 'bounceOut'
        }
      });
      chart.render();
  }
  //表格初始化
  useEffect(() => {
    chartInit();
    return () => {
      // 清除定时器，解绑时间，更新网络状态
      // 以及 componentWillUnmount 执行的内容       
      // 当函数中 Cleanup 函数会按照在代码中定义的顺序先后执行，与函数本身的特性无关
    };
  }, [dataSource]);
  return <div>
              <canvas id="container" height="280"></canvas>
      </div>
}

export default memo(PieDistribute);