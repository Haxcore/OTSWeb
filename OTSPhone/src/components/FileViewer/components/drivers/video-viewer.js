/*
 * @Date: 2024-03-18 18:39:45
 * @LastEditTime: 2024-07-01 18:52:15
 * @FilePath: \OTSPhone\src\components\FileViewer\components\drivers\video-viewer.js
 * @Description: 
 */
// Copyright (c) 2017 PlanGrid, Inc.

import React, { Component } from 'react';

import '../../styles/video.less';
import Loading from '../loading';

class VideoViewer extends Component {
  constructor(props) {
    super(props);
    this.state = {
      loading: false,
    };
  }


  onCanPlay() {
    this.setState({ loading: false });
  }

  componentWillReceiveProps(nextProps){
    if(nextProps.currentTime && nextProps.currentTime !==0){
      let video = document.getElementById('videoo')
      video.currentTime = nextProps.currentTime
    }
    
  }
  
  renderLoading() {
    if (this.state.loading) {
      return <Loading />;
    }
    return null;
  }

  render() {
    const visibility = this.state.loading ? 'hidden' : 'visible';
    let path=this.props.filePath.replace("http:",window.location.protocol);
    if(path.includes("https")){
      path=path.replace(":80/",":443/");
    }

    return (
      <div className="pg-driver-view">
        <div className="video-container">
          {this.renderLoading()}
          <video
            id="videoo"
            style={{ visibility }}
            controls
            x5-video-player-type="h5-page"
            webkit-playsinline="true"
            playsInline="true"
            x5-video-orientation="landscape|portrait"
            controlsList="nodownload"
            type={`video/${this.props.fileType}`}
            onCanPlay={e => this.onCanPlay(e)}
            autoPlay="autoplay"
            src={path}
          >
            Video playback is not supported by your browser.
          </video>

        </div>
      </div>
    );
  }
}

export default VideoViewer;
