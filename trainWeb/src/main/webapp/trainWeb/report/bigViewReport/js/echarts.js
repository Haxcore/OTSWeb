$(function () {
    var loopIntervalId = setInterval(() => {
        trainUsage();
    }, 10*1000);

    window.addEventListener('beforeunload', function(event) {
        console.log('离开');
        clearInterval(loopIntervalId);
    });
    trainUsage();
    trainOver();
    traindepHourSummary();
    trainLearnRank()
    ceshis();
    ceshis1();
    ceshis2();
    ceshis3();
    ceshis4();
    function getLanguage(targetID){     
        return sGet(targetID);
    }
    function sGet(key) {
        if (window.localStorage) {
            return window.localStorage.getItem(key);
        }
        else {
           return getCKEY(key);
        }
    }
    function getCKEY(cookieKey) {
        var aCookie = document.cookie.split(";");
        for (var i = 0; i < aCookie.length; i++) {
            console.log(" aCookie["+i+"]:"+ aCookie[i]);
            var aSubCookie = aCookie[i].split("=");
            if (cookieKey == aSubCookie[0].trim()) {
                return unescape(aSubCookie[1].trim());
            }
        }
        return null;
    }
	function trainOver(){
		let trainDom = document.getElementById('trainOverView');
		$.ajax({
            url: "/mainFrame/trainWeb/trainingOverview",
            type: "POST",
            data: {
                token: localStorage.getItem("token")
            },
            success: function(res){
                    let list = [
                    {
                        name: getLanguage('x_0515') + "：",
                        value: res.employeeNum,
                    },
                    {
                        name: getLanguage('x_0516') + "：",
                        value: res.courseNum,
                    },
                    {
                        name: getLanguage('x_0517') + "：",
                        value: res.examinationNum,
                    },
                    {
                        name: getLanguage('x_0518') + "：",
                        value: res.currentCourseHour + "("+ res.courseHourChange+"%)",
                    },
                    {
                        name: getLanguage('x_0519') + "：",
                        value: res.completeExamNum,
                    }
                ]
                    list.forEach(item=>{
                        let li = document.createElement("li");
                        li.innerHTML = item.name+" "+item.value;
                        trainDom.append(li);
                    })
            }
        })
	}
    function trainUsage(){
        let usageDom = document.getElementById("usageTongji");
        $.ajax({
            url: "/mainFrame/trainWeb/usage",
            type: "POST",
            data: {
                token: localStorage.getItem("token")
            },
            success: function(res){
               
                try{
                    let realOnline = document.getElementById("realOnline");
                    let monthPeople = document.getElementById("monthPeople");
                    let monthNum = document.getElementById("monthNum");
                    let weekPeople = document.getElementById("weekPeople");
                    let weekNum = document.getElementById("weekNum");
                    realOnline.innerHTML = res.onlineNum
                    monthPeople.innerHTML = res.monthActiveNum
                    monthNum.innerHTML = "("+res.monthActiveChange+"%)"
                    weekPeople.innerHTML = res.weekActiveNum
                    weekNum.innerHTML = "("+res.weekActiveChange+"%)"
                }catch(e){}
            }
        })
    }
    function traindepHourSummary(){
        let dom = document.getElementById("trainRightTop");
        $.ajax({
            url: "/mainFrame/trainWeb/depHourSummaryStatistics",
            type: "POST",
            data: {
                token: localStorage.getItem("token")
            },
            success: function(res){
                let list = [
                    {
                        name: getLanguage('4000_15') + "：",
                        value: "index",
                    },
                    {
                        name: getLanguage('z_0683') + "：",
                        value: 'name',
                    },
                    {
                        name: getLanguage('auto_2197') + "：",
                        value: 'userNum',
                    },
                    {
                        name: getLanguage('x_0523') + "/h",
                        value: 'totalUseTime',
                    },
                    {
                        name: getLanguage('x_0524') + "/h",
                        value: 'averageUseTime',
                    },
                    {
                        name: getLanguage('x_0525'),
                        value: 'monthActiveNum',
                    },
                ]
                try{
                    let values = JSON.parse(res.data)
                    values.forEach((data, index)=>{
                        let li = document.createElement("li");
                        let divDom = document.createElement("div");
                        divDom.classList.add("fontInner")
                        divDom.classList.add("clearfix")
                        list.forEach(item=>{
                            let span = document.createElement("span");
                            span.innerHTML = item.value == 'index'?index+1:data[item.value]
                            divDom.append(span)
                        })
                        li.append(divDom)
                        dom.append(li);
                    })
                    let removeDom = document.getElementById("trainRightTopLoad")
                    removeDom.style.display = 'none'
                }catch(e){}
            }
        })
    }
    function trainLearnRank(){
        let dom = document.getElementById("trainLeftCenter");
        $.ajax({
            url: "/mainFrame/trainWeb/learningRank",
            type: "POST",
            data: {
                token: localStorage.getItem("token")
            },
            success: function(res){
                let list = [
                    {
                        name: getLanguage('auto_1811'),
                        value: "name",
                    },
                    {
                        name: getLanguage('x_0526'),
                        value: 'detail',
                    },
                    {
                        name: getLanguage('x_0527'),
                        value: 'ontime',
                    },
                    {
                        name: getLanguage('x_0528'),
                        value: 'offtime',
                    },
                    {
                        name: getLanguage('auto_2407'),
                        value: 'totalScore',
                    },
                    {
                        name: getLanguage('auto_2409'),
                        value: 'summaryUseTime',
                    },
                ]
                try{
                    let values = res.data
                    values.forEach((data, index)=>{
                        let li = document.createElement("li");
                        let divDom = document.createElement("div");
                        divDom.classList.add("fontInner")
                        divDom.classList.add("clearfix")
                        list.forEach(item=>{
                            let span = document.createElement("span");
                            if(item.value == 'detail'){
                                span.setAttribute('title', data[item.value])
                            }
                            span.innerHTML = data[item.value]
                            divDom.append(span)
                        })
                        li.append(divDom)
                        dom.append(li);
                    })
                    let removeDom = document.getElementById("trainLeftCenterLoad")
                    removeDom.style.display = 'none'
                }catch(e){}
            }
        })
    }
    function ceshis() {
        $.ajax({
            url: "/mainFrame/trainWeb/examinationScoreReport",
            type: "POST",
            data: {
                token: localStorage.getItem("token")
            },
            success: function(res){
                
                var myChart = echarts.init(document.getElementById('chart1'));
                let keys = ['examinationNum', 'joinNum', 'participateRate', 'passRate', 'averageScore']
                let dataList = []
                keys.forEach(item=>{
                    let arr = []
                    arr.push(res.monthBeforeLast[item])
                    arr.push(res.lastMonth[item])
                    arr.push(res.currentMonth[item])
                    dataList.push(arr)
                })
                option = {
                    /*backgroundColor: '#05163B',*/
                    tooltip: {
                        trigger: 'axis'
                    },
                    toolbox: {
                        show: false,
                    },
                    grid: {
                        top: 'middle',
                        left: '6%',
                        right: '8%',
                        bottom: '0%',
                        top: '15%',
                        containLabel: true
                    },
                    legend: {//图例
                        top: 0,
                        data: [getLanguage('auto_2492'), getLanguage('auto_2389'), getLanguage('x_0529'), getLanguage('auto_2046'), getLanguage('auto_1913')],
                        textStyle: {
                            color: "#fff"
                        }
                    },
                    xAxis: [{
                        type: 'category',
                        data: [getLanguage('x_0530'), getLanguage('auto_764'), getLanguage('x_0531')],
                        axisLabel: {
                            show: true,
                            textStyle: {
                                color: "#ebf8ac" //X轴文字颜色
                            }
                        },
                        axisLine: {
                            lineStyle: {
                                color: '#01FCE3'
                            }
                        },
                    }],
                    yAxis: [{
                        type: 'value',
                        index:0,
                        name:getLanguage('languageType') == 'EN' ? 'Exams' : getLanguage('auto_2492'),
                        offset: 65,
                        position: 'left',
                        nameTextStyle: {
                            color: "#fff" //X轴文字颜色
                        },
                        axisLabel: {
                                formatter: '{value} ',
                                textStyle: {
                                    color: "#4496ec" //X轴文字颜色
                                }
                            },
                            axisLine: {
                                lineStyle: {
                                    color: '#4496ec',
                                    width: 2 
                                }
                            },
                        },
                        {
                            type: 'value',
                            index:1,
                            name: getLanguage('languageType') == 'EN' ? 'Participants' : getLanguage('auto_2389'),
                            nameTextStyle: {
                                color: "#fff" //X轴文字颜色
                            },
                            position: 'left',
                            axisLabel: {
                                formatter: '{value}',
                                textStyle: {
                                    color: "#8869c9" //X轴文字颜色
                                }
                            },axisLine: {
                                lineStyle: {
                                    color: '#8869c9',
                                    width: 2 
                                }
                            },
                        },
                        {
                            type: 'value',
                            index:2,
                            name:getLanguage('x_0529')+"\n"+getLanguage('auto_2046'), 
                            nameTextStyle: {
                                color: "#fff" //X轴文字颜色
                            },
                            position: 'right',
                            axisLabel: {
                                formatter: '{value}',
                                textStyle: {
                                    color: "#2EC7C9" //X轴文字颜色
                                }
                            },axisLine: {
                                lineStyle: {
                                    color: '#01FCE3',
                                    width: 2 
                                }
                            },
                        },
                        {
                            type: 'value',
                            index:3,
                            name: getLanguage('languageType') == 'EN' ? 'Average'+'\n'+'score' : getLanguage('auto_1913'),
                            nameTextStyle: {
                                color: "#fff" //X轴文字颜色
                            },
                            position: 'right',
                            offset: 80,
                            axisLabel: {
                                formatter: '{value}',
                                textStyle: {
                                    color: "#ff0000" //X轴文字颜色
                                }
                            },axisLine: {
                                lineStyle: {
                                    color: '#ff0000',
                                    width: 2 
                                }
                            },
                        }
                    ],
                    series: [
                        {
                            name: getLanguage('auto_2492'),
                            type: 'bar',
                            yAxisIndex: 0,
                            itemStyle: {
                                normal: {
                                    barBorderRadius: 5,
                                    color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
                                        offset: 0,
                                        color: "#00FFE3"
                                    },
                                        {
                                            offset: 1,
                                            color: "#4693EC"
                                        }
                                    ])
                                }
                            },
                            data: dataList[0],
                        },
                        {
                            name: getLanguage('auto_2389'),
                            type: 'bar',
                            yAxisIndex: 1,
                            itemStyle: {
                                normal: {
                                    barBorderRadius: 5,
                                    color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
                                        offset: 0,
                                        color: "#C1B2EA"
                                    },
                                        {
                                            offset: 1,
                                            color: "#8362C6"
                                        }
                                    ])
                                }
                            },
                            data: dataList[1],
                        },
                        {
                            name: getLanguage('x_0529'),
                            type: 'line',
                            yAxisIndex: 2,
                            data: dataList[2],
                            lineStyle: {
                                normal: {
                                    width: 5,
                                    color: {
                                        type: 'linear',

                                        colorStops: [{
                                            offset: 0,
                                            color: '#AAF487' // 0% 处的颜色
                                        },
                                            {
                                                offset: 0.4,
                                                color: '#47D8BE' // 100% 处的颜色
                                            }, {
                                                offset: 1,
                                                color: '#47D8BE' // 100% 处的颜色
                                            }
                                        ],
                                        globalCoord: false // 缺省为 false
                                    },
                                    shadowColor: 'rgba(71,216,190, 0.5)',
                                    shadowBlur: 10,
                                    shadowOffsetY: 7
                                }
                            },
                            itemStyle: {
                                normal: {
                                    color: '#AAF487',
                                    borderWidth: 10,
                                    /*shadowColor: 'rgba(72,216,191, 0.3)',
                                    shadowBlur: 100,*/
                                    borderColor: "#AAF487"
                                }
                            },
                            smooth: true,
                        },
                        {
                            name: getLanguage('auto_2046'),
                            type: 'line',
                            yAxisIndex: 2,
                            data: dataList[3],
                            lineStyle: {
                                normal: {
                                    width: 5,
                                    color: {
                                        type: 'linear',

                                        colorStops: [{
                                            offset: 0,
                                            color: '#F8B854' // 0% 处的颜色
                                        },
                                            {
                                                offset: 0.4,
                                                color: '#DE801C' // 100% 处的颜色
                                            }, {
                                                offset: 1,
                                                color: '#DE801C' // 100% 处的颜色
                                            }
                                        ],
                                        globalCoord: false // 缺省为 false
                                    },
                                    shadowColor: 'rgba(71,216,190, 0.5)',
                                    shadowBlur: 10,
                                    shadowOffsetY: 7
                                }
                            },
                            itemStyle: {
                                normal: {
                                    color: '#F7AD3E',
                                    borderWidth: 10,
                                    /*shadowColor: 'rgba(72,216,191, 0.3)',
                                    shadowBlur: 100,*/
                                    borderColor: "#F7AD3E"
                                }
                            },
                            smooth: true,
                        },
                        {
                            name: getLanguage('auto_1913'),
                            type: 'line',
                            yAxisIndex: 3,
                            data: dataList[4],
                            lineStyle: {
                                normal: {
                                    width: 5,
                                    color: {
                                        type: 'linear',

                                        colorStops: [{
                                            offset: 0,
                                            color: 'red' // 0% 处的颜色
                                        },
                                            {
                                                offset: 0.4,
                                                color: 'red' // 100% 处的颜色
                                            }, {
                                                offset: 1,
                                                color: 'red' // 100% 处的颜色
                                            }
                                        ],
                                        globalCoord: false // 缺省为 false
                                    },
                                    shadowColor: 'red',
                                    shadowBlur: 10,
                                    shadowOffsetY: 7
                                }
                            },
                            itemStyle: {
                                normal: {
                                    color: 'red',
                                    borderWidth: 10,
                                    borderColor: "red"
                                }
                            },
                            smooth: true,
                        }
                    ]
                };
                // 使用刚指定的配置项和数据显示图表。
                myChart.setOption(option);
                window.addEventListener("resize",function(){
                    myChart.resize();
                });
            }
        })
        
    }

    function ceshis1() {
        $.ajax({
            url: "/mainFrame/trainWeb/questionTagDistribution",
            type: "POST",
            data: {
                token: localStorage.getItem("token")
            },
            success: function(res){
                var myChart = echarts.init(document.getElementById('chart2'));
                // let removeDom = document.getElementById("chart5Load")
                // removeDom.style.display = 'none'
                var ydata = [];
                var color = ["#8d7fec", "#5085f2", "#e75fc3", "#f87be2", "#f2719a", "#fca4bb", "#f59a8f", "#fdb301", "#57e7ec", "#cf9ef1"]
                var xdata = [];
                try{
                    let list = res.data
                    list = list.sort((a, b)=>{return b.num - a.num})
                    let sumNum = 0
                    for(let i=0;i<list.length;i++){
                        if(i>8){
                            if(xdata.length <10){
                                xdata.push(getLanguage('education_10'))
                            }
                            sumNum += list[i].num
                        }else{
                            xdata.push(list[i].tag)
                            ydata.push({
                                name: list[i].tag.replace(/(^\s+|\s+$)/g, ''),
                                value:list[i].num
                            })
                        }
                    }
                    if(xdata.length == 10){
                        ydata.push({
                            name: getLanguage('education_10'),
                            value: sumNum
                        })
                    }
                }catch(e){}
        
                option = {
                    /*backgroundColor: "rgba(255,255,255,1)",*/
                    color: color,
                    legend: {
                        orient: "vartical",
                        x: "left",
                        top: "center",
                        left: "53%",
                        bottom: "0%",
                        data: xdata,
                        itemWidth: 8,
                        itemHeight: 8,
                        textStyle: {
                            color: '#fff'
                        },
                        /*itemGap: 16,*/
                        /*formatter:function(name){
                          var oa = option.series[0].data;
                          var num = oa[0].value + oa[1].value + oa[2].value + oa[3].value+oa[4].value + oa[5].value + oa[6].value + oa[7].value+oa[8].value + oa[9].value ;
                          for(var i = 0; i < option.series[0].data.length; i++){
                              if(name==oa[i].name){
                                  return ' '+name + '    |    ' + oa[i].value + '    |    ' + (oa[i].value/num * 100).toFixed(2) + '%';
                              }
                          }
                        }*/
        
                        formatter: function(name) {
                            return '' + name
                        }
                    },
                    tooltip: {
                        textStyle: {
                          color: '#fff'
                        }
                      },
                    series: [{
                        type: 'pie',
                        clockwise: false, //饼图的扇区是否是顺时针排布
                        minAngle: 2, //最小的扇区角度（0 ~ 360）
                        radius: ["20%", "60%"],
                        center: ["30%", "45%"],
                        avoidLabelOverlap: false,
                        itemStyle: { //图形样式
                            smooth: true,
                            borderWidth: 0 // 设置边框宽度为0
                        },
                        label: {
                            normal: {
                                show: false,
                                position: 'center',
                                formatter: '{text|{b}}\n{c} ({d}%)',
                                rich: {
                                    text: {
                                        color: "#fff",
                                        fontSize: 14,
                                        align: 'center',
                                        verticalAlign: 'middle',
                                        padding: 8
                                    },
                                    value: {
                                        color: "#8693F3",
                                        fontSize: 24,
                                        align: 'center',
                                        verticalAlign: 'middle',
                                    },
                                }
                            },
                            emphasis: {
                                show: true,
                                textStyle: {
                                    color: "#fff",
                                    fontSize: 24,
                                }
                            }
                        },
                        data: ydata
                    }]
                };
                myChart.setOption(option);
        
                setTimeout(function() {
                    myChart.on('mouseover', function(params) {
                        if (params.name == ydata[0].name) {
                            myChart.dispatchAction({
                                type: 'highlight',
                                seriesIndex: 0,
                                dataIndex: 0
                            });
                        } else {
                            myChart.dispatchAction({
                                type: 'downplay',
                                seriesIndex: 0,
                                dataIndex: 0
                            });
                        }
                    });
        
                    myChart.on('mouseout', function(params) {
                        myChart.dispatchAction({
                            type: 'highlight',
                            seriesIndex: 0,
                            dataIndex: 0
                        });
                    });
                    myChart.dispatchAction({
                        type: 'highlight',
                        seriesIndex: 0,
                        dataIndex: 0
                    });
                }, 1000);
        
                // 使用刚指定的配置项和数据显示图表。
                /*myChart.setOption(option);*/
                window.addEventListener("resize",function(){
                    myChart.resize();
                });
            }
        })
        
    }
    function ceshis2() {
        var myChart = echarts.init(document.getElementById('chart3'));
        $.ajax({
            url: "/mainFrame/trainWeb/talentDistribution",
            type: "POST",
            data: {
                token: localStorage.getItem("token")
            },
            success: function(res){
                let keys = []
                let objData = []
                let sumNum = 0                
                res?.data?.forEach((item, index)=>{
                    if(index < 9){
                        let showname =(item.typeName.length >10 ? item.typeName.slice(0,10)+"..." :item.typeName) +"("+item.num+getLanguage('y_0214')+")"
                        keys.push(showname)
                        objData.push({
                            name: showname,
                            value: item.num
                        })
                    }else{
                        if(keys.length <10){
                            keys.push(getLanguage('education_10') +"("+sumNum+getLanguage('y_0214')+")")
                        }
                        sumNum += item.num
                    }
                })
                if(keys.length == 10){
                    keys[9] = getLanguage('education_10') +"("+sumNum+getLanguage('y_0214')+")"
                    objData.push({
                        name: getLanguage('education_10') +"("+sumNum+getLanguage('y_0214')+")",
                        value: sumNum
                    })
                }
                let option = {
                    legend: {
                        orient: "vartical",
                        top: "center",
                        left: "1%",
                        bottom: "0%",
                        itemWidth: 8,
                        itemHeight: 8,
                        textStyle: {
                            color: '#fff'
                        },
                        data: keys,
                    },
                    grid: {
                        left: '10%',
                        bottom: '10%',
                        containLabel: true
                    },
                    "series": [{
                        "type": "pie",
                        radius: '75%',
                        "center": ["75%", "50%"],
                        "color": ["#FEE449", "#00FFFF", "#00FFA8", "#9F17FF", "#FFE400", "#F76F01", "#01A4F7", "#FE2C8A", "#f90000", "#8BB6FF"],
                        "labelLine": {
                            show: false,
                        },
                        "label": {
                            show: false, // 隐藏扇形上的文字
                            position: 'center'
                        },
                        "emphasis": {
                            "label": {
                                "show": true,
                                "formatter": "{b|{b}:}  {per|{d}%}  ",
                                "backgroundColor": "rgba(255, 147, 38, 0)",
                                "borderColor": "transparent",
                                "borderRadius": 4,
                                "rich": {
                                    "a": {
                                        "color": "#999",
                                        "lineHeight": 22,
                                        "align": "center"
                                    },
                                    "hr": {
                                        "borderColor": "#aaa",
                                        "width": "100%",
                                        "borderWidth": 1,
                                        "height": 0
                                    },
                                    "b": {
                                        "color": "#fff",
                                        "fontSize": 14,
                                        "lineHeight": 33
                                    },
                                    "c": {
                                        "fontSize": 14,
                                        "color": "#eee"
                                    },
                                    "per": {
                                        "color": "#FDF44E",
                                        "fontSize": 14,
                                        "padding": [5, 6],
                                        "borderRadius": 2
                                    }
                                }
                            }
                        },
                        "data": objData
                    }]
                }
                // 使用刚指定的配置项和数据显示图表。
                myChart.setOption(option);
                window.addEventListener("resize",function(){
                    myChart.resize();
                });
            }
        })
        
        
    }
    function ceshis3() {
        let SeriesData = [{
                name: getLanguage('auto_2491'),
                type: 'bar',
                data: [],
                itemStyle: {
                    normal: {
                        barBorderRadius: 2
                    }
                }
            },
            {
                barGap: '-50%', // 增加偏移量使重叠显示
                name: getLanguage('auto_2389'),
                type: 'bar',
                yAxisIndex: 1,
                data: [],
                itemStyle: {
                    normal: {
                        barBorderRadius: 2
                    }
                }
            },
            {
                name: getLanguage('auto_2079'),
                type: 'line',
                yAxisIndex: 2,
                data: [],
            },
            {
                name: getLanguage('auto_2392'),
                type: 'line',
                yAxisIndex: 3,
                data: [],
                itemStyle: {
                    normal: {
                        barBorderRadius: 2
                    }
                }
            }
        ]
        let keys = ['courseNum', 'joinNum', 'completeRate', 'avgLearnTime']
        $.ajax({
            url: "/mainFrame/trainWeb/courseLearningReport",
            type: "POST",
            data: {
                token: localStorage.getItem("token")
            },
            success: function(res){
                SeriesData.forEach((item, index)=>{
                    let list = []
                    if(index == 2 || index == 3){
                        list.push(+res.monthBeforeLast[keys[index]])
                        list.push(+res.lastMonth[keys[index]])
                        list.push(+res.currentMonth[keys[index]])
                    }else{
                        list.push(res.monthBeforeLast[keys[index]])
                        list.push(res.lastMonth[keys[index]])
                        list.push(res.currentMonth[keys[index]])
                    }
                    
                    item.data = list
                    return item
                })
                var myChart = echarts.init(document.getElementById('chart4'));

                var colors = ['rgb(46, 199, 201)', 'rgb(90, 177, 239)', 'rgb(255, 185, 128)', 'red'];

                option = {
                    color: colors,

                    tooltip: {
                        trigger: 'axis',
                        axisPointer: {
                            type: 'cross'
                        },
                        formatter: function(params) {
                            // 系列
                            let ht = params[0].name + "<br>";

                            for (var i = 0; i < params.length; i++) {

                                // 获取每个系列对应的颜色值
                                ht += '<span style="display:inline-block;margin-right:5px;border-radius:10px;width:10px;height:10px;background-color:' + params[i].color + ';"></span>';
                                // 通过判断指定系列增加 % 符号
                                // 通过判断指定系列增加 % 符号
                                if (option.series[params[i].seriesIndex].type == "line") {
                                    ht += params[i].seriesName + ": " + params[i].value + "<br>";
                                } else {
                                    ht += params[i].seriesName + ": " + params[i].value + "<br>";
                                }
                            }
                            return ht;
                        }
                    },
                    grid: {
                        left: '15%',
                        right: '15%',
                        bottom:'8%',
                    },
                    toolbox: {
                        show: false,
                    },
                    legend: {
                        textStyle: {
                            color: '#fff'
                        },
                        data: [getLanguage('auto_2491'), getLanguage('auto_2389'), getLanguage('auto_2079'), getLanguage('auto_2392')]
                    },
                    // 缩放组件
                    /*dataZoom: {
                        type: 'slider'
                    },*/
                    xAxis: [{
                        type: 'category',
                        axisTick: {
                            alignWithLabel: true
                        },
                        axisLabel: {
                            formatter: '{value} ',
                            textStyle: {
                                color: "#ffffff" //X轴文字颜色
                            }
                        },
                        data: [getLanguage('x_0530'), getLanguage('auto_764'), getLanguage('x_0531')]
                    }],
                    yAxis: [{
                            type: 'value',
                            name: getLanguage('languageType') == 'EN' ? 'Courses' :getLanguage('auto_2491'),
                            min: 0,
                            max: 100,
                            position: 'right',
                            axisLine: {
                                lineStyle: {
                                    color: colors[0]
                                }
                            },
                            axisLabel: {
                                formatter: '{value} '
                            }
                        },
                        {
                            type: 'value',
                            name: getLanguage('languageType') == 'EN' ? 'Participants' :getLanguage('auto_2389'),
                            min: 0,
                            max: 500,
                            position: 'right',
                            offset: 70,
                            axisLine: {
                                lineStyle: {
                                    color: colors[1]
                                }
                            },
                            axisLabel: {
                                formatter: '{value} '
                            }
                        },
                        {
                            type: 'value',
                            name: getLanguage('languageType') == 'EN' ? 'Completion'+'\nrate' :getLanguage('auto_2079'),
                            min: 0,
                            max: 100,
                            offset: 10,
                            position: 'left',
                            axisLine: {
                                lineStyle: {
                                    color: colors[2]
                                }
                            },
                            axisLabel: {
                                formatter: '{value}'
                            }
                        },
                        {
                            type: 'value',
                            name: getLanguage('languageType') == 'EN' ? 'Average '+'\nlearning'+'\ntime' : getLanguage('auto_2392'),
                            min: 0,
                            max: 100,
                            offset: 80,
                            position: 'left',
                            axisLine: {
                                lineStyle: {
                                    color: colors[2]
                                }
                            },
                            axisLabel: {
                                formatter: '{value}'
                            }
                        },
                    ],
                    series: SeriesData
                };
                // 使用刚指定的配置项和数据显示图表。
                myChart.setOption(option);
                window.addEventListener("resize",function(){
                    myChart.resize();
                });
            }
        })
        
    }
    function ceshis4() {
        var myChart = echarts.init(document.getElementById('chart5'));

        $.ajax({
            url: "/mainFrame/trainWeb/trainCommentReport",
            type: "POST",
            data: {
                token: localStorage.getItem("token")
            },
            success: function(res){
                let arr = []
                res.course.forEach(item=>{
                    arr.push(item.overRate)
                })
                let arr1 = []
                res.trainClass.forEach(item=>{
                    arr1.push(item.overRate)
                })
                let arr2 = []
                res.lecturer.forEach(item=>{
                    arr2.push(item.overRate)
                })
                let option = {
                    title: {
                      text: ''
                    },
                    tooltip: {
                      trigger: 'axis',
                      axisPointer: {
                        type: 'shadow'
                      }
                    },
                    axisLabel: {
                        // 设置y轴线上的文字颜色
                        color: '#ffffff'
                    },
                    legend: {
                        textStyle: {
                            color: '#fff'
                        },
                    },
                    grid: {
                      left: '3%',
                      right: '4%',
                      bottom: '3%',
                      containLabel: true
                    },
                    xAxis: {
                        type: 'value',
                        boundaryGap: [0, 0.01],
                        axisLabel: {
                            formatter: '{value} ',
                            textStyle: {
                                color: "#ffffff" //X轴文字颜色
                            }
                        },
                    },
                    yAxis: {
                      type: 'category',
                      data: new Array(10).fill(0).map((_, index)=>{return 'TOP'+(index+1)})
                    },
                    series: [
                      {
                        name: getLanguage('4000_30'),
                        type: 'bar',
                        data: arr,
                        itemStyle: {
                            normal: {
                                color: '#c23531' 
                            }
                        }
                      },
                      {
                        name: getLanguage('3000_78'),
                        type: 'bar',
                        data: arr1,
                        itemStyle: {
                            normal: {
                                color: '#eea23e' 
                            }
                        }
                            
                      },
                      {
                        name: getLanguage('auto_1659'),
                        type: 'bar',
                        data: arr2,
                        itemStyle: {
                            normal: {
                                color: '#987dd2' 
                            }
                        }
                      }
                    ]
                };
                myChart.setOption(option);
                window.addEventListener("resize",function(){
                    myChart.resize();
                });
            }
        })
        // 使用刚指定的配置项和数据显示图表。
        
    }

    function ceshis5() {
        var myChart = echarts.init(document.getElementById('chart_1'));


        // 使用刚指定的配置项和数据显示图表。
        myChart.setOption(option);
        window.addEventListener("resize",function(){
            myChart.resize();
        });
    }


});