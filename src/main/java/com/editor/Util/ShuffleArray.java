package com.editor.Util;

import com.editor.Layer;

public class ShuffleArray {
    public static Object[] shuffle(Object[] list, int oldNum, int newNum, int length) {
        if (oldNum >= length || newNum >= length) {
            return list;
        }
        if (oldNum <0 || newNum <0) {
            return list;
        }
        if (oldNum == newNum) {
            return list;
        }
        Object moving = list[oldNum];
        if (oldNum < newNum) {
            for (int l = oldNum; l < newNum; l++) {
                list[l] = list[l + 1];
            }
            list[newNum] = moving;
        } else {
            for (int l = oldNum; l > newNum; l--) {
                list[l] = list[l - 1];
            }
            list[newNum] = moving;
        }
        return list;
    }
}
