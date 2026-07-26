package com.editor.Tools;

import com.editor.ActionLayer;
import com.editor.Canvas;

public class StraightLine extends ActionLayer {

    public StraightLine(Canvas canvas) {
        super(canvas);
    }

    /**
     * Draws line from start point to current point
     * 
     * @param row current mouse row position
     * @param col current mouse column position
     */
    @Override
    protected void applyTool(int row, int col) {
        clear();
        drawLine(startCol, startRow, col, row, false);
    }

}
