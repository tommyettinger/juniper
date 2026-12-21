/*
 * Copyright (c) 2022-2026 See AUTHORS file.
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

package com.github.tommyettinger.random.experimental;

import com.github.tommyettinger.digital.BitConversion;
import com.github.tommyettinger.random.Enhanced32Random;

import java.math.BigInteger;

/**
 * Like {@link com.github.tommyettinger.random.TriMixRandom} but 32-bit.
 * <br>
 * This generator natively generates 32-bit results, and has three 32-bit states. It has the maximum period for a
 * generator with its state size, at (2 to the 96) exactly. All int values are valid for each state.
 * <br>
 * This passes 256TB of PractRand with no anomalies. It passes ICE and IICE tests from the second frame. That means this
 * can be used as a hashing function of 2 int inputs, and probably 3, if one output is discarded first.
 * <br>
 * This generator is probably not very fast, but really, who even knows on web targets... Every browser, JS engine, OS
 * difference, and so on can affect performance. Its period is good enough for just about anything a browser might be
 * expected to do, at 2 to the 96.
 */
public class Coop32Random extends Enhanced32Random {

	/**
	 * The first (counter) state; can be any int except 0.
	 */
	protected int stateA;
	/**
	 * The second (dependent counter) state; can be any int.
	 */
	protected int stateB;
	/**
	 * The third (dependent counter) state; can be any int.
	 */
	protected int stateC;

	/**
	 * Creates a new Coop32Random with a random state.
	 */
	public Coop32Random() {
		super();
		stateA = Enhanced32Random.intSeedFromMath();
		stateB = Enhanced32Random.intSeedFromMath();
		stateC = Enhanced32Random.intSeedFromMath();
	}

	/**
	 * Creates a new Coop32Random with the given seed; all {@code long} values are permitted.
	 * The seed will be passed to {@link #setSeed(long)} to attempt to adequately distribute the seed randomly.
	 *
	 * @param seed any {@code long} value
	 */
	public Coop32Random(long seed) {
		super(seed);
		setSeed(seed);
	}

	/**
	 * Creates a new Coop32Random with the given three states; all {@code int} values are permitted.
	 *
	 * @param stateA any {@code int} value
	 * @param stateB any {@code int} value
	 * @param stateC any {@code int} value
	 */
	public Coop32Random(int stateA, int stateB, int stateC) {
		super(stateA);
		this.stateA = stateA;
		this.stateB = stateB;
		this.stateC = stateC;
	}

	@Override
	public String getTag() {
		return "Co3R";
	}

	/**
	 * Returned by {@link #getMinimumPeriod()}.
	 *
	 * @see #getMinimumPeriod()
	 */
	private static final BigInteger MINIMUM_PERIOD = new BigInteger("1000000000000000000000000", 16);

	/**
	 * (2 to the 96).
	 *
	 * @return (2 to the 96)
	 */
	@Override
	public BigInteger getMinimumPeriod() {
		return MINIMUM_PERIOD;
	}

	/**
	 * This generator has 3 {@code int} states, so this returns 3.
	 *
	 * @return 3 (three)
	 */
	@Override
	public int getStateCount() {
		return 3;
	}

	/**
	 * Coop32Random mainly generates int values.
	 *
	 * @return true
	 */
	@Override
	public boolean mainlyGeneratesInt() {
		return true;
	}

	/**
	 * Gets the state determined by {@code selection}, as-is. The value for selection should be
	 * 0, 1, or 2; if it is any other value this gets stateC as if 2 was given.
	 *
	 * @param selection used to select which state variable to get; generally 0, 1, or 2
	 * @return the value of the selected state, treated as long but internally an int
	 */
	@Override
	public long getSelectedState(int selection) {
		switch (selection) {
			case 0:
				return stateA;
			case 1:
				return stateB;
			default:
				return stateC;
		}
	}

	/**
	 * Sets one of the states, determined by {@code selection}, to {@code value}, cast to int.
	 * Selections 0 refers to stateA, 1 refers to stateB, and 2 refers to stateC; if the selection is anything
	 * else, this treats it as 2 and sets stateC.
	 *
	 * @param selection used to select which state variable to set; generally 0, 1, or 2
	 * @param value     the value to use for the selected state, which will be cast to int
	 */
	@Override
	public void setSelectedState(int selection, long value) {

		switch (selection) {
			case 0:
				stateA = (int) value;
				break;
			case 1:
				stateB = (int) value;
				break;
			default:
				stateC = (int) value;
		}
	}

	public void setSelectedState(int selection, int value) {

		switch (selection) {
			case 0:
				stateA = value;
				break;
			case 1:
				stateB = value;
				break;
			default:
				stateC = value;
		}
	}

	/**
	 * This initializes all states of the generator to random values based on the given seed.
	 * (2 to the 64) possible initial generator states can be produced here.
	 *
	 * @param seed the initial seed; may be any long
	 */
	@Override
	public void setSeed(long seed) {
		stateA = (int) (seed >>> 32);
		stateB = (int) (seed >>> 48);
		stateC = (int) seed;
	}

	public int getStateA() {
		return stateA;
	}

	/**
	 * Sets the first (counter) part of the state.
	 *
	 * @param stateA can be any int
	 */
	public void setStateA(long stateA) {
		this.stateA = (int) stateA;
	}

	public int getStateB() {
		return stateB;
	}

	/**
	 * Sets the second (dependent counter) part of the state.
	 *
	 * @param stateB can be any int
	 */
	public void setStateB(long stateB) {
		this.stateB = (int) stateB;
	}

	public int getStateC() {
		return stateC;
	}

	/**
	 * Sets the third (dependent counter) part of the state.
	 *
	 * @param stateC can be any int
	 */
	public void setStateC(long stateC) {
		this.stateC = (int) stateC;
	}

	/**
	 * Sets the state completely to the given three state variables.
	 * This is the same as calling {@link #setStateA(long)}, {@link #setStateB(long)}, and {@link #setStateC(long)},
	 * as a group.
	 *
	 * @param stateA the first state; can be any int
	 * @param stateB the second state; can be any int
	 * @param stateC the third state; can be any int
	 */
	@Override
	public void setState(long stateA, long stateB, long stateC) {
		this.stateA = (int) stateA;
		this.stateB = (int) stateB;
		this.stateC = (int) stateC;
	}

	@Override
	public long nextLong() {
		return (long) nextInt() << 32 ^ nextInt();
	}

	@Override
	public int nextInt() {
		final int a = BitConversion.imul(stateA ^ stateA >> 15, 111111111);
		final int b = BitConversion.imul(stateB ^ stateB >> 14, 333333333);
		final int c = BitConversion.imul(stateC ^ stateC >> 13, 555555555);
		stateA = stateA + 777777777 | 0;
		stateB = stateB + a + BitConversion.countLeadingZeros(a) | 0;
		stateC = stateC + b + BitConversion.countLeadingZeros(a & b) | 0;
		return a + b + c | 0;
	}

	@Override
	public int previousInt() {
		stateA = stateA - 777777777 | 0;
		final int a = BitConversion.imul(stateA ^ stateA >> 15, 111111111);
		stateB = stateB - a - BitConversion.countLeadingZeros(a) | 0;
		final int b = BitConversion.imul(stateB ^ stateB >> 14, 333333333);
		stateC = stateC - b - BitConversion.countLeadingZeros(a & b) | 0;
		final int c = BitConversion.imul(stateC ^ stateC >> 13, 555555555);
		return a + b + c | 0;
	}

	@Override
	public int next(int bits) {
		final int a = BitConversion.imul(stateA ^ stateA >> 15, 111111111);
		final int b = BitConversion.imul(stateB ^ stateB >> 14, 333333333);
		final int c = BitConversion.imul(stateC ^ stateC >> 13, 555555555);
		stateA = stateA + 777777777 | 0;
		stateB = stateB + a + BitConversion.countLeadingZeros(a) | 0;
		stateC = stateC + b + BitConversion.countLeadingZeros(a & b) | 0;
		return (a + b + c) >>> -bits;
	}

	@Override
	public long previousLong() {
		return previousInt() ^ (long) previousInt() << 32;
	}

	@Override
	public Coop32Random copy() {
		return new Coop32Random(stateA, stateB, stateC);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;

		Coop32Random that = (Coop32Random) o;

		if (stateA != that.stateA) return false;
		if (stateB != that.stateB) return false;
		return stateC == that.stateC;
	}

	public String toString() {
		return "Coop32Random{" + "stateA=" + (stateA) + ", stateB=" + (stateB) + ", stateC=" + (stateC) + "}";
	}

//	public static void main(String[] args) {
//		Coop32Random random = new Coop32Random(1L);
//		{
//			int n0 = random.nextInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			int n1 = random.nextInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			int n2 = random.nextInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			int n3 = random.nextInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			int n4 = random.nextInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			int n5 = random.nextInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			System.out.println("Going back...");
//			int p5 = random.previousInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			int p4 = random.previousInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			int p3 = random.previousInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			int p2 = random.previousInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			int p1 = random.previousInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			int p0 = random.previousInt(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			System.out.println(n0 == p0);
//			System.out.println(n1 == p1);
//			System.out.println(n2 == p2);
//			System.out.println(n3 == p3);
//			System.out.println(n4 == p4);
//			System.out.println(n5 == p5);
//			System.out.printf("%08X vs. %08X\n", p0, n0);
//			System.out.printf("%08X vs. %08X\n", p1, n1);
//			System.out.printf("%08X vs. %08X\n", p2, n2);
//			System.out.printf("%08X vs. %08X\n", p3, n3);
//			System.out.printf("%08X vs. %08X\n", p4, n4);
//			System.out.printf("%08X vs. %08X\n", p5, n5);
//		}
//		random.setSeed(1L);
//		{
//			long n0 = random.nextLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			long n1 = random.nextLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			long n2 = random.nextLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			long n3 = random.nextLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			long n4 = random.nextLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			long n5 = random.nextLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			System.out.println("Going back...");
//			long p5 = random.previousLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			long p4 = random.previousLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			long p3 = random.previousLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			long p2 = random.previousLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			long p1 = random.previousLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			long p0 = random.previousLong(); System.out.printf("a: 0x%08X, b: 0x%08X, c: 0x%08X\n", random.stateA, random.stateB, random.stateC);
//			System.out.println(n0 == p0);
//			System.out.println(n1 == p1);
//			System.out.println(n2 == p2);
//			System.out.println(n3 == p3);
//			System.out.println(n4 == p4);
//			System.out.println(n5 == p5);
//			System.out.printf("%016X vs. %016X\n", p0, n0);
//			System.out.printf("%016X vs. %016X\n", p1, n1);
//			System.out.printf("%016X vs. %016X\n", p2, n2);
//			System.out.printf("%016X vs. %016X\n", p3, n3);
//			System.out.printf("%016X vs. %016X\n", p4, n4);
//			System.out.printf("%016X vs. %016X\n", p5, n5);
//		}
//	}
}
