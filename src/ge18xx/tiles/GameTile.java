package ge18xx.tiles;

import java.awt.Graphics;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

//
//  GameTiles.java
//  Java_18XX
//
//  Created by Mark Smith on 11/12/06.
//  Copyright 2006 __MyCompanyName__. All rights reserved.
//

import ge18xx.map.Hex;
import ge18xx.map.Hex18XX;
import ge18xx.phase.PhaseInfo;
import geUtilities.GUI;
import geUtilities.xml.AttributeName;
import geUtilities.xml.ElementName;

public class GameTile implements Cloneable {
	public static final ElementName EN_UPGRADE = new ElementName ("Upgrade");
	public static final AttributeName AN_OVERRIDE = new AttributeName ("override");
	public static final GameTile NO_GAME_TILE = null;
	public static final List<Tile> NO_TILES = null;
	Tile tile;
	List<Tile> tiles;
	List<Upgrade> upgrades;
	int tileOrient;
	int tileNumber;
	int totalCount;
	int usedCount;
	int XCenter;
	int YCenter;
	boolean selected;
	boolean playable;
	boolean override;

	@Override
	public GameTile clone () {
		GameTile tGameTileClone;
		
		tGameTileClone = NO_GAME_TILE;
		try {
			tGameTileClone = (GameTile) super.clone ();
		} catch (CloneNotSupportedException e) {
			e.printStackTrace();
		}
		
		return tGameTileClone;
	}
	
	public GameTile () {
		this (new Tile (), 0);
	}

	public GameTile (Tile aTile, int aTotalCount) {
		setValues (aTile, aTile.getNumber (), aTotalCount, 0, false);
	}

	public GameTile (int aTileNumber, int aTotalCount, boolean aOverride) {
		setValues (null, aTileNumber, aTotalCount, 0, aOverride);
	}
	
	public GameTile (int aTileNumber, int aTotalCount) {
		this (aTileNumber, aTotalCount, false);
	}

	// This is an actual Downgrade of a tile, not based upon the Color of the Tile
	public boolean isUpgradeAllowedInPhase (int aToTileNumber, int aPhase) {
		boolean tIsUpgradeAllowed;
		String tPhaseNumber;
		
		tIsUpgradeAllowed = true;
		for (Upgrade tUpgrade : upgrades) {
			if (tUpgrade.getTileNumber () == aToTileNumber) {
				tPhaseNumber = GUI.EMPTY_STRING + (aPhase + 1);
				tIsUpgradeAllowed = tUpgrade.containsPhase (tPhaseNumber);
			}
		}
		
		return tIsUpgradeAllowed;
	}
	
	public boolean addUpgrade (Upgrade aUpgrade) {
		return upgrades.add (aUpgrade);
	}

	public int availableCount () {
		return (totalCount - usedCount);
	}

	public void clearPlayable () {
		setPlayable (false);
	}

	public void clearSelected () {
		selected = false;
	}

	public boolean canOverride () {
		return override;
	}
	
	public boolean containingPoint (Point2D.Double aPoint, Hex aHex) {
		return aHex.contains (aPoint, XCenter, YCenter);
	}

	public boolean containingPoint (Point aPoint, Hex aHex) {
		return aHex.contains (aPoint, XCenter, YCenter);
	}

	public void drawSelected (Graphics g, Hex aHex) {
		if (selected) {
			aHex.paintSelected (g, XCenter, YCenter);
		}
	}

	public Tile getTile () {
		return (tile);
	}

	public String getTileName () {
		return (tile.getName ());
	}

	public int getTileNumber () {
		if (tile != Tile.NO_TILE) {
			return (tile.getNumber ());
		} else {
			return tileNumber;
		}
	}

	public int getTileOrient () {
		return tileOrient;
	}

	public int getTileType () {
		return tile.getTileType ();
	}

	public TileType getTheTileType () {
		return tile.getTheTileType ();
	}

	/**
	 * Retrieve the Tile Color as a String and return it.
	 *
	 * @return the String that specifies the Tile Color.
	 *
	 */
	public String getTileColor () {
		TileType tTileType;
		String tTileColor;

		tTileType = getTheTileType ();
		tTileColor = tTileType.getName ();

		return tTileColor;
	}

	public String getToolTip () {
		String tTip;

		if (tile == Tile.NO_TILE) {
			tTip = GUI.EMPTY_STRING;
		} else {
			tTip = "<html>";
			tTip += tile.getToolTip (PhaseInfo.NO_NAME);
			tTip += "Total/Available: " + getTotalAndAvailable () + "<br>"
				+ "Tile Orientation: " + tileOrient + "<br>";
			tTip += "Upgrades: " + getUpgradeList ();
			tTip += "</html>";
		}

		return tTip;
	}

	public String getTotalAndAvailable () {
		String tAvailable;
		String tTotal;

		tAvailable = Integer.valueOf (availableCount ()).toString ();
		tTotal = Integer.valueOf (totalCount).toString ();
		
		return (tAvailable + " of " + tTotal);
	}

	public int getTypeCount () {
		return tile.getTypeCount ();
	}

	public Upgrade getUpgrade (int aIndex) {
		Upgrade tUpgrade;

		tUpgrade = upgrades.get (aIndex);

		return tUpgrade;
	}

	public int getUpgradeCount () {
		return upgrades.size ();
	}

	public Upgrade getUpgradeTo (int aTileNumber) {
		Upgrade tUpgrade;
		int tIndex;
		int tTileNumber;
		boolean tFoundUpgrade;

		tFoundUpgrade = false;
		tUpgrade = Upgrade.NO_UPGRADE;
		for (tIndex = 0; (tIndex < upgrades.size ()) && (!tFoundUpgrade); tIndex++) {
			tUpgrade = getUpgrade (tIndex);
			tTileNumber = tUpgrade.getTileNumber ();
			if (tTileNumber == aTileNumber) {
				tFoundUpgrade = true;
			}
		}

		return tUpgrade;
	}

	public String getUpgradeList () {
		String tUpgradeList;
		int tUpgradeCount;
		
		tUpgradeList = GUI.EMPTY_STRING;
		tUpgradeCount = upgrades.size ();
		if (tUpgradeCount == 0) {
			tUpgradeList += "None";
		} else {
			tUpgradeList = upgrades.toString ();
		}
		
		return tUpgradeList;
	}
	
	public boolean isFixedTile () {
		boolean tIsFixed;
		
		tIsFixed = false;
		if (tile != Tile.NO_TILE) {
			tIsFixed = tile.isFixedTile ();
		}
		
		return tIsFixed;
	}

	public boolean isPlayable () {
		return playable;
	}

	public boolean isSelected () {
		return selected;
	}

	public boolean isSelectable () {
		return true;
	}

	public boolean isTileCreated () {
		return (!(tile == Tile.NO_TILE));
	}

	public Tile popTile () {
		Tile tTile;

		if (tileAvailable ()) {
			if (tiles != NO_TILES) {
				if (tiles.size () > 0) {
					tTile = tiles.remove (0);
					usedCount++;
				} else {
					tTile = Tile.NO_TILE;
				}
			} else {
				tTile = Tile.NO_TILE;
			}
		} else {
			tTile = Tile.NO_TILE;
		}

		return tTile;
	}

	public void pushTile (Tile aTile) {
		if (tiles != NO_TILES) {
			tiles.add (aTile);
			usedCount--;
		}
	}

	public boolean rotateArrowContainingPoint (Point aPoint, Hex18XX aHex) {
		return aHex.rotateArrowContainingPoint (aPoint, XCenter, YCenter);
	}

	public void rotateTileLeft () {
		tileOrient = ((tileOrient - 1) + 6) % 6;
	}

	public void rotateTileRight () {
		tileOrient = (tileOrient + 1) % 6;
	}

	public void setPlayable (boolean aPlayable) {
		playable = aPlayable;
	}

	public void setTile (Tile aTile) {
		tile = aTile;
	}

	public void setOverride (boolean aOverride) {
		override = aOverride;
	}
	
	public void setValues (Tile aTile, int aTileNumber, int aTotalCount, int aUsedCount, boolean aOverride) {
		tiles = new LinkedList<> ();
		upgrades = new LinkedList<> ();
		setTile (aTile);
		setTileNumber (aTileNumber);
		setTotalCount (aTotalCount);
		setOverride (aOverride);
		// Initially all the tiles used up, need to push them on the stack,
		// and decrement usedCount as they are pushed onto the stack.
		setUsedCount (aTotalCount);
		clearSelected ();
		setTileOrient (0);
		setPlayable (false);
	}

	public void setXY (int aX, int aY) {
		XCenter = aX;
		YCenter = aY;
		tile.setXY (aX, aY);
	}

	public boolean tileAvailable () {
		return (usedCount < totalCount);
	}

	public void toggleSelected () {
		selected = !selected;
	}

	public void setTileNumber (int aTileNumber) {
		tileNumber = aTileNumber;
	}

	public void setTileOrient (int aTileOrient) {
		tileOrient = aTileOrient;
	}

	public void setTotalCount (int aTotalCount) {
		totalCount = aTotalCount;
	}

	public void setUsedCount (int aUsedCount) {
		usedCount = aUsedCount;
	}

	public int getUsedCount () {
		return usedCount;
	}
	
	public int getTotalCount () {
		return totalCount;
	}

	public int getAvailableCount () {
		return availableCount ();
	}

	public static Comparator<GameTile> GameTileComparator = new Comparator<GameTile> () {
		@Override
		public int compare (GameTile aGameTile1, GameTile aGameTile2) {
			int tGameTileOrder;
			int tTileTypeOrder;
			int tTileNumberOrder;
			Tile tTile1;
			Tile tTile2;

			tTile1 = aGameTile1.getTile ();
			tTile2 = aGameTile2.getTile ();
			if (tTile1.isFixedTile ()) {
				tGameTileOrder = 1;
			} if (tTile2.isFixedTile ()) {
				tGameTileOrder = -1;
			} else {
				tTileTypeOrder = tTile1.compareType (tTile2);
				if (tTileTypeOrder == 0) {
					tTileNumberOrder = tTile1.compareNumber (tTile2);
					tGameTileOrder = tTileNumberOrder;
				} else {
					tGameTileOrder = tTileTypeOrder;
				}
			}

			return tGameTileOrder;
		}
	};
}
