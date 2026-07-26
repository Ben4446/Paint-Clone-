package com.editor.Tools;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayDeque;
import java.util.HashSet;

import com.editor.ActionLayer;
import com.editor.Canvas;
import com.editor.Layer;

public class Fill extends ActionLayer {

    public Fill(Canvas canvas) {
        super(canvas);
        this.paintAboveLayer = false;
    }

    /**
     * Flood fill algorithm
     */
    @Override
    protected void applyTool(int row, int col) {
        Layer curLayer = canvas.getCurrentLayer();
        Color target;
        Color curColor;

        try {
            target = curLayer.getPixelColor(col,row);
        } catch (IllegalArgumentException e) {
            return;
        }

        if (target.equals(currentColor)){return;} //nothing to change

        ArrayDeque<Point> q = new ArrayDeque<>();
        HashSet<Point> vis = new HashSet<>();
        q.add(new Point(col,row));
        while (!q.isEmpty()){
            Point p = q.removeFirst();

            // bounds
            if(p.x < 0 || p.x >= curLayer.getWidth() || p.y < 0 || p.y >= curLayer.getHeight()){
                continue;
            }

            if (!vis.add(p)) {
                continue; // already visited
            }

            try {
                curColor = curLayer.getPixelColor(p.x,p.y);
            } catch (IllegalArgumentException e) {
                continue;
            }

            if (!curColor.equals(target)){
                continue;
            }
            setPixelColor(p.x, p.y, currentColor);

            // neighbours
            q.add(new Point(p.x - 1, p.y));
            q.add(new Point(p.x + 1, p.y));
            q.add(new Point(p.x, p.y - 1));
            q.add(new Point(p.x, p.y + 1));
        }
    }
}
