package org.zaproxy.zap.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ByteBuilderUnitTest {

    private ByteBuilder byteBuilder;

    private static final byte[] TEST_ARRAY = {(byte) 1, (byte) 2, (byte) 3};

    @BeforeEach
    void setUp() throws Exception {
        byteBuilder = new ByteBuilder();
    }

    @Test
    void shouldHaveADefaultCapacityOf10() {

        byteBuilder = new ByteBuilder();

        int defaultCapacity = byteBuilder.capacity();

        assertThat(defaultCapacity, is(10));
    }

    @Test
    void shouldBeInitializedWithGivenCapacity() {

        byteBuilder = new ByteBuilder(42);

        int capacity = byteBuilder.capacity();

        assertThat(capacity, is(42));
    }

    @Test
    void shouldBeInitializedWithDoubleCapacityOfGivenArray() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        int capacity = byteBuilder.capacity();

        assertThat(capacity, is(2 * TEST_ARRAY.length));
    }

    @Test
    void shouldIncreaseCapacityWhenBiggerThanActual() {

        byteBuilder = new ByteBuilder(5);

        byteBuilder.ensureCapacity(20);
        int capacity = byteBuilder.capacity();

        assertThat(capacity, is(20));
    }

    @Test
    void shouldHaveZeroSizeByDefault() {

        byteBuilder = new ByteBuilder();

        int size = byteBuilder.size();

        assertThat(size, is(0));
    }

    @Test
    void shouldHaveSizeOfGivenArray() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        int size = byteBuilder.size();

        assertThat(size, is(3));
    }

    @Test
    void shouldProduceStringFromContents() {

        byteBuilder = new ByteBuilder(new byte[] {65, 45, 90});
        byteBuilder.ensureCapacity(50);

        String string = byteBuilder.toString();

        assertThat(string, is("A-Z"));
    }

    @Test
    void shouldHaveBytesOfSubSequence() {

        byte[] bytes = new byte[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 0};
        byteBuilder = new ByteBuilder(bytes);

        byte[] subSequence = byteBuilder.subSequence(3, 6);

        assertThat(subSequence, is(new byte[] {4, 5, 6}));
    }

    @Test
    void shouldBeEqualToTheArrayPassed() {

        byte[] bytes = new byte[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 0};
        byteBuilder = new ByteBuilder(bytes);

        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(bytes));
    }

    @Test
    void shouldAppendByteValue() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append((byte) 2);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 2}));
    }

    @Test
    void shouldAppendByteArray() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(new byte[] {1, 2});
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 1, 2}));
    }

    @Test
    void shouldAppendSpecificValuesOfByteArray() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(new byte[] {1, 2, 3, 4, 5, 6}, 1, 3);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 2, 3, 4}));
    }

    @Test
    void shouldThrowAnExceptionWhenAppendingValuesToEmptyByteArray() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        assertThrows(
                ArrayIndexOutOfBoundsException.class, () -> byteBuilder.append(new byte[0], 2, 3));
    }

    @Test
    void shouldAppendCharValue() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append('3');
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 51}));
    }

    @Test
    void shouldAppendCharArray() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(new char[] {'3', '5'});
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 51, 53}));
    }

    @Test
    void shouldAppendSpecificValuesOfCharArray() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(new char[] {'1', '2', '3', '4', '5', '6'}, 1, 3);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 50, 51, 52}));
    }

    @Test
    void shouldThrowAnExceptionWhenAppendingValuesToEmptyCharArray() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        assertThrows(
                ArrayIndexOutOfBoundsException.class, () -> byteBuilder.append(new char[0], 2, 3));
    }

    @Test
    void shouldAppendBooleanValues() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(true);
        byteBuilder.append(false);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 1, 0}));
    }

    @Test
    void shouldAppendShortValue() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append((short) 3);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 0, 3}));
    }

    @Test
    void shouldAppendIntValue() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(2);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 0, 0, 0, 2}));
    }

    @Test
    void shouldAppendLongValue() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(1234567890123456789L);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 17, 34, 16, -12, 125, -23, -127, 21}));
    }

    @Test
    void shouldAppendFloatValue() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(1234567890123456789.12f);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 93, -119, 16, -120}));
    }

    @Test
    void shouldAppendDoubleValue() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(1234567890123456789.12);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 67, -79, 34, 16, -12, 125, -23, -127}));
    }

    @Test
    void shouldAppendNewObjectValue() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        class FooClass {
            public byte[] toByteStructure() {
                return new byte[] {1, 2};
            }
        }
        byteBuilder.append(new FooClass());
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 1, 2}));
    }

    @Test
    void shouldAppendObjectValue() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append((Object) 123456);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 0, 0, 0, 6, 49, 50, 51, 52, 53, 54}));
    }

    @Test
    void shouldAppendStringValueWithGivenCharset() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append("FooBarBaz£$%^&*", StandardCharsets.UTF_8);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(
                toByteArray,
                is(
                        new byte[] {
                            1, 2, 3, 0, 0, 0, 16, 70, 111, 111, 66, 97, 114, 66, 97, 122, -62, -93,
                            36, 37, 94, 38, 42
                        }));
    }

    @Test
    void shouldAppendStringValueWithDefaultCharsetByDefault() {

        byteBuilder = new ByteBuilder();
        String value = "FooBarBaz£$%^&*";

        byteBuilder.append(value);

        assertThat(byteBuilder.toByteArray(), is(lengthAndBytesOf(value)));
    }

    @Test
    void shouldAppendStringBufferWithGivenCharset() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(new StringBuffer("FooBarBaz£$%^&*"), StandardCharsets.UTF_8);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(
                toByteArray,
                is(
                        new byte[] {
                            1, 2, 3, 0, 0, 0, 16, 70, 111, 111, 66, 97, 114, 66, 97, 122, -62, -93,
                            36, 37, 94, 38, 42
                        }));
    }

    @Test
    void shouldAppendStringBufferWithDefaultCharsetByDefault() {

        byteBuilder = new ByteBuilder();
        String value = "FooBarBaz£$%^&*";

        byteBuilder.append(new StringBuffer(value));

        assertThat(byteBuilder.toByteArray(), is(lengthAndBytesOf(value)));
    }

    @Test
    void shouldAppendByteBuilder() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.append(new ByteBuilder(new byte[] {5, 5}));
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 5, 5}));
    }

    @Test
    void shouldAppendSpecialPositiveLong() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.appendSpecial(1234567890123456789L, 3, true);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, 105, -127, 21}));
    }

    @Test
    void shouldAppendSpecialNegativeLong() {

        byteBuilder = new ByteBuilder(TEST_ARRAY);

        byteBuilder.appendSpecial(-1234567890123456789L, 3, true);
        byte[] toByteArray = byteBuilder.toByteArray();

        assertThat(toByteArray, is(new byte[] {1, 2, 3, -106, 126, -21}));
    }

    private static byte[] lengthAndBytesOf(String value) {
        byte[] bytes = value.getBytes(Charset.defaultCharset());
        byte[] result = new byte[4 + bytes.length];
        result[3] = (byte) bytes.length;
        System.arraycopy(bytes, 0, result, 4, bytes.length);
        return result;
    }
}
