import { useEffect, useState, useRef } from "react";
import { Grid, Modal, Button, Popover, Tabs, Radio, Switch, Slider, Form, Toast, ProgressBar  } from 'antd-mobile-v5'
import { ClockCircleOutline } from 'antd-mobile-icons'
import PracticeModal from "../../../components/myTrain/practiceModal";
import { Prompt } from "react-router-dom";

import { OrbitControls } from '../OrbitControls.js';
import illustration from "../../../images/pano/illustration.png";
import helpImg from '../../../images/pano/help.png'
import HistoryIcon from '../../../images/pano/history.png'
import ShouchanIcon from '../../../images/pano/cancelShouchan.png'
import previewImage from '../../../images/pano/previewImage.png'
import NameTipICon from '../../../images/pano/nameTip.png'
import nextPano from "../../../images/pano/arrow_up.svg";
import houtui from "../../../images/pano/houtui-shi.svg"
import qianjin from '../../../images/pano/qianjin-shi.svg'
import arrowdown from "../../../images/pano/arrowdown.svg"
import defaultMock from "../../../images/pano/defaultMock.jpg";
import * as THREE from "three";
import { postJSON, postUploadFile} from "../../../util/request";
import { DecalGeometry } from "../DecalGeometry";

import "./index.less";
import {ReactComponent as OpenAllPano} from '../../../images/pano/shangyibu.svg'
import {CSS2DObject,CSS2DRenderer} from 'three/examples/jsm/renderers/CSS2DRenderer'
import PreviewImage from "../../../components/previewImage";
import { FormattedMessage,useIntl  } from 'react-intl';

const PanoramaPractice = (props) => {
    let scene = useRef(null);
    let camera = useRef(null);
    let materialRef = useRef(null)
    let controls = useRef(null);
    let renderer = useRef(null);
    const intl = useIntl();
    
    //存放所有步骤的坐标位置
    let [stepData, setStepData] = useState()
    let [stepIndex, setStepIndex] = useState(0);//当前完成步骤的序号
    let [showStepMessage, setShowStepMessage] = useState(false); // 查看全部步骤弹框
    let [showStepDetail, setShowStepDetail] = useState(false); // 查看当前步骤详细信息
    // let [isShowDelete, setIsShowDelete] = useState(false);//是否显示删除节点选项
    let mesh = useRef()
    let [visible, setVisible] = useState(false);  // 鼠标右键选项框
    let [createPosition, setCreatePosition] = useState();  // 创建节点的坐标
    const [createTextPosition, setCreateTextPosition] = useState()//创建节点时，上面的文字坐标
    let [addNodeInfoData, setAddNodeInfoData] = useState()//当前修改的节点数据
    // let [loading, setLoading] = useState(false);
    const [tableData, setTableData] = useState([]);//步骤表格完整数据

    let [imageCarousel, setImageCarousel] = useState([])//左侧展示多个场景的
    // let [showValveModal, setShowValveModal] = useState(false)
    // let [showInterModal,setShowInterModal] = useState(false)
    // let [allInterList, setAllInterList] = useState([])
    // const [interValue, setInterValue] = useState('')
    //const [interLabel, setInterLabel] = useState('')
   // const [entryType, setEntryType] = useState('')//场景入口类型
    const [valveList, setValveList] = useState([])//全部成绩的阀门数据
    //const [valveType, setValveType] = useState(0)
    const [clickSlide, setClickSlide]=useState(0)//左侧全部场景的当前展示场景下标
    const [showValveDetailModal, setShowValveDetailModal] = useState(false)
    const [openValveContent, setOpenValveContent] = useState()
    const [valveSwitch, setValveSwitch] = useState(false)
    const [authority, setAuthority] = useState(2)//管理员1，学员2
    const [showAllPano, setShowAllPano] = useState(false)
    const [deleteFaId, setDeleteFaId] = useState('')
    const [openRemark, setOpenRemark] = useState(false);
    const [openPanoTip, setOpenPanoTip] = useState(false)
    const [finishStepNum, setFinishStepNum] = useState(0)
    const [percentStep, setPercentStep] = useState(0)
    const [valveValues, setValveValues] = useState({})//所有阀门的数据map对象
    const [sliderFlowRate, setSliderFlowRate] = useState(0)
    //判断上一步和下一步是否可以点击
    const [disableLeftNext, setDisabledLeftNext] = useState(false)
    const [disableRightNext, setDisabledRightNext] = useState(false)
    //是否已经发布
    const [disabledChangeBtn, setDisabledChangeBtn] = useState(false)
    //websocket参数
    /* #region websocket初始化 */
    const rendererCSS2d = useRef(null);
    const wsRef = useRef(null);
    const [valueName, setValueName] = useState()
    const [tagIds, setTagIds] = useState([])
    const [cssObjList, setCssObjList] = useState([])//全部场景入口id
    const [stepIdList, setStepIdList] = useState()//全部场景入口id
    // const [alarmOptionList, setAlarmOptionList] = useState([])
    // const [showEntryText, setShowEntryText] = useState(false)
    const initialDistance = useRef();
    const previousDistance = useRef();
    const scaleFactor = useRef(1);
    //手机端右键替代
    const [stepScrollMax, setStepScrollMax] = useState(10)
    const [isCollected, setIsCollected] = useState(false)
    const [isSubmit, setIsSubmit] = useState(false)
    const [isCenter, setIsCenter] = useState('')
    const [custom_back, setCustom_back] = useState(false)
    const [needBack, setNeedBack] = useState(true)
    const [hcustom_back, setHCustom_back] = useState(false)
    const [hneedBack, setHNeedBack] = useState(true)
    const [isSeeTrain, setIsSeeTrain] = useState(false)
    const isInitCursor = useRef(true)
    const intervalId = useRef()//延迟加载全景图片的interval的id
    const g_tips = intl.formatMessage({ id:'label.step' })
    let columns = [
        // {
        //     title: '状态',
        //     dataIndex: 'state',
        //     width: 80,
        //     render: (_, item, index) => (resStateText(item))
        // },
        {
            title:intl.formatMessage({ id: 'label.name' }),
            dataIndex: "title",
            width: 150,
            render: (_, item, index) => (<div style={{width: 'calc(100% - 2.7rem)', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap'}} title={item.title}>{item.title}</div>)
        },
        {
            title: intl.formatMessage({ id: 'label.tip' }),
            dataIndex: "tip",
            render: (_, item, index) => (<div style={{width: 'calc(100% - 2.7rem)', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap'}} title={item.tip}>{item.tip}</div>)
        },
        {
            title: intl.formatMessage({ id: 'label.szcj' }),
            dataIndex: "scene",
            render: (_, item, index) => (<span>第{item.scene+1}个场景</span>)
        },
    ];
   
    const helpPopContent=(
        <div>
            <p style={{margin:0}}>1：{<FormattedMessage id="pano.firstClickNode" />}</p>
        </div>
    )
    useEffect(async () => {
        if(props?.location?.pathname.indexOf('seeTrain')>-1 || props?.match?.url.indexOf('seeTrain')>-1){
            setIsSeeTrain(true)
        }else{
            setIsSeeTrain(false)
        }
        setIsCenter(props.location?.params?.type)
        // 添加事件监听器
        window.addEventListener('touchstart', onTouchStart, false);
        window.addEventListener('touchmove', onTouchMove, false);
        window.addEventListener('touchend', onTouchEnd, false);

        await getMockImg()
        animate();
        window.addEventListener("resize", onWindowResize, false);

        return ()=> {
            const canvas = document.getElementById("scene-check-board");
            if(canvas && canvas.querySelector('canvas')){
                canvas.removeChild(canvas.querySelector('canvas'))
            }
            cssObjList.forEach(item=>{
                let dom = document.getElementById(item)
                if(dom){
                    dom.remove()
                }
            })
        }
    }, [props?.location?.pathname, props?.match?.url]);
    useEffect(()=>{
        let intervalId = ''
        if(isInitCursor.current){
            intervalId = setInterval(()=>{
                if(scene?.current?.children?.length>0 && valveList && valveList[clickSlide] && stepData && stepData[clickSlide] && imageCarousel && imageCarousel.length>0){
                    valveList[clickSlide].forEach(item=>{
                        if(item.panoId == stepData[clickSlide].id){
                            addCursorCom(item, imageCarousel)
                        }
                    })
                    clearInterval(intervalId)
                }
                if(!valveList || !valveList[clickSlide] || !stepData || !stepData[clickSlide] || imageCarousel.length == 0){
                    clearInterval(intervalId)
                }
            }, 1000)
        }
        
        return () => {
            clearInterval(intervalId)
        };
    }, [stepData, valveList, clickSlide, imageCarousel])
    function calculateDistance(touches) {//返回两个手指的距离
        if (touches.length >= 2) {
          var dx = touches[0].clientX - touches[1].clientX;
          var dy = touches[0].clientY - touches[1].clientY;
          return Math.sqrt(dx * dx + dy * dy);
        }
        return 0;
    }
      
    function onTouchStart(event) {
        if (event.touches.length >= 2) {
          initialDistance.current = calculateDistance(event.touches);
          previousDistance.current = initialDistance.current;
        }
    }
      
    function onTouchMove(event) {
        if (event.touches.length >= 2) {
            var currentDistance = calculateDistance(event.touches);
        
            if (initialDistance.current !== null && previousDistance.current !== null) {
                scaleFactor.current *= currentDistance / previousDistance.current;
            }
            previousDistance.current = currentDistance;
        
            if(scaleFactor.current<=1){
                scaleFactor.current =1
            }
            if(scaleFactor.current >= 8){
                scaleFactor.current = 8
            }
            // 根据缩放因子来进行相应操作，例如调整元素的缩放或画布的缩放等
            camera.current.fov = 80 - 5*scaleFactor.current
            camera.current.updateProjectionMatrix()
        }
    }
    
    function onTouchEnd(event) {
        initialDistance.current = null;
        previousDistance.current = null;
    }
    const resStateText=(data)=>{
        let radiuColor = ''
        if(data.state){
            radiuColor = data.isOverExam?'#83db83':'#e9c282'
        }else{
            radiuColor = 'red'
        }
        let element = <div style={{width: '8px', height: '8px', borderRadius: '4px', backgroundColor: radiuColor}}></div>
        return element
    }
    const tableHead=()=>{
        let dom = <div style={{display: 'flex', alignItems:'center'}}>
            <div style={{width: '8px', height: '8px', borderRadius: '4px', backgroundColor: '#83db83', marginLeft: '20px', marginRight: '5px'}}></div><FormattedMessage id="label.finish" />
            <div style={{width: '8px', height: '8px', borderRadius: '4px', backgroundColor: 'red', marginLeft: '10px', marginRight: '5px'}}></div><FormattedMessage id="label.unfinished" />
            <div style={{width: '8px', height: '8px', borderRadius: '4px', backgroundColor: '#e9c282', marginLeft: '10px', marginRight: '5px'}}></div><FormattedMessage id="label.UNpass" />
        </div>
        return dom
    }
    const clickStep = (e)=>{
        setVisible(false);
        onMouseClick(e)
    }
    //查看答题进度
    const getAnswerPercent=(tableList)=>{
        if(authority!=1){
            let finishNum = 0
            tableList.forEach(item=>{
                if(item.state){
                    finishNum++
                }
            })
            setFinishStepNum(finishNum)
            let percentNum = tableList.length>0?Math.floor(finishNum/tableList.length*100):0
            setPercentStep(percentNum)
        }
    }
    //只在初始化的时候对数据处理, isCreate判断是否需要重新计算禁用下一步
    const updateStepTable=()=>{
        let param = {
            id: props.match.params.id
        }
        return new Promise((result, reject)=>{
            postJSON('/trainPano/panoPractice/checkPanoPractice', param).then(res=>{
                try{
                    
                    let panoSceneStr = res.data.data.panoScenes;
                    let list = JSON.parse(panoSceneStr);
                    list.sort((a, b)=>{return a.sequence - b.sequence})
                    let tableList = []
                    let valveLists = []
                    for(let i=0;i<list.length;i++){
                        let valueItem = []
                        let nodeList = JSON.parse(list[i].panoNodes);
                        for(let j=nodeList.length-1;j>=0;j--){
                            if(nodeList[j].valve){
                                nodeList[j].panoId = list[i].id
                                valueItem.push(nodeList[j])
                                nodeList.splice(j, 1)
                            }
                        }
                        list[i].panoNodes = JSON.stringify(nodeList)
                        valveLists.push(valueItem)
                    }
                    //!将阀门和场景入口等数据抽离出来，不和步骤数据放一起
                    setValveList(valveLists)
                    for(let i=0;i<list.length;i++){
                        let nodeList = JSON.parse(list[i].panoNodes);
                        list[i].panoNodes = nodeList
                        for(let j=0;j<nodeList.length;j++){
                            nodeList[j].scene = i
                            nodeList[j].parentId = list[i].id
                            tableList.push(nodeList[j])
                        }
                        
                    }
                    
                    setStepData(list)

                    setValveList(valveLists)
                    let map = {}
                    let addEntryId = ''
                    valveLists[clickSlide].sort((a, b)=>{return b.createTime - a.createTime})
                    valveLists[clickSlide].forEach(item=>{
                        map[item.id] = {
                            valveState: item?.valveState,
                            flowRate: item?.flowRate,
                            device: item?.device
                        }
                    })
                    if(valveLists[clickSlide][0]){
                        let item = valveLists[clickSlide][0]
                        addEntryId = JSON.parse(JSON.stringify(item))
                    }
                    setValveValues(map)
                    getAnswerPercent(tableList)
                    
                    
                    tableList.sort(function(a, b) {
                        return a.createTime > b.createTime ? 1 : -1;
                    });
                    tableList.forEach((item, index)=>{
                        let obj = JSON.parse(JSON.stringify(item))
                        item.index = index+1
                        return obj
                    })
                    setTableData(tableList)
                }catch(e){
                    
                }
            })
        })
    }
    const getMockImg = ()=>{
        let param = {
            id: props.match.params.id
        }
        return new Promise((result, reject)=>{
            postJSON('/trainPano/panoPractice/checkPanoPractice', param).then(res=>{
                try{
                    setIsCollected(res?.data?.data?.isCollected)
                    setIsSubmit(res?.data?.data?.isSubmit)
                    setDisabledChangeBtn(res.data.data.pubState)
                    let panoSceneStr = res.data.data.panoScenes;
                    let list = JSON.parse(panoSceneStr);
                    list.sort((a, b)=>{return a.sequence - b.sequence})
                    let xyObj = null
                    let startTip = null
                    let tableList = []
                    let valveLists = []
                    for(let i=0;i<list.length;i++){
                        let valueItem = []
                        let nodeList = JSON.parse(list[i].panoNodes);
                        for(let j=nodeList.length-1;j>=0;j--){
                            if(nodeList[j].valve){
                                nodeList[j].panoId = list[i].id
                                valueItem.push(nodeList[j])
                                nodeList.splice(j, 1)
                            }
                        }
                        list[i].panoNodes = JSON.stringify(nodeList)
                        valveLists.push(valueItem)
                    }
                    //!将阀门和场景入口等数据抽离出来，不和步骤数据放一起
                    setValveList(valveLists)
                    for(let i=0;i<list.length;i++){
                        let nodeList = JSON.parse(list[i].panoNodes);
                        list[i].panoNodes = nodeList
                        for(let j=0;j<nodeList.length;j++){
                            nodeList[j].scene = i
                            nodeList[j].parentId = list[i].id
                            tableList.push(nodeList[j])
                        }
                        
                    }
                    setStepData(list)
                    setImageCarousel(list)
                   

                    getAnswerPercent(tableList)


                    tableList.sort(function(a, b) {
                        return a.createTime > b.createTime ? 1 : -1;
                    });
                    tableList.forEach((item, index)=>{
                        let obj = JSON.parse(JSON.stringify(item))
                        item.index = index+1
                        return obj
                    })
                    for (let i=0;i<list.length;i++) {
                        let nodeList = list[i].panoNodes
                        if(list[i].id == props.match.params.panoId){
                            setClickSlide(i)

                            

                            xyObj = {x: i, y: (nodeList.length>0?0:-1)}
                            if(nodeList[0]){
                                let startIndex = tableList.findIndex(v=>{return v.id == nodeList[0].id})
                                setStepIndex(tableList[startIndex].index)
                            }else{
                                let lastI = getLastPano(i, list)
                                setDisabledLeftNext(lastI == -1)
                                let endI = getEndPano(i, list)
                                setDisabledRightNext(endI == -1)
                            }
                            startTip = nodeList.length>0?nodeList[0]:null
                            break;
                        }
                    }
                    //查找与当前打开场景相同的，list是全部场景
                    setTableData(tableList)
                    
                    //初始化画图的时候，拿不到最新的stepData，所以放这里初始化
                    init(list, xyObj, valveLists);
                    changeTip(startTip)
                    result(list)
                }catch(err){
                    reject(null)
                }
            }).catch(err=>{
                reject(null)
            })
        })
    }
    function getTexturesFromAtlasFile( atlasImgUrl, tilesNum ) {
        const textures = [];
        for ( let i = 0; i < tilesNum; i ++ ) {
            textures[ i ] = new THREE.Texture();
        }
        new THREE.ImageLoader()
            .load( atlasImgUrl, ( image ) => {

                let canvas, context;
                const tileWidth = image.height;

                for ( let i = 0; i < textures.length; i ++ ) {

                    canvas = document.createElement( 'canvas' );
                    context = canvas.getContext( '2d' );
                    canvas.height = tileWidth;
                    canvas.width = tileWidth;
                    context.drawImage( image, tileWidth * i, 0, tileWidth, tileWidth, 0, 0, tileWidth, tileWidth );
                    textures[ i ].image = canvas;
                    textures[ i ].needsUpdate = true;
                }
            } );

        return textures;

    }
    function loadImage(url){
        return new Promise((resolve, reject)=>{
            const image = new Image();
            image.src = url;
            image.onload=()=>resolve(image)
        })
    }
    const uploadBigImg=(textures)=>{
        //!加载高清图片
        const materials2 = [];
        for ( let i = 0; i < 6; i ++ ) {
            materials2.push( new THREE.MeshBasicMaterial( { map: textures[ i ] } ) );
        }
        let num = 0
        //!这里的时间不一定，如果前面的模糊图加载时间太长，这里的1秒就得加长
        intervalId.current = setTimeout(()=>{
            console.log(scene.current);
            for(let i=0;i<6;i++){
                mesh.current.material[num] = materials2[num]
                num++
            }
        }, 1000)
    }
    const threeAddImage = async(list, xyData)=>{
        // 创建球体几何对象
        let mockUrl = xyData?list[xyData.x]:null

        if(list[xyData.x].renderStyle && list[xyData.x].renderStyle == 1){
            var skyGeometry = new THREE.BoxGeometry(500, 500, 500); 
            const image = await loadImage('/mainFrame/Resource'+mockUrl.imgServerPath)
			const canvas = document.createElement('canvas');
            const context = canvas.getContext('2d');
            canvas.width = window.innerHeight*6; // 设置所需的模糊图像宽度
            canvas.height = window.innerHeight; // 设置所需的模糊图像高度
            context.drawImage(image, 0, 0, canvas.width, canvas.height);
            context.filter = 'blur(5px)'; // 调整模糊程度
            context.drawImage(canvas, 0, 0, canvas.width, canvas.height, 0, 0, canvas.width, canvas.height);
            context.getImageData(0, 0, canvas.width, canvas.height);
            const blurredDataURL = canvas.toDataURL();
            const lanjiazai = getTexturesFromAtlasFile( blurredDataURL, 6 ); 
            const textures = getTexturesFromAtlasFile('/mainFrame/Resource'+mockUrl.imgServerPath, 6 );
            const materials = [];

            for ( let i = 0; i < 6; i ++ ) {
                materials.push( new THREE.MeshBasicMaterial( { map: lanjiazai[ i ] } ) );
            }

            mesh.current = new THREE.Mesh(skyGeometry, materials); 
            skyGeometry.scale(-1, 1, 1);
            console.log(scene.current);
            scene.current.add(mesh.current)
            uploadBigImg(textures)
        }else{
            const geometry = new THREE.SphereGeometry(500, 320, 16);
        
            geometry.scale(-1, 1, 1); // 伸缩
    
            // 加载一张图片返回纹理对象
            const texture = new THREE.TextureLoader().load(mockUrl?.imgServerPath?'/mainFrame/Resource'+mockUrl?.imgServerPath : defaultMock);
            // 基础网格材质，不受光照影响的材质
            materialRef.current = new THREE.MeshBasicMaterial({ map: texture });
            mesh.current = new THREE.Mesh(geometry, materialRef.current); // 网格模型对象
            scene.current.add(mesh.current); // 添加到场景中
        }
    }
    let isDown = false
    const init = (list, xyData, valveLists) => {
        const canvas = document.getElementById("scene-check-board");

        // 透视投影相机
        camera.current = new THREE.PerspectiveCamera(75, window.innerWidth / window.innerHeight, 1, 1000);
        camera.current.position.set( 0, 0, 0 );
        // 创建场景对象
        scene.current = new THREE.Scene();

        threeAddImage(list, xyData)
        let map = {}
        if(xyData){
            valveLists[xyData?.x].forEach(item=>{
                if(item.panoId == props.match.params.panoId){
                    //addCursorCom(item, list)
                    map[item.id] = {
                        valveState: item?.valveState,
                        flowRate: item?.flowRate,
                        device: item?.device
                    }
                }
            })
        }
        
        setValveValues(map)
        
        // 创建渲染器对象
        renderer.current = new THREE.WebGLRenderer({
            preserveDrawingBuffer: true
        });
        renderer.current.setPixelRatio(window.devicePixelRatio);
        renderer.current.setSize(window.innerWidth, window.innerHeight);
        canvas.appendChild(renderer.current.domElement); // body元素中插入canvas对象
        canvas.style.touchAction = "none";
        //创建2d渲染器
        rendererCSS2d.current=new CSS2DRenderer();
        rendererCSS2d.current.setSize( window.innerWidth, window.innerHeight );
        rendererCSS2d.current.domElement.style.position = 'absolute';
        rendererCSS2d.current.domElement.style.top = 0;
        // rendererCSS2d.current.domElement.style.pointerEvents = 'none';
        canvas.appendChild(rendererCSS2d.current.domElement);

        controls.current = new OrbitControls(camera.current, rendererCSS2d.current.domElement);
        controls.current.listenToKeyEvents( window ); // optional
        controls.current.enableDamping = true;
        // controls.current.target.set( 0, 0.5, 0 )
        controls.current.dampingFactor = 0.05;
        controls.current.screenSpacePanning = false;
        controls.current.minZoom = 0;
        controls.current.maxZoom = 0;
        controls.current.minDistance = 300;
        controls.current.maxDistance = 300;
        controls.current.maxPolarAngle = Math.PI*2;
        controls.current.minPolarAngle = -Math.PI*2;
        controls.current.enablePan = false;
        controls.current.rotateSpeed = 0.5

        // 添加鼠标事件
        canvas.addEventListener("pointerdown", function(e){
            isDown = true
        });
        canvas.addEventListener("pointerup", function(event){
            isDown = false
        });
        canvas.addEventListener("pointermove", ()=>{
            // if(isDown){
            //     controls.current.target.set(0,0,0)
            // }
        })

        document.getElementById("scene-check-board").addEventListener("wheel", onDocumentMouseWheel);

        document.addEventListener("dragover", function (event) {
            event.preventDefault();
            event.dataTransfer.dropEffect = "copy";
        });

        document.addEventListener("dragenter", function () {
            document.body.style.opacity = 0.5;
        });

        document.addEventListener("dragleave", function () {
            document.body.style.opacity = 1;
        });
        
        window.addEventListener("resize", onWindowResize);
    };
    //窗口改变，更新渲染
    const onWindowResize = () => {
        camera.current.aspect = window.innerWidth / window.innerHeight;
        camera.current.updateProjectionMatrix(); // 相机属性发生了变化，需要更新投影矩阵
        renderer.current.setSize(window.innerWidth, window.innerHeight);
        renderer.current.render(scene.current, camera.current);
        rendererCSS2d.current.setSize(window.innerWidth, window.innerHeight)
        rendererCSS2d.current.render(scene.current, camera.current);
    };
    //判断有没有点击到添加的小图标
    const isClickDemo = (e)=>{
        //1：点击地图，2：点击步骤， 3：点击阀门  4:点击下一个场景
        let raycaster = new THREE.Raycaster();
        let mouse = new THREE.Vector2(); // 定义贴图宽高尺寸的二维向量
        // 通过鼠标点击的位置计算出raycaster所需要的点的位置，以屏幕中心为原点，值的范围为-1到1.
        mouse.x = (e.clientX / document.querySelector("#scene-check-board").clientWidth) * 2 - 1;
        mouse.y = 1 - (e.clientY / document.querySelector("#scene-check-board").clientHeight) * 2;
        raycaster.setFromCamera(mouse, camera.current);
        // 将标签精灵数据放进来做视线交互
        let intersects = raycaster.intersectObjects(scene.current.children);
        if (intersects.length > 0 && intersects[0].object.isSprite) {
            if(intersects[0].object.content && intersects[0].object.content.valve != null){
                if(intersects[0].object.content.valve == '1' || intersects[0].object.content.valve == '2'){
                    setDeleteFaId(intersects[0].object.content.id)
                    setOpenValveContent(intersects[0].object.content)
                    return {
                        type: 3,
                        value: intersects[0].object.content.id
                    }
                }
            }
            return 2
        }
        if(intersects.length > 1 && (intersects[1].object.isObject3D || intersects[0].object.isObject3D)){
            let content = intersects[0].object.content || intersects[1].object.content
            if(content && content.valve != null){
                if(content.valve == '1' || content.valve == '2'){
                    setDeleteFaId(content.id)
                    setOpenValveContent(content)
                    return {
                        type: 3,
                        value: content.id
                    }
                }else{
                    setDeleteFaId(content.id)
                    setOpenValveContent(content)
                    return {
                        type: 4,
                        value: content.valve,
                        id: content.id
                    }
                }
            }
        }
        return 1
    }
    //将二维坐标转换为三维坐标
    function checkIntersection( x, y ) {
        if ( mesh.current === undefined ) return;
        let mouse = new THREE.Vector2();
        mouse.x = ( x / window.innerWidth ) * 2 - 1;
        mouse.y = - ( y / window.innerHeight ) * 2 + 1;
        let raycaster = new THREE.Raycaster();
        const intersects = [];
        raycaster.setFromCamera( mouse, camera.current );
        raycaster.intersectObject( mesh.current, false, intersects );
        return intersects[0].point
    }


    //左键单击屏幕
    const onMouseClick = (e) => {
        let data = tableData[stepIndex-1]
        e.preventDefault();
        setVisible(false);
        let clickType = isClickDemo(e)
        if(clickType == 2){
            setAddNodeInfoData(data)
            setShowStepDetail(true);
            e.stopPropagation()
        }else if(clickType && clickType.type == 3){
            let obj = valveValues[clickType.value]
            if(obj != undefined){
                if(obj.flowRate != undefined){
                    setSliderFlowRate(obj.flowRate)
                }
                if(obj.valveState != undefined){
                    setValveSwitch(obj.valveState)
                }
            }
            setValueName(obj.device)
            setShowValveDetailModal(true)
        }else if(clickType == 1){
            setShowStepDetail(false);
        }else{
            // 跳下一个场景
            const fIndex = imageCarousel.findIndex(v => {
                return v.id === clickType.value;
            })
            if(fIndex == -1){
                Toast.show(intl.formatMessage({ id: 'pano.config16' }))
            }else{
                let valves = JSON.parse(JSON.stringify(valveList[clickSlide]))
                let winDom = document.body
                let winEle = document.createElement('div')
                winEle.style.position = 'fixed'
                winEle.style.width = '100vw'
                winEle.style.height = '100vh'
                winEle.style.left = '0'
                winEle.style.top = '0'
                winEle.style.background = 'transparent'
                let id = 'toNextPano'+Math.random()
                winEle.id = id
                winDom.appendChild(winEle)
                valves.forEach(item=>{
                    if(item.id == clickType.id){
                        camera.current.position.set( -item.positionX, -item.positionY, -item.positionZ)
                        let index = 0
                        let xLen = item.positionX
                        let yLen = item.positionY
                        let zLen = item.positionZ
                        let control = setInterval(()=>{
                            if(index >= 8){
                                clearInterval(control)
                            }
                            index++
                            controls.current.target.set((index/20)*xLen, (index/20)*yLen, (index/20)*zLen)    
                        }, 50)
                    }
                })
                // 跳下一个场景
                setTimeout(()=>{
                    let dom = document.getElementById(id)
                    dom && dom.remove()
                    controls.current.target.set(0,0,0) 
                    changePano(imageCarousel[fIndex], fIndex)
                }, 500)
            }
        }
    };
    
    
    //!删除单个阀门
    const deleteMeshValve = (stepIdList)=>{
        let index = scene.current.children.findIndex(v=>{
            if(v.content){
                return v?.content.id == stepIdList
            }else{
                return false
            }
        })
        let dom = document.getElementById(scene.current.children[index].children[0].element.id)
        if(dom){
            dom.remove()
        }
        if(index>=0){
            scene.current.children.splice(index, 1)
        }
    }
    const onDocumentMouseWheel = (event) => {
        const fov = camera.current.fov + event.deltaY * 0.05;
        camera.current.fov = THREE.MathUtils.clamp(fov, 10, 90); // 设置阵列模式
        camera.current.updateProjectionMatrix();
    };
    const animate = () => {
        requestAnimationFrame(animate); // setInterval()，浏览器周期渲染
        update();
    };
    // 切换视角switchPerspective
    const update = () => {
        controls.current.update();
        renderer.current.render(scene.current, camera.current);
        rendererCSS2d.current.render(scene.current, camera.current);
    };

    // 创建Sprite对象
    const toSprite = (object) => {
        let nodeTexture = new THREE.TextureLoader().load(illustration);
        let material = new THREE.SpriteMaterial({ map: nodeTexture, color: 0xffffff});
        let sprite = new THREE.Sprite(material);
        sprite.scale.set(60, 60, 1);
        //加50，加载出来的小图标就能渲染完整
        sprite.position.set(object.positionX<0?object.positionX+20:object.positionX-20, object.positionY<0?object.positionY+20:object.positionY-20, object.positionZ<0?object.positionZ+20:object.positionZ-20);
        sprite.content = object;
        return sprite;
    };
    //添加阀门小组件
    const addCursorCom = (object, list)=>{
        const orientation = new THREE.Euler();
        orientation.copy( camera.current.rotation );
        object['directPositionX'] && (orientation.x = object['directPositionX'])
        object['directPositionY'] && (orientation.y = object['directPositionY'])
        object['directPositionZ'] && (orientation.z = object['directPositionZ'])
        if(list){
            let index = list.findIndex(v=>{return v.id == object.valve})
            object.valveName = list[index]?.name || ''
        }
        if(object.entryType && object.entryType == 'bottom'){
            DeCalPng(object, orientation, arrowdown)
            return;
        }else if(object.entryType && object.entryType == 'left'){
            DeCalPng(object, orientation, houtui)
            return;

        }else if(object.entryType && object.entryType == 'right'){
            DeCalPng(object, orientation, qianjin)
            return;
        }else if(object.entryType && object.entryType == 'up'){
            DeCalPng(object, orientation, nextPano)
            return;
        } 
    }
    const DeCalPng=(object, nextObj,  pointer)=>{
        const positionXYZ = new THREE.Vector3();
        positionXYZ.x = object.positionX
        positionXYZ.y = object.positionY
        positionXYZ.z = object.positionZ
        const size = new THREE.Vector3( 30, 40, 30 );
        const orientation = new THREE.Euler();
        orientation.x = nextObj.x;
        orientation.y = nextObj.y;
        orientation.z = nextObj.z;
        const textureLoader = new THREE.TextureLoader();
        const decalDiffuse = textureLoader.load( pointer );
		const decalNormal = textureLoader.load( pointer );
        const decalMaterial = new THREE.MeshPhongMaterial({
            specular: 0x444444,
            map: decalDiffuse,
            normalMap: decalNormal,
            normalScale: new THREE.Vector2( 1, 1 ),
            shininess: 30,
            transparent: true,
            depthTest: true,
            depthWrite: false,
            polygonOffset: true,
            polygonOffsetFactor: - 4,
            wireframe: false,
            color: 0xffffff,
            emissive: 0xffffff
        });
        const materialCopy = decalMaterial.clone();
        materialCopy.color.setHex( 1 * 0xffffff );
        let geo =new DecalGeometry( mesh.current, positionXYZ, orientation, size )
        const m = new THREE.Mesh( geo, materialCopy );
        m.content = object;
        addHeadText(object, m, false)

        scene.current.add(m);
    }

    //!添加图标上面的文字
    const addHeadText=(object, m, isStep)=>{
        const labelDiv = document.createElement("div");
        labelDiv.textContent = object.valveName || object.device;
        labelDiv.style.maxWidth = '120px'
        // labelDiv.setAttribute("title", labelDiv.textContent)
        labelDiv.style.color = "#fff";
        labelDiv.style.backgroundColor = "rgba(0,0,0,0.5)";
        labelDiv.style.fontSize = "14px";
        labelDiv.style.overflow = "hidden";
        labelDiv.style.textOverflow = "ellipsis";
        labelDiv.style.whiteSpace = "nowrap";
        let id = `tag-`+Math.random()
        if(isStep){
            setStepIdList(id)
            labelDiv.title = object.tip || ''
        }else{
            setCssObjList(item=>{
                item.push(id)
                return item
            })
        }
        labelDiv.setAttribute("id", id); // 添加 id 属性
        const labelObject = new CSS2DObject(labelDiv);
        labelObject.position.set(object.textPositionX, object.textPositionY, object.textPositionZ);
        m.add(labelObject);
    }
    const spliceChildNotParent=()=>{
        for(let i=scene.current.children.length-1;i>=0;i--){
            if((scene.current.children[i].type == "Sprite" || scene.current.children[i].type == "Object3D") && (!scene.current.children[i].content || scene.current.children[i].content.valve==null)){
                if(scene.current.children[i].type == "Object3D"){
                    let dom = document.getElementById(scene.current.children[i].element.id)
                    dom && dom.remove()
                }
                scene.current.children.splice(i, 1)
            }
        }
    }
    const createInfo = (data, position)=>{
        spliceChildNotParent()
        let sprite = toSprite(data);
        scene.current.add(sprite);
        camera.current.updateProjectionMatrix();
        animate();
    }
    //用于初始化的数据参数,第二个参数表示是否跨场景,第三个是场景下表
    const changeTip = async (position, isBetweenPano, nextX, id) => {
        deleteText(stepIdList)
        if(isBetweenPano){
            scene.current.children.splice(0);
            // history.push("/pano/"+ id +"/"+props.match.params.id+"/"+props.match.params.type+'/'+props.match.params.param)
            threeAddImage(stepData, {x: nextX})
            tagIds.forEach(item=>{
                let dom = document.getElementById(item)
                if(dom){
                    dom.remove()
                }
            })
            setTagIds([])
            cssObjList.forEach(item=>{
                let dom = document.getElementById(item)
                if(dom){
                    dom.remove()
                }
            })
            setCssObjList([])
        }else{
            spliceChildNotParent()
        }
        
        //position为空是跨场景的情况
        if(position){
            let sprite = toSprite(position);
            if(position.tip){
                let textObj = {
                    textPositionX: position.textPositionX,
                    textPositionY: position.textPositionY,
                    textPositionZ: position.textPositionZ,
                    valveName: position.title,
                    tip: position.tip,
                }
                addHeadText(textObj, scene.current, true)
            }

            scene.current.add(sprite);
            camera.current.position.set( -sprite.position.x, -sprite.position.y, -sprite.position.z)
            camera.current.updateProjectionMatrix();
            animate();
        }
    };
    
    //查询前面的场景有没有步骤
    const getLastPano=(lastSlide, list)=>{
        let data = []
        if(list){
            data = JSON.parse(JSON.stringify(list))
        }else{
            data = JSON.parse(JSON.stringify(stepData))
        }
        let allPano = []
        for(let i=0;i<lastSlide;i++){
            for(let j=0;j<data[i].panoNodes.length;j++){
                allPano.push(data[i].panoNodes[j])
            }
        }
        allPano.sort((a, b)=>{return b.index - a.index})
        return allPano[0]?.index || -1
    }
    //查询后面的场景有没有步骤
    const getEndPano=(lastSlide, list)=>{
        let data = []
        if(list){
            data = JSON.parse(JSON.stringify(list))
        }else{
            data = JSON.parse(JSON.stringify(stepData))
        }
        let allPano = []
        for(let i=lastSlide+1;i<data.length;i++){
            for(let j=0;j<data[i].panoNodes.length;j++){
                allPano.push(data[i].panoNodes[j])
            }
        }
        allPano.sort((a, b)=>{return a.index - b.index})
        return allPano[0]?.index || -1
    }
    // 上一步
    const previousStep = () => {
        let position = null
        let newStepIndex = -1
        if(stepIndex!=0 && tableData[stepIndex-2]){
            newStepIndex = stepIndex-1
        }else{
            newStepIndex = getLastPano(clickSlide)
        }
        if(newStepIndex>=0){
            setStepIndex(newStepIndex)
            position = tableData[newStepIndex-1]
            let i = stepData.findIndex(v=>{return v.id == position.parentId})
            changeTip(position, i != clickSlide, i, stepData[i].id)
            setClickSlide(i)
            if(i != clickSlide){
                isInitCursor.current = true
                // valveList[i].forEach(item=>{
                //     if(item.panoId == stepData[i].id){
                //         addCursorCom(item, imageCarousel)
                //     }
                // })
            }
        }
        if(position){
            setDisabledLeftNext(false)
            setDisabledRightNext(false)
        }
    };
    // 下一步
    const nextStep = () => {
        let position = null
        let newStepIndex = -1
        if(stepIndex != 0 && tableData[stepIndex]){
            newStepIndex = stepIndex+1
        }else{
            newStepIndex = getEndPano(clickSlide)
        }
        if(newStepIndex>=0){
            setStepIndex(newStepIndex)
            position = tableData[newStepIndex-1]
            let i = stepData.findIndex(v=>{return v.id == position.parentId})
            changeTip(position, i != clickSlide, i, stepData[i].id)
            setClickSlide(i)
            if(i != clickSlide){
                isInitCursor.current = true
                // valveList[i].forEach(item=>{
                //     if(item.panoId == stepData[i].id){
                //         addCursorCom(item, imageCarousel)
                //     }
                // })
            }
        }
        if(position){
            setDisabledLeftNext(false)
            setDisabledRightNext(false)
            
        }
    };
    // 跳转至某一步
    const jumpToStep = (record, isOpenModal, tableList) => {
        let toIndex = record.index
        let position = null
        let data = isOpenModal?tableData:tableList
        if(data[toIndex-1]){
            setStepIndex(toIndex)
            position = data[toIndex-1]
            let i = stepData.findIndex(v=>{return v.id == position.parentId})
            changeTip(position, i != clickSlide, i, stepData[i].id)
            setAddNodeInfoData(position)
            if(isOpenModal){
                setShowStepDetail(true);
            }
            setClickSlide(i)
            if(i != clickSlide){
                isInitCursor.current = true
                // valveList[i].forEach(item=>{
                //     if(item.panoId == stepData[i].id){
                //         addCursorCom(item, imageCarousel)
                //     }
                // })
            }
        }
        if(position){
            setDisabledLeftNext(false)
            setDisabledRightNext(false)
        }
    };
    //删除步骤上面的文字
    const deleteText = (stepIdList)=>{
        let dom = document.getElementById(stepIdList)
        if(dom){
            dom.remove()
        }
        let deleteDomIndex = scene.current.children.findIndex(v=>{
            if(v.element){
                return v?.element.id == stepIdList
            }else{
                return false
            }
        })
        if(deleteDomIndex>=0){
            scene.current.children.splice(deleteDomIndex, 1)
        }
    }
    //创建和修改弹窗，关闭弹窗后的回调
    const f_setModalShow = async()=>{
        setShowStepDetail(false)
        if(authority == 2){
            updateStepTable()
        }
    }
    const changePano=(slide, index)=>{
        if(index == clickSlide){
            return;
        }
        if(intervalId.current){
            clearTimeout(intervalId.current)
        }
        isInitCursor.current = true
        setClickSlide(index)
        for(let i=0;i<stepData.length;i++){
            if(stepData[i].id == slide.id){
                
                if(stepData[i].panoNodes.length>0){
                    let nodeByTime = JSON.parse(JSON.stringify(stepData[i].panoNodes))
                    nodeByTime.sort((a, b)=>{return a.createTime - b.createTime})
                    changeTip(nodeByTime[0], true, i, stepData[i].id)
                    setStepIndex(nodeByTime[0].index)
                }else{
                    setStepIndex(0)
                    changeTip(null, true, i, stepData[i].id)
                }
                valveList[index].forEach(item=>{
                    if(item.panoId == stepData[i].id){
                        //addCursorCom(item, imageCarousel)
                    }
                })
                if(stepData[i].panoNodes.length == 0){
                    let lastI = getLastPano(index)
                    setDisabledLeftNext(lastI == -1)
                    let endI = getEndPano(index)
                    setDisabledRightNext(endI == -1)
                }else{
                    setDisabledLeftNext(false)
                    setDisabledRightNext(false)
                }
            }
        }
    }
    const handlePanoTipChange=(newOpen)=>{
        setOpenPanoTip(newOpen)
    }
    const f_mousedown=(e)=>{
        console.log(1);
    }
    const f_mousemove=(e)=>{
        console.log(2);
        e.stopPropagation()
    }
    let scrollTopNum = 0
    let timeoutId = ''
    const tableTouchEnd=(e)=>{
        if(scrollTopNum>e.currentTarget.scrollTop){
            scrollTopNum = e.currentTarget.scrollTop
            return;
        }
        scrollTopNum = e.currentTarget.scrollTop
        if(e.currentTarget.scrollTop>=(e.currentTarget.scrollHeight - e.currentTarget.clientHeight)*0.8){
            if(timeoutId){
                clearTimeout(timeoutId)
            }
            timeoutId = setTimeout(()=>{
                if(tableData.length >= stepScrollMax){
                    setStepScrollMax(item=>{
                        return item+10
                    })
                }
            }, 500)
        }
        e.stopPropagation()
    }
    const backRouter=()=>{
        props.history.push(props.location?.params?.backUrl || '/learn')
    }
    const openCalcelShou=()=>{
        setNeedBack(false)
        setHNeedBack(false)
        Modal.show({
            content: intl.formatMessage({ id: 'practice.canclecollect' }),
            closeOnAction: true,
            actions: [
                {
                    key: 'toHistory',
                    text:intl.formatMessage({ id: 'btn.ok' }),
                    onClick:()=>{
                        let param = {
                            id: props.match?.params?.id
                        }
                        postJSON('/trainPano/panoPractice/disCollection', param).then(res=>{
                            if(res?.data?.result == 'success'){
                                if(isCenter == 'myTrain'){
                                    props.history.push('/learn')
                                }else if(isCenter == 'center'){
                                    setIsCollected(false)
                                    setNeedBack(true)
                                }
                            }
                        })
                    },
                    primary: true
                },
                {
                    key: 'cancel',
                    text: intl.formatMessage({ id: 'btn.cancle' }),
                    onClick:()=>{
                        setNeedBack(true)
                    }
                },
            ],
        })
    }
    const openHistory=()=>{
        setNeedBack(false)
        Modal.show({
            content: intl.formatMessage({ id: 'tip.ifViewRecord' }),
            closeOnAction: true,
            actions: [
                {
                    key: 'toHistory',
                    text:intl.formatMessage({ id: 'btn.ok' }),
                    onClick:()=>{
                        let list = props.location?.pathname.split('/')
                        if(list[2] && list[3]){
                            props.history.push({
                                pathname: `/myTrain/`+list[2]+`/`+list[3]+`/seeTrain/noTask`,
                                params: {
                                    backUrl:`/myTrain/`+list[2]+`/`+list[3]+`/myTrain/noTask`,
                                    type: props.location?.params?.type
                                }
                            })
                        }
                        setNeedBack(true)
                    },
                    primary: true
                },
                {
                    key: 'cancel',
                    text: intl.formatMessage({ id: 'btn.cancle' }),
                    onClick:()=>{
                        setNeedBack(true)
                    }
                },
            ],
        })
    }
    return (
        <div id="container">
            {/* 画布canvas元素 */}
            <div id="scene-check-board" onClick={clickStep}></div>
            <canvas id="canvas"><FormattedMessage id="pano.config21" /></canvas>
            <div style={{position: 'absolute', top: 0}} className="headContent">
                <div className="pan_head_index">
                    <div className="panName" title={imageCarousel[clickSlide]?.name}>
                        <OpenAllPano style={{width: '20px', height: '16px'}} onClick={backRouter}/>
                        <div className="panNameRight">
                            <FormattedMessage id="label.number" /> {clickSlide+1}<FormattedMessage id="pano.sence" />&nbsp;&nbsp;{
                                stepIndex>0 ? g_tips+stepIndex : ''
                            }
                        </div>
                        {
                            stepIndex>0?
                            <Popover
                                content={<div className="popoverTip">
                                            <div style={{textAlign: 'left',whiteSpace: 'nowrap'}}>{intl.formatMessage({ id: 'label.name' })}:{tableData[stepIndex-1]?.title}</div>
                                            <div style={{textAlign: 'left',whiteSpace: 'nowrap'}}>{intl.formatMessage({ id: 'label.tip' })}:{tableData[stepIndex-1]?.tip}</div>
                                        </div>}
                                title=""
                                trigger="click"
                                open={openRemark}
                                onOpenChange={setOpenRemark}
                                >
                                    <div className="popoverTipContent">
                                        <img src={NameTipICon} width={15} height={15}/>
                                    </div>
                            </Popover>:''
                        }
                    </div>
                </div>
                <div className="progressStep">
                    <ProgressBar
                        percent={percentStep}
                        style={{
                            'width': 'calc(100% - 5px)',
                        }}
                    />
                    <div className="progreeNum">
                        {finishStepNum+'/'+tableData.length}
                    </div>
                </div>
                
                <div style={{textAlign: 'center',backgroundColor:'transparent', width: 'max-content',margin: 'auto', marginTop: '10px', color: 'white', fontWeight: 600, fontSize: 14,borderRadius: '3px',padding: '3px', backgroundColor: 'rgba(0, 24, 26, 0.4)'}}>{isSeeTrain?<FormattedMessage id="pano.viewHis" />:<FormattedMessage id="pano.handsonTrain" />}</div>
            </div>
            <div  className="rightThreeBtn">
                {
                    stepIndex == 1 || disableLeftNext ? (
                        <Button onClick={previousStep} disabled>
                            <FormattedMessage id="btn.prevStep" />
                        </Button>
                    ) : (
                        <Button onClick={previousStep}>
                            <FormattedMessage id="btn.prevStep" />
                        </Button>
                    )
                }
                <Button onClick={() => {
                    setShowStepMessage(true);
                }}>
                    <FormattedMessage id="btn.allSteps" />
                </Button>
                {
                    stepIndex == tableData.length || disableRightNext ? (
                        <Button onClick={nextStep} disabled>
                            <FormattedMessage id="btn.nextStep" />
                        </Button>
                    ) : (
                        <Button onClick={nextStep}>
                            <FormattedMessage id="btn.nextStep" />
                        </Button>
                    )
                }
            </div>
            <Modal
                visible={showStepMessage}
                cancelText=""
                showCloseButton={false}
                header={
                    <div className="tableHead">
                        {tableHead()}
                        <div onClick={()=>{setShowStepMessage(false)}} className="close">x</div>
                    </div>
                }
                footer={null}
                className="allStepModal"
                content={
                    <div className="tableDiv"  onScroll={tableTouchEnd}>
                        {
                            tableData.map((item, index)=>{
                                if(index<stepScrollMax){
                                    return(
                                        <div className={stepIndex == item.index?'stepTableItem stepTableItemClick':'stepTableItem'} onClick={()=>{jumpToStep(item, true)}}>
                                            {resStateText(item)}
                                            {
                                                columns.map((i, j)=>{
                                                    return(
                                                        <div className={'th'+j}>
                                                            <div className="stepTableItemTitle">
                                                                {i?.title}&nbsp;:&nbsp;
                                                            </div>
                                                            {i.render?i.render(null, item, index):item[i.dataIndex]}
                                                        </div>
                                                    )
                                                })
                                            }
                                        </div>
                                    )
                                }else{
                                    return ''
                                }
                                
                            })
                        }
                    </div>
                }
            >
            </Modal>
            {/* 创建和修改弹窗 */}
            {
                showStepDetail?
                <PracticeModal
                    match={props.match}
                    showStepDetail={showStepDetail}
                    setShowStepDetail={f_setModalShow}
                    node={addNodeInfoData}
                    createPosition={createPosition}
                    createTextPosition={createTextPosition}
                    id={props.match.params.panoId}
                    trainId={props.match.params.id}
                    taskId={props.match.params.taskId}
                    createInfo={createInfo}
                    authority={authority == 1}
                    disabledChangeBtn={disabledChangeBtn}
                ></PracticeModal>:''
            }
            <div className="leftBottomOpen">
                {
                    showAllPano?
                        <div className='leftCarousel'>
                            <div className="carouselAllitem" onMouseDown={f_mousedown} onMouseMove={f_mousemove}>
                                <div style={{height: '20px', width: '100%'}}></div>
                                {
                                    imageCarousel.map((item, index)=>
                                        <div className="carouselItem" title={item.name} onClick={()=>{changePano(item, index)}} style={{border: clickSlide==index?'1px solid red':''}}>
                                            <PreviewImage previewSrc={previewImage} src={'/mainFrame/Resource'+item.imgServerPath}/>
                                        </div>
                                    )
                                }
                                <div style={{height: '5px', width: '100%'}}></div>
                            </div>
                        </div>
                    :''
                }
                <div className="leftnameIcon" onClick={()=>{setShowAllPano(!showAllPano)}}>
                    <FormattedMessage id="btn.changePano" />
                    <OpenAllPano style={{width: '12px', height: '12px', marginLeft:'5px', transform: showAllPano?'rotate(270deg)':'rotate(90deg)'}}/>
                </div>
            </div>
            <div className="rightBottomIcon">
                {
                    isCollected?
                    <div className="cancelShou" onClick={openCalcelShou}>
                        <img src={ShouchanIcon}/>
                    </div>:''
                }
                {
                    !isSeeTrain && isSubmit?
                    <div className="historyLearn" onClick={openHistory}>
                        <ClockCircleOutline fontSize={20}/>
                    </div>:''
                }
                
                <div className="panoprofile">
                    <Popover
                        style={{width: 'calc(100% - 20px)'}}
                        content={helpPopContent}
                        title=""
                        trigger="click"
                        open={openPanoTip}
                        onOpenChange={handlePanoTipChange}
                        >
                        <div className="content">
                            <img src={helpImg}/>
                        </div>
                    </Popover>
                </div>
            </div>
            {
                isSeeTrain?
                <Prompt
                    when={hneedBack}
                    message={() => {
                        Modal.show({
                            content: intl.formatMessage({ id: 'pano.ifExitHis' }),
                            closeOnAction: true,
                            actions: [
                                {
                                    key: 'toHistory',
                                    text:intl.formatMessage({ id: 'btn.ok' }),
                                    onClick:()=>{
                                        setHCustom_back(true)
                                        setHNeedBack(false)
                                        setTimeout(()=>{
                                            window.history.back(-1);
                                        }, 50)
                                    },
                                    primary: true
                                },
                                {
                                    key: 'cancel',
                                    text: intl.formatMessage({ id: 'btn.cancle' }),
                                },
                            ],
                        })
                        return hcustom_back
                    }}
                />:
                <Prompt
                    when={needBack}
                    message={() => {
                        Modal.show({
                            content: intl.formatMessage({ id: 'pano.ifExitTrain' }),
                            closeOnAction: true,
                            actions: [
                                {
                                    key: 'toHistory',
                                    text:intl.formatMessage({ id: 'btn.ok' }),
                                    onClick:()=>{
                                        setCustom_back(true)
                                        setNeedBack(false)
                                        setTimeout(()=>{
                                            window.history.back(-1);
                                        }, 50)
                                    },
                                    primary: true
                                },
                                {
                                    key: 'cancel',
                                    text: intl.formatMessage({ id: 'btn.cancle' }),
                                },
                            ],
                        })
                        return custom_back
                    }}
                />
            }
            
        </div>
    );
};

export default PanoramaPractice;

