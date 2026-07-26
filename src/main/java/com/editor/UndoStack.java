package com.editor;

import java.util.ArrayDeque;
import java.util.NoSuchElementException;

public class UndoStack {
    private ArrayDeque<CanvasAction> undoStack = new ArrayDeque<>();
    private ArrayDeque<CanvasAction> redoStack = new ArrayDeque<>();

    public UndoStack(){}

    public void push(CanvasAction a){
        //add action to undo
        undoStack.push(a);
        //reset redos
        redoStack.clear();
    }

    public void undo(){
        try {
            CanvasAction a = undoStack.pop();
            CanvasAction redo = a.doAction();
            if (redo != null) {
                redoStack.push(redo);
            }
        } catch (NoSuchElementException e) {
            //do nothing if no items in stack
            return;
        }
    }

    public void redo(){
        try {
            CanvasAction a = redoStack.pop();
            CanvasAction undo = a.doAction();
            if (undo != null) {
                undoStack.push(undo);
            }
        } catch (NoSuchElementException e) {
            //do nothing if no items in stack
            return;
        }
    }
}
