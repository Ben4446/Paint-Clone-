package com.editor.Util;

import java.awt.Color;
import java.io.IOException;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;

public class ColorUtil {
    
    /**
     * returns a new color object with a lower alpha value
     * @param c
     * @param reduction the recution in alpha, 0-255
     * @return
     */
    public static Color reduceAlpha(Color c, int reduction){
        if (c==null){return null;}
        int[] curCol = new int[4];
        curCol[0] = c.getRed();
        curCol[1] = c.getGreen();
        curCol[2] = c.getBlue();
        curCol[3] = c.getAlpha();
        curCol[3] = Math.max(0,curCol[3]-reduction);
        return new Color(curCol[0],curCol[1],curCol[2],curCol[3]);
    }

    /**
     * returns a new color object with adjusted values
     * @param c colour to adjust
     * @param r red change
     * @param g green change
     * @param b blue change
     * @param a alpha change
     * @return
     */
    public static Color tint(Color c, int r, int g, int b, int a){
        if (c==null){return null;}
        int[] curCol = new int[4];
        curCol[0] = Math.min(255,Math.max(0,c.getRed()+r));
        curCol[1] = Math.min(255,Math.max(0,c.getGreen()+g));
        curCol[2] = Math.min(255,Math.max(0,c.getBlue()+b));
        curCol[3] = Math.min(255,Math.max(0,c.getAlpha()+a));
        return new Color(curCol[0],curCol[1],curCol[2],curCol[3]);
    }

    /**
     * returns a new color object with adjusted values
     * @param c colour to adjust
     * @param r red change
     * @param g green change
     * @param b blue change
     * @param a alpha change
     * @return
     */
    public static Color tint(Color c, int r, int g, int b, int a, boolean mustChange){
        if (!mustChange){return tint(c,r,g,b,a);}
        if (c==null){return null;}


        int[] curCol = new int[4];
        int[] newCol = new int[4];
        curCol[0] = c.getRed();
        curCol[1] = c.getGreen();
        curCol[2] = c.getBlue();
        curCol[3] = c.getAlpha();
        newCol[0] = Math.min(255,Math.max(0,c.getRed()+r));
        newCol[1] = Math.min(255,Math.max(0,c.getGreen()+g));
        newCol[2] = Math.min(255,Math.max(0,c.getBlue()+b));
        //minimum alpha of 50 since given that it must change,
        //we don't want it to be invisible
        newCol[3] = Math.min(255,Math.max(50,c.getAlpha()+a));
        
        //do the opposite changes if the current ones don't make a change
        //ie. if c is all white, then reducing all colours won't make a difference
        //so add all colours instead
        if (curCol[0]==newCol[0] && curCol[1]==newCol[1] && curCol[2]==newCol[2]){
            newCol[0] = Math.min(255,Math.max(0,c.getRed()-r));
            newCol[1] = Math.min(255,Math.max(0,c.getGreen()-g));
            newCol[2] = Math.min(255,Math.max(0,c.getBlue()-b));
        }

        return new Color(newCol[0],newCol[1],newCol[2],newCol[3]);
    }

    public static class ColorJsonSerializer extends JsonSerializer<Color> {
        @Override
        public void serialize(Color value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
            if (value == null) {
                gen.writeNull();
                return;
            }
            gen.writeNumber(value.getRGB());
        }
    }

    public static class ColorJsonDeserializer extends JsonDeserializer<Color> {
        @Override
        public Color deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            int ci = p.getValueAsInt();
            Color c = new Color(ci,true);
            // System.out.print(c); //this is definitely a Color object, not null
            return c;
        }
    }

    public static SimpleModule getColorJsonSerialisers(){
        SimpleModule awtModule = new SimpleModule("AWT Module");
        awtModule.addSerializer(Color.class, new ColorJsonSerializer());
        awtModule.addDeserializer(Color.class, new ColorJsonDeserializer());
        return awtModule;
    }
}
