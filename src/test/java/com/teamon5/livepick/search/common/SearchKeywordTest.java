package com.teamon5.livepick.search.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import java.text.Normalizer;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class SearchKeywordTest {

  @Test
  void 공백과_해시_기호를_정리해_단어로_나눈다() {
    SearchKeyword keyword = SearchKeyword.from("  #여름 \u3000 원피스  여름 ");

    assertThat(keyword.words()).containsExactly("여름", "원피스");
  }

  @Test
  void 자모가_분리된_한글은_완성형으로_바꾼다() {
    String decomposed = Normalizer.normalize("원피스", Normalizer.Form.NFD);

    assertThat(SearchKeyword.from(decomposed).words()).containsExactly("원피스");
  }

  @Test
  void 정규식_기호는_글자_그대로_찾는다() {
    Pattern pattern = Pattern.compile(SearchKeyword.from("1+1").regexes().get(0));

    assertThat(pattern.matcher("1+1 행사").find()).isTrue();
    assertThat(pattern.matcher("111").find()).isFalse();
  }

  @Test
  void 남는_단어가_없으면_예외() {
    assertThatThrownBy(() -> SearchKeyword.from(" ## "))
        .isInstanceOf(BusinessException.class);
  }
}
