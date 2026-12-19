package com.yihuan.assistant;
import android.view.Surface;
interface IShellService {
    String exec(String command) = 1;
    int createVirtualDisplay(String name, int width, int height, int dpi, in Surface surface) = 2;
    void releaseVirtualDisplay() = 3;
    String virtualDisplayError() = 4;
    void destroy() = 16777114;
}
