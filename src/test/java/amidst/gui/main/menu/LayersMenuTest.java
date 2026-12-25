package amidst.gui.main.menu;

import java.util.HashMap;
import java.util.Map;
import java.util.prefs.AbstractPreferences;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import org.junit.Assert;
import org.junit.Test;
import amidst.AmidstSettings;
import amidst.fragment.layer.LayerIds;
import amidst.mojangapi.world.Dimension;

public class LayersMenuTest {
	private static class MemoryPreferences extends AbstractPreferences {
		private final Map<String, String> data = new HashMap<>();
		MemoryPreferences() { super(null, ""); }
		protected void putSpi(String k, String v) { data.put(k, v); }
		protected String getSpi(String k) { return data.get(k); }
		protected void removeSpi(String k) { data.remove(k); }
		protected void removeNodeSpi() {}
		protected String[] keysSpi() { return data.keySet().toArray(String[]::new); }
		protected String[] childrenNamesSpi() { return new String[0]; }
		protected AbstractPreferences childSpi(String name) { throw new UnsupportedOperationException(); }
		protected void syncSpi() {}
		protected void flushSpi() {}
	}

	private static Map<KeyStroke, JMenuItem> bindings(JMenu menu) {
		Map<KeyStroke, JMenuItem> result = new HashMap<>();
		for (int i = 0; i < menu.getItemCount(); i++) {
			JMenuItem item = menu.getItem(i);
			if (item != null) {
				Assert.assertNotNull(item.getAccelerator());
				Assert.assertNull(item.getText(), result.put(item.getAccelerator(), item));
			}
		}
		return result;
	}

	@Test
	public void shortcutsFollowTheActiveMap() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			AmidstSettings settings = new AmidstSettings(new MemoryPreferences());
			JMenu menu = new JMenu();
			LayersMenu layers = new LayersMenu(menu, settings);
			layers.init(id -> true, (from, to) -> Assert.assertEquals(to, settings.dimension.get()));
			Map<KeyStroke, JMenuItem> overworld = bindings(menu);
			for (int i = 1; i <= 9; i++) {
				Assert.assertTrue(overworld.containsKey(MenuShortcuts.getKeyStroke("menu shift " + i)));
			}
			overworld.get(MenuShortcuts.getKeyStroke("menu 1")).doClick(0);
			Assert.assertTrue(settings.showSlimeChunks.get());
			overworld.get(MenuShortcuts.getKeyStroke("menu shift 2")).doClick(0);
			Assert.assertEquals(Dimension.END, settings.dimension.get());
			bindings(menu).get(MenuShortcuts.getKeyStroke("menu 1")).doClick(0);
			Assert.assertTrue(settings.showEndCities.get());
			Assert.assertTrue(settings.showSlimeChunks.get());
			bindings(menu).get(MenuShortcuts.getKeyStroke("menu shift 3")).doClick(0);
			Assert.assertEquals(Dimension.NETHER, settings.dimension.get());
			Map<KeyStroke, JMenuItem> nether = bindings(menu);
			Assert.assertFalse(nether.containsKey(MenuShortcuts.getKeyStroke("menu 1")));
			for (String key : new String[]{"menu 0", "menu shift 4", "menu shift 5", "menu shift F"}) {
				nether.get(MenuShortcuts.getKeyStroke(key)).doClick(0);
			}
			Assert.assertTrue(settings.showNetherFortresses.get());
			Assert.assertTrue(settings.showNetherFossils.get());
			Assert.assertTrue(settings.showRuinedPortals.get());
			Assert.assertTrue(settings.showBastionRemnants.get());
			layers.init(id -> id < LayerIds.NETHER_BIOMES, (from, to) -> {});
			Assert.assertEquals(Dimension.OVERWORLD, settings.dimension.get());
			Assert.assertFalse(bindings(menu).containsKey(MenuShortcuts.DISPLAY_DIMENSION_NETHER.getKeyStroke()));
		});
	}
}
