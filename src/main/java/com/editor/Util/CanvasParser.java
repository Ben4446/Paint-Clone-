package com.editor.Util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;

import java.io.File;

import com.editor.Canvas;
import com.editor.Layer;

public class CanvasParser {
    ObjectMapper mapper;

    public CanvasParser(){
        mapper = new ObjectMapper();
        mapper.setAnnotationIntrospector(new IgnoreInheritedIntrospector());
        mapper.registerModule(ColorUtil.getColorJsonSerialisers());
    }

    public String write(Canvas canvas){
        try{
            return mapper.writeValueAsString(canvas);
        } catch (Exception e){System.out.println("Error writing to file");e.printStackTrace();return null;}
    }

    public void write(Canvas canvas, File file){
        try{
            mapper.writeValue(file, canvas);
        } catch (Exception e){System.out.println("Error writing to file");e.printStackTrace();}
    }

    public Canvas read(File file){
        try {
            Canvas c = mapper.readValue(file,Canvas.class);
            return c;
        } catch (Exception e){System.out.println("Error reading file to canvas");e.printStackTrace();return null;}
    }
}

class IgnoreInheritedIntrospector extends JacksonAnnotationIntrospector {
    @Override
    public boolean hasIgnoreMarker(final AnnotatedMember m) {
        return !(m.getDeclaringClass() == Canvas.class || m.getDeclaringClass() == Layer.class) || super.hasIgnoreMarker(m);
    }
 }

//* = nice thing to do at a later date

//what needs to be changed when loading a file:
//canvas
//layersPanel
//*could also save palette?

//what needs to be saved to do that:
//canvas
//*palette
//(canvas -> layersPanel) so don't save layersPanel directly