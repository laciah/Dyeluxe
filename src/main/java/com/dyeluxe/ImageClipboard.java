package com.dyeluxe;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.lwjgl.sdl.SDLClipboard;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDL_ClipboardCleanupCallback;
import org.lwjgl.sdl.SDL_ClipboardDataCallback;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class ImageClipboard {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");
	private static final int HEAD = 54;
	private static final Map<Long, ByteBuffer> HELD = new ConcurrentHashMap<>();
	private static SDL_ClipboardDataCallback give;
	private static SDL_ClipboardCleanupCallback drop;

	private ImageClipboard() {}

	static boolean set(String type, byte[] bytes) {
		if (give == null) {
			give = SDL_ClipboardDataCallback.create((held, mime, size) -> {
				ByteBuffer data = HELD.get(held);
				MemoryUtil.memPutAddress(size, data == null ? 0 : data.capacity());
				return data == null ? 0 : held;
			});
			drop = SDL_ClipboardCleanupCallback.create(held -> {
				ByteBuffer data = HELD.remove(held);
				if (data != null) MemoryUtil.memFree(data);
			});
		}
		ByteBuffer data = MemoryUtil.memAlloc(bytes.length);
		data.put(0, bytes);
		long at = MemoryUtil.memAddress0(data);
		HELD.put(at, data);
		try (MemoryStack stack = MemoryStack.stackPush()) {
			boolean ok = SDLClipboard.SDL_SetClipboardData(give, drop, at, stack.pointers(stack.ASCII(type)));
			if (!ok) LOGGER.warn("[Dyeluxe] Could not copy the screenshot: {}", SDLError.SDL_GetError());
			return ok;
		}
	}

	static byte[] bmp(int w, int h, int[] argb) {
		int row = (w * 3 + 3) / 4 * 4;
		ByteBuffer out = ByteBuffer.allocate(HEAD + row * h).order(ByteOrder.LITTLE_ENDIAN);
		out.put((byte) 'B').put((byte) 'M').putInt(out.capacity()).putInt(0).putInt(HEAD);
		out.putInt(40).putInt(w).putInt(h).putShort((short) 1).putShort((short) 24).putInt(0).putInt(row * h).putInt(0).putInt(0).putInt(0).putInt(0);
		for (int y = 0; y < h; y++) {
			out.position(HEAD + y * row);
			for (int x = 0; x < w; x++) {
				int c = argb[(h - 1 - y) * w + x];
				out.put((byte) c).put((byte) (c >> 8)).put((byte) (c >> 16));
			}
		}
		return out.array();
	}
}
