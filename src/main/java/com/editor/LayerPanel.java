package com.editor;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

import com.editor.Util.ButtonBuilder;
public class LayerPanel extends JPanel{
    private Layer layer;
    private LayersPanel parent;
    private Color[] colors = {Color.GRAY, Color.LIGHT_GRAY};
    private int selected = 0;
    private JPanel movePanel;
    private final int PREVIEW_SIZE = 32;

    private JLabel preview;
    private BufferedImage previewBg;
    private JTextField label;
    public JToggleButton isolate;

    public LayerPanel(Layer l, LayersPanel p){
        layer = l;
        parent = p;

        setBackground(colors[selected]);
        previewBg= new BufferedImage(PREVIEW_SIZE, PREVIEW_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = previewBg.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, PREVIEW_SIZE, PREVIEW_SIZE);      

        //make buttons for hiding, deleting and shuffling
        ButtonBuilder bb = new ButtonBuilder();
        bb.width(16).height(16);
        ImageIcon icon;

        icon = new ImageIcon("src/icons/LayerPanel/Visible.png");
        bb.tooltip("Toggle Visible").icon(icon).button(new JToggleButton());
        JToggleButton hide = (JToggleButton) bb.build();
        hide.addActionListener(e -> toggleVisible());
        ImageIcon toggleIcon = new ImageIcon("src/icons/LayerPanel/VisibleToggle.png");
        Image image = toggleIcon.getImage(); 
        image = image.getScaledInstance(16,16,java.awt.Image.SCALE_SMOOTH);
        toggleIcon = new ImageIcon(image);
        hide.setSelectedIcon(toggleIcon);
        if (!layer.getVisible()){hide.setSelected(true);}
        bb.button(null);

        icon = new ImageIcon("src/icons/LayerPanel/Cross.png");
        bb.tooltip("Delete").icon(icon);
        JButton delete = (JButton) bb.build();
        delete.addActionListener(e -> delete());

        icon = new ImageIcon("src/icons/LayerPanel/ArrowUp.png");
        bb.tooltip("Move Up").icon(icon);
        JButton moveUp = (JButton) bb.build();
        moveUp.addActionListener(e -> shuffle(1));

        icon = new ImageIcon("src/icons/LayerPanel/ArrowDown.png");
        bb.tooltip("Move Down").icon(icon);
        JButton moveDown = (JButton) bb.build();
        moveDown.addActionListener(e -> shuffle(-1));

        movePanel = new JPanel();
        movePanel.setLayout(new BoxLayout(movePanel, BoxLayout.Y_AXIS));
        movePanel.setBackground(colors[selected]);
        movePanel.add(moveUp);
        movePanel.add(moveDown);

        icon = new ImageIcon("src/icons/LayerPanel/Pointer.png");
        bb.tooltip("Select").icon(icon);
        JButton select = (JButton) bb.build();
        select.addActionListener(e -> select());

        icon = new ImageIcon("src/icons/LayerPanel/Exclamation.png");
        bb.tooltip("Isolate").icon(icon).button(new JToggleButton());
        isolate = (JToggleButton) bb.build();
        toggleIcon = new ImageIcon("src/icons/LayerPanel/ExclamationToggle.png");
        image = toggleIcon.getImage(); 
        image = image.getScaledInstance(16,16,java.awt.Image.SCALE_SMOOTH);
        toggleIcon = new ImageIcon(image);
        isolate.setSelectedIcon(toggleIcon);
        isolate.addActionListener(e -> isolateLayer());

        //argument is length of text box
        //TODO: this needs to be saved to file
        label = new JTextField(7);
        label.setText(getName());
        label.addActionListener(e -> updateName());

        BufferedImage previewImage = new BufferedImage(PREVIEW_SIZE, PREVIEW_SIZE, BufferedImage.TYPE_INT_ARGB);
        g2d = previewImage.createGraphics();
        g2d.drawImage(previewBg,0,0,null);
        g2d.drawImage(layer.getBufferedImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH),0,0,null);
        preview = new JLabel(new ImageIcon(previewImage));

        add(preview);
        add(label);
        add(select);
        add(movePanel);
        add(hide);
        add(delete);
        add(isolate);
    }

    public void updateName(){
        layer.setName(label.getText());
    }

    public void updatePreview(){
        remove(preview);
        BufferedImage previewImage = new BufferedImage(PREVIEW_SIZE, PREVIEW_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = previewImage.createGraphics();
        g2d.drawImage(previewBg,0,0,null);
        g2d.drawImage(layer.getBufferedImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH),0,0,null);
        preview = new JLabel(new ImageIcon(previewImage));
        add(preview,0);
    }

    public void toggleSelected(){
        if (selected==0){selected=1;}
        else {selected=0;}
        setBackground(colors[selected]);
        movePanel.setBackground(colors[selected]);
    }

    public void setSelected(boolean s){
        if (s){setBackground(colors[1]); movePanel.setBackground(colors[1]); setBorder(BorderFactory.createLineBorder(Color.RED)); return;}
        setBackground(colors[0]);
        movePanel.setBackground(colors[0]);
        setBorder(null);
    }

    private void toggleVisible(){
        //toggle layer's visibility
        layer.toggleVisibility();
        //show that somehow
        parent.repaintCanvas();
    }

    private void delete(){
        parent.delete(this);
    }

    private void shuffle(int x){
        parent.shuffle(this, x);
    }

    private void select(){
        parent.select(this);
    }

    private void isolateLayer(){
        parent.isolateLayer(this);
    }

    public Layer getLayer(){return layer;}
    public String getName(){return layer.getName();}
}
