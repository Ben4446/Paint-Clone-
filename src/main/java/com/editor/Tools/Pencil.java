package com.editor.Tools;

import com.editor.*;

public class Pencil extends Brush {
    /**
     * Same as brush but always thickness 1
     * @param canvas
     */
    public Pencil(Canvas canvas) {
        super(canvas);
        this.drawThickness=1;
    }

    @Override
    //Pencil should always have thickness 1, so ignore setDrawThickness calls
    public void setDrawThickness(int thick){}

}
