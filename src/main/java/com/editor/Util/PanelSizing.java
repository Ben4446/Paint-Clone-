package com.editor.Util;

import java.awt.Dimension;
import javax.swing.JPanel;

public class PanelSizing {
    public static void setSizeExact(JPanel p, Dimension d){
        p.setPreferredSize(d);
        p.setMaximumSize(d);
        p.setMinimumSize(d);
    }
}
