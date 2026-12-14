package com.teamon5.livepick.search.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import java.text.Normalizer;
import java.util.List;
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

  @Test
  void 원래_단어와_연관어_중_하나만_맞으면_찾는다() {
    Pattern pattern = Pattern.compile(expand("분홍").regexes().get(0));

    for (String text : List.of("분홍 컵", "핑크 컵", "공주 공주 세트")) {
      assertThat(pattern.matcher(text).find()).as(text).isTrue();
    }
    assertThat(pattern.matcher("파랑 컵").find()).isFalse();
  }

  @Test
  void 연관어는_등록한_방향으로만_확장한다() {
    Pattern pattern = Pattern.compile(expand("핑크").regexes().get(0));

    assertThat(pattern.matcher("공주공주 세트").find()).isFalse();
  }

  @Test
  void 연관어가_없는_단어는_그대로_찾는다() {
    assertThat(expand("마우스").regexes())
        .isEqualTo(SearchKeyword.from("마우스").regexes());
  }

  @Test
  void 비어_있는_연관어는_무시한다() {
    assertThat(new SynonymDictionary.Entry("분홍", null).related()).isEmpty();
    assertThat(new SynonymDictionary.Entry("분홍", List.of(" ", "핑크")).related())
        .containsExactly("핑크");
  }

  private static SearchKeyword expand(String raw) {
    SynonymDictionary dictionary = new SynonymDictionary(List.of(
        new SynonymDictionary.Entry("분홍", List.of("핑크", "공주공주")),
        new SynonymDictionary.Entry("핑크", List.of("분홍"))));
    return SearchKeyword.from(raw).expand(dictionary);
  }
}
