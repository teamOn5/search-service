package com.teamon5.livepick.search.common;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public record SearchKeyword(List<String> words) {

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
    return new SearchKeyword(words);
  }

  // 글자 사이 공백을 허용해 "원피스"로 "원 피스"도 찾는다.
  public List<String> regexes() {
    return words.stream()
        .map(word -> word.codePoints()
            .mapToObj(codePoint -> Pattern.quote(Character.toString(codePoint)))
            .collect(Collectors.joining("\\s*")))
        .toList();
  }
}
