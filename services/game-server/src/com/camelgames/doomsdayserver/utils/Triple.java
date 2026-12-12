package com.camelgames.doomsdayserver.utils;

public class Triple<X, Y, Z> {

	private X x;
    private Y y;
    private Z z;
    
    public Triple(){
        
    }
    
    public Triple(X x, Y y, Z z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    
	public X getX() {
		return x;
	}

	public void setX(X x) {
		this.x = x;
	}

	public Y getY() {
		return y;
	}

	public void setY(Y y) {
		this.y = y;
	}

	public Z getZ() {
		return z;
	}

	public void setZ(Z z) {
		this.z = z;
	}

	@Override
	public String toString() {
		return "Triple [x=" + x + ", y=" + y + ", z=" + z + "]";
	}
}
