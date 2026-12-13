package com.teamon5.livepick.search.common;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("search")
public record SynonymDictionary(List<Entry> synonyms) {

  public record Entry(String keyword, List<String> related) {

    // 빈 연관어는 모든 문서와 일치하므로 버린다.
    public Entry {
      related = related == null
          ? List.of()
          : related.stream().filter(term -> !term.isBlank()).toList();
    }
  }

  public SynonymDictionary {
    synonyms = synonyms == null ? List.of() : List.copyOf(synonyms);
  }

  Map<String, List<String>> relatedTo(List<String> words) {
    return words.stream()
        .collect(Collectors.toMap(word -> word, this::relatedTo));
  }

  private List<String> relatedTo(String word) {
    return synonyms.stream()
        .filter(entry -> normalize(entry.keyword()).equals(normalize(word)))
        .flatMap(entry -> entry.related().stream())
        .map(term -> Normalizer.normalize(term, Normalizer.Form.NFC))
        .toList();
  }

  private static String normalize(String value) {
    return Normalizer.normalize(value, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
  }
}
