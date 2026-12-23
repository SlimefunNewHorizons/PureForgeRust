package com.chagui68.rustcore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraftforge.eventbus.api.BusBuilder;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import org.junit.jupiter.api.Test;

/** Runs against the event bus of Forge itself. */
class EventListsTest {
	public static class Ping extends Event {
	}

	public static class LoudPing extends Ping {
	}

	private final List<String> heard = new ArrayList<>();

	@Test
	void listenersKeepWorking() throws Throwable {
		IEventBus mod = BusBuilder.builder().build();
		IEventBus other = BusBuilder.builder().build();
		listen(mod, EventPriority.LOW, Ping.class, "before");
		assertHeard(mod, "before");

		// Newer builds of Forge make no empty lists.
		boolean manyEmptyLists = Class.forName("net.minecraftforge.eventbus.ListenerList$ListenerListInst")
				.getDeclaredField("priorities").getType() == ArrayList.class;
		assertEquals(manyEmptyLists, EventLists.pack() > 0);
		assertEquals(0, EventLists.pack());

		assertHeard(mod, "before");
		assertHeard(other);
		Consumer<Ping> normal = listen(mod, EventPriority.NORMAL, Ping.class, "normal");
		listen(mod, EventPriority.HIGHEST, LoudPing.class, "loud");
		listen(other, EventPriority.HIGH, Ping.class, "other");
		assertHeard(mod, "loud", "normal", "before");
		assertHeard(other, "other");

		EventLists.pack();
		mod.unregister(normal);
		assertHeard(mod, "loud", "before");
		listen(mod, EventPriority.LOWEST, Ping.class, "after");
		assertHeard(mod, "loud", "before", "after");
		assertHeard(other, "other");
	}

	private <T extends Event> Consumer<T> listen(IEventBus bus, EventPriority priority, Class<T> event, String name) {
		Consumer<T> listener = ping -> heard.add(name);
		bus.addListener(priority, false, event, listener);
		return listener;
	}

	private void assertHeard(IEventBus bus, String... names) {
		heard.clear();
		bus.post(new LoudPing());
		assertEquals(List.of(names), heard);
	}
}
