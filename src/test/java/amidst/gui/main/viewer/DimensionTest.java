package amidst.gui.main.viewer;

import org.junit.Assert;
import org.junit.Test;
import amidst.mojangapi.world.Dimension;
import amidst.mojangapi.world.coordinates.CoordinatesInWorld;

public class DimensionTest {
	@Test
	public void netherCenterUsesFloorDivisionAndConvertsBack() {
		CoordinatesInWorld n = ViewerFacade.convertCenter(CoordinatesInWorld.from(-1, 5376), Dimension.OVERWORLD, Dimension.NETHER);
		Assert.assertEquals(CoordinatesInWorld.from(-1, 672), n);
		Assert.assertEquals(CoordinatesInWorld.from(-8, 5376), ViewerFacade.convertCenter(n, Dimension.NETHER, Dimension.OVERWORLD));
	}
}
