package com.shorty.shorty.utils;
import org.springframework.stereotype.Component;
import java.net.NetworkInterface;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Enumeration;

/**
 * Distributed unique ID generator inspired by Twitter's Snowflake algorithm.
 *
 * This class generates unique 64-bit IDs composed of:
 * - 41 bits for timestamp (in milliseconds)
 * - 10 bits for a machine/node ID
 * - 12 bits for a sequence number
 */
@Component
public class SnowflakeIdGenerator {

	private static final int NODE_ID_BITS = 10;
	private static final int SEQUENCE_BITS = 12;

	private static final long MAX_NODE_ID = (1L << NODE_ID_BITS) - 1;
	private static final long MAX_SEQUENCE = (1L << SEQUENCE_BITS) - 1;

	// Custom Epoch (January 1, 2023)
	private static final long CUSTOM_EPOCH = 1672531200000L;

	private final long nodeId;

	private volatile long lastTimestamp = -1L;
	private volatile long sequence = 0L;

	public SnowflakeIdGenerator() {
		this.nodeId = createNodeId();
	}

	/**
	 * Generates the next unique ID. This method is synchronized to ensure thread safety.
	 *
	 * @return The unique 64-bit ID.
	 */
	public synchronized long nextId() {
		long currentTimestamp = timestamp();

		if (currentTimestamp < lastTimestamp) {
			throw new IllegalStateException("Clock moved backwards. Refusing to generate id");
		}

		if (currentTimestamp == lastTimestamp) {
			sequence = (sequence + 1) & MAX_SEQUENCE;
			if (sequence == 0) {
				// Sequence overflow, wait for next millisecond
				currentTimestamp = tilNextMillis(lastTimestamp);
			}
		} else {
			// Reset sequence for new millisecond
			sequence = 0L;
		}

		lastTimestamp = currentTimestamp;

		long id = currentTimestamp << (NODE_ID_BITS + SEQUENCE_BITS)
				| (nodeId << SEQUENCE_BITS)
				| sequence;

		return id;
	}

	private long tilNextMillis(long lastTimestamp) {
		long timestamp = timestamp();
		while (timestamp <= lastTimestamp) {
			timestamp = timestamp();
		}
		return timestamp;
	}

	private long timestamp() {
		return Instant.now().toEpochMilli() - CUSTOM_EPOCH;
	}

	/**
	 * Creates a node ID based on the machine's MAC address to ensure uniqueness.
	 *
	 * @return A unique node ID.
	 */
	private long createNodeId() {
		long nodeId;
		try {
			StringBuilder sb = new StringBuilder();
			Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
			while (networkInterfaces.hasMoreElements()) {
				NetworkInterface networkInterface = networkInterfaces.nextElement();
				byte[] mac = networkInterface.getHardwareAddress();
				if (mac != null) {
					for (byte b : mac) {
						sb.append(String.format("%02X", b));
					}
				}
			}
			nodeId = sb.toString().hashCode();
		} catch (Exception ex) {
			nodeId = (new SecureRandom().nextInt());
		}
		nodeId = nodeId & MAX_NODE_ID;
		return nodeId;
	}
}
