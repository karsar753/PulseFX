package dev.pulsefx.feature;

public final class Feature {

    private final String name;
    private final String description;
    private final String category;

    private boolean enabled;
    private int keyCode;

    private double size = 1.0;
    private double speed = 1.0;
    private double amount = 12.0;
    private double thickness = 1.0;

    private String mode = "stars";
    private int intervalTicks = 10;

    private boolean showFps = true;
    private boolean showPing = true;
    private boolean showName = true;
    private boolean showTarget = true;
    private boolean showMskTime = true;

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
        size = clamp(value, 0.1, 5.0);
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
        amount = clamp(value, 1.0, 250.0);
    }

    public double thickness() {
        return thickness;
    }

    public void setThickness(double value) {
        thickness = clamp(value, 0.5, 5.0);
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

    public boolean showTarget() {
        return showTarget;
    }

    public void setShowTarget(boolean value) {
        showTarget = value;
    }

    public boolean showMskTime() {
        return showMskTime;
    }

    public void setShowMskTime(boolean value) {
        showMskTime = value;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
