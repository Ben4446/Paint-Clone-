package com.editor.Tools;

import com.editor.ActionLayer;
import com.editor.Canvas;

public class Brush extends ActionLayer {
    public Brush(Canvas canvas) {
        super(canvas);
    }

    @Override
    protected void applyTool(int row, int col) {
        //draws a line between the previous location and the new one
        //this makes a solid line even if refresh rate causes mouse to skip over pixels
        //you could enable anti-aliasing but it breaks flood fill
        drawLine(prevCol, prevRow, col, row, false);
    }
}
