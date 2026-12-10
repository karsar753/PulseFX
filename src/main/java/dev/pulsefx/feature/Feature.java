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

    // View Model
    private double viewModelScale = 1.0;
    private double viewModelX = 0.0;
    private double viewModelY = 0.0;
    private double viewModelZ = 0.0;

    private String mode = "snow";
    private int intervalTicks = 10;

    private boolean showFps = true;
    private boolean showPing = true;
    private boolean showName = true;
    private boolean onlineList;

    public Feature(String name, String description, String category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public String category() {
        return category;
    }

    public boolean enabled() {
        return enabled;
    }

    public void setEnabled(boolean value) {
        enabled = value;
    }

    public void toggle() {
        enabled = !enabled;
    }

    public int keyCode() {
        return keyCode;
    }

    public void setKeyCode(int value) {
        keyCode = value;
    }

    public double size() {
        return size;
    }

    public void setSize(double value) {
        size = clamp(value, 0.1, 10.0);
    }

    public double speed() {
        return speed;
    }

    public void setSpeed(double value) {
        speed = clamp(value, 0.1, 10.0);
    }

    public double amount() {
        return amount;
    }

    public void setAmount(double value) {
        amount = clamp(value, 1, 250);
    }

    public double thickness() {
        return thickness;
    }

    public void setThickness(double value) {
        thickness = clamp(value, 0.5, 5);
    }

    public String mode() {
        return mode;
    }

    public void setMode(String value) {
        mode = value;
    }

    public int intervalTicks() {
        return intervalTicks;
    }

    public void setIntervalTicks(int value) {
        intervalTicks = Math.max(1, Math.min(100, value));
    }

    public boolean showFps() {
        return showFps;
    }

    public void setShowFps(boolean value) {
        showFps = value;
    }

    public boolean showPing() {
        return showPing;
    }

    public void setShowPing(boolean value) {
        showPing = value;
    }

    public boolean showName() {
        return showName;
    }

    public void setShowName(boolean value) {
        showName = value;
    }

    public boolean onlineList() {
        return onlineList;
    }

    public void setOnlineList(boolean value) {
        onlineList = value;
    }

    public double windowScale() {
        return windowScale;
    }

    public void setWindowScale(double value) {
        windowScale = clamp(value, 0.5, 2.0);
    }

    // View Model settings

    public double viewModelScale() {
        return viewModelScale;
    }

    public void setViewModelScale(double value) {
        viewModelScale = clamp(value, 0.5, 2.0);
    }

    public double viewModelX() {
        return viewModelX;
    }

    public void setViewModelX(double value) {
        viewModelX = clamp(value, -1.0, 1.0);
    }

    public double viewModelY() {
        return viewModelY;
    }

    public void setViewModelY(double value) {
        viewModelY = clamp(value, -1.0, 1.0);
    }

    public double viewModelZ() {
        return viewModelZ;
    }

    public void setViewModelZ(double value) {
        viewModelZ = clamp(value, -1.0, 1.0);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
