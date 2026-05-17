import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RingBufferTest {

    @Test
    void constructorShouldRejectZeroSize() {
        assertThrows(IllegalArgumentException.class, () -> new RingBuffer(0));
    }

    @Test
    void constructorShouldRejectNegativeSize() {
        assertThrows(IllegalArgumentException.class, () -> new RingBuffer(-3));
    }

    @Test
    void constructorShouldInitializePositiveSizeBuffer() {
        RingBuffer ringBuffer = new RingBuffer(3);

        assertEquals(3, ringBuffer.getSize());
        assertEquals(0, ringBuffer.getWriteSequence());
    }

    @Test
    void readShouldReturnNullWhenSequenceWasNotWrittenYet() {
        RingBuffer ringBuffer = new RingBuffer(3);

        assertNull(ringBuffer.read(0));
    }

    @Test
    void writeShouldIncreaseWriteSequence() {
        RingBuffer ringBuffer = new RingBuffer(3);

        ringBuffer.write(10);
        ringBuffer.write(20);

        assertEquals(2, ringBuffer.getWriteSequence());
    }

    @Test
    void ringBufferShouldReadWrittenValuesBySequence() {
        RingBuffer ringBuffer = new RingBuffer(3);

        ringBuffer.write(10);
        ringBuffer.write(20);
        ringBuffer.write(30);

        assertEquals(10L, ringBuffer.read(0));
        assertEquals(20L, ringBuffer.read(1));
        assertEquals(30L, ringBuffer.read(2));
    }

    @Test
    void ringBufferShouldReturnNullForOverwrittenSequence() {
        RingBuffer ringBuffer = new RingBuffer(3);

        ringBuffer.write(10); // sequence 0
        ringBuffer.write(20); // sequence 1
        ringBuffer.write(30); // sequence 2
        ringBuffer.write(40); // sequence 3 overwrites sequence 0

        assertNull(ringBuffer.read(0));
        assertEquals(40L, ringBuffer.read(3));
    }

    @Test
    void readerShouldReturnNullWhenNoDataIsAvailable() {
        RingBuffer ringBuffer = new RingBuffer(3);
        Reader reader = new Reader("Reader1", ringBuffer);

        assertNull(reader.read());
    }

    @Test
    void readerShouldReadNewValuesInOrder() {
        RingBuffer ringBuffer = new RingBuffer(3);
        Reader reader = new Reader("Reader1", ringBuffer);

        ringBuffer.write(10);
        ringBuffer.write(20);
        ringBuffer.write(30);

        assertEquals(10L, reader.read());
        assertEquals(20L, reader.read());
        assertEquals(30L, reader.read());
        assertNull(reader.read());
    }

    @Test
    void multipleReadersShouldReadIndependently() {
        RingBuffer ringBuffer = new RingBuffer(3);
        Reader reader1 = new Reader("Reader1", ringBuffer);
        Reader reader2 = new Reader("Reader2", ringBuffer);

        ringBuffer.write(10);
        ringBuffer.write(20);

        assertEquals(10L, reader1.read());
        assertEquals(10L, reader2.read());

        assertEquals(20L, reader1.read());
        assertEquals(20L, reader2.read());

        assertNull(reader1.read());
        assertNull(reader2.read());
    }

    @Test
    void readerCreatedAfterExistingWritesShouldOnlyReadFutureValues() {
        RingBuffer ringBuffer = new RingBuffer(3);

        ringBuffer.write(10);
        ringBuffer.write(20);

        Reader reader = new Reader("LateReader", ringBuffer);

        assertNull(reader.read());

        ringBuffer.write(30);

        assertEquals(30L, reader.read());
        assertNull(reader.read());
    }

    @Test
    void slowReaderShouldSkipValuesThatWereOverwritten() {
        RingBuffer ringBuffer = new RingBuffer(3);
        Reader slowReader = new Reader("SlowReader", ringBuffer);

        ringBuffer.write(10); // sequence 0
        ringBuffer.write(20); // sequence 1
        ringBuffer.write(30); // sequence 2
        ringBuffer.write(40); // sequence 3 overwrites sequence 0
        ringBuffer.write(50); // sequence 4 overwrites sequence 1

        assertEquals(30L, slowReader.read());
        assertEquals(40L, slowReader.read());
        assertEquals(50L, slowReader.read());
        assertNull(slowReader.read());
    }

    @Test
    void capacityOneBufferShouldKeepOnlyLatestValue() {
        RingBuffer ringBuffer = new RingBuffer(1);
        Reader reader = new Reader("Reader1", ringBuffer);

        ringBuffer.write(10);
        ringBuffer.write(20);
        ringBuffer.write(30);

        assertEquals(30L, reader.read());
        assertNull(reader.read());
        assertNull(ringBuffer.read(0));
        assertNull(ringBuffer.read(1));
        assertEquals(30L, ringBuffer.read(2));
    }

    @Test
    void getNameShouldReturnReaderName() {
        RingBuffer ringBuffer = new RingBuffer(3);
        Reader reader = new Reader("FastReader", ringBuffer);

        assertEquals("FastReader", reader.getName());
    }
}