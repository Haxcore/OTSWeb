import React, { useState, useRef,useEffect } from 'react';
import { Document, Page } from 'react-pdf/dist/esm/entry.webpack';
import { AddCircleOutline,MinusOutline,LeftOutline,RightOutline } from 'antd-mobile-icons'
import AlloyFinger from "alloyfinger";
import Transform  from "css3transform";
import { ToastFunc } from "../../../../util";
import '../../styles/pdfViwer.less';
import fitimg from '../../../../images/tuichuquanping.svg';


const ReactPdf = (props) => {
    const INCREASE_PERCENTAGE = 0.2;
    const { filePath } = props
    const [numPages, setNumPages] = useState(null);//总数
    const [pageNumber, setPageNumber] = useState(1);//当前页码
    const clientWidth = window.screen.width
    const initScale = (clientWidth / 1242).toFixed(2)
    const [isScale, setIsScale] = useState(false);
    const [scale, setScale] = useState(initScale);
    const pdfViewer = useRef(null);

     //等效于 didMount 和 didUpdate 里写入 存放最新值防止闭包
     const scaleRef = useRef()
     useEffect(() => {
         scaleRef.current = scale;
     })

     useEffect(() => {

        if(props.currentTime){
            setPageNumber(Number(props.currentTime))
        }
     }, [props]);

     useEffect(() => {
         console.log('props',props)
         if(props.getWorkTaskPage) {
            props.getWorkTaskPage(pageNumber)
         }
        
     }, [pageNumber]);

    const onDocumentLoadSuccess = ({ numPages }) => {
        setNumPages(numPages);
    }
    const increaseZoom=()=> {

        setIsScale(true)
        if(scaleRef.current<=1.5){
            setScale(Number((Number(scale)+0.2).toFixed(2)) )
        }
    }
    const resetZoom=()=> {
        setIsScale(false)
        setScale(Number(initScale))

        let pdfContainer = pdfViewer.current
         pdfContainer.originX = 0;
         pdfContainer.originY = 0;
         pdfContainer.translateX = 0;
         pdfContainer.translateY = 0;

        pdfContainer.scaleX = pdfContainer.scaleY=1;

    }
    const decreaseZoom=()=> {
        setIsScale(true)
        if(scaleRef.current >initScale){
            setScale(Number((Number(scaleRef.current)-0.2).toFixed(2)) )
        }
        return
        
    }
    const lastPage=()=>{
        if(pageNumber >1){
            setPageNumber(pageNumber-1)
        }
    }
    const nextPage=()=>{
        if(pageNumber <numPages){
            setPageNumber(pageNumber+1)
        }
    }
    const changePage=(e)=>{
        let value = Number(e.target.value)
        if(value > numPages || value<=0 || value===undefined){
            ToastFunc({ content: `请输入1~${numPages}之间的页码` })
        }
        setPageNumber(value)
    }
    // 手势缩放
    const handlePinch =() => {
       let pdfContainer = pdfViewer.current
        Transform(pdfContainer);
        let initScales = 1;
        let zoomTemp=0;
        new AlloyFinger(pdfContainer, {
          multipointStart: (evt) => {
    
            // 通过evt.touches拿到前两个手指的坐标去计算中心坐标
            let centerX = (evt.touches[0].pageX + evt.touches[1].pageX) / 2;
            let centerY = (evt.touches[0].pageY + evt.touches[1].pageY) / 2;
            //  Element.getBoundingClientRect() 方法返回元素的大小及其相对于视口的位置
            let cr = pdfContainer.getBoundingClientRect();
            // 重置 originX 和 originY 到两手指的中心
            let img_centerX = cr.left + cr.width / 2;
            let img_centerY = cr.top + cr.height / 2;
            let offX = centerX - img_centerX;
            let offY = centerY - img_centerY;
            let preOriginX = pdfContainer.originX
            let preOriginY = pdfContainer.originY
            pdfContainer.originX = offX / pdfContainer.scaleX;
            pdfContainer.originY = offY / pdfContainer.scaleY;
            //reset translateX and translateY
            //再重置 translateX 和 translateY 去抹平 originX和originY变更带来的位移
            pdfContainer.translateX += offX - preOriginX * pdfContainer.scaleX;
            pdfContainer.translateY += offY - preOriginY * pdfContainer.scaleY;
    
            initScales = pdfContainer.scaleX;
          },
          pinch: (evt) => {
            const { zoom } = evt;
            zoomTemp = initScales*zoom;
            if (zoom<1 ) {

                pdfContainer.originX = 0;
                pdfContainer.originY = 0;
                pdfContainer.translateX = 0;
                pdfContainer.translateY = 0;

                let cs = pdfContainer.scaleX * zoom;
                zoomTemp= cs < 1 ? 1: cs;


            
            } else if (zoom > 4) {
                zoomTemp = 4;
            }
                pdfContainer.scaleX = pdfContainer.scaleY = zoomTemp;

          },
          multipointEnd:(evt)=>{
            
          },
          doubleTap:(evt)=>{
            increaseZoom()
          },
          pressMove:(evt)=>{
            //   手势缩放时可以解决ios不滚动的问题
            pdfContainer.translateX += evt.deltaX;
            pdfContainer.translateY += evt.deltaY;
            evt.preventDefault();
          }
          
     
        });
    }

    useEffect(()=>{
        handlePinch()
    },[])

    return (
        <div className="pdf-view-div" >
            <div className="pdf-container-div" ref={node => pdfViewer.current = node}   style={{ transformOrigin: "0 0" }}>
                <Document file={filePath} onLoadSuccess={onDocumentLoadSuccess} >
                    <Page pageNumber={pageNumber}  width={isScale ? null:clientWidth} scale={isScale ? scale:null }/>
                </Document>
            </div>

            {/* 分页及缩放小控件 */}
            <div className="pdf-controlls-bottom">
                <span onClick={()=>{lastPage()}}><LeftOutline fontSize={18}/></span>
                <span className="page-numbers">
                    <input type="text" value={pageNumber} onChange={(e)=>{changePage(e)}}/> / {numPages}
                </span>
                <span onClick={()=>{nextPage()}}><RightOutline fontSize={18}/></span>
                <span onClick={()=>{increaseZoom()}}><AddCircleOutline fontSize={18}/></span>
                <span onClick={()=>{decreaseZoom()}}><MinusOutline fontSize={18}/></span>
                <span onClick={()=>{resetZoom()}}><img src={fitimg} width={15} height={15} alt=""/></span>
            </div>
            
        </div>
    );
}
export default ReactPdf