package app.volumestyles;
interface IAudioBridge {
    String snapshot(String levels) = 0;
    void restore() = 1;
    void destroy() = 16777114;
}