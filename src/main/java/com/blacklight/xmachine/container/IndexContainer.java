package com.blacklight.xmachine.container;

import com.blacklight.xmachine.fundamentals.XObject;
import java.util.Map;

public final class IndexContainer {

	// Private enum remains the source of truth for Key/Letter mapping
	private enum IndexEnum {
		PROGRAM_INDEX('P', "wf:index:PROGRAM"),
		STATE_INDEX('S', "wf:index:STATE"),
		TRANSITION_INDEX('T', "wf:index:TRANSITION"),
		ACTION_INDEX('A', "wf:index:ACTION"),
		EVENT_INDEX('E', "wf:index:EVENT"),
		CONDITION_INDEX('C', "wf:index:CONDITION");

		private final char letter;
		private final String redisKey;

		IndexEnum(char letter, String redisKey) {
			this.letter = letter;
			this.redisKey = redisKey;
		}

		public static IndexEnum find(char letter) {
			for (IndexEnum e : values()) {
				if (e.letter == letter) return e;
			}
			throw new IllegalArgumentException("Unsupported member letter: " + letter);
		}
	}

	private final IIndexContainer provider;
	public static final IndexContainer SINGLETON = new IndexContainer();

	private IndexContainer() {
		// Assuming registry setup remains the same
		provider = RedisContainerRegistry.getInstance().get(RedisIndexContainer.class);
	}

	/**
	 * Public API using the Letter.
	 * It resolves the key internally and passes it to the provider.
	 */
	public void addIndex(char memberLetter, XObject val) {
		IndexEnum index = IndexEnum.find(memberLetter);
		provider.addIndex(index.redisKey, memberLetter, val);
	}

	/**
	 * Logic for Full Update batching.
	 */
	public void addBatch(char memberLetter, Map<Long, XObject> objectMap) {
		if (objectMap == null || objectMap.isEmpty()) {
			return;
		}
		IndexEnum index = IndexEnum.find(memberLetter);
		provider.addBatch(index.redisKey, memberLetter, objectMap);
	}

	/**
	 * Standard retrieval by letter and ID.
	 */
	public XObject getXObject(char memberLetter, long key) {
		IndexEnum index = IndexEnum.find(memberLetter);
		return provider.getXObject(index.redisKey, memberLetter, key);
	}
}