package sn.ndiaye.calculator.results;

public sealed interface BracketFindingResult {
    record FoundOpeningBracket(int index) implements BracketFindingResult{}
    record FoundClosingBracket(int index) implements BracketFindingResult{}
    final class NoBracketFound implements BracketFindingResult{}
    final class FoundUnexpectedClosingBracket implements BracketFindingResult{};
}
