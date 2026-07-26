package com.editor;

public abstract class LayerAction extends CanvasAction {
    protected Layer l;
    protected int lNum;
    protected LayersPanel lp;

    public LayerAction(Canvas c, Layer layer, int layerNum, LayersPanel layersPanel){
        super(c);
        l=layer;
        lNum=layerNum;
        lp=layersPanel;
    }
}
