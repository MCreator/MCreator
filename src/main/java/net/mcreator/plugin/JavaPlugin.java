/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2012-2020, Pylo
 * Copyright (C) 2020-2022, Pylo, opensource contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package net.mcreator.plugin;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Extend this object to define custom plugin.
 * <p>
 * A fully qualified name to this class name needs to be specified as "javaplugin" field in plugin.json file
 */
public abstract class JavaPlugin implements Comparable<JavaPlugin> {

	protected final Plugin plugin;

	private final EventMap listeners = new EventMap();

	private final Map<String, List<MCREventListener<PluginMessageEvent>>> messageListeners = new ConcurrentHashMap<>();

	private final ExecutorService eventQueue = Executors.newSingleThreadExecutor(new ThreadFactory() {
		@Override public Thread newThread(@Nonnull Runnable runnable) {
			final Logger LOG = LogManager.getLogger("JavaPlugin-LOG-" + plugin.getID());

			Thread thread = new Thread(runnable);
			thread.setName("JavaPlugin-EventQueue-" + plugin.getID());
			thread.setUncaughtExceptionHandler((t, e) -> LOG.error(e));
			return thread;
		}
	});

	// Called by reflection
	public JavaPlugin(Plugin plugin) {
		this.plugin = plugin;
	}

	/**
	 * @return Definition of the plugin this Java plugin belongs to
	 */
	public Plugin getPlugin() {
		return plugin;
	}

	/**
	 * Call this method to add new event listener to the plugin
	 *
	 * @param eventType Class of the event type
	 * @param listener  Listener for the given event
	 */
	public <T extends MCREvent> void addListener(Class<T> eventType, MCREventListener<T> listener) {
		listeners.addEvent(eventType, listener);
	}

	public void addMessageListener(String channel, MCREventListener<PluginMessageEvent> listener) {
		messageListeners.computeIfAbsent(channel, _ -> new CopyOnWriteArrayList<>()).add(listener);
	}

	/**
	 * Messages can not be sent from the plugin constructor, as other plugins are not loaded yet at that point. Send
	 * them from {@link net.mcreator.plugin.events.ApplicationLoadedEvent} or later.
	 *
	 * @return true if at least one plugin listens on the given channel
	 */
	public boolean sendMessage(String channel, @Nullable Object payload) {
		return PluginMessageEvent.send(this, channel, payload);
	}

	/**
	 * Waits for the first reply from other plugins, so it should not be called from the UI thread. Like messages,
	 * requests can not be sent from the plugin constructor. Each plugin handles requests on its single event thread,
	 * so two plugins that request from each other at the same time, or a listener that requests back from the plugin
	 * it is replying to, wait on each other until the timeout.
	 */
	public Optional<Object> requestMessage(String channel, @Nullable Object payload) {
		return PluginMessageEvent.request(this, channel, payload);
	}

	/**
	 * @param timeout How long to wait for each listener, in milliseconds
	 */
	public Optional<Object> requestMessage(String channel, @Nullable Object payload, int timeout) {
		return PluginMessageEvent.request(this, channel, payload, timeout);
	}

	/**
	 * @throws ClassCastException if the reply is not of the given type
	 */
	public <T> Optional<T> requestMessage(String channel, @Nullable Object payload, Class<T> replyType) {
		return PluginMessageEvent.request(this, channel, payload, replyType, PluginMessageEvent.DEFAULT_TIMEOUT);
	}

	EventMap getListeners() {
		return listeners;
	}

	List<MCREventListener<PluginMessageEvent>> getMessageListeners(String channel) {
		return messageListeners.getOrDefault(channel, List.of());
	}

	ExecutorService getEventQueue() {
		return eventQueue;
	}

	@Override public int compareTo(@Nonnull JavaPlugin o) {
		return o.plugin.compareTo(plugin);
	}

}
