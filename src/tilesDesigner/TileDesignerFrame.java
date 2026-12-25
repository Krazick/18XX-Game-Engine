package tilesDesigner;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import ge18xx.game.GameManager;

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

public class TileDesignerFrame extends XMLFrame implements ChangeListener {
	private static final long serialVersionUID = 1L;
	public static final String BASE_TITLE = "Tile Tray";
	public static final XMLFrame NO_TILE_TRAY_FRAME = null;
	JSlider scaleSlider;
	JComboBox<String> tileSetComboBox;
	JLabel tileSetLabel;
	JPanel designerJPanel;

	public TileDesignerFrame (String aFrameName, GameManager aGameManager) {
		super (aFrameName, aGameManager);
		
		JSlider tScaleSlider;
		JComboBox<String> tTileSetComboBox;
		JLabel tTileSetLabel;
		String[] tTileSets = {"Yellow", "Green", "Brown", "Grey", "Other"};

		setMinimumSize (new Dimension (600, 100));
		setMaximumSize (new Dimension (700, 200));
		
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
		
		designerJPanel.add (tileSetComboBox);

		add (designerJPanel);
		updateFrame ();
	}

	public void setTileSetComboBox (JComboBox<String> aTileSetComboBox) {
		tileSetComboBox = aTileSetComboBox;
	}

	public void setTileSetLabel (JLabel aTileSetLabel) {
		tileSetLabel = aTileSetLabel;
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

	/** Listen to the slider. */
	@Override
	public void stateChanged (ChangeEvent aEvent) {
		JSlider tSource;
		int tHexScale;
		
		tSource = (JSlider) aEvent.getSource ();
		if (!tSource.getValueIsAdjusting ()) {
			tHexScale = tSource.getValue ();
			setHexScale (tHexScale);
		}
	}

}
