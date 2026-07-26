package com.editor;

import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

import java.awt.Color;

import com.editor.Util.ButtonBuilder;
import com.editor.Util.ShuffleArray;

public class LayersPanel extends JPanel{
    Canvas canvas;
    LayerPanel[] layers;
    JButton create;
    JFrame parent;
    JPanel mainPanel;

    private boolean isIsolated = false;
    private boolean[] previousVisibility = null;
    private int isolatedLayerId = -1;

    public LayersPanel(JFrame p, Canvas c){
        initPanel(p, c);
    }

    public void reset(JFrame p, Canvas c){
        removeAll();
        initPanel(p, c);
    }

    public void initPanel(JFrame p, Canvas c) {
        parent = p;
        canvas = c;

        setBackground(Color.GRAY);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        TitledBorder border = new TitledBorder("Layers");
        border.setTitleJustification(TitledBorder.CENTER);
        setBorder(border);

        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        ButtonBuilder bb = new ButtonBuilder();
        bb.width(16).height(16);
        ImageIcon icon = new ImageIcon("src/icons/LayerPanel/Plus.png");
        bb.tooltip("Create New Layer").icon(icon);
        JButton create = (JButton) bb.build();
        create.addActionListener(e -> createNew());
        add(create);
        add(mainPanel);

        layers = new LayerPanel[canvas.getNumLayers()];

        for (int i=0;i<canvas.getNumLayers();i++){
            layers[i] = new LayerPanel(canvas.getLayer(i), this);
            if (i==canvas.getCurrentLayerNum()){layers[i].setSelected(true);}
        }
        resetMainPanel();
    }

    public String getRandomName(){
        return Integer.toString((int)(Math.random()*65000));
    }

    public void updatePreview(int layerNum){
        layers[layerNum].updatePreview();
        mainPanel.revalidate();
        mainPanel.repaint();
    }
    public void updatePreviews(){
        for (LayerPanel lp : layers){lp.updatePreview();}
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public void resetMainPanel(){
        mainPanel.removeAll();
        for (int i=layers.length-1;i>=0;i--){
            mainPanel.add(layers[i]);
        }
        mainPanel.revalidate();
        resetSelected();
        mainPanel.repaint();
    }

    /**
     * Resets which layer is displayed as selected
     */
    public void resetSelected(){
        for (int i=0;i<canvas.getNumLayers();i++){
            if (i==canvas.getCurrentLayerNum()){layers[i].setSelected(true);}
            else {layers[i].setSelected(false);}
        }
    }

    public Layer createNew(){
        int oldLayerID = -1;
        if (canvas.getNumLayers() > 0) {
            oldLayerID = canvas.getLayer(canvas.getCurrentLayerNum()).getID();
        }
        Layer l = canvas.addLayer();

        LayerPanel[] newLPanel = new LayerPanel[canvas.getNumLayers()];
        System.arraycopy(layers, 0, newLPanel, 0, layers.length);
        newLPanel[newLPanel.length-1] = new LayerPanel(l, this);
        layers = newLPanel;

        resetMainPanel();
        canvas.setCurrentLayerByID(oldLayerID); // keeps old layer selected
        resetSelected();
        canvas.pushAction(new LayerCreateAction(canvas, l, layers.length-1, this));
        return l;
    }
    public Layer createNew(String n){
        int oldLayerID = canvas.getLayer(canvas.getCurrentLayerNum()).getID();
        Layer l = canvas.addLayer();
        l.setName(n);

        LayerPanel[] newLPanel = new LayerPanel[canvas.getNumLayers()];
        System.arraycopy(layers, 0, newLPanel, 0, layers.length);
        newLPanel[newLPanel.length-1] = new LayerPanel(l, this);
        layers = newLPanel;

        resetMainPanel();
        canvas.setCurrentLayerByID(oldLayerID); // keeps old layer selected
        resetSelected();
        canvas.pushAction(new LayerCreateAction(canvas, l, layers.length-1, this));
        return l;
    }

    public void addLayer(Layer l, int layerNum){
        int oldLayerID = canvas.getLayer(canvas.getCurrentLayerNum()).getID();
        canvas.addLayer(l);

        LayerPanel[] newLPanel = new LayerPanel[canvas.getNumLayers()];
        System.arraycopy(layers, 0, newLPanel, 0, layers.length);
        newLPanel[newLPanel.length-1] = new LayerPanel(l, this);
        layers = newLPanel;

        move(layers[layers.length-1], layerNum);

        resetMainPanel();
        canvas.setCurrentLayerByID(oldLayerID); // keeps old layer selected
        resetSelected();
    }

    public void delete(LayerPanel l){
        int delNum = canvas.getLayerNumByID(l.getLayer().getID());
        canvas.removeLayer(delNum);
        LayerPanel[] newLayers = new LayerPanel[canvas.getNumLayers()];

        for (int i=0,j=0;i<layers.length;i++){
            if(i == delNum){
                continue;
            }
            newLayers[j++] = layers[i];
        }
        layers = newLayers;
        resetMainPanel();
        resetSelected();
        repaintCanvas();
        canvas.pushAction(new LayerDeleteAction(canvas, l.getLayer(), delNum, this));
    }

    public void delete(Layer l){
        int delNum = canvas.getLayerNumByID(l.getID());
        canvas.removeLayer(delNum);
        LayerPanel[] newLayers = new LayerPanel[canvas.getNumLayers()];

        for (int i=0,j=0;i<layers.length;i++){
            if(i == delNum){
                continue;
            }
            newLayers[j++] = layers[i];
        }
        layers = newLayers;
        resetMainPanel();
        resetSelected();
        repaintCanvas();
    }

    public void shuffle(LayerPanel lp, int x){
        int oldNum = canvas.getLayerNumByID(lp.getLayer().getID());
        int newNum = oldNum + x;
        if (newNum < 0 || newNum >= canvas.getNumLayers()){
            return;
        }
        canvas.moveLayer(oldNum,newNum);
        layers = (LayerPanel[]) ShuffleArray.shuffle(layers, oldNum, newNum, layers.length);
        resetMainPanel();
        repaintCanvas();
        canvas.pushAction(new LayerShuffleAction(canvas, lp.getLayer(), newNum, this, -x));
    }
    public int shuffleNoUndo(LayerPanel lp, int x){
        int oldNum = canvas.getLayerNumByID(lp.getLayer().getID());
        int newNum = oldNum + x;
        if (newNum < 0 || newNum >= canvas.getNumLayers()){
            return oldNum;
        }
        canvas.moveLayer(oldNum,newNum);
        layers = (LayerPanel[]) ShuffleArray.shuffle(layers, oldNum, newNum, layers.length);
        resetMainPanel();
        repaintCanvas();
        return newNum;
    }

    public void move(LayerPanel lp, int newNum){
        int oldNum = canvas.getLayerNumByID(lp.getLayer().getID());
        if (newNum < 0 || newNum >= canvas.getNumLayers()){
            return;
        }
        canvas.moveLayer(oldNum,newNum);
        layers = (LayerPanel[]) ShuffleArray.shuffle(layers, oldNum, newNum, layers.length);
        resetMainPanel();
        repaintCanvas();
    }

    public void select(LayerPanel l){
        canvas.setCurrentLayerByID(l.getLayer().getID());
        resetSelected();
    }

    public void isolateLayer(LayerPanel selectedLayerPanel) {
        int selectedLayerId = selectedLayerPanel.getLayer().getID();
        for (LayerPanel lp : layers){lp.isolate.setSelected(false);}
        // if isolated go back to previous state
        if (isIsolated && isolatedLayerId == selectedLayerId) {
            for (int i = 0; i < canvas.getNumLayers(); i++) {
                Layer currentLayer = canvas.getLayer(i);
                boolean visible = previousVisibility[i];

                if (currentLayer.getVisible() != visible) {
                    currentLayer.toggleVisibility();
                }
            }

            isIsolated = false;
            previousVisibility = null;
            isolatedLayerId = -1;
        } else {
            // save visibility settings
            if (!isIsolated) {
                previousVisibility = new boolean[canvas.getNumLayers()];
                for (int i = 0; i < canvas.getNumLayers(); i++) {
                    previousVisibility[i] = canvas.getLayer(i).getVisible();
                }
            }
            isIsolated = true;
            isolatedLayerId = selectedLayerId;
            int layerNum = canvas.getLayerNumByID(selectedLayerId);
            getLayerPanel(layerNum).isolate.setSelected(true);
            for (int i = 0; i < canvas.getNumLayers(); i++) {
                Layer currentLayer = canvas.getLayer(i);
                boolean visible = (currentLayer.getID() == selectedLayerId);
                if (currentLayer.getVisible() != visible) {
                    currentLayer.toggleVisibility();
                }
            }
        }
        repaintCanvas();
    }

    public LayerPanel getLayerPanel(int layerNum){return layers[layerNum];}

    public void repaintCanvas(){
        parent.repaint();
    }
}
