package amidst.mojangapi.world;

import amidst.mojangapi.world.icon.producer.WorldIconProducer;

/** Structure layers in Nether blocks, independent of the Overworld projection. */
public record NetherMap(WorldIconProducer<Void> fortresses, WorldIconProducer<Void> bastions,
		WorldIconProducer<Void> portals, WorldIconProducer<Void> fossils) {}
