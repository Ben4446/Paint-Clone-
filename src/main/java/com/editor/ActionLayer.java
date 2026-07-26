package com.editor;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public abstract class ActionLayer extends Layer {
    protected Canvas canvas;
    protected Color currentColor = Color.BLUE; // Default color
    protected int startRow, startCol; // For continuous drawing
    protected int prevRow, prevCol;
    protected boolean drawing = false;
    protected int drawThickness = 1;
    protected boolean paintAboveLayer = false;

    /**
     * Initialise an action layer owned by canvas
     * The layer has defaultColor null, as null tiles are ignored in overwrites
     * 
     * @param canvas owner
     */
    public ActionLayer(Canvas canvas) {
        super(canvas.getCanvasWidth(), canvas.getCanvasHeight(), "ActionLayer", new Color(1,0,0,0));
        //default color is a transparent but unlikely to be user chosen color
        this.canvas = canvas;
    }

    /**
     * Reconstructs this layer
     * useful to reset the dimensions if they have changed without updating this
     * actionLayer
     */
    public void reset(Canvas c) {
        canvas = c;
        reset(canvas.getCanvasWidth(), canvas.getCanvasHeight(), defaultColor);
    }

    public void reset(){reset(canvas);}

    /**
     * Clears the layer by filling the image with the default colour
     */
    public void clear() {
        Graphics2D g2d = this.image.createGraphics();
        try {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC, 1.0f));
            g2d.setColor(defaultColor);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        } finally {
            g2d.dispose();
        }
    }

    public void setDrawColor(Color c) {
        currentColor = c;
        //if draw color is same as default background color,
        //slightly change default color so it is distinct for overwriting
        if (c==defaultColor){defaultColor = new Color(defaultColor.getRGB()+1, true);}
    }

    public Color getDrawColor() {
        return currentColor;
    }

    public int getDrawThickness() {
        return drawThickness;
    }

    public void setDrawThickness(int thick) {
        drawThickness = Math.max(1, thick);
    }

    public boolean getPaintAboveLayer(){return this.paintAboveLayer;}

    /**
     * override if need extra args
     * probably needed for selection and shape
     * 
     * @param arg
     */
    public void passExtraArg(String arg) {}

    /**
     * Starts an action, saving the initial coords
     * Triggered by mouse press
     * 
     * @param row row of tile hovered
     * @param col col of tile hovered
     */
    public void startAction(int row, int col) {
        this.startRow = this.prevRow = row;
        this.startCol = this.prevCol = col;
        this.drawing = true;
        this.applyTool(row, col);
        canvas.repaint();
    }

    /**
     * Ends an action, committing the contents of the layer to the canvas
     * then clears this layer
     */
    public void endAction() {
        if (!drawing) {
            return;
        }
        this.drawing = false;
        commitToLayer();
        clear();
        canvas.repaint();
    }

    /**
     * Updates this layer with the current coords
     * The change this makes depends on the tool
     * 
     * @param row row of tile hovered
     * @param col col of tile hovered
     */
    public void updateAction(int row, int col) {
        if (!drawing) {
            return;
        }
        applyTool(row, col);
        this.prevRow = row;
        this.prevCol = col;
        canvas.repaint();
    }

    /**
     * Make changes to this layer using the initial and current mouse coords
     * Change depends on the selected tool
     * 
     * @param row row of tile hovered
     * @param col col of tile hovered
     */
    protected abstract void applyTool(int row, int col);

    /**
     * Commits this layer to the canvas by overwriting the current layer with these
     * changes
     */
    protected void commitToLayer() {
        canvas.commitActionLayer();
    }

    /**
     * Draws line using Graphics2D drawLine method
     * 
     * @param xStart starting x-coordinate
     * @param yStart starting y-coordinate
     * @param xEnd   ending x-coordinate
     * @param yEnd   ending y-coordinate
     * @param antialias true if antialiasing is enabled, false otherwise
     */
    public void drawLine(int xStart, int yStart, int xEnd, int yEnd, boolean antialias) {
        Graphics2D g2d = image.createGraphics();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, antialias ?
                RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC, 1.0f));
            g2d.setColor(currentColor);
            g2d.setStroke(new BasicStroke(drawThickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(xStart, yStart, xEnd, yEnd);
        } finally {
            g2d.dispose();
        }
        canvas.repaint();
    }

    /**
     * Draws pixel with specified thickness and antialiasing
     * 
     * @param row the pixel row
     * @param col the pixel column
     * @param thickness the thickness of the pixel
     * @param antialias true if antialiasing is enabled, false otherwise
     */
    public void drawThickPixel(int row, int col, int thickness, boolean antialias) {
        int thick = Math.max(1, thickness);
        Graphics2D g2d = image.createGraphics();

        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, antialias ?
            RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
            int half= thick / 2;
            //fillRect ignores if ARGB==0 so handle separatley
            if (currentColor.getRGB()==0){
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.CLEAR));
                g2d.fillRect(col - half, row - half, thick, thick);
            } else {
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC, 1.0f));
                g2d.setColor(currentColor);
                g2d.fillRect(col - half, row - half, thick, thick);
            }
        } finally {
            g2d.dispose();
        }
        canvas.repaint();
    }

    public void drawSinglePixel(int row, int col) {
        if (isWithinCanvas(row, col) && this.currentColor != null) {
             this.image.setRGB(col, row, this.currentColor.getRGB());
         }
    }

    /**
     * Checks if coordinates are within canvas
     * 
     * @param row the row to check
     * @param col the column to check
     * @return true if coordinates are within canvas bounds, false otherwise
     */
    public boolean isWithinCanvas(int row, int col) {
        return row >= 0 && row < getHeight() && col >= 0 && col < getWidth();
    }

    /**
     * returns the BufferedImage that should be displayed to represent the current layer
     * considers paintAboveLayer to determine how to display itself
     * @return
     */
    public BufferedImage getCurLayerDisplay(){
        Layer cur = canvas.getCurrentLayer();
        if (paintAboveLayer){
            //paint action after cur
            BufferedImage bim = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = bim.createGraphics();
            g2d.drawImage(cur.getBufferedImage(),0,0,null);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            g2d.drawImage(getBufferedImage(),0,0,null);
            g2d.dispose();
            return bim;
        } else {
            //paint edited pixels in action instead of those pixels in cur
            return cur.makeOverwrittenImage(this, defaultColor.getRGB());
        }
    }

}
