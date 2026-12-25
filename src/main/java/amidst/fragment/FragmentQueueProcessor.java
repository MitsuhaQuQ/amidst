package amidst.fragment;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.RejectedExecutionException;

import amidst.documentation.AmidstThread;
import amidst.documentation.CalledByAny;
import amidst.documentation.CalledOnlyBy;
import amidst.documentation.NotThreadSafe;
import amidst.fragment.Fragment.State;
import amidst.logging.AmidstLogger;
import amidst.fragment.layer.LayerManager;
import amidst.mojangapi.world.Dimension;
import amidst.settings.Setting;

@NotThreadSafe
public class FragmentQueueProcessor {
	private final ConcurrentLinkedQueue<Fragment> availableQueue;
	private final ConcurrentLinkedQueue<Fragment> loadingQueue;
	private final ConcurrentLinkedQueue<Fragment> recycleQueue;
	private final FragmentCache cache;
	private final LayerManager layerManager;
	private final ThreadPoolExecutor fragWorkers;
	private final Setting<Dimension> dimensionSetting;

	@CalledByAny
	public FragmentQueueProcessor(
			ConcurrentLinkedQueue<Fragment> availableQueue,
			ConcurrentLinkedQueue<Fragment> loadingQueue,
			ConcurrentLinkedQueue<Fragment> recycleQueue,
			FragmentCache cache,
			LayerManager layerManager,
			ThreadPoolExecutor fragWorkers,
			Setting<Dimension> dimensionSetting) {
		this.availableQueue = availableQueue;
		this.loadingQueue = loadingQueue;
		this.recycleQueue = recycleQueue;
		this.cache = cache;
		this.layerManager = layerManager;
		this.dimensionSetting = dimensionSetting;
		this.fragWorkers = fragWorkers;
	}
	
	/** Finish each batch before changing the visible layers or clearing invalidations.
	 * Workers for the previous dimension must never overwrite the next map. */
	@CalledOnlyBy(AmidstThread.FRAGMENT_LOADER)
	public void processQueues() {
		Dimension dimension = dimensionSetting.get();
		updateLayerManager(dimension);
		processRecycleQueue();
		if (!loadingQueue.isEmpty()) {
			int count = Math.min(fragWorkers.getMaximumPoolSize(), loadingQueue.size());
			CompletableFuture<?>[] workers = new CompletableFuture<?>[count];
			try {
				for (int i = 0; i < count; i++) {
					workers[i] = CompletableFuture.runAsync(() -> loadBatch(dimension), fragWorkers);
				}
				CompletableFuture.allOf(workers).join();
			} catch (RejectedExecutionException e) {
				// The viewer may have been disposed between scheduling two workers.
				if (!fragWorkers.isShutdown()) {
					AmidstLogger.error(e);
				}
				return;
			} catch (CompletionException e) {
				// Keep the scheduled loader alive if a world generator fails.
				AmidstLogger.error(e);
			}
			if (fragWorkers.isShutdown()) {
				return;
			}
		}
		processRecycleQueue();
		if (dimension == dimensionSetting.get()) {
			layerManager.clearInvalidatedLayers();
		}
	}

	@CalledOnlyBy(AmidstThread.FRAGMENT_LOADER)
	private void loadBatch(Dimension dimension) {
		Fragment fragment;
		while (!fragWorkers.isShutdown() && dimension == dimensionSetting.get() && (fragment = loadingQueue.poll()) != null) {
			loadFragment(dimension, fragment);
		}
	}

	@CalledOnlyBy(AmidstThread.FRAGMENT_LOADER)
	private void updateLayerManager(Dimension dimension) {
		if (layerManager.updateAll(dimension)) {
			cache.reloadAll();
		}
	}

	@CalledOnlyBy(AmidstThread.FRAGMENT_LOADER)
	private void processRecycleQueue() {
		Fragment fragment;
		while ((fragment = recycleQueue.poll()) != null) {
			recycleFragment(fragment);
		}
	}

	@CalledOnlyBy(AmidstThread.FRAGMENT_LOADER)
	private void loadFragment(Dimension dimension, Fragment fragment) {
		if (fragment.getState().equals(Fragment.State.LOADED)) {
			layerManager.reloadInvalidated(dimension, fragment);
		} else if (!fragment.getState().equals(Fragment.State.UNINITIALIZED)
				&& !fragment.getAndSetState(Fragment.State.LOADING).equals(Fragment.State.LOADING)) {
			//If it's not loading, set loading and continue. If it is already loading, don't continue.
			layerManager.loadAll(dimension, fragment);
			fragment.setState(State.LOADED);
		}
	}

	@CalledOnlyBy(AmidstThread.FRAGMENT_LOADER)
	private void recycleFragment(Fragment fragment) {
		if (fragment.tryRecycle()) {
			removeFromLoadingQueue(fragment);
			availableQueue.offer(fragment);
		}
	}

	// TODO: Check performance with and without this. It is not needed, since
	// loadFragment checks for isInitialized(). It helps to keep the
	// loadingQueue small, but it costs time to remove fragments from the queue.
	@CalledOnlyBy(AmidstThread.FRAGMENT_LOADER)
	private void removeFromLoadingQueue(Object fragment) {
		while (loadingQueue.remove(fragment)) {
			// noop
		}
	}
}
