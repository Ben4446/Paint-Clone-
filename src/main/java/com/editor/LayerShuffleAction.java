package com.editor;

public class LayerShuffleAction extends LayerAction {
    private int shuf;

    /**
     * Will undo a shuffle ie. move the layer back to its start location
     * @param c
     * @param layer
     * @param layerNum
     * @param layersPanel
     */
    public LayerShuffleAction(Canvas c, Layer layer, int layerNum, LayersPanel layersPanel, int shuffle){
        super(c, layer, layerNum, layersPanel);
        shuf = shuffle;
    }

    public CanvasAction doAction(){
        if (l == null) {System.out.println("no action");return null;}
        int newNum = lp.shuffleNoUndo(lp.getLayerPanel(lNum),shuf);
        return new LayerShuffleAction(canvas, l, newNum, lp, -shuf);
    }
}
