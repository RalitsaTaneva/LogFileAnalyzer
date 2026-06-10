package parser;

import model.ParseResult;

public interface EventParser {
    ParseResult parse(String line);
}