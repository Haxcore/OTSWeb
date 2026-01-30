// Copyright (c) 2017 PlanGrid, Inc.

import React from 'react';
import VisibilitySensor from 'react-visibility-sensor';
import 'pdfjs-dist/web/compatibility';
import { PDFJS } from 'pdfjs-dist/build/pdf.combined';
 import Transform from "css3transform";
// import Transform from "../../../Mycss3transfrom/css3transform";
import AlloyFinger from "alloyfinger";
import '../../styles/pdfViwer.less';
import { ToastFunc } from "../../../../util";
import fitimg from '../../../../images/tuichuquanping.svg'
import { AddCircleOutline, MinusOutline, LeftOutline, RightOutline } from 'antd-mobile-icons'


PDFJS.disableWorker = true;

const INCREASE_PERCENTAGE = 0.2;
const DEFAULT_SCALE = 1.1;//1.1
const DEFAULT_RAT = 2;//3

export class PDFPage extends React.Component {
  constructor(props) {
    super(props);
    this.state = {};
    this.onChange = this.onChange.bind(this);
  }

  componentDidMount() {
    if (this.props.disableVisibilityCheck) this.fetchAndRenderPage();
  }

  componentDidUpdate(prevProps, prevState) {
    if (this.props.disableVisibilityCheck) {
      if (prevProps.zoom !== this.props.zoom || prevProps.index !== this.props.index) this.fetchAndRenderPage();
      return;
    }

    // we want to render/re-render in two scenarias
    // user scrolls to the pdf
    // user zooms in
    if (prevState.isVisible === this.state.isVisible && prevProps.zoom === this.props.zoom) return;
    if (this.state.isVisible) this.fetchAndRenderPage();
  }

  onChange(isVisible) {
    if (isVisible) this.setState({ isVisible });
  }

  fetchAndRenderPage() {
    const { pdf, index } = this.props;
    pdf.getPage(index).then(this.renderPage.bind(this));
  }

  renderPage(page) {
    const { containerWidth, zoom } = this.props;
    const calculatedScale = (containerWidth / page.getViewport(DEFAULT_SCALE).width);
    const scale = calculatedScale > DEFAULT_SCALE ? DEFAULT_SCALE : calculatedScale;
    const viewport = page.getViewport(scale + zoom);
    const { width, height } = viewport;

    const context = this.canvas.getContext('2d');

    this.canvas.width = width * DEFAULT_RAT;
    this.canvas.height = height * DEFAULT_RAT;
    this.canvas.style.width = `${width}px`;
    this.canvas.style.height = `${height}px`;
    this.canvas.style.overflow = 'scroll';
    context.scale(DEFAULT_RAT, DEFAULT_RAT);

    page.render({
      canvasContext: context,
      viewport,
    });
  }

  render() {
    const { index } = this.props;
    return (
      <div key={`page-${index}`} className="pdf-canvas">
        {this.props.disableVisibilityCheck ? <canvas ref={node => this.canvas = node} width="670" height="870" /> : (
          <VisibilitySensor onChange={this.onChange} partialVisibility >
            <canvas ref={node => this.canvas = node} width="670" height="870" />
          </VisibilitySensor>
         )
         }
      </div>
    );
  }
}

export default class PDFDriver extends React.Component {
  constructor(props) {
    super(props);

    this.state = {
      pdf: null,
      zoom: 0,
      pageIndex: 1,
      percent: 0,
    };

    this.increaseZoom = this.increaseZoom.bind(this);
    this.reduceZoom = this.reduceZoom.bind(this);
    this.resetZoom = this.resetZoom.bind(this);
    this.nextPage = this.nextPage.bind(this);
  }


  handlePinch = () => {

    let pdfViewer = this.container;

    Transform(pdfViewer);
    let initScale = 1;
    let scale = 0;
    new AlloyFinger(pdfViewer, {
      multipointStart: (evt) => {
       //initScale = pdfViewer.scaleX

        // 通过evt.touches拿到前两个手指的坐标去计算中心坐标
        let centerX = (evt.touches[0].pageX + evt.touches[1].pageX) / 2;
        let centerY = (evt.touches[0].pageY + evt.touches[1].pageY) / 2;
        //  Element.getBoundingClientRect() 方法返回元素的大小及其相对于视口的位置
        let cr = pdfViewer.getBoundingClientRect();
        // 重置 originX 和 originY 到两手指的中心
        let img_centerX = cr.left + cr.width / 2;
        let img_centerY = cr.top + cr.height / 2;
        let offX = centerX - img_centerX;
        let offY = centerY - img_centerY;
        let preOriginX = pdfViewer.originX
        let preOriginY = pdfViewer.originY
        pdfViewer.originX = offX / pdfViewer.scaleX;
        pdfViewer.originY = offY / pdfViewer.scaleY;
        //reset translateX and translateY
        //再重置 translateX 和 translateY 去抹平 originX和originY变更带来的位移
        // pdfViewer.translateX += offX - preOriginX * pdfViewer.scaleX;
        // pdfViewer.translateY += offY - preOriginY * pdfViewer.scaleX;

        let currentX = pdfViewer.translateX + offX - preOriginX * pdfViewer.scaleX;
        let currentY = pdfViewer.translateY + offY - preOriginY * pdfViewer.scaleX;

        pdfViewer.translateX =  currentX;
        pdfViewer.translateY =  currentY;
        

        initScale = pdfViewer.scaleX;
      },
      pinch: (evt) => {
        const { zoom } = evt;
        scale = initScale * zoom;

        // 限制缩放比例为 1~3
        if (scale < 1) {
          pdfViewer.originX = 0;
          pdfViewer.originY = 0;
          pdfViewer.translateX = 0;
          pdfViewer.translateY = 0;
          return false
        } else if (scale > 5) {
          scale = 5;
          
        }
        pdfViewer.scaleX = pdfViewer.scaleY = scale;
        
        // this.setZoom(scale);
      },
      multipointEnd: () => {

      },
      doubleTap: (evt) => {
        this.increaseZoom()
      },
      pressMove: (evt) => {
        pdfViewer.translateX += evt.deltaX;
        pdfViewer.translateY += evt.deltaY;
        evt.preventDefault();
      }


    });
  }


  componentDidMount() {
    const { filePath } = this.props;
    const containerWidth = this.container.offsetWidth;
    PDFJS.getDocument(filePath, null, null, this.progressCallback.bind(this)).then((pdf) => {
      this.setState({ pdf, containerWidth });
    });
    this.handlePinch();
  }



  setZoom(zoom) {
    if(zoom <0 || zoom ==-1) return
    setTimeout(this.setState({
      zoom,
    }), 10);
  }

  progressCallback(progress) {
    const percent = ((progress.loaded / progress.total) * 100).toFixed();
    this.setState({ percent });
  }

  reduceZoom() {
    if (this.state.zoom > 0) {
      this.setZoom(this.state.zoom - 1);
    };
    
  }

  increaseZoom() {
    if (this.state.zoom + 1 < 8) {
      this.setZoom(this.state.zoom + 1);
    }

  }

  resetZoom() {
    this.setZoom(0);

    let pdfContainer = this.container
         pdfContainer.originX = 0;
         pdfContainer.originY = 0;
         pdfContainer.translateX = 0;
         pdfContainer.translateY = 0;
         pdfContainer.style.width= '100%';
         pdfContainer.style.height= '100%';
        pdfContainer.scaleX = pdfContainer.scaleY=1;
  }

  setPageIndex(pageIndex) {
    this.setState({
      pageIndex,
    })
  }


  lastPage() {
    const {pageIndex } = this.state;
    if (pageIndex > 1) {
      this.setPageIndex(pageIndex - 1)
    }
  }

  nextPage() {
    const {pdf,pageIndex } = this.state;
    if (pageIndex < pdf.numPages) {
      this.setPageIndex(pageIndex + 1)
    }
  }

  changePage(e) {
    const { numPages } = this.state.pdf;
    let value = Number(e.target.value)
    console.error((e.target.value));
    if (value > numPages || value <= 0 || value === undefined) {
      ToastFunc({ content: `请输入1~${numPages}之间的页码` })
    }
    this.setPageIndex(value)
  }


  renderPages() {
    const { pdf, containerWidth, zoom,pageIndex } = this.state;
    const scale = zoom*INCREASE_PERCENTAGE
    if (!pdf) return null;
    // const pages = Array.apply(null, { length: pdf.numPages });
    // return pages.map((v, i) => (
    return (<PDFPage
      index={pageIndex}
      pdf={pdf}
      containerWidth={containerWidth}
      zoom={scale}
      disableVisibilityCheck={this.props.disableVisibilityCheck}
    />)
    // ));
  }

  renderLoading() {
    if (this.state.pdf) return null;
    return (<div className="pdf-loading">LOADING ({this.state.percent}%)</div>);
  }





  render() {
    const { pdf,pageIndex } = this.state;
    const {numPages} = pdf ? pdf :0
    return (
      <div className="pdf-view-div">
        <div className="pdf-controlls-bottom">
          <span onClick={()=>{this.lastPage()}}><LeftOutline fontSize={18}/></span>
          <span className="page-numbers">
            <input type="text" value={pageIndex} onChange={(e)=>{this.changePage(e)}}/> /{numPages}
          </span>
          <span onClick={()=>{this.nextPage()}}><RightOutline fontSize={18}/></span>
          <span onClick={this.increaseZoom}><AddCircleOutline fontSize={18} /></span>
          <span onClick={this.reduceZoom}><MinusOutline fontSize={18} /></span>
          <span onClick={this.resetZoom}><img src={fitimg} width={15} height={15} alt="" /></span>
        </div>
        {this.renderLoading()}
        <div className="pdf-viewer-container"  >
          <div className="pdf-viewer" ref={node => this.container = node} style={{ transformOrigin: "0 0" }}   >
            {this.renderPages()}
          </div>
        </div>

        

      </div>
    );
  }
}

PDFDriver.defaultProps = {
  disableVisibilityCheck: false,
};
