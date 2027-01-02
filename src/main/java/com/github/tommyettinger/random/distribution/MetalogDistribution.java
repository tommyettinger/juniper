/*
 * Copyright (c) 2023 See AUTHORS file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.github.tommyettinger.random.distribution;

import com.github.tommyettinger.random.AceRandom;
import com.github.tommyettinger.random.EnhancedRandom;

/**
 * A three-parameter distribution with infinite range that allows configuration directly from three quantile results,
 * a symmetric percentile triplet (SPT) approach. Here, you provide the result that occurs more often than 10% of
 * samples, the result that occurs more often than 50% of samples, and the result that occurs more often than 90% of
 * samples. This calculates the rest, yielding a single-modal approximation that can skew high or low. Kurtosis cannot
 * be configured with this simpler version of the Metalog distribution, nor can multi-modal distributions.
 * <br>
 * <a href="https://en.wikipedia.org/wiki/Metalog_distribution">See Wikipedia for more</a>.
 */
public class MetalogDistribution extends Distribution {
	public String getTag() {
		return "Metalog";
	}

	@Override
	public MetalogDistribution copy() {
		MetalogDistribution dist = new MetalogDistribution(generator.copy(), 0.05, 0.5, 0.95);
		dist.a1 = a1;
		dist.a2 = a2;
		dist.a3 = a3;
		return dist;
	}

	private double a1;
	private double a2;
	private double a3;

	public double getA1() {
		return a1;
	}

	public double getA2() {
		return a2;
	}

	public double getA3() {
		return a3;
	}

	@Override
	public double getParameterA() {
		return a1;
	}

	@Override
	public double getParameterB() {
		return a2;
	}

	@Override
	public double getParameterC() {
		return a3;
	}

	/**
	 * Uses an {@link AceRandom}, quantiles: 10% 0.05, 50% 0.5, 90% 0.95.
	 */
	public MetalogDistribution() {
		this(new AceRandom(), 0.05, 0.5, 0.95);
	}

	/**
	 * Uses an {@link AceRandom} and the given quantiles for 10%, 50%, and 90%.
	 * If the given quantiles are invalid or infeasible by Metalog's definition, this throws an
	 * {@link IllegalArgumentException}.
	 */
	public MetalogDistribution(double quantile10, double quantile50, double quantile90) {
		this(new AceRandom(), quantile10, quantile50, quantile90);
	}

	/**
	 * Uses the given EnhancedRandom directly. Uses the given quantiles for 10%, 50%, and 90%.
	 * If the given quantiles are invalid or infeasible by Metalog's definition, this throws an
	 * {@link IllegalArgumentException}.
	 */
	public MetalogDistribution(EnhancedRandom generator, double a1, double a2, double a3) {
		this.generator = generator;
		if (!setParameters(a1, a2, a3))
			throw new IllegalArgumentException("Given quantiles are invalid or infeasible.");
	}

	@Override
	public double getMaximum() {
		return Double.POSITIVE_INFINITY;
	}

	@Override
	public double getMean() {
		throw new UnsupportedOperationException("Mean is undefined.");
	}

	@Override
	public double getMedian() {
		return a1;
	}

	@Override
	public double getMinimum() {
		return Double.NEGATIVE_INFINITY;
	}

	@Override
	public double[] getMode() {
		throw new UnsupportedOperationException("Mode is not supported.");
	}

	@Override
	public double getVariance() {
		throw new UnsupportedOperationException("Variance is undefined.");
	}

	/**
	 * Sets all parameters and returns true if they are valid, otherwise leaves parameters unchanged and returns false.
	 *
	 * @param a quantile10; must be finite
	 * @param b quantile50; must be greater than quantile10
	 * @param c quantile90; must be greater than quantile50
	 * @return true if the parameters given are valid and will be used
	 */
	@Override
	public boolean setParameters(double a, double b, double c) {
		if (!Double.isInfinite(a) && !Double.isNaN(a) && a < b && b < c) {
			double r = (b - a) / (c - a);
			if(0.166578 < r && r < 1.0 - 0.166578) {
				double logisticAlpha = Math.log(9.0);
				a1 = b;
				a2 = 0.5 / logisticAlpha * (c - a);
				a3 = 1.25 / logisticAlpha * (1 - r - r) * (c - a);
				return true;
			}
		}
		return false;
	}

	@Override
	public double nextDouble() {
		return sample(generator, a1, a2, a3);
	}

	public static double sample(EnhancedRandom generator, double a1, double a2, double a3) {
		final double y = generator.nextExclusiveDouble();
		final double ln = Math.log(y / (1.0 - y));
		return a1 + a2 * ln + a3 * (y - 0.5) * ln;
	}
}
