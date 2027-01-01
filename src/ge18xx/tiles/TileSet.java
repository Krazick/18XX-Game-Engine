package ge18xx.tiles;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.io.IOException;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import ge18xx.map.Hex;

//
//  TileSet.java
//  Java_18XX
//
//  Created by Mark Smith on 11/12/06.
//  Copyright 2006 __MyCompanyName__. All rights reserved.
//

import ge18xx.map.Hex18XX;
import ge18xx.toplevel.TileTrayFrame;
import geUtilities.xml.AttributeName;
import geUtilities.xml.ElementName;
import geUtilities.xml.LoadableXMLI;
import geUtilities.xml.XMLDocument;
import geUtilities.xml.XMLElement;
import geUtilities.xml.XMLFrame;
import geUtilities.xml.XMLNode;
import geUtilities.xml.XMLNodeList;
import geUtilities.GUI;
import geUtilities.ParsingRoutine2I;
import geUtilities.ParsingRoutineI;

public class TileSet extends JLabel implements LoadableXMLI, MouseListener, MouseMotionListener, 
						ComponentListener, ChangeListener  {
	private static final long serialVersionUID = 1L;
	private static final String NO_CITY_NAME = GUI.EMPTY_STRING;
	private static final String NO_TILE_SET_NAME = GUI.EMPTY_STRING;
	public static final ElementName EN_TILE_MANIFEST = new ElementName ("TileManifest");
	public static final ElementName EN_TILE_DEFINITIONS = new ElementName ("TileDefinitions");
	public static final ElementName EN_TILE_SET = new ElementName ("TileSet");
	public static final ElementName EN_TILE = new ElementName ("Tile");
	public static final ElementName EN_UPGRADE = new ElementName ("Upgrade");
	public static final AttributeName AN_DIRECTION = new AttributeName ("direction");
	public static final AttributeName AN_GAME = new AttributeName ("game");
	public static final AttributeName AN_VARIANT = new AttributeName ("variant");
	public static final AttributeName AN_COLOR = new AttributeName ("color");
	public static final AttributeName AN_NUMBER = new AttributeName ("number");
	public static final AttributeName AN_QUANTITY = new AttributeName ("quantity");
	public static final TileSet NO_TILE_SET = null;
	List<GameTile> gameTiles = new LinkedList<> ();
	String setName;
	protected Hex18XX hex;
	protected String direction;
	int singleTileNumber;
	boolean showAllTiles; 		// Set true to show all Tiles in Tile Tray
	boolean singleTileSelect; 	// Set true if in mode to select a SINGLE Tile, selecting a different one
								// should unselect ALL and leave only the single tile selected.
	GameTile parsedGameTile;
	TileTrayFrame tileTrayFrame;
	int tilesPerRow;
	Dimension fixedSize;
	
	public TileSet (TileTrayFrame aTileTrayFrame) {
		this (NO_TILE_SET_NAME);

		tileTrayFrame = aTileTrayFrame;
		tileTrayFrame.addComponentListener (this);
		setShowAllTiles (false);
		setSingleTileNumber (Tile.NOT_A_TILE);
	}

	public TileSet (String aSetName) {
		setValues (aSetName);
		setShowAllTiles (false);
		setSingleTileNumber (Tile.NOT_A_TILE);
		
		setFixedSize (320);
		setPreferredSize (fixedSize);
		setMinimumSize (fixedSize);
		setMaximumSize (fixedSize);
	}
	
	public void setFixedSize (int aSideLength) {
		if (fixedSize == null) {
			fixedSize = new Dimension (aSideLength, aSideLength);
		} else {
			fixedSize.setSize (aSideLength, aSideLength);
		}
	}
	
	public void setShowAllTiles (boolean aShowAllTiles) {
		showAllTiles = aShowAllTiles;
	}

	public void setSingleTileNumber (int aSingleTileNumber) {
		singleTileNumber = aSingleTileNumber;
	}
	
	/** Listen to the slider. */
	@Override
	public void stateChanged (ChangeEvent aEvent) {
		JSlider tSource;
		int tHexScale;
		
		tSource = (JSlider) aEvent.getSource ();
		if (!tSource.getValueIsAdjusting ()) {
			tHexScale = tSource.getValue ();
			setScale (tHexScale);
		}
	}

	public boolean scaleSliderIsVisible  () {
		boolean tScaleSliderIsVisible;
		
		if (tileTrayFrame == XMLFrame.NO_XML_FRAME) {
			tScaleSliderIsVisible = true;
		} else {
			tScaleSliderIsVisible = tileTrayFrame.scaleSliderIsVisible ();
		}
		
		return tScaleSliderIsVisible;
	}
	
	public boolean addGameTile (GameTile aGameTile) {
		boolean tAddedGameTile;

		tAddedGameTile = gameTiles.add (aGameTile);
		
		return tAddedGameTile;
	}
	
	public boolean addTile (Tile aTile, int aTotalCount, int aUsedCount) {
		boolean tAddedGameTile;
		GameTile tGameTile;

		tGameTile = new GameTile (aTile, aTotalCount);
		tGameTile.setUsedCount (aUsedCount);
		tAddedGameTile = gameTiles.add (tGameTile);
		
		return tAddedGameTile;
	}
	
	public boolean addTile (Tile aTile, int aTotalCount) {
		GameTile tGameTile;
		boolean tAddedGameTile;

		tGameTile = new GameTile (aTile, aTotalCount);
		tAddedGameTile = gameTiles.add (tGameTile);

		return tAddedGameTile;
	}

	public boolean addTile (int aTileNumber, int aTotalCount, boolean aOverride) {
		GameTile tGameTile;
		boolean tTileAdded;
		
		tGameTile = new GameTile (aTileNumber, aTotalCount, aOverride);

		tTileAdded = gameTiles.add (tGameTile);
		
		return tTileAdded;
	}

	public void clearAllPlayable () {
		for (GameTile tGameTile : gameTiles) {
			tGameTile.clearPlayable ();
		}
		setSizeAndRedraw ();
	}
	
	public void clearAllSelected () {
		for (GameTile tGameTile : gameTiles) {
			tGameTile.clearSelected ();
		}
		setSizeAndRedraw ();
	}

	public void fillPlayableGameTiles (List<GameTile> aPlayableGameTiles) {
		for (GameTile tGameTile : gameTiles) {
			if (tGameTile.isPlayable ()) {
				aPlayableGameTiles.add (tGameTile);
			}
		}
	}

	public boolean removeAllTiles () {
		return gameTiles.removeAll (gameTiles);
	}

	public void tileTrayFrameToFront () {
		if (tileTrayFrame != TileTrayFrame.NO_TILE_TRAY_FRAME) {
			tileTrayFrame.toTheFront ();
		}
	}

	public void copyTileDefinitions (TileSet aTileDefinitions) {
		int tTileNumber;

		for (GameTile tGameTile : gameTiles) {
			tTileNumber = tGameTile.getTileNumber ();
			addATileDefinition (aTileDefinitions, tTileNumber, tGameTile);
		}
	}

	public void addATileDefinition (TileSet aTileDefinitions, int aTileNumber, GameTile aGameTile) {
		Tile tTile;
		int tTotalCount;
		int tAvailableCount;

		tTile = aTileDefinitions.getTile (aTileNumber);
		if (tTile != Tile.NO_TILE) {
			// Set the Generic Tile Definition to show in Tile Tray
			aGameTile.setTile (tTile);
			tTotalCount = aGameTile.getTotalCount ();
			tAvailableCount = aGameTile.availableCount ();
			// If don't have all tiles needed, add them to the stack.
			if (tAvailableCount < tTotalCount) {
				addNTileClones (aGameTile, tTile, tTotalCount);
			}
		}
	}

	public void addNTileClones (GameTile aGameTile, Tile aTile, int aTotalCount) {
		Tile tTileClone;
		int aIndex;

		for (aIndex = 0; aIndex < aTotalCount; aIndex++) {
			tTileClone = aTile.clone ();
			aGameTile.pushTile (tTileClone);
		}
	}

	public void copyATileFromDefinitions (TileSet aTileDefinitions, int aTileNumber, int aQuantity) {
		Tile tTile;
		GameTile tGameTile;
		int tTotalCount;
		boolean tTileAdded;

		tTile = aTileDefinitions.getTile (aTileNumber);
		if (tTile != Tile.NO_TILE) {
			tGameTile = getGameTileMatching (aTileNumber);
			if (tGameTile != GameTile.NO_GAME_TILE) {
				if (aQuantity > 0) {
					addNTileClones (tGameTile, tTile, aQuantity);
					tGameTile.setUsedCount (0);
					tTotalCount = tGameTile.getTotalCount () + aQuantity;
					tGameTile.setTotalCount (tTotalCount);
				}
			} else {
				if (aQuantity > 0) {
					tTileAdded = addTile (tTile, aQuantity);
					tGameTile = getGameTileMatching (aTileNumber);
					addNTileClones (tGameTile, tTile, aQuantity);
					tGameTile.setUsedCount (0);
					if (tTileAdded) {
						sortGameTiles ();
					}
				}
			}
		}
	}

	private GameTile getGameTileMatching (int aTileNumber) {
		int tTileNumber;
		GameTile tFoundGameTile;

		tFoundGameTile = GameTile.NO_GAME_TILE;
		for (GameTile tGameTile : gameTiles) {
			tTileNumber = tGameTile.getTileNumber ();
			if (tTileNumber == aTileNumber) {
				tFoundGameTile = tGameTile;
			}
		}

		return tFoundGameTile;
	}

	public XMLElement createAllTileDefinitions (XMLDocument aXMLDocument) {
		XMLElement tAllTileDefinitions;
		XMLElement tTileElement;
		Tile tTile;

		tAllTileDefinitions = aXMLDocument.createElement (EN_TILE_DEFINITIONS);
		for (GameTile tGameTile : gameTiles) {
			tTile = tGameTile.getTile ();
			tTileElement = tTile.createElement (aXMLDocument);
			tAllTileDefinitions.appendChild (tTileElement);
		}

		return tAllTileDefinitions;
	}

	public GameTile getGameTileAt (int aTileIndex) {
		GameTile tGameTile;
		
		tGameTile = gameTiles.get (aTileIndex);
		
		return tGameTile;
	}
	
	public GameTile getGameTile (int aTileNumber) {
		Iterator<GameTile> tIterator = gameTiles.iterator ();
		GameTile tGameTile;
		boolean tFoundTile;

		tGameTile = GameTile.NO_GAME_TILE;
		tFoundTile = false;
		if (aTileNumber != 0) {
			while (tIterator.hasNext () && !tFoundTile) {
				tGameTile = tIterator.next ();
				if (aTileNumber == tGameTile.getTileNumber ()) {
					tFoundTile = true;
				}
			}
		}

		return tGameTile;
	}

	public GameTile getRotateTileContainingPoint (Point aPoint) {
		GameTile tFoundTile;

		tFoundTile = GameTile.NO_GAME_TILE;
		for (GameTile tGameTile : gameTiles) {
			if (tGameTile.rotateArrowContainingPoint (aPoint, hex)) {
				tFoundTile = tGameTile;
			}
		}

		return tFoundTile;
	}

	public GameTile getSelectedTile () {
		GameTile tFoundTile;

		tFoundTile = GameTile.NO_GAME_TILE;
		for (GameTile tGameTile : gameTiles) {
			if (tGameTile.isSelected ()) {
				tFoundTile = tGameTile;
			}
		}

		return tFoundTile;
	}

	public Tile getTile (int aTileNumber) {
		Iterator<GameTile> tIterator = gameTiles.iterator ();
		GameTile tGameTile;
		boolean tFoundTile;
		Tile tTile;

		tFoundTile = false;
		tTile = Tile.NO_TILE;

		if (aTileNumber != 0) {
			while (tIterator.hasNext () && !tFoundTile) {
				tGameTile = tIterator.next ();
				if (aTileNumber == tGameTile.getTileNumber ()) {
					tTile = tGameTile.getTile ();
					tFoundTile = true;
				}
			}
		}

		return tTile;
	}

	public GameTile getTileContainingPoint (Point aPoint) {
		GameTile tFoundTile;

		tFoundTile = GameTile.NO_GAME_TILE;
		for (GameTile tGameTile : gameTiles) {
			if (tGameTile.containingPoint (aPoint, hex)) {
				tFoundTile = tGameTile;
			}
		}

		return tFoundTile;
	}

	public TileType getTileType () {
		GameTile tGameTile;
		TileType tTileType;

		tGameTile = new GameTile ();
		tTileType = tGameTile.getTheTileType ();
		
		return tTileType;
	}

	@Override
	public String getTypeName () {
		return "Tile Set";
	}

	ParsingRoutine2I tileManifestParsingRoutine = new ParsingRoutine2I () {
		@Override
		public void foundItemMatchKey1 (XMLNode aChildNode) {
			try {
				loadXMLManifest (aChildNode);
			} catch (IOException e) {
				System.err.println ("Exception Caught on Loading XML Manifest");
			}
		}

		@Override
		public void foundItemMatchKey2 (XMLNode aChildNode) {
			Tile tTile;

			tTile = new Tile (aChildNode);
			addTile (tTile, 0);
		}
	};

	public void setDirection (String aDirection) {
		direction = aDirection;
	}
	
	@Override
	public void loadXML (XMLDocument aXMLDocument) throws IOException {
		XMLNodeList tXMLNodeList;
		XMLNode tXMLTileSetRoot;
		String tRootName;
		String tDirection;
		int tHexScale;

		tXMLTileSetRoot = aXMLDocument.getDocumentNode ();
		tRootName = tXMLTileSetRoot.getNodeName ();
		if (EN_TILE_MANIFEST.equals (tRootName)) {
			tDirection = tXMLTileSetRoot.getThisAttribute (AN_DIRECTION);
			setDirection (tDirection);
			tHexScale = tileTrayFrame.getHexScale ();
			setHex (direction, tHexScale);
			tileTrayFrame.setDefaults (tXMLTileSetRoot);
			tileTrayFrame.setDefaultFrameInfo ();
		} else if (EN_TILE_DEFINITIONS.equals (tRootName)) {
//			tBaseColor = tXMLTileSetRoot.getThisAttribute (AN_COLOR);
		}
		tXMLNodeList = new XMLNodeList (tileManifestParsingRoutine);
		tXMLNodeList.parseXMLNodeList (tXMLTileSetRoot, EN_TILE_SET, EN_TILE);
	}

	public void loadXMLManifest (XMLNode aManifestNode) throws IOException {
		XMLNodeList tXMLNodeList;

		tXMLNodeList = new XMLNodeList (tileSetParsingRoutine);
		tXMLNodeList.parseXMLNodeList (aManifestNode, EN_TILE);
	}

	@Override
	public void mouseClicked (MouseEvent e) {
	}

	public void handleClick (MouseEvent aMouseEvent) {
		Point tPoint = aMouseEvent.getPoint ();
		GameTile tGameTile = getTileContainingPoint (tPoint);
		GameTile tRotateGameTile;
		boolean tShiftDown;
		
		if (tGameTile != GameTile.NO_GAME_TILE) {
			if (tGameTile.tileAvailable ()) {
				if (singleTileSelect) {
					switchSelectedTile (tGameTile);
				} else {
					toggleSelectedTile (tGameTile);
				}
				if (tileTrayFrame != TileTrayFrame.NO_TILE_TRAY_FRAME) {
					if (tileTrayFrame.isPlaceTileMode ()) {
						tileTrayFrame.bringMapToFront ();
					}				
				}
			}
		} else {
			tRotateGameTile = getRotateTileContainingPoint (tPoint);
			if (tRotateGameTile != GameTile.NO_GAME_TILE) {
				tShiftDown = aMouseEvent.isShiftDown ();

				if (tShiftDown) {
					tRotateGameTile.rotateTileLeft ();
				} else {
					tRotateGameTile.rotateTileRight ();
				}
			}
			tileTrayFrameToFront ();
		}
		setSizeAndRedraw ();
	}

	protected void switchSelectedTile (GameTile tGameTile) {
		GameTile tPreviousGameTile;
		
		tPreviousGameTile = getSelectedTile ();
		if (tPreviousGameTile == GameTile.NO_GAME_TILE) {
			toggleSelectedTile (tGameTile);
		} else {
			if (tGameTile != tPreviousGameTile) {
				toggleSelectedTile (tPreviousGameTile);
				toggleSelectedTile (tGameTile);
			} else {
				toggleSelectedTile (tPreviousGameTile);
			}
		}
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see
	 * java.awt.event.MouseMotionListener#mouseDragged(java.awt.event.MouseEvent)
	 */
	@Override
	public void mouseDragged (MouseEvent aMouseEvent) {
	}

	@Override
	public void mouseEntered (MouseEvent aMouseEvent) {
	}

	@Override
	public void mouseExited (MouseEvent aMouseEvent) {
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see java.awt.event.MouseMotionListener#mouseMoved(java.awt.event.MouseEvent)
	 */
	@Override
	public void mouseMoved (MouseEvent aMouseEvent) {
		GameTile tGameTile;

		Point point = aMouseEvent.getPoint ();
		tGameTile = getTileContainingPoint (point);
		if (tGameTile == GameTile.NO_GAME_TILE) {
			setToolTipText ("***");
		} else {
			if (tGameTile.isFixedTile () && !showAllTiles) {
				setToolTipText (NO_CITY_NAME);
			} else {
				setToolTipText (tGameTile.getToolTip ());
			}
		}
	}

	@Override
	public void mousePressed (MouseEvent aMouseEvent) {
	}

	@Override
	public void mouseReleased (MouseEvent aMouseEvent) {
		handleClick (aMouseEvent);
	}

	public boolean showThisTile (Tile aTile) {
		boolean tShowThisTile = true;

		if (!showAllTiles) {
			if (aTile.isFixedTile ()) {
				tShowThisTile = false;
			}
		}

		return tShowThisTile;
	}

	public int hexGetWidth () {
		int tHexWidth;
		
		tHexWidth = hex.getHexWidth ();
		
		return tHexWidth;
	}
	
	/**
	 * Determine if we need to paint a single Tile, or all of the Tiles in the TileSet
	 * 
	 */
	
	@Override
	public void paintComponent (Graphics aGraphics) {
		super.paintComponent (aGraphics);
		
		if (singleTileNumber == Tile.NOT_A_TILE) {
			paintAllTiles (aGraphics);
		} else {
			paintSingleTile (aGraphics);
		}
	}
	
	public void paintSingleTile (Graphics aGraphics) {
		int tX;
		int tY;
		int tXoffset;
		int tYoffset;
		int tYNumOffset;
		int tHexHeight;
		int tHexWidth;
		Tile tTile;

		tHexWidth = hexGetWidth ();
		tXoffset = Double.valueOf (tHexWidth * 2.25).intValue ();
		tYoffset = hex.getYd () * 2 + 25;
		tYNumOffset = hex.getYd () + hex.getScale () * 2;
		tHexHeight = hex.getYd () + 5;
		tX = tXoffset - tHexWidth;
		tY = tYoffset - tHexHeight;
		for (GameTile tGameTile : gameTiles) {
			tTile = tGameTile.getTile ();
			if (tTile != Tile.NO_TILE) {
				if (tTile.getNumber () == singleTileNumber) {
					tGameTile.setXY (tX, tY);
					if (showThisTile (tTile)) {
						setBackgroundForTile (aGraphics, tX, tY, tHexWidth, tHexHeight, tGameTile);
						drawThisTile (aGraphics, tX, tY, tYNumOffset, tHexWidth, tHexHeight, tTile, tGameTile);
					}
				}
			}
		}
	}
		
	public void paintAllTiles (Graphics aGraphics) {
		int tX;
		int tY;
		int tXoffset;
		int tYoffset;
		int tIndex;
		int tYNumOffset;
		int tHexHeight;
		int tHexWidth;
		Tile tTile;

		tHexWidth = hexGetWidth ();
		tXoffset = Double.valueOf (tHexWidth * 2.25).intValue ();
		tYoffset = hex.getYd () * 2 + 25;
		tYNumOffset = hex.getYd () + hex.getScale ();
		tHexHeight = hex.getYd () + 5;
		tX = tXoffset - tHexWidth;
		tY = tYoffset - tHexHeight;
		tIndex = 0;
		for (GameTile tGameTile : gameTiles) {
			tTile = tGameTile.getTile ();
			if (tTile == Tile.NO_TILE) {
				tGameTile.setTileNumber (Tile.NOT_A_TILE);
			} else {
				tGameTile.setXY (tX, tY);
				if (showThisTile (tTile)) {
					setBackgroundForTile (aGraphics, tX, tY, tHexWidth, tHexHeight, tGameTile);
					drawThisTile (aGraphics, tX, tY, tYNumOffset, tHexWidth, tHexHeight, tTile, tGameTile);
				}
			}
			tIndex++;
			if (tIndex == getTilesPerRow ()) {
				tX = tXoffset - tHexWidth;
				tY += tYoffset;
				tIndex = 0;
			} else {
				tX += tXoffset;
			}
		}
	}

	private void drawThisTile (Graphics aGraphics, int aX, int aY, int aYNumOffset,
				int aWidth, int aHeight, Tile aTile, GameTile aGameTile) {
		int tTileOrient;

		tTileOrient = aGameTile.getTileOrient ();
		aTile.paintComponent (aGraphics, tTileOrient, hex, new Feature2 (), aGameTile.isSelected ());
		hex.drawRotateRightArrow (aGraphics, aX, aY);
		aGameTile.drawSelected (aGraphics, hex);
		
		drawTileID (aGraphics, aX, aY, aYNumOffset, aTile, aGameTile);
	}

	public void drawTileID (Graphics aGraphics, int aX, int aY, int aYNumOffset, Tile aTile, GameTile aGameTile) {
		int tXNum;
		int tYNum;
		int tValueWidth;
		String tIdLabel;
		
		tIdLabel = aTile.getNumberToString ();
		tIdLabel = tIdLabel + " [" + aGameTile.getTotalAndAvailable () + "]";
		tValueWidth = aGraphics.getFontMetrics ().stringWidth (tIdLabel);
		tXNum = aX - tValueWidth / 2;
		tYNum = aY + aYNumOffset;
		if (aGameTile.availableCount () > 0) {
			aGraphics.setColor (Color.BLACK);
		} else {
			aGraphics.setColor (Color.RED);
		}
		aGraphics.drawString (tIdLabel, tXNum, tYNum);
	}

	private void setBackgroundForTile (Graphics aGraphics, int aX, int aY, int aWidth, int aHeight, GameTile aGameTile) {
		int tXUpperLeft;
		int tYUpperLeft;

		tXUpperLeft = aX - aWidth;
		tYUpperLeft = aY - aHeight;
		if (tileTrayFrame == TileTrayFrame.NO_TILE_TRAY_FRAME) {
			aGraphics.setColor (Color.LIGHT_GRAY);
		} else {
			if (tileTrayFrame.isUpgradeAllowed (aGameTile)) {
				if (aGameTile.isPlayable ()) {
					if (aGameTile.availableCount () > 0) {
						aGraphics.setColor (Color.ORANGE);
					} else {
						aGraphics.setColor (Color.LIGHT_GRAY);
					}
					aGraphics.fillRect (tXUpperLeft, tYUpperLeft, aWidth * 2, aHeight * 2);
				}
			} else {
				aGraphics.setColor (Color.GRAY);
				aGraphics.fillRect (tXUpperLeft, tYUpperLeft, aWidth * 2, aHeight * 2);
			}
		}
	}

	public Tile popTile (int aTileNumber) {
		Iterator<GameTile> tIterator = gameTiles.iterator ();
		GameTile tGameTile;
		boolean tFoundTile;
		Tile tTile;

		tFoundTile = false;
		tTile = Tile.NO_TILE;

		if (aTileNumber != 0) {
			while (tIterator.hasNext () && !tFoundTile) {
				tGameTile = tIterator.next ();
				if (aTileNumber == tGameTile.getTileNumber ()) {
					tTile = tGameTile.popTile ();
					tFoundTile = true;
				}
			}
		}

		return tTile;
	}

	public void setHex (String aHexDirection, int aScale) {
		boolean tHexDirection;

		if (aHexDirection == null) {
			tHexDirection = false;
		} else {
			if (aHexDirection.equals (Hex18XX.DIRECTION_NS)) {
				tHexDirection = false;
			} else {
				if (aHexDirection.equals (Hex18XX.DIRECTION_EW)) {
					tHexDirection = true;
				} else {
					tHexDirection = false;
				}
			}
		}

		createAndSetHex (tHexDirection, aScale);
	}

	public void createAndSetHex (boolean aHexDirection, int aScale) {
		hex = new Hex18XX (aHexDirection, aScale);
	}

	public boolean getHexDirection () {
		return hex.getHexDirection ();
	}
	
	public void setPlayableUpgradeTiles (GameTile aGameTile, String aTileName, 
						String aBaseCityName, boolean aEnforcePhase) {
		int tUpgradeCount;
		int tUpgradeIndex;
		int tToTileNumber;
		int tPlayableCount;
		String tBaseCityName;
		GameTile tUpgradeGameTile;
		Upgrade tUpgrade;
		boolean tNoCityName;

		tPlayableCount = 0;
		tUpgradeCount = aGameTile.getUpgradeCount ();
		if (tUpgradeCount > 0) {
			tBaseCityName = NO_CITY_NAME;
			for (tUpgradeIndex = 0; tUpgradeIndex < tUpgradeCount; tUpgradeIndex++) {
				tUpgrade = aGameTile.getUpgrade (tUpgradeIndex);
				if (tUpgrade != Upgrade.NO_UPGRADE) {
					tBaseCityName = tUpgrade.getBaseCityName ();
					tToTileNumber = tUpgrade.getTileNumber ();
					tUpgradeGameTile = getGameTile (tToTileNumber);
					if (tileTrayFrame.isUpgradeAllowed (tUpgradeGameTile, aEnforcePhase)) {
						if (aBaseCityName.equals (tBaseCityName)) {
							tUpgradeGameTile.setPlayable (true);
							tPlayableCount++;
						}
					}
				}
			}
			if (tBaseCityName == null) {
				tNoCityName = true;
			} else {
				if (NO_CITY_NAME.equals (tBaseCityName)) {
					tNoCityName = true;
				} else {
					tNoCityName = false;
				}
			}
			if (tNoCityName) {
				if (tPlayableCount == 0) {
					if (!TileName.NO_NAME2.equals (aTileName)) {
						for (tUpgradeIndex = 0; tUpgradeIndex < tUpgradeCount; tUpgradeIndex++) {
							tPlayableCount = getPlayableCount (aGameTile, aTileName, tUpgradeIndex, tPlayableCount);
						}
					}
				}
				if (tPlayableCount == 0) {
					for (tUpgradeIndex = 0; tUpgradeIndex < tUpgradeCount; tUpgradeIndex++) {
						tPlayableCount = getPlayableCount (aGameTile, TileName.NO_NAME2, tUpgradeIndex, tPlayableCount);
					}
				}
				if (tPlayableCount == 0) {
					if (tUpgradeCount > 0) {
						for (tUpgradeIndex = 0; tUpgradeIndex < tUpgradeCount; tUpgradeIndex++) {
							tUpgrade = aGameTile.getUpgrade (tUpgradeIndex);
							if (tUpgrade != Upgrade.NO_UPGRADE) {
								tToTileNumber = tUpgrade.getTileNumber ();
								tUpgradeGameTile = getGameTile (tToTileNumber);
								if (tileTrayFrame.isUpgradeAllowed (tUpgradeGameTile, aEnforcePhase)) {
									tUpgradeGameTile.setPlayable (true);
									tPlayableCount++;
								}
							}
						}
					}
				}
			}
		}
		if (tPlayableCount > 0) {
			setSizeAndRedraw ();
		}
	}

	public int getPlayableCount (GameTile aGameTile, String aMatchTileName, int aUpgradeIndex, int aPlayableCount) {
		int tToTileNumber;
		String tTileName;
		GameTile tUpgradeGameTile;
		Upgrade tUpgrade;

		tUpgrade = aGameTile.getUpgrade (aUpgradeIndex);
		if (tUpgrade != Upgrade.NO_UPGRADE) {
			tToTileNumber = tUpgrade.getTileNumber ();
			tUpgradeGameTile = getGameTile (tToTileNumber);
			tTileName = tUpgradeGameTile.getTileName ();
			if (tileTrayFrame.isUpgradeAllowed (tUpgradeGameTile)) {
				if (aMatchTileName.equals (tTileName)) {
					tUpgradeGameTile.setPlayable (true);
					aPlayableCount++;
				}
			}
		}

		return aPlayableCount;
	}

	public int getAvailableCount (GameTile aGameTile, String aTileName, String aBaseCityName) {
		int tUpgradeCount;
		int tUpgradeIndex;
		int tToTileNumber;
		int tAvailableCount;
		String tTileName;
		String tBaseCityName;
		GameTile tUpgradeGameTile;
		Upgrade tUpgrade;
		boolean tNoCityName;

		tAvailableCount = 0;
		tUpgradeCount = aGameTile.getUpgradeCount ();
		if (tUpgradeCount > 0) {
			tBaseCityName = NO_CITY_NAME;
			for (tUpgradeIndex = 0; tUpgradeIndex < tUpgradeCount; tUpgradeIndex++) {
				tUpgrade = aGameTile.getUpgrade (tUpgradeIndex);
				if (tUpgrade != Upgrade.NO_UPGRADE) {
					tBaseCityName = tUpgrade.getBaseCityName ();
					tToTileNumber = tUpgrade.getTileNumber ();
					tUpgradeGameTile = getGameTile (tToTileNumber);
					if (tileTrayFrame.isUpgradeAllowed (tUpgradeGameTile)) {
						if (aBaseCityName.equals (tBaseCityName)) {
							tAvailableCount += tUpgradeGameTile.getAvailableCount ();
						}
					}
				}
			}
			if (tBaseCityName == GUI.NULL_STRING) {
				tNoCityName = true;
			} else {
				if (NO_CITY_NAME.equals (tBaseCityName)) {
					tNoCityName = true;
				} else {
					tNoCityName = false;
				}
			}
			if (tNoCityName) {
				if (tAvailableCount == 0) {
					if (!NO_CITY_NAME.equals (aTileName)) {
						for (tUpgradeIndex = 0; tUpgradeIndex < tUpgradeCount; tUpgradeIndex++) {
							tUpgrade = aGameTile.getUpgrade (tUpgradeIndex);
							if (tUpgrade != Upgrade.NO_UPGRADE) {
								tToTileNumber = tUpgrade.getTileNumber ();
								tUpgradeGameTile = getGameTile (tToTileNumber);
								tTileName = tUpgradeGameTile.getTileName ();
								if (tileTrayFrame.isUpgradeAllowed (tUpgradeGameTile)) {
									if (aTileName.equals (tTileName)) {
										tAvailableCount += tUpgradeGameTile.getAvailableCount ();
									}
								}
							}
						}
					}
				}
				if (tAvailableCount == 0) {
					for (tUpgradeIndex = 0; tUpgradeIndex < tUpgradeCount; tUpgradeIndex++) {
						tUpgrade = aGameTile.getUpgrade (tUpgradeIndex);
						if (tUpgrade != Upgrade.NO_UPGRADE) {
							tToTileNumber = tUpgrade.getTileNumber ();
							tUpgradeGameTile = getGameTile (tToTileNumber);
							tTileName = tUpgradeGameTile.getTileName ();
							if (tileTrayFrame.isUpgradeAllowed (tUpgradeGameTile)) {
								if (NO_CITY_NAME.equals (tTileName)) {
									tAvailableCount += tUpgradeGameTile.getAvailableCount ();
								}
							}
						}
					}
				}
				if (tAvailableCount == 0) {
					if (tUpgradeCount == 1) {
						tUpgrade = aGameTile.getUpgrade (0);
						if (tUpgrade != Upgrade.NO_UPGRADE) {
							tToTileNumber = tUpgrade.getTileNumber ();
							tUpgradeGameTile = getGameTile (tToTileNumber);
							if (tileTrayFrame.isUpgradeAllowed (tUpgradeGameTile)) {
								tAvailableCount += tUpgradeGameTile.getAvailableCount ();
							}
						}
					}
				}
			}
		}
		if (tAvailableCount > 0) {
			setSizeAndRedraw ();
		}

		return tAvailableCount;
	}

	public void setPlayableTiles (int aTileType, int aMapCellTypeCount, String aTileName) {
		int tTileTypeCount;
		int tTileType;
		int tPlayableCount;
		String tTileName;

		tPlayableCount = 0;
		for (GameTile tGameTile : gameTiles) {
			tTileName = tGameTile.getTileName ();
			if (aTileName.equals (tTileName)) {
				tTileType = tGameTile.getTileType ();
				if (aTileType == tTileType) {
					tTileTypeCount = tGameTile.getTypeCount ();
					if (tTileTypeCount == aMapCellTypeCount) {
						tGameTile.setPlayable (true);
						tPlayableCount++;
					}
				}
			}
		}
		if (tPlayableCount == 0) {
			for (GameTile tGameTile : gameTiles) {
				tTileType = tGameTile.getTileType ();
				if (aTileType == tTileType) {
					tTileTypeCount = tGameTile.getTypeCount ();
					if (tTileTypeCount == aMapCellTypeCount) {
						tGameTile.setPlayable (true);
						tPlayableCount++;
					}
				}
			}
		}

		if (tPlayableCount > 0) {
			setSizeAndRedraw ();
		}
	}

	public int getAvailableCount (int aTileType, int aMapCellTypeCount, String aTileName) {
		int tTileTypeCount;
		int tTileType;
		int tAvailableCount;
		String tTileName;

		tAvailableCount = 0;
		for (GameTile tGameTile : gameTiles) {
			tTileName = tGameTile.getTileName ();
			if (aTileName.equals (tTileName)) {
				tTileType = tGameTile.getTileType ();
				if (aTileType == tTileType) {
					tTileTypeCount = tGameTile.getTypeCount ();
					if (tTileTypeCount == aMapCellTypeCount) {
						tAvailableCount += tGameTile.getAvailableCount ();
					}
				}
			}
		}
		if (tAvailableCount == 0) {
			for (GameTile tGameTile : gameTiles) {
				tTileType = tGameTile.getTileType ();
				if (aTileType == tTileType) {
					tTileTypeCount = tGameTile.getTypeCount ();
					if (tTileTypeCount == aMapCellTypeCount) {
						tAvailableCount += tGameTile.getAvailableCount ();
					}
				}
			}
		}

		return tAvailableCount;
	}

	public int getAvailableCount (int aTileType, String aTileName) {
		String tTileName;
		int tTileType;
		int tAvailableCount = 0;

		for (GameTile tGameTile : gameTiles) {
			tTileType = tGameTile.getTileType ();
			if (aTileType == tTileType) {
				tTileName = tGameTile.getTileName ();
				if (tTileName.equals (aTileName)) {
					tAvailableCount += tGameTile.getAvailableCount ();
				}
			}
		}

		return tAvailableCount;
	}

	public void setPlayableTiles (int aTileType, String aTileName) {
		String tTileName;
		int tTileType;
		int tPlayableCount;

		tPlayableCount = 0;
		for (GameTile tGameTile : gameTiles) {
			tTileType = tGameTile.getTileType ();
			if (aTileType == tTileType) {
				tTileName = tGameTile.getTileName ();
				if (tTileName.equals (aTileName)) {
					tGameTile.setPlayable (true);
					tPlayableCount++;
				}
			}
		}
		if (tPlayableCount > 0) {
			setSizeAndRedraw ();
		}
	}

	public void setSingleTileSelect (boolean aSelectState) {
		singleTileSelect = aSelectState;
		clearAllSelected ();
	}

	public int getGameTilesCount ( ) {
		return gameTiles.size ();
		
	}
	public int getTileCountToShow () {
		int tTileCount;
		int tTotalCount;
		int tTileIndex;
		GameTile tGameTile;

		tTileCount = 0;
		tTotalCount = gameTiles.size ();
		if (showAllTiles) {
			tTileCount = tTotalCount;
		} else {
			for (tTileIndex = 0; tTileIndex < tTotalCount; tTileIndex++) {
				tGameTile = gameTiles.get (tTileIndex);
				if (!tGameTile.isFixedTile ()) {
					tTileCount++;
				}
			}
		}

		return tTileCount;
	}

	public void setSetName (String aSetName) {
		setName = aSetName;
	}
	
	public String getSetName () {
		return setName;
	}
	
	public void setValues (String aSetName) {
		gameTiles = new LinkedList<> ();
		setSetName (aSetName);
		addMouseListener (this);
		addMouseMotionListener (this);
		setSingleTileSelect (false);
	}

	public boolean startBoardTile () {
		if (setName.equals ("Other")) {
			return true;
		} else {
			return false;
		}
	}

	public void toggleSelectedTile (GameTile aGameTile) {
		if (aGameTile.isSelectable ()) {
			aGameTile.toggleSelected ();
		}
		if (tileTrayFrame != TileTrayFrame.NO_TILE_TRAY_FRAME) {
			tileTrayFrame.notifyMapFrame ();
		}
	}

	public void setScale (int aHexScale) {
		hex.setScale (aHexScale);
		setSizeAndRedraw (aHexScale);
	}
	
	public void setSizeAndRedraw () {
		int tScale;
		
		if (hex != Hex.NO_HEX) {
			tScale = hex.getScale ();
			setSizeAndRedraw (tScale);
		}	
	}

	public void setSizeAndRedraw (int aScale) {
		setTraySize (aScale);
		revalidate ();
		repaint ();
	}

	public int calcRowCount () {
		int tRowCount;
		double tTileCount;
		double tRowCountD;

		tTileCount = getTileCountToShow ();
		tRowCountD = Double.valueOf (tTileCount / getTilesPerRow ());
		tRowCount = (int) Math.ceil (tRowCountD);

		return tRowCount;
	}

	public int getScaleSliderWidth () {
		int tScaleSliderWidth;
		
		if (scaleSliderIsVisible ()) {
			tScaleSliderWidth = 50;
		} else {
			tScaleSliderWidth = 0;
		}
		
		return tScaleSliderWidth;
	}
	
	public int calcTilesPerRow () {
		int tTilesPerRow;
		int tHexWidth;
		int tFrameWidth;
		int tScaleSliderWidth;
		
		if (tileTrayFrame == XMLFrame.NO_XML_FRAME) {
			tTilesPerRow = 1;
		} else {
			tHexWidth = hexGetWidth ();
			tFrameWidth = tileTrayFrame.getWidth ();
			tScaleSliderWidth = getScaleSliderWidth ();
			tTilesPerRow = Double.valueOf ((tFrameWidth - 10 - tScaleSliderWidth)/(tHexWidth * 2.25)).intValue ();
		}
		setTilesPerRow (tTilesPerRow);
		
		return tTilesPerRow;
	}
	
	public void setTilesPerRow (int aTilesPerRow) {
		tilesPerRow = aTilesPerRow;
	}
	
	public int getTilesPerRow () {
		return tilesPerRow;
	}
	
	public void setTraySize (int aScale) {
		int tMaxX;
		int tMaxY;
		int tRowCount;
		int tTilesPerRow;
		int tHexWidth;
		int tScaleSliderWidth;
		Dimension tNewDimension;

		if (hex == Hex18XX.NO_HEX18XX) {
			setHex (direction, aScale);
		} else {
			hex.setScale (aScale);
		}
		
		if (tileTrayFrame != TileTrayFrame.NO_TILE_TRAY_FRAME) {
			tTilesPerRow = calcTilesPerRow ();
			tRowCount = calcRowCount ();
		} else {
			tTilesPerRow = 1;
			tRowCount = 1;
		}

		tHexWidth = hexGetWidth ();
		tScaleSliderWidth = getScaleSliderWidth ();

		tMaxX = Double.valueOf (tHexWidth * 2.25 * tTilesPerRow + 10 + tScaleSliderWidth).intValue () - tScaleSliderWidth;
		tMaxY = (hex.getYd () * 2 + 25) * tRowCount + 20;
		
		tNewDimension = new Dimension (tMaxX, tMaxY);
		if (tileTrayFrame != TileTrayFrame.NO_TILE_TRAY_FRAME) {
			tileTrayFrame.setScrollPanePSize (tNewDimension);
		}
		setPreferredSize (tNewDimension);
	}

	ParsingRoutineI tileSetParsingRoutine = new ParsingRoutineI () {
		@Override
		public void foundItemMatchKey1 (XMLNode aChildNode) {
			XMLNodeList tXMLNodeList;
			Upgrade tUpgrade;
			int tTileNumber;
			int tQuantity;
			boolean tOverride;
			String tChildName;

			tChildName = aChildNode.getNodeName ();
			if (Tile.EN_TILE.equals (tChildName)) {
				tTileNumber = aChildNode.getThisIntAttribute (AN_NUMBER);
				tQuantity = aChildNode.getThisIntAttribute (AN_QUANTITY);
				tOverride = aChildNode.getThisBooleanAttribute (GameTile.AN_OVERRIDE);
				addTile (tTileNumber, tQuantity, tOverride);
				parsedGameTile = getGameTile (tTileNumber);
				tXMLNodeList = new XMLNodeList (tileParsingRoutine);
				tXMLNodeList.parseXMLNodeList (aChildNode, EN_UPGRADE);
			} else if (GameTile.EN_UPGRADE.equals (tChildName)) {
				tUpgrade = new Upgrade (aChildNode);
				if (parsedGameTile != GameTile.NO_GAME_TILE) {
					parsedGameTile.addUpgrade (tUpgrade);
				}
			}
		}
	};

	ParsingRoutineI tileParsingRoutine = new ParsingRoutineI () {
		@Override
		public void foundItemMatchKey1 (XMLNode aChildNode) {
			Upgrade tUpgrade;

			tUpgrade = new Upgrade (aChildNode);
			if (parsedGameTile != GameTile.NO_GAME_TILE) {
				parsedGameTile.addUpgrade (tUpgrade);
			}
		}
	};

	public void sortGameTiles () {
		Collections.sort (gameTiles, GameTile.GameTileComparator);
	}
	
	@Override
	public void componentResized (ComponentEvent e) {
		setSizeAndRedraw ();
	}

	@Override
	public void componentMoved (ComponentEvent e) {
	}

	@Override
	public void componentShown (ComponentEvent e) {
		setSizeAndRedraw ();
	}

	@Override
	public void componentHidden (ComponentEvent e) {
		setSizeAndRedraw ();
	}
}