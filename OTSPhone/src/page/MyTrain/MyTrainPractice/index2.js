import { useEffect, useState, useRef } from "react";
import { Grid, Modal, Button, Popover, Tabs, Radio, Switch, Slider, Form, Toast, ProgressBar  } from 'antd-mobile-v5'
import { AppstoreOutline, AaOutline } from 'antd-mobile-icons'
import PracticeModal from "../../../components/myTrain/practiceModal";
import { OrbitControls } from './OrbitControls.js';
import illustration from "../../../images/pano/illustration.png";
import pointer from "../../../images/pano/pointer.png";
import kaiguanK from '../../../images/pano/kaiguank.svg'
import kaiguanG from '../../../images/pano/kaiguang.svg'
import nextPano from "../../../images/pano/arrow_up.svg";
import houtui from "../../../images/pano/houtui-shi.svg"
import qianjin from '../../../images/pano/qianjin-shi.svg'
import arrowdown from "../../../images/pano/arrowdown.svg"
import defaultMock from "../../../images/pano/defaultMock.jpg";
import * as THREE from "three";
import { post, PostUploadFile} from "../../../util/request";
import "./index.less";
import { forIn } from "lodash";
const PanoramaPractice = (props) => {
    let scene = useRef(null);
    let camera = useRef(null);
    let controls = useRef(null);
    let renderer = useRef(null);
    
    //存放所有步骤的坐标位置
    let [stepData, setStepData] = useState()
    let [stepIndex, setStepIndex] = useState(0);//当前完成步骤的序号
    let [showStepMessage, setShowStepMessage] = useState(false); // 查看全部步骤弹框
    let [showStepDetail, setShowStepDetail] = useState(false); // 查看当前步骤详细信息
    let [isShowDelete, setIsShowDelete] = useState(false);//是否显示删除节点选项
    let mesh = useRef()
    let [visible, setVisible] = useState(false);  // 鼠标右键选项框
    let [createPosition, setCreatePosition] = useState();  // 创建节点的坐标
    let [addNodeInfoData, setAddNodeInfoData] = useState()//当前修改的节点数据
    let [loading, setLoading] = useState(false);
    let [tableData, setTableData] = useState([]);//步骤表格完整数据
    let [imageCarousel, setImageCarousel] = useState([])//左侧展示多个场景的
    let [showValveModal, setShowValveModal] = useState(false)
    let [showInterModal,setShowInterModal] = useState(false)
    let [allInterList, setAllInterList] = useState([])
    const [interValue, setInterValue] = useState('')
    const [entryType, setEntryType] = useState('')//场景入口类型
    const [valveList, setValveList] = useState([])//全部成绩的阀门数据
    const [valveType, setValveType] = useState(0)
    const [clickSlide, setClickSlide]=useState(0)//左侧全部场景的当前展示场景下标
    const [showValveDetailModal, setShowValveDetailModal] = useState(false)
    const [openValveContent, setOpenValveContent] = useState()
    const [tabNum, setTabNum] = useState('1');
    const [valveSwitch, setValveSwitch] = useState(false)
    const [authority, setAuthority] = useState(props.match.params?.type == 'panoTrain'?1:2)//管理员1，学员2
    const [panoId, setPanoId] = useState(props.match.params.panoId)
    const [pid, setPid] = useState(props.match.params.id)
    const [showAllPano, setShowAllPano] = useState(false)
    const [deleteFaId, setDeleteFaId] = useState('')
    const [openPanoTip, setOpenPanoTip] = useState(false)
    const [finishStepNum, setFinishStepNum] = useState(0)
    const [percentStep, setPercentStep] = useState(20)
    const [valveValues, setValveValues] = useState({})//所有阀门的数据map对象
    const [sliderFlowRate, setSliderFlowRate] = useState(0)
    //判断上一步和下一步是否可以点击
    const [disableLeftNext, setDisabledLeftNext] = useState(false)
    const [disableRightNext, setDisabledRightNext] = useState(false)
    const [hasState , setHasState] = useState(props.match.params.type != 'panoTrain' && props.match.params.type != 'preview')
    //是否已经发布
    const [disabledChangeBtn, setDisabledChangeBtn] = useState(false)
    const [pagination,setPagination]=useState({current: 1, pageSize: 10,total:0,showSizeChanger:true, position: ['bottomCenter']});
    const allArrowNext=[
        {
            value: 'up',
            label: '前进'
        },
        {
            value: 'bottom',
            label: '后退'
        },
        {
            value: 'left',
            label: '向左'
        },
        {
            value: 'right',
            label: '向右'
        },
    ]
    let columns = [
        {
            title: '状态',
            dataIndex: 'state',
            render: (_, item, index) => (<div style={{width: '80px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap'}} title={item.state ? '已完成' : '未完成'}>{item.state ? '已完成' : '未完成'}</div>)
        },
        {
            title: '序号',
            dataIndex: 'index',
            render: (_, item)=>(<div style={{width: '30px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap'}} title={item.index}>{item.index}</div>)
        },
        {
            title: "名称",
            dataIndex: "title",
            render: (_, item, index) => (<div style={{width: '150px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap'}} title={item.title}>{item.title}</div>)
        },
        {
            title: "提示",
            dataIndex: "tip",
            render: (_, item, index) => (<div style={{width: '150px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap'}} title={item.tip}>{item.tip}</div>)
        },
        {
            title: "所在场景",
            dataIndex: "scene",
            render: (_, item, index) => (<div style={{width: '100px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap'}} title={'第'+(item.scene+1)+'个场景'}>第{item.scene+1}个场景</div>)
        },
        {
            title: "操作",
            render: (_, record, index) => (<Button onClick={() => jumpToStep(record, index)}>进入步骤</Button>),
        },
    ];
    if(!hasState){
        columns.shift()
    }
    const items = [
        {
            key: '1',
            label: `介绍`,
        },
        {
            key: '2',
            label: `操作`,
        },
    ];
    const helpPopContent=(
        <div>
            <p style={{margin:0}}>1：配置模式下：鼠标右键点击场景中的任意位置可以添加节点(节点、阀门或场景入口)；</p>
            <p style={{margin:0}}>2：配置模式下，鼠标左键点击场景中的节点(节点、阀门或场景入口)图标时可做修改；</p>
            <p style={{margin:0}}>3：配置模式下，鼠标右键点击场景中的节点(节点、阀门或场景入口)图标时可做删除，</p>
            <p style={{margin:0}}>4：学习模式下，鼠标左键点击场景中的节点(节点、阀门或场景入口)图标时可学习节点内的内容</p>
        </div>
    )
    // componentDidMount，组件挂载后的回调函数
    useEffect(async () => {
        await getMockImg()
        animate();
        window.addEventListener("resize", onWindowResize, false);
        return function() {
            const canvas = document.getElementById("scene-check-board");
            if(canvas){
                canvas.removeChild(canvas.querySelector('canvas'))
            }
        }
    }, []);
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
    //只在初始化的时候对数据处理
    const updateStepTable=()=>{
        let param = {
            id: pid
        }
        return new Promise((result, reject)=>{
            post('/trainPano/panoPractice/checkPanoPractice', param).then(res=>{
                try{
                    let panoSceneStr = res.data.data.panoScenes;
                    let list = JSON.parse(panoSceneStr);
                    list.sort((a, b)=>{return a.sequence - b.sequence})
                    let tableList = []
                    let valveLists = []
                    for(let i=0;i<list.length;i++){
                        let nodeList = JSON.parse(list[i].panoNodes);
                        let valueItem = []
                        for(let j=0;j<nodeList.length;j++){
                            if(!nodeList[j].valve){
                                nodeList[j].scene = i
                                nodeList[j].parentId = list[i].id
                                tableList.push(nodeList[j])
                            }
                            if(nodeList[j].valve){
                                nodeList[j].panoId = list[i].id
                                valueItem.push(nodeList[j])
                            }
                        }
                        valveLists.push(valueItem)
                    }
                    setValveList(valveLists)
                    let map = {}

                    valveLists[clickSlide].forEach(item=>{
                        if(item.panoId == panoId){
                            addCursorCom(item)
                            map[item.id] = {
                                valveState: item?.valveState,
                                flowRate: item?.flowRate
                            }
                        }
                    })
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
                    // if(isCreate){//创建节点图标
                    //     
                    //     createInfo(tableList[tableList.length-1])
                    // }
                }catch(e){
                    
                }
            })
        })
    }
    const getMockImg = ()=>{
        let param = {
            id: pid
        }
        return new Promise((result, reject)=>{
            post('/trainPano/panoPractice/checkPanoPractice', param).then(res=>{
                try{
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
                        if(list[i].id == panoId){
                            setClickSlide(i)
                            xyObj = {x: i, y: (nodeList.length>0?0:-1)}
                            if(nodeList[0]){
                                let startIndex = tableList.findIndex(v=>{return v.id == nodeList[0].id})
                                setStepIndex(tableList[startIndex].index)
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
    const threeAddImage = (list, xyData)=>{
        // 创建球体几何对象
        const geometry = new THREE.SphereGeometry(500, 32, 16);
        // invert the geometry on the x-axis so that all of the faces point inward
        geometry.scale(-1, 1, 1); // 伸缩

        let mockUrl = xyData?list[xyData.x]:null
        // 加载一张图片返回纹理对象
        const texture = new THREE.TextureLoader().load(mockUrl?.imgServerPath?'/mainFrame/Resource'+mockUrl.imgServerPath : defaultMock);
        // 基础网格材质，不受光照影响的材质
        const material = new THREE.MeshBasicMaterial({ map: texture });
        mesh.current = new THREE.Mesh(geometry, material); // 网格模型对象
        scene.current.add(mesh.current); // 添加到场景中

        document.addEventListener("drop", function (event) {
            event.preventDefault();
            // <input>元素上选择文件后返回的FileList对象 / 拖放操作生成的 DataTransfer对象 / HTMLCanvasElement上执行mozGetAsFile()方法后的返回结果
            const reader = new FileReader();
            reader.addEventListener("load", function (event) {
                material.map.image.src = event.target.result;
                material.map.needsUpdate = true;
            });
            // 开始读取指定的Blob中的内容。result属性中将包含一个data: URL 格式的 Base64 字符串以表示所读取文件的内容。
            reader.readAsDataURL(event.dataTransfer.files[0]);
            document.body.style.opacity = 1;
        });
    }
    let isDown = false
    const init = (list, xyData, valveLists) => {
        const canvas = document.getElementById("scene-check-board");

        // 透视投影相机
        camera.current = new THREE.PerspectiveCamera(75, window.innerWidth / window.innerHeight, 10, 1000);
        // camera.current.position.set( 0, 20, 10 );
        // 创建场景对象
        scene.current = new THREE.Scene();

        threeAddImage(list, xyData)
        let map = {}
        if(xyData){
            valveLists[xyData?.x].forEach(item=>{
                if(item.panoId == panoId){
                    addCursorCom(item)
                    map[item.id] = {
                        valveState: item?.valveState,
                        flowRate: item?.flowRate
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

        // 创建轨道控制器
        controls.current = new OrbitControls(camera.current, renderer.current.domElement);
        controls.current.listenToKeyEvents( window ); // optional
        controls.current.enableDamping = true; // an animation loop is required when either damping or auto-rotation are enabled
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
        canvas.addEventListener("pointerup", function(e){
            isDown = false
        });
        canvas.addEventListener("pointermove", function(){
            if(isDown){
                controls.current.target.set(-40,0,0)
            }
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
        if (intersects.length > 0 && intersects[0].object.isSprite) {  // (intersects[0].object.content || intersects[1].object.content)
            if(intersects[0].object.content && intersects[0].object.content.valve != null){
                if(intersects[0].object.content.valve == '1' || intersects[0].object.content.valve == '2'){
                    setDeleteFaId(intersects[0].object.content.id)
                    setOpenValveContent(intersects[0].object.content)
                    return {
                        type: 3,
                        value: intersects[0].object.content.id
                    }
                }else{
                    setDeleteFaId(intersects[0].object.content.id)
                    return {
                        type: 4,
                        value: intersects[0].object.content.valve
                    }
                }
            }
            return 2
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
        debugger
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
            setShowValveDetailModal(true)
        }else if(clickType == 1){
            setShowStepDetail(false);
        }else{
            // 跳下一个场景
            const fIndex = imageCarousel.findIndex(v => {
                return v.id === clickType.value;
            })
            changePano(imageCarousel[fIndex], fIndex)
        }
    };
    const saveValveContent=()=>{
        let fromdata = new FormData()
        fromdata.append('id', openValveContent.id)

        fromdata.append("videoBrowseTime", 0)
        fromdata.append('imgArray', '')
        fromdata.append("deleteImgArray", '')
        fromdata.append("imgBrowseTime", 0)
        fromdata.append("examination", '[]')
        fromdata.append("passRate", 0)
        fromdata.append('fromFile', null)
        fromdata.append("retakeExam", false)
        fromdata.append("examNum", 0)
        if(openValveContent.valve=='1'){
            fromdata.append('valveState', valveSwitch)
        }else{
            fromdata.append('flowRate', sliderFlowRate)
        }
        PostUploadFile('/trainPano/panoNode/updateNodeInfo', fromdata).then(res=>{
            if(res.data.result == 'success'){
                Toast.show({
                    icon: 'success',
                    content: '修改成功',
                })
                updateStepTable()
                setShowValveDetailModal(false);
            }else{
                Toast.show({
                    icon: 'fail',
                    content: '修改失败',
                })
            }
        }).catch(err=>{
            Toast.show({
                icon: 'fail',
                content: '修改失败',
            })
        })
        
    }
    // 右键菜单事件
    const handleContextMenu = (e) => {
        if(authority == 1 && !disabledChangeBtn){
            let createPosition = checkIntersection(e.clientX, e.clientY)
            setCreatePosition(createPosition)
            let type = isClickDemo(e)
            setIsShowDelete(type==2 || (type && type.type == 3) || (type && type.type == 4))
            e.preventDefault();
            setVisible(true);
            setTimeout(()=>{
                document.getElementsByClassName('contextMenu-wrap')[0].style.top = e.clientY+'px'
                document.getElementsByClassName('contextMenu-wrap')[0].style.left = e.clientX+'px'
            }, 0)
        }
    };
    // 删除节点
    const deleteNodeInfo = () => {
        const id = deleteFaId || tableData[stepIndex-1].id;
        post('/trainPano/panoNode/deleteNodeInfo', {id: id}).then(res => {
            if(res.status === 200) {
                Toast.show({
                    icon: 'success',
                    content: '删除成功',
                })
                setVisible(false)
                window.location.reload()
            } else {
                Toast.show({
                    icon: 'fail',
                    content: '删除失败',
                })
            }
            setDeleteFaId('')
        }).catch(()=>{
            setDeleteFaId('')
        })
    };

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
    };

    // 创建Sprite对象
    const toSprite = (object) => {
        let nodeTexture = new THREE.TextureLoader().load(illustration);
        let material = new THREE.SpriteMaterial({ map: nodeTexture, color: 0xffffff});
        let sprite = new THREE.Sprite(material);
        sprite.scale.set(60, 60, 1);
        //加50，加载出来的小图标就能渲染完整
        sprite.position.set(object.positionX<0?object.positionX+10:object.positionX-10, object.positionY<0?object.positionY+10:object.positionY-10, object.positionZ<0?object.positionZ+10:object.positionZ-10);
        sprite.content = object;
        return sprite;
    };

    // 绘制文字
    const textStyle = (text) => {
        let canvas = document.getElementById("canvas");
        canvas.width = 100;
        canvas.height = 20;
        let ctx = canvas.getContext('2d');
        // 绘制矩形
        ctx.fillStyle = "#fff";
        ctx.fillRect(0, 0, 100, 20);    // 矩形左右, 上下, 长, 高
        // 设置文字
        ctx.font = "20px"
        ctx.fillStyle = '#000000';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(text, 40, 10);    // 左右, 上下
        return canvas;
    };
    //添加阀门小组件
    const addCursorCom = (object)=>{
        
        let nodeTexture = ''
        if(object.valve == '1'){
            if(object.valveState){
                nodeTexture = new THREE.TextureLoader().load(kaiguanK);
            }else{
                nodeTexture = new THREE.TextureLoader().load(kaiguanG);
            }
        }else if(object.valve == '2' ){
            nodeTexture = new THREE.TextureLoader().load(pointer);
        }else{
            if(object.entryType && object.entryType == 'bottom'){
                nodeTexture = new THREE.TextureLoader().load(arrowdown);
            }else if(object.entryType && object.entryType == 'left'){
                nodeTexture = new THREE.TextureLoader().load(houtui);
            }else if(object.entryType && object.entryType == 'right'){
                nodeTexture = new THREE.TextureLoader().load(qianjin);
            }else{
                nodeTexture = new THREE.TextureLoader().load(nextPano);
            }
        }
        let material = new THREE.SpriteMaterial({ map: nodeTexture, color: 0xffffff});
        let sprite = new THREE.Sprite(material);
        sprite.scale.set(30, 30, 1);
        //加50，加载出来的小图标就能渲染完整
        sprite.position.set(object.positionX<0?object.positionX+10:object.positionX-10, object.positionY<0?object.positionY+10:object.positionY-10, object.positionZ<0?object.positionZ+10:object.positionZ-10);
        sprite.content = object;
        scene.current.add(sprite);
    }
    // 自定义弹框
    const elvesBounc = (text) => {
        const spriteMaterial = new THREE.SpriteMaterial({
            color: '#fff',
            map: new THREE.CanvasTexture(textStyle(text))
        });
        const sprite = new THREE.Sprite(spriteMaterial);
        sprite.scale.set(20, 20, 1);
        return sprite;
    };

    const spliceChildNotParent=()=>{
        for(let i=scene.current.children.length-1;i>=1;i--){
            if(scene.current.children[i].type == "Sprite" && (!scene.current.children[i].content || scene.current.children[i].content.valve==null)){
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
        if(isBetweenPano){
            scene.current.children.splice(0);
            props.history.push({
                pathname: `/myTrain/${id}/${panoId}`,
                params: {
                    backUrl:`/learn`
                }
            })
            threeAddImage(stepData, {x: nextX})
        }else{
            spliceChildNotParent()
        }
        
        //position为空是跨场景的情况
        if(position){
            let sprite = toSprite(position);
            scene.current.add(sprite);
            if(position.tip){
                let textPopover = elvesBounc(position.tip);
                textPopover.position.set(sprite.position.x, sprite.position.y+30, sprite.position.z);
                scene.current.add(textPopover);
            }
            controls.current.target.set(sprite.position.x, sprite.position.y, sprite.position.z)
            camera.current.updateProjectionMatrix();
            animate();
        }
    };
    
    //查询前面的场景有没有步骤
    const getLastPano=(lastSlide)=>{
        let allPano = []
        for(let i=0;i<lastSlide;i++){
            for(let j=0;j<stepData[i].panoNodes.length;j++){
                allPano.push(stepData[i].panoNodes[j])
            }
        }
        allPano.sort((a, b)=>{return b.index - a.index})
        return allPano[0]?.index || -1
    }
    //查询后面的场景有没有步骤
    const getEndPano=(lastSlide)=>{
        let allPano = []
        for(let i=lastSlide+1;i<stepData.length;i++){
            for(let j=0;j<stepData[i].panoNodes.length;j++){
                allPano.push(stepData[i].panoNodes[j])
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
                valveList[i].forEach(item=>{
                    if(item.panoId == stepData[i].id){
                        addCursorCom(item)
                    }
                })
            }
        }
        if(position){
            controls.current.target.set(position.positionX, position.positionY, position.positionZ)
            setDisabledLeftNext(false)
            setDisabledRightNext(false)
        }
    };
    // 下一步
    const nextStep = () => {
        debugger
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
                valveList[i].forEach(item=>{
                    if(item.panoId == stepData[i].id){
                        addCursorCom(item)
                    }
                })
            }
        }
        if(position){
            controls.current.target.set(position.positionX, position.positionY, position.positionZ)
            setDisabledLeftNext(false)
            setDisabledRightNext(false)
            
        }
    };
    // 跳转至某一步
    const jumpToStep = (record, index) => {
        let toIndex = record.index
        let position = null
        if(tableData[toIndex-1]){
            setStepIndex(toIndex)
            position = tableData[toIndex-1]
            let i = stepData.findIndex(v=>{return v.id == position.parentId})
            changeTip(position, i != clickSlide, i, stepData[i].id)
            setAddNodeInfoData(position)
            setShowStepDetail(true);
            setClickSlide(i)
            if(i != clickSlide){
                valveList[i].forEach(item=>{
                    if(item.panoId == stepData[i].id){
                        addCursorCom(item)
                    }
                })
            }
        }
        if(position){
            controls.current.target.set(position.positionX, position.positionY, position.positionZ)
            setDisabledLeftNext(false)
            setDisabledRightNext(false)
        }
    };
    //创建和修改弹窗，关闭弹窗后的回调
    const f_setModalShow = (bool, isChange, reloadTable, isCreate)=>{
        
        setShowStepDetail(bool)
        if(isCreate == 'isCreate' && stepIndex == 0){
            window.location.reload()
        }else{
            if(isChange){
                updateStepTable()
                let position = tableData[stepIndex-1]
                if(isCreate == 'isUpdate' && position){
                    window.location.reload()
                }
            }
            if(reloadTable && authority == 2){
                updateStepTable()
            }
        }
    }
    const changePano=(slide, index)=>{
        setClickSlide(index)
        for(let i=0;i<stepData.length;i++){
            if(stepData[i].id == slide.id){
                
                if(stepData[i].panoNodes.length>0){
                    let nodeByTime = JSON.parse(JSON.stringify(stepData[i].panoNodes))
                    nodeByTime.sort((a, b)=>{return a.createTime - b.createTime})
                    stepData[i].panoNodes = nodeByTime
                    changeTip(nodeByTime[0], true, i, stepData[i].id)
                    setStepIndex(nodeByTime[0].index)
                    controls.current.target.set(nodeByTime[0].positionX, nodeByTime[0].positionY, nodeByTime[0].positionZ)
                }else{
                    setStepIndex(0)
                    changeTip(null, true, i, stepData[i].id)
                }
                valveList[index].forEach(item=>{
                    if(item.panoId == stepData[i].id){
                        addCursorCom(item)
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
    const onChangeValveType=(type)=>{
        setValveType(type.target.value)
    }
    const addValve=()=>{
        if(valveType == 1 || valveType == 2){
            let fromdata = new FormData()
            fromdata.append("id", panoId)
            fromdata.append("positionX", createPosition.x)
            fromdata.append("positionY", createPosition.y)
            fromdata.append("positionZ", createPosition.z)
            fromdata.append("valve", valveType)
            if(valveType == 1){
                fromdata.append("valveState", false)
            }else{
                fromdata.append("flowRate", 0)
            }
            PostUploadFile('/trainPano/panoNode/addNodeInfo', fromdata).then(res => {
                if(res.status === 200) {
                    Toast.show({
                        icon: 'success',
                        content: '添加成功',
                    })
                    setShowValveModal(false);
                    updateStepTable()
                } else {
                    Toast.show({
                        icon: 'fail',
                        content: '添加失败',
                    })
                }
            });
        }else{
            Toast.show({
                icon: 'fail',
                content: '请选择阀门类型',
            })
        }
        
    }
    const interValueChange=(data)=>{
        setInterValue(data)
    }
    const typeValueChange=(data)=>{
        setEntryType(data)
    }
    const addInter=()=>{
        let fromdata = new FormData()
        fromdata.append("id", panoId)
        fromdata.append("entryType", entryType)
        fromdata.append("positionX", createPosition.x)
        fromdata.append("positionY", createPosition.y)
        fromdata.append("positionZ", createPosition.z)
        fromdata.append("valve", interValue)
        PostUploadFile('/trainPano/panoNode/addNodeInfo', fromdata).then(res => {
            if(res.status === 200) {
                Toast.show({
                    icon: 'success',
                    content: '添加成功',
                })
                setShowValveModal(false);
                updateStepTable()
                setShowInterModal(false);
                setVisible(false)
            } else {
                Toast.show({
                    icon: 'fail',
                    content: '添加失败',
                })
            }
        });
    }
    const examClick=(key)=>{
        setTabNum(key);
    }
    const valveSwitchChange=(type)=>{
        setValveSwitch(type)
    }
    const flowRateChange=(data)=>{
        setSliderFlowRate(data)
    }
    const openInterModal=()=>{
        setVisible(false)
        setShowInterModal(true)
        setInterValue('')
        setEntryType('')
        let list = []
        imageCarousel.forEach((item, index)=>{
            list.push({
                value: item.id,
                disabled: item.id == panoId,
                label: '第'+(index+1)+'场景'
            })
        })
        setAllInterList(list)
    }
    const handleTableChange = (_pagination, filters, sorter) => {
        setPagination({..._pagination,current:_pagination.current, total: tableData.length});
    };
  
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
    const backRouter=()=>{
        if(props.location.params.backUrl){
            props.history.push(props.location.params.backUrl)
        }else{
            props.history.go(-1)
        }
    }
    return (
        <div id="container">
            {/* 画布canvas元素 */}
            <div id="scene-check-board" onClick={clickStep} onContextMenu={handleContextMenu}></div>
            <canvas id="canvas">你的浏览器不支持canvas</canvas>
            <div style={{position: 'absolute', top: 0}} className="headContent">
                <div className="pan_head_index">
                    <div className="panName">
                        <AppstoreOutline style={{color: '#fff'}} onClick={backRouter}/>
                        <div className="panNameRight" title={imageCarousel[clickSlide]?.name}>
                            {imageCarousel[clickSlide]?.name}
                        </div>
                    </div>
                    {
                        stepIndex>0?
                        <Popover
                            content={<div className="popoverTip">
                                        <div style={{textAlign: 'center'}}>步骤提示</div>
                                        <div className="popoverTipContent" title={tableData[stepIndex-1]?.tip}>{tableData[stepIndex-1]?.tip}</div>
                                    </div>}
                            placement='right'
                            trigger="click"
                            >
                            <div style={{display: 'flex', alignItems: 'center', width:'calc(100% - 140pt)'}}>
                                <AaOutline />
                                <div className="stepIndex" title={'第'+stepIndex+'步'}> 第{stepIndex}步</div>:
                                <div className="stepName" title={tableData[stepIndex-1]?.title}>{tableData[stepIndex-1]?.title}</div>
                            </div>
                        </Popover>:''
                    }
                </div>
                {
                    hasState?
                        <div className="progressStep">
                            <ProgressBar
                                percent={percentStep}
                                style={{
                                    'width': 'calc(100% - 50px)',
                                }}
                            />
                            <div className="progreeNum" title={finishStepNum+'/'+tableData.length}>
                                {finishStepNum+'/'+tableData.length}
                            </div>
                        </div>
                    :''
                }
                    
                <div style={{width: '270px'}} className="rightThreeBtn">
                    {
                        stepIndex == 1 || disableLeftNext ? (
                            <Button onClick={previousStep} size='mini' disabled className="nextBtn">
                                上一步
                            </Button>
                        ) : (
                            <Button onClick={previousStep} size='mini' className="nextBtn">上一步</Button>
                        )
                    }
                    <Button size='mini' onClick={() => {
                        setShowStepMessage(true);
                    }} className="CenterBtn">
                        查看全部步骤
                    </Button>
                    {
                        stepIndex == tableData.length || disableRightNext ? (
                            <Button size='mini'  onClick={nextStep} disabled className="nextBtn">
                                下一步
                            </Button>
                        ) : (
                            <Button size='mini' onClick={nextStep} className="nextBtn">下一步</Button>
                        )
                    }
                </div>
            </div>
            <Modal
                title="步骤信息"
                visible={showStepMessage}
                cancelText="取消"
                showCloseButton={true}
                onClose={() => {
                    setShowStepMessage(false);
                }}
                bodyClassName="allStepData"
                content={
                    // <table
                    //     columns={columns}
                    //     dataSource={tableData}
                    //     rowKey={(record) => record.id}
                    //     loading={loading}
                    //     scroll={{
                    //         y: 500
                    //     }}
                    //     pagination={pagination}
                    //     onChange={handleTableChange}
                    // ></table>
                    <table>
                        <tr>
                            {
                                columns.map(item=>{
                                    return(
                                        <th >{item.title}</th>
                                    )
                                })
                            }
                        </tr>
                        {
                            tableData.map((item, index)=>{
                                return(
                                    <tr>
                                        {
                                            columns.map(i=>{
                                                return(
                                                    <td>{i.render?i.render(null, item, index):item[i.dataIndex]}</td>
                                                )
                                            })
                                        }
                                    </tr>
                                )
                            })
                        }
                        
                    </table>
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
                    id={pid}
                    trainId={panoId}
                    createInfo={createInfo}
                    authority={authority == 1}
                    disabledChangeBtn={disabledChangeBtn}
                ></PracticeModal>:''
            }
            {
                visible && !disabledChangeBtn && (
                    <div className="contextMenu-wrap">
                        {/* 按钮置灰 */}
                        {
                            isShowDelete?'':<div className="contextMenu-option" role="button" onClick={() => {setShowStepDetail(true);setAddNodeInfoData(null);setVisible(false)}}>添加节点</div>
                        }
                        {
                            isShowDelete?
                            // <Popconfirm
                            //     placement='top'
                            //     title="确认删除该节点吗？"
                            //     description="确认删除吗?"
                            //     onConfirm={deleteNodeInfo}
                            //     okText="确定"
                            //     cancelText="取消"
                            // >
                            //     <div className="contextMenu-option" role="button">删除节点</div>
                            // </Popconfirm>
                            <div className="contextMenu-option" role="button" onClick={deleteNodeInfo}>删除节点</div>
                                :
                            <div className="contextMenu-option" role="button" onClick={()=>{setVisible(false); setShowValveModal(true)}}>添加阀门</div>
                        }
                        {
                            isShowDelete?'':<div className="contextMenu-option" role="button" onClick={openInterModal}>添加场景入口</div>
                        }
                    </div>
                )
            }
            {
                showAllPano?
                    <div className='leftCarousel'>
                        <div className="carouselAllitem" onMouseDown={f_mousedown} onMouseMove={f_mousemove}>
                            {
                                imageCarousel.map((item, index)=>
                                    <div className="carouselItem" title={"第"+(index+1)+"场景"} onClick={()=>{changePano(item, index)}} style={{border: clickSlide==index?'2px solid red':''}}>
                                        <img src={'/mainFrame/Resource'+item.imgServerPath} width={100} height={100}/>
                                    </div>
                                )
                            }
                        </div>
                    </div>
                :''
            }
            
            <div className="leftBottomOpen" onClick={()=>{setShowAllPano(!showAllPano)}}>
                场景
            </div>
            <div className="panoprofile">
                {
                    authority==1?
                    <Popover
                        style={{width: 'calc(100% - 20px)'}}
                        content={helpPopContent}
                        title=""
                        trigger="click"
                        open={openPanoTip}
                        onOpenChange={handlePanoTipChange}
                        >
                        <div className="content">
                            帮助
                        </div>
                    </Popover>
                    :''
                }
            </div>
            {/* <div className="rightBottomOpen">
                简介
            </div> */}
            <Modal
                title="添加阀门"
                centered
                open={showValveModal}
                width={500}
                okText="确定"
                cancelText="取消"
                onOk={addValve}
                onCancel={() => {
                    setShowValveModal(false);
                    setValveType(0)
                }}
            >
                <Radio.Group onChange={onChangeValveType}>
                    <Radio value={1}>开关阀门</Radio>
                    <Radio value={2}>控制阀门</Radio>
                </Radio.Group>
            </Modal>
            
            <Modal
                title="添加场景入口"
                centered
                open={showInterModal}
                width={250}
                okText="确定"
                cancelText="取消"
                onOk={addInter}
                onCancel={() => {
                    setShowInterModal(false);
                }}
            >
                <Form>
                    <Form.Item label="场景">
                        {/* <Select
                            style={{
                                width: 120,
                            }}
                            onChange={interValueChange}
                            value={interValue}
                            options={allInterList}
                        /> */}
                    </Form.Item>
                    <Form.Item label="方向">
                        {/* <Select
                            style={{
                                width: 120,
                            }}
                            onChange={typeValueChange}
                            value={entryType}
                            options={allArrowNext}
                        /> */}
                    </Form.Item>
                </Form>
            </Modal>
            <Modal
                title={(openValveContent&&openValveContent.valve==1)?'开关阀信息':'控制阀信息'}
                centered
                open={showValveDetailModal}
                width={500}
                onCancel={() => {
                    setShowValveDetailModal(false);
                }}
                onOk={()=>{
                    saveValveContent()
                }}
                cancelText="取消"
                okText="确定"
            >
                <Tabs defaultActiveKey="1" items={items} onChange={examClick} />
                {
                    tabNum==1?
                    <div>
                        {
                            (openValveContent&&openValveContent.valve=='1')?
                            <p>开关阀，指阀门式样的开关，比如水龙头，高压锅阀门，等等这样起截止作用的开关。开关阀分为气动开关阀与电动开关阀。在结构上，气动开关阀与电动开关阀的阀体是没有什么区别的，主要区别在于推动阀体中的滑块改变阀位的推动力不同。气动开关阀由气路（管子）中的控制空气送到阀中的操作气缸推动活塞移动带动滑块改变阀体阀位；电动开关阀则通过螺旋线圈产生电磁吸力带动滑块改变阀体阀位。由于气动开关阀改变阀位是通过其气缸内空气形成一定的压力后才能推动活塞与滑块改变阀体阀位，实际控制时开关速度相对较快，而电动开关阀电流产生吸力的速度相对较快，但是因电机力矩不大，需要减速箱，因此从工作速度看电动开关阀动作较气动阀慢。此外，气动开关阀所接的控制信号是电气开关信号，后经电磁阀转换为气压信号，转换后的气压必须用管子连接或是基座连接接到气缸进气口，整套系统体积较大；而电动开关阀的控制信号一般为开关电压信号，可用导线连接，而且没有操作柱塞，所以电动开关阀的体积比气动开关阀的体积小。 </p>
                            :
                            <p>	控制阀（Control valve）由两个主要的组合件构成：阀体组合件和执行机构组合件（或执行机构系统），分为四大系列：单座系列控制阀、双座系列控制阀、套筒系列控制阀和自力式系列控制阀。四种类型阀门的变种可导致许许多多不同的可应用的结构，每种结构有其特殊的应用、特点、优点和缺点。虽然某些控制阀较其他阀门有较广的应用工况，但控制阀并不能适用所有的工况，以共同构建增强性能、降低成本的最佳解决方案。</p>
                        }
                    </div>
                    :
                    <div>
                        {
                            (openValveContent&&openValveContent.valve=='1')?
                            <Switch checkedChildren="开启" unCheckedChildren="关闭" checked={valveSwitch} onChange={valveSwitchChange} />
                            :
                            <Slider defaultValue={0} value={sliderFlowRate} onChange={flowRateChange} />
                        }
                    </div>
                }
            </Modal>
        </div>
    );
};

export default PanoramaPractice;

