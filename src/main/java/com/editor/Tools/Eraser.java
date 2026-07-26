package com.editor.Tools;
import java.awt.Color;
import com.editor.Canvas;

public class Eraser extends Brush {
    // private Layer backupLayer; // copy layer before erasing
    
    public Eraser(Canvas canvas) {
        super(canvas);
        currentColor = new Color(0,0,0,0);
    }

    @Override
    public void setDrawColor(Color c){}
}
