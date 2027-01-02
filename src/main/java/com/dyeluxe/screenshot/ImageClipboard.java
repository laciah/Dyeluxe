package com.dyeluxe.screenshot;

import com.dyeluxe.Dyeluxe;
import org.lwjgl.sdl.SDLClipboard;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDL_ClipboardCleanupCallback;
import org.lwjgl.sdl.SDL_ClipboardDataCallback;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class ImageClipboard {
	private static final Map<Long, ByteBuffer> HELD = new ConcurrentHashMap<>();
	private static SDL_ClipboardDataCallback give;
	private static SDL_ClipboardCleanupCallback drop;

	private ImageClipboard() {}

	static boolean set(String type, byte[] bytes) {
		if (give == null) createCallbacks();
		ByteBuffer data = MemoryUtil.memAlloc(bytes.length);
		data.put(0, bytes);
		long address = MemoryUtil.memAddress0(data);
		HELD.put(address, data);
		try (MemoryStack stack = MemoryStack.stackPush()) {
			boolean copied = SDLClipboard.SDL_SetClipboardData(give, drop, address, stack.pointers(stack.ASCII(type)));
			if (!copied) Dyeluxe.LOGGER.warn("[Dyeluxe] Could not copy the screenshot: {}", SDLError.SDL_GetError());
			return copied;
		}
	}

	private static void createCallbacks() {
		give = SDL_ClipboardDataCallback.create((address, type, size) -> {
			ByteBuffer data = HELD.get(address);
			MemoryUtil.memPutAddress(size, data == null ? 0 : data.capacity());
			return data == null ? 0 : address;
		});
		drop = SDL_ClipboardCleanupCallback.create(address -> {
			ByteBuffer data = HELD.remove(address);
			if (data != null) MemoryUtil.memFree(data);
		});
	}
}
