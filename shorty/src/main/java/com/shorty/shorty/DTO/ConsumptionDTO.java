package com.shorty.shorty.DTO;
public class ConsumptionDTO {

	private final boolean consumed;
	private final double remainingTokens;

	public ConsumptionDTO(boolean consumed, double remainingTokens) {
		this.consumed = consumed;
		this.remainingTokens = remainingTokens;
	}

	public static ConsumptionDTO consumed(double remainingTokens) {
		return new ConsumptionDTO(true, remainingTokens);
	}

	public static ConsumptionDTO rejected() {
		return new ConsumptionDTO(false, 0);
	}

	public boolean isConsumed() {
		return consumed;
	}

	public double getRemainingTokens() {
		return remainingTokens;
	}
}
