package amidst.gui.main.menu;

import java.util.function.BiConsumer;
import java.util.function.IntPredicate;

import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JMenu;

import amidst.AmidstSettings;
import amidst.ResourceLoader;
import amidst.documentation.AmidstThread;
import amidst.documentation.CalledOnlyBy;
import amidst.documentation.NotThreadSafe;
import amidst.fragment.layer.LayerIds;
import amidst.gui.main.viewer.ViewerFacade;
import amidst.mojangapi.world.Dimension;
import amidst.settings.Setting;

@NotThreadSafe
public class LayersMenu {
	private final JMenu menu;
	private final AmidstSettings settings;
	private final Setting<Dimension> dimensionSetting;
	private IntPredicate hasLayer;
	private BiConsumer<Dimension, Dimension> changeDimension;

	@CalledOnlyBy(AmidstThread.EDT)
	public LayersMenu(JMenu menu, AmidstSettings settings) {
		this.menu = menu;
		this.settings = settings;
		this.dimensionSetting = settings.dimension.withListener((previous, next) -> {
			changeDimension.accept(previous, next);
			createMenu(next);
		});
	}

	@CalledOnlyBy(AmidstThread.EDT)
	public void init(ViewerFacade viewer) {
		if (viewer == null) {
			disable();
		} else {
			init(viewer::hasLayer, viewer::changeDimension);
		}
	}

	void init(IntPredicate hasLayer, BiConsumer<Dimension, Dimension> changeDimension) {
		this.hasLayer = hasLayer;
		this.changeDimension = changeDimension;
		Dimension selected = dimensionSetting.get();
		if ((selected == Dimension.NETHER && !hasLayer.test(LayerIds.NETHER_BIOMES))
				|| (selected == Dimension.END && !hasLayer.test(LayerIds.END_ISLANDS))) {
			settings.dimension.set(Dimension.OVERWORLD);
		}
		createMenu(dimensionSetting.get());
	}

	private void createMenu(Dimension dimension) {
		menu.removeAll();
		menu.setEnabled(true);
		Menus.checkbox(menu, settings.showGrid, "Grid", getIcon("grid.png"), MenuShortcuts.SHOW_GRID);
		if (dimension != Dimension.NETHER) {
			Menus.checkbox(menu, settings.showPlayers, "Player Icons", getIcon("player.png"), MenuShortcuts.SHOW_PLAYERS);
		}
		if (hasLayer.test(LayerIds.END_ISLANDS)) {
			menu.addSeparator();
			ButtonGroup group = new ButtonGroup();
			Menus.radio(menu, dimensionSetting, group, Dimension.OVERWORLD, MenuShortcuts.DISPLAY_DIMENSION_OVERWORLD);
			Menus.radio(menu, dimensionSetting, group, Dimension.END, MenuShortcuts.DISPLAY_DIMENSION_END);
			if (hasLayer.test(LayerIds.NETHER_BIOMES)) {
				Menus.radio(menu, dimensionSetting, group, Dimension.NETHER, MenuShortcuts.DISPLAY_DIMENSION_NETHER);
			}
		}
		menu.addSeparator();
		switch (dimension) {
		case OVERWORLD:
			createOverworldLayers();
			break;
		case NETHER:
			layer(LayerIds.NETHER_FOSSILS, settings.showNetherFossils, "Nether Fossil Icons", getIcon("nether_fossil.png"), MenuShortcuts.SHOW_NETHER_FOSSILS);
			layer(LayerIds.NETHER_FORTRESSES, settings.showNetherFortresses, "Nether Fortress Icons", getIcon("nether_fortress.png"), MenuShortcuts.SHOW_NETHER_FEATURES);
			layer(LayerIds.NETHER_BASTIONS, settings.showBastionRemnants, "Bastion Remnant Icons", getIcon("bastion_remnant.png"), MenuShortcuts.SHOW_BASTION_REMNANTS);
			layer(LayerIds.NETHER_PORTALS, settings.showRuinedPortals, "Ruined Portal Icons", getIcon("ruined_portal.png"), MenuShortcuts.SHOW_RUINED_PORTALS);
			break;
		case END:
			layer(LayerIds.END_CITY, settings.showEndCities, "End City Icons", getIcon("end_city.png"), MenuShortcuts.SHOW_END_CITIES);
			break;
		}
	}

	private void createOverworldLayers() {
		layer(LayerIds.SLIME, settings.showSlimeChunks, "Slime Chunks", getIcon("slime.png"), MenuShortcuts.SHOW_SLIME_CHUNKS);
		layer(LayerIds.SPAWN, settings.showSpawn, "Spawn Location Icon", getIcon("spawn.png"), MenuShortcuts.SHOW_WORLD_SPAWN);
		layer(LayerIds.STRONGHOLD, settings.showStrongholds, "Stronghold Icons", getIcon("stronghold.png"), MenuShortcuts.SHOW_STRONGHOLDS);
		layer(LayerIds.VILLAGE, settings.showVillages, "Village/Outpost Icons", getIcon("village.png"), MenuShortcuts.SHOW_VILLAGES);
		layer(LayerIds.TEMPLE, settings.showTemples, "Temple/Witch Hut Icons", getIcon("desert.png"), MenuShortcuts.SHOW_TEMPLES);
		layer(LayerIds.MINESHAFT, settings.showMineshafts, "Mineshaft Icons", getIcon("mineshaft.png"), MenuShortcuts.SHOW_MINESHAFTS);
		layer(LayerIds.OCEAN_MONUMENT, settings.showOceanMonuments, "Ocean Monument Icons", getIcon("ocean_monument.png"), MenuShortcuts.SHOW_OCEAN_MONUMENTS);
		layer(LayerIds.WOODLAND_MANSION, settings.showWoodlandMansions, "Woodland Mansion Icons", getIcon("woodland_mansion.png"), MenuShortcuts.SHOW_WOODLAND_MANSIONS);
		layer(LayerIds.OCEAN_FEATURES, settings.showOceanFeatures, "Ocean Features Icons", getIcon("shipwreck.png"), MenuShortcuts.SHOW_OCEAN_FEATURES);
		layer(LayerIds.NETHER_FEATURES, settings.showNetherFortresses, "Nether Features Icons", getIcon("nether_fortress.png"), MenuShortcuts.SHOW_NETHER_FEATURES);
		layer(LayerIds.BASTION_REMNANTS, settings.showBastionRemnants, "Bastion Remnant Icons", getIcon("bastion_remnant.png"), MenuShortcuts.SHOW_BASTION_REMNANTS);
		layer(LayerIds.RUINED_PORTALS, settings.showRuinedPortals, "Ruined Portal Icons", getIcon("ruined_portal.png"), MenuShortcuts.SHOW_RUINED_PORTALS);
		layer(LayerIds.ANCIENT_CITIES, settings.showAncientCities, "Ancient City Icons", getIcon("ancient_city.png"), MenuShortcuts.SHOW_ANCIENT_CITIES);
		layer(LayerIds.TRIAL_CHAMBERS, settings.showTrialChambers, "Trial Chambers Icons", getIcon("trial_chambers.png"), MenuShortcuts.SHOW_TRIAL_CHAMBERS);
		layer(LayerIds.TRAIL_RUINS, settings.showTrailRuins, "Trail Ruins Icons", getIcon("trail_ruins.png"), MenuShortcuts.SHOW_TRAIL_RUINS);
		layer(LayerIds.ABANDONED_CAMPS, settings.showAbandonedCamps, "Abandoned Camp Icons", getIcon("abandoned_camp.png"), MenuShortcuts.SHOW_ABANDONED_CAMPS);
	}

	private void layer(int id, Setting<Boolean> setting, String label, ImageIcon icon, MenuShortcut shortcut) {
		if (hasLayer.test(id)) {
			Menus.checkbox(menu, setting, label, icon, shortcut);
		}
	}

	@CalledOnlyBy(AmidstThread.EDT)
	public void disable() {
		hasLayer = null;
		changeDimension = null;
		menu.removeAll();
		menu.setEnabled(false);
	}

	@CalledOnlyBy(AmidstThread.EDT)
	private ImageIcon getIcon(String icon) {
		return new ImageIcon(ResourceLoader.getImage("/amidst/gui/main/icon/" + icon));
	}
}
