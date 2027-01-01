package tilesDesigner;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import ge18xx.game.GameManager;
import ge18xx.game.Game_18XX;
import ge18xx.map.Hex18XX;
import ge18xx.tiles.GameTile;
import ge18xx.tiles.Tile;
import ge18xx.tiles.TileSet;
import ge18xx.toplevel.TileDefinitionFrame;

//  Game_18XX Tile Designer
//
//  Created by Mark Smith on 12/25/2026.
//  Copyright 2026 __MyCompanyName__. All rights reserved.
//

//import ge18xx.tiles.Tile;
//import ge18xx.tiles.TileType;
//import geUtilities.xml.XMLDocument;
//import geUtilities.xml.XMLElement;
import geUtilities.xml.XMLFrame;
import swingTweaks.KButton;

public class TileDesignerFrame extends XMLFrame implements ChangeListener, 
									ActionListener, ItemListener  {
	private static final long serialVersionUID = 1L;
	public static final String BASE_TITLE = "Tile Designer";
	public static final XMLFrame NO_TILE_TRAY_FRAME = null;
	public static final String LOAD_TILES_ACTION = "Load Tiles";
	JSlider scaleSlider;
	JComboBox<String> tileSetComboBox;
	JLabel tileSetLabel;
	JLabel tileNumberLabel;
	JTextField tileNumberTextField;
	KButton loadTilesButton;
	JPanel designerJPanel;
	JPanel designerDetailsJPanel;
	JPanel designerDrawJPanel;

	int tileNumber;
	String tileSetName;
	TileSet tileSet;
	Game_18XX game18XXFrame;
	
	public TileDesignerFrame (String aFrameName, GameManager aGameManager) {
		super (aFrameName, aGameManager);
		
		String [] tTileSets = {"Yellow", "Green", "Brown", "Grey", "Other"};
		
		designerJPanel = new JPanel (true);
		designerJPanel.setLayout (new BoxLayout (designerJPanel, BoxLayout.Y_AXIS));
		designerJPanel.setMinimumSize (new Dimension (700, 1000));
		designerJPanel.setMaximumSize (new Dimension (1000, 1000));
		
		buildDesignerDetailsJPanel (tTileSets);

		buildDesignerDrawJPanel ();
		getTileSetName ();
		
		designerJPanel.add (designerDetailsJPanel);
		designerJPanel.add (designerDrawJPanel);
		add (designerJPanel);
		
		setSize (new Dimension (600, 600));

		updateFrame ();
	}
	
	public void buildDesignerDetailsJPanel (String [] aTileSets) {
		JLabel tTileNumberLabel;
		JTextField tTileNumber;
		JLabel tTileSetLabel;
		JComboBox<String> tTileSetComboBox;
		
		designerDetailsJPanel = new JPanel ();
		designerDetailsJPanel.setMinimumSize (new Dimension (600, 300));
		designerDetailsJPanel.setMaximumSize (new Dimension (900, 600));

		tTileSetLabel = new JLabel ("Tile Set: ");
		setTileSetLabel (tTileSetLabel);
		designerDetailsJPanel.add (tileSetLabel);
	
		tTileSetComboBox = new JComboBox<String> (aTileSets);
		setTileSetComboBox (tTileSetComboBox);
		tileSetComboBox.addItemListener (this);
		
		designerDetailsJPanel.add (tileSetComboBox);
		
		tTileNumberLabel = new JLabel ("Tile Number: ");
		setTileNumberLabel (tTileNumberLabel);
		designerDetailsJPanel.add (tileNumberLabel);
		
		tTileNumber = new JTextField ();
		setTileNumberField (tTileNumber);
		tileNumberTextField.setColumns (10);
		tileNumberTextField.setMaximumSize (tileNumberTextField.getPreferredSize ());
		tileNumberTextField.setEnabled (true);
		tileNumberTextField.addFocusListener (new FocusAdapter () {
		    @Override
		    public void focusLost (FocusEvent e) {
		        System.out.println ("Final value on exit: " + tileNumberTextField.getText ());
		        showNewTile ();
		        updateFrame ();
		    }
		});
		designerDetailsJPanel.add (tileNumberTextField);

		loadTilesButton = new KButton ("Load Tiles");
		loadTilesButton.setActionCommand (LOAD_TILES_ACTION);
		loadTilesButton.addActionListener (this);
		
		designerDetailsJPanel.add (loadTilesButton);
		designerDetailsJPanel.setBackground (Color.GREEN);
	}
	
	public void buildDesignerDrawJPanel () {
		JSlider tScaleSlider;
		String tTileSetName;
		TileSet tTileSet;
		
		designerDrawJPanel = new JPanel (true);
		designerDrawJPanel.setMinimumSize (new Dimension (600, 300));
		designerDrawJPanel.setMaximumSize (new Dimension (900, 600));
		designerDrawJPanel.setBackground (Color.CYAN);

		tScaleSlider = buildScaleSlider (SwingConstants.VERTICAL, this);

		setScaleSlider (tScaleSlider);
		
		tTileSetName = getSelectedTileSetName ();
		setTileSetName (tTileSetName);

		tTileSet = buildTileSet ();
		setTileSet (tTileSet);
		
		fillDrawPanel ();
	}

	public void emptyDrawPanel () {
		designerDrawJPanel.removeAll ();
	}
	
	public void fillDrawPanel () {
		JPanel tTileJPanel;
		
		designerDrawJPanel.add (scaleSlider, BorderLayout.WEST);
		
		tTileJPanel = new JPanel ();
		tTileJPanel.setBackground (Color.LIGHT_GRAY);
		tTileJPanel.setLayout (new BoxLayout (tTileJPanel, BoxLayout.Y_AXIS));
		
		tTileJPanel.add (tileSet);
		
		designerDrawJPanel.add (tTileJPanel);
	}
	
	@Override
	public JSlider buildScaleSlider (int aSliderOrientation, ChangeListener aSliderListener) {
		JSlider tScaleSlider;

		tScaleSlider = new JSlider (aSliderOrientation, 4, 16, 8);
		tScaleSlider.addChangeListener (aSliderListener);

		// Turn on labels at major tick marks.
		tScaleSlider.setMajorTickSpacing (4);
		tScaleSlider.setMinorTickSpacing (1);
		tScaleSlider.setPaintTicks (true);
		tScaleSlider.setPaintLabels (true);
		
		return tScaleSlider;
	}

	public TileSet buildTileSet () {
		String tDirection;
		int tHexScale;
		TileSet tTileSet;
		
		tDirection = Hex18XX.DIRECTION_EW;
		tHexScale = 8;
		tTileSet = buildTileSet (tDirection, tHexScale);
		
		return tTileSet;
	}

	public TileSet buildTileSet (String aDirection, int aHexScale) {
		
		String tDirection;
		int tHexScale;
		TileSet tTileSet;
		
		tDirection = Hex18XX.DIRECTION_EW;
		tHexScale = 8;
		tTileSet = new TileSet (tileSetName);
		tTileSet.setHex (tDirection, tHexScale);
		tTileSet.setSingleTileNumber (tileNumber);
		tTileSet.setShowAllTiles (true);
		
		return tTileSet;
	}

	public void initialize (Game_18XX aGame18XXFrame) {
		TileSet tTileSet;
		
		setGame_18XX (aGame18XXFrame);
		tTileSet = buildTileSet ();
		setTileSet (tTileSet);
		loadATileSet (); 
	}
	
	public void setGame_18XX (Game_18XX aGame18XXFrame) {
		game18XXFrame = aGame18XXFrame;
	}
	
	public void setTileSetComboBox (JComboBox<String> aTileSetComboBox) {
		tileSetComboBox = aTileSetComboBox;
	}

	public void setTileSetLabel (JLabel aTileSetLabel) {
		tileSetLabel = aTileSetLabel;
	}

	public void setTileNumberLabel (JLabel aTileNumberLabel) {
		tileNumberLabel = aTileNumberLabel;
	}

	public void setTileNumberField (JTextField aTileNumber) {
		tileNumberTextField = aTileNumber;
	}

	public void setTileNumber (int aTileNumber) {
		tileNumber = aTileNumber;
	}

	public void setTileSet (TileSet aTileSet) {
		tileSet = aTileSet;
	}
	
	public void updateFrame () {
		emptyDrawPanel ();
		fillDrawPanel ();
		designerDrawJPanel.revalidate ();
		designerDrawJPanel.repaint ();
		updateFrameTitle (BASE_TITLE);
		setVisible (true);
	}

	public void setScaleSlider (JSlider aScaleSlider) {
		scaleSlider = aScaleSlider;
	}
	
	@Override
	public int getHexScale () {
		return scaleSlider.getValue ();
	}

	@Override
	public void setHexScale (int aScale) {
		scaleSlider.setValue (aScale);
	}

	/** Listen to the slider for changes */
	@Override
	public void stateChanged (ChangeEvent aEvent) {
		Object tSource;
		JSlider tJSliderSource;
		int tHexScale;
		
		tSource = aEvent.getSource ();
		if (tSource instanceof JSlider) {
			tJSliderSource = (JSlider) tSource;
			if (!tJSliderSource.getValueIsAdjusting ()) {
				tHexScale = tJSliderSource.getValue ();
				setHexScale (tHexScale);
				tileSet.setScale (tHexScale * 2);
				updateFrame ();
			}
		}
	}

	/** Listen to the ComboBox for changes */
	@Override
	public void itemStateChanged (ItemEvent aItemEvent) {
		String tTileSetName;
		int tFirstTileNumber;
		
		if (aItemEvent.getStateChange () == ItemEvent.SELECTED) {
			if (aItemEvent.getSource () instanceof JComboBox) {
				tTileSetName = getSelectedTileSetName ();
				setTileSetName (tTileSetName);
				tileSet.setSetName (tTileSetName);
				
				tileSet.removeAllTiles ();
				loadATileSet ();
				
				tFirstTileNumber = getFirstTileNumber ();
				tileNumberTextField.setText ("" + tFirstTileNumber);
				showNewTile ();

				updateFrame ();
			}
		}
	}
	
	private int getFirstTileNumber () {
		GameTile tGameTile;
		int tFirstTileNumber;
		
		tGameTile = tileSet.getGameTileAt (0);
		tFirstTileNumber = tGameTile.getTileNumber ();
		
		return tFirstTileNumber;
	}
	
	private String getSelectedTileSetName () {
		String tSelectedTileSetName;
		
		tSelectedTileSetName = (String) tileSetComboBox.getSelectedItem ();
		
		return tSelectedTileSetName;
	}

	public String getTileSetName () {
		return tileSetName;
	}
	
	public void setTileSetName (String aTileSetName) {
		tileSetName = aTileSetName;
	}

	/** Listen to the LoadTiles Button for changes */

	@Override
	public void actionPerformed (ActionEvent aActionEvent) {
//		String tTileNumberTextValue;
		String tActionCommand;
//		int tFindTileNumber;
		
		tActionCommand = aActionEvent.getActionCommand ();
		
		if (tActionCommand.equals (LOAD_TILES_ACTION)) {
			showNewTile ();
			tileSet.removeAllTiles ();
			loadATileSet ();
			updateFrame ();
		}
	}

	public void showNewTile () {
		int tNewTileNumber;
		String tNewTileNumberValue;
		
		tNewTileNumberValue = tileNumberTextField.getText ();
		System.out.println ("Load Tiles Button was hit for Tile # " + tNewTileNumberValue);
		
		try {
			tNewTileNumber = Integer.parseInt (tNewTileNumberValue);
		} catch (NumberFormatException eNFE) {
			tNewTileNumber = Tile.NOT_A_TILE;
			tileNumberTextField.setText ("0");
		}
		setTileNumber (tNewTileNumber);
		tileSet.setSingleTileNumber (tileNumber);
	}
	
	public void loadATileSet () {
		TileDefinitionFrame tTileDefinitionFrame;
//		String tURLBase;
		String tBaseDirName;
		Tile tTile;
		
		System.out.println ("Ready to Load " + tileSetName + " Tiles and find Tile #" + tileNumber);
		
//		tURLBase = game18XXFrame.getURLBase ();
//		tTileDefinitionFrame = new TileDefinitionFrame ("TD Frame", tileSet, tURLBase);
//		tTile = loadTilesFromURLBase (tTileDefinitionFrame, tURLBase);

		tBaseDirName = game18XXFrame.getLocalXMLBaseDirectory ();
		tTileDefinitionFrame = new TileDefinitionFrame ("TD Frame", tileSet, tBaseDirName);
		tTile = loadTilesFromLocalBase (tTileDefinitionFrame, tBaseDirName);
		if (tTile != Tile.NO_TILE) {
			tTile.printlog ();
		}
		loadOneTileOfEach ();
		
		tileSet.setSingleTileNumber (tileNumber);
	}

	public Tile loadTilesFromLocalBase (TileDefinitionFrame aTileDefinitionFrame, String aBaseDirName) {
		Tile tTile;
		int tTileCount;
		
		aTileDefinitionFrame.loadAllLocalTileDefinitions (aBaseDirName);
		tTileCount = tileSet.getGameTilesCount ();
		System.out.println ("Tile Defintion Frame created and Tiles Loaded from Base Local Dir [" +
				aBaseDirName + "] Tile count " + tTileCount);
		
		tTile = tileSet.getTile (tileNumber);
		if (tTile == Tile.NO_TILE) {
			System.out.println ("!!! Tile with # " + tileNumber + " Not Found in Tile Set");
		} else {
			System.out.println ("*** Tile with # " + tileNumber + " Found in Tile Set");
			tTile.printlog ();	
		}
		System.out.println ("Tile Set Count of GameTiles " + tileSet.getGameTilesCount ());
		
		return tTile;
	}
	
	public Tile loadTilesFromURLBase (TileDefinitionFrame aTileDefinitionFrame, String aURLBase) {
		Tile tTile;
		
		aTileDefinitionFrame.loadAllTileDefinitions (aURLBase);

		System.out.println ("Tile Defintion Frame created and Tiles Loaded Base URL [" +
					aURLBase + "]");
		
		tTile = tileSet.getTile (tileNumber);
		System.out.println ("Tile Set Count of GameTiles " + tileSet.getGameTilesCount ());
		
		return tTile;
	}
	
	public void loadOneTileOfEach () {
		int tCountOfTiles;
		int tTileIndex;
		GameTile tGameTile;
		Tile tTile;
		
		tCountOfTiles = tileSet.getGameTilesCount ();
		for (tTileIndex = 0; tTileIndex < tCountOfTiles; tTileIndex++) {
			tGameTile = tileSet.getGameTileAt (tTileIndex);
			tTile = tGameTile.getTile ();
			tileSet.addNTileClones (tGameTile, tTile, 1);
		}
	}
}
