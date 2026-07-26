package com.editor;

public class Panner {
    private Canvas canvas;
    private int startY, startX, oldOffX, oldOffY;
    private boolean started = false;

    public Panner(Canvas c){
        canvas = c;
    }

    public void startAction(int x, int y) {
        startY= y;
        startX = x;
        oldOffX = canvas.getXOffset();
        oldOffY = canvas.getYOffset();
        started = true;
    }

    public void endAction() {
        started = false;
    }

    public void updateAction(int x, int y) {
        if (!started) {
            return;
        }
        int difX = x-startX;
        int difY = y-startY;
        canvas.setXOffset(oldOffX+difX);
        canvas.setYOffset(oldOffY+difY);
        canvas.repaint();
    }
}
