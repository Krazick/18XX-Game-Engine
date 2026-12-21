package ge18xx.game.variants;

import javax.swing.JComponent;

import ge18xx.game.GameManager;
import ge18xx.map.HexMap;
import ge18xx.map.MapCell;
import ge18xx.tiles.GameTile;
import ge18xx.tiles.Tile;
import ge18xx.tiles.TileSet;
import geUtilities.GUI;
import geUtilities.xml.AttributeName;
import geUtilities.xml.XMLNode;

public class AddMapTilesVEffect extends AddTilesVEffect {
	public static final AttributeName AN_MAP_CELL_ID = new AttributeName ("mapCellID");
	public static final AttributeName AN_ROTATION = new AttributeName ("rotation");
	public static final AttributeName AN_TILE_TYPE = new AttributeName ("tileType");
	public static final String NAME = "Add Map Tile";
	String mapCellID;
	int rotation;
	
	public AddMapTilesVEffect () {
		setName (NAME);
	}

	public AddMapTilesVEffect (XMLNode aVariantEffectNode) {
		super (aVariantEffectNode);
		
		String tMapCellID;
		int tRotation;
		
		tMapCellID = aVariantEffectNode.getThisAttribute (AN_MAP_CELL_ID);
		tRotation = aVariantEffectNode.getThisIntAttribute (AN_ROTATION);
		
		setMapCellID (tMapCellID);
		setRotation (tRotation);
	}

	public void setMapCellID (String aMapCellID) {
		mapCellID = aMapCellID;
	}
	
	public void setRotation (int aRotation) {
		rotation = aRotation;
	}
	
	public String getMapCellID () {
		return mapCellID;
	}
	
	public int getRotation () {
		return rotation;
	}
	
	/**
	 * Apply the Variant Effect using the Game Manager as needed.
	 *
	 * @param aGameManager The current GameManager to have the Variant Effect applied to.
	 *
	 */
	@Override
	public void applyVariantEffect (GameManager aGameManager) {
		super.applyVariantEffect (aGameManager);
		
		HexMap tGameMap;
		MapCell tMapCell;
		TileSet tTileSet;
		GameTile tGameTile;
		
		tGameMap = aGameManager.getGameMap ();
		tMapCell = tGameMap.getMapCellForID (mapCellID);
		System.out.println ("Ready to set new MapTile on Game Map for CellID " + tMapCell.getID ());
		
		tTileSet = aGameManager.getTileSet ();
		tGameTile = tTileSet.getGameTile (tileNumber);
		if (tMapCell.isTileOnCell ()) {
			System.out.println ("Tile is on CellID " + tMapCell.getID ());
			removeTile (tMapCell);
			putTile (tMapCell, tGameTile);
		} else {
			putTile (tMapCell, tGameTile);
		}
	}

	public void removeTile (MapCell aMapCell) {
		aMapCell.removeTile ();
	}
	
	public void putTile (MapCell aMapCell, GameTile aGameTile) {
		Tile tTile;
		String tMapCellName;
		String tTileName;
		
		tTile = aGameTile.getTile ();
		tTileName = tTile.getName ();
		tMapCellName = aMapCell.getName ();
		if (tTileName != GUI.NULL_STRING) {
			if (tMapCellName != GUI.NULL_STRING) {
				if (!tTileName.equals (tMapCellName)) {
					aMapCell.setName (tTileName);
				}
			}
		}
		aMapCell.putTile (tTile, rotation);
	}
	
	/**
	 * Variant Effect Component Builder -- this should be overridden by the subclasses
	 *
	 * @param aComponentType Placeholder for the Item Listener class that will handle the request
	 * @return the EffectComponent that was built
	 *
	 */
	@Override
	public JComponent buildEffectComponent (VariantEffect.ComponentType aComponentType) {
		JComponent tEffectComponent;

		tEffectComponent = buildEffectCheckBox ();

		return tEffectComponent;
	}
}
