package com.editor;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

import com.editor.Tools.Pencil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Canvas extends JPanel {
    @JsonProperty
    private Layer[] layers; // first layer is bottom, higher numbers are on top
    @JsonProperty
    private int canvasWidth;
    @JsonProperty
    private int canvasHeight;
    @JsonProperty
    private int numLayers;
    @JsonProperty
    private int curLayer; // note higher number is on top
    private ActionLayer actionLayer;
    private Panner panner;
    private int clicking = 0;
    private double scale = 1;
    private BufferedImage bg;
    private Color drawColor = Color.BLUE;
    private int drawThickness = 1;
    private int xOffset = 0;
    private int yOffset = 0;
    private UndoStack undoStack = new UndoStack();
    private Window window;

    /**
     * Initialise a canvas with width and height, which will store and manage layers
     * of the same dimensions
     * Creates one layer, with all values transparent
     * Listens to the mouse, to update the actionLayer
     * 
     * @param _width
     * @param _height
     */
    public Canvas(@JsonProperty("canvasWidth")int _width, @JsonProperty("canvasHeight")int _height) {
        canvasWidth = _width;
        canvasHeight = _height;
        layers = new Layer[1];
        layers[0] = new Layer(canvasWidth, canvasHeight, "Layer 1");
        numLayers = 1;
        curLayer = 0;

        actionLayer = new Pencil(this);
        actionLayer.setDrawColor(drawColor);
        actionLayer.setDrawThickness(drawThickness);

        panner = new Panner(this);

        setupMouseListener();
        calcBestScale();
        setBackground(Color.GRAY);

        BufferedImage bg= new BufferedImage(canvasWidth, canvasHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = bg.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, canvasWidth, canvasHeight);   
    }

    public void setWindow(Window w){
        window = w;
    }

    /**
     * @deprecated
     * @param _width
     * @param _height
     */
    @Deprecated
    public void reset(int _width, int _height){
        canvasWidth = _width;
        canvasHeight = _height;
        layers = new Layer[1];
        layers[0] = new Layer(canvasWidth, canvasHeight, "Layer 1");
        numLayers = 1;
        curLayer = 0;
        undoStack = new UndoStack();
        xOffset = yOffset = 0;
        clicking = 0;
        scale = 1;
        drawColor = Color.BLUE;
        drawThickness = 1;

        actionLayer = new Pencil(this);
        actionLayer.setDrawColor(drawColor);
        actionLayer.setDrawThickness(drawThickness);

        panner = new Panner(this);

        setupMouseListener();
        calcBestScale();
        setBackground(Color.GRAY);

        BufferedImage bg= new BufferedImage(canvasWidth, canvasHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = bg.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, canvasWidth, canvasHeight);   
    }

    /**
     * Changes the dimensions of all layers (including actionLayer) to match this
     * canvas
     * Re-calculates the best scaling to fit the screen
     */
    private void resizeLayers() {
        for (int l = 0; l < numLayers; l++) {
            layers[l].setHeight(canvasHeight);
            layers[l].setWidth(canvasWidth);
        }
        actionLayer.setHeight(canvasHeight);
        actionLayer.setWidth(canvasWidth);
        calcBestScale();
    }

    public int getCanvasWidth() {
        return canvasWidth;
    }

    /**
     * Sets the width attribute, and resizes all layers to match
     * 
     * @param _width
     */
    public void setCanvasWidth(int _width) {
        canvasWidth = _width;
        resizeLayers();
    }

    public int getCanvasHeight() {
        return canvasHeight;
    }

    /**
     * Sets the height attribute, and resizes all layers to match
     * 
     * @param _height
     */
    public void setCanvasHeight(int _height) {
        canvasHeight = _height;
        resizeLayers();
    }

    /**
     * sets width and height, and then resizes both together
     * 
     * @param _width
     * @param _height
     */
    public void setDimensions(int _width, int _height) {
        canvasWidth = _width;
        canvasHeight = _height;
        resizeLayers();
    }

    @JsonIgnore
    public ActionLayer getTool() {
        return actionLayer;
    }

    public void setTool(ActionLayer newTool) {
        actionLayer = newTool;
        actionLayer.reset();
        actionLayer.setDrawColor(drawColor);
        actionLayer.setDrawThickness(drawThickness);
    }

    public void commitActionLayer(){
        //overwrite curLayer with actionLayer
        Layer cur = layers[curLayer];
        //overwrite, ignoring the default Color since these are not in the edit
        Layer inverse = cur.overwrite(actionLayer, actionLayer.getDefaultColor().getRGB());

        //add to undo stack if something changed
        if (inverse != null) {
            undoStack.push(new DrawingAction(this, cur.getID(), inverse));
            // add the used color to the palette when the user draws something on the canvas
            if (window != null) {
                window.addColorToPalette(this.drawColor);
            }
        }
    }

    /**
     * Pushes an action to the undo stack
     * @param action
     */
    public void pushAction(CanvasAction action) {
        if (action != null) {
            undoStack.push(action);
        }
    }


    public void undo(){
        undoStack.undo();
    }
    public void redo(){
        undoStack.redo();
    }

    @JsonIgnore
    public Layer getCurrentLayer() {
        return layers[curLayer];
    }

    @JsonIgnore
    public int getCurrentLayerNum(){return curLayer;}

    public Layer getLayer(int layerNum){return layers[layerNum];}

    public Layer getLayerByID(int id){
        for (int i=0;i<numLayers;i++){
            Layer l = layers[i];
            if (l.getID() == id){return l;}
        }
        return null;
    }

    public int getNumLayers(){return numLayers;}

    /**
     * Sets the current layer
     * Higher number is on top
     * 
     * @param cur number of new current layer
     */
    public void setCurrentLayer(int cur) {
        if (cur >= 0 && cur < numLayers) {
            curLayer = cur;
        }
    }

    public void setCurrentLayerByID(int id){
        for (int i=0;i<numLayers;i++){
            Layer l = layers[i];
            if (l.getID() == id){curLayer = i; return;}
        }
    }

    public int getLayerNumByID(int id){
        for (int i=0;i<numLayers;i++){
            Layer l = layers[i];
            if (l.getID() == id){return i;}
        }
        return -1;
    }

    /**
     * Creates a new layer on the canvas
     * Also returns the new layer
     */
    public Layer addLayer() {
        numLayers++;
        Layer[] newLayers = new Layer[numLayers];
        int i;
        for (i = 0; i < (numLayers - 1); i++) {
            newLayers[i] = layers[i];
        }
        String name = "Layer " + (i+1);
        newLayers[i] = new Layer(canvasWidth, canvasHeight, name);
        layers = newLayers;
        curLayer = i;
        
        repaint();
        return layers[i];
    }

    /**
     * Adds the passed layer to the canvas
     * Likely just a debug function, as the user will only create new, blank layers
     * 
     * @param newLayer
     */
    public void addLayer(Layer newLayer) {
        numLayers++;
        Layer[] newLayers = new Layer[numLayers];
        int i;
        for (i = 0; i < (numLayers - 1); i++) {
            newLayers[i] = layers[i];
        }
        newLayers[i] = newLayer;
        layers = newLayers;
        curLayer = i;
        
        repaint();
    }

    /**
     * Deletes a layer from the canvas. Other layers are shuffled up/down to fill
     * the gap
     * 
     * @param layerNum
     * @return success boolean
     */
    public boolean removeLayer(int layerNum) {
        if (layerNum >= numLayers) {
            return false;
        }
        numLayers--;
        Layer[] newLayers = new Layer[numLayers];
        int oldLayer;
        int newLayer = 0;
        for (oldLayer = 0; oldLayer < (numLayers + 1); oldLayer++, newLayer++) {
            if (oldLayer == layerNum) {
                newLayer--;
                continue;
            } // skip the deleted layer, but don't leave a blank in the new layers
            newLayers[newLayer] = layers[oldLayer];
        }
        layers = newLayers;
        //move curLayer down with its layer if deletion layer is below it
        //if curLayer is the last one and it is deleted, move curLayer down to the layer below
        if (curLayer>layerNum || curLayer==numLayers){curLayer--;}

        return true;
    }

    /**
     * Changes a layer's position. Other layers are shuffled up/down to fill the gap
     * 
     * @param oldNum
     * @param newNum
     * @return success boolean
     */
    public boolean moveLayer(int oldNum, int newNum) {
        if (oldNum >= numLayers || newNum >= numLayers) {
            return false;
        }
        if (oldNum <0 || newNum <0) {
            return false;
        }
        if (oldNum == newNum) {
            return true;
        }
        Layer moving = layers[oldNum];
        if (oldNum < newNum) {
            for (int l = oldNum; l < newNum; l++) {
                layers[l] = layers[l + 1];
            }
            layers[newNum] = moving;
            //if curLayer in the block that moved down
            //it should follow
            if (oldNum<curLayer && curLayer<=newNum){
                curLayer--;
            } else if (curLayer==oldNum){curLayer=newNum;}
        } else {
            for (int l = oldNum; l > newNum; l--) {
                layers[l] = layers[l - 1];
            }
            layers[newNum] = moving;
            //if curLayer in the block that moved up
            //it should follow
            if (oldNum>curLayer && curLayer>=newNum){
                curLayer++;
            } else if (curLayer==oldNum){curLayer=newNum;}
        }
        return true;
    }

    /**
     * Change the visibility of the given layer
     * 
     * @param layerNum
     * @param vis      true=visible, false=not visible
     * @return success boolean
     */
    public boolean setLayerVisible(int layerNum, boolean vis) {
        if (layerNum >= numLayers) {
            return false;
        }
        layers[layerNum].setVisible(vis);
        return true;
    }

    public boolean getLayerVisible(int layerNum) {
        if (layerNum >= numLayers) {
            return false;
        }
        return layers[layerNum].getVisible();
    }

    /**
     * Sets the saved drawColor, and updates the action layer's colour
     * @param c
     */
    public void setDrawColor(Color c) {
        drawColor = c;
        actionLayer.setDrawColor(c);
    }

    /**
     * Note this is the saved drawColor in the canvas
     * If the current tool's colour is different (eg. eraser is always transparent) it will not be shown here
     * @return
     */
    @JsonIgnore
    public Color getDrawColor() {
        return drawColor;
    }

    /**
     * Sets the saved drawThickness, and updates the action layer's thickness
     * @param thick
     */
    public void setDrawThickness(int thick){
        drawThickness=thick;
        actionLayer.setDrawThickness(thick);
    }
    /**
     * Note this is the saved drawThickness in this canvas
     * If the current tool uses a specialised thickness (eg. pencil is always 1), it will not be shown here
     * @return
     */
    @JsonIgnore
    public int getDrawThickness(){
        return drawThickness;
    }

    /**
     * pass extra args to the actionLayer
     * probably needed for selection and shape
     * 
     * @param s arg
     */
    public void passExtraDrawArg(String s) {
        actionLayer.passExtraArg(s);
    }

    /**
     * Adds mouse listeners for press, release and drag
     * These calculate the hovered tile by the mouse
     * And then trigger functions in the action layer, passing the location of the
     * tile to them
     * The action layer then decides how to use these actions to draw on the canvas
     */
    private void setupMouseListener() {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton()==1){
                    Point p = getAdjustedCoordinates(e);
                    if (!isValidPoint(p)) {return;}
                    actionLayer.startAction(p.y, p.x);
                    clicking = 1;
                } else if (e.getButton()==3){
                    panner.startAction(e.getX(),e.getY());
                    clicking = 3;
                }
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton()==1){
                    actionLayer.endAction();
                    //update preview on layers panel
                    updatePreview(curLayer);
                } else if (e.getButton()==3){
                    panner.endAction();
                }
                clicking = 0;
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (clicking==1){
                    Point p = getAdjustedCoordinates(e);
                    actionLayer.updateAction(p.y, p.x);
                } else if (clicking==3){
                    panner.updateAction(e.getX(),e.getY());
                }
                repaint();
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    public void updatePreview(int layerNum){
        window.updatePreview(layerNum);
    }

    /**
     * Sets new values for xOffset and yOffset
     * to centre the canvas
     */
    private void centreCanvas(){
        xOffset = (int) (getWidth() - (canvasWidth * scale)) / 2;
        yOffset = (int) (getHeight() - (canvasHeight * scale)) / 2;
    }

    @JsonIgnore
    public int getXOffset() {return xOffset;}
    @JsonIgnore
    public int getYOffset() {return yOffset;}
    public void setXOffset(int x){xOffset = x;}
    public void setYOffset(int y){yOffset = y;}

    /**
     * Converts mouse event coordinates to adjusted coordinates based on current
     * offset and scale
     * This method transforms screen coordinates to the logical coordinate system
     * used by the application
     * 
     * @param e
     * @return
     */
    private Point getAdjustedCoordinates(MouseEvent e) {

        int x = (int) ((e.getX() - xOffset) / scale);
        int y = (int) ((e.getY() - yOffset) / scale);

        return new Point(x, y);
    }

    /**
     * Checks point is in bounds of canvas
     * Assumes offset has been calculated already,
     * so both point and canvas are from (0,0)
     * @param p
     * @return
     */
    private boolean isValidPoint(Point p) {
        return p.x >= 0 && p.x < canvasWidth &&
                p.y >= 0 && p.y < canvasHeight;
    }

    /**
     * Calculates the best scale for the canvas to fit the screen
     * And sets the scale to that
     */
    public void calcBestScale() {
        double bestXscale = (double) getWidth() / canvasWidth;
        double bestYscale = (double) getHeight() / canvasHeight;
        setScale(Math.max(Math.min(bestXscale, bestYscale), 0));
        centreCanvas();
        repaint();
    }

    @JsonIgnore
    public double getScale() {
        return scale;
    }

    public void setScale(double s) {
        scale = s;
        repaint();
    }

    /**
     * allows for incremental changes to scale
     * ie. zooming in and out
     * 
     * @param change +ve = zoom in, -ve = zoom out
     */
    public void changeScale(double change) {
        scale = Math.max(0, scale + change); // clamp to 0
        repaint();
    }

    public void multiplyScale(double multiplier){
        scale = Math.max(0, scale*multiplier); // clamp to 0
        repaint();
    }

    public void printToTerminal(){
        System.out.println("Canvas Info:");
        System.out.println(" Dimensions: " + canvasWidth + "x" + canvasHeight);
        System.out.println(" Scale: " + scale);
        System.out.println(" Offset: " + xOffset + "," + yOffset);
        System.out.println(" Layers: " + numLayers);
        System.out.println(" Current Layer: " + curLayer);
        for (int i=0;i<numLayers;i++){
            Layer l = layers[i];
            if (l != null) {
                System.out.println(" Layer " + i + " (ID: " + l.getID() + "): Visible=" + l.getVisible() + " ID: " + l.getID());
            }
            else {
                System.out.println(" Layer " + i + ": null");
            }
        }
    }

    /**
     * Override the displaying of this panel to display the layers on the canvas.
     * The action layer displays instead of the current layer when its pixels are
     * not null, or displays as well as the current layer if its getPaintAboveLayer
     * method is true.
     * A white background is drawn first to show the bounds of the canvas
     * The canvas is centred within the panel using the xOffset and yOffset values
     * This is called automatically when the panel updates
     * 
     * @param g
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int scaledWidth = (int) (canvasWidth*scale);
        int scaledHeight = (int) (canvasHeight*scale);
        if (bg != null) {
            g.drawImage(bg, xOffset, yOffset, scaledWidth, scaledHeight, null);
        } else {
            g.setColor(Color.WHITE);
            g.fillRect(xOffset, yOffset, scaledWidth, scaledHeight);
            g.setColor(Color.LIGHT_GRAY);
            g.drawRect(xOffset, yOffset, scaledWidth, scaledHeight);
        }

        for (int l = 0; l < numLayers; l++) {
            Layer layer = layers[l];
            if (layer == null || !layer.getVisible()) {
                continue;
            }

            BufferedImage layerImage = layer.getBufferedImage();
            if (layerImage == null) {
                continue;
            }

            if (l != curLayer) {
                g.drawImage(layerImage, xOffset, yOffset, scaledWidth, scaledHeight, null);
            } else {
                BufferedImage actionImage = actionLayer.getBufferedImage();
                if (actionImage == null) {
                    //if no actionLayer
                    g.drawImage(layerImage, xOffset, yOffset, scaledWidth, scaledHeight, null);
                    continue;
                } else {
                    g.drawImage(actionLayer.getCurLayerDisplay(), xOffset, yOffset, scaledWidth, scaledHeight, null);
                }
            }
        }
    }
}
