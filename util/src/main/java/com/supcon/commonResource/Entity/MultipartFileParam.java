package com.supcon.commonResource.Entity;
import org.springframework.web.multipart.MultipartFile;

public class MultipartFileParam {

    // 用户id
    private String userId;
    // 用户名
    private String userName;
    //切割分片大小
    private long chunkSize;
    //当前为第几块分片
    private int index;
    //当前分片大小
    private long size = 0L;
    //当前分片大小
    private long time = 0L;
    //当前分片大小
    private long fileSize = 0L;
    //文件名
    private String name;
    //分片对象
    private MultipartFile file;
    // Flag
    private String flag;

    public long getChunkSize() {
		return chunkSize;
	}

	public void setChunkSize(long chunkSize) {
		this.chunkSize = chunkSize;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}
    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}

	public long getFileSize() {
		return fileSize;
	}

	public void setFileSize(long fileSize) {
		this.fileSize = fileSize;
	}

	public long getTime() {
		return time;
	}

	public void setTime(long time) {
		this.time = time;
	}

	@Override
    public String toString() {
        return "MultipartFileParam{" +
                "uid='" + userId + '\'' +
                ", chunk=" + index +
                ", size=" + size +
                ", name='" + name + '\'' +
                ", file=" + file +
                ", md5='" + flag + '\'' +
                '}';
    }
}