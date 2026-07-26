package com.editor;

import java.awt.*;
import com.editor.Tools.*;
import com.editor.Util.*;
import javax.swing.*;

import java.util.Arrays;
import java.util.Dictionary;
import java.util.Enumeration;
import java.util.Hashtable;

import java.io.IOException;
import java.io.File;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import static java.awt.event.InputEvent.CTRL_DOWN_MASK;
import static java.awt.event.InputEvent.SHIFT_DOWN_MASK;

import javax.swing.border.TitledBorder;
import javax.imageio.ImageIO;
import com.editor.Tools.Shape;

import de.lars.colorpicker.ColorPicker;
import de.lars.colorpicker.listener.ColorListener;
public class Window extends JFrame {
    private static final int MANAGEMENT_BUTTON_WIDTH = 64;
    private static final int MANAGEMENT_BUTTON_HEIGHT = 64;
    private static final int TOOL_BUTTON_WIDTH = 64;
    private static final int TOOL_BUTTON_HEIGHT = 64;
    private static final int BUTTON_SPACING = 10;
    private static final int LEFT_PANEL_WIDTH = 300;
    private static final int COLOUR_PANEL_HEIGHT = 400;
    private static final String[] MANAGEMENT_BUTTON_LABELS = { "New Project", "Open", "Resize", "Save", "Export", "Import"};
    private static final String[] toolNames = { "Pencil", "Brush", "Eraser", "Fill", "Straight Line", "Selection",
            "Shape" };
    private static final int numTools = 7;
    private static final int CANVAS_WIDTH = 100;
    private static final int CANVAS_HEIGHT = 100;

    private Canvas canvas;
    private Dictionary<String, ActionLayer> tools = new Hashtable<>();
    private Dictionary<String, KeyStroke> hotkeys = new Hashtable<>();
    private JToggleButton[] toolButtons;
    private JSpinner brushSizeSpinner;
    private JToggleButton shapeRect;
    private JToggleButton shapeCirc;
    private JToggleButton shapeTri;
    private JToggleButton selectCopy;
    private JToggleButton selectMove;
    private ColorPicker cpick;
    private JSpinner alphaSpinner;

    private JPanel toolsPanel;
    private JPanel managementButtonsPanel;
    private JPanel toolOptionsPanel;
    private JPanel brushCards;
    private JPanel shapeAndSelectCards;
    private JPanel colourPanel;
    private JPanel center;
    private JToolBar tb;
    private LayersPanel layersPanel;

    private InputMap inpMap;
    private ActionMap actMap;

    private CanvasParser canvasParser = new CanvasParser();

    public Window(int width, int height){
        setSize(width,height);
        windowInit();
    }

    public Window(){
        Rectangle screenSize = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = (int)screenSize.getWidth();
        int height = (int)screenSize.getHeight();
        setSize(width,height);
        windowInit();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    /**
     * The main window of the application.
     * Functions as the controller of the project.
     * 
     * @param width  initial width of this window
     * @param height initial height of this window
     */
    public void windowInit() {
        setTitle("Layered");
        setLocationRelativeTo(null);
        setResizable(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ImageIcon appIcon = new ImageIcon("src/icons/AppIcon/Layered.png"); 
        setIconImage(appIcon.getImage());


        initHotkeys();

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.GRAY);
        inpMap = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        actMap = panel.getActionMap();
        setContentPane(panel);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // Remove focus from spinners when clicking away
                // so that hotkeys will work again
                requestFocus();
            }
        });

        // Initialize canvas
        canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        canvas.setWindow(this);

        // panel for the right side of the screen (BorderLayout.EAST)
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBackground(Color.GRAY);
        right.add(Box.createVerticalGlue());
        // add tool buttons and extra tool options to this panel
        initTools();
        right.add(toolsPanel);
        right.add(toolOptionsPanel);
        // add management buttons to this panel (new,save,open,export,resize)
        initManagementButtons();
        right.add(managementButtonsPanel);

        // panel for the left side of the screen (BorderLayout.WEST)
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(Color.GRAY);
        left.add(Box.createVerticalGlue());
        //left.add(makeEmptyPanel(new Dimension(10,250))); //temp space filler
        layersPanel = new LayersPanel(this, canvas);
        JScrollPane layersScrollPanel = new JScrollPane(layersPanel);
        layersScrollPanel.setPreferredSize(new Dimension(LEFT_PANEL_WIDTH, getHeight()-COLOUR_PANEL_HEIGHT));
        layersScrollPanel.setMinimumSize(new Dimension(LEFT_PANEL_WIDTH, getHeight()-COLOUR_PANEL_HEIGHT));
        layersScrollPanel.setMaximumSize(new Dimension(LEFT_PANEL_WIDTH, getHeight()-COLOUR_PANEL_HEIGHT));
        layersScrollPanel.setViewportBorder(null);
        layersScrollPanel.setBorder(BorderFactory.createEmptyBorder());
        layersScrollPanel.getVerticalScrollBar().setUnitIncrement(16);
        left.add(layersScrollPanel);
        initColours();
        left.add(colourPanel);

        //panel for north of screen, toolbar
        //zoom and undo buttons
        initToolBar();
        JPanel top = new JPanel(new FlowLayout());
        top.setBackground(Color.GRAY);
        top.add(tb);

        center = new JPanel(new BorderLayout());
        center.add(top,BorderLayout.NORTH);
        center.add(canvas,BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);
        panel.add(left, BorderLayout.WEST);
        panel.add(right, BorderLayout.EAST);
        setVisible(true);
        revalidate();
        canvas.calcBestScale(); // can't do this calc until the window is shown since that is when panel size is
                                // calculated
    }

    private void initHotkeys(){
        hotkeys.put("Pencil", KeyStroke.getKeyStroke('1'));
        hotkeys.put("Brush", KeyStroke.getKeyStroke('2'));
        hotkeys.put("Eraser", KeyStroke.getKeyStroke('3'));
        hotkeys.put("Fill", KeyStroke.getKeyStroke('4'));
        hotkeys.put("Straight Line", KeyStroke.getKeyStroke('5'));
        hotkeys.put("Selection", KeyStroke.getKeyStroke('6'));
        hotkeys.put("Shape", KeyStroke.getKeyStroke('7'));

        hotkeys.put("zoomIn", KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, CTRL_DOWN_MASK));
        hotkeys.put("zoomOut", KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, CTRL_DOWN_MASK));
        hotkeys.put("resetZoom", KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, CTRL_DOWN_MASK|SHIFT_DOWN_MASK));
        hotkeys.put("resetZoom2", KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, CTRL_DOWN_MASK|SHIFT_DOWN_MASK));

        hotkeys.put("undo", KeyStroke.getKeyStroke(KeyEvent.VK_Z, CTRL_DOWN_MASK));
        hotkeys.put("redo", KeyStroke.getKeyStroke(KeyEvent.VK_Y, CTRL_DOWN_MASK));
    }

    private void initToolBar(){ 
        int buttonSize = 32;

        tb = new JToolBar();
        tb.setFloatable(false);
        tb.setBackground(Color.GRAY);
        tb.setOpaque(true);
        tb.setBorderPainted(false);

        ButtonBuilder bb = new ButtonBuilder();
        bb.width(buttonSize).height(buttonSize);

        //zoom in
        AbstractAction zoomIn = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                canvas.multiplyScale(1.5);
            }
        };
        inpMap.put(hotkeys.get("zoomIn"), "zoomIn");
        actMap.put("zoomIn", zoomIn);

        ImageIcon icon = new ImageIcon("src/icons/Toolbar/Zoom +.png");
        JButton b = (JButton) tb.add(bb.action(zoomIn).icon(icon).build());
        //adding to tb removes tooltip to assign it afterwards:
        b.setToolTipText("Zoom In");

        //zoom out
        AbstractAction zoomOut = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                canvas.multiplyScale(0.67);
            }
        };
        inpMap.put(hotkeys.get("zoomOut"), "zoomOut");
        actMap.put("zoomOut", zoomOut);

        icon = new ImageIcon("src/icons/Toolbar/Zoom -.png");
        b = (JButton) tb.add(bb.action(zoomOut).icon(icon).build());
        b.setToolTipText("Zoom Out");


        AbstractAction resetZoom = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                canvas.calcBestScale();
            }
        };
        inpMap.put(hotkeys.get("resetZoom"), "resetZoom");
        inpMap.put(hotkeys.get("resetZoom2"), "resetZoom");
        actMap.put("resetZoom", resetZoom);

        icon = new ImageIcon("src/icons/Toolbar/Zoom.png");
        b = (JButton) tb.add(bb.action(resetZoom).icon(icon).build());
        b.setToolTipText("Reset Zoom");

        AbstractAction undo = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                canvas.undo();
            }
        };
        inpMap.put(hotkeys.get("undo"), "undo");
        actMap.put("undo", undo);

        icon = new ImageIcon("src/icons/Toolbar/Undo.png");
        b = (JButton) tb.add(bb.action(undo).icon(icon).build());
        b.setToolTipText("Undo");

        AbstractAction redo = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                canvas.redo();
            }
        };
        inpMap.put(hotkeys.get("redo"), "redo");
        actMap.put("redo", redo);

        icon = new ImageIcon("src/icons/Toolbar/Redo.png");
        b = (JButton) tb.add(bb.action(redo).icon(icon).build());
        b.setToolTipText("Redo");
    }

    private void initColours() {
        colourPanel = new JPanel();
        colourPanel.setLayout(new BoxLayout(colourPanel, BoxLayout.Y_AXIS));
        colourPanel.setBackground(Color.GRAY);
        colourPanel.setMaximumSize(new Dimension(LEFT_PANEL_WIDTH, COLOUR_PANEL_HEIGHT));
        colourPanel.setPreferredSize(new Dimension(LEFT_PANEL_WIDTH, COLOUR_PANEL_HEIGHT));

        TitledBorder border = new TitledBorder("Draw colour");
        border.setTitleJustification(TitledBorder.CENTER);
        colourPanel.setBorder(border);

        cpick = new ColorPicker(canvas.getDrawColor());
        cpick.getColorPalettePanel().addColor(canvas.getDrawColor());
        alphaSpinner = new JSpinner(new SpinnerNumberModel(canvas.getDrawColor().getAlpha(), 0, 255, 1));
        alphaSpinner.setMaximumSize(new Dimension(50, 50));
        //when spinner is changed, also update colour
        //using the current colour but with this alpha
        alphaSpinner.addChangeListener(e -> updateDrawColor(canvas.getDrawColor()));
        JPanel alphaPanel = new JPanel();
        alphaPanel.setBackground(Color.WHITE);
        alphaPanel.setMaximumSize(new Dimension(LEFT_PANEL_WIDTH, 50));
        JLabel alphaLabel = new JLabel("A");
        alphaPanel.add(alphaLabel);
        alphaPanel.add(alphaSpinner);
        cpick.add(alphaPanel);
        colourPanel.add(cpick);
        // add change listener
        cpick.addColorListener(new ColorListener() {
        @Override
            public void onColorChanged(Color color) {
                // updates from when a colour is used to draw on the canvas
                updateDrawColor(color);
            }
        });
    }

    // adds the specified colour to the colour palette
    // method is called in canvas when a user draws with a colour on the canvas
     
    public void addColorToPalette(Color color) {
        if (cpick != null && color != null) {
            if (!Arrays.asList(cpick.getColorPalettePanel().getPaletteColors()).contains(color)) {
                cpick.getColorPalettePanel().addColor(color);
            }
        }
    }
    
    /**
     * assumes c has no transparency value when it possibly should
     * and corrects this
     * since ColorPicker doesn't handle transparency
     * @param c
     */
    public void updateDrawColor(Color c){
        if (c == null) {
            return;
        }
        int alpha = (int) alphaSpinner.getValue();
        Color newColor = new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
        canvas.setDrawColor(newColor);
    }



    /**
     * Creates the management buttons and adds them to the window.
     */
    private void initManagementButtons() {
        managementButtonsPanel = new JPanel();
        // this is a vertical layout
        managementButtonsPanel.setBackground(Color.GRAY);

        JPanel leftp = new JPanel();
        JPanel rightp = new JPanel();
        leftp.setLayout(new BoxLayout(leftp, BoxLayout.Y_AXIS));
        leftp.setBackground(Color.GRAY);
        rightp.setLayout(new BoxLayout(rightp, BoxLayout.Y_AXIS));
        rightp.setBackground(Color.GRAY);
        leftp.add(Box.createVerticalGlue());
        rightp.add(Box.createVerticalGlue());

        ButtonBuilder bb = new ButtonBuilder();
        bb.width(MANAGEMENT_BUTTON_WIDTH).height(MANAGEMENT_BUTTON_HEIGHT);

        int i=0;
        for (String label : MANAGEMENT_BUTTON_LABELS) {
            JButton button = (JButton) bb.icon(new ImageIcon(String.format("src/icons/Management/%s.png", label))).tooltip(label).build();
            button.addActionListener(e -> handleManagementButtonClick(label));
            if (i%2==0){
                leftp.add(button);
                leftp.add(Box.createRigidArea(new Dimension(0, BUTTON_SPACING)));                
            } else {
                rightp.add(button);
                rightp.add(Box.createRigidArea(new Dimension(0, BUTTON_SPACING)));
            }
            i++;
        }
        managementButtonsPanel.add(leftp);
        managementButtonsPanel.add(rightp);
    }

    private void initToolTable(){
        // setup dictionary of tools
        tools = new Hashtable<>();
        tools.put("Pencil", new Pencil(canvas));
        tools.put("Brush", new Brush(canvas));
        tools.put("Eraser", new Eraser(canvas));
        tools.put("Fill", new Fill(canvas));
        tools.put("Selection", new Selection(canvas));
        tools.put("Shape", new Shape(canvas));
        tools.put("Straight Line", new StraightLine(canvas));
    }

    /**
     * Creates the tool buttons and adds them to the window.
     * On click they pass in a new ActionLayer object to the canvas
     */
    private void initTools() {
        initToolTable();

        toolButtons = new JToggleButton[numTools];

        // tools are in two vertical panels, both of which are in the surrounding
        // toolsPanel
        toolsPanel = new JPanel(new FlowLayout());
        JPanel leftp = new JPanel();
        JPanel rightp = new JPanel();

        toolsPanel.setBackground(Color.GRAY);
        leftp.setLayout(new BoxLayout(leftp, BoxLayout.Y_AXIS));
        leftp.setBackground(Color.GRAY);
        rightp.setLayout(new BoxLayout(rightp, BoxLayout.Y_AXIS));
        rightp.setBackground(Color.GRAY);
        leftp.add(Box.createVerticalGlue());
        rightp.add(Box.createVerticalGlue());

        // create buttons for each tool
        // Note: loop through toolNames not dictionary keys because we like the order in
        // toolNames
        // and dictionary order is messed up because hashing
        ButtonBuilder bb = new ButtonBuilder();
        bb.width(TOOL_BUTTON_WIDTH).height(TOOL_BUTTON_HEIGHT);
        for (int i = 0; i < numTools; i++) {
            //make button
            String label = toolNames[i];
            ImageIcon icon = new ImageIcon(String.format("src/icons/Tools/%s.png", label));
            bb.button(new JToggleButton()).tooltip(label).icon(icon);
            JToggleButton button = (JToggleButton) bb.build();
            // save the button in toolButtons attribute
            toolButtons[i] = button;
            //give action
            button.addActionListener(e -> handleToolButtonClick(button, label));
            //add hotkey
            inpMap.put(hotkeys.get(label), label);
            actMap.put(label, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    button.doClick();
                }
            });
            // add to either left or right
            if (i % 2 == 0) {
                rightp.add(button);
                rightp.add(Box.createRigidArea(new Dimension(0, BUTTON_SPACING)));
            } else {
                leftp.add(button);
                leftp.add(Box.createRigidArea(new Dimension(0, BUTTON_SPACING)));
            }
        }
        toolsPanel.add(leftp);
        toolsPanel.add(rightp);

        initToolOptions(); // setup extra tool options panel

        toolButtons[0].doClick(); // start with pencil tool selected
    }

    /**
     * Creates a panel to select extra options for some tools
     * These options are only shown when the relevant tool is selected
     */
    private void initToolOptions() {
        toolOptionsPanel = new JPanel();
        toolOptionsPanel.setLayout(new BoxLayout(toolOptionsPanel, BoxLayout.Y_AXIS));
        toolOptionsPanel.setBackground(Color.GRAY);
        // toolOptionsPanel.setPreferredSize(new Dimension(150,100));

        // Dimension brushCardSize = new Dimension(150,75);

        //many tools use brush so it should not be exclusive with other cards
        brushCards = new JPanel(new CardLayout());
        PanelSizing.setSizeExact(brushCards, new Dimension(150,75));
        //shape and select cards are mutually exclusive so put together
        shapeAndSelectCards = new JPanel(new CardLayout());
        PanelSizing.setSizeExact(shapeAndSelectCards, new Dimension(150,125));


        toolOptionsPanel.add(brushCards);
        toolOptionsPanel.add(shapeAndSelectCards);


        brushCards.add(makeEmptyPanel(),"empty");
        shapeAndSelectCards.add(makeEmptyPanel(),"empty");


        // panel for changing brush size
        JPanel brushCard = new JPanel(new FlowLayout());
        brushCard.setBackground(Color.GRAY);
        TitledBorder brushCardBorder = new TitledBorder("Set brush size:");
        brushCardBorder.setTitleJustification(TitledBorder.CENTER);
        brushCard.setBorder(brushCardBorder);

        brushSizeSpinner = new JSpinner(
                new SpinnerNumberModel(canvas.getDrawThickness(), 1, canvas.getCanvasWidth(), 1));
        brushSizeSpinner.addChangeListener(e -> setBrushSize());
        brushCard.add(brushSizeSpinner);

        brushCards.add(brushCard, "Brush");


        // panel for choosing shape to draw, shown when shape tool is chosen
        JPanel shapeCard = new JPanel(new FlowLayout());
        shapeCard.setBackground(Color.GRAY);
        TitledBorder shapeCardBorder = new TitledBorder("Set Shape:");
        shapeCardBorder.setTitleJustification(TitledBorder.CENTER);
        shapeCard.setBorder(shapeCardBorder);

        shapeRect = new JToggleButton("Rectangle");
        shapeRect.addActionListener(e -> setShape(shapeRect, "Rectangle"));
        shapeCirc = new JToggleButton("Circle");
        shapeCirc.addActionListener(e -> setShape(shapeCirc, "Circle"));
        shapeTri = new JToggleButton("Triangle");
        shapeTri.addActionListener(e -> setShape(shapeTri, "Triangle"));
        shapeCard.add(shapeRect);
        shapeCard.add(shapeCirc);
        shapeCard.add(shapeTri);

        shapeAndSelectCards.add(shapeCard, "Shape");


        //panel for choosing the function of the select tool
        JPanel selectCard = new JPanel(new FlowLayout());
        selectCard.setBackground(Color.GRAY);
        TitledBorder selectCardBorder = new TitledBorder("Set Select Function:");
        selectCardBorder.setTitleJustification(TitledBorder.CENTER);
        selectCard.setBorder(selectCardBorder);

        selectCopy = new JToggleButton("Copy");
        selectCopy.addActionListener(e -> setSelect(selectCopy, "Copy"));
        selectMove = new JToggleButton("Move");
        selectMove.addActionListener(e -> setSelect(selectMove, "Move"));
        JToggleButton selectTransparent = new JToggleButton("Keep Transparent");
        selectTransparent.addActionListener(e -> setSelectTransparent(selectTransparent));
        selectCard.add(selectCopy);
        selectCard.add(selectMove);
        selectCard.add(selectTransparent);

        shapeAndSelectCards.add(selectCard, "Selection");
    }

    /**
     * This should only be used as a temporary space filler
     */
    private static JPanel makeEmptyPanel(Dimension d){
        JPanel empty = new JPanel();
        empty.setBackground(Color.GRAY);
        PanelSizing.setSizeExact(empty,d);
        return empty;
    }
    private static JPanel makeEmptyPanel(){
        JPanel empty = new JPanel(new FlowLayout());
        empty.setBackground(Color.GRAY);
        return empty;
    }

    private void setSelectTransparent(JToggleButton button){
        if (button.isSelected()){canvas.passExtraDrawArg("keepTrans");}
        else {canvas.passExtraDrawArg("binTrans");}
    }

    /**
     * sets which selection buttons are clickable and passes the selected function to the
     * canvas
     * @param button
     * @param s
     */
    private void setSelect(JToggleButton button, String s) {
        canvas.passExtraDrawArg(s);
        // reset all buttons
        selectCopy.setEnabled(true);
        selectCopy.setSelected(false);
        selectMove.setEnabled(true);
        selectMove.setSelected(false);
        // select and disable the clicked button
        button.setEnabled(false);
        button.setSelected(true);
    }

    private void setBrushSize() {
        int newSize = (Integer) brushSizeSpinner.getValue();
        canvas.setDrawThickness(newSize);
    }

    /**
     * sets which shape buttons are clickable and passes the selected shape to the
     * canvas
     * 
     * @param button
     * @param s      the shape clicked on
     */
    private void setShape(JToggleButton button, String s) {
        canvas.passExtraDrawArg(s);
        // reset all buttons
        shapeCirc.setEnabled(true);
        shapeCirc.setSelected(false);
        shapeRect.setEnabled(true);
        shapeRect.setSelected(false);
        shapeTri.setEnabled(true);
        shapeTri.setSelected(false);
        // select and disable the clicked button
        button.setEnabled(false);
        button.setSelected(true);
    }

    /**
     * Creates a button with consistent dimensions and appearance.
     * 
     * @param label the text to display on the button
     * @return a styled JButton instance
     */
    private void styleButton(AbstractButton button, int width, int height) {
        button.setPreferredSize(new Dimension(width, height));
        button.setMaximumSize(new Dimension(width, height));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setBackground(new Color(240, 240, 240));
    }

    /**
     * resets all toolbuttons to not selected and enabled
     */
    private void resetToolButtons() {
        for (int i = 0; i < numTools; i++) {
            toolButtons[i].setEnabled(true);
            toolButtons[i].setSelected(false);
        }
    }

    /**
     * called when a tool button is clicked
     * resets all buttons to enable the right ones
     * shows any extra tool options
     * 
     * @param button
     */
    private void handleToolButtonClick(JToggleButton button, String label) {
        ActionLayer tool = tools.get(label);

        canvas.setTool(tool); // set the tool
        // reset buttons
        resetToolButtons();
        button.setEnabled(false);
        button.setSelected(true);

        // show the correct tool options panels
        CardLayout cl = (CardLayout) (brushCards.getLayout());
        if (!label.equals("Pencil") && !label.equals("Selection") && !label.equals("Fill")) {
            cl.show(brushCards, "Brush");
        } else {
            cl.show(brushCards, "empty");
        }

        cl = (CardLayout) (shapeAndSelectCards.getLayout());
        if (label.equals("Shape")) {
            cl.show(shapeAndSelectCards, label);
            shapeRect.doClick();
        } else if (label.equals("Selection")) {
            cl.show(shapeAndSelectCards, label);
            selectCopy.doClick();
        } else {
            cl.show(shapeAndSelectCards, "empty");
        }
    }

    /**
     * Handles button click events based on the button label.
     * 
     * @param buttonLabel the label of the button that was clicked
     */
    private void handleManagementButtonClick(String buttonLabel) {
        switch (buttonLabel.toLowerCase()) {
            case "new project":
                newCanvas();
                break;
            case "save":
                saveCanvas();
                break;
            case "open":
                openCanvas();
                break;
            case "export":
                exportCanvas();
                break;
            case "import":
                importImage();
                break;
            case "resize":
                openResizeWindow();
                break;
        }
    }

    /**
     * Creates a new blank canvas.
     */
    private void newCanvas() {
        int result = JOptionPane.showConfirmDialog(this, "Create a new project? Unsaved work will be lost.",
                "New Project", JOptionPane.YES_NO_OPTION);
        if (result != JOptionPane.YES_OPTION) {return;}

        center.remove(canvas);
        canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        canvas.setWindow(this);
        center.add(canvas,BorderLayout.CENTER);
        // update each tool to point to the new canvas
        canvas.setDrawThickness((int)brushSizeSpinner.getValue());
        cpick.setSelectedColor(canvas.getDrawColor());
        Enumeration<ActionLayer> toolEnum = tools.elements();
        while (toolEnum.hasMoreElements()) {
            ActionLayer tool = toolEnum.nextElement();
            tool.reset(canvas);
        }

        //click on first tool
        actMap.get(toolNames[0]).actionPerformed(null);

        layersPanel.reset(this,canvas);
        revalidate();
        repaint();
        canvas.calcBestScale();
    }

    /**
     * Saves the current canvas to a png file.
     */
    private void exportCanvas() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Canvas as PNG");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG Images", "(*.png)"));
        fileChooser.setSelectedFile(new File("untitled.png"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".png")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".png");
            }

            if (fileToSave.exists()) {
                int result = JOptionPane.showConfirmDialog(this,
                        "File already exists. Overwrite?", "Confirm Overwrite",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            BufferedImage image = new BufferedImage(canvas.getCanvasWidth(), canvas.getCanvasHeight(),
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = image.createGraphics();
            try {
                for (int i = 0; i < canvas.getNumLayers(); i++) {
                    if (!canvas.getLayerVisible(i)) {
                        continue;
                    }
                    Layer layer = canvas.getLayer(i);
                    if (layer != null) {
                        BufferedImage layerImage = layer.getBufferedImage();
                        if(layerImage != null) {
                            g2d.drawImage(layerImage, 0, 0, null);
                        } else {
                            System.err.println("Warning: Layer " + i + "has null buffered image.");
                        }
                    } else {
                        System.err.println("Warning: Layer " + i + "is null.");
                    }
                }
            } finally {
                g2d.dispose();
            }

            try {
                boolean success = ImageIO.write(image, "png", fileToSave);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Canvas exported to:\n" + fileToSave.getAbsolutePath(),
                            "Export Successful", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error exporting canvas", "Export Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error exporting canvas" + e.getMessage(), "Export Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Opens an existing image file as a new layer in the canvas.
     */
    private void importImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Open Image");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG Images", "png"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                BufferedImage imported = ImageIO.read(file);
                if (imported == null) {
                    JOptionPane.showMessageDialog(this, "Error importing image", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Layer imageLayer = layersPanel.createNew(file.getName());
                if (imageLayer == null) {
                    JOptionPane.showMessageDialog(this, "Error adding layer", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Graphics2D g2d = imageLayer.createGraphics();
                if (g2d == null) {
                    JOptionPane.showMessageDialog(this, "Error creating graphics", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                try {
                    g2d.drawImage(imported, 0, 0, null);
                } finally {
                    g2d.dispose();
                }
                layersPanel.updatePreview(canvas.getLayerNumByID(imageLayer.getID()));
                canvas.repaint();
                JOptionPane.showMessageDialog(this, "Image imported successfully!");
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error importing image" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error importing image" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Exports the current canvas as a custom file.
     */
    private void saveCanvas() {
        //choose where to save
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save canvas");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Canvas files", "canv"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            //give .canv extension
            if (!file.getName().toLowerCase().endsWith(".canv")) {
                file = new File(file.getParent(), file.getName() + ".canv");
            }
            try {
                //write canvas to file
                canvasParser.write(canvas,file);
                JOptionPane.showMessageDialog(this, "Canvas saved successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving canvas", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Take a custom file to restore a canvas
     */
    private void openCanvas(){
        //remove old canvas
        center.remove(canvas);
        //read in new canvas
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Open canvas");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Canvas files", "canv"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                canvas = canvasParser.read(file);
                JOptionPane.showMessageDialog(this, "Canvas opened successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening canvas", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        canvas.setWindow(this);
        canvas.setDrawThickness((int)brushSizeSpinner.getValue());
        cpick.setSelectedColor(canvas.getDrawColor());
        //click on first tool
        actMap.get(toolNames[0]).actionPerformed(null);
        //add this canvas to frame and reset things to it
        center.add(canvas,BorderLayout.CENTER);
        layersPanel.reset(this,canvas);
        revalidate();
        repaint();
        canvas.calcBestScale();
    }


    /**
     * Opens a resize window to allow resizing the canvas.
     */
    private void openResizeWindow() {
        ResizeWindow.createDialog(this, canvas.getCanvasWidth(), canvas.getCanvasHeight());
    }

    /**
     * Resizes the canvas to the specified dimensions.
     * 
     * @param width  New width of the canvas
     * @param height New height of the canvas
     */
    public void resizeCanvas(int width, int height) {
        canvas.setDimensions(width, height);
        canvas.repaint();
        layersPanel.updatePreviews();
    }

    public void updatePreview(int layerNum){
        layersPanel.updatePreview(layerNum);
    }
}
