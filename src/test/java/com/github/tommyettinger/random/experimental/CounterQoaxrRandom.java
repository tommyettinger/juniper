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

import com.github.tommyettinger.digital.Base;
import com.github.tommyettinger.random.EnhancedRandom;

import java.math.BigInteger;
import java.util.Random;

/**
 * A good generator with 64 bits of state, meant to avoid large "magic numbers." This has a period of 2 to the 64.
 * This changes the state by adding 7777777777777777777L; this is a simple large-increment counter and is full-period.
 * It takes the current state and performs some mixing on it at every call to {@link #nextLong()}. The mixing is a
 * XOR-shift right by 28, then a QOA operation on the currently mixed value, then returning that XOR-shifted right by
 * 27. The QOA operation is {@code s += ((s * s) | 77L);}.
 * <br>
 * Useful traits of this generator are that it has exactly one {@code long} of state, and that all values are
 * permitted for that state.
 * <br>
 * The name CounterQoaxr is an abbreviation of the operations it uses: a counter, Quad (squaring state), OR, Add,
 * XOR-Rotate. The suggested pronunciation is "quack-sir." The QOA operation is a direct descendant of the XQO operation
 * found in <a href="https://github.com/skeeto/hash-prospector/issues/23">this hash-prospector issue</a> by fp64 and
 * Marc B. Reynolds, among others. It is also related to the formula for the nth triangular number,
 * {@code (n + n * n) / 2}, which is a bijection mod n if you can compute it without overflow.
 * <br>
 * This class is an {@link EnhancedRandom} from juniper and is also a JDK {@link Random} as a result.
 * <br>
 * This doesn't randomize the seed when given one with {@link #setSeed(long)}, but the
 * results are decorrelated well for the higher bits even for sequential seeds after one generation. For low bits, such
 * as the even-odd bit, the results are always somewhat non-random. They're still hard to predict given only partial
 * outputs, though.
 * <br>
 * This implements all methods from {@link EnhancedRandom}, including the {@link #skip(long)} method. It
 * implements {@link #previousLong()} without using skip().
 */
public class CounterQoaxrRandom extends EnhancedRandom {

	/**
	 * The only long state variable; can be any {@code long}.
	 */
	public long state;

	/**
	 * Creates a new CounterQoaxrRandom with a random state.
	 */
	public CounterQoaxrRandom() {
		this(EnhancedRandom.seedFromMath());
	}

	/**
	 * Creates a new CounterQoaxrRandom with the given state; all {@code long} values are permitted.
	 *
	 * @param state any {@code long} value
	 */
	public CounterQoaxrRandom(long state) {
		super(state);
		this.state = state;
	}

	@Override
	public String getTag() {
		return "QxrR";
	}

	/**
	 * Returned by {@link #getMinimumPeriod()}.
	 *
	 * @see #getMinimumPeriod()
	 */
	private static final BigInteger MINIMUM_PERIOD = new BigInteger("10000000000000000", 16);

	/**
	 * 2 to the 64.
	 *
	 * @return 2 to the 64
	 */
	@Override
	public BigInteger getMinimumPeriod() {
		return MINIMUM_PERIOD;
	}

	/**
	 * This has one long state.
	 *
	 * @return 1 (one)
	 */
	@Override
	public int getStateCount() {
		return 1;
	}

	/**
	 * Gets the only state, which can be any long value.
	 *
	 * @param selection ignored; this always returns the same, only state
	 * @return the only state's exact value
	 */
	@Override
	public long getSelectedState(int selection) {
		return state;
	}

	/**
	 * Sets the only state, which can be given any long value. The selection
	 * can be anything and is ignored.
	 *
	 * @param selection ignored; this always sets the same, only state
	 * @param value     the exact value to use for the state; all longs are valid
	 */
	@Override
	public void setSelectedState(int selection, long value) {
		state = value;
	}

	/**
	 * Sets the only state, which can be given any long value; this seed value
	 * will not be altered. Equivalent to {@link #setSelectedState(int, long)}
	 * with any selection and {@code seed} passed as the {@code value}.
	 *
	 * @param seed the exact value to use for the state; all longs are valid
	 */
	@Override
	public void setSeed(long seed) {
		state = seed;
	}

	/**
	 * Gets the current state; it's already public, but I guess this could still
	 * be useful. The state can be any {@code long}.
	 *
	 * @return the current state, as a long
	 */
	public long getState() {
		return state;
	}

	/**
	 * Sets each state variable to the given {@code state}. This implementation
	 * simply sets the one state variable to {@code state}.
	 *
	 * @param state the long value to use for the state variable
	 */
	@Override
	public void setState(long state) {
		this.state = state;
	}

	@Override
	public long nextLong() {
		long s = (state += 7777777777777777777L);
		s ^= (s << 17 | s >>> 47) ^ (s << 27 | s >>> 37);
		s += s * s | 77L;
		return s ^ (s << 37 | s >>> 27) ^ (s << 47 | s >>> 17);
	}

	@Override
	public long previousLong() {
		long s = state;
		state -= 7777777777777777777L;
		s ^= (s << 17 | s >>> 47) ^ (s << 27 | s >>> 37);
		s += s * s | 77L;
		return s ^ (s << 37 | s >>> 27) ^ (s << 47 | s >>> 17);
	}

	@Override
	public int next(int bits) {
		long s = (state += 7777777777777777777L);
		s ^= (s << 17 | s >>> 47) ^ (s << 27 | s >>> 37);
		s += s * s | 77L;
		return (int) (s ^ (s << 37 | s >>> 27) ^ (s << 47 | s >>> 17)) >>> 32 - bits;
	}

	@Override
	public long skip(long advance) {
		long s = (state += 7777777777777777777L * advance);
		s ^= (s << 17 | s >>> 47) ^ (s << 27 | s >>> 37);
		s += s * s | 77L;
		return s ^ (s << 37 | s >>> 27) ^ (s << 47 | s >>> 17);

	}

	@Override
	public CounterQoaxrRandom copy() {
		return new CounterQoaxrRandom(state);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;

		CounterQoaxrRandom that = (CounterQoaxrRandom) o;

		return state == that.state;
	}

	@Override
	public String toString() {
		return "CounterQoaxrRandom{state=" + (state) + "L}";
	}

	public static void main(String[] args) {
		CounterQoaxrRandom random = new CounterQoaxrRandom(-1L);
		{
			int n0 = random.nextInt();
			int n1 = random.nextInt();
			int n2 = random.nextInt();
			int n3 = random.nextInt();
			int n4 = random.nextInt();
			int n5 = random.nextInt();
			int p5 = random.previousInt();
			int p4 = random.previousInt();
			int p3 = random.previousInt();
			int p2 = random.previousInt();
			int p1 = random.previousInt();
			int p0 = random.previousInt();
			System.out.println(n0 == p0);
			System.out.println(n1 == p1);
			System.out.println(n2 == p2);
			System.out.println(n3 == p3);
			System.out.println(n4 == p4);
			System.out.println(n5 == p5);
			System.out.println(Base.BASE16.unsigned(n0) + " vs. " + Base.BASE16.unsigned(p0));
			System.out.println(Base.BASE16.unsigned(n1) + " vs. " + Base.BASE16.unsigned(p1));
			System.out.println(Base.BASE16.unsigned(n2) + " vs. " + Base.BASE16.unsigned(p2));
			System.out.println(Base.BASE16.unsigned(n3) + " vs. " + Base.BASE16.unsigned(p3));
			System.out.println(Base.BASE16.unsigned(n4) + " vs. " + Base.BASE16.unsigned(p4));
			System.out.println(Base.BASE16.unsigned(n5) + " vs. " + Base.BASE16.unsigned(p5));
		}
		random = new CounterQoaxrRandom(-1L);
		{
			long n0 = random.nextLong(); System.out.printf("state: 0x%016XL\n", random.state);
			long n1 = random.nextLong(); System.out.printf("state: 0x%016XL\n", random.state);
			long n2 = random.nextLong(); System.out.printf("state: 0x%016XL\n", random.state);
			long n3 = random.nextLong(); System.out.printf("state: 0x%016XL\n", random.state);
			long n4 = random.nextLong(); System.out.printf("state: 0x%016XL\n", random.state);
			long n5 = random.nextLong(); System.out.printf("state: 0x%016XL\n", random.state);
			System.out.println("Going back...");
			long p5 = random.previousLong(); System.out.printf("state: 0x%016XL\n", random.state);
			long p4 = random.previousLong(); System.out.printf("state: 0x%016XL\n", random.state);
			long p3 = random.previousLong(); System.out.printf("state: 0x%016XL\n", random.state);
			long p2 = random.previousLong(); System.out.printf("state: 0x%016XL\n", random.state);
			long p1 = random.previousLong(); System.out.printf("state: 0x%016XL\n", random.state);
			long p0 = random.previousLong(); System.out.printf("state: 0x%016XL\n", random.state);
			System.out.println(n0 == p0);
			System.out.println(n1 == p1);
			System.out.println(n2 == p2);
			System.out.println(n3 == p3);
			System.out.println(n4 == p4);
			System.out.println(n5 == p5);
			System.out.println(Base.BASE16.unsigned(n0) + " vs. " + Base.BASE16.unsigned(p0));
			System.out.println(Base.BASE16.unsigned(n1) + " vs. " + Base.BASE16.unsigned(p1));
			System.out.println(Base.BASE16.unsigned(n2) + " vs. " + Base.BASE16.unsigned(p2));
			System.out.println(Base.BASE16.unsigned(n3) + " vs. " + Base.BASE16.unsigned(p3));
			System.out.println(Base.BASE16.unsigned(n4) + " vs. " + Base.BASE16.unsigned(p4));
			System.out.println(Base.BASE16.unsigned(n5) + " vs. " + Base.BASE16.unsigned(p5));
		}
	}
}
