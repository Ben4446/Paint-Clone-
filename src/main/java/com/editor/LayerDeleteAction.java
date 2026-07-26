package com.editor;

public class LayerDeleteAction extends LayerAction {
    
    /**
     * Will undo a delete ie. recreate the deleted layer
     * @param c
     * @param layer
     * @param layerNum
     * @param layersPanel
     */
    public LayerDeleteAction(Canvas c, Layer layer, int layerNum, LayersPanel layersPanel){
        super(c, layer, layerNum, layersPanel);
    }

    public CanvasAction doAction(){
        if (l == null) {System.out.println("no action");return null;}
        lp.addLayer(l, lNum);
        return new LayerCreateAction(canvas, l, lNum, lp);
    }
}
