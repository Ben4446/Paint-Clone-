package com.editor.Util;

import javax.swing.*;

import java.awt.*;

public class ButtonBuilder {
    private AbstractButton button;
    private String label;
    private String tooltip;
    private int width =64;
    private int height =64;
    private Color colour;
    private ImageIcon icon;
    private AbstractAction action;

    private AbstractButton b;

    public ButtonBuilder(){}

    public AbstractButton build(){
        if (button!=null){b = button;} else {b = new JButton();}
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setPreferredSize(new Dimension(width, height));
        b.setMaximumSize(new Dimension(width, height));
        if (colour!=null){b.setBackground(colour);}
        if (label != null){b.setText(label);}
        if (tooltip != null){b.setToolTipText(tooltip);}
        if (action!=null){b.setAction(action);}
        if (icon != null){
            Image image = icon.getImage(); 
            image = image.getScaledInstance(width,height,java.awt.Image.SCALE_SMOOTH);
            icon = new ImageIcon(image);
            b.setIcon(icon);
        }
        return b;
    }

    public ButtonBuilder label(String l){label=l;return this;}
    public ButtonBuilder tooltip(String t){tooltip=t;return this;}
    public ButtonBuilder width(int w){width=w;return this;}
    public ButtonBuilder height(int h){height=h;return this;}
    public ButtonBuilder colour(Color c){colour=c;return this;}
    public ButtonBuilder icon(ImageIcon i){icon=i;return this;}
    public ButtonBuilder action(AbstractAction a){action=a;return this;}
    public ButtonBuilder button(AbstractButton b){button=b;return this;}
}
