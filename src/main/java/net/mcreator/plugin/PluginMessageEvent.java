/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2012-2020, Pylo
 * Copyright (C) 2020-2026, Pylo, opensource contributors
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
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

/**
 * <p>A message sent over a named channel to Java plugins listening on that channel, either by another plugin or by
 * MCreator itself. Channel names should be prefixed with the ID of the plugin that defines the channel.</p>
 * <p>Classes of one plugin are not visible to other plugins, so the payload and the reply should only use types
 * from Java or MCreator itself.</p>
 * <p>Messages can only be sent after all plugins are loaded, so plugins should not send them from their constructor,
 * but from {@link net.mcreator.plugin.events.ApplicationLoadedEvent} or later.</p>
 * <p>Example of a plugin with ID {@code provider} that listens on a channel and replies to requests:</p>
 * <pre>{@code
 * addMessageListener("provider:greeting", message -> {
 *     LOG.info("Got {} from {}", message.getPayload(String.class), message.getSender());
 *     message.reply("Hello back"); // only used if the message is a request
 * });
 * }</pre>
 * <p>Example of another plugin that sends a message and a request on that channel:</p>
 * <pre>{@code
 * addListener(ApplicationLoadedEvent.class, event -> {
 *     sendMessage("provider:greeting", "Hello");
 *     Optional<String> reply = requestMessage("provider:greeting", "Hello", String.class);
 * });
 * }</pre>
 */
public final class PluginMessageEvent extends MCREvent {

	private static final Logger LOG = LogManager.getLogger(PluginMessageEvent.class);

	public static final String SENDER_MCREATOR = "mcreator";

	static final int DEFAULT_TIMEOUT = 10000;

	private final String sender;
	private final String channel;
	@Nullable private final Object payload;

	private final boolean request;
	private final int timeout;

	@Nullable private volatile Object reply = null;

	PluginMessageEvent(String sender, String channel, @Nullable Object payload, boolean request, int timeout) {
		this.sender = sender;
		this.channel = channel;
		this.payload = payload;
		this.request = request;
		this.timeout = timeout;
	}

	public static boolean send(String channel, @Nullable Object payload) {
		return send(null, channel, payload);
	}

	public static Optional<Object> request(String channel, @Nullable Object payload) {
		return request(null, channel, payload, DEFAULT_TIMEOUT);
	}

	public static Optional<Object> request(String channel, @Nullable Object payload, int timeout) {
		return request(null, channel, payload, timeout);
	}

	/**
	 * @throws ClassCastException if the reply is not of the given type
	 */
	public static <T> Optional<T> request(String channel, @Nullable Object payload, Class<T> replyType) {
		return request(null, channel, payload, replyType, DEFAULT_TIMEOUT);
	}

	static boolean send(@Nullable JavaPlugin senderPlugin, String channel, @Nullable Object payload) {
		if (!canSend(senderPlugin, channel))
			return false;

		return dispatch(PluginLoader.INSTANCE.getJavaPlugins(), senderPlugin,
				new PluginMessageEvent(senderID(senderPlugin), channel, payload, false, 0));
	}

	static Optional<Object> request(@Nullable JavaPlugin senderPlugin, String channel, @Nullable Object payload) {
		return request(senderPlugin, channel, payload, DEFAULT_TIMEOUT);
	}

	static Optional<Object> request(@Nullable JavaPlugin senderPlugin, String channel, @Nullable Object payload,
			int timeout) {
		return request(senderPlugin, channel, payload, Object.class, timeout);
	}

	static <T> Optional<T> request(@Nullable JavaPlugin senderPlugin, String channel, @Nullable Object payload,
			Class<T> replyType, int timeout) {
		if (!canSend(senderPlugin, channel))
			return Optional.empty();

		PluginMessageEvent message = new PluginMessageEvent(senderID(senderPlugin), channel, payload, true, timeout);
		boolean delivered = dispatch(PluginLoader.INSTANCE.getJavaPlugins(), senderPlugin, message);
		if (message.reply == null) {
			if (delivered)
				LOG.debug("No plugin replied to the request from {} on channel {}", message.sender, channel);
			else
				LOG.debug("No plugin listens for the request from {} on channel {}", message.sender, channel);
		}
		return Optional.ofNullable(message.cast("Reply", message.reply, replyType));
	}

	// Plugins that are still being loaded can not send messages, as not all listeners are registered at that point
	private static boolean canSend(@Nullable JavaPlugin senderPlugin, String channel) {
		if (PluginLoader.INSTANCE == null || (senderPlugin != null && !PluginLoader.INSTANCE.getJavaPlugins()
				.contains(senderPlugin))) {
			LOG.warn("Message from {} on channel {} was sent before plugins were loaded, ignoring it",
					senderID(senderPlugin), channel);
			return false;
		}
		return true;
	}

	private static String senderID(@Nullable JavaPlugin senderPlugin) {
		return senderPlugin == null ? SENDER_MCREATOR : senderPlugin.getPlugin().getID();
	}

	// The sender plugin does not receive its own messages, requests stop at the first listener that replies
	static boolean dispatch(Collection<JavaPlugin> javaPlugins, @Nullable JavaPlugin senderPlugin,
			PluginMessageEvent message) {
		boolean delivered = false;
		for (JavaPlugin javaPlugin : javaPlugins) {
			if (javaPlugin == senderPlugin)
				continue;

			for (MCREventListener<PluginMessageEvent> listener : javaPlugin.getMessageListeners(message.channel)) {
				delivered = true;
				MCREvent.dispatch(javaPlugin, listener, message);
				if (message.request && message.reply != null)
					return true;
			}
		}
		return delivered;
	}

	/**
	 * @return ID of the plugin that sent the message, or {@link #SENDER_MCREATOR} if it was sent by MCreator
	 */
	public String getSender() {
		return sender;
	}

	public String getChannel() {
		return channel;
	}

	@Nullable public Object getPayload() {
		return payload;
	}

	/**
	 * @throws ClassCastException if the payload is not of the given type
	 */
	@Nullable public <T> T getPayload(Class<T> type) {
		return cast("Payload", payload, type);
	}

	// Explains failed casts, as two plugins can each have their own class with the same name
	@Nullable <T> T cast(String what, @Nullable Object object, Class<T> type) {
		if (object == null || type.isInstance(object))
			return type.cast(object);

		Class<?> actual = object.getClass();
		String message = what + " of plugin message on channel " + channel + " is " + describe(actual) + ", not "
				+ describe(type);
		if (actual.getName().equals(type.getName()))
			message += ". These are two separate copies of the same class";
		if (actual.getClassLoader() instanceof DynamicURLClassLoader)
			message += ". Classes of one plugin are not visible to other plugins, use types from Java or MCreator";
		throw new ClassCastException(message);
	}

	private static String describe(Class<?> type) {
		ClassLoader classLoader = type.getClassLoader();
		return type.getName() + " (" + (classLoader == null ? "Java" : classLoader.getName()) + ")";
	}

	public boolean isRequest() {
		return request;
	}

	/**
	 * Replies to a request, only the first reply is used
	 *
	 * @return false if the message is not a request or was already replied to
	 */
	public synchronized boolean reply(@Nonnull Object reply) {
		Objects.requireNonNull(reply);
		if (!request || this.reply != null)
			return false;
		this.reply = reply;
		return true;
	}

	@Nullable Object getReply() {
		return reply;
	}

	@Override protected boolean isSynchronous() {
		return request;
	}

	@Override protected int getTimeout() {
		return timeout;
	}

}
