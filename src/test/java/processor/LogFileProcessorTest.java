package processor;

import model.Event;
import model.ParseResult;
import model.ProcessingResult;
import parser.EventParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.times;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class LogFileProcessorTest {

    private EventParser mockParser;
    private LogFileProcessor processor;

    @BeforeEach
    void setUp() {
        mockParser = mock(EventParser.class);
        processor = new LogFileProcessor(mockParser);
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private InputStream toStream(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    private ParseResult validResult() {
        return ParseResult.success(mock(Event.class));
    }

    private ParseResult invalidResult() {
        return ParseResult.failure("some error");
    }

    // ──────────────────────────────────────────────────────────────

    @Test
    void testSingleValidLineProducesOneValidEvent() throws IOException {
        when(mockParser.parse("line1")).thenReturn(validResult());

        ProcessingResult result = processor.process(toStream("line1"));

        assertEquals(1, result.getValidEvents().size());
    }

    @Test
    void testSingleValidLineProducesZeroInvalidLines() throws IOException {
        when(mockParser.parse("line1")).thenReturn(validResult());

        ProcessingResult result = processor.process(toStream("line1"));

        assertEquals(0, result.getInvalidLineCount());
    }

    @Test
    void testMultipleValidLinesProducesCorrectEventCount() throws IOException {
        when(mockParser.parse("line1")).thenReturn(validResult());
        when(mockParser.parse("line2")).thenReturn(validResult());
        when(mockParser.parse("line3")).thenReturn(validResult());

        ProcessingResult result = processor.process(toStream("line1\nline2\nline3"));

        assertEquals(3, result.getValidEvents().size());
    }

    @Test
    void testSingleInvalidLineProducesZeroValidEvents() throws IOException {
        when(mockParser.parse("bad")).thenReturn(invalidResult());

        ProcessingResult result = processor.process(toStream("bad"));

        assertEquals(0, result.getValidEvents().size());
    }

    @Test
    void testSingleInvalidLineProducesOneInvalidCount() throws IOException {
        when(mockParser.parse("bad")).thenReturn(invalidResult());

        ProcessingResult result = processor.process(toStream("bad"));

        assertEquals(1, result.getInvalidLineCount());
    }

    @Test
    void testMultipleInvalidLinesProducesCorrectInvalidCount() throws IOException {
        when(mockParser.parse("bad1")).thenReturn(invalidResult());
        when(mockParser.parse("bad2")).thenReturn(invalidResult());

        ProcessingResult result = processor.process(toStream("bad1\nbad2"));

        assertEquals(2, result.getInvalidLineCount());
    }

    @Test
    void testMixedLinesProducesCorrectValidEventCount() throws IOException {
        when(mockParser.parse("good")).thenReturn(validResult());
        when(mockParser.parse("bad")).thenReturn(invalidResult());

        ProcessingResult result = processor.process(toStream("good\nbad"));

        assertEquals(1, result.getValidEvents().size());
    }

    @Test
    void testMixedLinesProducesCorrectInvalidCount() throws IOException {
        when(mockParser.parse("good")).thenReturn(validResult());
        when(mockParser.parse("bad")).thenReturn(invalidResult());

        ProcessingResult result = processor.process(toStream("good\nbad"));

        assertEquals(1, result.getInvalidLineCount());
    }

    @Test
    void testBlankLinesAreNotPassedToParser() throws IOException {
        processor.process(toStream("   \n\n   "));

        verify(mockParser, never()).parse(any());
    }

    @Test
    void testBlankLinesAreNotCountedAsInvalid() throws IOException {
        ProcessingResult result = processor.process(toStream("   \n\n   "));

        assertEquals(0, result.getInvalidLineCount());
    }

    @Test
    void testBlankLinesBetweenValidLinesAreSkipped() throws IOException {
        when(mockParser.parse("good")).thenReturn(validResult());

        ProcessingResult result = processor.process(toStream("good\n\ngood"));

        assertEquals(2, result.getValidEvents().size());
    }

    @Test
    void testEmptyInputProducesZeroValidEvents() throws IOException {
        ProcessingResult result = processor.process(toStream(""));

        assertEquals(0, result.getValidEvents().size());
    }

    @Test
    void testEmptyInputProducesZeroInvalidLines() throws IOException {
        ProcessingResult result = processor.process(toStream(""));

        assertEquals(0, result.getInvalidLineCount());
    }

    @Test
    void testEmptyInputDoesNotCallParser() throws IOException {
        processor.process(toStream(""));

        verify(mockParser, never()).parse(any());
    }

    @Test
    void testEachNonBlankLineIsPassedToParserExactlyOnce() throws IOException {
        when(mockParser.parse(any())).thenReturn(validResult());

        processor.process(toStream("line1\nline2\nline3"));

        verify(mockParser, times(3)).parse(any());
    }

    @Test
    void testCorrectLineContentIsPassedToParser() throws IOException {
        when(mockParser.parse(any())).thenReturn(validResult());

        processor.process(toStream("exact-content"));

        verify(mockParser).parse("exact-content");
    }
}