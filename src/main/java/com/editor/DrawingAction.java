package com.editor;

public class DrawingAction extends CanvasAction {
    private int lID;
    private Layer action;

    public DrawingAction(Canvas c, int layerID, Layer change){
        super(c);
        lID = layerID;
        action = change;
    }

    @Override
    public DrawingAction doAction(){
        if (action == null) {System.out.println("no action");return null;}
        //get layer that was changed
        Layer l = canvas.getLayerByID(lID);
        //if deleted since then stop
        if (l==null){System.out.println("no layer");return null;}
        //undo the change and return the redo
        //since the action is the whole layer state we should return to,
        //all pixels should be transferred
        Layer inverse =  l.overwrite(action, -1);
        //update preview
        int layerNum = canvas.getLayerNumByID(lID);
        canvas.updatePreview(layerNum);
        if (inverse == null) {System.out.println("no inverse");return null;}
        //paint changes
        canvas.repaint();
        return new DrawingAction(canvas, lID, inverse);
    }
}
