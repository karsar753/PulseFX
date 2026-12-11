
package dev.pulsefx.feature;

public final class Feature {
    private final String name, description, category;

    private boolean enabled;
    private int keyCode;

    private double size = 1.0;
    private double speed = 1.0;
    private double amount = 12.0;
    private double thickness = 1.0;
    private double windowScale = 1.0;

    // Item Physics settings
    private double itemPhysicsRotationSpeed = 1.0;
    private double itemPhysicsBounce = 0.35;

    // Hit Sounds settings
    private double hitSoundVolume = 0.8;

    // View Model
    private double viewModelLeftScale = 1.0, viewModelRightScale = 1.0;
    private double viewModelLeftX = 0.0, viewModelLeftY = 0.0, viewModelLeftZ = 0.0;
    private double viewModelRightX = 0.0, viewModelRightY = 0.0, viewModelRightZ = 0.0;

    // View Model rotation
    private double viewModelLeftRotation = 0.0;
    private double viewModelRightRotation = 0.0;

    private String mode = "snow";
    private int intervalTicks = 10;

    private boolean showFps = true;
    private boolean showPing = true;
    private boolean showName = true;
    private boolean showMsk = true;
    private boolean showXyz = true;
    private boolean onlineList;

    public Feature(String name, String description, String category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public String name() { return name; }
    public String description() { return description; }
    public String category() { return category; }

    public boolean enabled() { return enabled; }
    public void setEnabled(boolean value) { enabled = value; }
    public void toggle() { enabled = !enabled; }

    public int keyCode() { return keyCode; }
    public void setKeyCode(int value) { keyCode = value; }

    public double size() { return size; }
    public void setSize(double value) { size = clamp(value, 0.1, 10.0); }

    public double speed() { return speed; }
    public void setSpeed(double value) { speed = clamp(value, 0.1, 10.0); }

    public double amount() { return amount; }
    public void setAmount(double value) { amount = clamp(value, 1, 250); }

    public double thickness() { return thickness; }
    public void setThickness(double value) { thickness = clamp(value, 0.5, 5); }

    public String mode() { return mode; }
    public void setMode(String value) { mode = value; }

    public int intervalTicks() { return intervalTicks; }
    public void setIntervalTicks(int value) {
        intervalTicks = Math.max(1, Math.min(100, value));
    }

    public boolean showFps() { return showFps; }
    public void setShowFps(boolean value) { showFps = value; }

    public boolean showPing() { return showPing; }
    public void setShowPing(boolean value) { showPing = value; }

    public boolean showName() { return showName; }
    public void setShowName(boolean value) { showName = value; }

    public boolean showMsk() { return showMsk; }
    public void setShowMsk(boolean value) { showMsk = value; }

    public boolean showXyz() { return showXyz; }
    public void setShowXyz(boolean value) { showXyz = value; }

    public boolean onlineList() { return onlineList; }
    public void setOnlineList(boolean value) { onlineList = value; }

    public double itemPhysicsRotationSpeed() {
        return itemPhysicsRotationSpeed;
    }

    public void setItemPhysicsRotationSpeed(double value) {
        itemPhysicsRotationSpeed = clamp(value, 0.1, 5.0);
    }

    public double itemPhysicsBounce() {
        return itemPhysicsBounce;
    }

    public void setItemPhysicsBounce(double value) {
        itemPhysicsBounce = clamp(value, 0.0, 1.0);
    }

    public double hitSoundVolume() {
        return hitSoundVolume;
    }

    public void setHitSoundVolume(double value) {
        hitSoundVolume = clamp(value, 0.0, 1.0);
    }

    public double windowScale() { return windowScale; }
    public void setWindowScale(double value) {
        windowScale = clamp(value, 0.5, 2.0);
    }

    // Independent View Model settings for each hand.
    public double viewModelScale(boolean left) {
        return left ? viewModelLeftScale : viewModelRightScale;
    }

    public double viewModelX(boolean left) {
        return left ? viewModelLeftX : viewModelRightX;
    }

    public double viewModelY(boolean left) {
        return left ? viewModelLeftY : viewModelRightY;
    }

    public double viewModelZ(boolean left) {
        return left ? viewModelLeftZ : viewModelRightZ;
    }

    public void setViewModelScale(boolean left, double v) {
        if (left) viewModelLeftScale = clamp(v, .5, 2);
        else viewModelRightScale = clamp(v, .5, 2);
    }

    public void setViewModelX(boolean left, double v) {
        if (left) viewModelLeftX = clamp(v, -1, 1);
        else viewModelRightX = clamp(v, -1, 1);
    }

    public void setViewModelY(boolean left, double v) {
        if (left) viewModelLeftY = clamp(v, -1, 1);
        else viewModelRightY = clamp(v, -1, 1);
    }

    public void setViewModelZ(boolean left, double v) {
        if (left) viewModelLeftZ = clamp(v, -1, 1);
        else viewModelRightZ = clamp(v, -1, 1);
    }

    public double viewModelRotation(boolean left) {
        return left ? viewModelLeftRotation : viewModelRightRotation;
    }

    public void setViewModelRotation(boolean left, double degrees) {
        if (left) {
            viewModelLeftRotation = clamp(degrees, -180, 180);
        } else {
            viewModelRightRotation = clamp(degrees, -180, 180);
        }
    }

    // Legacy values retained for old config compatibility (right hand).
    public double viewModelScale() { return viewModelRightScale; }
    public double viewModelX() { return viewModelRightX; }
    public double viewModelY() { return viewModelRightY; }
    public double viewModelZ() { return viewModelRightZ; }

    public void setViewModelScale(double v) {
        setViewModelScale(false, v);
    }

    public void setViewModelX(double v) {
        setViewModelX(false, v);
    }

    public void setViewModelY(double v) {
        setViewModelY(false, v);
    }

    public void setViewModelZ(double v) {
        setViewModelZ(false, v);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
