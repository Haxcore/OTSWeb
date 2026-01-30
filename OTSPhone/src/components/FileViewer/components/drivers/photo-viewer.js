// Copyright (c) 2017 PlanGrid, Inc.

import React, { Component } from 'react';
import '../../styles/photo-viewer.less';
import Transform  from "css3transform";
import AlloyFinger from "alloyfinger";

export default class PhotoViewer extends Component {
  componentDidMount() {
    const { originalWidth, originalHeight } = this.props;
    const imageDimensions = this.getImageDimensions.call(this, originalWidth, originalHeight);

    this.props.texture.image.style.width = `${imageDimensions.width}px`;
    this.props.texture.image.style.height = `${imageDimensions.height}px`;
    this.props.texture.image.setAttribute('class', 'photo');
    document.getElementById('pg-photo-container').appendChild(this.props.texture.image);
    this.handlePinch();
  }

  handlePinch =() => {
    debugger
    let photoViewer = this.refs.photoViewerContainer;
    Transform(photoViewer);
    let initScale = 1;
    new AlloyFinger(photoViewer, {
      multipointStart: () => {
        initScale = photoViewer.scaleX
      },
      pinch: (evt) => {
        const { zoom } = evt;
        let scale = initScale * zoom;
        // 限制缩放比例为 1~5
        if (scale < 1) {
          scale = 1;
        } else if (scale > 5) {
          scale = 5;
        }
        photoViewer.scaleX = photoViewer.scaleY = scale;
      },
      pressMove: (evt) => {
        let { deltaX, deltaY } = evt;
        photoViewer.translateX += deltaX;
        photoViewer.translateY += deltaY;
        evt.preventDefault();
      }
    }); 
  }

  getImageDimensions(originalWidth, originalHeight) {
    // Scale image to fit into viewer
    let imgHeight;
    let imgWidth;
    const { height: viewerHeight, width: viewerWidth } = this.props;

    if (originalHeight <= viewerHeight && originalWidth <= viewerWidth) {
      imgWidth = originalWidth;
      imgHeight = originalHeight;
    } else {
      const heightRatio = viewerHeight / originalHeight;
      const widthRatio = viewerWidth / originalWidth;
      if (heightRatio < widthRatio) {
        imgHeight = originalHeight * heightRatio;
        imgWidth = originalWidth * heightRatio;
      } else {
        imgHeight = originalHeight * widthRatio;
        imgWidth = originalWidth * widthRatio;
      }
    }

    return { height: imgHeight, width: imgWidth };
  }

  render() {
    // const containerStyles = {
    //   width: `${this.props.width}px`,
    //   height: `${this.props.height}px`,
    // };

    return (
      <div className="photo-viewer-container" id="pg-photo-container"  ref="photoViewerContainer" />
    );
  }
}
