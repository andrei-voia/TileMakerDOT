package data;

public class MapHeader {
	
	private int rows = -1;
	private int cols = -1;
    
	private int tileSize = -1;
	private long frameDuration = -1;
    
	private boolean idFilterActive = false;
    
	private String assetsPath = null;
	
	public MapHeader() {
		
	}

	public int getRows() {
		return rows;
	}

	public void setRows(int width) {
		this.rows = width;
	}

	public int getCols() {
		return cols;
	}

	public void setCols(int height) {
		this.cols = height;
	}

	public int getTileSize() {
		return tileSize;
	}

	public void setTileSize(int tileSize) {
		this.tileSize = tileSize;
	}

	public long getFrameDuration() {
		return frameDuration;
	}

	public void setFrameDuration(long frameDuration) {
		this.frameDuration = frameDuration;
	}

	public boolean isIdFilterActive() {
		return idFilterActive;
	}

	public void setIdFilterActive(boolean idFilterActive) {
		this.idFilterActive = idFilterActive;
	}

	public String getAssetsPath() {
		return assetsPath;
	}

	public void setAssetsPath(String assetsPath) {
		this.assetsPath = assetsPath;
	}
}
