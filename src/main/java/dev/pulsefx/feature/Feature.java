package dev.pulsefx.feature;

public final class Feature {
    private final String name;
    private final String description;
    private final String category;

    private boolean enabled;
    private int keyCode;

    private String mode = "default";
    private double size = 1.0;
    private double speed = 1.0;
    private double amount = 1.0;
    private int intervalTicks = 1;

    private boolean showName = true;
    private boolean showPing = true;
    private boolean showFps = true;
    private boolean showMsK = true;
    private boolean showXYZ = true;
    private boolean onlineList = true;

    private double viewModelLeftScale = 1.0;
    private double viewModelLeftX = 0.0;
    private double viewModelLeftY = 0.0;
    private double viewModelLeftZ = 0.0;

    private double viewModelRightScale = 1.0;
    private double viewModelRightX = 0.0;
    private double viewModelRightY = 0.0;
    private double viewModelRightZ = 0.0;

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

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggle() {
        enabled = !enabled;
    }

    public int keyCode() {
        return keyCode;
    }

    public void setKeyCode(int keyCode) {
        this.keyCode = keyCode;
    }

    public String mode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public double size() {
        return size;
    }

    public void setSize(double size) {
        this.size = size;
    }

    public double speed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double amount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public int intervalTicks() {
        return intervalTicks;
    }

    public void setIntervalTicks(int intervalTicks) {
        this.intervalTicks = intervalTicks;
    }

    public boolean showName() {
        return showName;
    }

    public void setShowName(boolean showName) {
        this.showName = showName;
    }

    public boolean showPing() {
        return showPing;
    }

    public void setShowPing(boolean showPing) {
        this.showPing = showPing;
    }

    public boolean showFps() {
        return showFps;
    }

    public void setShowFps(boolean showFps) {
        this.showFps = showFps;
    }

    public boolean showMsK() {
        return showMsK;
    }

    public void setShowMsK(boolean showMsK) {
        this.showMsK = showMsK;
    }

    public boolean showXYZ() {
        return showXYZ;
    }

    public void setShowXYZ(boolean showXYZ) {
        this.showXYZ = showXYZ;
    }

    public boolean onlineList() {
        return onlineList;
    }

    public void setOnlineList(boolean onlineList) {
        this.onlineList = onlineList;
    }

    public double viewModelScale(boolean left) {
        return left ? viewModelLeftScale : viewModelRightScale;
    }

    public void setViewModelScale(boolean left, double value) {
        if (left) viewModelLeftScale = value;
        else viewModelRightScale = value;
    }

    public double viewModelX(boolean left) {
        return left ? viewModelLeftX : viewModelRightX;
    }

    public void setViewModelX(boolean left, double value) {
        if (left) viewModelLeftX = value;
        else viewModelRightX = value;
    }

    public double viewModelY(boolean left) {
        return left ? viewModelLeftY : viewModelRightY;
    }

    public void setViewModelY(boolean left, double value) {
        if (left) viewModelLeftY = value;
        else viewModelRightY = value;
    }

    public double viewModelZ(boolean left) {
        return left ? viewModelLeftZ : viewModelRightZ;
    }

    public void setViewModelZ(boolean left, double value) {
        if (left) viewModelLeftZ = value;
        else viewModelRightZ = value;
    }
}
