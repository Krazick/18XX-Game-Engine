package tilesDesigner;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
	public static final String LOAD_TILE_ACTION = "Load Tile";
	JSlider scaleSlider;
	JComboBox<String> tileSetComboBox;
	JLabel tileSetLabel;
	JLabel tileNumberLabel;
	JTextField tileNumberTextField;
	KButton loadTileButton;
	JPanel designerJPanel;

	int tileNumber;
	String tileSetName;
	TileSet tileSet;
	Game_18XX game18XXFrame;
	
	public TileDesignerFrame (String aFrameName, GameManager aGameManager) {
		super (aFrameName, aGameManager);
		
		JSlider tScaleSlider;
		JLabel tTileNumberLabel;
		JTextField tTileNumber;
		JLabel tTileSetLabel;
		JComboBox<String> tTileSetComboBox;
		String [] tTileSets = {"Yellow", "Green", "Brown", "Grey", "Other"};

		setMinimumSize (new Dimension (600, 300));
		setMaximumSize (new Dimension (700, 500));
		
		designerJPanel = new JPanel (true);
		designerJPanel.setLayout (new BoxLayout (designerJPanel, BoxLayout.X_AXIS));

		tScaleSlider = buildScaleSlider (SwingConstants.VERTICAL, this);
		
		designerJPanel.add (tScaleSlider, BorderLayout.WEST);
		setScaleSlider (tScaleSlider);
		
		tTileSetLabel = new JLabel ("Tile Set: ");
		setTileSetLabel (tTileSetLabel);
		designerJPanel.add (tileSetLabel);
	
		tTileSetComboBox = new JComboBox<String> (tTileSets);
		setTileSetComboBox (tTileSetComboBox);
		tileSetComboBox.addItemListener (this);
		
		designerJPanel.add (tileSetComboBox);

		
		tTileNumberLabel = new JLabel ("Tile Number: ");
		setTileNumberLabel (tTileNumberLabel);
		designerJPanel.add (tileNumberLabel);
		
		tTileNumber = new JTextField ();
		setTileNumberField (tTileNumber);
		tileNumberTextField.setColumns (10);
		tileNumberTextField.setMaximumSize (tileNumberTextField.getPreferredSize ());
		tileNumberTextField.setEnabled (true);
		designerJPanel.add (tileNumberTextField);

		loadTileButton = new KButton ("Load Tile");
		loadTileButton.setActionCommand (LOAD_TILE_ACTION);
		loadTileButton.addActionListener (this);
		
		designerJPanel.add (loadTileButton);
		getAndSetTileSet ();
		add (designerJPanel);
		updateFrame ();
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
	
	public void setTileSet (String aTileSet) {
		tileSetName = aTileSet;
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

	public void updateFrame () {
		revalidate ();
		repaint ();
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

	/** Listen to the slider and ComboBox for changes */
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
			}
		}
	}
	
	private String getSelectedTileSet () {
		return (String) tileSetComboBox.getSelectedItem ();
	}

	@Override
	public void itemStateChanged (ItemEvent aItemEvent) {
		if (aItemEvent.getStateChange () == ItemEvent.SELECTED) {
			if (aItemEvent.getSource () instanceof JComboBox) {
				getAndSetTileSet ();
			}
		}
	}

	public void getAndSetTileSet () {
		String tTileSet;
		tTileSet = getSelectedTileSet ();
		setTileSet (tTileSet);
	}

	@Override
	public void actionPerformed (ActionEvent aActionEvent) {
		String tTileNumberTextValue;
		String tActionCommand;
		int tGetTileNumber;
		
		tActionCommand = aActionEvent.getActionCommand ();
		
		if (tActionCommand.equals (LOAD_TILE_ACTION)) {
			tTileNumberTextValue = tileNumberTextField.getText ();
			System.out.println ("Load Tile Button was hit for Tile # " + tTileNumberTextValue);
			
			try {
				tGetTileNumber = Integer.parseInt (tTileNumberTextValue);
			} catch (NumberFormatException eNFE) {
				tGetTileNumber = Tile.NOT_A_TILE;
				tileNumberTextField.setText ("0");
			}
			setTileNumber (tGetTileNumber);
			loadATileSet ();
		}
	}

	public void loadATileSet () {
		TileDefinitionFrame tTileDefinitionFrame;
		String tURLBase;
		String tBaseDirName;
		Tile tTile;
		
		System.out.println ("Ready to Load " + tileSetName + " Tile #" + tileNumber);
		
		tileSet = new TileSet (tileSetName);
		tileSet.setShowAllTiles (true);
		
		tURLBase = game18XXFrame.getURLBase ();
		tTileDefinitionFrame = new TileDefinitionFrame ("TD Frame", tileSet, tURLBase);
		tTileDefinitionFrame.loadAllTileDefinitions (tURLBase);

		System.out.println ("Tile Defintion Frame created and Tiles Loaded Base URL [" +
					tURLBase + "]");
		
		tTile = tileSet.getTile (tileNumber);
		System.out.println ("Tile Set Count of GameTiles " + tileSet.getGameTilesCount ());

		tBaseDirName = game18XXFrame.getLocalXMLBaseDirectory ();
		tTileDefinitionFrame.loadAllLocalTileDefinitions (tBaseDirName);

		System.out.println ("Tile Defintion Frame created and Tiles Loaded from Base Local Dir [" +
				tBaseDirName + "]");
		
		tTile = tileSet.getTile (tileNumber);
		System.out.println ("Tile Set Count of GameTiles " + tileSet.getGameTilesCount ());
		if (tTile != Tile.NO_TILE) {
			tTile.printlog ();
		}
	}
}
