package com.editor.Tools;

import com.editor.ActionLayer;
import com.editor.Canvas;

public class Shape extends ActionLayer {

    public enum ShapeType {
        RECTANGLE, CIRCLE, TRIANGLE
    }

    private ShapeType shapeType = ShapeType.RECTANGLE;

    public Shape(Canvas canvas) {
        super(canvas);
    }

    @Override
    public void passExtraArg(String arg) {
        switch (arg.toLowerCase()) {
            case "rectangle":
                shapeType = ShapeType.RECTANGLE;
                break;
            case "circle":
                shapeType = ShapeType.CIRCLE;
                break;
            case "triangle":
                shapeType = ShapeType.TRIANGLE;
                break;
        }
    }

    @Override
    protected void applyTool(int row, int col) {
        clear();

        switch (shapeType) {
            case RECTANGLE:
                drawRect(startRow, startCol, row, col);
                break;
            case CIRCLE:
                drawCircle(startRow, startCol, row, col);
                break;
            case TRIANGLE:
                drawTriangle(startRow, startCol, row, col);
                break;
        }
    }

    public void drawRect(int startRow, int startCol, int row, int col) {
        int top = Math.min(startRow, row);
        int bottom = Math.max(startRow, row);
        int left = Math.min(startCol, col);
        int right = Math.max(startCol, col);

        drawLine(left, top, right, top, false);
        drawLine(left, top, left, bottom, false);
        drawLine(left, bottom, right, bottom, false);
        drawLine(right, top, right, bottom, false);
    }

    public void drawTriangle(int startRow, int startCol, int row, int col){
        int top = Math.min(startRow, row);
        int bottom = Math.max(startRow, row);
        int left = Math.min(startCol, col);
        int right = Math.max(startCol, col);
        int xMid = (left+right)/2;

        if (startRow==bottom){
            drawLine(left, bottom, xMid, top, false);
            drawLine(xMid, top, right, bottom, false);
            drawLine(left, bottom, right, bottom, false);
        } else {
            drawLine(left, top, xMid, bottom, false);
            drawLine(xMid, bottom, right, top, false);
            drawLine(left, top, right, top, false);
        }
    }

    //weird kind of ellipse
    //not sure it entirely works as intended?
    //but maybe ellipses are just weird
    public void drawCircleOld(int startRow, int startCol, int row, int col) {
        double centerX = (startCol + col) / 2;
        double centerY = (startRow + row) / 2;
        double radiusX = Math.abs(startCol - col) / 2;
        double radiusY = Math.abs(startRow - row) / 2;

        double steps = Math.max(Math.PI * Math.sqrt((radiusX * radiusX + radiusY * radiusY) / 2), 20);
        steps = Math.max(steps, 20);

        double angleStep = 2 * Math.PI / steps;
        int prevX = (int)Math.round(centerX + radiusX);
        int prevY = (int)Math.round(centerY);

        for (double angle=angleStep; angle<=2*Math.PI+angleStep; angle+=angleStep) {
            int curX = (int)Math.round(centerX+radiusX*Math.cos(angle));
            int curY = (int)Math.round(centerY+radiusY*Math.sin(angle));
            drawLine(prevX, prevY, curX, curY, false);
            prevX = curX;
            prevY = curY;
        }
    }

    public void drawCircle(int startRow, int startCol, int row, int col){
        int radius = Math.max(Math.abs(startRow-row),Math.abs(startCol-col));
        int prevX = startCol+radius;
        int prevY = startRow;

        double angleStep = 2 * Math.PI / 100;
        for (double angle=angleStep; angle<=2*Math.PI+angleStep; angle+=angleStep) {
            int curX = (int)Math.round(startCol+radius*Math.cos(angle));
            int curY = (int)Math.round(startRow+radius*Math.sin(angle));
            drawLine(prevX, prevY, curX, curY, false);
            prevX = curX;
            prevY = curY;
        }
    }
}
    