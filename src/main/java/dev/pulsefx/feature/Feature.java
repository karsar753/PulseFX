
package dev.pulsefx.feature;

// ==========================================
// КЛАСС: FEATURE
// Назначение: хранит настройки каждой функции PulseFX.
// ==========================================

public final class Feature {

    // ==========================================
    // ОБЩИЕ ДАННЫЕ ВСЕХ ФУНКЦИЙ
    // Название, описание и категория функции.
    // ==========================================

    private final String name;
    private final String description;
    private final String category;

    // Включена ли функция.
    private boolean enabled;

    // Клавиша для включения и выключения функции.
    private int keyCode;


    // ==========================================
    // ОБЩИЕ НАСТРОЙКИ ВИЗУАЛЬНЫХ ФУНКЦИЙ
    // Используются эффектами, которым нужны
    // размер, скорость, количество и толщина.
    // ==========================================

    // Размер эффекта.
    private double size = 1.0;

    // Скорость эффекта.
    private double speed = 1.0;

    // Количество частиц или элементов.
    private double amount = 12.0;

    // Толщина визуальных элементов.
    private double thickness = 1.0;


    // ==========================================
    // НАСТРОЙКИ ОКОН
    // Масштаб отдельных окон интерфейса.
    // ==========================================

    private double windowScale = 1.0;


    // ==========================================
    // ФУНКЦИЯ: VIEW MODEL
    // Настройки масштаба левой и правой руки.
    // ==========================================

    // Масштаб рук.
    private double viewModelLeftScale = 1.0;
    private double viewModelRightScale = 1.0;

    // Положение левой руки по координатам X, Y, Z.
    private double viewModelLeftX = 0.0;
    private double viewModelLeftY = 0.0;
    private double viewModelLeftZ = 0.0;

    // Положение правой руки по координатам X, Y, Z.
    private double viewModelRightX = 0.0;
    private double viewModelRightY = 0.0;
    private double viewModelRightZ = 0.0;

    // Поворот левой и правой руки.
    private double viewModelLeftRotation = 0.0;
    private double viewModelRightRotation = 0.0;


    // ==========================================
    // ОБЩИЕ НАСТРОЙКИ РЕЖИМОВ
    // mode — выбранный режим визуального эффекта.
    // intervalTicks — интервал в игровых тиках.
    // ==========================================

    private String mode = "snow";
    private int intervalTicks = 10;


    // ==========================================
    // ФУНКЦИЯ: HUD
    // Настройки отображения информации на экране.
    // ==========================================

    // Показывать FPS.
    private boolean showFps = true;

    // Показывать пинг.
    private boolean showPing = true;

    // Показывать ник игрока.
    private boolean showName = true;

    // Показывать московское время.
    private boolean showMsk = true;

    // Показывать координаты X, Y, Z.
    private boolean showXyz = true;

    // Показывать список игроков онлайн.
    private boolean onlineList;


    // ==========================================
    // СОЗДАНИЕ ФУНКЦИИ
    // Передаёт ей название, описание и категорию.
    // ==========================================

    public Feature(String name, String description, String category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }


    // ==========================================
    // ОБЩИЕ МЕТОДЫ: ИНФОРМАЦИЯ О ФУНКЦИИ
    // ==========================================

    // Получить название.
    public String name() { return name; }

    // Получить описание.
    public String description() { return description; }

    // Получить категорию.
    public String category() { return category; }


    // ==========================================
    // ОБЩИЕ МЕТОДЫ: ВКЛЮЧЕНИЕ ФУНКЦИЙ
    // ==========================================

    // Проверить, включена ли функция.
    public boolean enabled() { return enabled; }

    // Установить состояние функции.
    public void setEnabled(boolean value) {
        enabled = value;
    }

    // Переключить состояние функции.
    public void toggle() {
        enabled = !enabled;
    }


    // ==========================================
    // ОБЩИЕ МЕТОДЫ: НАЗНАЧЕНИЕ КЛАВИШИ
    // ==========================================

    // Получить клавишу функции.
    public int keyCode() { return keyCode; }

    // Назначить клавишу функции.
    public void setKeyCode(int value) {
        keyCode = value;
    }


    // ==========================================
    // ОБЩИЕ МЕТОДЫ: РАЗМЕР ЭФФЕКТА
    // ==========================================

    public double size() { return size; }

    // Ограничение размера от 0.1 до 10.
    public void setSize(double value) {
        size = clamp(value, 0.1, 10.0);
    }


    // ==========================================
    // ОБЩИЕ МЕТОДЫ: СКОРОСТЬ ЭФФЕКТА
    // ==========================================

    public double speed() { return speed; }

    // Ограничение скорости от 0.1 до 10.
    public void setSpeed(double value) {
        speed = clamp(value, 0.1, 10.0);
    }


    // ==========================================
    // ОБЩИЕ МЕТОДЫ: КОЛИЧЕСТВО ЭЛЕМЕНТОВ
    // ==========================================

    public double amount() { return amount; }

    // Ограничение количества от 1 до 250.
    public void setAmount(double value) {
        amount = clamp(value, 1, 250);
    }


    // ==========================================
    // ОБЩИЕ МЕТОДЫ: ТОЛЩИНА ЭФФЕКТА
    // ==========================================

    public double thickness() { return thickness; }

    // Ограничение толщины от 0.5 до 5.
    public void setThickness(double value) {
        thickness = clamp(value, 0.5, 5);
    }


    // ==========================================
    // ОБЩИЕ МЕТОДЫ: ВЫБОР РЕЖИМА
    // Например: snow, souls, red.
    // ==========================================

    public String mode() { return mode; }

    public void setMode(String value) {
        mode = value;
    }


    // ==========================================
    // ОБЩИЕ МЕТОДЫ: ИНТЕРВАЛ
    // Интервал измеряется в игровых тиках.
    // ==========================================

    public int intervalTicks() { return intervalTicks; }

    public void setIntervalTicks(int value) {
        intervalTicks = Math.max(1, Math.min(100, value));
    }


    // ==========================================
    // ФУНКЦИЯ: HUD — ОТОБРАЖЕНИЕ FPS
    // ==========================================

    public boolean showFps() { return showFps; }

    public void setShowFps(boolean value) {
        showFps = value;
    }


    // ==========================================
    // ФУНКЦИЯ: HUD — ОТОБРАЖЕНИЕ PING
    // ==========================================

    public boolean showPing() { return showPing; }

    public void setShowPing(boolean value) {
        showPing = value;
    }


    // ==========================================
    // ФУНКЦИЯ: HUD — ОТОБРАЖЕНИЕ НИКА
    // ==========================================

    public boolean showName() { return showName; }

    public void setShowName(boolean value) {
        showName = value;
    }


    // ==========================================
    // ФУНКЦИЯ: HUD — МОСКОВСКОЕ ВРЕМЯ
    // ==========================================

    public boolean showMsk() { return showMsk; }

    public void setShowMsk(boolean value) {
        showMsk = value;
    }


    // ==========================================
    // ФУНКЦИЯ: HUD — КООРДИНАТЫ
    // ==========================================

    public boolean showXyz() { return showXyz; }

    public void setShowXyz(boolean value) {
        showXyz = value;
    }


    // ==========================================
    // ФУНКЦИЯ: HUD — СПИСОК ИГРОКОВ
    // ==========================================

    public boolean onlineList() { return onlineList; }

    public void setOnlineList(boolean value) {
        onlineList = value;
    }


    // ==========================================
    // НАСТРОЙКИ МАСШТАБА ОКОН
    // ==========================================

    public double windowScale() { return windowScale; }

    public void setWindowScale(double value) {
        windowScale = clamp(value, 0.5, 2.0);
    }


    // ==========================================
    // ФУНКЦИЯ: VIEW MODEL
    // Получение масштаба выбранной руки.
    // left = true — левая, false — правая.
    // ==========================================

    public double viewModelScale(boolean left) {
        return left ? viewModelLeftScale : viewModelRightScale;
    }


    // ==========================================
    // ФУНКЦИЯ: VIEW MODEL
    // Получение положения руки по X, Y, Z.
    // ==========================================

    public double viewModelX(boolean left) {
        return left ? viewModelLeftX : viewModelRightX;
    }

    public double viewModelY(boolean left) {
        return left ? viewModelLeftY : viewModelRightY;
    }

    public double viewModelZ(boolean left) {
        return left ? viewModelLeftZ : viewModelRightZ;
    }


    // ==========================================
    // ФУНКЦИЯ: VIEW MODEL
    // Изменение масштаба выбранной руки.
    // ==========================================

    public void setViewModelScale(boolean left, double v) {
        if (left) viewModelLeftScale = clamp(v, .5, 2);
        else viewModelRightScale = clamp(v, .5, 2);
    }


    // ==========================================
    // ФУНКЦИЯ: VIEW MODEL
    // Изменение положения руки по X, Y, Z.
    // ==========================================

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


    // ==========================================
    // ФУНКЦИЯ: VIEW MODEL
    // Получение и изменение угла поворота рук.
    // ==========================================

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


    // ==========================================
    // VIEW MODEL: СТАРЫЕ МЕТОДЫ
    // Оставлены для совместимости с другими
    // частями проекта. Используют правую руку.
    // ==========================================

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


    // ==========================================
    // ОБЩИЙ МЕТОД: ОГРАНИЧЕНИЕ ЗНАЧЕНИЙ
    // Не позволяет настройкам выходить
    // за минимальные и максимальные пределы.
    // ==========================================

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
