package com.editor;

public class LayerCreateAction extends LayerAction {
    
    /**
     * Will undo a create ie. delete the added layer
     * @param c
     * @param layer
     * @param layerNum
     * @param layersPanel
     */
    public LayerCreateAction(Canvas c, Layer layer, int layerNum, LayersPanel layersPanel){
        super(c, layer, layerNum, layersPanel);
    }

    public CanvasAction doAction(){
        if (l == null) {System.out.println("no action");return null;}
        lp.delete(l);
        return new LayerDeleteAction(canvas, l, lNum, lp);
    }
}
