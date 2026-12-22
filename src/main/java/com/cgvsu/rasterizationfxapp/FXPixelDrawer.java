package com.cgvsu.rasterizationfxapp;

import com.cgvsu.rasterization.PixelDrawer;
import javafx.scene.image.PixelWriter;

public class FXPixelDrawer implements PixelDrawer {
    private PixelWriter pw;

    public FXPixelDrawer(PixelWriter pw) {
        this.pw = pw;
    }

    @Override
    public void putPixel(int x, int y, int color) {
        pw.setArgb(x,y, color);
    }
}
