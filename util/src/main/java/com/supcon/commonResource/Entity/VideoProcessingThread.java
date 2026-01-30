package com.supcon.commonResource.Entity;

import com.lowagie.text.Font;
import com.supcon.commonResource.LangHelper;
import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.bytedeco.javacv.Java2DFrameUtils;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class VideoProcessingThread extends Thread {

	private String inputFile;
	
	private String outputFile;
	
	private String text;
	
	private int startFrame;
	
	private int endFrame;
	
	public String getInputFile() {
		return inputFile;
	}

	public void setInputFile(String inputFile) {
		this.inputFile = inputFile;
	}

	public String getOutputFile() {
		return outputFile;
	}

	public void setOutputFile(String outputFile) {
		this.outputFile = outputFile;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public int getStartFrame() {
		return startFrame;
	}

	public void setStartFrame(int startFrame) {
		this.startFrame = startFrame;
	}

	public int getEndFrame() {
		return endFrame;
	}

	public void setEndFrame(int endFrame) {
		this.endFrame = endFrame;
	}

	public VideoProcessingThread(String inputFile, String outputFile, String text) {
		this.inputFile = inputFile;
		this.outputFile = outputFile;
		this.text = text;
	}
	
	public void run() {
		try {
			// 间隔距离
            int xInterval = 200;
            int yInterval = 200;
            File file = new File(inputFile);
			// 抓取视频资源
			// 输入
			FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(file);
			grabber.start();
			FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(this.outputFile, grabber.getImageWidth(), grabber.getImageHeight());
			// 视频相关配置
    		recorder.setFormat("mp4");
    		recorder.setFrameRate(grabber.getFrameRate());
    		recorder.setTimestamp(grabber.getTimestamp());
    		recorder.setVideoBitrate(grabber.getVideoBitrate());
    		recorder.setVideoCodec(grabber.getVideoCodec());
    		// 音频相关配置
    		recorder.setSampleRate(grabber.getSampleRate());
//    		recorder.setAudioBitrate(grabber.getAudioBitrate());
    		recorder.setAudioChannels(1);
    		recorder.setAudioCodec(avcodec.AV_CODEC_ID_MP3);
    		recorder.start();
    		
    		Frame frame = null;
    		java.awt.Font font = new java.awt.Font("STSong-Light", Font.BOLD, 20);
    		Java2DFrameConverter converter = new Java2DFrameConverter();
    		int index = 0;
    		while ((frame = grabber.grabFrame()) != null) {
    			// 判断图片帧
    			if (frame.image != null && index >= this.startFrame && index <= this.endFrame) {
    				// 设置音频
        			if (frame.samples != null) {
        				recorder.recordSamples(frame.sampleRate, frame.audioChannels, frame.samples);
        			}
    				BufferedImage buffImg = converter.convert(frame);
    				// 画笔对象
    				Graphics2D graphics = buffImg.createGraphics();
    				graphics.setColor(Color.LIGHT_GRAY);
    				graphics.setFont(font);
    				graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5F));    // 透明度
    				graphics.rotate(Math.toRadians(330), (double) buffImg.getWidth() / 2, (double) buffImg.getHeight() / 2);
    				int stringWidth = graphics.getFontMetrics(graphics.getFont()).charsWidth(this.text.toCharArray(), 0, this.text.length());
    				for (int x = -buffImg.getHeight() / 2; x < buffImg.getWidth() + buffImg.getHeight() / 2; x += stringWidth + xInterval) {
    					for (int y = -buffImg.getWidth() / 2; y < buffImg.getHeight() + buffImg.getWidth() / 2; y += yInterval) {
    						graphics.drawString(this.text, x, y);
    					}
    				}
    				graphics.dispose();
    				Frame newFrame = Java2DFrameUtils.toFrame(buffImg);
        			recorder.record(newFrame);
        			System.out.println(LangHelper.getMessage("x_0177") + "=" + index);
    			}
    			index++;
    		}
    		grabber.close();
    		recorder.close();
    		converter.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
}
