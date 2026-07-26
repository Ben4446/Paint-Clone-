package com.editor;

public abstract class CanvasAction {
    protected Canvas canvas;

    public CanvasAction(Canvas c){
        canvas = c;
    }

    public abstract CanvasAction doAction();
}
