package com.editor.Tools;

import com.editor.*;
import com.editor.Util.*;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;


public class Selection extends ActionLayer{
    private enum State {IDLE, SELECT, PLACING}
    private State state = State.IDLE;
    private boolean keepTrans = false;
    protected Layer selection;
    protected Layer curLayer;
    protected int selTopLeftRow, selTopLeftCol;
    protected int selWidth, selHeight;
    protected String application = "copy";


    /**
     * A tool that selects a rectangular area
     * And then allows for it to be either copied or moved
     * To somewhere else on the canvas
     * @param canvas
     */
    public Selection(Canvas canvas){
        super(canvas);
        this.paintAboveLayer = true;
        curLayer = canvas.getCurrentLayer();
    }

    @Override
    /**
     * Allows the functionality to be set
     * @param arg "copy" or "move", to determine whether the selected area should be copied or moved
     */
    public void passExtraArg(String arg) {
        arg = arg.toLowerCase();
        if (arg.equals("copy") || arg.equals("move")){
            application=arg;}
        else if (arg.equals("keeptrans")){
            keepTrans = true;
        } else if (arg.equals("bintrans")){
            keepTrans = false;
        }
    }

    @Override
    /**
     * Override the functionality on start depending on state
     * If IDLE, moves to SELECT
     * If SELECT, checks if the next click is in the selected area
     * if so, moves to PLACING otherwise resets to IDLE
     */
    public void startAction(int row, int col){
        if (state == State.SELECT){ //was just in selection phase
            //if next click is not in selected area, this action should do nothing
            if (selTopLeftRow<row && row<selTopLeftRow+selHeight
                && selTopLeftCol<col && col<selTopLeftCol+selWidth){
                    state = State.PLACING;
                    if (application.equals("move")){deleteSelectedArea();}
            } else{
                state = State.IDLE;
            }
        } else {
            state = State.SELECT;
        }
        super.startAction(row, col);
    }

    @Override
    /**
     * override since different functionality depending on state
     * If SELECT, saves that selection
     * If PLACING, commits the changes
     */
    public void endAction() {
        this.drawing = false;
        if (state == State.SELECT){ //just drew a selection rectangle, hasn't made any changes yet
            saveSelection();
        } else if (state == State.PLACING){ //moved selection to where it wants to be
            commitChanges();
        }

    }

    /**
     * Remove the selected area
     * Intended for removing an area after its selected when moving
     */
    private void deleteSelectedArea(){
        clear();
        Graphics2D g = createGraphics();
        try {
            g.setComposite(AlphaComposite.Clear);
            g.fillRect(selTopLeftCol, selTopLeftRow, selWidth, selHeight);
        } finally {
            g.dispose();
        }
        commitToLayer();
    }

    /**
     * saves the selected area of the currentLayer as a layer
     * width and height of layer are that of the area, not this layer
     */
    private void saveSelection(){
        curLayer = canvas.getCurrentLayer();
        //save it a a layer?
        //then can getPixelAt, reduceAlpha, then setPixelAt with offset on this layer
        int rs = Math.min(startRow,prevRow);
        int re = Math.max(startRow,prevRow);
        int cs = Math.min(startCol,prevCol);
        int ce = Math.max(startCol,prevCol);
        selHeight = re-rs+1; //re and rs are inclusive
        selWidth = ce-cs+1;
        selection = new Layer(selWidth,selHeight,null);
        for (int r=rs;r<=re;r++){
            for (int c=cs;c<=ce;c++){
                int argb = curLayer.getPixelARGB(c,r); 
                selection.setPixelARGB(c-cs, r-rs, argb);
            }
        }
        //save top left coords for offsets
        selTopLeftRow = rs;
        selTopLeftCol = cs;
    }

    /**
     * Paint the selected area and commit it to current layer
     */
    private void commitChanges() {
        int offsetR = prevRow - startRow;
        int offsetC = prevCol - startCol;

        clear();
        for (int r=0; r<selHeight; r++){
            for (int c=0; c<selWidth; c++){
                Color selColor = selection.getPixelColor(c,r);
                //if transparent and we are binning trans, skip
                if (keepTrans || selColor.getAlpha()!=0){
                    setPixelARGB(selTopLeftCol+c+offsetC, selTopLeftRow+r+offsetR, selColor.getRGB());
                }
            }
        }
        commitToLayer();
        clear();
        state = State.IDLE;
    }

    /**
     * applies this tool
     * if drawing a selection, overlays a translucent blue rectangle
     *    to show where is selected
     * if applying, overlays the change that will be made, but tinted and translucent
     *    to show the change being made
     */
    @Override
    protected void applyTool(int row, int col) {
        clear();
        if (state == State.SELECT) {
            int rs = Math.min(startRow, row);
            int re = Math.max(startRow, row);
            int cs = Math.min(startCol, col);
            int ce = Math.max(startCol, col);
            for (int r = rs; r <= re; r++) {
                for (int c = cs; c <= ce; c++) {
                    // blue overlay
                    setPixelColor(c, r, new Color(0, 0, 128, 50));
                }
            }

        } else if (state == State.PLACING) {
            int offsetR = row - startRow;
            int offsetC = col - startCol;
            for (int ry = 0; ry < selHeight; ry++) {
                for (int cx = 0; cx < selWidth; cx++) {
                    Color base = selection.getPixelColor(cx, ry);
                    // tint in preview
                    Color tinted = ColorUtil.tint(base, 0, 100, 100, -100, true);
                    setPixelColor(selTopLeftCol + cx + offsetC,
                                  selTopLeftRow + ry + offsetR,
                                  tinted);
                }
            }
        }
    }
}