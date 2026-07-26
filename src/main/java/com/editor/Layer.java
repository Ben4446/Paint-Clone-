package com.editor;

import java.awt.image.BufferedImage;
import java.awt.*;
import java.util.Arrays;
import java.util.Objects;
import java.util.Random;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Layer {
    public static final Color DEFAULT_TRANSPARENT = new Color(0, 0, 0, 0);
    public static final Color DEFAULT_BACKGROUND = Color.WHITE;
    private static final Random ID_GENERATOR = new Random();

    @JsonProperty
    protected boolean visible;

    @JsonProperty
    protected int width;

    @JsonProperty
    protected int height;

    @JsonProperty
    protected Color defaultColor;

    @JsonProperty
    protected int id;

    @JsonProperty
    protected String name;

    @JsonIgnore
    protected transient BufferedImage image;

    /**
     * Initialises with visible true. Pixel grid is width x height. default Color is transparent
     * @param _width
     * @param _height
     */
    public Layer(int _width, int _height, String _name){
        this(_width, _height, DEFAULT_TRANSPARENT, ID_GENERATOR.nextInt(64000), _name, true);
    }

    /**
     * Initialises with visible true. Pixel grid is width x height. default Color is the given one
     * @param _width
     * @param _height
     * @param defaultColor the colour every pixel in the layer should default to. A common choice is transparent.
     */
    public Layer(int _width, int _height, String _name, Color defaultColor) {
        this(_width, _height, defaultColor, ID_GENERATOR.nextInt(64000), _name, true);
    }

    /**
     * Main constructor used for object creation and json deserialisation
     * @param width the width of the layer
     * @param height the height of the layer
     * @param defaultColor the default Color of the layer, if null, {@link #DEFAULT_TRANSPARENT}
     * @param id the id of the layer
     * @param visible the visibility of the layer
     */
    @JsonCreator
    public Layer(@JsonProperty("width") int width,
                 @JsonProperty("height") int height,
                 @JsonProperty("defaultColor") Color defaultColor,
                 @JsonProperty("id") int id,
                 @JsonProperty("name") String name,
                 @JsonProperty("visible") boolean visible){
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Width and height must be positive");
        }

        this.width = width;
        this.height = height;
        this.defaultColor = Objects.requireNonNullElse(defaultColor, DEFAULT_TRANSPARENT);
        this.id = id;
        this.name = name;
        this.visible = visible;
        createOrResetImage(this.defaultColor);
    }

    /**
     * Copy constructor for layer, creates a deep copy of img data
     * @param original The layer to copy, cannot be null
     * @throws NullPointerException if original is null
     */
    public Layer(Layer original) {
        Objects.requireNonNull(original, "Original layer cannot be null");
        this.visible = original.visible;
        this.width = original.width;
        this.height = original.height;
        this.defaultColor = original.defaultColor;
        this.id = original.id;

        // deep copy
        if (original.image != null) {
            image = new BufferedImage(original.image.getWidth(), original.image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = image.createGraphics();
            try {
                g2d.drawImage(original.image, 0, 0, null);
            } finally {
                g2d.dispose();
            }
        }
    }

    /**
     * Creates/Replaces the internal BufferedImage with the specified bg Color
     * @param bgColor Background color to fill the image with, null is treated as {@link #DEFAULT_BACKGROUND}
     */
    private void createOrResetImage(Color bgColor) {
        image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        Color applyCol = Objects.requireNonNullElse(bgColor, DEFAULT_BACKGROUND);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC, 1.0f));
        g2d.setColor(applyCol);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();
    }

    /**
     * Reset the layer's dimensions and fill with {@link #defaultColor}
     * Also resets visibility to true
     * @param newWidth Must be positive
     * @param newHeight Must be positive
     * @throws IllegalArgumentException if newWidth or newHeight are non-positive
     */
    public void reset(int newWidth, int newHeight){
        reset(newWidth, newHeight, defaultColor);
    }

    /**
     * Reset the layer's dimensions and fill with {@link #defaultColor}
     * Also resets visibility to true
     * @param newWidth Must be positive
     * @param newHeight Must be positive
     * @param fillColor Color to fill layer with, null is treated as {@link #DEFAULT_TRANSPARENT}
     * @throws IllegalArgumentException if newWidth or newHeight are non-positive
     */
    public void reset(int newWidth, int newHeight, Color fillColor) {
        if (newWidth <= 0 || newHeight <= 0) {
            throw new IllegalArgumentException("Width and height must be positive");
        }
        visible = true;
        width = newWidth;
        height = newHeight;
        defaultColor = Objects.requireNonNullElse(fillColor, DEFAULT_TRANSPARENT);
        createOrResetImage(defaultColor);
    }

    /**
     * Clears the layer
     */
    public void clear() {
        Graphics2D g2d = image.createGraphics();
        try {
            g2d.setComposite(AlphaComposite.Clear);
            g2d.fillRect(0, 0, width, height);
        } finally {
            g2d.dispose();
        }
    }

    /**
     * Resize layer, preserving old image data
     * @param newW
     * @param newH
     */
    private void resizeImage(int newWidth, int newHeight) {
        newWidth = Math.max(newWidth, 1);
        newHeight = Math.max(newHeight, 1);

        if(newWidth == width && newHeight == height) {
            return; // No resize needed
        }

        BufferedImage oldImage = image;
        int oldW = width;
        int oldH = height;

        width = newWidth;
        height = newHeight;

        createOrResetImage(defaultColor);

        if(oldImage != null) {
            Graphics2D g2d = image.createGraphics();
            try {
                int copyW = Math.min(oldW, newWidth);
                int copyH = Math.min(oldH, newHeight);
                if (copyW > 0 && copyH > 0) {
                    g2d.drawImage(oldImage, 0, 0, copyW, copyH, 0, 0, copyW, copyH, null);
                }
            } finally {
                g2d.dispose();
            }
        }
    }

    @JsonProperty("id")
    public int getID(){return id;}
    @JsonProperty("id")
    public void setID(int i){id = i;}

    public String getName(){return name;}
    public void setName(String n){name=n;}

    public boolean getVisible(){return visible;}
    public void setVisible(boolean vis){
        visible = vis;
    }
    public boolean toggleVisibility(){
        visible = !visible;
        return visible;
    }
    public Color getDefaultColor(){return defaultColor;}
    public int getWidth(){return width;}

    /**
     * Sets the width of the layer
     * @param _width
     * @throws IllegalArgumentException if _width <= 0
     */
    public void setWidth(int _width){
        if (_width <= 0) {
            throw new IllegalArgumentException("Width must be positive");
        }
        if (_width != width) {
            resizeImage(_width, height);
        }
    }
    public int getHeight(){return height;}

    /**
     * Sets the height of the layer
     * @param _height
     * @throws IllegalArgumentException if _height <= 0
     */
    public void setHeight(int _height){
        if (_height <= 0) {
            throw new IllegalArgumentException("Height must be positive");
        }
        if (_height != height) {
            resizeImage(width, _height);
        }
    }

    /**
     * Returns internal BufferedImage
     * Note: Modifying the returned image will directly affect this layer
     * @return BufferedImage of this layer
     */
    @JsonIgnore
    public BufferedImage getBufferedImage() {
        if(image == null || image.getWidth() != width || image.getHeight() != height) {
            createOrResetImage(defaultColor);
        }
        return image;
    }

    /**
     * Creates Grahpics2D for drawing onto this layer's image
     * Dispose of context after use
     * @return A Graphics2D context
     */
    @JsonIgnore
    public Graphics2D createGraphics() {
        return image.createGraphics();
    }

    /**
     * Checks if the given coordinates are within the bounds of the layer
     * @param x
     * @param y
     * @return true if within bounds, false otherwise
     */
    private boolean checkBounds(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }
        return true;
    }

    /**
     * Get the pixel at (x,y) as an ARGB int
     * @param x
     * @param y
     * @return ARGB int of the pixel at (x,y)
     * @throws IllegalArgumentException if the coordinates are out of bounds
     */
    @JsonIgnore
    public int getPixelARGB(int x, int y){
        if(!checkBounds(x, y)) {
            throw new IllegalArgumentException("Coordinates out of bounds");
        }
        return image.getRGB(x,y);
    }

    /**
     * Gets the Color object at (x,y)
     * @param x
     * @param y
     * @return Color
     * @throws IllegalArgumentException if the coordinates are out of bounds
     */
    @JsonIgnore
    public Color getPixelColor(int x, int y) {
        if (!checkBounds(x, y)) {
            throw new IllegalArgumentException("Coordinates out of bounds");
        }
        return new Color(image.getRGB(x, y), true);
    }


    /**
     * Set the pixel at (x,y) to the given ARGB int
     * @param x
     * @param y
     * @param argb
     * @return success boolean. [false] if failed (coords out of bounds). [true] otherwise
     */
    public boolean setPixelARGB(int x, int y, int argb){
        if(!checkBounds(x, y)) {
            return false;
        }
        image.setRGB(x, y, argb);
        return true;
    }

    /**
     * Set the pixel at (x,y) to the given Color
     * @param x
     * @param y
     * @param color
     * @return success boolean. [false] if failed (coords out of bounds). [true] otherwise
     */
    public boolean setPixelColor(int x, int y, Color color) {
        if (color == null) {
            return false;
        }
        return setPixelARGB(x, y, color.getRGB());
    }

    /**
     * Overwrites pixels in this layer with non-transparent pixels from the replace layer
     * Both layers must be the same size
     * @param replace the layer of changes to be made to this layer
     * @param ignoreRGB the rgba value of the color in the replace layer to not be transferred
     *  any number outside of 0-2^32 will result in all pixels being transferred
     * @return undo layer containing replaced pixels, or null if no changes were made
     * @throws IllegalArgumentException if the layers are not the same size
     * @throws NullPointerException if the replace layer is null
     */
    public Layer overwrite(Layer replace, int ignoreRGB){
        Objects.requireNonNull(replace, "Replace layer cannot be null");
        if (replace.getWidth() != width || replace.getHeight() != height) {
            throw new IllegalArgumentException("Size mismatch");
        }
        //save old layer for undo
        Layer undoLayer = new Layer(this);

        boolean changed=false;
        for (int x=0;x<width;x++){
            for (int y=0;y<height;y++){
                int pixel = replace.getPixelARGB(x, y);
                if (pixel==ignoreRGB){continue;}
                else {image.setRGB(x, y, pixel);changed=true;}
            }
        }
        if (!changed) {
            return null; // No changes made, return null
        }
        return undoLayer;
    }

    /**
     * Overwrite but returns a new BufferedImage instead of
     * changing this object and returning an undo.
     * Useful for displaying impermanent changes
     * @param replace
     * @param ignoreRGB
     * @return
     */
    public BufferedImage makeOverwrittenImage(Layer replace, int ignoreRGB){
        Objects.requireNonNull(replace, "Replace layer cannot be null");
        if (replace.getWidth() != width || replace.getHeight() != height) {
            throw new IllegalArgumentException("Size mismatch");
        }

        BufferedImage bim = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = bim.createGraphics();
        g2d.drawImage(image,0,0,null);

        for (int x=0;x<width;x++){
            for (int y=0;y<height;y++){
                int pixel = replace.image.getRGB(x, y);
                if (pixel==ignoreRGB){continue;}
                else {bim.setRGB(x, y, pixel);}
            }
        }
        return bim;
    }


    /**
     * Get image data as ARGB int array
     * Used by jackson for serialisation
     * @return int[] of ARGB values or null
     * @throws IllegalStateException if the image dimensions do not match the layer dimensions
     * @throws NullPointerException if the image is null
     */
    @JsonProperty("pixelsARGB")
    public int[] getPixelArrayARGB() {
        Objects.requireNonNull(image, "Image is null");

        // this should never happen, but just in case
        if (image.getWidth() != width || image.getHeight() != height) {
            throw new IllegalStateException("Image dimensions do not match layer dimensions");
        }
        return image.getRGB(0, 0, width, height, null, 0, width);
    }

    /**
     * Sets the entire image data from an array of ARGB ints
     * Used by jackson for deserialisation
     * @param pixelsARGB
     * @throws IllegalStateException if the layer height or width is non-positive
     * @throws IllegalArgumentException if the array length does not match the layer dimensions
     * @throws NullPointerException if the array is null
     */
    @JsonProperty("pixelsARGB")
    public void setPixelARGB(int[] pixelsARGB) {
        if(width <= 0 || height <= 0) {
            throw new IllegalStateException("Cannot set pixels for Layer ID " + id + " with no dimensions");
        }
        Objects.requireNonNull(pixelsARGB, "Pixel array cannot be null");

        if (pixelsARGB.length != width * height) {
            throw new IllegalArgumentException("Pixel array length does not match layer dimensions");
        }
        image.setRGB(0, 0, width, height, pixelsARGB, 0, width);
    }
}
