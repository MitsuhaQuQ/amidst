package amidst.gui.main.viewer.widget;

import java.awt.FontMetrics;
import java.util.List;
import amidst.mojangapi.world.Dimension;
import amidst.settings.Setting;

import amidst.documentation.NotThreadSafe;
import amidst.mojangapi.world.WorldSeed;
import amidst.mojangapi.world.WorldType;

@NotThreadSafe
public class SeedAndWorldTypeWidget extends TextWidget {
	private final String seed;
	private final String type;
	private final Setting<Dimension> dimension;

	public SeedAndWorldTypeWidget(CornerAnchorPoint anchor, WorldSeed worldSeed, WorldType worldType, Setting<Dimension> dimension) {
		super(anchor);
		this.seed = worldSeed.getLabel();
		this.type = "World Type: " + worldType.getName();
		this.dimension = dimension;
	}

	@Override
	protected List<String> updateTextLines() {
		Dimension current = dimension.get();
		return List.of(seed, type, current == Dimension.NETHER ? "Nether (Y = 64)" : current.getDisplayName());
	}

	/**
	 * Add some extra line spacing because the seed and world type are separate
	 * items, rather than multi-line paragraph text.
	 */
	@Override
	protected int getLineSeparationHeight(FontMetrics fontMetrics) {
		return (int) Math.round(super.getLineSeparationHeight(fontMetrics) * 1.2);
	}
}
