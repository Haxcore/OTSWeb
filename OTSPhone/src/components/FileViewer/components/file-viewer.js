// Copyright (c) 2017 PlanGrid, Inc.

import React, { Component } from 'react';
import PropTypes from 'prop-types';
import '../styles/main.less';

import { VideoViewer, PhotoViewerWrapper, PDFDriver,ReactPdf,ScormViewer} from './drivers';
//import PDFH5Com from '../../PdfH5';

class FileViewer extends Component {
  constructor(props) {
    super(props);
    this.state = {
      loading: true,
    };
  }

  componentDidMount() {
    const container = document.getElementById('pg-viewer');
    const height = container ? container.clientHeight : 0;
    const width = container ? container.clientWidth : 0;
    this.setState({ height, width });
  }

  getDriver() {
    switch (this.props.fileType) {

      case 'jpeg':
      case 'gif':
      case 'bmp':
      case 'png': {
        return PhotoViewerWrapper;
      }
      case 'pdf': {
        //  return PDFDriver;
        //return PDFH5Com;
        return ReactPdf;
 
       }
      case 'webm':
      case 'mp4': {
        return VideoViewer;
      }
      case 'html':
      case 'htm': {
        return ScormViewer;
      }
      default: {
        //return PDFH5Com;
        // return PDFDriver;
        return ReactPdf;
       }
    }
  }

  render() {
    const Driver = this.getDriver(this.props);
      return (
      <div className="pg-viewer-wrapper">
        <div className="pg-viewer" id="pg-viewer">
          <Driver {...this.props}  width={this.state.width} height={this.state.height} />
        </div>
      </div>
    );
  }
}

FileViewer.propTypes = {
  fileType: PropTypes.string.isRequired,
  filePath: PropTypes.string.isRequired,
  onError: PropTypes.func,
  errorComponent: PropTypes.element,
  unsupportedComponent: PropTypes.element,
};

FileViewer.defaultProps = {
  onError: () => null,
  errorComponent: null,
  unsupportedComponent: null,
};

export default FileViewer;
