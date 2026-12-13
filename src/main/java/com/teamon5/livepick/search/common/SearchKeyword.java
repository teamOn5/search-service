package com.teamon5.livepick.search.common;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record SearchKeyword(List<String> words, Map<String, List<String>> related) {

  private static final Pattern SPACES = Pattern.compile("(?U)\\s+");

  public static SearchKeyword from(String raw) {
    // macOS 등에서 자모가 분리되어(NFD) 들어온 한글은 저장된 완성형과 일치하지 않는다.
    String normalized = Normalizer.normalize(raw, Normalizer.Form.NFC);
    List<String> words = SPACES.splitAsStream(normalized)
        .map(word -> word.replaceFirst("^#+", ""))
        .filter(word -> !word.isEmpty())
        .distinct()
        .toList();
    if (words.isEmpty()) {
      throw new BusinessException(CommonErrorCode.INVALID_INPUT, "검색어를 입력해 주세요.");
    }
    return new SearchKeyword(words, Map.of());
  }

  public SearchKeyword expand(SynonymDictionary dictionary) {
    return new SearchKeyword(words, dictionary.relatedTo(words));
  }

  // 단어마다 정규식 하나를 만든다. 원래 단어와 연관어 중 하나만 맞으면 되고, 단어끼리는 모두 맞아야 한다.
  public List<String> regexes() {
    return words.stream()
        .map(word -> Stream.concat(
                Stream.of(word), related.getOrDefault(word, List.of()).stream())
            .map(SearchKeyword::regex)
            .distinct()
            .collect(Collectors.joining("|")))
        .toList();
  }

  // 글자 사이 공백을 허용해 "원피스"로 "원 피스"도 찾는다.
  private static String regex(String term) {
    return SPACES.matcher(term).replaceAll("")
        .codePoints()
        .mapToObj(codePoint -> Pattern.quote(Character.toString(codePoint)))
        .collect(Collectors.joining("\\s*"));
  }
}
